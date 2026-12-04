package com.mojang.renderpearl.backend.opengl;

import java.nio.ByteBuffer;
import java.util.Set;
import org.lwjgl.opengl.ARBBufferStorage;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/DirectStateAccess.class */
public abstract class DirectStateAccess {
    protected final GlStateManager stateManager;

    public abstract int createBuffer();

    public abstract void bufferData(int buffer, long size, int usage);

    public abstract void bufferData(int buffer, ByteBuffer data, int usage);

    public abstract void bufferSubData(int buffer, long offset, ByteBuffer data, int usage);

    public abstract void bufferStorage(int buffer, long size, int usage);

    public abstract void bufferStorage(int buffer, ByteBuffer data, int usage);

    public abstract ByteBuffer mapBufferRange(int buffer, long offset, long length, int access, int usage);

    public abstract void unmapBuffer(int buffer, int usage);

    public abstract int createFrameBufferObject();

    public abstract void bindFrameBufferTextures(int fbo, int[] color, int[] colorMipLevels, int depth, int depthMipLevel, int stencil, int stencilMipLevel, int bindSlot);

    public abstract void blitFrameBuffers(int source, int dest, int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter);

    public abstract void flushMappedBufferRange(final int handle, final long offset, final long length, final int usage);

    public abstract void copyBufferSubData(int source, int target, long sourceOffset, long targetOffset, long length);

    public DirectStateAccess(final GlStateManager stateManager) {
        this.stateManager = stateManager;
    }

    public static DirectStateAccess create(final GlStateManager stateManager, final GLCapabilities capabilities, final Set<String> enabledExtensions, final GlHeuristics heuristics) {
        if (capabilities.GL_ARB_direct_state_access && GlDevice.USE_GL_ARB_direct_state_access && !heuristics.isGlOnDx12()) {
            enabledExtensions.add("GL_ARB_direct_state_access");
            return new Core(stateManager);
        }
        return new Emulated(stateManager);
    }

    public void bindFrameBufferTextures(final int fbo, final int color, final int depth, final int stencil, final int mipLevel, final int bindSlot) {
        bindFrameBufferTextures(fbo, new int[]{color}, new int[]{mipLevel}, depth, mipLevel, stencil, mipLevel, bindSlot);
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/DirectStateAccess$Core.class */
    private static class Core extends DirectStateAccess {
        public Core(final GlStateManager stateManager) {
            super(stateManager);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public int createBuffer() {
            GlStateManager.incrementTrackedBuffers();
            return ARBDirectStateAccess.glCreateBuffers();
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferData(final int buffer, final long size, final int usage) {
            ARBDirectStateAccess.glNamedBufferData(buffer, size, GlConst.bufferUsageToGlEnum(usage));
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferData(final int buffer, final ByteBuffer data, final int usage) {
            ARBDirectStateAccess.glNamedBufferData(buffer, data, GlConst.bufferUsageToGlEnum(usage));
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferSubData(final int buffer, final long offset, final ByteBuffer data, final int usage) {
            ARBDirectStateAccess.glNamedBufferSubData(buffer, offset, data);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferStorage(final int buffer, final long size, final int usage) {
            ARBDirectStateAccess.glNamedBufferStorage(buffer, size, GlConst.bufferUsageToGlFlag(usage));
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferStorage(final int buffer, final ByteBuffer data, final int usage) {
            ARBDirectStateAccess.glNamedBufferStorage(buffer, data, GlConst.bufferUsageToGlFlag(usage));
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public ByteBuffer mapBufferRange(final int buffer, final long offset, final long length, final int flags, final int usage) {
            return ARBDirectStateAccess.glMapNamedBufferRange(buffer, offset, length, flags);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void unmapBuffer(final int buffer, final int usage) {
            ARBDirectStateAccess.glUnmapNamedBuffer(buffer);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public int createFrameBufferObject() {
            return ARBDirectStateAccess.glCreateFramebuffers();
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bindFrameBufferTextures(final int fbo, final int[] color, final int[] colorMipLevels, final int depth, final int depthMipLevel, final int stencil, final int stencilMipLevel, final int bindSlot) {
            for (int i = 0; i < color.length; i++) {
                ARBDirectStateAccess.glNamedFramebufferTexture(fbo, GlConst.GL_COLOR_ATTACHMENT0 + i, color[i], colorMipLevels[i]);
            }
            ARBDirectStateAccess.glNamedFramebufferTexture(fbo, (int) GlConst.GL_DEPTH_ATTACHMENT, depth, depthMipLevel);
            ARBDirectStateAccess.glNamedFramebufferTexture(fbo, 36128, stencil, stencilMipLevel);
            if (bindSlot != 0) {
                this.stateManager._glBindFramebuffer(bindSlot, fbo);
            }
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void blitFrameBuffers(final int source, final int dest, final int srcX0, final int srcY0, final int srcX1, final int srcY1, final int dstX0, final int dstY0, final int dstX1, final int dstY1, final int mask, final int filter) {
            ARBDirectStateAccess.glBlitNamedFramebuffer(source, dest, srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void flushMappedBufferRange(final int handle, final long offset, final long length, final int usage) {
            ARBDirectStateAccess.glFlushMappedNamedBufferRange(handle, offset, length);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void copyBufferSubData(final int source, final int target, final long sourceOffset, final long targetOffset, final long length) {
            ARBDirectStateAccess.glCopyNamedBufferSubData(source, target, sourceOffset, targetOffset, length);
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/DirectStateAccess$Emulated.class */
    private static class Emulated extends DirectStateAccess {
        public Emulated(final GlStateManager stateManager) {
            super(stateManager);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public int createBuffer() {
            return GlStateManager._glGenBuffers();
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferData(final int buffer, final long size, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            GL33C.glBufferData(target, size, GlConst.bufferUsageToGlEnum(usage));
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferData(final int buffer, final ByteBuffer data, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            GL33C.glBufferData(target, data, GlConst.bufferUsageToGlEnum(usage));
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferSubData(final int buffer, final long offset, final ByteBuffer data, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            GL33C.glBufferSubData(target, offset, data);
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferStorage(final int buffer, final long size, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            ARBBufferStorage.glBufferStorage(target, size, GlConst.bufferUsageToGlFlag(usage));
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bufferStorage(final int buffer, final ByteBuffer data, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            ARBBufferStorage.glBufferStorage(target, data, GlConst.bufferUsageToGlFlag(usage));
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public ByteBuffer mapBufferRange(final int buffer, final long offset, final long length, final int access, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            ByteBuffer byteBuffer = GL33C.glMapBufferRange(target, offset, length, access);
            GL33C.glBindBuffer(target, 0);
            return byteBuffer;
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void unmapBuffer(final int buffer, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            GL33C.glUnmapBuffer(target);
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void flushMappedBufferRange(final int buffer, final long offset, final long length, final int usage) {
            int target = GlUtil.selectBufferBindTarget(usage);
            GL33C.glBindBuffer(target, buffer);
            GL33C.glFlushMappedBufferRange(target, offset, length);
            GL33C.glBindBuffer(target, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void copyBufferSubData(final int source, final int target, final long sourceOffset, final long targetOffset, final long length) {
            GL33C.glBindBuffer((int) GlConst.GL_COPY_READ_BUFFER, source);
            GL33C.glBindBuffer((int) GlConst.GL_COPY_WRITE_BUFFER, target);
            GL33C.glCopyBufferSubData((int) GlConst.GL_COPY_READ_BUFFER, (int) GlConst.GL_COPY_WRITE_BUFFER, sourceOffset, targetOffset, length);
            GL33C.glBindBuffer((int) GlConst.GL_COPY_READ_BUFFER, 0);
            GL33C.glBindBuffer((int) GlConst.GL_COPY_WRITE_BUFFER, 0);
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public int createFrameBufferObject() {
            return GL33C.glGenFramebuffers();
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void bindFrameBufferTextures(final int fbo, final int[] color, final int[] colorMipLevels, final int depth, final int depthMipLevel, final int stencil, final int stencilMipLevel, final int bindSlot) {
            int tempBindSlot = bindSlot == 0 ? GlConst.GL_DRAW_FRAMEBUFFER : bindSlot;
            int oldFbo = this.stateManager.getFrameBuffer(tempBindSlot);
            this.stateManager._glBindFramebuffer(tempBindSlot, fbo);
            for (int i = 0; i < color.length; i++) {
                GL33C.glFramebufferTexture2D(tempBindSlot, GlConst.GL_COLOR_ATTACHMENT0 + i, (int) GlConst.GL_TEXTURE_2D, color[i], colorMipLevels[i]);
            }
            GL33C.glFramebufferTexture2D(tempBindSlot, (int) GlConst.GL_DEPTH_ATTACHMENT, (int) GlConst.GL_TEXTURE_2D, depth, depthMipLevel);
            GL33C.glFramebufferTexture2D(tempBindSlot, 36128, (int) GlConst.GL_TEXTURE_2D, stencil, stencilMipLevel);
            if (bindSlot == 0) {
                this.stateManager._glBindFramebuffer(tempBindSlot, oldFbo);
            }
        }

        @Override // com.mojang.renderpearl.backend.opengl.DirectStateAccess
        public void blitFrameBuffers(final int source, final int dest, final int srcX0, final int srcY0, final int srcX1, final int srcY1, final int dstX0, final int dstY0, final int dstX1, final int dstY1, final int mask, final int filter) {
            int oldRead = this.stateManager.getFrameBuffer(GlConst.GL_READ_FRAMEBUFFER);
            int oldDraw = this.stateManager.getFrameBuffer(GlConst.GL_DRAW_FRAMEBUFFER);
            this.stateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, source);
            this.stateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, dest);
            GL33C.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
            this.stateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, oldRead);
            this.stateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, oldDraw);
        }
    }
}
