package net.minecraft.client.renderer.texture.atlas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.client.renderer.texture.atlas.sources.SourceFilter;
import net.minecraft.client.renderer.texture.atlas.sources.Unstitcher;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/atlas/SpriteSources.class */
public class SpriteSources {
    public static final Codec<SpriteSource> CODEC = BuiltInClientRegistries.SPRITE_SOURCE_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<List<SpriteSource>> FILE_CODEC = CODEC.listOf().fieldOf("sources").codec();

    public static void bootstrap(final WritableRegistry<MapCodec<? extends SpriteSource>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<SingleFile>>) registry, "single", SingleFile.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DirectoryLister>>) registry, "directory", DirectoryLister.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SourceFilter>>) registry, "filter", SourceFilter.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Unstitcher>>) registry, "unstitch", Unstitcher.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<PalettedPermutations>>) registry, "paletted_permutations", PalettedPermutations.MAP_CODEC);
    }
}
