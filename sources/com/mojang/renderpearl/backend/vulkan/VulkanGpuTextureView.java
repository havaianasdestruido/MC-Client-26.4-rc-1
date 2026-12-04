package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.backend.common.BaseGpuTextureView;
import java.nio.LongBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkImageViewCreateInfo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuTextureView.class */
public class VulkanGpuTextureView extends BaseGpuTextureView implements Destroyable {
    private final VulkanDevice device;
    private final long vkImageView;
    private boolean closed;

    /* JADX INFO: Access modifiers changed from: protected */
    public VulkanGpuTextureView(final VulkanDevice device, final VulkanGpuTexture texture, final int baseMipLevel, final int mipLevels) {
        super(texture, baseMipLevel, mipLevels);
        this.device = device;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            boolean isCubemap = (texture.usage() & 16) != 0;
            VkImageViewCreateInfo imageViewCreateInfo = VkImageViewCreateInfo.calloc(stack).sType$Default();
            imageViewCreateInfo.image(texture.vkImage());
            imageViewCreateInfo.viewType(isCubemap ? 3 : 1);
            imageViewCreateInfo.format(VulkanConst.toVk(texture.getFormat()));
            VkImageSubresourceRange subresourceRange = imageViewCreateInfo.subresourceRange();
            subresourceRange.aspectMask(VulkanConst.formatAspectMask(texture.getFormat()));
            subresourceRange.baseMipLevel(baseMipLevel);
            subresourceRange.levelCount(mipLevels);
            subresourceRange.baseArrayLayer(0);
            subresourceRange.layerCount(isCubemap ? 6 : 1);
            LongBuffer handlePtr = stack.callocLong(1);
            VulkanUtils.crashIfFailure(device, VK12.vkCreateImageView(device.vkDevice(), imageViewCreateInfo, (VkAllocationCallbacks) null, handlePtr), "Failed to create VkImageView");
            this.vkImageView = handlePtr.get(0);
            device.instance().debug().setObjectName(device.vkDevice(), 14, this.vkImageView, texture.getLabel());
            if (stack != null) {
                stack.close();
            }
            texture.addViews();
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
        VK12.vkDestroyImageView(this.device.vkDevice(), this.vkImageView, (VkAllocationCallbacks) null);
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.device.createCommandEncoder().queueForDestroy(this);
            texture().removeViews();
        }
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public boolean isClosed() {
        return this.closed;
    }

    @Override // com.mojang.renderpearl.backend.common.BaseGpuTextureView, com.mojang.renderpearl.api.textures.GpuTextureView
    public VulkanGpuTexture texture() {
        return (VulkanGpuTexture) super.texture();
    }

    public long vkImageView() {
        return this.vkImageView;
    }
}
