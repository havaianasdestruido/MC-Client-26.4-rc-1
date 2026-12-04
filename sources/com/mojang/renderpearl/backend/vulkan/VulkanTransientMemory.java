package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.TransientMemory;
import com.mojang.renderpearl.backend.util.TransientBlockAllocator;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.util.vma.VmaAllocationInfo;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkBufferCopy;
import org.lwjgl.vulkan.VkBufferCreateInfo;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkMemoryHeap;
import org.lwjgl.vulkan.VkMemoryType;
import org.lwjgl.vulkan.VkPhysicalDeviceMemoryProperties;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanTransientMemory.class */
public class VulkanTransientMemory implements TransientMemory, Destroyable {
    private static final long BLOCK_SIZE = 524288;
    private static final long MAX_CPU_ALIGNMENT = 16;
    private static final long MAX_GPU_ALIGNMENT;
    private static final int BUFFER_USAGE_BITS = 471;
    private final VulkanDevice device;
    private final VulkanCommandEncoder encoder;
    private final boolean useDeviceMemoryForMappedGpuStaging;
    private final TransientBlockAllocator<VulkanAllocation> stagingBlockAllocator;
    private final TransientBlockAllocator<VulkanAllocation> gpuBlockAllocator;
    private final TransientBlockAllocator<TransferPair> gpuMappedBlockAllocator;
    private final int expectedCpuMemoryHeap;
    private final int expectedGpuMemoryHeap;
    private VkCommandBuffer commandBuffer;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final TransientBlockAllocator<TransientBlockAllocator.Allocator.CpuBlock> cpuBlockAllocator = new TransientBlockAllocator<>(BLOCK_SIZE, MAX_CPU_ALIGNMENT, TransientBlockAllocator.Allocator.CpuBlock.memalloc());
    private final int[] memoryTypeToHeapMap = new int[32];
    private long submitIndex = 0;
    private boolean anyCommandRecorded = false;

    static {
        $assertionsDisabled = !VulkanTransientMemory.class.desiredAssertionStatus();
        MAX_GPU_ALIGNMENT = Long.highestOneBit(DynamicGraphMinFixedPoint.SOURCE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanTransientMemory$VulkanAllocation.class */
    public static final class VulkanAllocation extends Record implements TransientBlockAllocator.Allocator.Block {
        private final long vkBuffer;
        private final long vmaAllocation;
        private final long hostPtr;
        private final long size;
        private final boolean suboptimal;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.VulkanAllocation.equals(java.lang.Object):boolean");
        }

        private VulkanAllocation(long vkBuffer, long vmaAllocation, long hostPtr, long size, boolean suboptimal) {
            this.vkBuffer = vkBuffer;
            this.vmaAllocation = vmaAllocation;
            this.hostPtr = hostPtr;
            this.size = size;
            this.suboptimal = suboptimal;
        }

        public long vkBuffer() {
            return this.vkBuffer;
        }

        public long vmaAllocation() {
            return this.vmaAllocation;
        }

        public long hostPtr() {
            return this.hostPtr;
        }

        public long size() {
            return this.size;
        }

        @Override // com.mojang.renderpearl.backend.util.TransientBlockAllocator.Allocator.Block
        public boolean suboptimal() {
            return this.suboptimal;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanTransientMemory$TransferPair.class */
    public static final class TransferPair extends Record implements TransientBlockAllocator.Allocator.Block {
        private final VulkanAllocation cpu;
        private final VulkanAllocation gpu;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.TransferPair.equals(java.lang.Object):boolean");
        }

        private TransferPair(VulkanAllocation cpu, VulkanAllocation gpu) {
            this.cpu = cpu;
            this.gpu = gpu;
        }

        public VulkanAllocation cpu() {
            return this.cpu;
        }

        public VulkanAllocation gpu() {
            return this.gpu;
        }

        @Override // com.mojang.renderpearl.backend.util.TransientBlockAllocator.Allocator.Block
        public boolean suboptimal() {
            return this.cpu.suboptimal() || this.gpu.suboptimal();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public VulkanTransientMemory(final VulkanDevice device, final VulkanCommandEncoder encoder) {
        this.device = device;
        this.encoder = encoder;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkDevice vkDevice = device.vkDevice();
            VkPhysicalDeviceMemoryProperties memoryProperties = VkPhysicalDeviceMemoryProperties.calloc(stack);
            VK12.vkGetPhysicalDeviceMemoryProperties(vkDevice.getPhysicalDevice(), memoryProperties);
            int heapCount = memoryProperties.memoryHeapCount();
            int typeCount = memoryProperties.memoryTypeCount();
            for (int i = 0; i < typeCount; i++) {
                this.memoryTypeToHeapMap[i] = memoryProperties.memoryTypes(i).heapIndex();
            }
            int largestDeviceLocalHeapIndex = -1;
            long largestDeviceLocalHeapSize = -1;
            for (int i2 = 0; i2 < heapCount; i2++) {
                VkMemoryHeap heapProperties = memoryProperties.memoryHeaps(i2);
                if (VulkanUtils.hasAnyBit(heapProperties.flags(), 1) && heapProperties.size() >= largestDeviceLocalHeapSize) {
                    largestDeviceLocalHeapIndex = i2;
                    largestDeviceLocalHeapSize = heapProperties.size();
                }
            }
            if (!$assertionsDisabled && largestDeviceLocalHeapIndex == -1) {
                throw new AssertionError();
            }
            boolean largestHeapIsHostVisibleAndCoherent = false;
            int i3 = 0;
            while (true) {
                if (i3 >= typeCount) {
                    break;
                }
                VkMemoryType typeProperties = memoryProperties.memoryTypes(i3);
                if (typeProperties.heapIndex() == largestDeviceLocalHeapIndex && VulkanUtils.hasAllBits(typeProperties.propertyFlags(), 6)) {
                    largestHeapIsHostVisibleAndCoherent = true;
                    break;
                }
                i3++;
            }
            this.useDeviceMemoryForMappedGpuStaging = largestHeapIsHostVisibleAndCoherent;
            int selectedCpuHeap = -1;
            if (this.useDeviceMemoryForMappedGpuStaging) {
                selectedCpuHeap = largestDeviceLocalHeapIndex;
            } else {
                int i4 = 0;
                while (true) {
                    if (i4 >= typeCount) {
                        break;
                    }
                    VkMemoryType typeProperties2 = memoryProperties.memoryTypes(i4);
                    if (VulkanUtils.hasAllBits(typeProperties2.propertyFlags(), 6) && !VulkanUtils.hasAnyBit(memoryProperties.memoryHeaps(typeProperties2.heapIndex()).flags(), 1)) {
                        selectedCpuHeap = typeProperties2.heapIndex();
                        break;
                    }
                    i4++;
                }
            }
            if (selectedCpuHeap == -1) {
                throw new IllegalStateException("Could not select heap for CPU allocations");
            }
            this.expectedCpuMemoryHeap = selectedCpuHeap;
            this.expectedGpuMemoryHeap = largestDeviceLocalHeapIndex;
            if (stack != null) {
                stack.close();
            }
            this.stagingBlockAllocator = new TransientBlockAllocator<>(BLOCK_SIZE, MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(size -> {
                return allocateVulkanBlock(size, true);
            }, this::freeVulkanBlock));
            this.gpuBlockAllocator = new TransientBlockAllocator<>(BLOCK_SIZE, MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(size2 -> {
                return allocateVulkanBlock(size2, false);
            }, this::queueFreeVulkanBlock));
            this.gpuMappedBlockAllocator = new TransientBlockAllocator<>(BLOCK_SIZE, MAX_GPU_ALIGNMENT, TransientBlockAllocator.Allocator.create(this::allocateGpuMappedVulkanBlock, this::freeGpuMappedVulkanBlock), this::recordGpuMappedCopy);
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
    public void destroy() {
        this.cpuBlockAllocator.close();
        this.stagingBlockAllocator.close();
        this.gpuBlockAllocator.close();
        this.gpuMappedBlockAllocator.close();
    }

    public void beginSubmit() {
        if (!$assertionsDisabled && this.commandBuffer != null) {
            throw new AssertionError();
        }
        this.commandBuffer = this.encoder.allocateAndBeginTransientCommandBuffer();
        this.encoder.execute(this.commandBuffer);
        this.anyCommandRecorded = false;
    }

    public void endSubmit() {
        this.cpuBlockAllocator.rotate().run();
        VulkanCommandEncoder vulkanCommandEncoder = this.encoder;
        Runnable rotate = this.stagingBlockAllocator.rotate();
        Objects.requireNonNull(rotate);
        vulkanCommandEncoder.queueForDestroy(this::run);
        if (this.useDeviceMemoryForMappedGpuStaging) {
            VulkanCommandEncoder vulkanCommandEncoder2 = this.encoder;
            Runnable rotate2 = this.gpuBlockAllocator.rotate();
            Objects.requireNonNull(rotate2);
            vulkanCommandEncoder2.queueForDestroy(this::run);
        } else {
            this.gpuBlockAllocator.rotate().run();
        }
        this.gpuMappedBlockAllocator.rotate();
        if (!$assertionsDisabled && this.commandBuffer == null) {
            throw new AssertionError();
        }
        if (this.anyCommandRecorded) {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                VulkanCommandEncoder.memoryBarrier(this.commandBuffer, stack);
                if (stack != null) {
                    stack.close();
                }
            } catch (Throwable th) {
                if (stack != null) {
                    try {
                        stack.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        VK12.vkEndCommandBuffer(this.commandBuffer);
        this.commandBuffer = null;
        this.submitIndex++;
    }

    private void recordGpuMappedCopy(final TransferPair block) {
        if (block.cpu() == block.gpu()) {
            return;
        }
        if (!$assertionsDisabled && block.cpu().size != block.gpu().size) {
            throw new AssertionError();
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferCopy.Buffer region = VkBufferCopy.calloc(1, stack);
            region.srcOffset(0L);
            region.dstOffset(0L);
            region.size(block.cpu().size);
            if (!$assertionsDisabled && this.commandBuffer == null) {
                throw new AssertionError();
            }
            VK12.vkCmdCopyBuffer(this.commandBuffer, block.cpu().vkBuffer, block.gpu().vkBuffer, region);
            this.anyCommandRecorded = true;
            if (stack != null) {
                stack.close();
            }
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private VulkanAllocation allocateVulkanBlock(final long size, final boolean staging) {
        int expectedHeap;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferCreateInfo bufferCreateInfo = VkBufferCreateInfo.calloc(stack).sType$Default();
            bufferCreateInfo.size(size);
            bufferCreateInfo.usage((int) BUFFER_USAGE_BITS);
            bufferCreateInfo.sharingMode(0);
            bufferCreateInfo.pQueueFamilyIndices((IntBuffer) null);
            VmaAllocationCreateInfo allocCreateInfo = VmaAllocationCreateInfo.calloc(stack);
            if (!staging || this.useDeviceMemoryForMappedGpuStaging) {
                allocCreateInfo.usage(8);
                expectedHeap = this.expectedGpuMemoryHeap;
            } else {
                allocCreateInfo.usage(9);
                expectedHeap = this.expectedCpuMemoryHeap;
            }
            if (this.useDeviceMemoryForMappedGpuStaging || staging) {
                allocCreateInfo.requiredFlags(6);
                allocCreateInfo.flags(1024);
            }
            LongBuffer bufferPtr = stack.callocLong(1);
            PointerBuffer allocPtr = stack.callocPointer(1);
            VmaAllocationInfo allocationInfo = VmaAllocationInfo.calloc(stack);
            int result = Vma.vmaCreateBuffer(this.device.vma(), bufferCreateInfo, allocCreateInfo, bufferPtr, allocPtr, allocationInfo);
            VulkanUtils.crashIfFailure(this.device, result, "Failed to allocate VkBuffer");
            PointerBuffer hostPtrPtr = stack.callocPointer(1);
            if (staging || this.useDeviceMemoryForMappedGpuStaging) {
                VulkanUtils.crashIfFailure(this.device, Vma.vmaMapMemory(this.device.vma(), allocPtr.get(0), hostPtrPtr), "Failed to map buffer");
            }
            this.device.instance().debug().setObjectName(this.device.vkDevice(), 9, bufferPtr.get(0), "Vulkan Transient Memory Buffer");
            int allocatedHeap = this.memoryTypeToHeapMap[allocationInfo.memoryType()];
            VulkanAllocation vulkanAllocation = new VulkanAllocation(bufferPtr.get(0), allocPtr.get(0), hostPtrPtr.get(0), size, allocatedHeap != expectedHeap);
            if (stack != null) {
                stack.close();
            }
            return vulkanAllocation;
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void queueFreeVulkanBlock(final VulkanAllocation allocation) {
        this.encoder.queueForDestroy(() -> {
            freeVulkanBlock(allocation);
        });
    }

    private void freeVulkanBlock(final VulkanAllocation allocation) {
        Vma.vmaDestroyBuffer(this.device.vma(), allocation.vkBuffer, allocation.vmaAllocation);
    }

    private TransferPair allocateGpuMappedVulkanBlock(final long size) {
        if ($assertionsDisabled || size >= BLOCK_SIZE) {
            if ($assertionsDisabled || size >= this.gpuBlockAllocator.blockSize()) {
                if (this.useDeviceMemoryForMappedGpuStaging) {
                    TransientBlockAllocator.Allocation<VulkanAllocation> block = this.gpuBlockAllocator.allocate(size, MAX_CPU_ALIGNMENT, size, 1L);
                    if ($assertionsDisabled || block.offset() == 0) {
                        return new TransferPair(block.block(), block.block());
                    }
                    throw new AssertionError();
                } else if ($assertionsDisabled || size >= this.stagingBlockAllocator.blockSize()) {
                    TransientBlockAllocator.Allocation<VulkanAllocation> stagingBlock = this.stagingBlockAllocator.allocate(size, MAX_CPU_ALIGNMENT, size, 1L);
                    TransientBlockAllocator.Allocation<VulkanAllocation> gpuBlock = this.gpuBlockAllocator.allocate(size, MAX_CPU_ALIGNMENT, size, 1L);
                    return new TransferPair(stagingBlock.block(), gpuBlock.block());
                } else {
                    throw new AssertionError();
                }
            }
            throw new AssertionError();
        }
        throw new AssertionError();
    }

    private void freeGpuMappedVulkanBlock(final TransferPair allocations) {
    }

    @Override // com.mojang.renderpearl.api.buffers.TransientMemory
    public ByteBuffer allocateCpu(final long size, final long alignment, final long minimumAllocation, final long elementSize) {
        if ($assertionsDisabled || size <= 2147483647L) {
            TransientBlockAllocator.Allocation<TransientBlockAllocator.Allocator.CpuBlock> alloc = this.cpuBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            return MemoryUtil.memByteBuffer(alloc.block().address() + alloc.offset(), (int) alloc.size());
        }
        throw new AssertionError();
    }

    @Override // com.mojang.renderpearl.api.buffers.TransientMemory
    public GpuBufferSlice.MappedView allocateStaging(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
        if ($assertionsDisabled || size <= 2147483647L) {
            TransientBlockAllocator.Allocation<VulkanAllocation> alloc = this.stagingBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, alloc.block().vkBuffer, usage, (int) alloc.block().size, this.submitIndex);
            ByteBuffer cpuBuffer = MemoryUtil.memByteBuffer(alloc.block().hostPtr + alloc.offset(), (int) alloc.size());
            return new GpuBufferSlice.MappedView(new GpuBufferSlice(apiBuffer, alloc.offset(), alloc.size()), cpuBuffer, () -> {
            });
        }
        throw new AssertionError();
    }

    @Override // com.mojang.renderpearl.api.buffers.TransientMemory
    public GpuBufferSlice allocateGpu(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
        if ($assertionsDisabled || size <= 2147483647L) {
            TransientBlockAllocator.Allocation<VulkanAllocation> alloc = this.gpuBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, alloc.block().vkBuffer, usage, (int) alloc.block().size, this.submitIndex);
            return new GpuBufferSlice(apiBuffer, alloc.offset(), alloc.size());
        }
        throw new AssertionError();
    }

    @Override // com.mojang.renderpearl.api.buffers.TransientMemory
    public GpuBufferSlice.MappedView allocateGpuMapped(final long size, final long alignment, final int usage, final long minimumAllocation, final long elementSize) {
        if ($assertionsDisabled || size <= 2147483647L) {
            TransientBlockAllocator.Allocation<TransferPair> alloc = this.gpuMappedBlockAllocator.allocate(size, alignment, minimumAllocation, elementSize);
            TransientGpuBuffer apiBuffer = new TransientGpuBuffer(this, alloc.block().gpu().vkBuffer, usage, (int) alloc.block().gpu().size, this.submitIndex);
            ByteBuffer cpuBuffer = MemoryUtil.memByteBuffer(alloc.block().cpu().hostPtr + alloc.offset(), (int) alloc.size());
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
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanTransientMemory.multiUpload(java.util.List, long, int, boolean):java.util.List");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanTransientMemory$TransientGpuBuffer.class */
    public class TransientGpuBuffer extends VulkanGpuBuffer {
        private boolean closed;
        private final long bufferSubmitIndex;
        final /* synthetic */ VulkanTransientMemory this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public TransientGpuBuffer(final VulkanTransientMemory this$0, final long vkBuffer, final int usage, final int size, final long bufferSubmitIndex) {
            super(vkBuffer, usage, size);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.closed = false;
            this.bufferSubmitIndex = bufferSubmitIndex;
        }

        @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
        public void destroy() {
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public GpuBufferSlice.MappedView map(final long offset, final long length, final boolean read, final boolean write) {
            throw new IllegalStateException("Cannot map transient buffer");
        }

        @Override // com.mojang.renderpearl.api.buffers.GpuBuffer
        public boolean isClosed() {
            if (this.closed) {
                return true;
            }
            this.closed = this.bufferSubmitIndex < this.this$0.submitIndex;
            return this.closed;
        }

        @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            this.closed = true;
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
