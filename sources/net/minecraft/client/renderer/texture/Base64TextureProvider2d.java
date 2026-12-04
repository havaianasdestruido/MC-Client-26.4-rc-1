package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Objects;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.system.MemoryUtil;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/Base64TextureProvider2d.class */
public class Base64TextureProvider2d implements TextureProvider<TextureContents, TextureResources> {
    private final String encodedImage;

    public Base64TextureProvider2d(final String encodedImage) {
        this.encodedImage = encodedImage;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
        byte[] bytes = Base64.getDecoder().decode(this.encodedImage);
        ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);
        try {
            NativeImage image = NativeImage.read(buffer.put(bytes).flip());
            TextureContents textureContents = new TextureContents(image, new TextureMetadataSection(false, true, MipmapStrategy.AUTO, 0.0f));
            MemoryUtil.memFree(buffer);
            return textureContents;
        } catch (Throwable th) {
            MemoryUtil.memFree(buffer);
            throw th;
        }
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
