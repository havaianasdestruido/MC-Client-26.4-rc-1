package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BonemealableBlock.class */
public interface BonemealableBlock {

    /* loaded from: client (1).jar:net/minecraft/world/level/block/BonemealableBlock$Type.class */
    public enum Type {
        NEIGHBOR_SPREADER,
        GROWER
    }

    boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source);

    boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source);

    void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source);

    static boolean hasSpreadableNeighbourPos(final LevelReader level, final BlockPos pos, final BlockState blockToPlace) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL, level, pos, blockToPlace).isPresent();
    }

    static Optional<BlockPos> findSpreadableNeighbourPos(final Level level, final BlockPos pos, final BlockState blockToPlace) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.shuffledCopy(level.getRandom()), level, pos, blockToPlace);
    }

    private static Optional<BlockPos> getSpreadableNeighbourPos(final Iterable<Direction> directions, final LevelReader level, final BlockPos pos, final BlockState blockToPlace) {
        for (Direction direction : directions) {
            BlockPos neighbourPos = pos.relative(direction);
            if (level.isEmptyBlock(neighbourPos) && blockToPlace.canSurvive(level, neighbourPos)) {
                return Optional.of(neighbourPos);
            }
        }
        return Optional.empty();
    }

    default BlockPos getParticlePos(final BlockPos blockPos) {
        switch (getType().ordinal()) {
            case 0:
                return blockPos.above();
            case 1:
                return blockPos;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    default Type getType() {
        return Type.GROWER;
    }
}
