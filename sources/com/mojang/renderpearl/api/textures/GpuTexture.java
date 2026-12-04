package com.mojang.renderpearl.api.textures;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* loaded from: client (1).jar:com/mojang/renderpearl/api/textures/GpuTexture.class */
public interface GpuTexture extends UncheckedAutoCloseable {
    public static final int USAGE_COPY_DST = 1;
    public static final int USAGE_COPY_SRC = 2;
    public static final int USAGE_TEXTURE_BINDING = 4;
    public static final int USAGE_RENDER_ATTACHMENT = 8;
    public static final int USAGE_CUBEMAP_COMPATIBLE = 16;

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:com/mojang/renderpearl/api/textures/GpuTexture$Usage.class */
    public @interface Usage {
    }

    int getWidth(int mipLevel);

    int getHeight(int mipLevel);

    int getDepthOrLayers();

    int getMipLevels();

    GpuFormat getFormat();

    int usage();

    String getLabel();

    boolean isClosed();
}
