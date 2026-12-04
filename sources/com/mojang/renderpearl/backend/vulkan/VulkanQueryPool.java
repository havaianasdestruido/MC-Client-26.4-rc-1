package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.commands.GpuQueryPool;
import java.nio.LongBuffer;
import java.util.OptionalLong;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkQueryPoolCreateInfo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanQueryPool.class */
public class VulkanQueryPool implements GpuQueryPool, Destroyable {
    private final VulkanDevice device;
    private final int size;
    private final long vkQueryPool;

    public VulkanQueryPool(final VulkanDevice device, final int size) {
        this.device = device;
        this.size = size;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkQueryPoolCreateInfo createInfo = VkQueryPoolCreateInfo.calloc(stack).sType$Default();
            createInfo.queryType(2);
            createInfo.queryCount(size);
            LongBuffer pointer = stack.callocLong(1);
            VulkanUtils.crashIfFailure(device, VK12.vkCreateQueryPool(device.vkDevice(), createInfo, (VkAllocationCallbacks) null, pointer), "Cannot create query pool");
            this.vkQueryPool = pointer.get(0);
            VK12.vkResetQueryPool(device.vkDevice(), this.vkQueryPool, 0, size);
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

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public int size() {
        return this.size;
    }

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public OptionalLong getValue(final int index) {
        return getValues(index, 1)[0];
    }

    @Override // com.mojang.renderpearl.api.commands.GpuQueryPool
    public OptionalLong[] getValues(final int index, final int count) {
        if (index + count > this.size) {
            throw new IndexOutOfBoundsException("getValues would read out-of-bounds for an array of " + count + " starting at " + index + ", when total size is " + this.size);
        }
        OptionalLong[] result = new OptionalLong[count];
        MemoryStack stack = MemoryStack.stackPush();
        try {
            LongBuffer values = stack.callocLong(2 * count);
            VulkanUtils.crashIfFailure(this.device, VK12.vkGetQueryPoolResults(this.device.vkDevice(), this.vkQueryPool, index, count, values, 16L, 5), "Cannot fetch query results");
            for (int i = 0; i < count; i++) {
                if (values.get((i * 2) + 1) != 0) {
                    result[i] = OptionalLong.of(values.get(i * 2));
                } else {
                    result[i] = OptionalLong.empty();
                }
            }
            if (stack != null) {
                stack.close();
            }
            return result;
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

    /* JADX INFO: Access modifiers changed from: protected */
    public long vkQueryPool() {
        return this.vkQueryPool;
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.device.createCommandEncoder().queueForDestroy(this);
    }

    @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
    public void destroy() {
        VK12.vkDestroyQueryPool(this.device.vkDevice(), this.vkQueryPool, (VkAllocationCallbacks) null);
    }
}
