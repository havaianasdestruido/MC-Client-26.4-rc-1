package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SpongeBlock.class */
public class SpongeBlock extends Block {
    public static final int MAX_DEPTH = 6;
    public static final int MAX_COUNT = 64;
    private static final Direction[] ALL_DIRECTIONS = Direction.values();

    /* JADX INFO: Access modifiers changed from: protected */
    public SpongeBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        tryAbsorbWater(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        tryAbsorbWater(level, pos);
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
    }

    protected void tryAbsorbWater(final Level level, final BlockPos pos) {
        if (removeWaterBreadthFirstSearch(level, pos)) {
            level.setBlock(pos, Blocks.WET_SPONGE.defaultBlockState(), 2);
            level.playSound((Entity) null, pos, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS);
        }
    }

    private boolean removeWaterBreadthFirstSearch(final Level level, final BlockPos startPos) {
        return BlockPos.breadthFirstTraversal(startPos, 6, 65, pos, consumer -> {
            Direction[] arr$ = ALL_DIRECTIONS;
            for (Direction direction : arr$) {
                consumer.accept(pos.relative(direction));
            }
        }, pos2 -> {
            if (pos2.equals(startPos)) {
                return BlockPos.TraversalNodeStatus.ACCEPT;
            }
            BlockState state = level.getBlockState(pos2);
            FluidState fluidState = level.getFluidState(pos2);
            if (!fluidState.is((TagKey) FluidTags.WATER)) {
                return BlockPos.TraversalNodeStatus.SKIP;
            }
            Block patt0$temp = state.getBlock();
            if (patt0$temp instanceof BucketPickup) {
                BucketPickup bucketPickup = (BucketPickup) patt0$temp;
                if (!bucketPickup.pickupBlock(null, level, pos2, state).isEmpty()) {
                    return BlockPos.TraversalNodeStatus.ACCEPT;
                }
            }
            if (state.getBlock() instanceof LiquidBlock) {
                level.setBlockAndUpdate(pos2, Blocks.AIR.defaultBlockState());
            } else if (state.is((BlockState) Blocks.KELP) || state.is((BlockState) Blocks.KELP_PLANT) || state.is((BlockState) Blocks.SEAGRASS) || state.is((BlockState) Blocks.TALL_SEAGRASS)) {
                BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos2) : null;
                dropResources(state, level, pos2, blockEntity);
                level.setBlockAndUpdate(pos2, Blocks.AIR.defaultBlockState());
            } else {
                return BlockPos.TraversalNodeStatus.SKIP;
            }
            return BlockPos.TraversalNodeStatus.ACCEPT;
        }) > 1;
    }
}
