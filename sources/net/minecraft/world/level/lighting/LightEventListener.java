package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/LightEventListener.class */
public interface LightEventListener {
    void checkBlock(BlockPos pos);

    boolean hasLightWork();

    int runLightUpdates();

    void updateSectionStatus(final SectionPos pos, boolean sectionEmpty);

    void setLightEnabled(ChunkPos pos, boolean enable);

    void propagateLightSources(ChunkPos pos);

    default void updateSectionStatus(final BlockPos pos, final boolean sectionEmpty) {
        updateSectionStatus(SectionPos.of(pos), sectionEmpty);
    }
}
