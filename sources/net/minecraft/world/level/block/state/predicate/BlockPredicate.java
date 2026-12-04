package net.minecraft.world.level.block.state.predicate;

import java.util.function.Predicate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/predicate/BlockPredicate.class */
public class BlockPredicate implements Predicate<BlockState> {
    private final Block block;

    public BlockPredicate(final Block block) {
        this.block = block;
    }

    public static BlockPredicate forBlock(final Block block) {
        return new BlockPredicate(block);
    }

    @Override // java.util.function.Predicate
    public boolean test(final BlockState input) {
        return input != null && input.is((BlockState) this.block);
    }
}
