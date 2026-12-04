package net.minecraft.world.level.block;

import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner.class */
public class DoubleBlockCombiner {

    /* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner$BlockType.class */
    public enum BlockType {
        SINGLE,
        FIRST,
        SECOND
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner$Combiner.class */
    public interface Combiner<S, T> {
        T acceptDouble(S first, S second);

        T acceptSingle(S single);

        T acceptNone();
    }

    public static <S extends BlockEntity> NeighborCombineResult<S> combineWithNeigbour(final BlockEntityType<S> entityType, final Function<BlockState, BlockType> typeResolver, final Function<BlockState, Direction> connectionResolver, final Property<Direction> facingProperty, final BlockState state, final LevelAccessor level, final BlockPos pos, final BiPredicate<LevelAccessor, BlockPos> blockedChecker) {
        BlockType neighbourType;
        S blockEntity = entityType.getBlockEntity(level, pos);
        if (blockEntity == null) {
            return (v0) -> {
                return v0.acceptNone();
            };
        }
        if (blockedChecker.test(level, pos)) {
            return (v0) -> {
                return v0.acceptNone();
            };
        }
        BlockType type = typeResolver.apply(state);
        boolean single = type == BlockType.SINGLE;
        boolean isFirst = type == BlockType.FIRST;
        if (single) {
            return new NeighborCombineResult.Single(blockEntity);
        }
        BlockPos neighborPos = pos.relative(connectionResolver.apply(state));
        BlockState neighbourState = level.getBlockState(neighborPos);
        if (neighbourState.is((BlockState) state.getBlock()) && (neighbourType = typeResolver.apply(neighbourState)) != BlockType.SINGLE && type != neighbourType && neighbourState.getValue(facingProperty) == state.getValue(facingProperty)) {
            if (blockedChecker.test(level, neighborPos)) {
                return (v0) -> {
                    return v0.acceptNone();
                };
            }
            S neighbour = entityType.getBlockEntity(level, neighborPos);
            if (neighbour != null) {
                S first = isFirst ? blockEntity : neighbour;
                S second = isFirst ? neighbour : blockEntity;
                return new NeighborCombineResult.Double(first, second);
            }
        }
        return new NeighborCombineResult.Single(blockEntity);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult.class */
    public interface NeighborCombineResult<S> {
        <T> T apply(Combiner<? super S, T> callback);

        /* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult$Double.class */
        public static final class Double<S> implements NeighborCombineResult<S> {
            private final S first;
            private final S second;

            public Double(final S first, final S second) {
                this.first = first;
                this.second = second;
            }

            @Override // net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult
            public <T> T apply(final Combiner<? super S, T> callback) {
                return callback.acceptDouble((S) this.first, (S) this.second);
            }
        }

        /* loaded from: client (1).jar:net/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult$Single.class */
        public static final class Single<S> implements NeighborCombineResult<S> {
            private final S single;

            public Single(final S single) {
                this.single = single;
            }

            @Override // net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult
            public <T> T apply(final Combiner<? super S, T> callback) {
                return callback.acceptSingle((S) this.single);
            }
        }
    }
}
