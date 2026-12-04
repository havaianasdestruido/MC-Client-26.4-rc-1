package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;

/* loaded from: client (1).jar:com/mojang/blaze3d/pipeline/TextureTarget.class */
public class TextureTarget extends RenderTarget {
    public TextureTarget(final String label, final int width, final int height, final GpuFormat colorFormat, final GpuFormat depthFormat) {
        super(label, colorFormat, depthFormat);
        RenderSystem.assertOnRenderThread();
        resize(width, height);
    }
}
