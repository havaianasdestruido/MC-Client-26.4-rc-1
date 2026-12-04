package net.minecraft.util;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/util/SpawnUtil.class */
public class SpawnUtil {

    /* loaded from: client (1).jar:net/minecraft/util/SpawnUtil$Strategy.class */
    public interface Strategy {
        @Deprecated
        public static final Strategy LEGACY_IRON_GOLEM = level, pos, blockState, abovePos, aboveState -> {
            if (blockState.is((BlockState) Blocks.COBWEB) || blockState.is((BlockState) Blocks.CACTUS) || blockState.is((BlockState) Blocks.GLASS_PANE) || (blockState.getBlock() instanceof StainedGlassPaneBlock) || (blockState.getBlock() instanceof StainedGlassBlock) || (blockState.getBlock() instanceof LeavesBlock) || blockState.is((BlockState) Blocks.CONDUIT) || blockState.is((BlockState) Blocks.ICE) || blockState.is((BlockState) Blocks.TNT) || blockState.is((BlockState) Blocks.GLOWSTONE) || blockState.is((BlockState) Blocks.BEACON) || blockState.is((BlockState) Blocks.SEA_LANTERN) || blockState.is((BlockState) Blocks.FROSTED_ICE) || blockState.is((BlockState) Blocks.TINTED_GLASS) || blockState.is((BlockState) Blocks.GLASS) || blockState.is((BlockState) Blocks.BRITTLE_ICE)) {
                return false;
            }
            return (aboveState.isAir() || aboveState.liquid()) && (blockState.isSolid() || blockState.is((BlockState) Blocks.POWDER_SNOW));
        };
        public static final Strategy ON_TOP_OF_COLLIDER = level, pos, blockState, abovePos, aboveState -> {
            return aboveState.getCollisionShape(level, abovePos).isEmpty() && Block.isFaceFull(blockState.getCollisionShape(level, pos), Direction.UP);
        };
        public static final Strategy ON_TOP_OF_COLLIDER_NO_LEAVES = level, pos, blockState, abovePos, aboveState -> {
            return aboveState.getCollisionShape(level, abovePos).isEmpty() && !blockState.is((TagKey) BlockTags.LEAVES) && Block.isFaceFull(blockState.getCollisionShape(level, pos), Direction.UP);
        };

        boolean canSpawnOn(ServerLevel level, BlockPos pos, BlockState blockState, BlockPos abovePos, BlockState aboveState);
    }

    public static <T extends Mob> Optional<T> trySpawnMob(final EntityType<T> entityType, final EntitySpawnReason spawnReason, final ServerLevel level, final BlockPos start, final int spawnAttempts, final int spawnRangeXZ, final int spawnRangeY, final Strategy strategy, final boolean checkCollisions) {
        T mob;
        BlockPos.MutableBlockPos searchPos = start.mutable();
        RandomSource random = level.getRandom();
        for (int i = 0; i < spawnAttempts; i++) {
            int dx = Mth.randomBetweenInclusive(random, -spawnRangeXZ, spawnRangeXZ);
            int dz = Mth.randomBetweenInclusive(random, -spawnRangeXZ, spawnRangeXZ);
            searchPos.setWithOffset(start, dx, spawnRangeY, dz);
            if (level.getWorldBorder().isWithinBounds(searchPos) && moveToPossibleSpawnPosition(level, spawnRangeY, searchPos, strategy) && ((!checkCollisions || level.noCollision(entityType.getSpawnAABB(searchPos.getX() + 0.5d, searchPos.getY(), searchPos.getZ() + 0.5d))) && (mob = entityType.create(level, null, searchPos, spawnReason, false, false)) != null)) {
                if (mob.checkSpawnRules(level, spawnReason) && mob.checkSpawnObstruction(level)) {
                    level.addFreshEntityWithPassengers(mob);
                    mob.playAmbientSound();
                    return Optional.of(mob);
                }
                mob.discard();
            }
        }
        return Optional.empty();
    }

    private static boolean moveToPossibleSpawnPosition(final ServerLevel level, final int spawnRangeY, final BlockPos.MutableBlockPos searchPos, final Strategy strategy) {
        BlockPos.MutableBlockPos abovePos = new BlockPos.MutableBlockPos().set(searchPos);
        BlockState aboveState = level.getBlockState(abovePos);
        for (int y = spawnRangeY; y >= (-spawnRangeY); y--) {
            searchPos.move(Direction.DOWN);
            abovePos.setWithOffset(searchPos, Direction.UP);
            BlockState currentState = level.getBlockState(searchPos);
            if (strategy.canSpawnOn(level, searchPos, currentState, abovePos, aboveState)) {
                searchPos.move(Direction.UP);
                return true;
            }
            aboveState = currentState;
        }
        return false;
    }
}
