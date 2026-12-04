package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BuddingAmethystBlock.class */
public class BuddingAmethystBlock extends AmethystBlock {
    public static final int GROWTH_CHANCE = 5;
    private static final Direction[] DIRECTIONS = Direction.values();

    public BuddingAmethystBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        Direction growDirection = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos growPos = pos.relative(growDirection);
        BlockState relativeState = level.getBlockState(growPos);
        Block nextStage = null;
        if (canClusterGrowAtState(relativeState)) {
            nextStage = Blocks.SMALL_AMETHYST_BUD;
        } else if (relativeState.is((BlockState) Blocks.SMALL_AMETHYST_BUD) && relativeState.getValue(AmethystClusterBlock.FACING) == growDirection) {
            nextStage = Blocks.MEDIUM_AMETHYST_BUD;
        } else if (relativeState.is((BlockState) Blocks.MEDIUM_AMETHYST_BUD) && relativeState.getValue(AmethystClusterBlock.FACING) == growDirection) {
            nextStage = Blocks.LARGE_AMETHYST_BUD;
        } else if (relativeState.is((BlockState) Blocks.LARGE_AMETHYST_BUD) && relativeState.getValue(AmethystClusterBlock.FACING) == growDirection) {
            nextStage = Blocks.AMETHYST_CLUSTER;
        }
        if (nextStage != null) {
            BlockState targetState = nextStage.defaultBlockState().setValue(AmethystClusterBlock.FACING, growDirection).setValue(AmethystClusterBlock.WATERLOGGED, Boolean.valueOf(relativeState.getFluidState().isSourceOfType(Fluids.WATER)));
            level.setBlockAndUpdate(growPos, targetState);
        }
    }

    public static boolean canClusterGrowAtState(final BlockState state) {
        return state.isAir() || (state.is((BlockState) Blocks.WATER) && state.getFluidState().isFull());
    }
}
