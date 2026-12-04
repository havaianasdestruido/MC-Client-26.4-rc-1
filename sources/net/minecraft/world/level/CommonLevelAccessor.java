package net.minecraft.world.level;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/CommonLevelAccessor.class */
public interface CommonLevelAccessor extends LevelReader, LevelSimulatedRW, EntityGetter {
    @Override // net.minecraft.world.level.BlockGetter, net.minecraft.world.level.LevelSimulatedReader
    default <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        return super.getBlockEntity(pos, type);
    }

    @Override // net.minecraft.world.level.CollisionGetter, net.minecraft.world.level.EntityGetter
    default List<VoxelShape> getEntityCollisions(final Entity source, final AABB testArea) {
        return super.getEntityCollisions(source, testArea);
    }

    @Override // net.minecraft.world.level.CollisionGetter, net.minecraft.world.level.EntityGetter
    default boolean isUnobstructed(final Entity source, final VoxelShape shape) {
        return super.isUnobstructed(source, shape);
    }

    @Override // net.minecraft.world.level.LevelReader, net.minecraft.world.level.LevelSimulatedReader
    default BlockPos getHeightmapPos(final Heightmap.Types type, final BlockPos pos) {
        return super.getHeightmapPos(type, pos);
    }
}
