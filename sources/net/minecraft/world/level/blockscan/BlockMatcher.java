package net.minecraft.world.level.blockscan;

import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/blockscan/BlockMatcher.class */
public abstract class BlockMatcher {
    private static final Predicate<BlockState> NO_PREDICATE = blockState -> {
        return true;
    };
    protected final LevelReader level;
    protected Predicate<BlockState> statePredicate = NO_PREDICATE;

    public abstract boolean atLeastMatched(final int n);

    protected abstract boolean anyMatched(final Predicate<BlockState> statePredicate);

    public abstract void forEach(final BiConsumer<BlockPos, BlockState> consumer);

    public abstract boolean forEachUntil(final BlockStateConsumer consumer);

    public BlockMatcher(final LevelReader levelReader) {
        this.level = levelReader;
    }

    public BlockMatcher filterState(final Predicate<BlockState> predicate) {
        this.statePredicate = this.statePredicate == NO_PREDICATE ? predicate : this.statePredicate.and(predicate);
        return this;
    }

    public boolean atMostMatched(final int n) {
        return !atLeastMatched(n + 1);
    }

    public boolean anyMatched() {
        return anyMatched(this.statePredicate);
    }

    public boolean noneMatched() {
        return !anyMatched();
    }

    public boolean allMatched() {
        return !anyMatched(state -> {
            return !this.statePredicate.test(state);
        });
    }
}
