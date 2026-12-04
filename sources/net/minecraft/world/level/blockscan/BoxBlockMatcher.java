package net.minecraft.world.level.blockscan;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Continuation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/blockscan/BoxBlockMatcher.class */
public class BoxBlockMatcher extends BlockMatcher {
    private final BlockPos from;
    private final BlockPos to;

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public /* bridge */ /* synthetic */ BlockMatcher filterState(final Predicate predicate) {
        return filterState((Predicate<BlockState>) predicate);
    }

    public BoxBlockMatcher(final LevelReader level, final BlockPos from, final BlockPos to) {
        super(level);
        this.from = from;
        this.to = to;
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public BoxBlockMatcher filterState(final Predicate<BlockState> predicate) {
        super.filterState(predicate);
        return this;
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public boolean atLeastMatched(final int n) {
        return BlockScanUtils.findBlocks(this.level, this.from, this.to, this.statePredicate, new BlockStateConsumer(this) { // from class: net.minecraft.world.level.blockscan.BoxBlockMatcher.1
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
        return BlockScanUtils.findBlocks(this.level, this.from, this.to, statePredicate, blockPos, blockState -> {
            return Continuation.ABORT;
        });
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public void forEach(final BiConsumer<BlockPos, BlockState> consumer) {
        BlockScanUtils.findBlocks(this.level, this.from, this.to, this.statePredicate, pos, state -> {
            consumer.accept(pos, state);
            return Continuation.CONTINUE;
        });
    }

    @Override // net.minecraft.world.level.blockscan.BlockMatcher
    public boolean forEachUntil(final BlockStateConsumer consumer) {
        return BlockScanUtils.findBlocks(this.level, this.from, this.to, this.statePredicate, consumer);
    }
}
