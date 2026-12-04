package com.mojang.renderpearl.backend.opengl;

import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import com.mojang.renderpearl.util.PlatformUtil;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.IntStream;
import org.joml.Vector4fc;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager.class */
public class GlStateManager {
    private static final Plot PLOT_TEXTURES = TracyClient.createPlot("GPU Textures");
    private static int numTextures = 0;
    private static final Plot PLOT_BUFFERS = TracyClient.createPlot("GPU Buffers");
    private static int numBuffers = 0;
    private int activeTexture;
    private static final int TEXTURE_COUNT = 12;
    private int readFbo;
    private int writeFbo;
    private final BlendState blend = new BlendState();
    private final boolean[] blendEnable = new boolean[8];
    private final DepthState depth = new DepthState();
    private final CullState cull = new CullState();
    private final PolygonOffsetState polyOffset = new PolygonOffsetState();
    private final ScissorState scissor = new ScissorState();
    private final TextureState[] TEXTURES = (TextureState[]) IntStream.range(0, 12).mapToObj(i -> {
        return new TextureState();
    }).toArray(x$0 -> {
        return new TextureState[x$0];
    });
    private final int[] COLOR_MASK = new int[8];

    public GlStateManager() {
        Arrays.setAll(this.COLOR_MASK, i -> {
            return 15;
        });
        Arrays.fill(this.blendEnable, false);
    }

    public void _disableScissorTest() {
        this.scissor.mode.disable();
    }

    public void _enableScissorTest() {
        this.scissor.mode.enable();
    }

    public void _disableDepthTest() {
        this.depth.mode.disable();
    }

    public void _enableDepthTest() {
        this.depth.mode.enable();
    }

    public void _depthFunc(final int func) {
        if (func != this.depth.func) {
            this.depth.func = func;
            GL33C.glDepthFunc(func);
        }
    }

    public void _depthMask(final boolean mask) {
        if (mask != this.depth.mask) {
            this.depth.mask = mask;
            GL33C.glDepthMask(mask);
        }
    }

    public void _disableBlend(final int index) {
        if (!this.blendEnable[index]) {
            return;
        }
        this.blendEnable[index] = false;
        GL33C.glDisablei(3042, index);
    }

    public void _enableBlend(final int index) {
        if (this.blendEnable[index]) {
            return;
        }
        this.blendEnable[index] = true;
        GL33C.glEnablei(3042, index);
    }

    public void _blendFuncSeparate(final int srcRgb, final int dstRgb, final int srcAlpha, final int dstAlpha) {
        if (srcRgb != this.blend.srcRgb || dstRgb != this.blend.dstRgb || srcAlpha != this.blend.srcAlpha || dstAlpha != this.blend.dstAlpha) {
            this.blend.srcRgb = srcRgb;
            this.blend.dstRgb = dstRgb;
            this.blend.srcAlpha = srcAlpha;
            this.blend.dstAlpha = dstAlpha;
            GL33C.glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
        }
    }

    public void _blendEquationSeparate(final int modeRgb, final int modeAlpha) {
        if (modeRgb != this.blend.modeRgb || modeAlpha != this.blend.modeAlpha) {
            this.blend.modeRgb = modeRgb;
            this.blend.modeAlpha = modeAlpha;
            GL33C.glBlendEquationSeparate(modeRgb, modeAlpha);
        }
    }

    public void glShaderSource(final int shader, final String source) {
        byte[] encoded = source.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = MemoryUtil.memAlloc(encoded.length + 1);
        buffer.put(encoded);
        buffer.put((byte) 0);
        buffer.flip();
        try {
            MemoryStack stack = MemoryStack.stackPush();
            PointerBuffer pointers = stack.mallocPointer(1);
            pointers.put(buffer);
            GL33C.nglShaderSource(shader, 1, pointers.address0(), 0L);
            if (stack != null) {
                stack.close();
            }
        } finally {
            MemoryUtil.memFree(buffer);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void incrementTrackedBuffers() {
        numBuffers++;
        PLOT_BUFFERS.setValue(numBuffers);
    }

    public static int _glGenBuffers() {
        incrementTrackedBuffers();
        return GL33C.glGenBuffers();
    }

    public static void _glDeleteBuffers(final int buffer) {
        numBuffers--;
        PLOT_BUFFERS.setValue(numBuffers);
        GL33C.glDeleteBuffers(buffer);
    }

    public void _glBindFramebuffer(final int target, final int framebuffer) {
        if ((target == 36008 || target == 36160) && this.readFbo != framebuffer) {
            GL33C.glBindFramebuffer((int) GlConst.GL_READ_FRAMEBUFFER, framebuffer);
            this.readFbo = framebuffer;
        }
        if ((target == 36009 || target == 36160) && this.writeFbo != framebuffer) {
            GL33C.glBindFramebuffer((int) GlConst.GL_DRAW_FRAMEBUFFER, framebuffer);
            this.writeFbo = framebuffer;
        }
    }

    public int getFrameBuffer(final int target) {
        if (target == 36008) {
            return this.readFbo;
        }
        if (target == 36009) {
            return this.writeFbo;
        }
        return 0;
    }

    public void _glDeleteFramebuffers(final int framebuffer) {
        GL33C.glDeleteFramebuffers(framebuffer);
        if (this.readFbo == framebuffer) {
            this.readFbo = 0;
        }
        if (this.writeFbo == framebuffer) {
            this.writeFbo = 0;
        }
    }

    public void _enableCull() {
        this.cull.enable.enable();
    }

    public void _disableCull() {
        this.cull.enable.disable();
    }

    public void _enablePolygonOffset() {
        this.polyOffset.fill.enable();
    }

    public void _disablePolygonOffset() {
        this.polyOffset.fill.disable();
    }

    public void _polygonOffset(final float factor, final float units) {
        if (factor != this.polyOffset.factor || units != this.polyOffset.units) {
            this.polyOffset.factor = factor;
            this.polyOffset.units = units;
            GL33C.glPolygonOffset(factor, units);
        }
    }

    public void _activeTexture(final int texture) {
        if (this.activeTexture != texture - GlConst.GL_TEXTURE0) {
            this.activeTexture = texture - GlConst.GL_TEXTURE0;
            GL33C.glActiveTexture(texture);
        }
    }

    public int _genTexture() {
        numTextures++;
        PLOT_TEXTURES.setValue(numTextures);
        return GL33C.glGenTextures();
    }

    public void _deleteTexture(final int id) {
        TextureState[] textureStateArr;
        GL33C.glDeleteTextures(id);
        for (TextureState state : this.TEXTURES) {
            if (state.binding == id) {
                state.binding = -1;
            }
        }
        numTextures--;
        PLOT_TEXTURES.setValue(numTextures);
    }

    public void _bindTexture(final int id) {
        if (id != this.TEXTURES[this.activeTexture].binding) {
            this.TEXTURES[this.activeTexture].binding = id;
            GL33C.glBindTexture((int) GlConst.GL_TEXTURE_2D, id);
        }
    }

    public void _colorMask(final int writeMask) {
        for (int i = 0; i < this.COLOR_MASK.length; i++) {
            if (writeMask != this.COLOR_MASK[i]) {
                this.COLOR_MASK[i] = writeMask;
                GL33C.glColorMaski(i, (writeMask & 1) != 0, (writeMask & 2) != 0, (writeMask & 4) != 0, (writeMask & 8) != 0);
            }
        }
    }

    public void _colorMask(final int index, final int writeMask) {
        if (writeMask != this.COLOR_MASK[index]) {
            this.COLOR_MASK[index] = writeMask;
            GL33C.glColorMaski(index, (writeMask & 1) != 0, (writeMask & 2) != 0, (writeMask & 4) != 0, (writeMask & 8) != 0);
        }
    }

    public static void _clear(final int mask) {
        GL33C.glClear(mask);
        if (PlatformUtil.IS_MACOS) {
            GL33C.glGetError();
        }
    }

    public static void _clearBuffer(final int index, final Vector4fc clearColor) {
        GL33C.glClearBufferfv(6144, index, new float[]{clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w()});
        if (PlatformUtil.IS_MACOS) {
            GL33C.glGetError();
        }
    }

    public static void _clearBuffer(final double clearDepth) {
        GL33C.glClearBufferfv(6145, 0, new float[]{(float) clearDepth});
        if (PlatformUtil.IS_MACOS) {
            GL33C.glGetError();
        }
    }

    public static void clearGlErrors() {
        do {
        } while (GL33C.glGetError() != 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$TextureState.class */
    public static class TextureState {
        public int binding;

        private TextureState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$BlendState.class */
    private static class BlendState {
        public int srcRgb = 1;
        public int dstRgb = 0;
        public int modeRgb = GlConst.GL_FUNC_ADD;
        public int srcAlpha = 1;
        public int dstAlpha = 0;
        public int modeAlpha = GlConst.GL_FUNC_ADD;

        private BlendState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$DepthState.class */
    private static class DepthState {
        public final BooleanState mode = new BooleanState(2929);
        public boolean mask = true;
        public int func = GlConst.GL_LESS;

        private DepthState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$CullState.class */
    private static class CullState {
        public final BooleanState enable = new BooleanState(2884);

        private CullState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$PolygonOffsetState.class */
    private static class PolygonOffsetState {
        public final BooleanState fill = new BooleanState(32823);
        public float factor;
        public float units;

        private PolygonOffsetState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$ScissorState.class */
    private static class ScissorState {
        public final BooleanState mode = new BooleanState(3089);

        private ScissorState() {
        }
    }

    /* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlStateManager$BooleanState.class */
    private static class BooleanState {
        private final int state;
        private boolean enabled;

        public BooleanState(final int state) {
            this.state = state;
        }

        public void disable() {
            setEnabled(false);
        }

        public void enable() {
            setEnabled(true);
        }

        public void setEnabled(final boolean enabled) {
            if (enabled != this.enabled) {
                this.enabled = enabled;
                if (enabled) {
                    GL33C.glEnable(this.state);
                } else {
                    GL33C.glDisable(this.state);
                }
            }
        }
    }
}
