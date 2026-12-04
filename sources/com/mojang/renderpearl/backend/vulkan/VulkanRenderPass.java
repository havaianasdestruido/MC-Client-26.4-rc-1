package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.vulkan.checkpoints.CheckpointExtension;
import com.mojang.renderpearl.util.TextureViewAndSampler;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.List;
import java.util.function.Supplier;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.EXTMultiDraw;
import org.lwjgl.vulkan.KHRSynchronization2;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkBufferViewCreateInfo;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkCopyDescriptorSet;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkDescriptorImageInfo;
import org.lwjgl.vulkan.VkDrawIndexedIndirectCommand;
import org.lwjgl.vulkan.VkDrawIndirectCommand;
import org.lwjgl.vulkan.VkMultiDrawIndexedInfoEXT;
import org.lwjgl.vulkan.VkMultiDrawInfoEXT;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkViewport;
import org.lwjgl.vulkan.VkWriteDescriptorSet;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanRenderPass.class */
public class VulkanRenderPass implements RenderPassBackend {
    private final VulkanDevice device;
    private final VulkanCommandEncoder encoder;
    private final CheckpointExtension.CheckpointStorage checkpointStorage;
    private final RenderPass.RenderArea renderArea;
    private final int outputWidth;
    private final int outputHeight;
    private final Supplier<String> label;
    private final VkCommandBuffer commandBuffer;
    protected VulkanRenderPipeline pipeline;
    static final /* synthetic */ boolean $assertionsDisabled;
    protected int pushedDebugGroups = 0;
    private boolean anyDescriptorDirty = false;
    protected final ReferenceList<Object> uniforms = new ReferenceArrayList();

    static {
        $assertionsDisabled = !VulkanRenderPass.class.desiredAssertionStatus();
    }

    public VulkanRenderPass(final VulkanDevice device, final VulkanCommandEncoder encoder, final VkCommandBuffer commandBuffer, final CheckpointExtension.CheckpointStorage checkpointStorage, final RenderPass.RenderArea renderArea, final int outputWidth, final int outputHeight, final Supplier<String> label) {
        this.device = device;
        this.encoder = encoder;
        this.commandBuffer = commandBuffer;
        this.checkpointStorage = checkpointStorage;
        this.renderArea = renderArea;
        this.outputWidth = outputWidth;
        this.outputHeight = outputHeight;
        this.label = label;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            setViewport(0, 0, outputWidth, outputHeight);
            setScissor(stack, commandBuffer(), renderArea.x(), renderArea.y(), renderArea.width(), renderArea.height());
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

    private VkCommandBuffer commandBuffer() {
        return this.commandBuffer;
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void nextSubpass() {
        VK12.vkCmdNextSubpass(this.commandBuffer, 0);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void pushDebugGroup(final Supplier<String> label) {
        this.pushedDebugGroups++;
        this.device.instance().debug().beginDebugGroup(commandBuffer(), label);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void popDebugGroup() {
        if (this.pushedDebugGroups == 0) {
            throw new IllegalStateException("Can't pop more debug groups than was pushed!");
        }
        this.pushedDebugGroups--;
        this.device.instance().debug().endDebugGroup(commandBuffer());
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void setPipeline(final BackendRenderPipeline pipeline) {
        if (!(pipeline instanceof VulkanRenderPipeline)) {
            throw new IllegalArgumentException("Pipeline must be instance of VulkanRenderPipeline");
        }
        VulkanRenderPipeline vulkanRenderPipeline = (VulkanRenderPipeline) pipeline;
        this.pipeline = vulkanRenderPipeline;
        this.anyDescriptorDirty = true;
        this.uniforms.clear();
        this.uniforms.size(vulkanRenderPipeline.maxUniformBinding() + 1);
        VK12.vkCmdBindPipeline(commandBuffer(), 0, this.pipeline.vkPipeline());
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void setUniform(final int index, final Object value) {
        this.uniforms.set(index, value);
        this.anyDescriptorDirty = true;
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void pushConstants(final ByteBuffer value) {
        if (!$assertionsDisabled && this.pipeline == null) {
            throw new AssertionError();
        }
        VK12.vkCmdPushConstants(commandBuffer(), this.pipeline.pipelineLayout(), Integer.MAX_VALUE, 0, value);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void setViewport(final int x, final int y, final int width, final int height) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkViewport.Buffer viewport = VkViewport.calloc(1, stack);
            viewport.x(x);
            viewport.y(y);
            viewport.width(width);
            viewport.height(height);
            viewport.minDepth(0.0f);
            viewport.maxDepth(1.0f);
            VK12.vkCmdSetViewport(this.commandBuffer, 0, viewport);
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

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void enableScissor(final int x, final int y, final int width, final int height) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            setScissor(stack, commandBuffer(), x, y, width, height);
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

    private static void setScissor(final MemoryStack stack, final VkCommandBuffer commandBuffer, final int x, final int y, final int width, final int height) {
        VkRect2D.Buffer scissor = VkRect2D.calloc(1, stack);
        scissor.offset().set(x, y);
        scissor.extent().set(width, height);
        VK12.vkCmdSetScissor(commandBuffer, 0, scissor);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void disableScissor() {
        if (this.renderArea != null) {
            enableScissor(this.renderArea.x(), this.renderArea.y(), this.renderArea.width(), this.renderArea.height());
        } else {
            enableScissor(0, 0, this.outputWidth, this.outputHeight);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void setVertexBuffer(final int slot, final GpuBufferSlice vertexBuffer) {
        if (vertexBuffer == null) {
            return;
        }
        MemoryStack stack = MemoryStack.stackPush();
        try {
            long buffer = ((VulkanGpuBuffer) vertexBuffer.buffer()).vkBuffer();
            long offset = vertexBuffer.offset();
            VK12.vkCmdBindVertexBuffers(commandBuffer(), slot, stack.longs(buffer), stack.longs(offset));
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

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void setIndexBuffer(final GpuBuffer indexBuffer, final IndexType indexType) {
        int i;
        switch (indexType) {
            case SHORT:
                i = 0;
                break;
            case INT:
                i = 1;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        int type = i;
        VK12.vkCmdBindIndexBuffer(commandBuffer(), ((VulkanGpuBuffer) indexBuffer).vkBuffer(), 0L, type);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void drawIndexed(final int indexCount, final int instanceCount, final int firstIndex, final int vertexOffset, final int firstInstance) {
        pushDescriptors();
        VK12.vkCmdDrawIndexed(commandBuffer(), indexCount, instanceCount, firstIndex, vertexOffset, firstInstance);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void multiDrawIndexed(final IntBuffer drawParameters, final int instanceCount, final int firstInstance, final int drawCount) {
        pushDescriptors();
        EXTMultiDraw.nvkCmdDrawMultiIndexedEXT(commandBuffer(), drawCount, MemoryUtil.memAddress(drawParameters), instanceCount, firstInstance, VkMultiDrawIndexedInfoEXT.SIZEOF, 0L);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void multiDrawIndexed(final PointerBuffer firstIndexOffsets, final IntBuffer indexCounts, final IntBuffer vertexOffsets, final int drawCount) {
        throw new UnsupportedOperationException("Vulkan does not support the multiDrawDirectSeparate device feature");
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void drawIndexedIndirect(final GpuBufferSlice commands, final int drawCount) {
        pushDescriptors();
        VK12.vkCmdDrawIndexedIndirect(commandBuffer(), ((VulkanGpuBuffer) commands.buffer()).vkBuffer(), commands.offset(), drawCount, VkDrawIndexedIndirectCommand.SIZEOF);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void draw(final int vertexCount, final int instanceCount, final int firstVertex, final int firstInstance) {
        pushDescriptors();
        VK12.vkCmdDraw(commandBuffer(), vertexCount, instanceCount, firstVertex, firstInstance);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void multiDraw(final IntBuffer drawParameters, final int instanceCount, final int firstInstance, final int drawCount) {
        pushDescriptors();
        EXTMultiDraw.nvkCmdDrawMultiEXT(commandBuffer(), drawCount, MemoryUtil.memAddress(drawParameters), instanceCount, firstInstance, VkMultiDrawInfoEXT.SIZEOF);
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void multiDraw(final IntBuffer firstVertices, final IntBuffer vertexCounts, final int drawCount) {
        throw new UnsupportedOperationException("Vulkan does not support the multiDrawDirectSeparate device feature");
    }

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void drawIndirect(final GpuBufferSlice commands, final int drawCount) {
        pushDescriptors();
        VK12.vkCmdDrawIndirect(commandBuffer(), ((VulkanGpuBuffer) commands.buffer()).vkBuffer(), commands.offset(), drawCount, VkDrawIndirectCommand.SIZEOF);
    }

    private void pushDescriptors() {
        if (!this.anyDescriptorDirty) {
            return;
        }
        long descriptorSet = this.encoder.allocateDescriptorSet(this.pipeline.descriptorSetLayout());
        if (!$assertionsDisabled && this.pipeline == null) {
            throw new AssertionError();
        }
        List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms = this.pipeline.uniforms();
        MemoryStack stack = MemoryStack.stackPush();
        try {
            VkWriteDescriptorSet.Buffer writes = VkWriteDescriptorSet.calloc(uniforms.size(), stack);
            for (int i = 0; i < uniforms.size(); i++) {
                CompiledRenderPipeline.CreateInfo.Uniform uniform = uniforms.get(i);
                VkWriteDescriptorSet set = writes.get().sType$Default();
                set.dstBinding(uniform.binding());
                set.dstSet(descriptorSet);
                set.dstArrayElement(0);
                set.descriptorCount(1);
                Object uniformValue = this.uniforms.get(uniform.binding());
                if (uniformValue == null) {
                    throw new IllegalStateException("Missing uniform binding(" + uniform.binding() + ") should be a " + String.valueOf(uniform.type()));
                }
                if (uniform.type() == UniformType.UNIFORM_BUFFER) {
                    GpuBufferSlice buffer = (GpuBufferSlice) uniformValue;
                    VkDescriptorBufferInfo.Buffer bufferInfo = VkDescriptorBufferInfo.calloc(1, stack);
                    bufferInfo.buffer(((VulkanGpuBuffer) buffer.buffer()).vkBuffer());
                    bufferInfo.offset(buffer.offset());
                    bufferInfo.range(buffer.length());
                    set.descriptorType(6);
                    set.pBufferInfo(bufferInfo);
                } else if (uniform.type() == UniformType.COMBINED_IMAGE_SAMPLER) {
                    TextureViewAndSampler value = (TextureViewAndSampler) uniformValue;
                    VkDescriptorImageInfo.Buffer imageInfo = VkDescriptorImageInfo.calloc(1, stack);
                    imageInfo.sampler(((VulkanGpuSampler) value.sampler()).vkSampler());
                    imageInfo.imageView(((VulkanGpuTextureView) value.view()).vkImageView());
                    imageInfo.imageLayout(1);
                    set.descriptorType(1);
                    set.pImageInfo(imageInfo);
                } else if (uniform.type() == UniformType.TEXEL_BUFFER) {
                    GpuBufferSlice value2 = (GpuBufferSlice) uniformValue;
                    LongBuffer bufferViewPtr = stack.callocLong(1);
                    MemoryStack push = stack.push();
                    if (!$assertionsDisabled && uniform.gpuFormat() == null) {
                        throw new AssertionError();
                    }
                    VkBufferViewCreateInfo viewCreateInfo = VkBufferViewCreateInfo.calloc(stack).sType$Default();
                    viewCreateInfo.buffer(((VulkanGpuBuffer) value2.buffer()).vkBuffer());
                    viewCreateInfo.offset(value2.offset());
                    viewCreateInfo.range(value2.length());
                    viewCreateInfo.format(VulkanConst.toVk(uniform.gpuFormat()));
                    VulkanUtils.crashIfFailure(this.device, VK12.vkCreateBufferView(this.device.vkDevice(), viewCreateInfo, (VkAllocationCallbacks) null, bufferViewPtr), "Couldn't create buffer view for texel buffer");
                    long bufferViewHandle = bufferViewPtr.get(0);
                    this.encoder.queueForDestroy(() -> {
                        VK12.vkDestroyBufferView(this.device.vkDevice(), bufferViewHandle, (VkAllocationCallbacks) null);
                    });
                    if (push != null) {
                        push.close();
                    }
                    set.descriptorType(4);
                    set.pTexelBufferView(bufferViewPtr);
                } else if (uniform.type() == UniformType.INPUT_ATTACHMENT) {
                    VulkanGpuTextureView value3 = (VulkanGpuTextureView) uniformValue;
                    VkDescriptorImageInfo.Buffer imageInfo2 = VkDescriptorImageInfo.calloc(1, stack);
                    imageInfo2.sampler(0L);
                    imageInfo2.imageView(value3.vkImageView());
                    imageInfo2.imageLayout(1);
                    set.descriptorType(10);
                    set.pImageInfo(imageInfo2);
                }
            }
            VK12.vkUpdateDescriptorSets(this.device.vkDevice(), writes.flip(), (VkCopyDescriptorSet.Buffer) null);
            VK12.vkCmdBindDescriptorSets(commandBuffer(), 0, this.pipeline.pipelineLayout(), 0, stack.longs(descriptorSet), (IntBuffer) null);
            if (stack != null) {
                stack.close();
            }
            this.anyDescriptorDirty = false;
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

    @Override // com.mojang.renderpearl.backend.api.RenderPassBackend
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        long queryPool = ((VulkanQueryPool) pool).vkQueryPool();
        VK12.vkResetQueryPool(this.device.vkDevice(), queryPool, index, 1);
        KHRSynchronization2.vkCmdWriteTimestamp2KHR(commandBuffer(), 65536L, queryPool, index);
    }

    public Supplier<String> getLabel() {
        return this.label;
    }
}
