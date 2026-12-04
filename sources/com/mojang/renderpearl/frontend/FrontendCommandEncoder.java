package com.mojang.renderpearl.frontend;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.TransientMemory;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import java.nio.ByteBuffer;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector4fc;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/renderpearl/frontend/FrontendCommandEncoder.class */
public class FrontendCommandEncoder implements CommandEncoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final FrontendGpuDevice device;
    private final CommandEncoderBackend backend;
    private boolean isInRenderPass;
    private final TracyGpuProfiler profiler;

    public FrontendCommandEncoder(final TracyGpuProfiler profiler, final FrontendGpuDevice device, final CommandEncoderBackend backend) {
        this.profiler = profiler;
        this.device = device;
        this.backend = backend;
    }

    @ApiStatus.Internal
    public CommandEncoderBackend backend() {
        return this.backend;
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void submit() {
        this.backend.submit();
        if (this.profiler != null) {
            this.profiler.endFrame();
        }
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public TransientMemory transientMemory() {
        return this.backend.transientMemory();
    }

    @ApiStatus.Internal
    public boolean isInRenderPass() {
        return this.isInRenderPass;
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public RenderPass createRenderPass(final RenderPassDescriptor descriptor) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        if (descriptor.attachments().size() != descriptor.layout().attachmentFormats().size()) {
            throw new IllegalArgumentException("Attachment count does not match RenderPassLayout");
        }
        int attachmentWidth = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getWidth(0);
        int attachmentHeight = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getHeight(0);
        for (int i = 0; i < descriptor.attachments().size(); i++) {
            RenderPassDescriptor.Attachment attachment = descriptor.attachments().get(i);
            if (attachment.textureView().texture().getFormat() != descriptor.layout().attachmentFormats().get(i)) {
                throw new IllegalArgumentException("Attachment " + i + " format " + String.valueOf(attachment.textureView().texture().getFormat()) + " does not match RenderPassLayout " + String.valueOf(descriptor.layout().attachmentFormats().get(i)));
            }
            if ((attachment.textureView().texture().usage() & 8) == 0) {
                throw new IllegalStateException("Attachment " + i + " must have USAGE_RENDER_ATTACHMENT");
            }
            if (attachment.textureView().texture().getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Attachment " + i + ": Textures with multiple depths or layers are not yet supported as an attachment");
            }
            if (attachment.textureView().getWidth(0) != attachmentWidth || attachment.textureView().getHeight(0) != attachmentHeight) {
                throw new IllegalArgumentException("Attachment " + i + ": size does not match expected attachment size. Is " + attachment.textureView().getWidth(0) + "x" + attachment.textureView().getHeight(0) + " expected " + attachmentWidth + "x" + attachmentHeight);
            }
        }
        for (RenderPassLayout.Subpass subpass : descriptor.layout().subpasses()) {
            for (int i2 = 0; i2 < subpass.inputAttachments().size(); i2++) {
                byte inputAttachmentIndex = subpass.inputAttachments().getByte(i2);
                if (inputAttachmentIndex != -1) {
                    int textureUsage = descriptor.attachments().get(inputAttachmentIndex).textureView().texture().usage();
                    if ((textureUsage & 4) == 0) {
                        throw new IllegalStateException("Attachment " + i2 + " used as an InputAttachment must have USAGE_TEXTURE_BINDING");
                    }
                }
            }
        }
        RenderPass.RenderArea renderArea = descriptor.renderArea();
        if (renderArea.x() < 0 || renderArea.y() < 0 || renderArea.x() + renderArea.width() > attachmentWidth || renderArea.y() + renderArea.height() > attachmentHeight) {
            throw new IllegalArgumentException("RenderPass render area " + String.valueOf(renderArea) + " is out of bounds for texture of " + attachmentWidth + "x" + attachmentHeight);
        }
        this.isInRenderPass = true;
        if (this.profiler != null) {
            this.profiler.pushZone(this, descriptor.label().get());
        }
        List<GpuTextureView> attachmentViews = descriptor.attachments().stream().map((v0) -> {
            return v0.textureView();
        }).toList();
        return new FrontendRenderPass(this.backend.createRenderPass(descriptor), this.device, descriptor.layout(), this::submitRenderPass, renderArea, attachmentViews);
    }

    protected void submitRenderPass() {
        if (!this.isInRenderPass) {
            throw new IllegalStateException("Can't submit a render pass if one isn't open");
        }
        this.isInRenderPass = false;
        this.backend.submitRenderPass();
        if (this.profiler != null) {
            this.profiler.popZone(this);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void clearColorTexture(final GpuTexture colorTexture, final Vector4fc clearColor) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        verifyColorTexture(colorTexture);
        this.backend.clearColorTexture(colorTexture, clearColor);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final Vector4fc clearColor, final GpuTexture depthTexture, final double clearDepth) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        verifyColorTexture(colorTexture);
        verifyDepthTexture(depthTexture);
        if (colorTexture.getMipLevels() != depthTexture.getMipLevels()) {
            throw new IllegalArgumentException("Both textures must have the same mip count");
        }
        this.backend.clearColorAndDepthTextures(colorTexture, clearColor, depthTexture, clearDepth);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        verifyDepthTexture(depthTexture);
        this.backend.clearDepthTexture(depthTexture, clearDepth);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void clearStencilTexture(final GpuTexture stencilTexture, final byte clearStencil) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        verifyStencilTexture(stencilTexture);
        this.backend.clearStencilTexture(stencilTexture, clearStencil);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void writeToBuffer(final GpuBufferSlice destination, final ByteBuffer data) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        GpuBuffer buffer = destination.buffer();
        if (buffer.isClosed()) {
            throw new IllegalStateException("Buffer already closed");
        }
        if ((buffer.usage() & 8) == 0) {
            throw new IllegalStateException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }
        int length = data.remaining();
        if (length > destination.length()) {
            throw new IllegalArgumentException("Cannot write more data than the slice allows (attempting to write " + length + " bytes into a slice of length " + destination.length() + ")");
        }
        if (destination.length() + destination.offset() > buffer.size()) {
            long offset = destination.offset();
            buffer.size();
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Cannot write more data than this buffer can hold (attempting to write " + length + " bytes at offset " + offset + " to " + illegalArgumentException + " size buffer)");
            throw illegalArgumentException;
        }
        this.backend.writeToBuffer(destination, data);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void copyToBuffer(final GpuBufferSlice source, final GpuBufferSlice target) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        GpuBuffer sourceBuffer = source.buffer();
        if (sourceBuffer.isClosed()) {
            throw new IllegalStateException("Source buffer already closed");
        }
        if ((sourceBuffer.usage() & 16) == 0) {
            throw new IllegalStateException("Source buffer needs USAGE_COPY_SRC to be a source for a copy");
        }
        GpuBuffer targetBuffer = target.buffer();
        if (targetBuffer.isClosed()) {
            throw new IllegalStateException("Target buffer already closed");
        }
        if ((targetBuffer.usage() & 8) == 0) {
            throw new IllegalStateException("Target buffer needs USAGE_COPY_DST to be a destination for a copy");
        }
        if (source.length() != target.length()) {
            long length = source.length();
            target.length();
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Cannot copy from slice of size " + length + " to slice of size " + illegalArgumentException + ", they must be equal");
            throw illegalArgumentException;
        } else if (source.offset() + source.length() > sourceBuffer.size()) {
            long length2 = source.length();
            long offset = source.offset();
            sourceBuffer.size();
            IllegalArgumentException illegalArgumentException2 = new IllegalArgumentException("Cannot copy more data than the source buffer holds (attempting to copy " + length2 + " bytes at offset " + illegalArgumentException2 + " from " + offset + " size buffer)");
            throw illegalArgumentException2;
        } else if (target.offset() + target.length() > targetBuffer.size()) {
            long length3 = target.length();
            long offset2 = target.offset();
            targetBuffer.size();
            IllegalArgumentException illegalArgumentException3 = new IllegalArgumentException("Cannot copy more data than the target buffer can hold (attempting to copy " + length3 + " bytes at offset " + illegalArgumentException3 + " to " + offset2 + " size buffer)");
            throw illegalArgumentException3;
        } else {
            this.backend.copyToBuffer(source, target);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void writeToTexture(final GpuTexture destination, final ByteBuffer source, final int mipLevel, final int depthOrLayer, final int destX, final int destY, final int width, final int height) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (mipLevel < 0 || mipLevel >= destination.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + destination.getMipLevels());
        }
        if (width * height * destination.getFormat().blockSize() > source.remaining()) {
            throw new IllegalArgumentException("Copy would overrun the source buffer (remaining length of " + source.remaining() + ", but copy is " + width + "x" + height + " of format " + String.valueOf(destination.getFormat()) + ")");
        }
        if (destX + width > destination.getWidth(mipLevel) || destY + height > destination.getHeight(mipLevel)) {
            throw new IllegalArgumentException("Dest texture (" + destination.getWidth(mipLevel) + "x" + destination.getHeight(mipLevel) + ") is not large enough to write a rectangle of " + width + "x" + height + " at " + destX + "x" + destY);
        }
        if (destination.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }
        if ((destination.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }
        if (depthOrLayer >= destination.getDepthOrLayers()) {
            throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + destination.getDepthOrLayers());
        }
        this.backend.writeToTexture(destination, source, mipLevel, depthOrLayer, destX, destY, width, height);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void copyBufferToTexture(final GpuBufferSlice source, final int sourceX, final int sourceY, final int sourceWidth, final int sourceHeight, final GpuTexture destination, final int destinationX, final int destinationY, final int copyWidth, final int copyHeight, final int mipLevel, final int arrayLayer) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (mipLevel < 0 || mipLevel >= destination.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + destination.getMipLevels());
        }
        if (sourceX + copyWidth > sourceWidth || sourceY + copyHeight > sourceHeight) {
            throw new IllegalArgumentException("Copy source (" + sourceWidth + "x" + sourceHeight + ") is not large enough to read a rectangle of " + copyWidth + "x" + copyHeight + " from " + sourceX + "x" + sourceY);
        }
        if (sourceWidth * copyHeight * destination.getFormat().blockSize() > source.length()) {
            long length = source.length();
            String.valueOf(destination.getFormat());
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Copy would overrun the source buffer (remaining length of " + length + ", but copy is " + illegalArgumentException + "x" + copyWidth + " of format " + copyHeight + ")");
            throw illegalArgumentException;
        } else if (destinationX + copyWidth > destination.getWidth(mipLevel) || destinationY + copyHeight > destination.getHeight(mipLevel)) {
            throw new IllegalArgumentException("Dest texture (" + destination.getWidth(mipLevel) + "x" + destination.getHeight(mipLevel) + ") is not large enough to write a rectangle of " + copyWidth + "x" + copyHeight + " at " + destinationX + "x" + destinationY);
        } else {
            if (source.buffer().isClosed()) {
                throw new IllegalStateException("Source buffer is closed");
            }
            if ((source.buffer().usage() & 16) == 0) {
                throw new IllegalStateException("Source buffer must have USAGE_COPY_SRC to be a source for a read");
            }
            if (destination.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }
            if ((destination.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }
            if (arrayLayer >= destination.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + destination.getDepthOrLayers());
            }
            this.backend.copyBufferToTexture(source, sourceX, sourceY, sourceWidth, sourceHeight, destination, destinationX, destinationY, copyWidth, copyHeight, mipLevel, arrayLayer);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final int mipLevel) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        copyTextureToBuffer(source, destination, offset, mipLevel, 0, 0, source.getWidth(mipLevel), source.getHeight(mipLevel));
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final int mipLevel, final int x, final int y, final int width, final int height) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (mipLevel < 0 || mipLevel >= source.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels());
        }
        if ((width * height * source.getFormat().blockSize()) + offset > destination.size()) {
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException("Buffer of size " + destination.size() + " is not large enough to hold " + illegalArgumentException + "x" + width + " pixels (" + height + " bytes each) starting from offset " + source.getFormat().blockSize());
            throw illegalArgumentException;
        } else if ((source.usage() & 2) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
        } else {
            if ((destination.usage() & 8) == 0) {
                throw new IllegalArgumentException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
            }
            if (x + width > source.getWidth(mipLevel) || y + height > source.getHeight(mipLevel)) {
                throw new IllegalArgumentException("Copy source texture (" + source.getWidth(mipLevel) + "x" + source.getHeight(mipLevel) + ") is not large enough to read a rectangle of " + width + "x" + height + " from " + x + "," + y);
            }
            if (source.isClosed()) {
                throw new IllegalStateException("Source texture is closed");
            }
            if (destination.isClosed()) {
                throw new IllegalStateException("Destination buffer is closed");
            }
            if (source.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }
            this.backend.copyTextureToBuffer(source, destination, offset, mipLevel, x, y, width, height);
        }
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void copyTextureToTexture(final GpuTexture source, final GpuTexture destination, final int mipLevel, final int destX, final int destY, final int sourceX, final int sourceY, final int width, final int height) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (mipLevel < 0 || mipLevel >= source.getMipLevels() || mipLevel >= destination.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels() + " and < " + destination.getMipLevels());
        }
        if (destX + width > destination.getWidth(mipLevel) || destY + height > destination.getHeight(mipLevel)) {
            throw new IllegalArgumentException("Dest texture (" + destination.getWidth(mipLevel) + "x" + destination.getHeight(mipLevel) + ") is not large enough to write a rectangle of " + width + "x" + height + " at " + destX + "x" + destY);
        }
        if (sourceX + width > source.getWidth(mipLevel) || sourceY + height > source.getHeight(mipLevel)) {
            throw new IllegalArgumentException("Source texture (" + source.getWidth(mipLevel) + "x" + source.getHeight(mipLevel) + ") is not large enough to read a rectangle of " + width + "x" + height + " at " + sourceX + "x" + sourceY);
        }
        if (source.isClosed()) {
            throw new IllegalStateException("Source texture is closed");
        }
        if (destination.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }
        if ((source.usage() & 2) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
        }
        if ((destination.usage() & 1) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_DST to be a destination for a copy");
        }
        if (source.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
        }
        if (destination.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
        }
        GpuFormat sourceFormat = source.getFormat();
        GpuFormat destFormat = destination.getFormat();
        if ((sourceFormat.hasDepthAspect() || sourceFormat.hasStencilAspect()) && sourceFormat != destFormat) {
            throw new IllegalArgumentException("When copying depth or stencil data, the source and destination texture formats must be identical. Source: " + String.valueOf(sourceFormat) + ", Destination: " + String.valueOf(destFormat));
        }
        if (sourceFormat.hasColorAspect() != destFormat.hasColorAspect()) {
            throw new IllegalArgumentException("Source and destination texture formats must have consistent color aspects. Source: " + String.valueOf(sourceFormat) + ", Destination: " + String.valueOf(destFormat));
        }
        this.backend.copyTextureToTexture(source, destination, mipLevel, destX, destY, sourceX, sourceY, width, height);
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public GpuFence createFence() {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        return this.backend.createFence();
    }

    @Override // com.mojang.renderpearl.api.commands.CommandEncoder
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        if (index < 0 || index > pool.size()) {
            throw new IllegalStateException("Index " + index + " is out of range for query pool of size " + pool.size());
        }
        this.backend.writeTimestamp(pool, index);
    }

    private void verifyColorTexture(final GpuTexture colorTexture) {
        if (!colorTexture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }
        if (colorTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }
        if ((colorTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }
        if ((colorTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST");
        }
        if (colorTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyDepthTexture(final GpuTexture depthTexture) {
        if (!depthTexture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }
        if (depthTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }
        if ((depthTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
        }
        if ((depthTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_COPY_DST");
        }
        if (depthTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyStencilTexture(final GpuTexture depthTexture) {
        if (!depthTexture.getFormat().hasStencilAspect()) {
            throw new IllegalStateException("Trying to clear a non-stencil texture as stencil");
        }
        if (depthTexture.isClosed()) {
            throw new IllegalStateException("Stencil texture is closed");
        }
        if ((depthTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Stencil texture must have USAGE_COPY_DST");
        }
        if (depthTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyRegion(final GpuTexture colorTexture, final int regionX, final int regionY, final int regionWidth, final int regionHeight, final int mipLevel) {
        if (mipLevel >= colorTexture.getMipLevels()) {
            throw new IllegalArgumentException("Mip level " + mipLevel + " out of range for texture with " + colorTexture.getMipLevels() + " mips");
        }
        if (regionX < 0 || regionX >= colorTexture.getWidth(mipLevel)) {
            throw new IllegalArgumentException("regionX should not be outside of the texture");
        }
        if (regionY < 0 || regionY >= colorTexture.getHeight(mipLevel)) {
            throw new IllegalArgumentException("regionY should not be outside of the texture");
        }
        if (regionWidth <= 0) {
            throw new IllegalArgumentException("regionWidth should be greater than 0");
        }
        if (regionX + regionWidth > colorTexture.getWidth(mipLevel)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture width");
        }
        if (regionHeight <= 0) {
            throw new IllegalArgumentException("regionHeight should be greater than 0");
        }
        if (regionY + regionHeight > colorTexture.getHeight(mipLevel)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture height");
        }
    }
}
