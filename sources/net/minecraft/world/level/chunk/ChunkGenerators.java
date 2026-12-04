package net.minecraft.world.level.chunk;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/ChunkGenerators.class */
public class ChunkGenerators {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends ChunkGenerator>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<NoiseBasedChunkGenerator>>) registry, "noise", NoiseBasedChunkGenerator.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FlatLevelSource>>) registry, "flat", FlatLevelSource.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DebugLevelSource>>) registry, "debug", DebugLevelSource.CODEC);
    }
}
