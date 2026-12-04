package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import it.unimi.dsi.fastutil.longs.LongList;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVulkan;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.KHRSurface;
import org.lwjgl.vulkan.KHRSwapchain;
import org.lwjgl.vulkan.KHRSynchronization2;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDependencyInfo;
import org.lwjgl.vulkan.VkExtent2D;
import org.lwjgl.vulkan.VkImageBlit;
import org.lwjgl.vulkan.VkImageMemoryBarrier2;
import org.lwjgl.vulkan.VkImageSubresourceLayers;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkMemoryBarrier2;
import org.lwjgl.vulkan.VkOffset3D;
import org.lwjgl.vulkan.VkPresentInfoKHR;
import org.lwjgl.vulkan.VkQueue;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSurfaceCapabilitiesKHR;
import org.lwjgl.vulkan.VkSurfaceFormatKHR;
import org.lwjgl.vulkan.VkSwapchainCreateInfoKHR;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuSurface.class */
public class VulkanGpuSurface implements GpuSurfaceBackend {
    private static final int NO_CURRENT_IMAGE = -1;
    private final VulkanDevice device;
    private final VkQueue presentQueue;
    private final long surface;
    private final int swapchainImageFormat;
    private long swapchain;
    private int swapchainWidth;
    private int swapchainHeight;
    private final LongList swapchainImages = new LongArrayList();
    private final long[] acquireSemaphores = new long[2];
    private int currentAcquireSemaphore = 0;
    private long[] presentSemaphores = LongArrays.EMPTY_ARRAY;
    private int currentImageIndex = -1;
    private SurfaceException eatenException = null;
    private boolean swapchainSuboptimal;
    private boolean swapchainOutOfDate;
    private final Set<GpuSurface.PresentMode> supportedPresentModes;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !VulkanGpuSurface.class.desiredAssertionStatus();
    }

    public VulkanGpuSurface(final VulkanDevice device, final long windowHandle) {
        this.device = device;
        this.presentQueue = device.graphicsQueue().vkQueue();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            LongBuffer handlePtr = stack.longs(0L);
            if (!SDLVulkan.SDL_Vulkan_CreateSurface(windowHandle, device.vkDevice().getPhysicalDevice().getInstance(), (VkAllocationCallbacks) null, handlePtr)) {
                throw new IllegalStateException("Failed to create window surface: " + SDLError.SDL_GetError());
            }
            this.surface = handlePtr.get(0);
            IntBuffer countPtr = stack.callocInt(1);
            VulkanUtils.crashIfFailure(device, KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR(device.vkDevice().getPhysicalDevice(), this.surface, countPtr, (IntBuffer) null), "Failed to enumerate surface present modes");
            int presentModeCount = countPtr.get(0);
            IntBuffer presentModes = stack.callocInt(presentModeCount);
            VulkanUtils.crashIfFailure(device, KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR(device.vkDevice().getPhysicalDevice(), this.surface, countPtr, presentModes), "Failed to enumerate surface present modes");
            this.supportedPresentModes = Collections.unmodifiableSet(convertPresentModes(presentModes));
            IntBuffer formatCount = stack.callocInt(1);
            KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(device.vkDevice().getPhysicalDevice(), this.surface, formatCount, (VkSurfaceFormatKHR.Buffer) null);
            VkSurfaceFormatKHR.Buffer formatsBuffer = VkSurfaceFormatKHR.calloc(formatCount.get(0));
            KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(device.vkDevice().getPhysicalDevice(), this.surface, formatCount, formatsBuffer);
            this.swapchainImageFormat = pickSwapchainSurfaceFormat(formatsBuffer).format();
            MemoryUtil.memFree(formatsBuffer);
            VkSemaphoreCreateInfo semaphoreCreateInfo = VkSemaphoreCreateInfo.calloc(stack).sType$Default();
            LongBuffer semaphoreHandlePtr = stack.callocLong(1);
            for (int i = 0; i < this.acquireSemaphores.length; i++) {
                VulkanUtils.crashIfFailure(device, VK12.vkCreateSemaphore(device.vkDevice(), semaphoreCreateInfo, (VkAllocationCallbacks) null, semaphoreHandlePtr), "Failed to create VkSemaphore(binary)");
                this.acquireSemaphores[i] = semaphoreHandlePtr.get(0);
            }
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

    private Set<GpuSurface.PresentMode> convertPresentModes(final IntBuffer presentModes) {
        Set<GpuSurface.PresentMode> result = EnumSet.noneOf(GpuSurface.PresentMode.class);
        for (int i = 0; i < presentModes.limit(); i++) {
            int mode = presentModes.get(i);
            switch (mode) {
                case 0:
                    result.add(GpuSurface.PresentMode.IMMEDIATE);
                    break;
                case 1:
                    result.add(GpuSurface.PresentMode.MAILBOX);
                    break;
                case 2:
                    result.add(GpuSurface.PresentMode.FIFO);
                    break;
                case 3:
                    result.add(GpuSurface.PresentMode.FIFO_RELAXED);
                    break;
            }
        }
        return result;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public Collection<GpuSurface.PresentMode> supportedPresentModes() {
        return this.supportedPresentModes;
    }

    public VkSurfaceFormatKHR pickSwapchainSurfaceFormat(final VkSurfaceFormatKHR.Buffer formats) {
        Iterator it = formats.iterator();
        while (it.hasNext()) {
            VkSurfaceFormatKHR format = (VkSurfaceFormatKHR) it.next();
            if (format.colorSpace() == 0 && (format.format() == 37 || format.format() == 44)) {
                return format;
            }
        }
        throw new IllegalStateException("Could not find compatible swapchain format");
    }

    public static void throwIfFailure(final int result, final String message) throws SurfaceException {
        if (result < 0) {
            throw new SurfaceException(VulkanUtils.resultToString(result) + ": " + message);
        }
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        destroySwapchain();
        for (int i = 0; i < this.acquireSemaphores.length; i++) {
            VK12.vkDestroySemaphore(this.device.vkDevice(), this.acquireSemaphores[i], (VkAllocationCallbacks) null);
        }
        KHRSurface.vkDestroySurfaceKHR(this.device.instance().vkInstance(), this.surface, (VkAllocationCallbacks) null);
    }

    private void destroySwapchain() {
        if (this.swapchain == 0) {
            return;
        }
        this.device.graphicsQueue().waitIdle();
        KHRSwapchain.vkDestroySwapchainKHR(this.device.vkDevice(), this.swapchain, (VkAllocationCallbacks) null);
        for (int i = 0; i < this.presentSemaphores.length; i++) {
            VK12.vkDestroySemaphore(this.device.vkDevice(), this.presentSemaphores[i], (VkAllocationCallbacks) null);
        }
        this.presentSemaphores = LongArrays.EMPTY_ARRAY;
        this.swapchain = 0L;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isDXGI() {
        return false;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void configure(final GpuSurface.Configuration config) throws SurfaceException {
        destroySwapchain();
        try {
            MemoryStack stack = MemoryStack.stackPush();
            VkSurfaceCapabilitiesKHR surfaceCapabilities = VkSurfaceCapabilitiesKHR.calloc(stack);
            throwIfFailure(KHRSurface.vkGetPhysicalDeviceSurfaceCapabilitiesKHR(this.device.vkDevice().getPhysicalDevice(), this.surface, surfaceCapabilities), "Failed to get surface capabilities");
            VkExtent2D minExtent = surfaceCapabilities.minImageExtent();
            VkExtent2D maxExtent = surfaceCapabilities.maxImageExtent();
            if (config.width() < minExtent.width() || maxExtent.width() < config.width() || config.height() < minExtent.height() || maxExtent.height() < config.height()) {
                throw new SurfaceException(String.format(Locale.ROOT, "Requested swapchain extent (%d x %d) not within allowed extent: min(%d x %d) max(%d x %d)", Integer.valueOf(config.width()), Integer.valueOf(config.height()), Integer.valueOf(minExtent.width()), Integer.valueOf(minExtent.height()), Integer.valueOf(maxExtent.width()), Integer.valueOf(maxExtent.height())));
            }
            VkSwapchainCreateInfoKHR swapchainCreateInfo = VkSwapchainCreateInfoKHR.calloc(stack).sType$Default();
            swapchainCreateInfo.surface(this.surface);
            int currentPresentMode = VulkanConst.toVk(config.presentMode());
            swapchainCreateInfo.minImageCount(Math.max(3, surfaceCapabilities.minImageCount()));
            swapchainCreateInfo.imageFormat(this.swapchainImageFormat);
            swapchainCreateInfo.imageColorSpace(0);
            swapchainCreateInfo.imageExtent(VkExtent2D.calloc(stack).set(config.width(), config.height()));
            swapchainCreateInfo.imageArrayLayers(1);
            swapchainCreateInfo.imageUsage(2);
            swapchainCreateInfo.imageSharingMode(0);
            swapchainCreateInfo.preTransform(surfaceCapabilities.currentTransform());
            swapchainCreateInfo.compositeAlpha(1);
            swapchainCreateInfo.presentMode(currentPresentMode);
            swapchainCreateInfo.clipped(true);
            LongBuffer swapchainPtr = stack.callocLong(1);
            throwIfFailure(KHRSwapchain.vkCreateSwapchainKHR(this.device.vkDevice(), swapchainCreateInfo, (VkAllocationCallbacks) null, swapchainPtr), "Failed to create Swapchain");
            this.swapchain = swapchainPtr.get(0);
            IntBuffer imageCountPtr = stack.callocInt(1);
            throwIfFailure(KHRSwapchain.vkGetSwapchainImagesKHR(this.device.vkDevice(), this.swapchain, imageCountPtr, (LongBuffer) null), "Failed to get swapchain image count");
            int swapchainImageCount = imageCountPtr.get(0);
            LongBuffer swapchainImagesPtr = stack.callocLong(swapchainImageCount);
            throwIfFailure(KHRSwapchain.vkGetSwapchainImagesKHR(this.device.vkDevice(), this.swapchain, imageCountPtr, swapchainImagesPtr), "Failed to get swapchain images");
            this.swapchainImages.clear();
            for (int i = 0; i < swapchainImageCount; i++) {
                this.swapchainImages.add(swapchainImagesPtr.get(i));
            }
            this.presentSemaphores = new long[swapchainImageCount];
            VkSemaphoreCreateInfo semaphoreCreateInfo = VkSemaphoreCreateInfo.calloc(stack).sType$Default();
            LongBuffer semaphoreHandlePtr = stack.callocLong(1);
            for (int i2 = 0; i2 < this.presentSemaphores.length; i2++) {
                throwIfFailure(VK12.vkCreateSemaphore(this.device.vkDevice(), semaphoreCreateInfo, (VkAllocationCallbacks) null, semaphoreHandlePtr), "Failed to create VkSemaphore(binary)");
                this.presentSemaphores[i2] = semaphoreHandlePtr.get(0);
            }
            this.swapchainSuboptimal = false;
            this.swapchainOutOfDate = false;
            this.swapchainWidth = config.width();
            this.swapchainHeight = config.height();
            if (stack != null) {
                stack.close();
            }
        } catch (SurfaceException e) {
            this.swapchainSuboptimal = true;
            this.swapchainOutOfDate = true;
            throw e;
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isSuboptimal() {
        return this.swapchainSuboptimal;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void acquireNextTexture() throws SurfaceException {
        if (this.eatenException != null) {
            SurfaceException toThrow = this.eatenException;
            this.eatenException = null;
            throw new SurfaceException(toThrow);
        } else if (this.swapchainOutOfDate) {
            throw new IllegalStateException("Attempt to use out of date swapchain");
        } else {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                IntBuffer frameIndexPtr = stack.callocInt(1);
                frameIndexPtr.put(0, -1);
                this.currentAcquireSemaphore++;
                this.currentAcquireSemaphore %= this.acquireSemaphores.length;
                long acquireSemaphore = this.acquireSemaphores[this.currentAcquireSemaphore];
                int result = KHRSwapchain.vkAcquireNextImageKHR(this.device.vkDevice(), this.swapchain, 5000000000L, acquireSemaphore, 0L, frameIndexPtr);
                if (result == 2) {
                    this.swapchainSuboptimal = true;
                    this.swapchainOutOfDate = true;
                    throw new SurfaceException("Timed out whilst acquiring next image");
                }
                this.currentImageIndex = frameIndexPtr.get(0);
                if (result == -1000001004) {
                    this.swapchainSuboptimal = true;
                    this.swapchainOutOfDate = true;
                    throw new SurfaceException("Failed to acquire image, swapchain out of date");
                }
                if (result == 1000001003) {
                    this.swapchainSuboptimal = true;
                } else {
                    VulkanUtils.crashIfFailure(this.device, result, "Failed to acquire image");
                }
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
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void blitFromTexture(final CommandEncoderBackend commandEncoder, final GpuTextureView textureView) {
        if (this.swapchainOutOfDate) {
            throw new IllegalStateException("Attempt to use out of date swapchain");
        }
        if (!$assertionsDisabled && this.currentImageIndex == -1) {
            throw new AssertionError();
        }
        VulkanCommandEncoder vulkanCommandEncoder = (VulkanCommandEncoder) commandEncoder;
        VkCommandBuffer blitCommandBuffer = vulkanCommandEncoder.allocateAndBeginTransientCommandBuffer();
        long swapchainImage = this.swapchainImages.getLong(this.currentImageIndex);
        MemoryStack stack = MemoryStack.stackGet();
        MemoryStack push = stack.push();
        try {
            VkImageMemoryBarrier2.Buffer imageBarrier = VkImageMemoryBarrier2.calloc(1, stack).sType$Default();
            imageBarrier.srcStageMask(0L);
            imageBarrier.srcAccessMask(0L);
            imageBarrier.dstStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
            imageBarrier.dstAccessMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
            imageBarrier.oldLayout(0);
            imageBarrier.newLayout(7);
            imageBarrier.srcQueueFamilyIndex(-1);
            imageBarrier.dstQueueFamilyIndex(-1);
            imageBarrier.image(swapchainImage);
            VkImageSubresourceRange subresourceRange = imageBarrier.subresourceRange();
            subresourceRange.aspectMask(1);
            subresourceRange.baseMipLevel(0);
            subresourceRange.levelCount(1);
            subresourceRange.baseArrayLayer(0);
            subresourceRange.layerCount(1);
            VkDependencyInfo depinfo = VkDependencyInfo.calloc(stack).sType$Default();
            depinfo.pImageMemoryBarriers(imageBarrier);
            KHRSynchronization2.vkCmdPipelineBarrier2KHR(blitCommandBuffer, depinfo);
            if (push != null) {
                push.close();
            }
            push = stack.push();
            try {
                int copyWidth = Math.min(this.swapchainWidth, textureView.getWidth(0));
                int copyHeight = Math.min(this.swapchainHeight, textureView.getHeight(0));
                VkOffset3D.Buffer srcOffsets = VkOffset3D.calloc(2, stack);
                srcOffsets.x(0).y(0).z(0);
                srcOffsets.position(1);
                srcOffsets.x(copyWidth).y(copyHeight).z(1);
                srcOffsets.position(0);
                VkOffset3D.Buffer dstOffsets = VkOffset3D.calloc(2, stack);
                dstOffsets.x(0).y(copyHeight).z(0);
                dstOffsets.position(1);
                dstOffsets.x(copyWidth).y(0).z(1);
                dstOffsets.position(0);
                VkImageSubresourceLayers srcSubresource = VkImageSubresourceLayers.calloc(stack);
                srcSubresource.aspectMask(1);
                srcSubresource.mipLevel(textureView.baseMipLevel());
                srcSubresource.baseArrayLayer(0);
                srcSubresource.layerCount(1);
                VkImageSubresourceLayers dstSubresource = VkImageSubresourceLayers.calloc(stack);
                dstSubresource.aspectMask(1);
                dstSubresource.mipLevel(0);
                dstSubresource.baseArrayLayer(0);
                dstSubresource.layerCount(1);
                VkImageBlit.Buffer blitRegion = VkImageBlit.calloc(1, stack);
                blitRegion.srcSubresource(srcSubresource);
                blitRegion.srcOffsets(srcOffsets);
                blitRegion.dstSubresource(dstSubresource);
                blitRegion.dstOffsets(dstOffsets);
                VK12.vkCmdBlitImage(blitCommandBuffer, ((VulkanGpuTexture) textureView.texture()).vkImage(), 1, swapchainImage, 7, blitRegion, 0);
                if (push != null) {
                    push.close();
                }
                MemoryStack push2 = stack.push();
                try {
                    VkImageMemoryBarrier2.Buffer imageBarrier2 = VkImageMemoryBarrier2.calloc(1, stack).sType$Default();
                    imageBarrier2.srcStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    imageBarrier2.srcAccessMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    imageBarrier2.dstStageMask(65536L);
                    imageBarrier2.dstAccessMask(0L);
                    imageBarrier2.oldLayout(7);
                    imageBarrier2.newLayout(1000001002);
                    imageBarrier2.srcQueueFamilyIndex(-1);
                    imageBarrier2.dstQueueFamilyIndex(-1);
                    imageBarrier2.image(swapchainImage);
                    VkImageSubresourceRange subresourceRange2 = imageBarrier2.subresourceRange();
                    subresourceRange2.aspectMask(1);
                    subresourceRange2.baseMipLevel(0);
                    subresourceRange2.levelCount(1);
                    subresourceRange2.baseArrayLayer(0);
                    subresourceRange2.layerCount(1);
                    VkMemoryBarrier2.Buffer memoryBarrier = VkMemoryBarrier2.calloc(1, stack).sType$Default();
                    memoryBarrier.srcStageMask((long) NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                    memoryBarrier.srcAccessMask(2048L);
                    memoryBarrier.dstStageMask(65536L);
                    memoryBarrier.dstAccessMask(98304L);
                    VkDependencyInfo depinfo2 = VkDependencyInfo.calloc(stack).sType$Default();
                    depinfo2.pMemoryBarriers(memoryBarrier);
                    depinfo2.pImageMemoryBarriers(imageBarrier2);
                    KHRSynchronization2.vkCmdPipelineBarrier2KHR(blitCommandBuffer, depinfo2);
                    if (push2 != null) {
                        push2.close();
                    }
                    VulkanUtils.crashIfFailure(this.device, VK12.vkEndCommandBuffer(blitCommandBuffer), "Failed to end VkCommandBuffer");
                    vulkanCommandEncoder.waitSemaphore(this.acquireSemaphores[this.currentAcquireSemaphore], 0L, 65536L);
                    vulkanCommandEncoder.execute(blitCommandBuffer);
                    vulkanCommandEncoder.signalSemaphore(this.presentSemaphores[this.currentImageIndex], 0L, NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR);
                } finally {
                    if (push2 != null) {
                        try {
                            push2.close();
                        } catch (Throwable th) {
                            th.addSuppressed(th);
                        }
                    }
                }
            } finally {
            }
        } finally {
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void present() {
        if (this.swapchainOutOfDate) {
            throw new IllegalStateException("Attempt to use out of date swapchain");
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkPresentInfoKHR presentInfo = VkPresentInfoKHR.calloc(stack).sType$Default();
            presentInfo.pWaitSemaphores(stack.longs(this.presentSemaphores[this.currentImageIndex]));
            presentInfo.swapchainCount(1);
            presentInfo.pSwapchains(stack.longs(this.swapchain));
            presentInfo.pImageIndices(stack.ints(this.currentImageIndex));
            this.currentImageIndex = -1;
            int result = KHRSwapchain.vkQueuePresentKHR(this.presentQueue, presentInfo);
            if (result == -1000001004) {
                this.swapchainSuboptimal = true;
                this.swapchainOutOfDate = true;
                this.eatenException = new SurfaceException("Failed to present image, swapchain out of date");
            } else if (result == 1000001003) {
                this.swapchainSuboptimal = true;
            } else {
                VulkanUtils.crashIfFailure(this.device, result, "Failed to present image");
            }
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
}
