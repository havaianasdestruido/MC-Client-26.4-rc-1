package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.api.device.GpuDeviceLossException;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import com.mojang.renderpearl.backend.vulkan.init.VulkanFeature;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Set;
import net.minecraft.ExitCodes;
import net.minecraft.SystemReport;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkClearColorValue;
import org.lwjgl.vulkan.VkExtensionProperties;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanUtils.class */
public class VulkanUtils {
    public static final Set<DeviceUUID> KNOWN_PROBLEMATIC_DEVICES = Set.of();

    public static void throwIfFailure(final int result, final String message, final BackendCreationException.Reason reason) throws BackendCreationException {
        if (result < 0) {
            throw new BackendCreationException(resultToString(result) + ": " + message, reason);
        }
    }

    public static void crashIfFailure(final VulkanDevice device, final int result, final String message) {
        if (result < 0) {
            String error = resultToString(result) + ": " + message;
            if (result == -4) {
                List<CheckpointExtension.QueueCheckpoints> checkpoints = device.checkpointExtension().retrieveCheckpoints(true);
                throw new GpuDeviceLossException(error + "\n" + formatCheckpoints(checkpoints));
            }
            throw new IllegalStateException(error);
        }
    }

    public static String formatCheckpoints(final List<CheckpointExtension.QueueCheckpoints> queueCheckpoints) {
        StringBuilder result = new StringBuilder();
        for (CheckpointExtension.QueueCheckpoints queue : queueCheckpoints) {
            result.append("Queue 0x").append(Long.toHexString(queue.queue())).append('\n');
            for (CheckpointExtension.StageCheckpoint checkpoint : queue.checkpoints()) {
                result.append(' ').append(pipelineStageToString(checkpoint.stage())).append(" = ").append(checkpoint.type()).append(' ').append(checkpoint.label()).append('\n');
            }
        }
        return result.toString();
    }

    public static String pipelineStageToString(final long pipelineStage) {
        if (pipelineStage == 0) {
            return "NONE";
        }
        if (pipelineStage == 1) {
            return "TOP_OF_PIPE";
        }
        if (pipelineStage == 2) {
            return "DRAW_INDIRECT";
        }
        if (pipelineStage == 4) {
            return "VERTEX_INPUT";
        }
        if (pipelineStage == 8) {
            return "VERTEX_SHADER";
        }
        if (pipelineStage == 16) {
            return "TESSELLATION_CONTROL_SHADER";
        }
        if (pipelineStage == 32) {
            return "TESSELLATION_EVALUATION_SHADER";
        }
        if (pipelineStage == 64) {
            return "GEOMETRY_SHADER";
        }
        if (pipelineStage == 128) {
            return "FRAGMENT_SHADER";
        }
        if (pipelineStage == 256) {
            return "EARLY_FRAGMENT_TESTS";
        }
        if (pipelineStage == 512) {
            return "LATE_FRAGMENT_TESTS";
        }
        if (pipelineStage == 1024) {
            return "COLOR_ATTACHMENT_OUTPUT";
        }
        if (pipelineStage == 2048) {
            return "COMPUTE_SHADER";
        }
        if (pipelineStage == NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR) {
            return "TRANSFER";
        }
        if (pipelineStage == 8192) {
            return "BOTTOM_OF_PIPE";
        }
        if (pipelineStage == 16384) {
            return "HOST";
        }
        if (pipelineStage == 32768) {
            return "ALL_GRAPHICS";
        }
        if (pipelineStage == 65536) {
            return "ALL_COMMANDS";
        }
        if (pipelineStage == 131072) {
            return "COMMAND_PREPROCESS";
        }
        if (pipelineStage == 262144) {
            return "CONDITIONAL_RENDERING";
        }
        if (pipelineStage == 524288) {
            return "TASK_SHADER";
        }
        if (pipelineStage == SystemReport.BYTES_PER_MEBIBYTE) {
            return "MESH_SHADER";
        }
        if (pipelineStage == 2097152) {
            return "RAY_TRACING_SHADER";
        }
        if (pipelineStage == 4194304) {
            return "FRAGMENT_SHADING_RATE_ATTACHMENT";
        }
        if (pipelineStage == 8388608) {
            return "FRAGMENT_DENSITY_PROCESS";
        }
        if (pipelineStage == 16777216) {
            return "TRANSFORM_FEEDBACK";
        }
        if (pipelineStage == 33554432) {
            return "ACCELERATION_STRUCTURE_BUILD";
        }
        if (pipelineStage == 4294967296L) {
            return "COPY";
        }
        if (pipelineStage == 8589934592L) {
            return "RESOLVE";
        }
        if (pipelineStage == 17179869184L) {
            return "BLIT";
        }
        if (pipelineStage == 34359738368L) {
            return "CLEAR";
        }
        if (pipelineStage == 68719476736L) {
            return "INDEX_INPUT";
        }
        if (pipelineStage == 137438953472L) {
            return "VERTEX_ATTRIBUTE_INPUT";
        }
        if (pipelineStage == 274877906944L) {
            return "PRE_RASTERIZATION_SHADERS";
        }
        return "0x" + Long.toHexString(pipelineStage);
    }

    public static String resultToString(final int error) {
        switch (error) {
            case -1000257000:
                return "VK_ERROR_INVALID_OPAQUE_CAPTURE_ADDRESS";
            case -1000161000:
                return "VK_ERROR_FRAGMENTATION";
            case -1000072003:
                return "VK_ERROR_INVALID_EXTERNAL_HANDLE";
            case -1000069000:
                return "VK_ERROR_OUT_OF_POOL_MEMORY";
            case -1000001004:
                return "VK_ERROR_OUT_OF_DATE_KHR";
            case -1000000001:
                return "VK_ERROR_NATIVE_WINDOW_IN_USE_KHR";
            case -1000000000:
                return "VK_ERROR_SURFACE_LOST_KHR";
            case -13:
                return "VK_ERROR_UNKNOWN";
            case -12:
                return "VK_ERROR_FRAGMENTED_POOL";
            case -11:
                return "VK_ERROR_FORMAT_NOT_SUPPORTED";
            case -10:
                return "VK_ERROR_TOO_MANY_OBJECTS";
            case -9:
                return "VK_ERROR_INCOMPATIBLE_DRIVER";
            case ExitCodes.EXIT_CODE_CLIENT_WATCHDOG /* -8 */:
                return "VK_ERROR_FEATURE_NOT_PRESENT";
            case ExitCodes.EXIT_CODE_VERSION_PARSING_FAIL /* -7 */:
                return "VK_ERROR_EXTENSION_NOT_PRESENT";
            case ExitCodes.EXIT_CODE_CRASH_SHUTDOWN /* -6 */:
                return "VK_ERROR_LAYER_NOT_PRESENT";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_ARGUMENT_PARSE /* -5 */:
                return "VK_ERROR_MEMORY_MAP_FAILED";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_ARGUMENT_LIBRARY_LOAD /* -4 */:
                return "VK_ERROR_DEVICE_LOST";
            case ExitCodes.EXIT_CODE_CRASH_EARLY_NO_MODULES /* -3 */:
                return "VK_ERROR_INITIALIZATION_FAILED";
            case ExitCodes.EXIT_CODE_CRASH_WITHOUT_REPORT /* -2 */:
                return "VK_ERROR_OUT_OF_DEVICE_MEMORY";
            case -1:
                return "VK_ERROR_OUT_OF_HOST_MEMORY";
            case 0:
                return "VK_SUCCESS";
            case 1:
                return "VK_NOT_READY";
            case 2:
                return "VK_TIMEOUT";
            case 3:
                return "VK_EVENT_SET";
            case 4:
                return "VK_EVENT_RESET";
            case 5:
                return "VK_INCOMPLETE";
            case 1000001003:
                return "VK_SUBOPTIMAL_KHR";
            default:
                return "0x" + Integer.toHexString(error);
        }
    }

    public static boolean hasAllBits(final int bitfield, final int bitmask) {
        return (bitfield & bitmask) == bitmask;
    }

    public static boolean hasAllBits(final long bitfield, final long bitmask) {
        return (bitfield & bitmask) == bitmask;
    }

    public static boolean hasAnyBit(final int bitfield, final int bitmask) {
        return (bitfield & bitmask) != 0;
    }

    public static boolean hasAnyBit(final long bitfield, final long bitmask) {
        return (bitfield & bitmask) != 0;
    }

    public static boolean hasNoBit(final int bitfield, final int bitmask) {
        return (bitfield & bitmask) == 0;
    }

    public static boolean hasNoBit(final long bitfield, final long bitmask) {
        return (bitfield & bitmask) == 0;
    }

    public static boolean hasBit(final int bitfield, final int bitIndex) {
        return hasAnyBit(bitfield, 1 << bitIndex);
    }

    public static boolean hasBit(final long bitfield, final int bitIndex) {
        return hasAnyBit(bitfield, 1 << bitIndex);
    }

    public static VkClearColorValue putRGBA(final VkClearColorValue vkClearColor, final Vector4fc argb) {
        vkClearColor.float32(0, argb.x());
        vkClearColor.float32(1, argb.y());
        vkClearColor.float32(2, argb.z());
        vkClearColor.float32(3, argb.w());
        return vkClearColor;
    }

    public static Set<String> enumerateExtensions(final VkPhysicalDevice vkPhysicalDevice) throws BackendCreationException {
        ObjectOpenHashSet objectOpenHashSet = new ObjectOpenHashSet();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            IntBuffer extensionCount = stack.callocInt(1);
            throwIfFailure(VK12.vkEnumerateDeviceExtensionProperties(vkPhysicalDevice, (CharSequence) null, extensionCount, (VkExtensionProperties.Buffer) null), "Failed to get number of device extension properties", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            VkExtensionProperties.Buffer vkDeviceExtensions = VkExtensionProperties.calloc(extensionCount.get(0));
            throwIfFailure(VK12.vkEnumerateDeviceExtensionProperties(vkPhysicalDevice, (CharSequence) null, extensionCount, vkDeviceExtensions), "Failed to get extension properties", BackendCreationException.Reason.VULKAN_NO_DEVICE);
            vkDeviceExtensions.limit(extensionCount.get(0));
            for (int i = 0; i < vkDeviceExtensions.limit(); i++) {
                vkDeviceExtensions.position(i);
                objectOpenHashSet.add(vkDeviceExtensions.extensionNameString());
            }
            if (vkDeviceExtensions != null) {
                vkDeviceExtensions.close();
            }
            if (stack != null) {
                stack.close();
            }
            return objectOpenHashSet;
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

    public static VkPhysicalDeviceFeatures2 enumerateFeatures(final VkPhysicalDevice vkPhysicalDevice, final Set<VulkanFeature> features, final MemoryStack stack) {
        VkPhysicalDeviceFeatures2 deviceFeatures = VkPhysicalDeviceFeatures2.calloc(stack).sType$Default();
        for (VulkanFeature requiredDeviceFeature : features) {
            requiredDeviceFeature.struct().findOrCreateStructInPNextChain(deviceFeatures, stack);
        }
        VK12.vkGetPhysicalDeviceFeatures2(vkPhysicalDevice, deviceFeatures);
        return deviceFeatures;
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanUtils$DeviceUUID.class */
    public static final class DeviceUUID extends Record {
        private final int driverID;
        private final int vendorID;
        private final int deviceID;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.vulkan.VulkanUtils.DeviceUUID.equals(java.lang.Object):boolean");
        }

        public DeviceUUID(int driverID, int vendorID, int deviceID) {
            this.driverID = driverID;
            this.vendorID = vendorID;
            this.deviceID = deviceID;
        }

        public int driverID() {
            return this.driverID;
        }

        public int vendorID() {
            return this.vendorID;
        }

        public int deviceID() {
            return this.deviceID;
        }
    }
}
