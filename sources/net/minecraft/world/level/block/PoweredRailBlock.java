package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PoweredRailBlock.class */
public class PoweredRailBlock extends BaseRailBlock {
    public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /* JADX INFO: Access modifiers changed from: protected */
    public PoweredRailBlock(final BlockBehaviour.Properties properties) {
        super(true, properties);
        registerDefaultState(this.stateDefinition.any().setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(POWERED, false).setValue(WATERLOGGED, false));
    }

    protected boolean findPoweredRailSignal(final Level level, final BlockPos pos, final BlockState state, final boolean forward, final int searchDepth) {
        if (searchDepth >= 8) {
            return false;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean checkBelow = true;
        RailShape shape = (RailShape) state.getValue(SHAPE);
        switch (shape) {
            case NORTH_SOUTH:
                if (forward) {
                    z++;
                    break;
                } else {
                    z--;
                    break;
                }
            case EAST_WEST:
                if (forward) {
                    x--;
                    break;
                } else {
                    x++;
                    break;
                }
            case ASCENDING_EAST:
                if (forward) {
                    x--;
                } else {
                    x++;
                    y++;
                    checkBelow = false;
                }
                shape = RailShape.EAST_WEST;
                break;
            case ASCENDING_WEST:
                if (forward) {
                    x--;
                    y++;
                    checkBelow = false;
                } else {
                    x++;
                }
                shape = RailShape.EAST_WEST;
                break;
            case ASCENDING_NORTH:
                if (forward) {
                    z++;
                } else {
                    z--;
                    y++;
                    checkBelow = false;
                }
                shape = RailShape.NORTH_SOUTH;
                break;
            case ASCENDING_SOUTH:
                if (forward) {
                    z++;
                    y++;
                    checkBelow = false;
                } else {
                    z--;
                }
                shape = RailShape.NORTH_SOUTH;
                break;
        }
        if (isSameRailWithPower(level, new BlockPos(x, y, z), forward, searchDepth, shape)) {
            return true;
        }
        if (checkBelow && isSameRailWithPower(level, new BlockPos(x, y - 1, z), forward, searchDepth, shape)) {
            return true;
        }
        return false;
    }

    protected boolean isSameRailWithPower(final Level level, final BlockPos pos, final boolean forward, final int searchDepth, final RailShape dir) {
        BlockState state = level.getBlockState(pos);
        if (!state.is((BlockState) this)) {
            return false;
        }
        RailShape myShape = (RailShape) state.getValue(SHAPE);
        if (dir == RailShape.EAST_WEST && (myShape == RailShape.NORTH_SOUTH || myShape == RailShape.ASCENDING_NORTH || myShape == RailShape.ASCENDING_SOUTH)) {
            return false;
        }
        if ((dir != RailShape.NORTH_SOUTH || (myShape != RailShape.EAST_WEST && myShape != RailShape.ASCENDING_EAST && myShape != RailShape.ASCENDING_WEST)) && ((Boolean) state.getValue(POWERED)).booleanValue()) {
            if (level.hasNeighborSignal(pos)) {
                return true;
            }
            return findPoweredRailSignal(level, pos, state, forward, searchDepth + 1);
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.BaseRailBlock
    protected void updateState(final BlockState state, final Level level, final BlockPos pos, final Block block) {
        boolean isPowered = ((Boolean) state.getValue(POWERED)).booleanValue();
        boolean shouldPower = level.hasNeighborSignal(pos) || findPoweredRailSignal(level, pos, state, true, 0) || findPoweredRailSignal(level, pos, state, false, 0);
        if (shouldPower != isPowered) {
            level.setBlockAndUpdate(pos, state.setValue(POWERED, Boolean.valueOf(shouldPower)));
            level.updateNeighborsAt(pos.below(), this);
            if (((RailShape) state.getValue(SHAPE)).isSlope()) {
                level.updateNeighborsAt(pos.above(), this);
            }
        }
    }

    @Override // net.minecraft.world.level.block.BaseRailBlock
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        RailShape currentShape = (RailShape) state.getValue(SHAPE);
        RailShape newShape = rotate(currentShape, rotation);
        return state.setValue(SHAPE, newShape);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        RailShape currentShape = (RailShape) state.getValue(SHAPE);
        RailShape newShape = mirror(currentShape, mirror);
        return state.setValue(SHAPE, newShape);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, POWERED, WATERLOGGED);
    }
}
