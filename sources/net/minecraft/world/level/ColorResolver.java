package net.minecraft.world.level;

import net.minecraft.world.level.biome.Biome;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/ColorResolver.class */
public interface ColorResolver {
    int getColor(Biome biome, final double x, final double z);
}
