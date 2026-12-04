package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.backend.common.BaseGpuTexture;
import java.nio.LongBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.util.vma.VmaAllocationInfo;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkBufferMemoryBarrier;
import org.lwjgl.vulkan.VkImageCreateInfo;
import org.lwjgl.vulkan.VkImageMemoryBarrier;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkMemoryBarrier;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuTexture.class */
public class VulkanGpuTexture extends BaseGpuTexture implements Destroyable {
    private final VulkanDevice device;
    private final long vkImage;
    private final long vmaAllocation;
    private boolean closed;
    private int views;

    public VulkanGpuTexture(final VulkanDevice device, final int usage, final String label, final GpuFormat format, final int width, final int height, final int depthOrLayers, final int mipLevels) {
        super(usage, label, format, width, height, depthOrLayers, mipLevels);
        this.closed = false;
        this.views = 0;
        this.device = device;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkImageCreateInfo imageCreateInfo = VkImageCreateInfo.calloc(stack).sType$Default();
            imageCreateInfo.imageType(1);
            imageCreateInfo.extent().set(width, height, 1);
            imageCreateInfo.mipLevels(mipLevels);
            imageCreateInfo.arrayLayers(depthOrLayers);
            imageCreateInfo.format(VulkanConst.toVk(format));
            imageCreateInfo.tiling(0);
            imageCreateInfo.initialLayout(0);
            imageCreateInfo.usage(VulkanConst.textureUsageToVk(usage, format));
            imageCreateInfo.sharingMode(0);
            imageCreateInfo.samples(1);
            imageCreateInfo.flags(VulkanUtils.hasAnyBit(usage, 16) ? 16 : 0);
            VmaAllocationCreateInfo allocationCreateInfo = VmaAllocationCreateInfo.calloc(stack);
            allocationCreateInfo.usage(8);
            LongBuffer imageHandlePtr = stack.callocLong(1);
            PointerBuffer allocationHandlePtr = stack.callocPointer(1);
            VulkanUtils.crashIfFailure(device, Vma.vmaCreateImage(device.vma(), imageCreateInfo, allocationCreateInfo, imageHandlePtr, allocationHandlePtr, (VmaAllocationInfo) null), "Failed to create image");
            this.vkImage = imageHandlePtr.get(0);
            this.vmaAllocation = allocationHandlePtr.get(0);
            VkImageMemoryBarrier.Buffer barrier = VkImageMemoryBarrier.calloc(1, stack).sType$Default();
            barrier.oldLayout(0);
            barrier.newLayout(1);
            barrier.srcAccessMask(0);
            barrier.dstAccessMask(98304);
            barrier.srcQueueFamilyIndex(-1);
            barrier.dstQueueFamilyIndex(-1);
            barrier.image(this.vkImage);
            VkImageSubresourceRange subresourceRange = barrier.subresourceRange();
            subresourceRange.aspectMask(VulkanConst.formatAspectMask(format));
            subresourceRange.baseMipLevel(0);
            subresourceRange.levelCount(getMipLevels());
            subresourceRange.baseArrayLayer(0);
            subresourceRange.layerCount(depthOrLayers);
            VK12.vkCmdPipelineBarrier(device.createCommandEncoder().objectInitCommandBuffer(), 1, 8192, 0, (VkMemoryBarrier.Buffer) null, (VkBufferMemoryBarrier.Buffer) null, barrier);
            device.instance().debug().setObjectName(device.vkDevice(), 10, this.vkImage, label);
            if (stack != null) {
                stack.close();
            }
            addViews();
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
        Vma.vmaDestroyImage(this.device.vma(), this.vkImage, this.vmaAllocation);
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        removeViews();
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public boolean isClosed() {
        return this.closed;
    }

    public void addViews() {
        this.views++;
    }

    public void removeViews() {
        this.views--;
        if (this.views < 0) {
            throw new IllegalStateException("Too many views removed from texture");
        }
        if (this.closed && this.views == 0) {
            this.device.createCommandEncoder().queueForDestroy(this);
        }
    }

    public long vkImage() {
        return this.vkImage;
    }
}
