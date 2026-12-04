package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LevelLightEngine;

/* loaded from: client (1).jar:net/minecraft/world/level/BlockAndLightGetter.class */
public interface BlockAndLightGetter extends BlockGetter {
    LevelLightEngine getLightEngine();

    default int getBrightness(final LightLayer layer, final BlockPos pos) {
        return getLightEngine().getLayerListener(layer).getLightValue(pos);
    }

    default int getRawBrightness(final BlockPos pos, final int darkening) {
        return getLightEngine().getRawBrightness(pos, darkening);
    }

    default boolean canSeeSky(final BlockPos pos) {
        return getBrightness(LightLayer.SKY, pos) >= 15;
    }
}
