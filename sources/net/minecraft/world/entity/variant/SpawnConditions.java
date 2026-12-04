package net.minecraft.world.entity.variant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/entity/variant/SpawnConditions.class */
public class SpawnConditions {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends SpawnCondition>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<StructureCheck>>) registry, "structure", StructureCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MoonBrightnessCheck>>) registry, "moon_brightness", MoonBrightnessCheck.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BiomeCheck>>) registry, "biome", BiomeCheck.MAP_CODEC);
    }
}
