package com.mojang.renderpearl.backend.vulkan;

import com.mojang.logging.LogUtils;
import java.lang.StackWalker;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.util.crypto.SigningCryptoUtils;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.EXTDebugUtils;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDebugUtilsLabelEXT;
import org.lwjgl.vulkan.VkDebugUtilsMessengerCallbackDataEXT;
import org.lwjgl.vulkan.VkDebugUtilsMessengerCreateInfoEXT;
import org.lwjgl.vulkan.VkDebugUtilsObjectNameInfoEXT;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanDebug.class */
public interface VulkanDebug {
    void chainCreateInfo(VkInstanceCreateInfo instanceCreateInfo, MemoryStack stack);

    void setup(VkInstance vkInstance);

    void setObjectName(VkDevice device, int objectType, long objectHandle, String label);

    void setObjectName(VkDevice device, int objectType, long objectHandle, Supplier<String> label);

    void beginDebugGroup(VkCommandBuffer buffer, Supplier<String> label);

    void endDebugGroup(VkCommandBuffer buffer);

    void destroy(VkInstance instance);

    boolean enabled();

    static VulkanDebug create(final int verbosity, final boolean wantsDebugLabels, final Set<String> availableExtensions, final Set<String> enabledExtensions) {
        if ((verbosity > 0 || wantsDebugLabels) && availableExtensions.contains("VK_EXT_debug_utils")) {
            enabledExtensions.add("VK_EXT_debug_utils");
            return new Enabled(verbosity, wantsDebugLabels);
        }
        return new Disabled();
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanDebug$Enabled.class */
    public static class Enabled implements VulkanDebug {
        public static final int MESSAGE_TYPE_BITMASK = 7;
        private final boolean wantsDebugLabels;
        private long messenger;
        private final int severityBitmask;
        private static final StackWalker STACK_WALKER = StackWalker.getInstance(Set.of(StackWalker.Option.RETAIN_CLASS_REFERENCE), 3);
        private static final Logger LOGGER = LogUtils.getLogger();
        private static final int[] DEBUG_LEVELS = {4096, 256, 16, 1};

        public Enabled(final int verbosity, final boolean wantsDebugLabels) {
            this.wantsDebugLabels = wantsDebugLabels;
            int severityBitmask = 0;
            if (verbosity > 0) {
                for (int i = 0; i < Math.min(verbosity, DEBUG_LEVELS.length); i++) {
                    severityBitmask |= DEBUG_LEVELS[i];
                }
            }
            this.severityBitmask = severityBitmask;
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void chainCreateInfo(final VkInstanceCreateInfo instanceCreateInfo, final MemoryStack stack) {
            if (this.severityBitmask > 0) {
                instanceCreateInfo.pNext(VkDebugUtilsMessengerCreateInfoEXT.calloc(stack).sType$Default().messageSeverity(this.severityBitmask).messageType(7).pfnUserCallback(this::onDebugMessage));
            }
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setup(final VkInstance vkInstance) {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                LongBuffer pointer = stack.callocLong(1);
                VkDebugUtilsMessengerCreateInfoEXT createInfo = VkDebugUtilsMessengerCreateInfoEXT.calloc(stack).sType$Default().messageSeverity(this.severityBitmask).messageType(7).pfnUserCallback(this::onDebugMessage);
                int result = EXTDebugUtils.vkCreateDebugUtilsMessengerEXT(vkInstance, createInfo, (VkAllocationCallbacks) null, pointer);
                if (result != 0) {
                    LOGGER.error("Error creating debug utils messenger: {}", VulkanUtils.resultToString(result));
                    if (stack != null) {
                        stack.close();
                        return;
                    }
                    return;
                }
                this.messenger = pointer.get(0);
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

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setObjectName(final VkDevice device, final int objectType, final long objectHandle, final String label) {
            if (!this.wantsDebugLabels) {
                return;
            }
            MemoryStack stack = MemoryStack.stackPush();
            try {
                ByteBuffer name = stack.UTF8(label);
                VkDebugUtilsObjectNameInfoEXT nameInfo = VkDebugUtilsObjectNameInfoEXT.calloc(stack).sType$Default().pObjectName(name).objectType(objectType).objectHandle(objectHandle);
                EXTDebugUtils.vkSetDebugUtilsObjectNameEXT(device, nameInfo);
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

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setObjectName(final VkDevice device, final int objectType, final long objectHandle, final Supplier<String> label) {
            if (!this.wantsDebugLabels) {
                return;
            }
            setObjectName(device, objectType, objectHandle, label.get());
        }

        private int onDebugMessage(final int messageSeverity, final int messageTypes, final long pCallbackData, final long pUserData) {
            VkDebugUtilsMessengerCallbackDataEXT callbackData = VkDebugUtilsMessengerCallbackDataEXT.create(pCallbackData);
            String message = callbackData.pMessageString();
            if ((messageSeverity & 16) != 0) {
                LOGGER.info("{}", message);
                return 0;
            } else if ((messageSeverity & 256) != 0) {
                LOGGER.warn("{}", message);
                return 0;
            } else if ((messageSeverity & 4096) != 0) {
                if (message != null && (message.contains("vkDestroyInstance") || message.contains("vkDestroyDevice"))) {
                    LOGGER.error("{}", message);
                    return 1;
                }
                String callStack = (String) STACK_WALKER.walk(s -> {
                    return (String) s.filter(frame -> {
                        return (frame.getDeclaringClass() == Enabled.class || frame.getDeclaringClass().getPackageName().startsWith("org.lwjgl")) ? false : true;
                    }).limit(5L).map(frame2 -> {
                        return "\t" + String.valueOf(frame2);
                    }).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR));
                });
                LOGGER.error("{}\n{}", message, callStack);
                return 1;
            } else {
                LOGGER.debug("{}", message);
                return 0;
            }
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void beginDebugGroup(final VkCommandBuffer buffer, final Supplier<String> label) {
            if (!this.wantsDebugLabels) {
                return;
            }
            MemoryStack stack = MemoryStack.stackPush();
            try {
                ByteBuffer name = stack.UTF8(label.get());
                VkDebugUtilsLabelEXT nameInfo = VkDebugUtilsLabelEXT.calloc(stack).sType$Default().pLabelName(name);
                EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(buffer, nameInfo);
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

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void endDebugGroup(final VkCommandBuffer buffer) {
            if (!this.wantsDebugLabels) {
                return;
            }
            EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(buffer);
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void destroy(final VkInstance instance) {
            if (this.messenger != 0) {
                EXTDebugUtils.vkDestroyDebugUtilsMessengerEXT(instance, this.messenger, (VkAllocationCallbacks) null);
            }
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public boolean enabled() {
            return true;
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanDebug$Disabled.class */
    public static class Disabled implements VulkanDebug {
        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void chainCreateInfo(final VkInstanceCreateInfo instanceCreateInfo, final MemoryStack stack) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setup(final VkInstance vkInstance) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setObjectName(final VkDevice device, final int objectType, final long objectHandle, final String label) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void setObjectName(final VkDevice device, final int objectType, final long objectHandle, final Supplier<String> label) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void beginDebugGroup(final VkCommandBuffer buffer, final Supplier<String> label) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void endDebugGroup(final VkCommandBuffer buffer) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public void destroy(final VkInstance instance) {
        }

        @Override // com.mojang.renderpearl.backend.vulkan.VulkanDebug
        public boolean enabled() {
            return false;
        }
    }
}
