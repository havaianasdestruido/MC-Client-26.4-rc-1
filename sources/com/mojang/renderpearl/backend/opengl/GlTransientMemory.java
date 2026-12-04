package com.mojang.renderpearl.backend.opengl;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.TransientMemory;
import com.mojang.renderpearl.backend.util.TransientBlockAllocator;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.util.Mth;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.lwjgl.opengl.ARBBufferStorage;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory.class */
public abstract class GlTransientMemory implements TransientMemory, UncheckedAutoCloseable {
    private static final long BLOCK_SIZE = 524288;
    private static final long MAX_CPU_ALIGNMENT = 16;
    private static final long MAX_GPU_ALIGNMENT;
    protected final GlDevice device;
    protected final GlCommandEncoder encoder;
    protected final DirectStateAccess dsa;
    protected final BufferStorage bufferStorage;
    protected final GlDebugLabel debugLabels;
    protected final GlHeuristics heuristics;
    private final TransientBlockAllocator<TransientBlockAllocator.Allocator.CpuBlock> cpuBlockAllocator = new TransientBlockAllocator<>(BLOCK_SIZE, MAX_CPU_ALIGNMENT, TransientBlockAllocator.Allocator.CpuBlock.memalloc());
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !GlTransientMemory.class.desiredAssertionStatus();
        MAX_GPU_ALIGNMENT = Long.highestOneBit(DynamicGraphMinFixedPoint.SOURCE);
    }

    GlTransientMemory(final GlDevice device, final GlCommandEncoder encoder) {
        this.device = device;
        this.encoder = encoder;
        this.dsa = device.directStateAccess();
        this.bufferStorage = device.getBufferStorage();
        this.debugLabels = device.debugLabels();
        this.heuristics = device.heuristics();
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
    }

    @Override // com.mojang.renderpearl.api.buffers.TransientMemory
    public ByteBuffer allocateCpu(final long size, final long alignment, final long minimumAllocation, final long elementSize) {
        if ($assertionsDisabled || size <= 2147483647L) {
            TransientBlockAllocator.Allocation<TransientBlockAllocator.Allocator.CpuBlock> alloc = this.cpuBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            return MemoryUtil.memByteBuffer(alloc.block().address() + alloc.offset(), (int) alloc.size());
        }
        throw new AssertionError();
    }

    public void rotate() {
        this.cpuBlockAllocator.rotate().run();
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$Fallback.class */
    static class Fallback extends GlTransientMemory {
        private final TransientBlockAllocator<GlAllocation> blockAllocator;

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$Fallback$GlAllocation.class */
        public static final class GlAllocation extends Record implements TransientBlockAllocator.Allocator.Block {
            private final GlBuffer glBuffer;
            private final long hostBuffer;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.toString():java.lang.String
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.toString():java.lang.String");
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.hashCode():int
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.equals(java.lang.Object):boolean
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.Fallback.GlAllocation.equals(java.lang.Object):boolean");
            }

            private GlAllocation(GlBuffer glBuffer, long hostBuffer) {
                this.glBuffer = glBuffer;
                this.hostBuffer = hostBuffer;
            }

            public GlBuffer glBuffer() {
                return this.glBuffer;
            }

            public long hostBuffer() {
                return this.hostBuffer;
            }

            @Override // com.mojang.renderpearl.backend.util.TransientBlockAllocator.Allocator.Block
            public boolean suboptimal() {
                return false;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public Fallback(final GlDevice device, final GlCommandEncoder encoder) {
            super(device, encoder);
            this.blockAllocator = new TransientBlockAllocator<>(GlTransientMemory.BLOCK_SIZE, GlTransientMemory.MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(this::allocateGlBlock, this::freeGlBlock));
        }

        @Override // com.mojang.renderpearl.backend.opengl.GlTransientMemory, com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            rotate();
        }

        @Override // com.mojang.renderpearl.backend.opengl.GlTransientMemory
        public void rotate() {
            this.blockAllocator.rotate().run();
        }

        private GlAllocation allocateGlBlock(final long size) {
            this.device.ensureCurrent();
            GlBuffer buffer = this.bufferStorage.createBuffer(this.device, this.heuristics, this.dsa, 40, size);
            this.debugLabels.applyLabel(buffer, () -> {
                return "OpenGL Transient Buffer";
            });
            long hostPtr = MemoryUtil.nmemAlloc(size);
            return new GlAllocation(buffer, hostPtr);
        }

        private void freeGlBlock(final GlAllocation allocation) {
            allocation.glBuffer.close();
            MemoryUtil.nmemFree(allocation.hostBuffer);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice.MappedView allocateStaging(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            TransientBlockAllocator.Allocation<GlAllocation> allocation = this.blockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            TransientGpuBuffer transientBuffer = new TransientGpuBuffer(this, this.device, allocation.block().glBuffer().handle(), usage, allocation.block().glBuffer().size());
            GpuBufferSlice slice = new GpuBufferSlice(transientBuffer, allocation.offset(), allocation.size());
            ByteBuffer hostBuffer = MemoryUtil.memByteBuffer(allocation.block().hostBuffer + allocation.offset(), (int) allocation.size());
            return new GpuBufferSlice.MappedView(slice, hostBuffer, () -> {
                this.device.ensureCurrent();
                this.dsa.bufferSubData(transientBuffer.handle(), slice.offset(), MemoryUtil.memByteBuffer(((GlAllocation) allocation.block()).hostBuffer + allocation.offset(), (int) allocation.size()), usage);
            });
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice allocateGpu(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            TransientBlockAllocator.Allocation<GlAllocation> allocation = this.blockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            TransientGpuBuffer transientBuffer = new TransientGpuBuffer(this, this.device, allocation.block().glBuffer().handle(), usage, allocation.block().glBuffer().size());
            return new GpuBufferSlice(transientBuffer, allocation.offset(), allocation.size());
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice.MappedView allocateGpuMapped(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            return allocateStaging(size, alignment, usage, minimumAllocation, elementSize);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice uploadStaging(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            return uploadGpu(data, alignment, usage, minimumAllocation, elementSize);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice uploadGpu(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            this.device.ensureCurrent();
            long totalSize = 0;
            for (int i = 0; i < data.size(); i++) {
                totalSize = Mth.roundToward(totalSize + data.get(i).remaining(), alignment);
            }
            GpuBufferSlice bufferSlice = allocateGpu(totalSize, alignment, usage);
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, ((GlBuffer) bufferSlice.buffer()).handle());
            long ptr = GL33C.nglMapBufferRange(target, bufferSlice.offset(), totalSize, 38);
            long offset = 0;
            for (int i2 = 0; i2 < data.size(); i2++) {
                ByteBuffer buffer = data.get(i2);
                MemoryUtil.memCopy(MemoryUtil.memAddress(buffer), ptr + offset, buffer.remaining());
                offset = Mth.roundToward(offset + buffer.remaining(), alignment);
            }
            GL33C.glUnmapBuffer(target);
            GL33C.glBindBuffer(target, 0);
            return bufferSlice;
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public List<GpuBufferSlice> multiUploadStaging(final List<ByteBuffer> data, final long alignment, final int usage) {
            return multiUploadGpu(data, alignment, usage);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public List<GpuBufferSlice> multiUploadGpu(final List<ByteBuffer> data, final long alignment, final int usage) {
            this.device.ensureCurrent();
            ReferenceArrayList<GpuBufferSlice> uploadedBuffers = new ReferenceArrayList<>();
            uploadedBuffers.size(data.size());
            IntArrayList sortedDataIndices = IntArrayList.toList(IntStream.range(0, data.size()));
            sortedDataIndices.sort(IntComparator.comparing(index -> {
                return Integer.valueOf(((ByteBuffer) data.get(index)).remaining());
            }));
            int target = GlUtil.selectBufferBindTarget(usage);
            while (!sortedDataIndices.isEmpty()) {
                boolean allocatedAnything = false;
                int i = sortedDataIndices.size() - 1;
                while (true) {
                    if (i < 0) {
                        break;
                    }
                    int bufferIndex = sortedDataIndices.getInt(i);
                    ByteBuffer currentBuffer = data.get(bufferIndex);
                    if (!this.blockAllocator.canAllocateInCurrentBlock(currentBuffer.remaining(), alignment)) {
                        i--;
                    } else {
                        sortedDataIndices.removeInt(i);
                        GpuBufferSlice bufferSlice = allocateGpu(currentBuffer.remaining(), alignment, usage);
                        uploadedBuffers.set(bufferIndex, bufferSlice);
                        GL33C.glBindBuffer(target, ((GlBuffer) bufferSlice.buffer()).handle());
                        long ptr = GL33C.nglMapBufferRange(target, bufferSlice.offset(), bufferSlice.length(), 38);
                        MemoryUtil.memCopy(MemoryUtil.memAddress(currentBuffer), ptr, bufferSlice.length());
                        GL33C.glUnmapBuffer(target);
                        allocatedAnything = true;
                        break;
                    }
                }
                if (!allocatedAnything) {
                    int bufferIndex2 = sortedDataIndices.popInt();
                    ByteBuffer currentBuffer2 = data.get(bufferIndex2);
                    GpuBufferSlice bufferSlice2 = allocateGpu(currentBuffer2.remaining(), alignment, usage);
                    uploadedBuffers.set(bufferIndex2, bufferSlice2);
                    GL33C.glBindBuffer(target, ((GlBuffer) bufferSlice2.buffer()).handle());
                    long ptr2 = GL33C.nglMapBufferRange(target, bufferSlice2.offset(), bufferSlice2.length(), 38);
                    MemoryUtil.memCopy(MemoryUtil.memAddress(currentBuffer2), ptr2, bufferSlice2.length());
                    GL33C.glUnmapBuffer(target);
                }
            }
            GL33C.glBindBuffer(target, 0);
            return uploadedBuffers;
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$PersistentMapping.class */
    static class PersistentMapping extends GlTransientMemory {
        private final TransientBlockAllocator<GlAllocation> stagingBlockAllocator;
        private final TransientBlockAllocator<GlAllocation> gpuBlockAllocator;
        private final TransientBlockAllocator<GlAllocation> gpuMappedBlockAllocator;
        private final Rotation[] rotations;
        static final /* synthetic */ boolean $assertionsDisabled;

        static {
            $assertionsDisabled = !GlTransientMemory.class.desiredAssertionStatus();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$PersistentMapping$GlAllocation.class */
        public static final class GlAllocation extends Record implements TransientBlockAllocator.Allocator.Block {
            private final int glBuffer;
            private final long hostPtr;
            private final long size;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.toString():java.lang.String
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.toString():java.lang.String");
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.hashCode():int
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.equals(java.lang.Object):boolean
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.GlAllocation.equals(java.lang.Object):boolean");
            }

            private GlAllocation(int glBuffer, long hostPtr, long size) {
                this.glBuffer = glBuffer;
                this.hostPtr = hostPtr;
                this.size = size;
            }

            public int glBuffer() {
                return this.glBuffer;
            }

            public long hostPtr() {
                return this.hostPtr;
            }

            public long size() {
                return this.size;
            }

            @Override // com.mojang.renderpearl.backend.util.TransientBlockAllocator.Allocator.Block
            public boolean suboptimal() {
                return false;
            }
        }

        /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$PersistentMapping$Rotation.class */
        private static final class Rotation extends Record implements Runnable {
            private final Runnable staging;
            private final Runnable gpu;
            private final Runnable gpuMapped;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.toString():java.lang.String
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.toString():java.lang.String");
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.hashCode():int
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.equals(java.lang.Object):boolean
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
                throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.Rotation.equals(java.lang.Object):boolean");
            }

            private Rotation(Runnable staging, Runnable gpu, Runnable gpuMapped) {
                this.staging = staging;
                this.gpu = gpu;
                this.gpuMapped = gpuMapped;
            }

            public Runnable staging() {
                return this.staging;
            }

            public Runnable gpu() {
                return this.gpu;
            }

            public Runnable gpuMapped() {
                return this.gpuMapped;
            }

            @Override // java.lang.Runnable
            public void run() {
                this.staging.run();
                this.gpu.run();
                this.gpuMapped.run();
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public PersistentMapping(final GlDevice device, final GlCommandEncoder encoder) {
            super(device, encoder);
            this.rotations = new Rotation[2];
            this.stagingBlockAllocator = new TransientBlockAllocator<>(GlTransientMemory.BLOCK_SIZE, GlTransientMemory.MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(size -> {
                return allocateGlBlock(size, true, true);
            }, this::freeGlBlock));
            this.gpuBlockAllocator = new TransientBlockAllocator<>(GlTransientMemory.BLOCK_SIZE, GlTransientMemory.MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(size2 -> {
                return allocateGlBlock(size2, false, false);
            }, this::freeGlBlock));
            this.gpuMappedBlockAllocator = new TransientBlockAllocator<>(GlTransientMemory.BLOCK_SIZE, GlTransientMemory.MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(size3 -> {
                return allocateGlBlock(size3, false, true);
            }, this::freeGlBlock));
        }

        @Override // com.mojang.renderpearl.backend.opengl.GlTransientMemory, com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            Rotation[] rotationArr;
            GL33C.glFinish();
            for (Rotation rotation : this.rotations) {
                if (rotation != null) {
                    rotation.run();
                }
            }
        }

        @Override // com.mojang.renderpearl.backend.opengl.GlTransientMemory
        public void rotate() {
            Rotation previousRotation = this.rotations[this.encoder.currentSubmitSlot()];
            this.rotations[this.encoder.currentSubmitSlot()] = new Rotation(this.stagingBlockAllocator.rotate(), this.gpuBlockAllocator.rotate(), this.gpuMappedBlockAllocator.rotate());
            if (previousRotation != null) {
                previousRotation.run();
            }
            super.rotate();
        }

        private GlAllocation allocateGlBlock(final long size, final boolean host, final boolean mapped) {
            long hostPtr;
            this.device.ensureCurrent();
            int glBuffer = this.dsa.createBuffer();
            int usageFlags = 0;
            if (host) {
                usageFlags = 0 | 512;
            }
            if (mapped) {
                usageFlags = usageFlags | 2 | 64 | 128;
            }
            GL33C.glBindBuffer((int) GlConst.GL_ARRAY_BUFFER, glBuffer);
            ARBBufferStorage.glBufferStorage((int) GlConst.GL_ARRAY_BUFFER, size, usageFlags);
            if (mapped) {
                hostPtr = GL33C.nglMapBufferRange((int) GlConst.GL_ARRAY_BUFFER, 0L, size, (int) InputConstants.KEY_LALT);
            } else {
                hostPtr = 0;
            }
            GL33C.glBindBuffer((int) GlConst.GL_ARRAY_BUFFER, 0);
            this.debugLabels.applyLabel(new TransientGpuBuffer(this, this.device, glBuffer, 0, size), () -> {
                return "OpenGL Transient Buffer";
            });
            return new GlAllocation(glBuffer, hostPtr, size);
        }

        private void freeGlBlock(final GlAllocation allocation) {
            GlStateManager._glDeleteBuffers(allocation.glBuffer);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice.MappedView allocateStaging(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            if ($assertionsDisabled || size <= 2147483647L) {
                TransientBlockAllocator.Allocation<GlAllocation> alloc = this.stagingBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
                TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, this.device, alloc.block().glBuffer, usage, (int) alloc.block().size);
                ByteBuffer cpuBuffer = MemoryUtil.memByteBuffer(alloc.block().hostPtr + alloc.offset(), (int) alloc.size());
                return new GpuBufferSlice.MappedView(new GpuBufferSlice(apiBuffer, alloc.offset(), alloc.size()), cpuBuffer, () -> {
                });
            }
            throw new AssertionError();
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice allocateGpu(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            if ($assertionsDisabled || size <= 2147483647L) {
                TransientBlockAllocator.Allocation<GlAllocation> alloc = this.gpuBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
                TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, this.device, alloc.block().glBuffer, usage, (int) alloc.block().size);
                return new GpuBufferSlice(apiBuffer, alloc.offset(), alloc.size());
            }
            throw new AssertionError();
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice.MappedView allocateGpuMapped(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            if ($assertionsDisabled || size <= 2147483647L) {
                TransientBlockAllocator.Allocation<GlAllocation> alloc = this.gpuMappedBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
                TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, this.device, alloc.block().glBuffer, usage, (int) alloc.block().size);
                ByteBuffer cpuBuffer = MemoryUtil.memByteBuffer(alloc.block().hostPtr + alloc.offset(), (int) alloc.size());
                return new GpuBufferSlice.MappedView(new GpuBufferSlice(apiBuffer, alloc.offset(), alloc.size()), cpuBuffer, () -> {
                });
            }
            throw new AssertionError();
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice uploadStaging(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            return upload(data, alignment, usage, minimumAllocation, elementSize, true);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public GpuBufferSlice uploadGpu(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
            return upload(data, alignment, usage, minimumAllocation, elementSize, false);
        }

        public GpuBufferSlice upload(final List<ByteBuffer> data, final long alignment, final int usage, final long minimumAllocation, final long elementSize, final boolean staging) {
            GpuBufferSlice.MappedView allocateGpuMapped;
            long totalSize = 0;
            for (ByteBuffer buffer : data) {
                totalSize = Mth.roundToward(totalSize + buffer.remaining(), alignment);
            }
            if (staging) {
                allocateGpuMapped = allocateStaging(totalSize, alignment, usage, minimumAllocation, elementSize);
            } else {
                allocateGpuMapped = allocateGpuMapped(totalSize, alignment, usage, minimumAllocation, elementSize);
            }
            GpuBufferSlice.MappedView mapped = allocateGpuMapped;
            try {
                long mappedPtr = MemoryUtil.memAddress(mapped.data());
                long offset = 0;
                for (ByteBuffer buffer2 : data) {
                    MemoryUtil.memCopy(MemoryUtil.memAddress(buffer2), mappedPtr + offset, Math.min(mapped.slice().length() - offset, buffer2.remaining()));
                    offset = Mth.roundToward(offset + buffer2.remaining(), alignment);
                    if (offset >= mapped.slice().length()) {
                        break;
                    }
                }
                GpuBufferSlice slice = mapped.slice();
                if (mapped != null) {
                    mapped.close();
                }
                return slice;
            } catch (Throwable th) {
                if (mapped != null) {
                    try {
                        mapped.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public List<GpuBufferSlice> multiUploadStaging(final List<ByteBuffer> data, final long alignment, final int usage) {
            return multiUpload(data, alignment, usage, true);
        }

        @Override // com.mojang.renderpearl.api.buffers.TransientMemory
        public List<GpuBufferSlice> multiUploadGpu(final List<ByteBuffer> data, final long alignment, final int usage) {
            return multiUpload(data, alignment, usage, false);
        }

        /* JADX WARN: Code restructure failed: missing block: B:15:0x0084, code lost:
            r0.removeInt(r17);
         */
        /* JADX WARN: Code restructure failed: missing block: B:16:0x008e, code lost:
            if (r12 == false) goto L59;
         */
        /* JADX WARN: Code restructure failed: missing block: B:17:0x0091, code lost:
            r0 = allocateStaging(r0.remaining(), r9, r11);
         */
        /* JADX WARN: Code restructure failed: missing block: B:18:0x00a1, code lost:
            r0 = allocateGpuMapped(r0.remaining(), r9, r11);
         */
        /* JADX WARN: Code restructure failed: missing block: B:19:0x00ae, code lost:
            r20 = r0;
         */
        /* JADX WARN: Code restructure failed: missing block: B:20:0x00b0, code lost:
            org.lwjgl.system.MemoryUtil.memCopy(r0, r20.data());
            r0.set(r0, r20.slice());
         */
        /* JADX WARN: Code restructure failed: missing block: B:21:0x00c9, code lost:
            if (r20 == null) goto L22;
         */
        /* JADX WARN: Code restructure failed: missing block: B:22:0x00cc, code lost:
            r20.close();
         */
        /* JADX WARN: Code restructure failed: missing block: B:23:0x00d4, code lost:
            r21 = move-exception;
         */
        /* JADX WARN: Code restructure failed: missing block: B:30:0x00ee, code lost:
            throw r21;
         */
        /* JADX WARN: Code restructure failed: missing block: B:31:0x00ef, code lost:
            r16 = true;
         */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public java.util.List<com.mojang.renderpearl.api.buffers.GpuBufferSlice> multiUpload(final java.util.List<java.nio.ByteBuffer> r8, final long r9, final int r11, final boolean r12) {
            /*
                Method dump skipped, instructions count: 363
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlTransientMemory.PersistentMapping.multiUpload(java.util.List, long, int, boolean):java.util.List");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlTransientMemory$TransientGpuBuffer.class */
    public class TransientGpuBuffer extends GlBuffer {
        private boolean closed;
        private final long bufferSubmitIndex;
        final /* synthetic */ GlTransientMemory this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        protected TransientGpuBuffer(final GlTransientMemory this$0, final GlDevice device, final int handle, final int usage, final long size) {
            super(device, usage, size, handle, true);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.closed = false;
            this.bufferSubmitIndex = this$0.encoder.currentSubmitIndex();
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public boolean isClosed() {
            if (this.closed) {
                return true;
            }
            this.closed = this.bufferSubmitIndex < this.this$0.encoder.currentSubmitIndex();
            return this.closed;
        }

        @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            this.closed = true;
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public GpuBufferSlice.MappedView map(final long offset, final long length, final boolean read, final boolean write) {
            throw new IllegalStateException("Cannot map Transient buffer");
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public GpuBufferSlice slice(final long offset, final long length) {
            throw new IllegalStateException("Cannot slice transient buffer");
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public GpuBufferSlice slice() {
            throw new IllegalStateException("Cannot slice transient buffer");
        }
    }
}
