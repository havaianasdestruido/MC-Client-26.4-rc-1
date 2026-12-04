package net.minecraft.world.level.levelgen.densityfunction;

import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensitySamplerSet.class */
public interface DensitySamplerSet {
    DensitySampler.Bound get(DensityFunction function);

    default float sampleValue(final DensityFunction function, final int blockX, final int blockY, final int blockZ) {
        return get(function).sampleValue(blockX, blockY, blockZ);
    }
}
