package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

/* loaded from: client (1).jar:net/minecraft/world/entity/SpawnPlacementType.class */
public interface SpawnPlacementType {
    boolean isSpawnPositionOk(LevelReader level, BlockPos blockPos, EntityType<?> type);

    default BlockPos adjustSpawnPosition(final LevelReader level, final BlockPos candidate) {
        return candidate;
    }
}
