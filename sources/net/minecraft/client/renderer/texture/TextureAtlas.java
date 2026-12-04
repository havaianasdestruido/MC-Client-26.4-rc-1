package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.IOException;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureAtlas.class */
public class TextureAtlas implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Deprecated
    public static final Identifier LOCATION_BLOCKS = Identifier.withDefaultNamespace("textures/atlas/blocks.png");
    @Deprecated
    public static final Identifier LOCATION_ITEMS = Identifier.withDefaultNamespace("textures/atlas/items.png");
    @Deprecated
    public static final Identifier LOCATION_PARTICLES = Identifier.withDefaultNamespace("textures/atlas/particles.png");
    private TextureAtlasSprite missingSprite;
    private final TextureManager textureManager;
    private final Identifier location;
    private int width;
    private int height;
    private int maxMipLevel;
    private int mipLevelCount;
    private GpuBuffer spriteUbos;
    private List<TextureAtlasSprite> sprites = List.of();
    private List<SpriteContents.AnimationState> animatedTexturesStates = List.of();
    private Map<Identifier, TextureAtlasSprite> texturesByName = Map.of();
    private TextureResources texture = null;
    private GpuTextureView[] mipViews = new GpuTextureView[0];
    private final int maxSupportedTextureSize = RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSizeForFormat(GpuFormat.RGBA8_UNORM);

    public TextureAtlas(final TextureManager textureManager, final Identifier location) {
        this.textureManager = textureManager;
        this.location = location;
    }

    private void createTexture(final int newWidth, final int newHeight, final int newMipLevel) {
        LOGGER.info("Created: {}x{}x{} {}-atlas", new Object[]{Integer.valueOf(newWidth), Integer.valueOf(newHeight), Integer.valueOf(newMipLevel), this.location});
        GpuDevice device = RenderSystem.getDevice();
        Identifier identifier = this.location;
        Objects.requireNonNull(identifier);
        GpuTexture texture = device.createTexture(this::toString, 15, GpuFormat.RGBA8_UNORM, newWidth, newHeight, 1, newMipLevel + 1);
        GpuTextureView textureView = device.createTextureView(texture);
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        this.texture = new TextureResources(texture, textureView, sampler);
        this.textureManager.registerProvider(this.location, new ExternalTextureProvider(this.texture));
        this.width = newWidth;
        this.height = newHeight;
        this.maxMipLevel = newMipLevel;
        this.mipLevelCount = newMipLevel + 1;
        this.mipViews = new GpuTextureView[this.mipLevelCount];
        for (int level = 0; level <= this.maxMipLevel; level++) {
            this.mipViews[level] = device.createTextureView(texture, level, 1);
        }
    }

    public void upload(final SpriteLoader.Preparations preparations) {
        clearTextureData();
        createTexture(preparations.width(), preparations.height(), preparations.mipLevel());
        this.texturesByName = Map.copyOf(preparations.regions());
        this.missingSprite = this.texturesByName.get(MissingTextureAtlasSprite.getLocation());
        if (this.missingSprite == null) {
            throw new IllegalStateException("Atlas '" + String.valueOf(this.location) + "' (" + this.texturesByName.size() + " sprites) has no missing texture sprite");
        }
        ImmutableList.Builder<TextureAtlasSprite> spritesBuilder = ImmutableList.builder();
        int animatedSpriteCount = 0;
        for (TextureAtlasSprite sprite : preparations.regions().values()) {
            spritesBuilder.add(sprite);
            if (sprite.isAnimated()) {
                animatedSpriteCount++;
            }
        }
        this.sprites = spritesBuilder.build();
        if (animatedSpriteCount > 0) {
            ImmutableList.Builder<SpriteContents.AnimationState> animationStates = ImmutableList.builder();
            int spriteUboSize = Mth.roundToward(SpriteContents.UBO_SIZE, RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment());
            int uboBlockSize = spriteUboSize * this.mipLevelCount;
            ByteBuffer spriteUboBuffer = MemoryUtil.memAlloc(animatedSpriteCount * uboBlockSize);
            int animationIndex = 0;
            for (TextureAtlasSprite sprite2 : this.sprites) {
                if (sprite2.isAnimated()) {
                    sprite2.uploadSpriteUbo(spriteUboBuffer, animationIndex * uboBlockSize, this.maxMipLevel, this.width, this.height, spriteUboSize);
                    animationIndex++;
                }
            }
            GpuBuffer spriteUbos = RenderSystem.getDevice().createBuffer(() -> {
                return String.valueOf(this.location) + " sprite UBOs";
            }, 128, spriteUboBuffer);
            int animationIndex2 = 0;
            for (TextureAtlasSprite sprite3 : this.sprites) {
                if (sprite3.isAnimated()) {
                    SpriteContents.AnimationState animationState = sprite3.createAnimationState(spriteUbos.slice(animationIndex2 * uboBlockSize, uboBlockSize), spriteUboSize);
                    animationIndex2++;
                    if (animationState != null) {
                        animationStates.add(animationState);
                    }
                }
            }
            this.spriteUbos = spriteUbos;
            this.animatedTexturesStates = animationStates.build();
            MemoryUtil.memFree(spriteUboBuffer);
        }
        uploadInitialContents();
        if (SharedConstants.DEBUG_DUMP_TEXTURE_ATLAS) {
            Path dumpDir = TextureUtil.getDebugTexturePath();
            try {
                Files.createDirectories(dumpDir, new FileAttribute[0]);
                dumpSpriteNames(this.location, dumpDir);
                if (this.texture != null) {
                    this.texture.dumpContents(this.location, dumpDir);
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to dump atlas contents to {}", dumpDir);
            }
        }
    }

    private void uploadInitialContents() {
        GpuDevice device = RenderSystem.getDevice();
        int spriteUboSize = Mth.roundToward(SpriteContents.UBO_SIZE, device.getDeviceInfo().limits().minUniformOffsetAlignment());
        int uboBlockSize = spriteUboSize * this.mipLevelCount;
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true);
        List<TextureAtlasSprite> staticSprites = this.sprites.stream().filter(s -> {
            return !s.isAnimated();
        }).toList();
        List<GpuTextureView[]> scratchTextures = new ArrayList<>();
        ByteBuffer buffer = MemoryUtil.memAlloc(staticSprites.size() * uboBlockSize);
        for (int i = 0; i < staticSprites.size(); i++) {
            TextureAtlasSprite sprite = staticSprites.get(i);
            sprite.uploadSpriteUbo(buffer, i * uboBlockSize, this.maxMipLevel, this.width, this.height, spriteUboSize);
            GpuTexture scratchTexture = device.createTexture(() -> {
                return sprite.contents().name().toString();
            }, 5, GpuFormat.RGBA8_UNORM, sprite.contents().width(), sprite.contents().height(), 1, this.mipLevelCount);
            GpuTextureView[] views = new GpuTextureView[this.mipLevelCount];
            for (int level = 0; level <= this.maxMipLevel; level++) {
                sprite.uploadFirstFrame(scratchTexture, level);
                views[level] = device.createTextureView(scratchTexture);
            }
            scratchTextures.add(views);
        }
        GpuBuffer ubo = device.createBuffer(() -> {
            return "SpriteAnimationInfo";
        }, 128, buffer);
        for (int level2 = 0; level2 < this.mipLevelCount; level2++) {
            try {
                RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                    return "Animate " + String.valueOf(this.location);
                }, RenderPassLayouts.COLOR_ONLY, this.mipViews[level2], new GpuTextureView[0]);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.ANIMATE_SPRITE_BLIT, renderPass.activeSubpass()));
                for (int i2 = 0; i2 < staticSprites.size(); i2++) {
                    renderPass.setUniform("Sprite", scratchTextures.get(i2)[level2], sampler);
                    renderPass.setUniform("SpriteAnimationInfo", ubo.slice((i2 * uboBlockSize) + (level2 * spriteUboSize), SpriteContents.UBO_SIZE));
                    renderPass.draw(6, 1, 0, 0);
                }
                if (renderPass != null) {
                    renderPass.close();
                }
            } catch (Throwable th) {
                if (ubo != null) {
                    try {
                        ubo.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        if (ubo != null) {
            ubo.close();
        }
        for (GpuTextureView[] views2 : scratchTextures) {
            for (GpuTextureView view : views2) {
                view.close();
                view.texture().close();
            }
        }
        MemoryUtil.memFree(buffer);
        uploadAnimationFrames();
    }

    public void dumpSpriteNames(final Identifier selfId, final Path dir) {
        String outputId = selfId.toDebugFileName();
        Path outputPath = dir.resolve(outputId + ".txt");
        try {
            Writer output = Files.newBufferedWriter(outputPath, new OpenOption[0]);
            for (Map.Entry<Identifier, TextureAtlasSprite> e : this.texturesByName.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
                TextureAtlasSprite value = e.getValue();
                output.write(String.format(Locale.ROOT, "%s\tx=%d\ty=%d\tw=%d\th=%d%n", e.getKey(), Integer.valueOf(value.getX()), Integer.valueOf(value.getY()), Integer.valueOf(value.contents().width()), Integer.valueOf(value.contents().height())));
            }
            if (output != null) {
                output.close();
            }
        } catch (IOException e2) {
            LOGGER.warn("Failed to write file {}", outputPath, e2);
        }
    }

    public void cycleAnimationFrames() {
        if (this.texture == null) {
            return;
        }
        for (SpriteContents.AnimationState animationState : this.animatedTexturesStates) {
            animationState.tick();
        }
        uploadAnimationFrames();
    }

    private void uploadAnimationFrames() {
        if (this.animatedTexturesStates.stream().anyMatch((v0) -> {
            return v0.needsToDraw();
        })) {
            for (int level = 0; level <= this.maxMipLevel; level++) {
                RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> {
                    return "Animate " + String.valueOf(this.location);
                }, RenderPassLayouts.COLOR_ONLY, this.mipViews[level], new GpuTextureView[0]);
                try {
                    RenderSystem.bindDefaultUniforms(renderPass);
                    for (SpriteContents.AnimationState animationState : this.animatedTexturesStates) {
                        if (animationState.needsToDraw()) {
                            animationState.drawToAtlas(renderPass, animationState.getDrawUbo(level));
                        }
                    }
                    if (renderPass != null) {
                        renderPass.close();
                    }
                } catch (Throwable th) {
                    if (renderPass != null) {
                        try {
                            renderPass.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
        }
    }

    public TextureAtlasSprite getSprite(final Identifier location) {
        TextureAtlasSprite result = this.texturesByName.getOrDefault(location, this.missingSprite);
        if (result == null) {
            throw new IllegalStateException("Tried to lookup sprite, but atlas is not initialized");
        }
        return result;
    }

    public TextureAtlasSprite missingSprite() {
        return (TextureAtlasSprite) Objects.requireNonNull(this.missingSprite, "Atlas not initialized");
    }

    public void clearTextureData() {
        GpuTextureView[] gpuTextureViewArr;
        for (GpuTextureView view : this.mipViews) {
            view.close();
        }
        this.mipViews = new GpuTextureView[0];
        this.sprites.forEach((v0) -> {
            v0.close();
        });
        this.sprites = List.of();
        this.animatedTexturesStates.forEach((v0) -> {
            v0.close();
        });
        this.animatedTexturesStates = List.of();
        this.texturesByName = Map.of();
        if (this.texture != null) {
            this.textureManager.release(this.location);
            this.texture.close();
            this.texture = null;
        }
        this.missingSprite = null;
        if (this.spriteUbos != null) {
            this.spriteUbos.close();
            this.spriteUbos = null;
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        clearTextureData();
    }

    public Identifier location() {
        return this.location;
    }

    public int maxSupportedTextureSize() {
        return this.maxSupportedTextureSize;
    }

    public TextureResources getTexture() {
        if (this.texture == null) {
            throw new IllegalStateException("Texture not initialized");
        }
        return this.texture;
    }
}
