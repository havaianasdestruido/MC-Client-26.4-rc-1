package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/RepeaterBlock.class */
public class RepeaterBlock extends DiodeBlock {
    public static final BooleanProperty LOCKED = BlockStateProperties.LOCKED;
    public static final IntegerProperty DELAY = BlockStateProperties.DELAY;

    /* JADX INFO: Access modifiers changed from: protected */
    public RepeaterBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DELAY, 1).setValue(LOCKED, false).setValue(POWERED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!player.getAbilities().mayBuild) {
            return InteractionResult.PASS;
        }
        level.setBlockAndUpdate(pos, state.cycle(DELAY));
        return InteractionResult.SUCCESS;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected int getDelay(final BlockState state) {
        return ((Integer) state.getValue(DELAY)).intValue() * 2;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock, net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state.setValue(LOCKED, Boolean.valueOf(isLocked(context.getLevel(), context.getClickedPos(), state)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.DOWN && !canSurviveOn(level, neighbourPos, neighbourState)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (!level.isClientSide() && directionToNeighbour.getAxis() != ((Direction) state.getValue(FACING)).getAxis()) {
            return state.setValue(LOCKED, Boolean.valueOf(isLocked(level, pos, state)));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        Direction repeaterDirection = (Direction) state.getValue(FACING);
        return repeaterDirection == direction || repeaterDirection.getOpposite() == direction;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    public boolean isLocked(final LevelReader level, final BlockPos pos, final BlockState state) {
        return getAlternateSignal(level, pos, state) > 0;
    }

    @Override // net.minecraft.world.level.block.DiodeBlock
    protected boolean sideInputDiodesOnly() {
        return true;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) state.getValue(POWERED)).booleanValue()) {
            return;
        }
        Direction direction = (Direction) state.getValue(FACING);
        double x = pos.getX() + 0.5d + ((random.nextDouble() - 0.5d) * 0.2d);
        double y = pos.getY() + 0.4d + ((random.nextDouble() - 0.5d) * 0.2d);
        double z = pos.getZ() + 0.5d + ((random.nextDouble() - 0.5d) * 0.2d);
        float offset = -5.0f;
        if (random.nextBoolean()) {
            offset = (((Integer) state.getValue(DELAY)).intValue() * 2) - 1;
        }
        float offset2 = offset / 16.0f;
        double xo = offset2 * direction.getStepX();
        double zo = offset2 * direction.getStepZ();
        level.addParticle(DustParticleOptions.REDSTONE, x + xo, y, z + zo, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DELAY, LOCKED, POWERED);
    }
}
