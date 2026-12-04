package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.nio.LongBuffer;
import java.util.OptionalDouble;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanGpuSampler.class */
public class VulkanGpuSampler implements GpuSampler, Destroyable {
    private final long vkSampler;
    private final VulkanDevice device;
    private final AddressMode addressModeU;
    private final AddressMode addressModeV;
    private final FilterMode minFilter;
    private final FilterMode magFilter;
    private final int maxAnisotropy;
    private final OptionalDouble maxLod;
    private boolean closed;

    public VulkanGpuSampler(final VulkanDevice device, final AddressMode addressModeU, final AddressMode addressModeV, final FilterMode minFilter, final FilterMode magFilter, final int maxAnisotropy, final OptionalDouble maxLod) {
        this.device = device;
        this.addressModeU = addressModeU;
        this.addressModeV = addressModeV;
        this.minFilter = minFilter;
        this.magFilter = magFilter;
        this.maxAnisotropy = maxAnisotropy;
        this.maxLod = maxLod;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkSamplerCreateInfo createInfo = VkSamplerCreateInfo.calloc(stack).sType$Default();
            createInfo.magFilter(VulkanConst.toVk(magFilter));
            createInfo.minFilter(VulkanConst.toVk(minFilter));
            createInfo.mipmapMode(maxLod.orElse(1000.0d) > 0.25d ? 1 : 0);
            createInfo.addressModeU(VulkanConst.toVk(addressModeU));
            createInfo.addressModeV(VulkanConst.toVk(addressModeV));
            createInfo.mipLodBias(0.0f);
            createInfo.maxLod(Math.max(0.25f, (float) maxLod.orElse(1000.0d)));
            createInfo.anisotropyEnable(maxAnisotropy > 1);
            createInfo.maxAnisotropy(maxAnisotropy);
            LongBuffer pointer = stack.callocLong(1);
            VulkanUtils.crashIfFailure(device, VK12.vkCreateSampler(device.vkDevice(), createInfo, (VkAllocationCallbacks) null, pointer), "Can't create sampler");
            this.vkSampler = pointer.get(0);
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

    @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
    public void destroy() {
        VK12.vkDestroySampler(this.device.vkDevice(), this.vkSampler, (VkAllocationCallbacks) null);
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public boolean isClosed() {
        return this.closed;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.device.createCommandEncoder().queueForDestroy(this);
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public AddressMode getAddressModeU() {
        return this.addressModeU;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public AddressMode getAddressModeV() {
        return this.addressModeV;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public FilterMode getMinFilter() {
        return this.minFilter;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public FilterMode getMagFilter() {
        return this.magFilter;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public int getMaxAnisotropy() {
        return this.maxAnisotropy;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuSampler
    public OptionalDouble getMaxLod() {
        return this.maxLod;
    }

    public long vkSampler() {
        return this.vkSampler;
    }
}
