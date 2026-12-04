package com.mojang.renderpearl.backend.common;

import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/common/BaseGpuTextureView.class */
public abstract class BaseGpuTextureView implements GpuTextureView {
    private final GpuTexture texture;
    private final int baseMipLevel;
    private final int mipLevels;

    /* JADX INFO: Access modifiers changed from: protected */
    public BaseGpuTextureView(final GpuTexture texture, final int baseMipLevel, final int mipLevels) {
        this.texture = texture;
        this.baseMipLevel = baseMipLevel;
        this.mipLevels = mipLevels;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public GpuTexture texture() {
        return this.texture;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public int baseMipLevel() {
        return this.baseMipLevel;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public int mipLevels() {
        return this.mipLevels;
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public int getWidth(final int mipLevel) {
        return this.texture.getWidth(mipLevel + this.baseMipLevel);
    }

    @Override // com.mojang.renderpearl.api.textures.GpuTextureView
    public int getHeight(final int mipLevel) {
        return this.texture.getHeight(mipLevel + this.baseMipLevel);
    }
}
