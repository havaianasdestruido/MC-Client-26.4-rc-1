package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureProvider2d.class */
public class TextureProvider2d implements TextureProvider<TextureContents, TextureResources> {
    public static final TextureProvider2d INSTANCE = new TextureProvider2d();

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
        AddressMode addressMode = state.clamp() ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT;
        FilterMode minMag = state.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
        GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(addressMode, addressMode, minMag, minMag, false);
        Objects.requireNonNull(identifier);
        return TextureResources.from2dImage(this::toString, state.image(), sampler);
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void dumpContents(final Identifier identifier, final Path outputDirectory, final TextureResources texture) {
        texture.dumpContents(identifier, outputDirectory);
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void releaseTexture(final TextureResources texture) {
        texture.close();
    }
}
