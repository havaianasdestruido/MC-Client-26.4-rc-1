package com.mojang.renderpearl.backend.opengl;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlUtil.class */
public class GlUtil {
    public static int selectBufferBindTarget(final int usage) {
        if ((usage & 32) != 0) {
            return GlConst.GL_ARRAY_BUFFER;
        }
        if ((usage & 64) != 0) {
            return GlConst.GL_ELEMENT_ARRAY_BUFFER;
        }
        if ((usage & 128) != 0) {
            return GlConst.GL_UNIFORM_BUFFER;
        }
        if ((usage & 512) != 0) {
            return 36671;
        }
        if ((usage & 256) != 0) {
            return 35882;
        }
        return GlConst.GL_COPY_WRITE_BUFFER;
    }
}
