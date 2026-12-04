package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.vertex.StagingBuffer;
import com.mojang.blaze3d.vertex.TlsfAllocator;
import com.mojang.datafixers.util.Pair;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.device.GpuDevice;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/UberGpuBuffer.class */
public class UberGpuBuffer<T> implements AutoCloseable {
    private final int bufferUsage;
    private final int heapSize;
    private final int alignSize;
    private final String name;
    private final StagingBuffer stagingBuffer;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final List<Pair<TlsfAllocator, UberGpuBufferHeap>> nodes = new ArrayList();
    private final Object2ObjectOpenHashMap<T, StagedAllocationEntry<? extends T>> stagedAllocations = new Object2ObjectOpenHashMap<>(32);
    private final ObjectOpenHashSet<T> skippedStagedAllocations = new ObjectOpenHashSet<>(32);
    private final Map<T, TlsfAllocator.Allocation> allocationMap = new HashMap(256);

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/UberGpuBuffer$UploadCallback.class */
    public interface UploadCallback<T> {
        void bufferHasBeenUploaded(T key);
    }

    static {
        $assertionsDisabled = !UberGpuBuffer.class.desiredAssertionStatus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/UberGpuBuffer$StagedAllocationEntry.class */
    public static final class StagedAllocationEntry<T> extends Record implements AutoCloseable {
        private final StagingBuffer.BufferHandle buffer;
        private final UploadCallback<T> callback;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.toString():java.lang.String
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.hashCode():int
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
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.equals(java.lang.Object):boolean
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
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.blaze3d.vertex.UberGpuBuffer.StagedAllocationEntry.equals(java.lang.Object):boolean");
        }

        private StagedAllocationEntry(StagingBuffer.BufferHandle buffer, UploadCallback<T> callback) {
            this.buffer = buffer;
            this.callback = callback;
        }

        public StagingBuffer.BufferHandle buffer() {
            return this.buffer;
        }

        public UploadCallback<T> callback() {
            return this.callback;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            this.buffer.close();
        }
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/UberGpuBuffer$UberGpuBufferHeap.class */
    public static class UberGpuBufferHeap extends TlsfAllocator.Heap {
        private final GpuBuffer gpuBuffer;

        public UberGpuBufferHeap(final long size, final GpuDevice gpuDevice, final int usage, final String name) {
            super(size);
            this.gpuBuffer = gpuDevice.createBuffer(() -> {
                return name;
            }, usage | 8 | 16, size);
        }
    }

    public UberGpuBuffer(final String name, final int bufferUsage, final int heapSize, final int alignSize, final StagingBuffer stagingBuffer) {
        this.name = "UberBuffer " + name;
        this.bufferUsage = bufferUsage;
        this.heapSize = heapSize;
        this.alignSize = alignSize;
        this.stagingBuffer = stagingBuffer;
    }

    public <U extends T> boolean addAllocation(final U allocationKey, final UploadCallback<U> callback, final ByteBuffer buffer) {
        StagingBuffer.BufferHandle handle = this.stagingBuffer.tryAppend(buffer);
        if (handle == null) {
            return false;
        }
        StagedAllocationEntry<U> entry = new StagedAllocationEntry<>(handle, callback);
        StagedAllocationEntry<? extends T> oldEntry = (StagedAllocationEntry) this.stagedAllocations.put(allocationKey, entry);
        if (oldEntry != null) {
            oldEntry.close();
            return true;
        }
        return true;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean uploadStagedAllocations(final GpuDevice gpuDevice, final StagingBuffer.Uploader uploader) {
        uploader.checkValidFor(this.stagingBuffer);
        ObjectIterator it = this.stagedAllocations.keySet().iterator();
        while (it.hasNext()) {
            freeAllocation(it.next());
        }
        boolean newHeapCreatedOrDestroyed = false;
        Zone zone = Profiler.get().zone("uploadStagedAllocations");
        try {
            ObjectIterator it2 = this.stagedAllocations.entrySet().iterator();
            while (it2.hasNext()) {
                Map.Entry<T, StagedAllocationEntry<? extends T>> entry = (Map.Entry) it2.next();
                StagedAllocationEntry<? extends T> staged = entry.getValue();
                long allocationSize = ((StagedAllocationEntry) staged).buffer.size();
                if (!this.skippedStagedAllocations.contains(entry.getKey())) {
                    TlsfAllocator.Allocation allocation = null;
                    for (Pair<TlsfAllocator, UberGpuBufferHeap> node : this.nodes) {
                        allocation = ((TlsfAllocator) node.getFirst()).allocate(allocationSize, this.alignSize);
                        if (allocation != null) {
                            break;
                        }
                    }
                    if (allocation == null) {
                        Zone zone2 = Profiler.get().zone("createNewHeap");
                        try {
                            if (!$assertionsDisabled && allocationSize > this.heapSize) {
                                throw new AssertionError();
                            }
                            String heapName = String.format(Locale.ROOT, "%s %d", this.name, Integer.valueOf(this.nodes.size()));
                            UberGpuBufferHeap newHeap = new UberGpuBufferHeap(this.heapSize, gpuDevice, this.bufferUsage, heapName);
                            TlsfAllocator newTlsfAllocator = new TlsfAllocator(newHeap);
                            this.nodes.add(new Pair<>(newTlsfAllocator, newHeap));
                            allocation = newTlsfAllocator.allocate(allocationSize, this.alignSize);
                            newHeapCreatedOrDestroyed = true;
                            if (zone2 != null) {
                                zone2.close();
                            }
                        } finally {
                            if (zone2 != null) {
                                try {
                                    zone2.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                        }
                    }
                    if (allocation != null) {
                        TlsfAllocator.Heap allocationHeap = allocation.getHeap();
                        GpuBuffer allocationDestBuffer = ((UberGpuBufferHeap) allocationHeap).gpuBuffer;
                        uploader.copyTo(((StagedAllocationEntry) staged).buffer, allocationDestBuffer, allocation.getOffsetFromHeap());
                        this.allocationMap.put(entry.getKey(), allocation);
                        runCallbackUnchecked(entry.getKey(), entry.getValue());
                        if (staged != null) {
                            staged.close();
                        }
                    } else if (staged != null) {
                        staged.close();
                    }
                } else if (staged != null) {
                    staged.close();
                }
            }
            this.stagedAllocations.clear();
            this.skippedStagedAllocations.clear();
            if (zone != null) {
                zone.close();
            }
            Iterator<Pair<TlsfAllocator, UberGpuBufferHeap>> iterator = this.nodes.iterator();
            while (true) {
                if (!iterator.hasNext()) {
                    break;
                }
                Pair<TlsfAllocator, UberGpuBufferHeap> node2 = iterator.next();
                if (((TlsfAllocator) node2.getFirst()).isCompletelyFree()) {
                    ((UberGpuBufferHeap) node2.getSecond()).gpuBuffer.close();
                    iterator.remove();
                    newHeapCreatedOrDestroyed = true;
                    break;
                }
            }
            return newHeapCreatedOrDestroyed;
        } catch (Throwable th2) {
            throw th2;
        }
    }

    private static <T, U extends T> void runCallbackUnchecked(final T key, final StagedAllocationEntry<U> value) {
        if (((StagedAllocationEntry) value).callback != null) {
            ((StagedAllocationEntry) value).callback.bufferHasBeenUploaded(key);
        }
    }

    public TlsfAllocator.Allocation getAllocation(final T allocationKey) {
        return this.allocationMap.get(allocationKey);
    }

    public void removeAllocation(final T allocationKey) {
        this.skippedStagedAllocations.add(allocationKey);
        freeAllocation(allocationKey);
    }

    private void freeAllocation(final T allocationKey) {
        TlsfAllocator.Allocation allocation = this.allocationMap.remove(allocationKey);
        if (allocation != null) {
            for (Pair<TlsfAllocator, UberGpuBufferHeap> node : this.nodes) {
                if (node.getSecond() == allocation.getHeap()) {
                    ((TlsfAllocator) node.getFirst()).free(allocation);
                    return;
                }
            }
        }
    }

    public GpuBuffer getGpuBuffer(final TlsfAllocator.Allocation allocation) {
        return ((UberGpuBufferHeap) allocation.getHeap()).gpuBuffer;
    }

    @VisibleForDebug
    public void printStatistics() {
        for (int i = 0; i < this.nodes.size(); i++) {
            Pair<TlsfAllocator, UberGpuBufferHeap> node = this.nodes.get(i);
            String heapName = String.format(Locale.ROOT, "%s %d", this.name, Integer.valueOf(i));
            ((TlsfAllocator) node.getFirst()).printAllocatorStatistics(heapName);
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.stagedAllocations.values().forEach((v0) -> {
            v0.close();
        });
        this.stagedAllocations.clear();
        this.allocationMap.clear();
        for (Pair<TlsfAllocator, UberGpuBufferHeap> node : this.nodes) {
            ((UberGpuBufferHeap) node.getSecond()).gpuBuffer.close();
        }
        this.nodes.clear();
    }
}
