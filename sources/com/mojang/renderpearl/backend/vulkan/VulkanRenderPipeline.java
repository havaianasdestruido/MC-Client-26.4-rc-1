package com.mojang.renderpearl.backend.vulkan;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.SpvModule;
import com.mojang.renderpearl.api.pipeline.StencilTest;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.backend.api.BackendRenderPipeline;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.List;
import java.util.Objects;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDescriptorSetLayoutBinding;
import org.lwjgl.vulkan.VkDescriptorSetLayoutCreateInfo;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkGraphicsPipelineCreateInfo;
import org.lwjgl.vulkan.VkPipelineColorBlendAttachmentState;
import org.lwjgl.vulkan.VkPipelineColorBlendStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineDepthStencilStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineDynamicStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineInputAssemblyStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPipelineMultisampleStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineRasterizationStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineShaderStageCreateInfo;
import org.lwjgl.vulkan.VkPipelineVertexInputDivisorStateCreateInfoEXT;
import org.lwjgl.vulkan.VkPipelineVertexInputStateCreateInfo;
import org.lwjgl.vulkan.VkPipelineViewportStateCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;
import org.lwjgl.vulkan.VkShaderModuleCreateInfo;
import org.lwjgl.vulkan.VkStencilOpState;
import org.lwjgl.vulkan.VkVertexInputAttributeDescription;
import org.lwjgl.vulkan.VkVertexInputBindingDescription;
import org.lwjgl.vulkan.VkVertexInputBindingDivisorDescriptionEXT;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/vulkan/VulkanRenderPipeline.class */
public final class VulkanRenderPipeline implements BackendRenderPipeline, Destroyable {
    private final VulkanDevice device;
    private final long pipeline;
    private final long pipelineLayout;
    private final long descriptorSetLayout;
    private final LongList shaderModules;
    private final List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms;
    private final int maxUniformBinding;
    private boolean closed;

    public VulkanRenderPipeline(final VulkanDevice device, final long pipeline, final long pipelineLayout, final long descriptorSetLayout, final LongList shaderModules, final List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms) {
        this.device = device;
        this.pipeline = pipeline;
        this.pipelineLayout = pipelineLayout;
        this.descriptorSetLayout = descriptorSetLayout;
        this.shaderModules = shaderModules;
        this.uniforms = uniforms;
        int maxBinding = 0;
        for (CompiledRenderPipeline.CreateInfo.Uniform uniform : uniforms) {
            maxBinding = Math.max(maxBinding, uniform.binding());
        }
        this.maxUniformBinding = maxBinding;
    }

    @Override // com.mojang.renderpearl.backend.api.BackendRenderPipeline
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

    public static VulkanRenderPipeline compile(final VulkanDevice device, final CompiledRenderPipeline.CreateInfo pipelineCreateInfo) {
        int i;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            int descriptorCount = pipelineCreateInfo.uniforms().size();
            VkDescriptorSetLayoutBinding.Buffer bindings = VkDescriptorSetLayoutBinding.calloc(descriptorCount, stack);
            for (int i2 = 0; i2 < descriptorCount; i2++) {
                VkDescriptorSetLayoutBinding binding = VkDescriptorSetLayoutBinding.calloc(stack);
                CompiledRenderPipeline.CreateInfo.Uniform uniform = pipelineCreateInfo.uniforms().get(i2);
                switch (uniform.type()) {
                    case UNIFORM_BUFFER:
                        i = 6;
                        break;
                    case COMBINED_IMAGE_SAMPLER:
                        i = 1;
                        break;
                    case TEXEL_BUFFER:
                        i = 4;
                        break;
                    case INPUT_ATTACHMENT:
                        i = 10;
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                binding.descriptorType(i);
                binding.descriptorCount(1);
                binding.binding(uniform.binding());
                binding.stageFlags(16);
                if (uniform.type() != UniformType.INPUT_ATTACHMENT) {
                    binding.stageFlags(binding.stageFlags() | 1);
                }
                bindings.put(binding);
            }
            bindings.flip();
            VkDescriptorSetLayoutCreateInfo setCreateInfo = VkDescriptorSetLayoutCreateInfo.calloc(stack).sType$Default();
            setCreateInfo.pBindings(bindings);
            LongBuffer pointer = stack.callocLong(1);
            VulkanUtils.crashIfFailure(device, VK12.vkCreateDescriptorSetLayout(device.vkDevice(), setCreateInfo, (VkAllocationCallbacks) null, pointer), "Can't create descriptor set layout for " + pipelineCreateInfo.name());
            long descriptorSetLayout = pointer.get(0);
            if (stack != null) {
                stack.close();
            }
            stack = MemoryStack.stackPush();
            try {
                VkPipelineLayoutCreateInfo createInfo = VkPipelineLayoutCreateInfo.calloc(stack).sType$Default();
                if (pipelineCreateInfo.pushConstantsSize() != 0) {
                    VkPushConstantRange.Buffer range = VkPushConstantRange.calloc(1, stack);
                    range.stageFlags(Integer.MAX_VALUE);
                    range.offset(0);
                    range.size(pipelineCreateInfo.pushConstantsSize());
                    createInfo.pPushConstantRanges(range);
                }
                createInfo.pSetLayouts(stack.longs(descriptorSetLayout));
                LongBuffer pointer2 = stack.callocLong(1);
                VulkanUtils.crashIfFailure(device, VK12.vkCreatePipelineLayout(device.vkDevice(), createInfo, (VkAllocationCallbacks) null, pointer2), "Can't create pipeline for " + pipelineCreateInfo.name());
                long pipelineLayout = pointer2.get(0);
                device.instance().debug().setObjectName(device.vkDevice(), 17, pipelineLayout, () -> {
                    return "Pipeline layout for " + pipelineCreateInfo.name();
                });
                if (stack != null) {
                    stack.close();
                }
                LongArrayList longArrayList = new LongArrayList();
                MemoryStack stack2 = MemoryStack.stackPush();
                try {
                    VkPipelineShaderStageCreateInfo.Buffer shaderStages = VkPipelineShaderStageCreateInfo.calloc(pipelineCreateInfo.shaders().size(), stack2);
                    for (SpvModule shader : pipelineCreateInfo.shaders()) {
                        MemoryStack push = stack2.push();
                        VkShaderModuleCreateInfo info = VkShaderModuleCreateInfo.calloc(stack2).sType$Default().pCode(shader.spv());
                        LongBuffer pointer3 = stack2.callocLong(1);
                        VulkanUtils.crashIfFailure(device, VK12.vkCreateShaderModule(device.vkDevice(), info, (VkAllocationCallbacks) null, pointer3), "Can't compile " + shader.name() + " (" + String.valueOf(shader.type()) + ") for pipeline " + pipelineCreateInfo.name());
                        VulkanDebug debug = device.instance().debug();
                        VkDevice vkDevice = device.vkDevice();
                        long j = pointer3.get(0);
                        Objects.requireNonNull(pipelineCreateInfo);
                        debug.setObjectName(vkDevice, 15, j, this::name);
                        long module = pointer3.get(0);
                        longArrayList.add(module);
                        if (push != null) {
                            push.close();
                        }
                        ByteBuffer entryPoint = stack2.UTF8(shader.entryPoint());
                        VkPipelineShaderStageCreateInfo stage = VkPipelineShaderStageCreateInfo.calloc(stack2).sType$Default().stage(VulkanConst.toVk(shader.type())).module(module).pName(entryPoint);
                        shaderStages.put(stage);
                    }
                    shaderStages.flip();
                    List<CompiledRenderPipeline.CreateInfo.VertexBuffer> vertexBindings = pipelineCreateInfo.vertexBuffers();
                    VkVertexInputBindingDescription.Buffer vertexBindingDescriptions = VkVertexInputBindingDescription.calloc(vertexBindings.size(), stack2);
                    VkVertexInputBindingDivisorDescriptionEXT.Buffer vertexBindingDivisorDescriptions = VkVertexInputBindingDivisorDescriptionEXT.calloc(vertexBindings.size(), stack2);
                    for (CompiledRenderPipeline.CreateInfo.VertexBuffer vertexBinding : vertexBindings) {
                        VkVertexInputBindingDescription bindingDescription = VkVertexInputBindingDescription.calloc(stack2).binding(vertexBinding.bufferSlot()).stride(vertexBinding.stride()).inputRate(vertexBinding.stepRate() > 0 ? 1 : 0);
                        vertexBindingDescriptions.put(bindingDescription);
                        if (vertexBinding.stepRate() > 0) {
                            VkVertexInputBindingDivisorDescriptionEXT divisorBinding = VkVertexInputBindingDivisorDescriptionEXT.calloc(stack2).binding(vertexBinding.bufferSlot()).divisor(vertexBinding.stepRate());
                            vertexBindingDivisorDescriptions.put(divisorBinding);
                        }
                    }
                    vertexBindingDescriptions.flip();
                    vertexBindingDivisorDescriptions.flip();
                    VkVertexInputAttributeDescription.Buffer vertexAttributeDescriptions = VkVertexInputAttributeDescription.calloc(pipelineCreateInfo.attribBindings().size(), stack2);
                    for (CompiledRenderPipeline.CreateInfo.AttribBinding attribBinding : pipelineCreateInfo.attribBindings()) {
                        VkVertexInputAttributeDescription attributeDescription = VkVertexInputAttributeDescription.calloc(stack2).location(attribBinding.location()).binding(attribBinding.bufferSlot()).offset(attribBinding.offset()).format(VulkanConst.toVk(attribBinding.format()));
                        vertexAttributeDescriptions.put(attributeDescription);
                    }
                    vertexAttributeDescriptions.flip();
                    VkPipelineVertexInputDivisorStateCreateInfoEXT vertexInputDivisorState = VkPipelineVertexInputDivisorStateCreateInfoEXT.calloc(stack2).sType$Default().pVertexBindingDivisors(vertexBindingDivisorDescriptions);
                    VkPipelineVertexInputStateCreateInfo vertexInputState = VkPipelineVertexInputStateCreateInfo.calloc(stack2).sType$Default().pVertexAttributeDescriptions(vertexAttributeDescriptions).pVertexBindingDescriptions(vertexBindingDescriptions);
                    if (vertexInputDivisorState.vertexBindingDivisorCount() > 0) {
                        vertexInputState.pNext(vertexInputDivisorState);
                    }
                    VkPipelineInputAssemblyStateCreateInfo inputAssemblyState = VkPipelineInputAssemblyStateCreateInfo.calloc(stack2).sType$Default().topology(VulkanConst.toVk(pipelineCreateInfo.primitiveTopology()));
                    VkPipelineRasterizationStateCreateInfo rasterizationState = VkPipelineRasterizationStateCreateInfo.calloc(stack2).sType$Default().polygonMode(VulkanConst.toVk(pipelineCreateInfo.polygonMode())).cullMode(pipelineCreateInfo.cull() ? 2 : 0).frontFace(1).lineWidth(1.0f);
                    VkPipelineDepthStencilStateCreateInfo vkDepthStencilState = VkPipelineDepthStencilStateCreateInfo.calloc(stack2).sType$Default();
                    DepthStencilState depthStencilState = pipelineCreateInfo.depthStencilState();
                    if (depthStencilState != null) {
                        rasterizationState.depthBiasEnable((depthStencilState.depthBiasConstant() == 0.0f && depthStencilState.depthBiasScaleFactor() == 0.0f) ? false : true);
                        rasterizationState.depthBiasConstantFactor(depthStencilState.depthBiasConstant());
                        rasterizationState.depthBiasSlopeFactor(depthStencilState.depthBiasScaleFactor());
                        vkDepthStencilState.depthTestEnable(true);
                        vkDepthStencilState.depthWriteEnable(depthStencilState.writeDepth());
                        vkDepthStencilState.depthCompareOp(VulkanConst.toVk(depthStencilState.depthTest()));
                        StencilTest stencilTest = depthStencilState.stencilTest();
                        if (stencilTest != null) {
                            vkDepthStencilState.stencilTestEnable(true);
                            setupStencilState(stencilTest.front(), vkDepthStencilState.front());
                            setupStencilState(stencilTest.back(), vkDepthStencilState.back());
                        }
                    }
                    VkPipelineColorBlendAttachmentState.Buffer blendAttachments = VkPipelineColorBlendAttachmentState.calloc(pipelineCreateInfo.subpass().colorAttachments().size(), stack2);
                    List<ColorTargetState> colorTargetStates = pipelineCreateInfo.colorTargetStates();
                    for (int i3 = 0; i3 < colorTargetStates.size(); i3++) {
                        ColorTargetState state = colorTargetStates.get(i3);
                        VkPipelineColorBlendAttachmentState attachment = blendAttachments.get(i3);
                        if (state == null) {
                            attachment.colorWriteMask(0);
                        } else {
                            attachment.colorWriteMask(VulkanConst.toVk(state));
                            if (state.blendFunction().isPresent()) {
                                BlendFunction blendFunction = state.blendFunction().get();
                                attachment.blendEnable(true);
                                attachment.colorBlendOp(VulkanConst.toVk(blendFunction.color().op()));
                                attachment.alphaBlendOp(VulkanConst.toVk(blendFunction.alpha().op()));
                                attachment.dstAlphaBlendFactor(VulkanConst.toVk(blendFunction.alpha().destFactor()));
                                attachment.dstColorBlendFactor(VulkanConst.toVk(blendFunction.color().destFactor()));
                                attachment.srcAlphaBlendFactor(VulkanConst.toVk(blendFunction.alpha().sourceFactor()));
                                attachment.srcColorBlendFactor(VulkanConst.toVk(blendFunction.color().sourceFactor()));
                            }
                        }
                    }
                    VkPipelineColorBlendStateCreateInfo colorBlendState = VkPipelineColorBlendStateCreateInfo.calloc(stack2).sType$Default().pAttachments(blendAttachments);
                    VkPipelineViewportStateCreateInfo viewportState = VkPipelineViewportStateCreateInfo.calloc(stack2).sType$Default().scissorCount(1).viewportCount(1);
                    VkPipelineMultisampleStateCreateInfo multisampleState = VkPipelineMultisampleStateCreateInfo.calloc(stack2).sType$Default().rasterizationSamples(1).sampleShadingEnable(false);
                    VkPipelineDynamicStateCreateInfo dynamicStateInfo = VkPipelineDynamicStateCreateInfo.calloc(stack2).sType$Default().pDynamicStates(stack2.ints(1, 0));
                    VkGraphicsPipelineCreateInfo.Buffer createInfo2 = VkGraphicsPipelineCreateInfo.calloc(1, stack2).sType$Default().flags(0).pStages(shaderStages).pVertexInputState(vertexInputState).pInputAssemblyState(inputAssemblyState).pRasterizationState(rasterizationState).pDepthStencilState(vkDepthStencilState).pColorBlendState(colorBlendState).pViewportState(viewportState).pMultisampleState(multisampleState).pDynamicState(dynamicStateInfo).layout(pipelineLayout).renderPass(device.renderpassCache().getRenderPass(pipelineCreateInfo.subpass().renderPassLayout())).subpass(pipelineCreateInfo.subpass().index());
                    LongBuffer pointer4 = stack2.callocLong(1);
                    VulkanUtils.crashIfFailure(device, VK12.vkCreateGraphicsPipelines(device.vkDevice(), 0L, createInfo2, (VkAllocationCallbacks) null, pointer4), "Can't compile pipeline " + pipelineCreateInfo.name());
                    long pipeline = pointer4.get(0);
                    device.instance().debug().setObjectName(device.vkDevice(), 19, pipeline, () -> {
                        return "Pipeline " + pipelineCreateInfo.name();
                    });
                    VulkanRenderPipeline vulkanRenderPipeline = new VulkanRenderPipeline(device, pipeline, pipelineLayout, descriptorSetLayout, longArrayList, pipelineCreateInfo.uniforms());
                    if (stack2 != null) {
                        stack2.close();
                    }
                    return vulkanRenderPipeline;
                } finally {
                    if (stack2 != null) {
                        try {
                            stack2.close();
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

    @Override // com.mojang.renderpearl.backend.vulkan.Destroyable
    public void destroy() {
        if (this.pipeline == 0) {
            return;
        }
        VK12.vkDestroyPipeline(this.device.vkDevice(), this.pipeline, (VkAllocationCallbacks) null);
        VK12.vkDestroyPipelineLayout(this.device.vkDevice(), this.pipelineLayout, (VkAllocationCallbacks) null);
        VK12.vkDestroyDescriptorSetLayout(this.device.vkDevice(), this.descriptorSetLayout, (VkAllocationCallbacks) null);
        for (int i = 0; i < this.shaderModules.size(); i++) {
            VK12.vkDestroyShaderModule(this.device.vkDevice(), this.shaderModules.getLong(i), (VkAllocationCallbacks) null);
        }
    }

    private static void setupStencilState(final StencilTest.PerFace face, final VkStencilOpState vkState) {
        vkState.failOp(VulkanConst.toVk(face.fail()));
        vkState.passOp(VulkanConst.toVk(face.pass()));
        vkState.depthFailOp(VulkanConst.toVk(face.depthFail()));
        vkState.compareOp(VulkanConst.toVk(face.compare()));
        vkState.compareMask(face.compareMask());
        vkState.writeMask(face.writeMask());
        vkState.reference(face.reference());
    }

    private static void applyBlendInformation(final VkPipelineColorBlendAttachmentState.Buffer blendAttachments, final BlendFunction blendFunction) {
        blendAttachments.blendEnable(true).colorBlendOp(VulkanConst.toVk(blendFunction.color().op())).alphaBlendOp(VulkanConst.toVk(blendFunction.alpha().op())).dstAlphaBlendFactor(VulkanConst.toVk(blendFunction.alpha().destFactor())).dstColorBlendFactor(VulkanConst.toVk(blendFunction.color().destFactor())).srcAlphaBlendFactor(VulkanConst.toVk(blendFunction.alpha().sourceFactor())).srcColorBlendFactor(VulkanConst.toVk(blendFunction.color().sourceFactor()));
    }

    public VulkanDevice device() {
        return this.device;
    }

    public long vkPipeline() {
        return this.pipeline;
    }

    public long pipelineLayout() {
        return this.pipelineLayout;
    }

    public long descriptorSetLayout() {
        return this.descriptorSetLayout;
    }

    public List<CompiledRenderPipeline.CreateInfo.Uniform> uniforms() {
        return this.uniforms;
    }

    public int maxUniformBinding() {
        return this.maxUniformBinding;
    }
}
