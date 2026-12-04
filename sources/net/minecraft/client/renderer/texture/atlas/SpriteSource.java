package net.minecraft.client.renderer.texture.atlas;

import com.mojang.serialization.MapCodec;
import java.util.function.Predicate;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteSource.class */
public interface SpriteSource {
    public static final FileToIdConverter TEXTURE_ID_CONVERTER = new FileToIdConverter("textures", ".png");

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteSource$Loader.class */
    public interface Loader {
        SpriteContents get(SpriteResourceLoader loader);
    }

    void run(ResourceManager resourceManager, Output output);

    MapCodec<? extends SpriteSource> codec();

    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteSource$Output.class */
    public interface Output {
        void add(Identifier id, DiscardableLoader sprite);

        void removeAll(Predicate<Identifier> predicate);

        default void add(final Identifier id, final Resource resource) {
            add(id, loader -> {
                return loader.loadSprite(id, resource);
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteSource$DiscardableLoader.class */
    public interface DiscardableLoader extends Loader {
        default void discard() {
        }
    }
}
