package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/CubemapTextureProvider.class */
public class CubemapTextureProvider implements TextureProvider<TextureContents, TextureResources> {
    private static final String[] SUFFIXES = {"_1.png", "_3.png", "_5.png", "_4.png", "_0.png", "_2.png"};

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents prepareState(final ResourceManager resourceManager, final Identifier identifier) throws IOException {
        TextureContents first = TextureContents.load(resourceManager, identifier.withSuffix(SUFFIXES[0]));
        try {
            int width = first.image().getWidth();
            int height = first.image().getHeight();
            NativeImage stackedImage = new NativeImage(width, height * 6, false);
            first.image().copyRect(stackedImage, 0, 0, 0, 0, width, height, false, true);
            for (int i = 1; i < 6; i++) {
                TextureContents part = TextureContents.load(resourceManager, identifier.withSuffix(SUFFIXES[i]));
                if (part.image().getWidth() != width || part.image().getHeight() != height) {
                    throw new IOException("Image dimensions of cubemap '" + String.valueOf(identifier) + "' sides do not match: part 0 is " + width + "x" + height + ", but part " + i + " is " + part.image().getWidth() + "x" + part.image().getHeight());
                }
                part.image().copyRect(stackedImage, 0, 0, 0, i * height, width, height, false, true);
                if (part != null) {
                    part.close();
                }
            }
            TextureContents textureContents = new TextureContents(stackedImage, new TextureMetadataSection(true, false, MipmapStrategy.MEAN, 0.0f));
            if (first != null) {
                first.close();
            }
            return textureContents;
        } catch (Throwable th) {
            if (first != null) {
                try {
                    first.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureContents missingState() {
        NativeImage image = MissingTextureAtlasSprite.generateMissingImage(16, 96);
        return new TextureContents(image, null);
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public TextureResources createTexture(final TextureContents state, final Identifier identifier) {
        GpuDevice device = RenderSystem.getDevice();
        int width = state.image().getWidth();
        int height = state.image().getHeight() / 6;
        Objects.requireNonNull(identifier);
        GpuTexture texture = device.createTexture(this::toString, 21, GpuFormat.RGBA8_UNORM, width, height, 6, 1);
        GpuTextureView textureView = device.createTextureView(texture);
        GpuBufferSlice stagingBuffer = device.createCommandEncoder().transientMemory().uploadStaging(state.image().getPixelBytes(), 1L, 16);
        for (int i = 0; i < 6; i++) {
            device.createCommandEncoder().copyBufferToTexture(stagingBuffer, 0, height * i, state.image().getWidth(), state.image().getHeight(), texture, 0, 0, width, height, 0, i);
        }
        return new TextureResources(texture, textureView, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void dumpContents(final Identifier identifier, final Path outputDirectory, final TextureResources texture) {
    }

    @Override // net.minecraft.client.renderer.texture.TextureProvider
    public void releaseTexture(final TextureResources texture) {
        texture.close();
    }
}
