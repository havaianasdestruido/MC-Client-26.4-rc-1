package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/* loaded from: client (1).jar:net/minecraft/world/entity/SpawnPlacementTypes.class */
public interface SpawnPlacementTypes {
    public static final SpawnPlacementType NO_RESTRICTIONS = level, blockPos, type -> {
        return true;
    };
    public static final SpawnPlacementType IN_WATER = level, blockPos, type -> {
        if (type == null || !level.getWorldBorder().isWithinBounds(blockPos)) {
            return false;
        }
        BlockPos above = blockPos.above();
        return level.getFluidState(blockPos).is((TagKey) FluidTags.WATER) && !level.getBlockState(above).isRedstoneConductor(level, above);
    };
    public static final SpawnPlacementType IN_LAVA = level, blockPos, type -> {
        if (type == null || !level.getWorldBorder().isWithinBounds(blockPos)) {
            return false;
        }
        return level.getFluidState(blockPos).is((TagKey) FluidTags.LAVA);
    };
    public static final SpawnPlacementType ON_GROUND = new SpawnPlacementType() { // from class: net.minecraft.world.entity.SpawnPlacementTypes.1
        @Override // net.minecraft.world.entity.SpawnPlacementType
        public boolean isSpawnPositionOk(final LevelReader level, final BlockPos blockPos, final EntityType<?> type) {
            if (type == null || !level.getWorldBorder().isWithinBounds(blockPos)) {
                return false;
            }
            BlockPos above = blockPos.above();
            BlockPos below = blockPos.below();
            BlockState belowState = level.getBlockState(below);
            return belowState.isValidSpawn(level, below, type) && isValidEmptySpawnBlock(level, blockPos, type) && isValidEmptySpawnBlock(level, above, type);
        }

        private boolean isValidEmptySpawnBlock(final LevelReader level, final BlockPos blockPos, final EntityType<?> type) {
            BlockState blockState = level.getBlockState(blockPos);
            return NaturalSpawner.isValidEmptySpawnBlock(level, blockPos, blockState, blockState.getFluidState(), type);
        }

        @Override // net.minecraft.world.entity.SpawnPlacementType
        public BlockPos adjustSpawnPosition(final LevelReader level, final BlockPos candidate) {
            BlockPos below = candidate.below();
            if (level.getBlockState(below).isPathfindable(PathComputationType.LAND)) {
                return below;
            }
            return candidate;
        }
    };
}
