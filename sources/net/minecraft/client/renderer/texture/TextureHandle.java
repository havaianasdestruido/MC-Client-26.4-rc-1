package net.minecraft.client.renderer.texture;

import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureHandle.class */
public interface TextureHandle {
    GpuTextureView textureView();

    GpuSampler sampler();
}
