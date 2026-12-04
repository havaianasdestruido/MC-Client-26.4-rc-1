package net.minecraft.world.level.chunk;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;

/* loaded from: client (1).jar:net/minecraft/world/level/chunk/LightChunkGetter.class */
public interface LightChunkGetter {
    LightChunk getChunkForLighting(final int x, final int z);

    BlockGetter getLevel();

    default void onLightUpdate(final LightLayer layer, final SectionPos pos) {
    }
}
