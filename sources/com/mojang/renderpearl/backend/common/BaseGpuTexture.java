package com.mojang.renderpearl.backend.common;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/common/BaseGpuTexture.class */
public abstract class BaseGpuTexture implements GpuTexture {
    private final GpuFormat format;
    private final int width;
    private final int height;
    private final int depthOrLayers;
    private final int mipLevels;
    private final int usage;
    private final String label;

    public BaseGpuTexture(final int usage, final String label, final GpuFormat format, final int width, final int height, final int depthOrLayers, final int mipLevels) {
        this.usage = usage;
        this.label = label;
        this.format = format;
        this.width = width;
        this.height = height;
        this.depthOrLayers = depthOrLayers;
        this.mipLevels = mipLevels;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public int getWidth(final int mipLevel) {
        return this.width >> mipLevel;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public int getHeight(final int mipLevel) {
        return this.height >> mipLevel;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public int getDepthOrLayers() {
        return this.depthOrLayers;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public int getMipLevels() {
        return this.mipLevels;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public GpuFormat getFormat() {
        return this.format;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public int usage() {
        return this.usage;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTexture
    public String getLabel() {
        return this.label;
    }
}
