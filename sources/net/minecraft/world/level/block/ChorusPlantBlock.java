package net.minecraft.world.level.block;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ChorusPlantBlock.class */
public class ChorusPlantBlock extends PipeBlock {
    /* JADX INFO: Access modifiers changed from: protected */
    public ChorusPlantBlock(final BlockBehaviour.Properties properties) {
        super(10.0f, properties);
        registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getStateWithConnections(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    public static BlockState getStateWithConnections(final BlockGetter level, final BlockPos pos, final BlockState defaultState) {
        BlockState down = level.getBlockState(pos.below());
        BlockState up = level.getBlockState(pos.above());
        BlockState north = level.getBlockState(pos.north());
        BlockState east = level.getBlockState(pos.east());
        BlockState south = level.getBlockState(pos.south());
        BlockState west = level.getBlockState(pos.west());
        Block block = defaultState.getBlock();
        return defaultState.trySetValue(DOWN, Boolean.valueOf(down.is((BlockState) block) || down.is((BlockState) Blocks.CHORUS_FLOWER) || down.is((TagKey) BlockTags.SUPPORTS_CHORUS_PLANT))).trySetValue(UP, Boolean.valueOf(up.is((BlockState) block) || up.is((BlockState) Blocks.CHORUS_FLOWER))).trySetValue(NORTH, Boolean.valueOf(north.is((BlockState) block) || north.is((BlockState) Blocks.CHORUS_FLOWER))).trySetValue(EAST, Boolean.valueOf(east.is((BlockState) block) || east.is((BlockState) Blocks.CHORUS_FLOWER))).trySetValue(SOUTH, Boolean.valueOf(south.is((BlockState) block) || south.is((BlockState) Blocks.CHORUS_FLOWER))).trySetValue(WEST, Boolean.valueOf(west.is((BlockState) block) || west.is((BlockState) Blocks.CHORUS_FLOWER)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }
        boolean connect = neighbourState.is((BlockState) this) || neighbourState.is((BlockState) Blocks.CHORUS_FLOWER) || (directionToNeighbour == Direction.DOWN && neighbourState.is((TagKey) BlockTags.SUPPORTS_CHORUS_PLANT));
        return state.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), Boolean.valueOf(connect));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        boolean blockAboveOrBelow = (level.getBlockState(pos.above()).isAir() || belowState.isAir()) ? false : true;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.is((BlockState) this)) {
                if (blockAboveOrBelow) {
                    return false;
                }
                BlockState below = level.getBlockState(neighborPos.below());
                if (below.is((BlockState) this) || below.is((TagKey) BlockTags.SUPPORTS_CHORUS_PLANT)) {
                    return true;
                }
            }
        }
        return belowState.is((BlockState) this) || belowState.is((TagKey) BlockTags.SUPPORTS_CHORUS_PLANT);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
