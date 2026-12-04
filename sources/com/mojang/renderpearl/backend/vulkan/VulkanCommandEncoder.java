package com.mojang.renderpearl.backend.vulkan;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.TransientMemory;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanQueue;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.List;
import java.util.Objects;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRSynchronization2;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkBufferCopy;
import org.lwjgl.vulkan.VkBufferImageCopy;
import org.lwjgl.vulkan.VkClearColorValue;
import org.lwjgl.vulkan.VkClearDepthStencilValue;
import org.lwjgl.vulkan.VkClearValue;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkCommandBufferBeginInfo;
import org.lwjgl.vulkan.VkDependencyInfo;
import org.lwjgl.vulkan.VkFramebufferCreateInfo;
import org.lwjgl.vulkan.VkImageCopy;
import org.lwjgl.vulkan.VkImageSubresourceLayers;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkMemoryBarrier2;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderPassBeginInfo;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreTypeCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreWaitInfo;
import org.lwjgl.vulkan.VkSubpassBeginInfo;
import org.lwjgl.vulkan.VkSubpassEndInfoKHR;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanCommandEncoder.class */
public class VulkanCommandEncoder implements CommandEncoderBackend, Destroyable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_SUBMITS_IN_FLIGHT = 2;
    private final VulkanDevice device;
    private final VulkanTransientMemory transientMemory;
    private final long submitSemaphore;
    private final CheckpointExtension.CheckpointStorage checkpointStorage;
    private VulkanQueue.Submission submissionBuilder;
    private VkCommandBuffer currentInitCommandBuffer;
    private VkCommandBuffer currentCommandBuffer;
    private DescriptorPool currentDescriptorPool;
    private VulkanRenderPass currentRenderPass;
    private long currentSubmitIndex = 2;
    private long completedSubmitIndex = 0;
    private final DestructionQueue<Destroyable> destroyQueue = new DestructionQueue<>(2, (v0) -> {
        v0.destroy();
    });
    private final VulkanCommandPool[] commandPools = new VulkanCommandPool[2];
    private final ReferenceList<DescriptorPool> freeDescriptorPools = new ReferenceArrayList();

    public VulkanCommandEncoder(final VulkanDevice device) {
        this.device = device;
        this.transientMemory = new VulkanTransientMemory(device, this);
        MemoryStack baseStack = MemoryStack.stackGet();
        MemoryStack stack = baseStack.push();
        try {
            VkSemaphoreTypeCreateInfo semaphoreTypeCreateInfo = VkSemaphoreTypeCreateInfo.calloc(stack).sType$Default();
            semaphoreTypeCreateInfo.semaphoreType(1);
            semaphoreTypeCreateInfo.initialValue(this.currentSubmitIndex - 1);
            VkSemaphoreCreateInfo semaphoreCreateInfo = VkSemaphoreCreateInfo.calloc(stack).sType$Default();
            semaphoreCreateInfo.pNext(semaphoreTypeCreateInfo);
            LongBuffer semaphoreHandlePtr = stack.callocLong(1);
            VulkanUtils.crashIfFailure(device, VK12.vkCreateSemaphore(device.vkDevice(), semaphoreCreateInfo, (VkAllocationCallbacks) null, semaphoreHandlePtr), "Failed to create submit VkSemaphore");
            this.submitSemaphore = semaphoreHandlePtr.get(0);
            if (stack != null) {
                stack.close();
            }
            for (int i = 0; i < 2; i++) {
                this.commandPools[i] = new VulkanCommandPool(device, device.graphicsQueue());
            }
            this.checkpointStorage = device.checkpointExtension().createStorage(device, device.graphicsQueue(), 2);
            this.submissionBuilder = device.graphicsQueue().beginSubmit();
            this.transientMemory.beginSubmit();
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
        this.transientMemory.endSubmit();
        this.submissionBuilder.close();
        this.device.graphicsQueue().waitIdle();
        this.destroyQueue.close();
        this.transientMemory.destroy();
        this.destroyQueue.close();
        for (int i = 0; i < 2; i++) {
            this.commandPools[i].destroy();
        }
        if (this.currentDescriptorPool != null) {
            this.currentDescriptorPool.destroy();
        }
        this.freeDescriptorPools.forEach((v0) -> {
            v0.destroy();
        });
        VK12.vkDestroySemaphore(this.device.vkDevice(), this.submitSemaphore, (VkAllocationCallbacks) null);
    }

    public void queueForDestroy(final Destroyable destroyable) {
        this.destroyQueue.add(destroyable);
    }

    private VulkanCommandPool currentCommandPool() {
        return this.commandPools[(int) (this.currentSubmitIndex % 2)];
    }

    public VkCommandBuffer allocateAndBeginTransientCommandBuffer() {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkCommandBuffer commandBuffer = currentCommandPool().allocateBuffer();
            VkCommandBufferBeginInfo beginInfo = VkCommandBufferBeginInfo.calloc(stack).sType$Default();
            beginInfo.flags(1);
            VulkanUtils.crashIfFailure(this.device, VK12.vkBeginCommandBuffer(commandBuffer, beginInfo), "Failed to begin VkCommandBuffer");
            if (stack != null) {
                stack.close();
            }
            return commandBuffer;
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

    private VkCommandBuffer commandBuffer() {
        if (this.currentCommandBuffer != null) {
            return this.currentCommandBuffer;
        }
        if (this.currentRenderPass != null) {
            throw new IllegalStateException("Cannot start command buffer while inside RenderPass");
        }
        this.currentCommandBuffer = allocateAndBeginTransientCommandBuffer();
        return this.currentCommandBuffer;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public VkCommandBuffer objectInitCommandBuffer() {
        if (this.currentInitCommandBuffer != null) {
            return this.currentInitCommandBuffer;
        }
        this.currentInitCommandBuffer = allocateAndBeginTransientCommandBuffer();
        return this.currentInitCommandBuffer;
    }

    private void endCommandBuffer() {
        if (this.currentCommandBuffer == null && this.currentInitCommandBuffer == null) {
            return;
        }
        if (this.currentRenderPass != null) {
            throw new IllegalStateException("Cannot end command buffer while inside RenderPass");
        }
        if (this.currentInitCommandBuffer != null) {
            MemoryStack stack = MemoryStack.stackPush();
            try {
                memoryBarrier(this.currentInitCommandBuffer, stack);
                if (stack != null) {
                    stack.close();
                }
                VulkanUtils.crashIfFailure(this.device, VK12.vkEndCommandBuffer(this.currentInitCommandBuffer), "Failed to end VkCommandBuffer");
                this.submissionBuilder.executeCommands(this.currentInitCommandBuffer);
                this.currentInitCommandBuffer = null;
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
        if (this.currentCommandBuffer != null) {
            VulkanUtils.crashIfFailure(this.device, VK12.vkEndCommandBuffer(this.currentCommandBuffer), "Failed to end VkCommandBuffer");
            this.submissionBuilder.executeCommands(this.currentCommandBuffer);
            this.currentCommandBuffer = null;
        }
    }

    public void waitSemaphore(final long vkSemaphore, final long value, final long stageMask) {
        if (this.currentRenderPass != null) {
            throw new IllegalStateException("Cannot add semaphore operation while inside RenderPass");
        }
        endCommandBuffer();
        this.submissionBuilder.waitSemaphore(vkSemaphore, value, stageMask);
    }

    public void execute(final VkCommandBuffer commandBuffer) {
        if (this.currentRenderPass != null) {
            throw new IllegalStateException("Cannot execute command buffer while inside RenderPass");
        }
        endCommandBuffer();
        this.submissionBuilder.executeCommands(commandBuffer);
    }

    public void signalSemaphore(final long vkSemaphore, final long value, final long stageMask) {
        if (this.currentRenderPass != null) {
            throw new IllegalStateException("Cannot add semaphore operation while inside RenderPass");
        }
        endCommandBuffer();
        this.submissionBuilder.signalSemaphore(vkSemaphore, value, stageMask);
    }

    private void memoryBarrier(final MemoryStack stack) {
        memoryBarrier(commandBuffer(), stack);
    }

    public static void memoryBarrier(final VkCommandBuffer commandBuffer, final MemoryStack stack) {
        VkMemoryBarrier2.Buffer memoryBarrier = VkMemoryBarrier2.calloc(1, stack).sType$Default();
        memoryBarrier.srcStageMask(65536L);
        memoryBarrier.srcAccessMask(98304L);
        memoryBarrier.dstStageMask(65536L);
        memoryBarrier.dstAccessMask(98304L);
        VkDependencyInfo depInfo = VkDependencyInfo.calloc(stack).sType$Default();
        depInfo.pMemoryBarriers(memoryBarrier);
        KHRSynchronization2.vkCmdPipelineBarrier2KHR(commandBuffer, depInfo);
    }

    private DescriptorPool descriptorPool() {
        if (this.currentDescriptorPool == null) {
            if (this.freeDescriptorPools.isEmpty()) {
                this.freeDescriptorPools.add(new DescriptorPool(this.device));
            }
            this.currentDescriptorPool = (DescriptorPool) this.freeDescriptorPools.removeLast();
        }
        return this.currentDescriptorPool;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public long allocateDescriptorSet(final long setLayout) {
        long attemptedSet = descriptorPool().allocateSet(setLayout);
        if (attemptedSet != 0) {
            return attemptedSet;
        }
        DescriptorPool oldPool = descriptorPool();
        queueForDestroy(() -> {
            oldPool.reset();
            this.freeDescriptorPools.add(oldPool);
        });
        this.currentDescriptorPool = null;
        long attemptedSet2 = descriptorPool().allocateSet(setLayout);
        if (attemptedSet2 != 0) {
            return attemptedSet2;
        }
        throw new IllegalStateException("Failed to allocate descriptor set from new pool");
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void submit() {
        endCommandBuffer();
        this.transientMemory.endSubmit();
        signalSemaphore(this.submitSemaphore, this.currentSubmitIndex, 65536L);
        if (this.currentDescriptorPool != null) {
            DescriptorPool oldPool = this.currentDescriptorPool;
            queueForDestroy(() -> {
                oldPool.reset();
                this.freeDescriptorPools.add(oldPool);
            });
        }
        this.currentDescriptorPool = null;
        this.submissionBuilder.close();
        this.submissionBuilder = this.device.graphicsQueue().beginSubmit();
        this.currentSubmitIndex++;
        if (!awaitSubmitCompletion(this.currentSubmitIndex - 2, 5000000000L)) {
            LOGGER.warn("Timeout whilst waiting for submit completion; checking again!");
            if (!awaitSubmitCompletion(this.currentSubmitIndex - 2, 1000000000L)) {
                List<CheckpointExtension.QueueCheckpoints> checkpoints = this.device.checkpointExtension().retrieveCheckpoints(false);
                throw new IllegalStateException("6s timeout reached when waiting for VK semaphore: " + VulkanUtils.formatCheckpoints(checkpoints));
            }
        }
        currentCommandPool().reset();
        this.destroyQueue.rotate();
        this.checkpointStorage.rotate();
        this.transientMemory.beginSubmit();
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public TransientMemory transientMemory() {
        return this.transientMemory;
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public RenderPassBackend createRenderPass(final RenderPassDescriptor descriptor) {
        this.device.instance().debug().beginDebugGroup(commandBuffer(), descriptor.label());
        this.checkpointStorage.recordCheckpoint(commandBuffer(), CheckpointExtension.CheckpointType.BEGIN_RENDER_PASS, descriptor.label());
        MemoryStack stack = MemoryStack.stackPush();
        try {
            int width = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getWidth(0);
            int height = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getHeight(0);
            VkRect2D vkRenderArea = VkRect2D.calloc(stack);
            RenderPass.RenderArea renderArea = descriptor.renderArea();
            vkRenderArea.extent().set(renderArea.width(), renderArea.height());
            vkRenderArea.offset().set(renderArea.x(), renderArea.y());
            LongBuffer attachments = stack.callocLong(descriptor.attachments().size());
            VkClearValue.Buffer clearValues = VkClearValue.calloc(descriptor.attachments().size(), stack);
            for (int attachmentIndex = 0; attachmentIndex < descriptor.attachments().size(); attachmentIndex++) {
                RenderPassDescriptor.Attachment attachment = descriptor.attachments().get(attachmentIndex);
                attachments.put(attachmentIndex, ((VulkanGpuTextureView) attachment.textureView()).vkImageView());
                if (attachment.clearValue() != null) {
                    VkClearValue clearValue = clearValues.get(attachmentIndex);
                    GpuFormat format = attachment.textureView().texture().getFormat();
                    if (format.hasColorAspect()) {
                        VkClearColorValue vkColorClear = clearValue.color();
                        VulkanUtils.putRGBA(vkColorClear, attachment.clearValue().color());
                    }
                    if (format.hasDepthAspect() || format.hasStencilAspect()) {
                        VkClearDepthStencilValue depthStencilClear = clearValue.depthStencil();
                        depthStencilClear.depth(attachment.clearValue().depth());
                        depthStencilClear.stencil(attachment.clearValue().stencil());
                    }
                }
            }
            long renderPass = this.device.renderpassCache().getRenderPass(descriptor.layout(), descriptor.attachments());
            VkFramebufferCreateInfo framebufferCreateInfo = VkFramebufferCreateInfo.calloc(stack).sType$Default();
            framebufferCreateInfo.renderPass(renderPass);
            framebufferCreateInfo.pAttachments(attachments);
            framebufferCreateInfo.width(width);
            framebufferCreateInfo.height(height);
            framebufferCreateInfo.layers(1);
            LongBuffer framebufferReturn = stack.callocLong(1);
            VulkanUtils.crashIfFailure(this.device, VK12.vkCreateFramebuffer(this.device.vkDevice(), framebufferCreateInfo, (VkAllocationCallbacks) null, framebufferReturn), "Failed to create VkFramebuffer");
            long framebuffer = framebufferReturn.get(0);
            queueForDestroy(() -> {
                VK12.vkDestroyFramebuffer(this.device.vkDevice(), framebuffer, (VkAllocationCallbacks) null);
            });
            VkRenderPassBeginInfo beginInfo = VkRenderPassBeginInfo.calloc(stack).sType$Default();
            beginInfo.renderPass(renderPass);
            beginInfo.framebuffer(framebuffer);
            beginInfo.renderArea(vkRenderArea);
            beginInfo.pClearValues(clearValues);
            VkSubpassBeginInfo subpassBeginInfo = VkSubpassBeginInfo.calloc(stack).sType$Default();
            subpassBeginInfo.contents(0);
            VK12.vkCmdBeginRenderPass2(commandBuffer(), beginInfo, subpassBeginInfo);
            this.currentRenderPass = new VulkanRenderPass(this.device, this, commandBuffer(), this.checkpointStorage, renderArea, width, height, descriptor.label());
            if (stack != null) {
                stack.close();
            }
            return this.currentRenderPass;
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void submitRenderPass() {
        if (this.currentRenderPass == null) {
            throw new IllegalStateException("Cannot submit a renderpass if one hasn't been started!");
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkSubpassEndInfoKHR endInfo = VkSubpassEndInfoKHR.calloc(stack).sType$Default();
            VK12.vkCmdEndRenderPass2(commandBuffer(), endInfo);
            if (stack != null) {
                stack.close();
            }
            this.device.instance().debug().endDebugGroup(commandBuffer());
            this.checkpointStorage.recordCheckpoint(commandBuffer(), CheckpointExtension.CheckpointType.END_RENDER_PASS, this.currentRenderPass.getLabel());
            this.currentRenderPass = null;
            stack = MemoryStack.stackPush();
            try {
                memoryBarrier(stack);
                if (stack != null) {
                    stack.close();
                }
            } finally {
            }
        } finally {
        }
    }

    private void clearColorTextureUnsynced(final MemoryStack stack, final GpuTexture colorTexture, final Vector4fc clearColor) {
        VkClearColorValue vkClearColor = VulkanUtils.putRGBA(VkClearColorValue.calloc(stack), clearColor);
        VkImageSubresourceRange subresourceRange = VkImageSubresourceRange.calloc(stack);
        subresourceRange.baseMipLevel(0);
        subresourceRange.levelCount(colorTexture.getMipLevels());
        subresourceRange.baseArrayLayer(0);
        subresourceRange.layerCount(1);
        subresourceRange.aspectMask(1);
        VK12.vkCmdClearColorImage(commandBuffer(), ((VulkanGpuTexture) colorTexture).vkImage(), 1, vkClearColor, subresourceRange);
    }

    public void clearDepthTextureUnsynced(final MemoryStack stack, final GpuTexture depthTexture, final double clearDepth) {
        VkClearDepthStencilValue vkClearDepth = VkClearDepthStencilValue.calloc(stack).depth((float) clearDepth);
        VkImageSubresourceRange subresourceRange = VkImageSubresourceRange.calloc(stack);
        subresourceRange.baseMipLevel(0);
        subresourceRange.levelCount(depthTexture.getMipLevels());
        subresourceRange.baseArrayLayer(0);
        subresourceRange.layerCount(1);
        subresourceRange.aspectMask(2);
        VK12.vkCmdClearDepthStencilImage(commandBuffer(), ((VulkanGpuTexture) depthTexture).vkImage(), 1, vkClearDepth, subresourceRange);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearColorTexture(final GpuTexture colorTexture, final Vector4fc clearColor) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            clearColorTextureUnsynced(stack, colorTexture, clearColor);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final Vector4fc clearColor, final GpuTexture depthTexture, final double clearDepth) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            clearColorTextureUnsynced(stack, colorTexture, clearColor);
            clearDepthTextureUnsynced(stack, depthTexture, clearDepth);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            clearDepthTextureUnsynced(stack, depthTexture, clearDepth);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearStencilTexture(final GpuTexture stencilTexture, final byte clearStencil) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkClearDepthStencilValue vkClearStencil = VkClearDepthStencilValue.calloc(stack).stencil(clearStencil);
            VkImageSubresourceRange subresourceRange = VkImageSubresourceRange.calloc(stack);
            subresourceRange.baseMipLevel(0);
            subresourceRange.levelCount(stencilTexture.getMipLevels());
            subresourceRange.baseArrayLayer(0);
            subresourceRange.layerCount(1);
            subresourceRange.aspectMask(4);
            VK12.vkCmdClearDepthStencilImage(commandBuffer(), ((VulkanGpuTexture) stencilTexture).vkImage(), 1, vkClearStencil, subresourceRange);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeToBuffer(final GpuBufferSlice destination, final ByteBuffer data) {
        VulkanGpuBuffer destBuffer = (VulkanGpuBuffer) destination.buffer();
        GpuBufferSlice stagingBuffer = this.transientMemory.uploadStaging(data, 1L, 16);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferCopy.Buffer regions = VkBufferCopy.calloc(1, stack).srcOffset(stagingBuffer.offset()).dstOffset(destination.offset()).size(data.remaining());
            VK12.vkCmdCopyBuffer(commandBuffer(), ((VulkanGpuBuffer) stagingBuffer.buffer()).vkBuffer(), destBuffer.vkBuffer(), regions);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyToBuffer(final GpuBufferSlice source, final GpuBufferSlice target) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferCopy.Buffer copyInfo = VkBufferCopy.calloc(1, stack);
            copyInfo.srcOffset(source.offset());
            copyInfo.dstOffset(target.offset());
            copyInfo.size(source.length());
            VK12.vkCmdCopyBuffer(commandBuffer(), ((VulkanGpuBuffer) source.buffer()).vkBuffer(), ((VulkanGpuBuffer) target.buffer()).vkBuffer(), copyInfo);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeToTexture(final GpuTexture destination, final ByteBuffer source, final int mipLevel, final int depthOrLayer, final int destX, final int destY, final int width, final int height) {
        GpuBufferSlice stagingBuffer = this.transientMemory.uploadStaging(source, 1L, 16);
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferImageCopy.Buffer region = VkBufferImageCopy.calloc(1, stack);
            region.bufferOffset(stagingBuffer.offset());
            region.bufferRowLength(width);
            region.bufferImageHeight(height);
            VkImageSubresourceLayers imageSubresource = region.imageSubresource();
            imageSubresource.aspectMask(1);
            imageSubresource.mipLevel(mipLevel);
            imageSubresource.baseArrayLayer(depthOrLayer);
            imageSubresource.layerCount(1);
            region.imageOffset().set(destX, destY, 0);
            region.imageExtent().set(width, height, 1);
            VK12.vkCmdCopyBufferToImage(commandBuffer(), ((VulkanGpuBuffer) stagingBuffer.buffer()).vkBuffer(), ((VulkanGpuTexture) destination).vkImage(), 1, region);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyBufferToTexture(final GpuBufferSlice source, final int sourceX, final int sourceY, final int sourceWidth, final int sourceHeight, final GpuTexture destination, final int destinationX, final int destinationY, final int copyWidth, final int copyHeight, final int mipLevel, final int arrayLayer) {
        int texelSize = destination.getFormat().blockSize();
        long skipTexels = sourceX + (sourceY * sourceWidth);
        long skipBytes = skipTexels * texelSize;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferImageCopy.Buffer region = VkBufferImageCopy.calloc(1, stack);
            region.bufferOffset(source.offset() + skipBytes);
            region.bufferRowLength(sourceWidth);
            region.bufferImageHeight(sourceHeight);
            VkImageSubresourceLayers imageSubresource = region.imageSubresource();
            imageSubresource.aspectMask(1);
            imageSubresource.mipLevel(mipLevel);
            imageSubresource.baseArrayLayer(arrayLayer);
            imageSubresource.layerCount(1);
            region.imageOffset().set(destinationX, destinationY, 0);
            region.imageExtent().set(copyWidth, copyHeight, 1);
            VK12.vkCmdCopyBufferToImage(commandBuffer(), ((VulkanGpuBuffer) source.buffer()).vkBuffer(), ((VulkanGpuTexture) destination).vkImage(), 1, region);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final int mipLevel, final int x, final int y, final int width, final int height) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkBufferImageCopy.Buffer copy = VkBufferImageCopy.calloc(1, stack);
            copy.bufferOffset(offset);
            VkImageSubresourceLayers subresource = copy.imageSubresource();
            subresource.aspectMask(VulkanConst.formatAspectMask(source.getFormat()));
            subresource.mipLevel(mipLevel);
            subresource.baseArrayLayer(0);
            subresource.layerCount(1);
            copy.imageOffset().set(x, y, 0);
            copy.imageExtent().set(width, height, 1);
            copy.bufferRowLength(width);
            copy.bufferImageHeight(height);
            VK12.vkCmdCopyImageToBuffer(commandBuffer(), ((VulkanGpuTexture) source).vkImage(), 1, ((VulkanGpuBuffer) destination).vkBuffer(), copy);
            memoryBarrier(stack);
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyTextureToTexture(final GpuTexture source, final GpuTexture destination, final int mipLevel, final int destX, final int destY, final int sourceX, final int sourceY, final int width, final int height) {
        VulkanGpuTexture vulkanSrc = (VulkanGpuTexture) source;
        VulkanGpuTexture vulkanDst = (VulkanGpuTexture) destination;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkImageSubresourceLayers subresourceLayers = VkImageSubresourceLayers.calloc(stack);
            subresourceLayers.mipLevel(mipLevel);
            subresourceLayers.baseArrayLayer(0);
            subresourceLayers.layerCount(1);
            subresourceLayers.aspectMask(VulkanConst.formatAspectMask(source.getFormat()));
            VkImageCopy.Buffer regions = VkImageCopy.calloc(1, stack);
            regions.srcOffset().set(sourceX, sourceY, 0);
            regions.dstOffset().set(destX, destY, 0);
            regions.extent().set(width, height, 1);
            regions.srcSubresource(subresourceLayers);
            regions.dstSubresource(subresourceLayers);
            VK12.vkCmdCopyImage(commandBuffer(), vulkanSrc.vkImage(), 1, vulkanDst.vkImage(), 1, regions);
            memoryBarrier(stack);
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

    private boolean awaitSubmitCompletion(final long submitIndex, final long timeoutNS) {
        if (this.completedSubmitIndex >= submitIndex) {
            return true;
        }
        if (submitIndex == this.currentSubmitIndex) {
            if (timeoutNS == 0) {
                return false;
            }
            throw new IllegalStateException("Cannot wait on a fence for the current submit");
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkSemaphoreWaitInfo waitInfo = VkSemaphoreWaitInfo.calloc(stack).sType$Default();
            waitInfo.pSemaphores(stack.longs(this.submitSemaphore));
            waitInfo.pValues(stack.longs(submitIndex));
            waitInfo.semaphoreCount(1);
            int result = VK12.vkWaitSemaphores(this.device.vkDevice(), waitInfo, timeoutNS);
            VulkanUtils.crashIfFailure(this.device, result, "Failed to wait for semaphore");
            boolean completed = result == 0;
            if (completed) {
                this.completedSubmitIndex = submitIndex;
            }
            if (stack != null) {
                stack.close();
            }
            return completed;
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

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public GpuFence createFence() {
        return new GpuFence(this) { // from class: com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder.1
            private final long submitIndex;
            private boolean completed;
            final /* synthetic */ VulkanCommandEncoder this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.submitIndex = this.this$0.currentSubmitIndex;
                this.completed = false;
            }

            @Override // com.mojang.renderpearl.api.commands.GpuFence
            public boolean awaitCompletion(final long timeoutMs) {
                if (!this.completed) {
                    this.completed = this.this$0.awaitSubmitCompletion(this.submitIndex, timeoutMs);
                }
                return this.completed;
            }

            @Override // com.mojang.renderpearl.api.commands.GpuFence, com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
            public void close() {
                this.completed = true;
            }
        };
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        long queryPool = ((VulkanQueryPool) pool).vkQueryPool();
        VK12.vkResetQueryPool(this.device.vkDevice(), queryPool, index, 1);
        KHRSynchronization2.vkCmdWriteTimestamp2KHR(commandBuffer(), 65536L, queryPool, index);
    }

    public long getTimestampNow() {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VulkanQueryPool queryPool = (VulkanQueryPool) this.device.createTimestampQueryPool(1);
            VkCommandBuffer commandBuffer = allocateAndBeginTransientCommandBuffer();
            KHRSynchronization2.vkCmdWriteTimestamp2KHR(commandBuffer, 0L, queryPool.vkQueryPool(), 0);
            VulkanUtils.crashIfFailure(this.device, VK12.vkEndCommandBuffer(commandBuffer), "Failed to end VkCommandBuffer");
            VulkanQueue.Submission submit = this.device.graphicsQueue().beginSubmit();
            try {
                submit.executeCommands(commandBuffer);
                if (submit != null) {
                    submit.close();
                }
                LongBuffer timestampPtr = stack.callocLong(1);
                VulkanUtils.crashIfFailure(this.device, VK12.vkGetQueryPoolResults(this.device.vkDevice(), queryPool.vkQueryPool(), 0, 1, timestampPtr, 0L, 3), "Cannot fetch current timestamp");
                long j = timestampPtr.get(0);
                if (queryPool != null) {
                    queryPool.close();
                }
                if (stack != null) {
                    stack.close();
                }
                return j;
            } catch (Throwable th) {
                if (submit != null) {
                    try {
                        submit.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Throwable th3) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }
}
