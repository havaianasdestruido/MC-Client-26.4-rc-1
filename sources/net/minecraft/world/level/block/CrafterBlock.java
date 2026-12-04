package net.minecraft.world.level.block;

import java.util.Iterator;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CrafterBlock.class */
public class CrafterBlock extends BaseEntityBlock {
    private static final int MAX_CRAFTING_TICKS = 6;
    private static final int CRAFTING_TICK_DELAY = 4;
    private static final int CRAFTER_ADVANCEMENT_DIAMETER = 17;
    public static final BooleanProperty CRAFTING = BlockStateProperties.CRAFTING;
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    private static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;
    private static final RecipeCache RECIPE_CACHE = new RecipeCache(10);

    public CrafterBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(ORIENTATION, FrontAndTop.NORTH_UP).setValue(TRIGGERED, false).setValue(CRAFTING, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CrafterBlockEntity) {
            CrafterBlockEntity crafterBlockEntity = (CrafterBlockEntity) blockEntity;
            return crafterBlockEntity.getRedstoneSignal();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean shouldTrigger = level.hasNeighborSignal(pos);
        boolean isTriggered = ((Boolean) state.getValue(TRIGGERED)).booleanValue();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (shouldTrigger && !isTriggered) {
            level.scheduleTick(pos, this, 4);
            level.setBlock(pos, state.setValue(TRIGGERED, true), 2);
            setBlockEntityTriggered(blockEntity, true);
        } else if (!shouldTrigger && isTriggered) {
            level.setBlock(pos, state.setValue(TRIGGERED, false).setValue(CRAFTING, false), 2);
            setBlockEntityTriggered(blockEntity, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        dispenseFrom(state, level, pos);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, BlockEntityTypes.CRAFTER, CrafterBlockEntity::serverTick);
    }

    private void setBlockEntityTriggered(final BlockEntity blockEntity, final boolean triggered) {
        if (blockEntity instanceof CrafterBlockEntity) {
            CrafterBlockEntity crafterBlockEntity = (CrafterBlockEntity) blockEntity;
            crafterBlockEntity.setTriggered(triggered);
        }
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        CrafterBlockEntity crafterBlockEntity = new CrafterBlockEntity(worldPosition, blockState);
        crafterBlockEntity.setTriggered(((Boolean) blockState.getValueOrElse(TRIGGERED, false)).booleanValue());
        return crafterBlockEntity;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction direction;
        Direction nearestLookingDirection = context.getNearestLookingDirection().getOpposite();
        switch (nearestLookingDirection) {
            case DOWN:
                direction = context.getHorizontalDirection().getOpposite();
                break;
            case UP:
                direction = context.getHorizontalDirection();
                break;
            case NORTH:
            case SOUTH:
            case WEST:
            case EAST:
                direction = Direction.UP;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Direction verticalDirection = direction;
        return defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(nearestLookingDirection, verticalDirection)).setValue(TRIGGERED, Boolean.valueOf(context.getLevel().hasNeighborSignal(context.getClickedPos())));
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (((Boolean) state.getValue(TRIGGERED)).booleanValue()) {
            level.scheduleTick(pos, this, 4);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof CrafterBlockEntity) {
                CrafterBlockEntity crafter = (CrafterBlockEntity) blockEntity;
                player.openMenu(crafter);
            }
        }
        return InteractionResult.SUCCESS;
    }

    protected void dispenseFrom(final BlockState state, final ServerLevel level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof CrafterBlockEntity)) {
            return;
        }
        CrafterBlockEntity blockEntity2 = (CrafterBlockEntity) blockEntity;
        CraftingInput craftInput = blockEntity2.asCraftInput();
        Optional<RecipeHolder<CraftingRecipe>> recipe = getPotentialResults(level, craftInput);
        if (recipe.isEmpty()) {
            level.levelEvent(LevelEvent.SOUND_CRAFTER_FAIL, pos, 0);
            return;
        }
        RecipeHolder<CraftingRecipe> pickedRecipe = recipe.get();
        ItemStack results = pickedRecipe.value().assemble(craftInput);
        if (results.isEmpty()) {
            level.levelEvent(LevelEvent.SOUND_CRAFTER_FAIL, pos, 0);
            return;
        }
        blockEntity2.setCraftingTicksRemaining(6);
        level.setBlock(pos, state.setValue(CRAFTING, true), 2);
        results.onCraftedBySystem(level);
        dispenseItem(level, pos, blockEntity2, results, state, pickedRecipe);
        Iterator<ItemStack> it = pickedRecipe.value().getRemainingItems(craftInput).iterator();
        while (it.hasNext()) {
            ItemStack remainingItem = it.next();
            if (!remainingItem.isEmpty()) {
                dispenseItem(level, pos, blockEntity2, remainingItem, state, pickedRecipe);
            }
        }
        blockEntity2.mo4007getItems().forEach(it2 -> {
            if (it2.isEmpty()) {
                return;
            }
            it2.shrink(1);
        });
        blockEntity2.setChanged();
    }

    public static Optional<RecipeHolder<CraftingRecipe>> getPotentialResults(final ServerLevel level, final CraftingInput input) {
        return RECIPE_CACHE.get(level, input);
    }

    private void dispenseItem(final ServerLevel level, final BlockPos pos, final CrafterBlockEntity blockEntity, final ItemStack results, final BlockState blockState, final RecipeHolder<?> recipe) {
        Direction direction = ((FrontAndTop) blockState.getValue(ORIENTATION)).front();
        Container into = HopperBlockEntity.getContainerAt(level, pos.relative(direction));
        ItemStack remaining = results.copy();
        if (into != null && ((into instanceof CrafterBlockEntity) || results.getCount() > into.getMaxStackSize(results))) {
            while (!remaining.isEmpty()) {
                ItemStack copy = remaining.copyWithCount(1);
                ItemStack itemStack = HopperBlockEntity.addItem(blockEntity, into, copy, direction.getOpposite());
                if (!itemStack.isEmpty()) {
                    break;
                }
                remaining.shrink(1);
            }
        } else if (into != null) {
            while (!remaining.isEmpty()) {
                int oldSize = remaining.getCount();
                remaining = HopperBlockEntity.addItem(blockEntity, into, remaining, direction.getOpposite());
                if (oldSize == remaining.getCount()) {
                    break;
                }
            }
        }
        if (!remaining.isEmpty()) {
            Vec3 centerPos = Vec3.atCenterOf(pos);
            Vec3 itemSpawnOffset = centerPos.relative(direction, 0.7d);
            DropItemDispenseBehavior.spawnItem(level, remaining, 6, direction, itemSpawnOffset);
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, AABB.ofSize(centerPos, 17.0d, 17.0d, 17.0d))) {
                CriteriaTriggers.CRAFTER_RECIPE_CRAFTED.trigger(player, recipe.id(), blockEntity.mo4007getItems());
            }
            level.levelEvent(LevelEvent.SOUND_CRAFTER_CRAFT, pos, 0);
            level.levelEvent(LevelEvent.PARTICLES_SHOOT_WHITE_SMOKE, pos, direction.get3DDataValue());
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(ORIENTATION, rotation.rotation().rotate((FrontAndTop) state.getValue(ORIENTATION)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.setValue(ORIENTATION, mirror.rotation().rotate((FrontAndTop) state.getValue(ORIENTATION)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ORIENTATION, TRIGGERED, CRAFTING);
    }
}
