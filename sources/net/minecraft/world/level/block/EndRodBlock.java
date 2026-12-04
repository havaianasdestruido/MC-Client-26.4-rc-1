package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/* loaded from: client (1).jar:net/minecraft/world/level/block/EndRodBlock.class */
public class EndRodBlock extends RodBlock {
    /* JADX INFO: Access modifiers changed from: protected */
    public EndRodBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(clickedFace.getOpposite()));
        if (blockState.is((BlockState) this) && blockState.getValue(FACING) == clickedFace) {
            return defaultBlockState().setValue(FACING, clickedFace.getOpposite());
        }
        return defaultBlockState().setValue(FACING, clickedFace);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        Direction direction = (Direction) state.getValue(FACING);
        double x = (pos.getX() + 0.55d) - (random.nextFloat() * 0.1f);
        double y = (pos.getY() + 0.55d) - (random.nextFloat() * 0.1f);
        double z = (pos.getZ() + 0.55d) - (random.nextFloat() * 0.1f);
        double r = 0.4f - ((random.nextFloat() + random.nextFloat()) * 0.4f);
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.END_ROD, x + (direction.getStepX() * r), y + (direction.getStepY() * r), z + (direction.getStepZ() * r), random.nextGaussian() * 0.005d, random.nextGaussian() * 0.005d, random.nextGaussian() * 0.005d);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
