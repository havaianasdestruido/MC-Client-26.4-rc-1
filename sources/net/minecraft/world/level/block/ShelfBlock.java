package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SideChainPart;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ShelfBlock.class */
public class ShelfBlock extends BaseEntityBlock implements SelectableSlotContainer, SideChainPartBlock, SimpleWaterloggedBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<SideChainPart> SIDE_CHAIN_PART = BlockStateProperties.SIDE_CHAIN_PART;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 12.0d, 11.0d, 16.0d, 16.0d, 13.0d), Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 13.0d, 16.0d, 16.0d, 16.0d), Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 11.0d, 16.0d, 4.0d, 13.0d)));

    public ShelfBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(SIDE_CHAIN_PART, SideChainPart.UNCONNECTED).setValue(WATERLOGGED, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return type == PathComputationType.WATER && state.getFluidState().is((TagKey) FluidTags.WATER);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new ShelfBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, SIDE_CHAIN_PART, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
        updateNeighborsAfterPoweringDown(level, pos, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean signal;
        if (!level.isClientSide() && ((Boolean) state.getValue(POWERED)).booleanValue() != (signal = level.hasNeighborSignal(pos))) {
            BlockState newState = state.setValue(POWERED, Boolean.valueOf(signal));
            if (!signal) {
                newState = newState.setValue(SIDE_CHAIN_PART, SideChainPart.UNCONNECTED);
            }
            level.setBlockAndUpdate(pos, newState);
            playSound(level, pos, signal ? SoundEvents.SHELF_ACTIVATE : SoundEvents.SHELF_DEACTIVATE);
            level.gameEvent(signal ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(newState));
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState replacedFluidState = context.getClickedFluidState();
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(POWERED, Boolean.valueOf(context.getLevel().hasNeighborSignal(context.getClickedPos()))).setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate((Direction) state.getValue(FACING)));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction) state.getValue(FACING)));
    }

    @Override // net.minecraft.world.level.block.SelectableSlotContainer
    public int getRows() {
        return 1;
    }

    @Override // net.minecraft.world.level.block.SelectableSlotContainer
    public int getColumns() {
        return 3;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ShelfBlockEntity) {
            ShelfBlockEntity shelfBlockEntity = (ShelfBlockEntity) blockEntity;
            if (!hand.equals(InteractionHand.OFF_HAND)) {
                OptionalInt hitSlot = getHitSlot(hitResult, (Direction) state.getValue(FACING));
                if (hitSlot.isEmpty()) {
                    return InteractionResult.PASS;
                }
                Inventory inventory = player.getInventory();
                if (level.isClientSide()) {
                    return inventory.getSelectedItem().isEmpty() ? InteractionResult.PASS : InteractionResult.CONSUME;
                } else if (!((Boolean) state.getValue(POWERED)).booleanValue()) {
                    boolean itemRemoved = swapSingleItem(itemStack, player, shelfBlockEntity, hitSlot.getAsInt(), inventory);
                    if (itemRemoved) {
                        playSound(level, pos, itemStack.isEmpty() ? SoundEvents.SHELF_TAKE_ITEM : SoundEvents.SHELF_SINGLE_SWAP);
                    } else if (!itemStack.isEmpty()) {
                        playSound(level, pos, SoundEvents.SHELF_PLACE_ITEM);
                    } else {
                        return InteractionResult.PASS;
                    }
                    return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(itemStack);
                } else {
                    ItemStack previousItem = inventory.getSelectedItem();
                    boolean anySwapped = swapHotbar(level, pos, inventory);
                    if (!anySwapped) {
                        return InteractionResult.CONSUME;
                    }
                    playSound(level, pos, SoundEvents.SHELF_MULTI_SWAP);
                    if (previousItem == inventory.getSelectedItem()) {
                        return InteractionResult.SUCCESS_SERVER;
                    }
                    return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(inventory.getSelectedItem());
                }
            }
        }
        return InteractionResult.PASS;
    }

    private static boolean swapSingleItem(final ItemStack itemStack, final Player player, final ShelfBlockEntity shelfBlockEntity, final int hitSlot, final Inventory inventory) {
        ItemStack removedItem = shelfBlockEntity.swapItemNoUpdate(hitSlot, itemStack);
        ItemStack newInventoryItem = (player.hasInfiniteMaterials() && removedItem.isEmpty()) ? itemStack.copy() : removedItem;
        inventory.setItem(inventory.getSelectedSlot(), newInventoryItem);
        inventory.setChanged();
        shelfBlockEntity.setChanged((!newInventoryItem.has(DataComponents.USE_EFFECTS) || ((UseEffects) newInventoryItem.get(DataComponents.USE_EFFECTS)).interactVibrations()) ? GameEvent.ITEM_INTERACT_FINISH : null);
        return !removedItem.isEmpty();
    }

    private boolean swapHotbar(final Level level, final BlockPos pos, final Inventory inventory) {
        List<BlockPos> connectedBlocks = getAllBlocksConnectedTo(level, pos);
        if (connectedBlocks.isEmpty()) {
            return false;
        }
        boolean anySwapped = false;
        for (int shelfPartIndex = 0; shelfPartIndex < connectedBlocks.size(); shelfPartIndex++) {
            ShelfBlockEntity shelfPart = (ShelfBlockEntity) level.getBlockEntity(connectedBlocks.get(shelfPartIndex));
            if (shelfPart != null) {
                for (int slot = 0; slot < shelfPart.getContainerSize(); slot++) {
                    int inventorySlot = (9 - ((connectedBlocks.size() - shelfPartIndex) * shelfPart.getContainerSize())) + slot;
                    if (inventorySlot >= 0 && inventorySlot <= inventory.getContainerSize()) {
                        ItemStack placedInventoryItem = inventory.removeItemNoUpdate(inventorySlot);
                        ItemStack removedShelfItem = shelfPart.swapItemNoUpdate(slot, placedInventoryItem);
                        if (!placedInventoryItem.isEmpty() || !removedShelfItem.isEmpty()) {
                            inventory.setItem(inventorySlot, removedShelfItem);
                            anySwapped = true;
                        }
                    }
                }
                inventory.setChanged();
                shelfPart.setChanged(GameEvent.ENTITY_INTERACT);
            }
        }
        return anySwapped;
    }

    @Override // net.minecraft.world.level.block.SideChainPartBlock
    public SideChainPart getSideChainPart(final BlockState state) {
        return (SideChainPart) state.getValue(SIDE_CHAIN_PART);
    }

    @Override // net.minecraft.world.level.block.SideChainPartBlock
    public BlockState setSideChainPart(final BlockState state, final SideChainPart newPart) {
        return state.setValue(SIDE_CHAIN_PART, newPart);
    }

    @Override // net.minecraft.world.level.block.SideChainPartBlock
    public Direction getFacing(final BlockState state) {
        return (Direction) state.getValue(FACING);
    }

    @Override // net.minecraft.world.level.block.SideChainPartBlock
    public boolean isConnectable(final BlockState state) {
        return state.is((TagKey) BlockTags.WOODEN_SHELVES) && ((Boolean) state.getValueOrElse(POWERED, false)).booleanValue();
    }

    @Override // net.minecraft.world.level.block.SideChainPartBlock
    public int getMaxChainLength() {
        return 3;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (((Boolean) state.getValue(POWERED)).booleanValue()) {
            updateSelfAndNeighborsOnPoweringUp(level, pos, state, oldState);
        } else {
            updateNeighborsAfterPoweringDown(level, pos, state);
        }
    }

    private void playSound(final LevelAccessor level, final BlockPos pos, final SoundEvent sound) {
        level.playSound((Entity) null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (level.isClientSide() || direction != ((Direction) state.getValue(FACING)).getOpposite()) {
            return 0;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ShelfBlockEntity) {
            ShelfBlockEntity blockEntity2 = (ShelfBlockEntity) blockEntity;
            int item1Bit = blockEntity2.getItem(0).isEmpty() ? 0 : 1;
            int item2Bit = blockEntity2.getItem(1).isEmpty() ? 0 : 1;
            int item3Bit = blockEntity2.getItem(2).isEmpty() ? 0 : 1;
            return item1Bit | (item2Bit << 1) | (item3Bit << 2);
        }
        return 0;
    }
}
