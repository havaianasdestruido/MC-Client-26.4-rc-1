package com.mojang.renderpearl.backend.opengl;

import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.buffers.TransientMemory;
import com.mojang.renderpearl.api.commands.GpuFence;
import com.mojang.renderpearl.api.commands.GpuQueryPool;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.IndexType;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.RenderPassBackend;
import com.mojang.renderpearl.backend.opengl.GlTransientMemory;
import com.mojang.renderpearl.util.ScissorState;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.joml.Vector4fc;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.ARBBaseInstance;
import org.lwjgl.opengl.ARBDrawIndirect;
import org.lwjgl.opengl.ARBMultiDrawIndirect;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlCommandEncoder.class */
public class GlCommandEncoder implements CommandEncoderBackend, UncheckedAutoCloseable {
    private static final Logger LOGGER;
    public static final int MAX_SUBMITS_IN_FLIGHT = 2;
    private static final long NO_FENCE = 0;
    private final GlDevice device;
    private final GlStateManager stateManager;
    private final GlTransientMemory transientMemory;
    private final int readFbo;
    private final int drawFbo;
    private GlRenderPipeline lastPipeline;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final long[] fences = new long[2];
    private long currentSubmitIndex = 2;
    private final List<FrameBufferAttachment> renderPassAttachments = new ArrayList();

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: com.mojang.renderpearl.backend.opengl.GlCommandEncoder.setupDraw(com.mojang.renderpearl.backend.opengl.GlRenderPass):void, file: client (1).jar:com/mojang/renderpearl/backend/opengl/GlCommandEncoder.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    private void setupDraw(com.mojang.renderpearl.backend.opengl.GlRenderPass r1) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: com.mojang.renderpearl.backend.opengl.GlCommandEncoder.setupDraw(com.mojang.renderpearl.backend.opengl.GlRenderPass):void, file: client (1).jar:com/mojang/renderpearl/backend/opengl/GlCommandEncoder.class
        */
        throw new UnsupportedOperationException("Method not decompiled: com.mojang.renderpearl.backend.opengl.GlCommandEncoder.setupDraw(com.mojang.renderpearl.backend.opengl.GlRenderPass):void");
    }

    static {
        $assertionsDisabled = !GlCommandEncoder.class.desiredAssertionStatus();
        LOGGER = LogUtils.getLogger();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GlCommandEncoder(final GlDevice device) {
        this.device = device;
        this.stateManager = device.stateManager();
        this.transientMemory = device.getDeviceInfo().features().persistentMapping() ? new GlTransientMemory.PersistentMapping(device, this) : new GlTransientMemory.Fallback(device, this);
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.transientMemory.close();
    }

    public long currentSubmitIndex() {
        return this.currentSubmitIndex;
    }

    public int currentSubmitSlot() {
        return (int) (this.currentSubmitIndex % 2);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void submit() {
        this.device.ensureCurrent();
        this.fences[currentSubmitSlot()] = GL33C.glFenceSync((int) GlConst.GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
        this.currentSubmitIndex++;
        if (!awaitSubmit(this.currentSubmitIndex - 2, -1L)) {
            throw new IllegalStateException("Failed to wait for frame completion");
        }
        this.transientMemory.rotate();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean awaitSubmit(final long index, final long timeoutNS) {
        if (this.currentSubmitIndex > index + 2) {
            return true;
        }
        if (index == this.currentSubmitIndex) {
            if (timeoutNS == 0) {
                return false;
            }
            throw new IllegalStateException("Cannot wait on a fence for the current submit");
        }
        int submitSlot = (int) (index % 2);
        long fence = this.fences[submitSlot];
        if (fence == 0) {
            return true;
        }
        this.device.ensureCurrent();
        int result = GL33C.glClientWaitSync(fence, 1, timeoutNS);
        if (result == 37147) {
            return false;
        }
        if (result == 37149) {
            throw new IllegalStateException("Failed to complete GPU fence: " + GL33C.glGetError());
        }
        GL33C.glDeleteSync(this.fences[submitSlot]);
        this.fences[submitSlot] = 0;
        return true;
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public TransientMemory transientMemory() {
        return this.transientMemory;
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public RenderPassBackend createRenderPass(final RenderPassDescriptor descriptor) {
        this.device.ensureCurrent();
        this.device.debugLabels().pushDebugGroup(descriptor.label());
        this.stateManager._depthMask(true);
        this.stateManager._colorMask(15);
        GL33C.glStencilMask(-1);
        int width = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getWidth(0);
        int height = ((RenderPassDescriptor.Attachment) descriptor.attachments().getFirst()).textureView().getHeight(0);
        GL33C.glViewport(0, 0, width, height);
        RenderPass.RenderArea renderArea = descriptor.renderArea();
        this.stateManager._enableScissorTest();
        GL33C.glScissor(renderArea.x(), renderArea.y(), renderArea.width(), renderArea.height());
        this.renderPassAttachments.clear();
        for (RenderPassDescriptor.Attachment attachment : descriptor.attachments()) {
            this.renderPassAttachments.add((GlTextureView) attachment.textureView());
            if (attachment.clearValue() != null) {
                GpuFormat format = attachment.textureView().texture().getFormat();
                if (format.hasColorAspect()) {
                    int clearFBO = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), List.of((GlTextureView) attachment.textureView()), null);
                    this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, clearFBO);
                    GL33C.glDrawBuffers((int) GlConst.GL_COLOR_ATTACHMENT0);
                    Vector4fc clearColor = attachment.clearValue().color();
                    GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
                    GL33C.glClear((int) GlConst.GL_COLOR_BUFFER_BIT);
                } else {
                    int clearFBO2 = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), List.of(), (GlTextureView) attachment.textureView());
                    this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, clearFBO2);
                    float clearDepth = attachment.clearValue().depth();
                    int clearStencil = attachment.clearValue().stencil();
                    GL33C.glClearDepth(clearDepth);
                    GL33C.glClearStencil(clearStencil);
                    if (format.hasDepthAspect()) {
                        GL33C.glClear(256);
                    }
                    if (format.hasStencilAspect()) {
                        GL33C.glClear(1024);
                    }
                }
            }
        }
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
        beginSubpass(descriptor.layout(), 0);
        ScissorState scissorState = new ScissorState();
        scissorState.enable(renderArea.x(), renderArea.y(), renderArea.width(), renderArea.height());
        return new GlRenderPass(this, this.device, scissorState, descriptor.layout());
    }

    public void beginSubpass(final RenderPassLayout layout, final int subpassIndex) {
        FrameBufferAttachment depthAttachment;
        RenderPassLayout.Subpass subpassLayout = layout.subpass(subpassIndex);
        int[] drawBuffers = new int[subpassLayout.colorAttachments().size()];
        List<FrameBufferAttachment> referenceArrayList = new ReferenceArrayList<>();
        referenceArrayList.size(subpassLayout.colorAttachments().size());
        for (int i = 0; i < drawBuffers.length; i++) {
            int attachment = subpassLayout.colorAttachments().getByte(i);
            if (attachment != -1) {
                drawBuffers[i] = GlConst.GL_COLOR_ATTACHMENT0 + i;
                referenceArrayList.set(i, this.renderPassAttachments.get(attachment));
            } else {
                drawBuffers[i] = 0;
            }
        }
        if (subpassLayout.depthStencilAttachment() != -1) {
            depthAttachment = this.renderPassAttachments.get(subpassLayout.depthStencilAttachment());
        } else {
            depthAttachment = null;
        }
        int fbo = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), referenceArrayList, depthAttachment);
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, fbo);
        GL33C.glDrawBuffers(drawBuffers);
        this.lastPipeline = null;
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearColorTexture(final GpuTexture colorTexture, final Vector4fc clearColor) {
        this.device.ensureCurrent();
        GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
        this.stateManager._disableScissorTest();
        this.stateManager._colorMask(15);
        for (int i = 0; i < colorTexture.getMipLevels(); i++) {
            this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture) colorTexture).id, 0, 0, i, GlConst.GL_FRAMEBUFFER);
            GlStateManager._clear(GlConst.GL_COLOR_BUFFER_BIT);
        }
        GL33C.glFramebufferTexture2D((int) GlConst.GL_FRAMEBUFFER, (int) GlConst.GL_COLOR_ATTACHMENT0, (int) GlConst.GL_TEXTURE_2D, 0, 0);
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final Vector4fc clearColor, final GpuTexture depthTexture, final double clearDepth) {
        this.device.ensureCurrent();
        this.stateManager._disableScissorTest();
        GL33C.glClearDepth(clearDepth);
        GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
        this.stateManager._depthMask(true);
        this.stateManager._colorMask(15);
        for (int i = 0; i < colorTexture.getMipLevels(); i++) {
            int fbo = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), Collections.singletonList((GlTexture) colorTexture), (GlTexture) depthTexture, i);
            this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, fbo);
            GlStateManager._clear(16640);
        }
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
        this.device.ensureCurrent();
        GL33C.glClearDepth(clearDepth);
        this.stateManager._depthMask(true);
        this.stateManager._disableScissorTest();
        for (int i = 0; i < depthTexture.getMipLevels(); i++) {
            this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, 0, ((GlTexture) depthTexture).id, 0, i, GlConst.GL_FRAMEBUFFER);
            GL33C.glDrawBuffer(0);
            GlStateManager._clear(256);
        }
        GL33C.glDrawBuffer((int) GlConst.GL_COLOR_ATTACHMENT0);
        GL33C.glFramebufferTexture2D((int) GlConst.GL_FRAMEBUFFER, (int) GlConst.GL_DEPTH_ATTACHMENT, (int) GlConst.GL_TEXTURE_2D, 0, 0);
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void clearStencilTexture(final GpuTexture stencilTexture, final byte clearStencil) {
        this.device.ensureCurrent();
        GL33C.glClearStencil(clearStencil);
        this.stateManager._depthMask(true);
        this.stateManager._disableScissorTest();
        for (int i = 0; i < stencilTexture.getMipLevels(); i++) {
            this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, 0, 0, ((GlTexture) stencilTexture).id, i, GlConst.GL_FRAMEBUFFER);
            GL33C.glDrawBuffer(0);
            GlStateManager._clear(1024);
        }
        GL33C.glDrawBuffer((int) GlConst.GL_COLOR_ATTACHMENT0);
        GL33C.glFramebufferTexture2D((int) GlConst.GL_FRAMEBUFFER, 36128, (int) GlConst.GL_TEXTURE_2D, 0, 0);
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeToBuffer(final GpuBufferSlice slice, final ByteBuffer data) {
        this.device.ensureCurrent();
        GlBuffer buffer = (GlBuffer) slice.buffer();
        buffer.checkCanBeUsed();
        this.device.directStateAccess().bufferSubData(buffer.handle(), slice.offset(), data, buffer.usage());
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyToBuffer(final GpuBufferSlice source, final GpuBufferSlice target) {
        this.device.ensureCurrent();
        GlBuffer sourceBuffer = (GlBuffer) source.buffer();
        GlBuffer targetBuffer = (GlBuffer) target.buffer();
        sourceBuffer.checkCanBeUsed();
        targetBuffer.checkCanBeUsed();
        this.device.directStateAccess().copyBufferSubData(sourceBuffer.handle(), targetBuffer.handle(), source.offset(), target.offset(), source.length());
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeToTexture(final GpuTexture destination, final ByteBuffer source, final int mipLevel, final int depthOrLayer, final int destX, final int destY, final int width, final int height) {
        int target;
        this.device.ensureCurrent();
        GlStateManager.clearGlErrors();
        if ((destination.usage() & 16) != 0) {
            target = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
            GL33C.glBindTexture(34067, ((GlTexture) destination).id);
        } else {
            target = 3553;
            this.stateManager._bindTexture(((GlTexture) destination).id);
        }
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_ROW_LENGTH, width);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_SKIP_PIXELS, 0);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_SKIP_ROWS, 0);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_ALIGNMENT, destination.getFormat().byteAlignment());
        GL33C.glTexSubImage2D(target, mipLevel, destX, destY, width, height, GlConst.toGlExternalId(destination.getFormat()), GlConst.toGlType(destination.getFormat()), source);
        int error = GL33C.glGetError();
        if (error != 0) {
            throw new IllegalStateException("Couldn't perform writeToTexture for destination texture " + destination.getLabel() + ": GL error " + error);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyBufferToTexture(final GpuBufferSlice source, final int sourceX, final int sourceY, final int sourceWidth, final int sourceHeight, final GpuTexture destination, final int destinationX, final int destinationY, final int copyWidth, final int copyHeight, final int mipLevel, final int arrayLayer) {
        int target;
        this.device.ensureCurrent();
        GlStateManager.clearGlErrors();
        if ((destination.usage() & 16) != 0) {
            target = GlConst.CUBEMAP_TARGETS[arrayLayer % 6];
            GL33C.glBindTexture(34067, ((GlTexture) destination).id);
        } else {
            target = 3553;
            this.stateManager._bindTexture(((GlTexture) destination).id);
        }
        int texelSize = destination.getFormat().blockSize();
        long skipTexels = sourceX + (sourceY * sourceWidth);
        long skipBytes = skipTexels * texelSize;
        GlBuffer sourceGlBuffer = (GlBuffer) source.buffer();
        GL33C.glBindBuffer((int) GlConst.GL_PIXEL_UNPACK_BUFFER, sourceGlBuffer.handle());
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_ROW_LENGTH, sourceWidth);
        GL33C.glPixelStorei(32878, sourceHeight);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_SKIP_PIXELS, 0);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_SKIP_ROWS, 0);
        GL33C.glPixelStorei((int) GlConst.GL_UNPACK_ALIGNMENT, destination.getFormat().byteAlignment());
        GL33C.glTexSubImage2D(target, mipLevel, destinationX, destinationY, copyWidth, copyHeight, GlConst.toGlExternalId(destination.getFormat()), GlConst.toGlType(destination.getFormat()), source.offset() + skipBytes);
        GL33C.glBindBuffer((int) GlConst.GL_PIXEL_UNPACK_BUFFER, 0);
        int error = GL33C.glGetError();
        if (error != 0) {
            throw new IllegalStateException("Couldn't perform copyBufferToTexture for destination texture " + destination.getLabel() + ": GL error " + error);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final int mipLevel, final int x, final int y, final int width, final int height) {
        this.device.ensureCurrent();
        ((GlBuffer) destination).checkCanBeUsed();
        GlStateManager.clearGlErrors();
        boolean isDepth = source.getFormat().hasDepthAspect();
        int textureId = ((GlTexture) source).glId();
        this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, !isDepth ? textureId : 0, isDepth ? textureId : 0, 0, mipLevel, GlConst.GL_READ_FRAMEBUFFER);
        GL33C.glBindBuffer((int) GlConst.GL_PIXEL_PACK_BUFFER, ((GlBuffer) destination).handle());
        GL33C.glPixelStorei((int) GlConst.GL_PACK_ALIGNMENT, source.getFormat().byteAlignment());
        GL33C.glPixelStorei((int) GlConst.GL_PACK_ROW_LENGTH, width);
        GL33C.glReadPixels(x, y, width, height, GlConst.toGlExternalId(source.getFormat()), GlConst.toGlType(source.getFormat()), offset);
        GL33C.glFramebufferTexture2D((int) GlConst.GL_READ_FRAMEBUFFER, isDepth ? GlConst.GL_DEPTH_ATTACHMENT : GlConst.GL_COLOR_ATTACHMENT0, (int) GlConst.GL_TEXTURE_2D, 0, mipLevel);
        this.stateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
        GL33C.glBindBuffer((int) GlConst.GL_PIXEL_PACK_BUFFER, 0);
        int error = GL33C.glGetError();
        if (error != 0) {
            throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + source.getLabel() + ": GL error " + error);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void copyTextureToTexture(final GpuTexture source, final GpuTexture destination, final int mipLevel, final int destX, final int destY, final int sourceX, final int sourceY, final int width, final int height) {
        this.device.ensureCurrent();
        GlStateManager.clearGlErrors();
        this.stateManager._disableScissorTest();
        GpuFormat srcFormat = source.getFormat();
        int sourceId = ((GlTexture) source).glId();
        int destId = ((GlTexture) destination).glId();
        boolean hasDepth = srcFormat.hasDepthAspect();
        boolean hasStencil = srcFormat.hasStencilAspect();
        this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, (hasDepth || hasStencil) ? 0 : sourceId, hasDepth ? sourceId : 0, 0, hasStencil ? sourceId : 0, 0);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, (hasDepth || hasStencil) ? 0 : destId, hasDepth ? destId : 0, 0, hasStencil ? destId : 0, 0);
        int bufferMask = 0;
        if (srcFormat.hasColorAspect()) {
            bufferMask = 0 | GlConst.GL_COLOR_BUFFER_BIT;
        }
        if (srcFormat.hasDepthAspect()) {
            bufferMask |= 256;
        }
        if (srcFormat.hasStencilAspect()) {
            bufferMask |= 1024;
        }
        this.device.directStateAccess().blitFrameBuffers(this.readFbo, this.drawFbo, sourceX, sourceY, sourceX + width, sourceY + height, destX, destY, destX + width, destY + height, bufferMask, GlConst.GL_NEAREST);
        int error = GL33C.glGetError();
        if (error != 0) {
            throw new IllegalStateException("Couldn't perform copyToTexture for texture " + source.getLabel() + " to " + destination.getLabel() + ": GL error " + error);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void presentTexture(final long windowHandle, final GpuTextureView textureView, final int swapchainWidth, final int swapchainHeight) {
        this.device.makeCurrent(windowHandle);
        int destY = Math.max(0, swapchainHeight - textureView.getHeight(0));
        int copyWidth = Math.min(swapchainWidth, textureView.getWidth(0));
        int copyHeight = Math.min(swapchainHeight, textureView.getHeight(0));
        this.stateManager._disableScissorTest();
        GL33C.glViewport(0, 0, textureView.getWidth(0), textureView.getHeight(0));
        this.stateManager._depthMask(true);
        this.stateManager._colorMask(15);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture) textureView.texture()).glId(), 0, 0, 0, 0);
        this.device.directStateAccess().blitFrameBuffers(this.drawFbo, 0, 0, 0, copyWidth, copyHeight, 0, destY, copyWidth, copyHeight + destY, GlConst.GL_COLOR_BUFFER_BIT, GlConst.GL_NEAREST);
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public GpuFence createFence() {
        return new GlFence(this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void executeDraw(final GlRenderPass renderPass, final int baseVertex, final int firstIndex, final int drawCount, final IndexType indexType, final int instanceCount, final int firstInstance) {
        this.device.ensureCurrent();
        setupDraw(renderPass);
        if (indexType != null) {
            if (firstInstance > 0) {
                ARBBaseInstance.glDrawElementsInstancedBaseVertexBaseInstance(renderPass.pipeline.primitiveTopology(), drawCount, GlConst.toGl(indexType), firstIndex * indexType.bytes, instanceCount, baseVertex, firstInstance);
            } else {
                GL33C.glDrawElementsInstancedBaseVertex(renderPass.pipeline.primitiveTopology(), drawCount, GlConst.toGl(indexType), firstIndex * indexType.bytes, instanceCount, baseVertex);
            }
        } else if (firstInstance > 0) {
            ARBBaseInstance.glDrawArraysInstancedBaseInstance(renderPass.pipeline.primitiveTopology(), baseVertex, drawCount, instanceCount, firstInstance);
        } else {
            GL33C.glDrawArraysInstanced(renderPass.pipeline.primitiveTopology(), baseVertex, drawCount, instanceCount);
        }
    }

    public void executeDraws(final GlRenderPass renderPass, final IndexType indexType, final PointerBuffer firstIndexOffsets, final IntBuffer indexCounts, final IntBuffer vertexOffsets, final int drawCount) {
        this.device.ensureCurrent();
        setupDraw(renderPass);
        if (indexType == null) {
            GL33C.nglMultiDrawArrays(renderPass.pipeline.primitiveTopology(), MemoryUtil.memAddress(vertexOffsets), MemoryUtil.memAddress(indexCounts), drawCount);
        } else if (!$assertionsDisabled && firstIndexOffsets == null) {
            throw new AssertionError();
        } else {
            GL33C.nglMultiDrawElementsBaseVertex(renderPass.pipeline.primitiveTopology(), MemoryUtil.memAddress(indexCounts), GlConst.toGl(indexType), MemoryUtil.memAddress(firstIndexOffsets), drawCount, MemoryUtil.memAddress(vertexOffsets));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void executeDrawIndirect(final GlRenderPass renderPass, final IndexType indexType, final GlBuffer commands, final long offset, final int drawCount) {
        this.device.ensureCurrent();
        setupDraw(renderPass);
        GL33C.glBindBuffer(36671, commands.handle());
        if (indexType == null) {
            if (drawCount > 1) {
                ARBMultiDrawIndirect.glMultiDrawArraysIndirect(renderPass.pipeline.primitiveTopology(), offset, drawCount, 0);
            } else {
                ARBDrawIndirect.glDrawArraysIndirect(renderPass.pipeline.primitiveTopology(), offset);
            }
        } else if (drawCount > 1) {
            ARBMultiDrawIndirect.glMultiDrawElementsIndirect(renderPass.pipeline.primitiveTopology(), GlConst.toGl(indexType), offset, drawCount, 0);
        } else {
            ARBDrawIndirect.glDrawElementsIndirect(renderPass.pipeline.primitiveTopology(), GlConst.toGl(indexType), offset);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void submitRenderPass() {
        this.device.ensureCurrent();
        this.stateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
        this.device.debugLabels().popDebugGroup();
    }

    @Override // com.mojang.renderpearl.backend.api.CommandEncoderBackend
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        ((GlQueryPool) pool).writeTimestamp(index);
    }
}
