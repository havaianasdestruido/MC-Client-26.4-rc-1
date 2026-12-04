package net.minecraft.world.level.block;

import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/LeavesBlock.class */
public class LeavesBlock extends Block implements SimpleWaterloggedBlock {
    public static final int DECAY_DISTANCE = 7;
    protected final Optional<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer;
    private static final int TICK_DELAY = 1;
    public static final IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;
    public static final BooleanProperty PERSISTENT = BlockStateProperties.PERSISTENT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static volatile boolean cutoutLeaves = true;

    public LeavesBlock(final Optional<AmbientLeavesBlockSoundPlayer> ambientLeavesBlockSoundPlayer, final BlockBehaviour.Properties properties) {
        super(properties);
        this.ambientLeavesBlockSoundPlayer = ambientLeavesBlockSoundPlayer;
        registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 7).setValue(PERSISTENT, false).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        if (!cutoutLeaves && (neighborState.getBlock() instanceof LeavesBlock)) {
            return true;
        }
        return super.skipRendering(state, neighborState, direction);
    }

    public static void setCutoutLeaves(final boolean cutoutLeaves2) {
        cutoutLeaves = cutoutLeaves2;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return ((Integer) state.getValue(DISTANCE)).intValue() == 7 && !((Boolean) state.getValue(PERSISTENT)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (decaying(state)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    protected boolean decaying(final BlockState state) {
        return !((Boolean) state.getValue(PERSISTENT)).booleanValue() && ((Integer) state.getValue(DISTANCE)).intValue() == 7;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        BlockState newState = updateDistance(state, level, pos);
        if (newState != state) {
            level.setBlockAndUpdate(pos, newState);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getLightDampening(final BlockState state) {
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        int distanceFromNeighbor = getDistanceAt(neighbourState) + 1;
        if (((Integer) state.getValue(DISTANCE)).intValue() != distanceFromNeighbor) {
            ticks.scheduleTick(pos, this, 1);
        }
        return state;
    }

    private static BlockState updateDistance(final BlockState state, final LevelAccessor level, final BlockPos pos) {
        Direction[] values;
        int newDistance = 7;
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            neighborPos.setWithOffset(pos, direction);
            newDistance = Math.min(newDistance, getDistanceAt(level.getBlockState(neighborPos)) + 1);
            if (newDistance == 1) {
                break;
            }
        }
        return state.setValue(DISTANCE, Integer.valueOf(newDistance));
    }

    private static int getDistanceAt(final BlockState state) {
        return getOptionalDistanceAt(state).orElse(7);
    }

    public static OptionalInt getOptionalDistanceAt(final BlockState state) {
        if (state.is((TagKey) BlockTags.PREVENTS_NEARBY_LEAF_DECAY)) {
            return OptionalInt.of(0);
        }
        Integer distance = (Integer) state.getValueOrElse(DISTANCE, null);
        if (distance != null) {
            return OptionalInt.of(distance.intValue());
        }
        return OptionalInt.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        super.animateTick(state, level, pos, random);
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        makeDrippingWaterParticles(level, pos, random, belowState, below);
        this.ambientLeavesBlockSoundPlayer.ifPresent(ambientSound -> {
            ambientSound.playAmbientLeavesSounds(level, pos, this, random);
        });
    }

    private static void makeDrippingWaterParticles(final Level level, final BlockPos pos, final RandomSource random, final BlockState belowState, final BlockPos below) {
        if (!level.isRainingAt(pos.above()) || random.nextInt(15) != 1) {
            return;
        }
        if (belowState.canOcclude() && belowState.isFaceSturdy(level, below, Direction.UP)) {
            return;
        }
        ParticleUtils.spawnParticleBelow(level, pos, random, ParticleTypes.DRIPPING_WATER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, PERSISTENT, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState replacedFluidState = context.getClickedFluidState();
        BlockState state = defaultBlockState().setValue(PERSISTENT, true).setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
        return updateDistance(state, context.getLevel(), context.getClickedPos());
    }
}
