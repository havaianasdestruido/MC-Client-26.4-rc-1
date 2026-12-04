package com.mojang.renderpearl.frontend;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.DeviceFeatures;
import com.mojang.renderpearl.api.device.DeviceLimits;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.common.BaseGpuBuffer;
import com.mojang.renderpearl.util.TextureViewAndSampler;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VkDrawIndexedIndirectCommand;
import org.lwjgl.vulkan.VkDrawIndirectCommand;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/FrontendRenderPass.class */
public class FrontendRenderPass implements RenderPass, RenderPass.UniformUploader {
    private static final Logger LOGGER;
    private final RenderPassBackend backend;
    private final FrontendGpuDevice device;
    private final DeviceFeatures deviceFeatures;
    private final DeviceLimits deviceLimits;
    private final Runnable onFinish;
    private final RenderPass.RenderArea renderArea;
    private final RenderPassLayout layout;
    private final List<GpuTextureView> attachmentTextureViews;
    private final List<GpuTexture> attachmentTextures;
    private boolean isClosed;
    private int pushedDebugGroups;
    private FrontendRenderPipeline boundPipeline;
    protected GpuBuffer indexBuffer;
    static final /* synthetic */ boolean $assertionsDisabled;
    private int currentSubpassIndex = 0;
    private final GpuBufferSlice[] vertexBuffers = new GpuBufferSlice[CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS];
    protected final HashMap<String, Object> uniforms = new HashMap<>();
    private boolean constantsPushed = false;

    static {
        $assertionsDisabled = !FrontendRenderPass.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    public FrontendRenderPass(final RenderPassBackend backend, final FrontendGpuDevice device, final RenderPassLayout layout, final Runnable onFinish, final RenderPass.RenderArea renderArea, final List<GpuTextureView> attachmentTextureViews) {
        this.backend = backend;
        this.device = device;
        this.deviceFeatures = device.getDeviceInfo().features();
        this.deviceLimits = device.getDeviceInfo().limits();
        this.layout = layout;
        this.onFinish = onFinish;
        this.renderArea = renderArea;
        this.attachmentTextureViews = attachmentTextureViews;
        this.attachmentTextures = attachmentTextureViews.stream().map((v0) -> {
            return v0.texture();
        }).toList();
        if (layout().subpasses().size() != 1) {
            pushDebugGroup(() -> {
                return layout().subpass(0).name();
            });
        }
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        while (this.currentSubpassIndex < this.layout.subpasses().size() - 1) {
            nextSubpass();
            LOGGER.warn("Subpass '{}' from RenderPassLayout '{}' skipped on renderpass close, this is likely a bug!", this.layout.subpass(this.currentSubpassIndex).name(), this.layout.name());
        }
        if (layout().subpasses().size() != 1) {
            popDebugGroup();
        }
        if (!this.isClosed) {
            this.isClosed = true;
            if (this.pushedDebugGroups > 0) {
                throw new IllegalStateException("Render pass had debug groups left open!");
            }
            this.onFinish.run();
        }
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public RenderPassLayout layout() {
        return this.layout;
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public RenderPassLayout.Subpass activeSubpass() {
        return this.layout.subpass(this.currentSubpassIndex);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void nextSubpass() {
        this.currentSubpassIndex++;
        this.boundPipeline = null;
        popDebugGroup();
        this.backend.nextSubpass();
        pushDebugGroup(() -> {
            return layout().subpass(this.currentSubpassIndex).name();
        });
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void pushDebugGroup(final Supplier<String> label) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        this.pushedDebugGroups++;
        this.backend.pushDebugGroup(label);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void popDebugGroup() {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (this.pushedDebugGroups == 0) {
            throw new IllegalStateException("Can't pop more debug groups than was pushed!");
        }
        this.pushedDebugGroups--;
        this.backend.popDebugGroup();
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        if (index < 0 || index > pool.size()) {
            throw new IllegalStateException("Index " + index + " is out of range for query pool of size " + pool.size());
        }
        this.backend.writeTimestamp(pool, index);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setPipeline(final CompiledRenderPipeline pipeline) {
        if (!(pipeline instanceof FrontendRenderPipeline)) {
            throw new IllegalArgumentException("Pipeline must be instance of FrontendCompiledRenderPipeline");
        }
        FrontendRenderPipeline frontendPipeline = (FrontendRenderPipeline) pipeline;
        if (!frontendPipeline.subpass().equals(activeSubpass())) {
            RenderPassLayout.Subpass expectedSubpass = frontendPipeline.subpass();
            RenderPassLayout.Subpass activeSubpass = activeSubpass();
            if (expectedSubpass.index() != activeSubpass.index()) {
                throw new IllegalStateException("Pipeline's subpass index " + expectedSubpass.index() + " does not match the active subpass's index " + activeSubpass.index());
            }
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Pipeline was compiled for Subpass '%s' from RenderPassLayout '%s' which is not compatible with active Subpass '%s' from RenderPassLayout %s'", frontendPipeline.subpass().name(), frontendPipeline.subpass().renderPassLayout().name(), activeSubpass.name(), activeSubpass.renderPassLayout().name()));
        }
        this.boundPipeline = frontendPipeline;
        this.backend.setPipeline(frontendPipeline.backendRenderPipeline());
        this.uniforms.forEach(this::setUniform);
        this.constantsPushed = false;
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setUniform(final String name, final GpuTextureView textureView) {
        if (textureView != null && !this.attachmentTextureViews.contains(textureView)) {
            throw new IllegalArgumentException("TextureView that is not a RenderPass attachment cannot be bound as an input attachment");
        }
        setUniform(name, (Object) textureView);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setUniform(final String name, final GpuTextureView textureView, final GpuSampler sampler) {
        if (textureView != null && sampler != null) {
            if (this.attachmentTextures.contains(textureView.texture())) {
                throw new IllegalArgumentException("Texture that is a RenderPass attachment cannot be bound as a sampled texture");
            }
            TextureViewAndSampler pair = new TextureViewAndSampler(textureView, sampler);
            setUniform(name, pair);
        } else if (textureView != null || sampler != null) {
            throw new IllegalArgumentException("textureView and sampler must both or neither be null");
        } else {
            setUniform(name, (Object) null);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setUniform(final String name, final GpuBuffer value) {
        setUniform(name, value.slice());
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass, com.mojang.renderpearl.api.commands.RenderPass.UniformUploader
    public void setUniform(final String name, final GpuBufferSlice value) {
        int alignment = this.device.getDeviceInfo().limits().minUniformOffsetAlignment();
        if (value.offset() % alignment > 0) {
            throw new IllegalArgumentException("Uniform buffer offset must be aligned to " + alignment);
        }
        setUniform(name, (Object) value);
    }

    private void setUniform(final String name, final Object value) {
        int uniformIndex;
        if (value == null) {
            this.uniforms.remove(name);
        } else {
            this.uniforms.put(name, value);
        }
        if (this.boundPipeline == null || (uniformIndex = this.boundPipeline.uniformIndices().getOrDefault(name, -1)) == -1) {
            return;
        }
        this.backend.setUniform(uniformIndex, value);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass, com.mojang.renderpearl.api.commands.RenderPass.UniformUploader
    public void pushConstants(final ByteBuffer value) {
        if (this.boundPipeline == null) {
            throw new IllegalStateException("Must bind pipeline before pushing constants");
        }
        if (value.remaining() < this.boundPipeline.pushConstantSize()) {
            throw new IllegalArgumentException("Not enough values for push constant range");
        }
        this.constantsPushed = true;
        this.backend.pushConstants(value);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setViewport(final int x, final int y, final int width, final int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Viewport size must be >0, was " + width + "x" + height);
        }
        if (x < this.renderArea.x() || y < this.renderArea.y() || x + width > this.renderArea.x() + this.renderArea.width() || y + height > this.renderArea.y() + this.renderArea.height()) {
            throw new IllegalArgumentException("Viewport at " + x + ", " + y + " with size " + width + "x" + height + " is out of bounds for render area " + String.valueOf(this.renderArea));
        }
        this.backend.setViewport(x, y, width, height);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void enableScissor(final int x, final int y, final int width, final int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Scissor size must be >0, was " + width + "x" + height);
        }
        if (x < this.renderArea.x() || y < this.renderArea.y() || x + width > this.renderArea.x() + this.renderArea.width() || y + height > this.renderArea.y() + this.renderArea.height()) {
            throw new IllegalArgumentException("Scissor at " + x + ", " + y + " with size " + width + "x" + height + " is out of bounds for render area " + String.valueOf(this.renderArea));
        }
        this.backend.enableScissor(x, y, width, height);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void disableScissor() {
        this.backend.disableScissor();
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setVertexBuffer(final int slot, final GpuBufferSlice vertexBuffer) {
        if (slot < 0 || slot >= CompiledRenderPipeline.CreateInfo.MAX_VERTEX_BUFFERS) {
            throw new IllegalArgumentException("Vertex buffer slot is out of range: " + slot);
        }
        if (vertexBuffer != null && vertexBuffer.buffer().isClosed()) {
            throw new IllegalStateException("Vertex buffer at slot " + slot + " has been closed!");
        }
        if (vertexBuffer != null && (vertexBuffer.buffer().usage() & 32) == 0) {
            throw new IllegalStateException("Vertex buffer at slot " + slot + " doesn't have GpuBuffer.USAGE_VERTEX flag!");
        }
        this.vertexBuffers[slot] = vertexBuffer;
        this.backend.setVertexBuffer(slot, vertexBuffer);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void setIndexBuffer(final GpuBuffer indexBuffer, final IndexType indexType) {
        this.indexBuffer = indexBuffer;
        this.backend.setIndexBuffer(indexBuffer, indexType);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void drawIndexed(final int indexCount, final int instanceCount, final int firstIndex, final int vertexOffset, final int firstInstance) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (firstInstance != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        validateDraw(List.of(), false, true);
        this.backend.drawIndexed(indexCount, instanceCount, firstIndex, vertexOffset, firstInstance);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void multiDrawIndexed(final IntBuffer drawParameters, final int instanceCount, final int firstInstance, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectInterleaved()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectInterleaved");
        }
        if (firstInstance != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        if (drawCount > this.deviceLimits.maxMultiDrawDirectInterleavedDrawCount()) {
            throw new IllegalArgumentException("May not exceed maxMultiDrawDirectInterleavedDrawCount draws in a single multiDrawDirectInterleaved call");
        }
        if (drawParameters.remaining() < drawCount * 3) {
            throw new IllegalArgumentException("Not enough elements in drawParameters for drawCount draws");
        }
        validateDraw(List.of(), false, true);
        this.backend.multiDrawIndexed(drawParameters, instanceCount, firstInstance, drawCount);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void multiDrawIndexed(final PointerBuffer firstIndexOffsets, final IntBuffer indexCounts, final IntBuffer vertexOffsets, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectSeparate()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectSeparate");
        }
        if (firstIndexOffsets.remaining() < drawCount) {
            throw new IllegalArgumentException("firstIndexOffsets does not contain enough elements for drawCount draws");
        }
        if (indexCounts.remaining() < drawCount) {
            throw new IllegalArgumentException("indexCounts does not contain enough elements for drawCount draws");
        }
        if (vertexOffsets.remaining() < drawCount) {
            throw new IllegalArgumentException("vertexOffsets does not contain enough elements for drawCount draws");
        }
        validateDraw(List.of(), false, true);
        this.backend.multiDrawIndexed(firstIndexOffsets, indexCounts, vertexOffsets, drawCount);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void drawIndexedIndirect(final GpuBufferSlice commands, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.drawIndirect()) {
            throw new UnsupportedOperationException("device does not support drawIndirect");
        }
        if (drawCount > 1 && !this.deviceFeatures.multiDrawIndirect()) {
            throw new UnsupportedOperationException("drawCount must be one when device does not support multiDrawIndirect");
        }
        if ((commands.buffer().usage() & 512) == 0) {
            throw new IllegalArgumentException("Indirect commands buffer must have GpuBuffer.USAGE_INDIRECT_PARAMETERS flag");
        }
        if (commands.length() < drawCount * VkDrawIndexedIndirectCommand.SIZEOF) {
            throw new IllegalArgumentException("Commands buffer is not large enough to hold requested draw count at the given offset");
        }
        if (commands.offset() % 4 != 0) {
            throw new IllegalArgumentException("Commands offset must be multiple of 4");
        }
        validateDraw(List.of(), false, true);
        this.backend.drawIndexedIndirect(commands, drawCount);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public <T> void drawMultipleIndexed(final Collection<RenderPass.Draw<T>> draws, final Collection<String> dynamicUniforms, final T uniformArgument) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        validateDraw(dynamicUniforms, true, true);
        for (RenderPass.Draw<T> draw : draws) {
            BiConsumer<T, RenderPass.UniformUploader> uniformUploaderConsumer = draw.uniformUploaderConsumer();
            if (uniformUploaderConsumer != null) {
                uniformUploaderConsumer.accept(uniformArgument, this);
            }
            if (!$assertionsDisabled && this.boundPipeline == null) {
                throw new AssertionError();
            }
            if (this.boundPipeline.pushConstantSize() > 0 && !this.constantsPushed) {
                throw new IllegalStateException("Missing push constants");
            }
            this.backend.drawIndexed(draw.indexCount(), 1, draw.firstIndex(), draw.baseVertex(), 0);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void draw(final int vertexCount, final int instanceCount, final int firstVertex, final int firstInstance) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (firstInstance != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        validateDraw(List.of(), false, false);
        this.backend.draw(vertexCount, instanceCount, firstVertex, firstInstance);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void multiDraw(final IntBuffer drawParameters, final int instanceCount, final int firstInstance, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectInterleaved()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectInterleaved");
        }
        if (firstInstance != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        if (drawCount > this.deviceLimits.maxMultiDrawDirectInterleavedDrawCount()) {
            throw new IllegalArgumentException("May not exceed maxMultiDrawDirectInterleavedDrawCount draws in a single multiDrawDirectInterleaved call");
        }
        if (drawParameters.remaining() < drawCount * 2) {
            throw new IllegalArgumentException("Not enough elements in drawParameters for drawCount draws");
        }
        validateDraw(List.of(), false, false);
        this.backend.multiDraw(drawParameters, instanceCount, firstInstance, drawCount);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void multiDraw(final IntBuffer firstVertices, final IntBuffer vertexCounts, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectSeparate()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectSeparate");
        }
        if (firstVertices.remaining() < drawCount) {
            throw new IllegalArgumentException("firstVertices does not contain enough elements for drawCount draws");
        }
        if (vertexCounts.remaining() < drawCount) {
            throw new IllegalArgumentException("vertexCounts does not contain enough elements for drawCount draws");
        }
        validateDraw(List.of(), false, false);
        this.backend.multiDraw(firstVertices, vertexCounts, drawCount);
    }

    @Override // com.mojang.renderpearl.api.commands.RenderPass
    public void drawIndirect(final GpuBufferSlice commands, final int drawCount) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.drawIndirect()) {
            throw new UnsupportedOperationException("device does not support drawIndirect");
        }
        if (drawCount > 1 && !this.deviceFeatures.multiDrawIndirect()) {
            throw new UnsupportedOperationException("drawCount must be one when device does not support multiDrawIndirect");
        }
        if ((commands.buffer().usage() & 512) == 0) {
            throw new IllegalArgumentException("Indirect commands buffer must have GpuBuffer.USAGE_INDIRECT_PARAMETERS flag");
        }
        if (commands.length() < drawCount * VkDrawIndirectCommand.SIZEOF) {
            throw new IllegalArgumentException("Commands buffer is not large enough to hold requested draw count at the given offset");
        }
        if (commands.offset() % 4 != 0) {
            throw new IllegalArgumentException("Commands offset must be multiple of 4");
        }
        validateDraw(List.of(), false, false);
        this.backend.drawIndirect(commands, drawCount);
    }

    private void validateDraw(final Collection<String> dynamicUniforms, final boolean dynamicVertexBuffer, final boolean indexed) {
        if (this.boundPipeline == null) {
            throw new IllegalStateException("Can't draw without a render pipeline");
        }
        if (!this.device.strictValidation) {
            return;
        }
        if (this.boundPipeline.pushConstantSize() > 0 && !this.constantsPushed) {
            throw new IllegalStateException("Missing push constants");
        }
        if (indexed) {
            if (this.indexBuffer == null) {
                throw new IllegalStateException("Missing index buffer");
            }
            ((BaseGpuBuffer) this.indexBuffer).checkCanBeUsed();
            if (this.indexBuffer.isClosed()) {
                throw new IllegalStateException("Index buffer has been closed!");
            }
            if ((this.indexBuffer.usage() & 64) == 0) {
                throw new IllegalStateException("Index buffer must have GpuBuffer.USAGE_INDEX!");
            }
        }
        if (!dynamicVertexBuffer) {
            for (int i = 0; i < this.boundPipeline.usedVertexBufferSlots().size(); i++) {
                int bufferSlot = this.boundPipeline.usedVertexBufferSlots().getInt(i);
                GpuBufferSlice buffer = this.vertexBuffers[bufferSlot];
                if (buffer == null) {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot " + bufferSlot + " is null");
                }
                ((BaseGpuBuffer) buffer.buffer()).checkCanBeUsed();
            }
        }
        for (CompiledRenderPipeline.CreateInfo.Uniform uniform : this.boundPipeline.uniforms()) {
            Object value = this.uniforms.get(uniform.name());
            if (!dynamicUniforms.contains(uniform.name())) {
                if (value == null) {
                    throw new IllegalStateException("Missing uniform " + uniform.name() + " (should be " + String.valueOf(uniform.type()) + ")");
                }
                switch (uniform.type()) {
                    case UNIFORM_BUFFER:
                        if (!(value instanceof GpuBufferSlice)) {
                            throw new IllegalArgumentException("UBO value must be GpuBufferSlice");
                        }
                        GpuBufferSlice valueSlice = (GpuBufferSlice) value;
                        ((BaseGpuBuffer) valueSlice.buffer()).checkCanBeUsed();
                        if (valueSlice.buffer().isClosed()) {
                            throw new IllegalStateException("Uniform buffer " + uniform.name() + " is already closed");
                        }
                        if ((valueSlice.buffer().usage() & 128) == 0) {
                            throw new IllegalStateException("Uniform buffer " + uniform.name() + " must have GpuBuffer.USAGE_UNIFORM");
                        }
                        continue;
                    case TEXEL_BUFFER:
                        if (value instanceof GpuBufferSlice) {
                            GpuBufferSlice gpuBufferSlice = (GpuBufferSlice) value;
                            try {
                                GpuBuffer buffer2 = gpuBufferSlice.buffer();
                                long offset = gpuBufferSlice.offset();
                                if (1 != 0) {
                                    long length = gpuBufferSlice.length();
                                    if (1 != 0) {
                                        if (offset != 0 || length != buffer2.size()) {
                                            throw new IllegalStateException("Uniform texel buffers do not support a slice of a buffer, must be entire buffer");
                                        }
                                        if ((buffer2.usage() & 256) == 0) {
                                            throw new IllegalStateException("Uniform texel buffer " + uniform.name() + " must have GpuBuffer.USAGE_UNIFORM_TEXEL_BUFFER");
                                        }
                                        if (uniform.gpuFormat() == null) {
                                            throw new IllegalStateException("Invalid uniform texel buffer " + uniform.name() + " (missing a texture format)");
                                        }
                                        continue;
                                    }
                                }
                            } catch (Throwable th) {
                                throw new MatchException(th.toString(), th);
                            }
                        }
                        throw new IllegalArgumentException("UTB value must be GpuBufferSlice");
                    case COMBINED_IMAGE_SAMPLER:
                        if (value instanceof TextureViewAndSampler) {
                            TextureViewAndSampler textureViewAndSampler = (TextureViewAndSampler) value;
                            GpuTextureView textureView = textureViewAndSampler.view();
                            GpuSampler sampler = textureViewAndSampler.sampler();
                            if (textureView.isClosed()) {
                                throw new IllegalStateException("Texture view " + uniform.name() + " (" + textureView.texture().getLabel() + ") has been closed!");
                            }
                            if ((textureView.texture().usage() & 4) == 0) {
                                throw new IllegalStateException("Texture view " + uniform.name() + " (" + textureView.texture().getLabel() + ") must have USAGE_TEXTURE_BINDING!");
                            }
                            if (sampler.isClosed()) {
                                throw new IllegalStateException("Sampler for " + uniform.name() + " (" + textureView.texture().getLabel() + ") has been closed!");
                            }
                            continue;
                        } else {
                            throw new IllegalArgumentException("Sampler value must be TextureViewAndSampler");
                        }
                    case INPUT_ATTACHMENT:
                        if (!(value instanceof GpuTextureView)) {
                            throw new IllegalStateException("InputAttachment must be GpuTextureView");
                        }
                        GpuTextureView textureView2 = (GpuTextureView) value;
                        if (textureView2.isClosed()) {
                            throw new IllegalStateException("Texture view " + uniform.name() + " (" + textureView2.texture().getLabel() + ") has been closed!");
                        }
                        if ((textureView2.texture().usage() & 4) == 0) {
                            throw new IllegalStateException("Texture view " + uniform.name() + " (" + textureView2.texture().getLabel() + ") must have USAGE_TEXTURE_BINDING!");
                        }
                        int attachmentIndex = activeSubpass().inputAttachments().getByte(uniform.inputAttachmentIndex());
                        if (this.attachmentTextures.get(attachmentIndex) != textureView2.texture()) {
                            throw new IllegalStateException("Input attachment uniform must match input attachment binding from RenderPass and shader");
                        }
                        continue;
                    default:
                        throw new IllegalStateException("Unhandled uniform type");
                }
            }
        }
    }
}
