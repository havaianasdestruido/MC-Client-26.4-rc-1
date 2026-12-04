package net.minecraft.world.level.biome;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/BiomeSources.class */
public class BiomeSources {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends BiomeSource>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<FixedBiomeSource>>) registry, "fixed", FixedBiomeSource.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MultiNoiseBiomeSource>>) registry, "multi_noise", MultiNoiseBiomeSource.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CheckerboardColumnBiomeSource>>) registry, "checkerboard", CheckerboardColumnBiomeSource.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TheEndBiomeSource>>) registry, "the_end", TheEndBiomeSource.CODEC);
    }
}
