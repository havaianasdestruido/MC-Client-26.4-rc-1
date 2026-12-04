package net.minecraft.world.level.block;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DetectorRailBlock.class */
public class DetectorRailBlock extends BaseRailBlock {
    public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int PRESSED_CHECK_PERIOD = 20;

    public DetectorRailBlock(final BlockBehaviour.Properties properties) {
        super(true, properties);
        registerDefaultState(this.stateDefinition.any().setValue(POWERED, false).setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(WATERLOGGED, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ((Boolean) state.getValue(POWERED)).booleanValue() ? 15 : 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (level.isClientSide() || ((Boolean) state.getValue(POWERED)).booleanValue()) {
            return;
        }
        checkPressed(level, pos, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) state.getValue(POWERED)).booleanValue()) {
            return;
        }
        checkPressed(level, pos, state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return (((Boolean) state.getValue(POWERED)).booleanValue() && direction == Direction.UP) ? 15 : 0;
    }

    private void checkPressed(final Level level, final BlockPos pos, final BlockState state) {
        if (!canSurvive(state, level, pos) || !level.getBlockState(pos).is((BlockState) this)) {
            return;
        }
        boolean wasPressed = ((Boolean) state.getValue(POWERED)).booleanValue();
        boolean shouldBePressed = false;
        List<AbstractMinecart> entities = getInteractingMinecartOfType(level, pos, AbstractMinecart.class, e -> {
            return true;
        });
        if (!entities.isEmpty()) {
            shouldBePressed = true;
        }
        if (shouldBePressed && !wasPressed) {
            BlockState newState = state.setValue(POWERED, true);
            level.setBlockAndUpdate(pos, newState);
            updatePowerToConnected(level, pos, newState, true);
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
            level.setBlocksDirty(pos, state, newState);
        }
        if (!shouldBePressed && wasPressed) {
            BlockState newState2 = state.setValue(POWERED, false);
            level.setBlockAndUpdate(pos, newState2);
            updatePowerToConnected(level, pos, newState2, false);
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
            level.setBlocksDirty(pos, state, newState2);
        }
        if (shouldBePressed) {
            level.scheduleTick(pos, this, 20);
        }
        level.updateNeighbourForOutputSignal(pos, this);
    }

    protected void updatePowerToConnected(final Level level, final BlockPos pos, final BlockState state, final boolean powered) {
        RailState rail = new RailState(level, pos, state);
        List<BlockPos> connections = rail.getConnections();
        for (BlockPos connectionPos : connections) {
            BlockState connectionState = level.getBlockState(connectionPos);
            level.neighborChanged(connectionState, connectionPos, connectionState.getBlock(), null, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.BaseRailBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        BlockState updatedState = updateState(state, level, pos, movedByPiston);
        checkPressed(level, pos, updatedState);
    }

    @Override // net.minecraft.world.level.block.BaseRailBlock
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (((Boolean) state.getValue(POWERED)).booleanValue()) {
            List<MinecartCommandBlock> commandBlocks = getInteractingMinecartOfType(level, pos, MinecartCommandBlock.class, e -> {
                return true;
            });
            if (!commandBlocks.isEmpty()) {
                return commandBlocks.get(0).getCommandBlock().getSuccessCount();
            }
            List<AbstractMinecart> entities = getInteractingMinecartOfType(level, pos, AbstractMinecart.class, EntitySelector.CONTAINER_ENTITY_SELECTOR);
            if (!entities.isEmpty()) {
                return AbstractContainerMenu.getRedstoneSignalFromContainer((Container) entities.get(0));
            }
            return 0;
        }
        return 0;
    }

    private <T extends AbstractMinecart> List<T> getInteractingMinecartOfType(final Level level, final BlockPos pos, final Class<T> type, final Predicate<Entity> containerEntitySelector) {
        return level.getEntitiesOfClass(type, getSearchBB(pos), containerEntitySelector);
    }

    private AABB getSearchBB(final BlockPos pos) {
        return new AABB(pos.getX() + 0.2d, pos.getY(), pos.getZ() + 0.2d, (pos.getX() + 1) - 0.2d, (pos.getY() + 1) - 0.2d, (pos.getZ() + 1) - 0.2d);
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
