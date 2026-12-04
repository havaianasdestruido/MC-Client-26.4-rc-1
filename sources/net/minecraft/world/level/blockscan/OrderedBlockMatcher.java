package net.minecraft.world.level.blockscan;

import com.google.common.collect.Iterables;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Continuation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/level/blockscan/OrderedBlockMatcher.class */
public class OrderedBlockMatcher extends BlockMatcher {
    private Iterable<BlockPos> positions;

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public /* bridge */ /* synthetic */ BlockMatcher filterState(final Predicate predicate) {
        return filterState((Predicate<BlockState>) predicate);
    }

    public OrderedBlockMatcher(final LevelReader level, final Iterable<BlockPos> positions) {
        super(level);
        this.positions = positions;
    }

    public OrderedBlockMatcher filterPos(final Predicate<? super BlockPos> predicate) {
        Iterable<BlockPos> iterable = this.positions;
        Objects.requireNonNull(predicate);
        this.positions = Iterables.filter(iterable, (v1) -> {
            return r2.test(v1);
        });
        return this;
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public OrderedBlockMatcher filterState(final Predicate<BlockState> predicate) {
        super.filterState(predicate);
        return this;
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public boolean atLeastMatched(final int n) {
        return BlockScanUtils.findBlocksWithCache(this.level, this.positions, this.statePredicate, new BlockStateConsumer(this) { // from class: net.minecraft.world.level.blockscan.OrderedBlockMatcher.1
            private int count;

            {
                Objects.requireNonNull(this);
                this.count = 0;
            }

            @Override // net.minecraft.world.level.blockscan.BlockStateConsumer
            public Continuation apply(final BlockPos pos, final BlockState state) {
                int i = this.count + 1;
                this.count = i;
                return Continuation.abortIf(i >= n);
            }
        });
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    protected boolean anyMatched(final Predicate<BlockState> statePredicate) {
        return BlockScanUtils.findBlocksWithCache(this.level, this.positions, statePredicate, blockPos, blockState -> {
            return Continuation.ABORT;
        });
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public void forEach(final BiConsumer<BlockPos, BlockState> consumer) {
        BlockScanUtils.findBlocksWithCache(this.level, this.positions, this.statePredicate, pos, state -> {
            consumer.accept(pos, state);
            return Continuation.CONTINUE;
        });
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public boolean forEachUntil(final BlockStateConsumer consumer) {
        return BlockScanUtils.findBlocksWithCache(this.level, this.positions, this.statePredicate, consumer);
    }

    public Optional<BlockPos> findFirst() {
        MutableObject<Optional<BlockPos>> result = new MutableObject<>(Optional.empty());
        BlockScanUtils.findBlocksWithCache(this.level, this.positions, this.statePredicate, pos, blockState -> {
            result.setValue(Optional.of(pos.immutable()));
            return Continuation.ABORT;
        });
        return (Optional) result.get();
    }

    public Optional<BlockPos> findFirst(final BiPredicate<BlockPos, BlockState> predicate) {
        MutableObject<Optional<BlockPos>> result = new MutableObject<>(Optional.empty());
        BlockScanUtils.findBlocksWithCache(this.level, this.positions, this.statePredicate, pos, state -> {
            if (predicate.test(pos, state)) {
                result.setValue(Optional.of(pos.immutable()));
                return Continuation.ABORT;
            }
            return Continuation.CONTINUE;
        });
        return (Optional) result.get();
    }
}
