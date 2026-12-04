package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/IronBarsBlock.class */
public class IronBarsBlock extends CrossCollisionBlock {
    /* JADX INFO: Access modifiers changed from: protected */
    public IronBarsBlock(final BlockBehaviour.Properties properties) {
        super(2.0f, 16.0f, 2.0f, 16.0f, 16.0f, properties);
        registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(WATERLOGGED, false));
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState replacedFluidState = context.getClickedFluidState();
        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        BlockState northState = level.getBlockState(north);
        BlockState southState = level.getBlockState(south);
        BlockState westState = level.getBlockState(west);
        BlockState eastState = level.getBlockState(east);
        return defaultBlockState().setValue(NORTH, Boolean.valueOf(attachsTo(northState, northState.isFaceSturdy(level, north, Direction.SOUTH)))).setValue(SOUTH, Boolean.valueOf(attachsTo(southState, southState.isFaceSturdy(level, south, Direction.NORTH)))).setValue(WEST, Boolean.valueOf(attachsTo(westState, westState.isFaceSturdy(level, west, Direction.EAST)))).setValue(EAST, Boolean.valueOf(attachsTo(eastState, eastState.isFaceSturdy(level, east, Direction.WEST)))).setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (directionToNeighbour.getAxis().isHorizontal()) {
            return state.setValue(PROPERTY_BY_DIRECTION.get(directionToNeighbour), Boolean.valueOf(attachsTo(neighbourState, neighbourState.isFaceSturdy(level, neighbourPos, directionToNeighbour.getOpposite()))));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        if (neighborState.is((BlockState) this) || (neighborState.is((TagKey) BlockTags.BARS) && state.is((TagKey) BlockTags.BARS) && neighborState.hasProperty(PROPERTY_BY_DIRECTION.get(direction.getOpposite())))) {
            if (!direction.getAxis().isHorizontal()) {
                return true;
            }
            if (((Boolean) state.getValue(PROPERTY_BY_DIRECTION.get(direction))).booleanValue() && ((Boolean) neighborState.getValue(PROPERTY_BY_DIRECTION.get(direction.getOpposite()))).booleanValue()) {
                return true;
            }
        }
        return super.skipRendering(state, neighborState, direction);
    }

    public final boolean attachsTo(final BlockState state, final boolean faceSolid) {
        return (!isExceptionForConnection(state) && faceSolid) || (state.getBlock() instanceof IronBarsBlock) || state.is((TagKey) BlockTags.WALLS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }
}
