package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.StagingBuffer;
import com.mojang.blaze3d.vertex.TlsfAllocator;
import com.mojang.blaze3d.vertex.UberGpuBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.device.DeviceLimits;
import com.mojang.renderpearl.api.device.GpuDevice;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import net.minecraft.CrashReport;
import net.minecraft.TracingExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RotatingSectionStorage;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.SectionBufferBuilderPool;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher.class */
public class SectionRenderDispatcher {
    public static final int NEARBY_SECTION_DISTANCE_IN_BLOCKS = 32;
    private final SectionBufferBuilderPack fixedBuffers;
    private final SectionBufferBuilderPool bufferPool;
    private volatile boolean closed;
    private final TracingExecutor executor;
    private final Consumer<RenderSection> onSectionMeshUpdate;
    private volatile SectionCompiler sectionCompiler;
    private final StagingBuffer stagingBuffer;
    private final Map<ChunkSectionLayer, SectionUberBuffers> chunkUberBuffers;
    private final SectionTaskDynamicQueue queue = new SectionTaskDynamicQueue();
    private final AtomicReference<Vec3> cameraPosition = new AtomicReference<>(Vec3.ZERO);
    private final ReentrantLock copyLock = new ReentrantLock();

    public SectionRenderDispatcher(final TracingExecutor executor, final RenderBuffers renderBuffers, final SectionCompiler sectionCompiler, final Consumer<RenderSection> onSectionMeshUpdate) {
        this.onSectionMeshUpdate = onSectionMeshUpdate;
        this.fixedBuffers = renderBuffers.fixedBufferPack();
        this.bufferPool = renderBuffers.sectionBufferPool();
        this.executor = executor;
        this.sectionCompiler = sectionCompiler;
        GpuDevice gpuDevice = RenderSystem.getDevice();
        DeviceLimits deviceLimits = gpuDevice.getDeviceInfo().limits();
        int texelFormatSize = BindGroupLayouts.TERRAIN_VERTEX_TEXEL_FORMAT.blockSize();
        long maxTexelBufferSize = deviceLimits.maxTexelBufferElements() * texelFormatSize;
        int clampedMaxTexelBufferSize = Long.compareUnsigned(maxTexelBufferSize, 2147483647L) >= 0 ? Integer.MAX_VALUE : (int) maxTexelBufferSize;
        int stagingBufferSize = Math.min(clampedMaxTexelBufferSize, 67108864);
        int vertexBufferHeapSize = Math.min(clampedMaxTexelBufferSize, 67108864);
        this.stagingBuffer = StagingBuffer.create("Chunk", gpuDevice, stagingBufferSize);
        this.chunkUberBuffers = Util.makeEnumMap(ChunkSectionLayer.class, layer -> {
            if (layer.vertexBufferFaceSize() % texelFormatSize != 0) {
                throw new IllegalStateException("Vertex buffer face size of " + String.valueOf(layer) + " layer is not aligned to texel buffer format size: " + texelFormatSize);
            }
            if (layer.vertexBufferBakedFaceSize() % texelFormatSize != 0) {
                throw new IllegalStateException("Baked face vertex size of " + String.valueOf(layer) + " layer is not aligned to texel buffer format size: " + texelFormatSize);
            }
            UberGpuBuffer<SectionMesh> vertexUberBuffer = new UberGpuBuffer<>(layer.label(), 256, vertexBufferHeapSize, texelFormatSize, this.stagingBuffer);
            UberGpuBuffer<SectionMesh> indexUberBuffer = new UberGpuBuffer<>(layer.label(), 64, 33554432, 8, this.stagingBuffer);
            return new SectionUberBuffers(vertexUberBuffer, indexUberBuffer);
        });
    }

    public void setCompiler(final SectionCompiler sectionCompiler) {
        this.sectionCompiler = sectionCompiler;
    }

    private void runTask() {
        RenderSection.SectionTask task;
        if (this.closed || (task = this.queue.poll(this.cameraPosition.get())) == null || task.isCompleted || task.isCancelled) {
            return;
        }
        try {
            SectionBufferBuilderPack buffer = (SectionBufferBuilderPack) Objects.requireNonNull(this.bufferPool.acquire());
            switch (task.runTask(buffer).ordinal()) {
                case 0:
                    buffer.clearAll();
                    break;
                case 1:
                    buffer.discardAll();
                    break;
            }
            this.bufferPool.release(buffer);
            this.executor.execute(this::runTask);
        } catch (NullPointerException e) {
            this.queue.add(task);
        } catch (Exception e2) {
            Minecraft.getInstance().delayCrash(CrashReport.forThrowable(e2, "Batching sections"));
        }
    }

    public void setCameraPosition(final Vec3 cameraPosition) {
        this.cameraPosition.set(cameraPosition);
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSectionBufferSlice.class */
    public static final class RenderSectionBufferSlice extends Record {
        private final GpuBuffer vertexBuffer;
        private final long vertexBufferOffset;
        private final GpuBuffer indexBuffer;
        private final long indexBufferOffset;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSectionBufferSlice.equals(java.lang.Object):boolean");
        }

        public RenderSectionBufferSlice(GpuBuffer vertexBuffer, long vertexBufferOffset, GpuBuffer indexBuffer, long indexBufferOffset) {
            this.vertexBuffer = vertexBuffer;
            this.vertexBufferOffset = vertexBufferOffset;
            this.indexBuffer = indexBuffer;
            this.indexBufferOffset = indexBufferOffset;
        }

        public GpuBuffer vertexBuffer() {
            return this.vertexBuffer;
        }

        public long vertexBufferOffset() {
            return this.vertexBufferOffset;
        }

        public GpuBuffer indexBuffer() {
            return this.indexBuffer;
        }

        public long indexBufferOffset() {
            return this.indexBufferOffset;
        }
    }

    public RenderSectionBufferSlice getRenderSectionSlice(final SectionMesh sectionMesh, final ChunkSectionLayer layer) {
        SectionUberBuffers uberBuffers = this.chunkUberBuffers.get(layer);
        TlsfAllocator.Allocation vertexSlice = uberBuffers.vertexBuffer.getAllocation(sectionMesh);
        if (vertexSlice == null) {
            return null;
        }
        long vertexBufferOffset = vertexSlice.getOffsetFromHeap();
        TlsfAllocator.Allocation indexSlice = uberBuffers.indexBuffer.getAllocation(sectionMesh);
        long indexBufferOffset = 0;
        GpuBuffer indexBuffer = null;
        if (indexSlice != null) {
            indexBufferOffset = indexSlice.getOffsetFromHeap();
            indexBuffer = uberBuffers.indexBuffer.getGpuBuffer(indexSlice);
        }
        return new RenderSectionBufferSlice(uberBuffers.vertexBuffer.getGpuBuffer(vertexSlice), vertexBufferOffset, indexBuffer, indexBufferOffset);
    }

    public void lock() {
        this.copyLock.lock();
    }

    public void unlock() {
        this.copyLock.unlock();
    }

    public void uploadTerrainBuffersToGpu() {
        GpuDevice device = RenderSystem.getDevice();
        StagingBuffer.Uploader uploader = this.stagingBuffer.startUploading(device.createCommandEncoder());
        try {
            for (SectionUberBuffers buffers : this.chunkUberBuffers.values()) {
                boolean performedBufferResize = buffers.vertexBuffer.uploadStagedAllocations(device, uploader);
                buffers.indexBuffer.uploadStagedAllocations(device, uploader);
                if (performedBufferResize) {
                    break;
                }
            }
            if (uploader != null) {
                uploader.close();
            }
        } catch (Throwable th) {
            if (uploader != null) {
                try {
                    uploader.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void schedule(final RenderSection.SectionTask task) {
        if (this.closed) {
            return;
        }
        this.queue.add(task);
        this.executor.execute(this::runTask);
    }

    public void clearCompileQueue() {
        this.queue.clear();
    }

    public boolean isQueueEmpty() {
        return this.queue.size() == 0;
    }

    public void dispose() {
        this.closed = true;
        clearCompileQueue();
        this.copyLock.lock();
        try {
            for (SectionUberBuffers buffers : this.chunkUberBuffers.values()) {
                buffers.vertexBuffer.close();
                buffers.indexBuffer.close();
            }
            this.stagingBuffer.close();
        } finally {
            this.copyLock.unlock();
        }
    }

    @VisibleForDebug
    public int getCompileQueueSize() {
        return this.queue.size();
    }

    @VisibleForDebug
    public int getFreeBufferCount() {
        return this.bufferPool.getFreeBufferCount();
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection.class */
    public class RenderSection implements RotatingSectionStorage.Value {
        public final int index;
        public final AtomicReference<SectionMesh> sectionMesh;
        private final AtomicReference<CompileTask> currentCompileTask;
        private final AtomicReference<ResortTransparencyTask> currentResortTask;
        private AABB bb;
        private volatile long sectionNode;
        private final BlockPos.MutableBlockPos renderOrigin;
        private long uploadedTime;
        static final /* synthetic */ boolean $assertionsDisabled;
        final /* synthetic */ SectionRenderDispatcher this$0;

        static {
            $assertionsDisabled = !SectionRenderDispatcher.class.desiredAssertionStatus();
        }

        public RenderSection(final SectionRenderDispatcher this$0, final int index, final long sectionNode) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.sectionMesh = new AtomicReference<>(CompiledSectionMesh.UNCOMPILED);
            this.currentCompileTask = new AtomicReference<>(null);
            this.currentResortTask = new AtomicReference<>(null);
            this.sectionNode = SectionPos.asLong(-1, -1, -1);
            this.renderOrigin = new BlockPos.MutableBlockPos(-1, -1, -1);
            this.index = index;
            setSectionNode(sectionNode);
        }

        public float getVisibility(final long now, final long fadeDuration) {
            long elapsed = now - this.uploadedTime;
            if (elapsed >= fadeDuration) {
                return 1.0f;
            }
            return ((float) elapsed) / ((float) fadeDuration);
        }

        public AABB getBoundingBox() {
            return this.bb;
        }

        @Override // net.minecraft.client.RotatingSectionStorage.Value
        public void setSectionNode(final long sectionNode) {
            reset();
            this.sectionNode = sectionNode;
            int x = SectionPos.sectionToBlockCoord(SectionPos.x(sectionNode));
            int y = SectionPos.sectionToBlockCoord(SectionPos.y(sectionNode));
            int z = SectionPos.sectionToBlockCoord(SectionPos.z(sectionNode));
            this.renderOrigin.set(x, y, z);
            this.bb = new AABB(x, y, z, x + 16, y + 16, z + 16);
        }

        public SectionMesh getSectionMesh() {
            return this.sectionMesh.get();
        }

        public void reset() {
            cancelTasks();
            SectionMesh mesh = this.sectionMesh.getAndSet(CompiledSectionMesh.UNCOMPILED);
            this.this$0.copyLock.lock();
            try {
                releaseSectionMesh(mesh);
                this.uploadedTime = 0L;
            } finally {
                this.this$0.copyLock.unlock();
            }
        }

        public BlockPos getRenderOrigin() {
            return this.renderOrigin;
        }

        @Override // net.minecraft.client.RotatingSectionStorage.Value
        public long getSectionNode() {
            return this.sectionNode;
        }

        public long getNeighborSectionNode(final Direction direction) {
            return SectionPos.offset(this.sectionNode, direction);
        }

        public void resortTransparency() {
            SectionMesh sectionMesh = getSectionMesh();
            if (sectionMesh instanceof CompiledSectionMesh) {
                CompiledSectionMesh mesh = (CompiledSectionMesh) sectionMesh;
                ResortTransparencyTask task = new ResortTransparencyTask(this, mesh);
                this.currentResortTask.set(task);
                this.this$0.schedule(task);
            }
        }

        public boolean hasTranslucentGeometry() {
            return getSectionMesh().hasTranslucentGeometry();
        }

        public boolean hasCompileTaskScheduled() {
            return this.currentCompileTask.get() != null;
        }

        public boolean transparencyResortingScheduled() {
            return this.currentResortTask.get() != null;
        }

        private void cancelTasks() {
            CompileTask compileTask = this.currentCompileTask.getAndSet(null);
            if (compileTask != null) {
                compileTask.cancel();
            }
            ResortTransparencyTask resortTask = this.currentResortTask.getAndSet(null);
            if (resortTask != null) {
                resortTask.cancel();
            }
        }

        private SectionTask createCompileTask(final RenderSectionRegion region) {
            cancelTasks();
            boolean isRecompile = this.sectionMesh.get() != CompiledSectionMesh.UNCOMPILED;
            CompileTask task = new CompileTask(this, region, isRecompile);
            this.currentCompileTask.set(task);
            return task;
        }

        public void compileAsync(final RenderSectionRegion region) {
            SectionTask task = createCompileTask(region);
            this.this$0.schedule(task);
        }

        public void compileSync(final RenderSectionRegion region) {
            SectionTask task = createCompileTask(region);
            task.runTask(this.this$0.fixedBuffers);
        }

        private SectionMesh setSectionMesh(final SectionMesh sectionMesh) {
            SectionMesh oldMesh = this.sectionMesh.getAndSet(sectionMesh);
            this.this$0.onSectionMeshUpdate.accept(this);
            updateUploadTime();
            return oldMesh;
        }

        public void updateUploadTime() {
            if (this.uploadedTime == 0) {
                this.uploadedTime = Util.getMillis();
            }
        }

        private void releaseSectionMesh(final SectionMesh oldMesh) {
            oldMesh.close();
            for (SectionUberBuffers buffers : this.this$0.chunkUberBuffers.values()) {
                buffers.vertexBuffer.removeAllocation(oldMesh);
                buffers.indexBuffer.removeAllocation(oldMesh);
            }
        }

        private VertexSorting createVertexSorting(final SectionPos sectionPos, final Vec3 cameraPos) {
            return VertexSorting.byDistance((float) (cameraPos.x - sectionPos.minBlockX()), (float) (cameraPos.y - sectionPos.minBlockY()), (float) (cameraPos.z - sectionPos.minBlockZ()));
        }

        private void checkSectionMesh(final CompiledSectionMesh compiledSectionMesh) {
            ChunkSectionLayer[] values;
            boolean allBuffersUpdated = true;
            for (ChunkSectionLayer layer : ChunkSectionLayer.values()) {
                SectionMesh.SectionDraw draw = compiledSectionMesh.getSectionDraw(layer);
                if (draw != null) {
                    allBuffersUpdated = allBuffersUpdated & compiledSectionMesh.isIndexBufferUploaded(layer) & compiledSectionMesh.isVertexBufferUploaded(layer);
                }
            }
            if (allBuffersUpdated && this.sectionMesh.get() != compiledSectionMesh) {
                SectionMesh oldMesh = setSectionMesh(compiledSectionMesh);
                releaseSectionMesh(oldMesh);
            }
        }

        private void vertexBufferUploadCallback(final CompiledSectionMesh sectionMesh, final ChunkSectionLayer layer) {
            sectionMesh.setVertexBufferUploaded(layer);
            checkSectionMesh(sectionMesh);
        }

        private void indexBufferUploadCallback(final CompiledSectionMesh sectionMesh, final ChunkSectionLayer layer, final boolean sortedIndexBuffer) {
            sectionMesh.setIndexBufferUploaded(layer);
            if (!sortedIndexBuffer) {
                checkSectionMesh(sectionMesh);
            }
        }

        private boolean addSectionBuffersToUberBuffer(final ChunkSectionLayer layer, final CompiledSectionMesh key, final ByteBuffer vertexBuffer, final ByteBuffer indexBuffer) {
            boolean success = true;
            this.this$0.copyLock.lock();
            try {
                SectionMesh.SectionDraw draw = key.getSectionDraw(layer);
                if (draw != null) {
                    SectionUberBuffers sectionBuffers = this.this$0.chunkUberBuffers.get(layer);
                    if (!$assertionsDisabled && sectionBuffers == null) {
                        throw new AssertionError();
                    }
                    if (vertexBuffer != null) {
                        success = true & sectionBuffers.vertexBuffer.addAllocation(key, mesh -> {
                            vertexBufferUploadCallback(mesh, layer);
                        }, vertexBuffer);
                    }
                    if (indexBuffer != null) {
                        boolean sortedIndexBuffer = vertexBuffer == null;
                        success &= sectionBuffers.indexBuffer.addAllocation(key, mesh2 -> {
                            indexBufferUploadCallback(mesh2, layer, sortedIndexBuffer);
                        }, indexBuffer);
                    } else {
                        key.setIndexBufferUploaded(layer);
                    }
                }
                if (!success && RenderSystem.isOnRenderThread()) {
                    this.this$0.uploadTerrainBuffersToGpu();
                }
                return success;
            } finally {
                this.this$0.copyLock.unlock();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$CompileTask.class */
        public class CompileTask extends SectionTask {
            private final RenderSectionRegion region;
            private final long startTimeNs;
            final /* synthetic */ RenderSection this$1;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public CompileTask(final RenderSection this$1, final RenderSectionRegion region, final boolean isRecompile) {
                super(this$1, isRecompile);
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.region = region;
                this.startTimeNs = Util.getNanos();
            }

            @Override // net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.SectionTask
            public SectionTask.SectionTaskResult doTask(final SectionBufferBuilderPack buffers) {
                if (this.isCancelled) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                long sectionNode = this.this$1.sectionNode;
                SectionPos sectionPos = SectionPos.of(sectionNode);
                if (this.isCancelled) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                Vec3 cameraPos = this.this$1.this$0.cameraPosition.get();
                Zone ignored = Profiler.get().zone("Compile Section");
                try {
                    SectionCompiler.Results results = this.this$1.this$0.sectionCompiler.compile(sectionPos, this.region, this.this$1.createVertexSorting(sectionPos, cameraPos), buffers);
                    if (ignored != null) {
                        ignored.close();
                    }
                    TranslucencyPointOfView translucencyPointOfView = TranslucencyPointOfView.of(cameraPos, sectionNode);
                    CompiledSectionMesh compiledSectionMesh = new CompiledSectionMesh(translucencyPointOfView, results, this.startTimeNs);
                    if (results.renderedLayers.isEmpty()) {
                        SectionMesh oldMesh = this.this$1.setSectionMesh(results.blockEntities.isEmpty() ? CompiledSectionMesh.EMPTY : compiledSectionMesh);
                        this.this$1.this$0.copyLock.lock();
                        try {
                            this.this$1.releaseSectionMesh(oldMesh);
                            this.this$1.this$0.copyLock.unlock();
                            return SectionTask.SectionTaskResult.SUCCESSFUL;
                        } finally {
                        }
                    }
                    for (Map.Entry<ChunkSectionLayer, MeshData> entry : results.renderedLayers.entrySet()) {
                        MeshData meshData = entry.getValue();
                        boolean success = false;
                        while (!success) {
                            if (this.isCancelled) {
                                results.release();
                                this.this$1.this$0.copyLock.lock();
                                try {
                                    this.this$1.releaseSectionMesh(compiledSectionMesh);
                                    this.this$1.this$0.copyLock.unlock();
                                    return SectionTask.SectionTaskResult.CANCELLED;
                                } finally {
                                }
                            }
                            success = this.this$1.addSectionBuffersToUberBuffer(entry.getKey(), compiledSectionMesh, meshData.vertexBuffer(), meshData.indexBuffer());
                            if (!success && !RenderSystem.isOnRenderThread()) {
                                Thread.onSpinWait();
                            }
                        }
                        meshData.close();
                    }
                    return SectionTask.SectionTaskResult.SUCCESSFUL;
                } catch (Throwable th) {
                    if (ignored != null) {
                        try {
                            ignored.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }

            @Override // net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.SectionTask
            public void complete() {
                this.this$1.currentCompileTask.compareAndSet(this, null);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$ResortTransparencyTask.class */
        public class ResortTransparencyTask extends SectionTask {
            private final CompiledSectionMesh compiledSectionMesh;
            final /* synthetic */ RenderSection this$1;

            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            public ResortTransparencyTask(final RenderSection this$1, final CompiledSectionMesh compiledSectionMesh) {
                super(this$1, true);
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.compiledSectionMesh = compiledSectionMesh;
            }

            @Override // net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.SectionTask
            public SectionTask.SectionTaskResult doTask(final SectionBufferBuilderPack buffers) {
                if (this.isCancelled) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                MeshData.SortState state = this.compiledSectionMesh.getTransparencyState();
                if (state == null || this.compiledSectionMesh.isEmpty(ChunkSectionLayer.TRANSLUCENT)) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                Vec3 cameraPos = this.this$1.this$0.cameraPosition.get();
                long sectionNode = this.this$1.sectionNode;
                VertexSorting vertexSorting = this.this$1.createVertexSorting(SectionPos.of(sectionNode), cameraPos);
                TranslucencyPointOfView translucencyPointOfView = TranslucencyPointOfView.of(cameraPos, sectionNode);
                if (!this.compiledSectionMesh.isDifferentPointOfView(translucencyPointOfView) && !translucencyPointOfView.isAxisAligned()) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                ByteBufferBuilder.Result indexBuffer = state.buildSortedIndexBuffer(buffers.buffer(ChunkSectionLayer.TRANSLUCENT), vertexSorting);
                if (indexBuffer == null) {
                    return SectionTask.SectionTaskResult.CANCELLED;
                }
                boolean success = false;
                while (!success) {
                    if (this.isCancelled) {
                        indexBuffer.close();
                        return SectionTask.SectionTaskResult.CANCELLED;
                    }
                    success = this.this$1.addSectionBuffersToUberBuffer(ChunkSectionLayer.TRANSLUCENT, this.compiledSectionMesh, null, indexBuffer.byteBuffer());
                    if (!success && !RenderSystem.isOnRenderThread()) {
                        Thread.onSpinWait();
                    }
                }
                indexBuffer.close();
                this.compiledSectionMesh.setTranslucencyPointOfView(translucencyPointOfView);
                return SectionTask.SectionTaskResult.SUCCESSFUL;
            }

            @Override // net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection.SectionTask
            public void complete() {
                this.this$1.currentResortTask.compareAndSet(this, null);
            }
        }

        /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$SectionTask.class */
        public abstract class SectionTask {
            protected volatile boolean isCancelled;
            protected volatile boolean isCompleted;
            private final boolean isRecompile;
            final /* synthetic */ RenderSection this$1;

            /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection$SectionTask$SectionTaskResult.class */
            public enum SectionTaskResult {
                SUCCESSFUL,
                CANCELLED
            }

            protected abstract SectionTaskResult doTask(final SectionBufferBuilderPack buffers);

            protected abstract void complete();

            public SectionTask(final RenderSection this$1, final boolean isRecompile) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.isRecompile = isRecompile;
            }

            public final SectionTaskResult runTask(final SectionBufferBuilderPack buffers) {
                try {
                    return doTask(buffers);
                } finally {
                    this.isCompleted = true;
                    complete();
                }
            }

            public void cancel() {
                this.isCancelled = true;
            }

            public boolean isRecompile() {
                return this.isRecompile;
            }

            public BlockPos getRenderOrigin() {
                return this.this$1.renderOrigin;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/chunk/SectionRenderDispatcher$SectionUberBuffers.class */
    public static final class SectionUberBuffers extends Record {
        private final UberGpuBuffer<SectionMesh> vertexBuffer;
        private final UberGpuBuffer<SectionMesh> indexBuffer;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.chunk.SectionRenderDispatcher.SectionUberBuffers.equals(java.lang.Object):boolean");
        }

        private SectionUberBuffers(UberGpuBuffer<SectionMesh> vertexBuffer, UberGpuBuffer<SectionMesh> indexBuffer) {
            this.vertexBuffer = vertexBuffer;
            this.indexBuffer = indexBuffer;
        }

        public UberGpuBuffer<SectionMesh> vertexBuffer() {
            return this.vertexBuffer;
        }

        public UberGpuBuffer<SectionMesh> indexBuffer() {
            return this.indexBuffer;
        }
    }
}
