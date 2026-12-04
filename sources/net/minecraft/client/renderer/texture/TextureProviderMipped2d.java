package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureProviderMipped2d.class */
public class TextureProviderMipped2d implements TextureProvider<TextureContents, TextureResources> {
    private final int maxMipLevel;

    public TextureProviderMipped2d(final int maxMipLevel) {
        this.maxMipLevel = maxMipLevel;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
        return TextureContents.load(resourceManager, identifier);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents missingState() {
        return TextureContents.createMissing();
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureResources createTexture(final TextureContents state, final Identifier identifier) {
        GpuDevice device = RenderSystem.getDevice();
        int mipLevel = clampMipLevel(state.image().getWidth(), state.image().getHeight());
        Transparency transparency = state.image().computeTransparency();
        NativeImage[] mips = MipmapGenerator.generateMipLevels(identifier, new NativeImage[]{state.image()}, mipLevel, MipmapStrategy.AUTO, 0.0f, transparency);
        Objects.requireNonNull(identifier);
        GpuTexture texture = device.createTexture(this::toString, 5, GpuFormat.RGBA8_UNORM, state.image().getWidth(), state.image().getHeight(), 1, mips.length);
        GpuTextureView textureView = device.createTextureView(texture);
        for (int level = 0; level < mips.length; level++) {
            mips[level].writeToGpuTexture(device.createCommandEncoder(), texture, level, 0, 0, 0);
        }
        for (int level2 = 1; level2 < mips.length; level2++) {
            mips[level2].close();
        }
        AddressMode addressMode = state.clamp() ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT;
        FilterMode minFilter = FilterMode.LINEAR;
        FilterMode magFilter = state.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
        GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(addressMode, addressMode, minFilter, magFilter, true);
        return new TextureResources(texture, textureView, sampler);
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void dumpContents(final Identifier identifier, final Path outputDirectory, final TextureResources texture) {
        texture.dumpContents(identifier, outputDirectory);
    }

    private int clampMipLevel(final int width, final int height) {
        int lowestTextureBit = Math.min(Integer.lowestOneBit(width), Integer.lowestOneBit(height));
        int minSize = Math.min(Math.min(width, height), lowestTextureBit);
        return Math.min(this.maxMipLevel, Mth.log2(minSize));
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void releaseTexture(final TextureResources texture) {
        texture.close();
    }
}
