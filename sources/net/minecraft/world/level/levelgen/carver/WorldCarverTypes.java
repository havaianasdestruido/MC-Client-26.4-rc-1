package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/carver/WorldCarverTypes.class */
public interface WorldCarverTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends WorldCarver>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<CaveWorldCarver>>) registry, "cave", CaveWorldCarver.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CanyonWorldCarver>>) registry, "canyon", CanyonWorldCarver.MAP_CODEC);
    }
}
