package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.CompactVectorArray;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/renderer/StagedVertexBuffer.class */
public class StagedVertexBuffer implements AutoCloseable {
    private final ByteBufferBuilder stagingBuffer;
    private final GpuBufferPool stagingGpuBufferPool;
    private final List<Draw> draws = new ArrayList();
    private Draw lastBuildingDraw;
    private BufferBuilder lastVertexBuilder;
    private final GpuBufferPool vertexBufferPool;
    private final GpuBufferPool indexBufferPool;
    private GpuBuffer currentVertexBuffer;
    private GpuBuffer currentIndexBuffer;

    public StagedVertexBuffer(final Supplier<String> label, final int initialCapacity) {
        this.stagingBuffer = new ByteBufferBuilder(initialCapacity);
        this.stagingGpuBufferPool = new GpuBufferPool(() -> {
            return ((String) label.get()) + " - Staging";
        }, 22);
        this.vertexBufferPool = new GpuBufferPool(() -> {
            return ((String) label.get()) + " - Vertex";
        }, 40);
        this.indexBufferPool = new GpuBufferPool(() -> {
            return ((String) label.get()) + " - Index";
        }, 72);
    }

    public Draw appendDraw(final VertexFormat format, final PrimitiveTopology primitiveTopology) {
        return appendDraw(format, primitiveTopology, null);
    }

    public Draw appendDraw(final VertexFormat format, final PrimitiveTopology primitiveTopology, final VertexSorting quadSorting) {
        if (this.currentVertexBuffer != null) {
            throw new IllegalStateException("Cannot append draw after upload");
        }
        if (quadSorting != null && primitiveTopology != PrimitiveTopology.QUADS) {
            throw new IllegalArgumentException("Cannot sort draw with " + String.valueOf(primitiveTopology));
        }
        Draw draw = new Draw(format, primitiveTopology, quadSorting);
        this.draws.add(draw);
        return draw;
    }

    public VertexConsumer getVertexBuilder(final Draw draw) {
        if (this.currentVertexBuffer != null) {
            throw new IllegalStateException("Cannot append draw after upload");
        }
        if (this.lastBuildingDraw == draw) {
            return (VertexConsumer) Objects.requireNonNull(this.lastVertexBuilder);
        }
        finishLastVertexBuilder();
        this.lastBuildingDraw = draw;
        this.lastVertexBuilder = new BufferBuilder(this.stagingBuffer, draw.primitiveTopology, draw.format);
        return this.lastVertexBuilder;
    }

    private void finishLastVertexBuilder() {
        if (this.lastVertexBuilder == null) {
            return;
        }
        MeshData mesh = this.lastVertexBuilder.build();
        if (mesh != null) {
            ((Draw) Objects.requireNonNull(this.lastBuildingDraw)).append(mesh);
        }
        this.lastVertexBuilder = null;
        this.lastBuildingDraw = null;
    }

    public void upload() {
        if (this.currentVertexBuffer != null) {
            throw new IllegalStateException("Already uploaded");
        }
        if (this.draws.isEmpty()) {
            return;
        }
        finishLastVertexBuilder();
        int nextVertexOffset = 0;
        int nextIndexOffset = 0;
        for (Draw draw : this.draws) {
            if (!draw.isEmpty()) {
                draw.vertexOffset = Mth.roundToward(nextVertexOffset, draw.format.getVertexSize());
                nextVertexOffset = draw.vertexOffset + draw.vertexBufferSize;
                if (draw.quadSorting != null) {
                    IndexType indexType = draw.indexType();
                    draw.indexOffset = Mth.roundToward(nextIndexOffset, indexType.bytes);
                    nextIndexOffset = draw.indexOffset + (draw.indexCount * indexType.bytes);
                } else {
                    RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(draw.primitiveTopology);
                    autoIndices.getBuffer(draw.indexCount);
                }
            }
        }
        int vertexBufferSize = nextVertexOffset;
        int indexBufferSize = nextIndexOffset;
        if (vertexBufferSize == 0) {
            return;
        }
        GpuDevice device = RenderSystem.getDevice();
        this.currentVertexBuffer = this.vertexBufferPool.acquire(device, vertexBufferSize);
        this.currentIndexBuffer = indexBufferSize > 0 ? this.indexBufferPool.acquire(device, indexBufferSize) : null;
        uploadDrawsToBuffers(device, this.draws, this.currentVertexBuffer, this.currentIndexBuffer, vertexBufferSize, indexBufferSize);
    }

    private void uploadDrawsToBuffers(final GpuDevice device, final List<Draw> draws, final GpuBuffer vertexGpuBuffer, final GpuBuffer indexGpuBuffer, final int vertexBufferSize, final int indexBufferSize) {
        CommandEncoder commandEncoder = device.createCommandEncoder();
        int stagingBufferSize = vertexBufferSize + indexBufferSize;
        GpuBuffer stagingBuffer = this.stagingGpuBufferPool.acquire(device, stagingBufferSize);
        GpuBufferSlice.MappedView view = stagingBuffer.slice(0L, stagingBufferSize).map(false, true);
        try {
            ByteBuffer buffer = view.data();
            for (Draw draw : draws) {
                if (!draw.isEmpty()) {
                    buffer.position(draw.vertexOffset);
                    for (ByteBufferBuilder.Result slice : draw.vertexBufferSlices) {
                        buffer.put(slice.byteBuffer());
                    }
                }
            }
            for (Draw draw2 : draws) {
                if (!draw2.isEmpty()) {
                    if (indexGpuBuffer != null && draw2.quadSorting != null) {
                        MeshData.SortState sortState = new MeshData.SortState(decodeSortingPoints(draw2), draw2.indexType());
                        buffer.position(vertexBufferSize + draw2.indexOffset);
                        sortState.writeSortedIndexBuffer(buffer, draw2.quadSorting);
                    }
                    draw2.freeVertexData();
                }
            }
            if (view != null) {
                view.close();
            }
            commandEncoder.copyToBuffer(stagingBuffer.slice(0L, vertexBufferSize), vertexGpuBuffer.slice(0L, vertexBufferSize));
            if (indexGpuBuffer != null) {
                commandEncoder.copyToBuffer(stagingBuffer.slice(vertexBufferSize, indexBufferSize), indexGpuBuffer.slice(0L, indexBufferSize));
            }
        } catch (Throwable th) {
            if (view != null) {
                try {
                    view.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static CompactVectorArray decodeSortingPoints(final Draw draw) {
        VertexFormat format = draw.format;
        CompactVectorArray points = new CompactVectorArray(draw.vertexCount / 4);
        int offset = 0;
        for (ByteBufferBuilder.Result vertexBuffer : draw.vertexBufferSlices) {
            int vertexCount = vertexBuffer.size() / format.getVertexSize();
            MeshData.decodeQuadCentroids(vertexBuffer.byteBuffer(), vertexCount, format, points, offset);
            offset += vertexCount / 4;
        }
        return points;
    }

    public ExecuteInfo getExecuteInfo(final Draw draw) {
        if (draw.isEmpty()) {
            return null;
        }
        if (this.currentVertexBuffer == null) {
            throw new IllegalStateException("Cannot execute before upload");
        }
        int baseVertex = draw.vertexOffset / draw.format.getVertexSize();
        if (this.currentIndexBuffer != null && draw.quadSorting != null) {
            IndexType indexType = draw.indexType();
            int firstIndex = draw.indexOffset / indexType.bytes;
            return new ExecuteInfo(this.currentVertexBuffer, this.currentIndexBuffer, indexType, baseVertex, firstIndex, draw.indexCount, draw.primitiveTopology);
        }
        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(draw.primitiveTopology);
        autoIndices.requestIndexCount(draw.indexCount);
        return new ExecuteInfo(this.currentVertexBuffer, null, autoIndices.type(), baseVertex, 0, draw.indexCount, draw.primitiveTopology);
    }

    public void requestIndexCount(final Draw draw) {
        if (this.currentIndexBuffer == null || draw.quadSorting == null) {
            RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(draw.primitiveTopology);
            autoIndices.requestIndexCount(draw.indexCount);
        }
    }

    public void endDraw() {
        this.draws.clear();
        this.currentVertexBuffer = null;
        this.currentIndexBuffer = null;
    }

    public void endFrame() {
        endDraw();
        GpuDevice device = RenderSystem.getDevice();
        this.stagingGpuBufferPool.endFrame(device);
        this.vertexBufferPool.endFrame(device);
        this.indexBufferPool.endFrame(device);
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.stagingBuffer.close();
        this.stagingGpuBufferPool.close();
        this.vertexBufferPool.close();
        this.indexBufferPool.close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/StagedVertexBuffer$GpuBufferPool.class */
    public static class GpuBufferPool implements AutoCloseable {
        private static final int BUFFER_SIZE_INCREMENT = 262144;
        private static final int MAX_REUSE_SIZE_FACTOR = 4;
        private final Supplier<String> label;
        private final int usage;
        private final List<GpuBuffer> available = new ArrayList();
        private final List<GpuBuffer> usedThisFrame = new ArrayList();
        private final List<PendingRecycle> pendingRecycle = new ArrayList();

        private GpuBufferPool(final Supplier<String> label, final int usage) {
            this.label = label;
            this.usage = usage;
        }

        private void tryRecycleBuffers() {
            this.pendingRecycle.removeIf(buffer -> {
                List<GpuBuffer> recycled = buffer.tryRecycle();
                if (recycled != null) {
                    this.available.addAll(recycled);
                    return true;
                }
                return false;
            });
        }

        public GpuBuffer acquire(final GpuDevice device, final int minSize) {
            int roundedMinSize = Mth.roundToward(minSize, 262144);
            GpuBuffer buffer = takeBestAvailable(roundedMinSize, roundedMinSize * 4);
            if (buffer == null) {
                buffer = device.createBuffer(this.label, this.usage, roundedMinSize);
            }
            this.usedThisFrame.add(buffer);
            return buffer;
        }

        private GpuBuffer takeBestAvailable(final int minSize, final int maxSize) {
            int bestIndex = -1;
            long bestSize = maxSize + 1;
            for (int i = 0; i < this.available.size(); i++) {
                long size = this.available.get(i).size();
                if (size == minSize) {
                    return this.available.remove(i);
                }
                if (size > minSize && size < bestSize) {
                    bestIndex = i;
                    bestSize = size;
                }
            }
            if (bestIndex == -1) {
                return null;
            }
            return this.available.remove(bestIndex);
        }

        public void endFrame(final GpuDevice device) {
            if (!this.usedThisFrame.isEmpty()) {
                GpuFence fence = device.createCommandEncoder().createFence();
                this.pendingRecycle.add(new PendingRecycle(List.copyOf(this.usedThisFrame), fence));
                this.usedThisFrame.clear();
            }
            if (!this.available.isEmpty()) {
                this.available.forEach((v0) -> {
                    v0.close();
                });
                this.available.clear();
            }
            tryRecycleBuffers();
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            this.available.forEach((v0) -> {
                v0.close();
            });
            this.usedThisFrame.forEach((v0) -> {
                v0.close();
            });
            this.pendingRecycle.forEach((v0) -> {
                v0.close();
            });
            this.available.clear();
            this.usedThisFrame.clear();
            this.pendingRecycle.clear();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/renderer/StagedVertexBuffer$GpuBufferPool$PendingRecycle.class */
        public static final class PendingRecycle extends Record implements AutoCloseable {
            private final List<GpuBuffer> buffers;
            private final GpuFence fence;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.toString():java.lang.String
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.hashCode():int
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.equals(java.lang.Object):boolean
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.GpuBufferPool.PendingRecycle.equals(java.lang.Object):boolean");
            }

            private PendingRecycle(List<GpuBuffer> buffers, GpuFence fence) {
                this.buffers = buffers;
                this.fence = fence;
            }

            public List<GpuBuffer> buffers() {
                return this.buffers;
            }

            public GpuFence fence() {
                return this.fence;
            }

            public List<GpuBuffer> tryRecycle() {
                if (this.fence.awaitCompletion(0L)) {
                    this.fence.close();
                    return this.buffers;
                }
                return null;
            }

            @Override // java.lang.AutoCloseable
            public void close() {
                this.buffers.forEach((v0) -> {
                    v0.close();
                });
                this.fence.close();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/StagedVertexBuffer$Draw.class */
    public static class Draw {
        private final VertexFormat format;
        private final PrimitiveTopology primitiveTopology;
        private final VertexSorting quadSorting;
        private final List<ByteBufferBuilder.Result> vertexBufferSlices = new ArrayList();
        private int vertexBufferSize;
        private int vertexCount;
        private int indexCount;
        private int vertexOffset;
        private int indexOffset;
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !StagedVertexBuffer.class.desiredAssertionStatus();
        }

        private Draw(final VertexFormat format, final PrimitiveTopology primitiveTopology, final VertexSorting quadSorting) {
            this.format = format;
            this.primitiveTopology = primitiveTopology;
            this.quadSorting = quadSorting;
        }

        private void append(final MeshData mesh) {
            if (!$assertionsDisabled && mesh.indexBuffer() != null) {
                throw new AssertionError();
            }
            this.vertexBufferSlices.add(mesh.vertexBufferSlice());
            this.vertexBufferSize += mesh.vertexBuffer().remaining();
            this.vertexCount += mesh.drawState().vertexCount();
            this.indexCount += mesh.drawState().indexCount();
        }

        private IndexType indexType() {
            return IndexType.least(this.vertexCount);
        }

        private void freeVertexData() {
            this.vertexBufferSlices.forEach((v0) -> {
                v0.close();
            });
            this.vertexBufferSlices.clear();
        }

        public boolean isEmpty() {
            return this.vertexCount == 0;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/StagedVertexBuffer$ExecuteInfo.class */
    public static final class ExecuteInfo extends Record {
        private final GpuBuffer vertexBuffer;
        private final GpuBuffer customIndexBuffer;
        private final IndexType indexType;
        private final int baseVertex;
        private final int firstIndex;
        private final int indexCount;
        private final PrimitiveTopology topology;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo.equals(java.lang.Object):boolean");
        }

        public ExecuteInfo(GpuBuffer vertexBuffer, GpuBuffer customIndexBuffer, IndexType indexType, int baseVertex, int firstIndex, int indexCount, PrimitiveTopology topology) {
            this.vertexBuffer = vertexBuffer;
            this.customIndexBuffer = customIndexBuffer;
            this.indexType = indexType;
            this.baseVertex = baseVertex;
            this.firstIndex = firstIndex;
            this.indexCount = indexCount;
            this.topology = topology;
        }

        public GpuBuffer vertexBuffer() {
            return this.vertexBuffer;
        }

        public GpuBuffer customIndexBuffer() {
            return this.customIndexBuffer;
        }

        public IndexType indexType() {
            return this.indexType;
        }

        public int baseVertex() {
            return this.baseVertex;
        }

        public int firstIndex() {
            return this.firstIndex;
        }

        public int indexCount() {
            return this.indexCount;
        }

        public PrimitiveTopology topology() {
            return this.topology;
        }

        public GpuBuffer indexBuffer() {
            if (this.customIndexBuffer == null) {
                RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(this.topology);
                return autoIndices.getBuffer();
            }
            return this.customIndexBuffer;
        }
    }
}
