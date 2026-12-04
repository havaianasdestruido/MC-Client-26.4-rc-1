package net.minecraft.client.renderer.texture.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteResourceLoader.class */
public interface SpriteResourceLoader {
    public static final Logger LOGGER = LogUtils.getLogger();

    SpriteContents loadSprite(Identifier spriteLocation, Resource resource);

    static SpriteResourceLoader create(final Set<MetadataSectionType<?>> additionalMetadataSections) {
        return spriteLocation, resource -> {
            FrameSize frameSize;
            try {
                ResourceMetadata metadata = resource.metadata();
                Optional<AnimationMetadataSection> animationInfo = metadata.getSection(AnimationMetadataSection.TYPE);
                Optional<TextureMetadataSection> textureInfo = metadata.getSection(TextureMetadataSection.TYPE);
                List<MetadataSectionType.WithValue<?>> additionalMetadata = metadata.getTypedSections(additionalMetadataSections);
                try {
                    InputStream is = resource.open();
                    NativeImage image = NativeImage.read(is);
                    if (is != null) {
                        is.close();
                    }
                    if (animationInfo.isPresent()) {
                        frameSize = animationInfo.get().calculateFrameSize(image.getWidth(), image.getHeight());
                        if (!Mth.isMultipleOf(image.getWidth(), frameSize.width()) || !Mth.isMultipleOf(image.getHeight(), frameSize.height())) {
                            LOGGER.error("Image {} size {},{} is not multiple of frame size {},{}", new Object[]{spriteLocation, Integer.valueOf(image.getWidth()), Integer.valueOf(image.getHeight()), Integer.valueOf(frameSize.width()), Integer.valueOf(frameSize.height())});
                            image.close();
                            return null;
                        }
                    } else {
                        frameSize = new FrameSize(image.getWidth(), image.getHeight());
                    }
                    return new SpriteContents(spriteLocation, frameSize, image, animationInfo, additionalMetadata, textureInfo);
                } catch (IOException e) {
                    LOGGER.error("Using missing texture, unable to load {}", spriteLocation, e);
                    return null;
                }
            } catch (Exception e2) {
                LOGGER.error("Unable to parse metadata from {}", spriteLocation, e2);
                return null;
            }
        };
    }
}
