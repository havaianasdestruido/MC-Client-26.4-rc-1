package net.minecraft.world.item;

import java.util.Map;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.shapes.CollisionContext;

/* loaded from: client (1).jar:net/minecraft/world/item/BlockItem.class */
public class BlockItem extends Item {
    @Deprecated
    private final Block block;

    public BlockItem(final Block block, final Item.Properties properties) {
        super(properties);
        this.block = block;
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult useOn(final UseOnContext context) {
        InteractionResult placeResult = place(new BlockPlaceContext(context));
        if (placeResult.consumesAction()) {
            return placeResult;
        }
        InteractionResult result = super.useOn(context);
        if (result.consumesAction()) {
            return result;
        }
        if (context.getItemInHand().has(DataComponents.CONSUMABLE)) {
            return super.use(context.getLevel(), context.getPlayer(), context.getHand());
        }
        return placeResult;
    }

    public InteractionResult place(final BlockPlaceContext placeContext) {
        if (!getBlock().isEnabled(placeContext.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
        }
        if (!placeContext.canPlace()) {
            return InteractionResult.FAIL;
        }
        BlockPlaceContext updatedPlaceContext = updatePlacementContext(placeContext);
        if (updatedPlaceContext == null) {
            return InteractionResult.FAIL;
        }
        BlockState placementState = getPlacementState(updatedPlaceContext);
        if (placementState == null) {
            return InteractionResult.FAIL;
        }
        if (!placeBlock(updatedPlaceContext, placementState)) {
            return InteractionResult.FAIL;
        }
        BlockPos pos = updatedPlaceContext.getClickedPos();
        Level level = updatedPlaceContext.getLevel();
        Player player = updatedPlaceContext.getPlayer();
        ItemStack itemStack = updatedPlaceContext.getItemInHand();
        BlockState placedState = level.getBlockState(pos);
        if (placedState.is((BlockState) placementState.getBlock())) {
            placedState = updateBlockStateFromTag(pos, level, itemStack, placedState);
            updateCustomBlockEntityTag(level, player, pos, itemStack);
            updateBlockEntityComponents(level, pos, itemStack);
            placedState.getBlock().setPlacedBy(level, pos, placedState, player, itemStack);
            if (player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) player;
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, itemStack);
            }
        }
        BlockSoundSet blockSoundSet = placedState.getSounds(level);
        Holder<SoundEvent> placeSound = getPlaceSound(blockSoundSet);
        if (placeSound != null) {
            level.playSound(player, pos, placeSound, SoundSource.BLOCKS, (blockSoundSet.volume() + 1.0f) / 2.0f, blockSoundSet.pitch() * 0.8f);
        }
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, placedState));
        itemStack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    protected Holder<SoundEvent> getPlaceSound(final BlockSoundSet blockSoundSet) {
        return blockSoundSet.placeSound().orElse(null);
    }

    public BlockPlaceContext updatePlacementContext(final BlockPlaceContext context) {
        return context;
    }

    private static void updateBlockEntityComponents(final Level level, final BlockPos pos, final ItemStack itemStack) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity != null) {
            entity.applyComponentsFromItemStack(itemStack);
            entity.setChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getPlacementState(final BlockPlaceContext context) {
        BlockState stateForPlacement = getBlock().getStateForPlacement(context);
        if (stateForPlacement == null || !canPlace(context, stateForPlacement)) {
            return null;
        }
        return stateForPlacement;
    }

    private static BlockState updateBlockStateFromTag(final BlockPos pos, final Level level, final ItemStack itemStack, final BlockState placedState) {
        BlockItemStateProperties blockState = (BlockItemStateProperties) itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (blockState.isEmpty()) {
            return placedState;
        }
        BlockState modifiedState = blockState.apply(placedState);
        if (modifiedState != placedState) {
            level.setBlock(pos, modifiedState, 2);
        }
        return modifiedState;
    }

    protected boolean canPlace(final BlockPlaceContext context, final BlockState stateForPlacement) {
        Player player = context.getPlayer();
        return (!mustSurvive() || stateForPlacement.canSurvive(context.getLevel(), context.getClickedPos())) && context.getLevel().isUnobstructed(stateForPlacement, context.getClickedPos(), CollisionContext.placementContext(player));
    }

    protected boolean mustSurvive() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean placeBlock(final BlockPlaceContext context, final BlockState placementState) {
        return context.getLevel().setBlock(context.getClickedPos(), placementState, 11);
    }

    public static boolean updateCustomBlockEntityTag(final Level level, final Player player, final BlockPos pos, final ItemStack itemStack) {
        TypedEntityData<BlockEntityType<?>> customData;
        BlockEntity blockEntity;
        BlockEntityType<?> type;
        if (level.isClientSide() || (customData = (TypedEntityData) itemStack.get(DataComponents.BLOCK_ENTITY_DATA)) == null || (blockEntity = level.getBlockEntity(pos)) == null || (type = blockEntity.getType()) != customData.type()) {
            return false;
        }
        if (type.onlyOpCanSetNbt() && (player == null || !player.canUseGameMasterBlocks())) {
            return false;
        }
        return customData.loadInto(blockEntity, level.registryAccess());
    }

    @Override // net.minecraft.world.item.Item
    public boolean shouldPrintOpWarning(final ItemStack stack, final Player player) {
        TypedEntityData<BlockEntityType<?>> blockEntityData;
        if (player != null && player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && (blockEntityData = (TypedEntityData) stack.get(DataComponents.BLOCK_ENTITY_DATA)) != null) {
            return blockEntityData.type().onlyOpCanSetNbt();
        }
        return false;
    }

    public Block getBlock() {
        return this.block;
    }

    public void registerBlocks(final Map<Block, Item> map, final Item item) {
        map.put(getBlock(), item);
    }

    @Override // net.minecraft.world.item.Item
    public boolean canFitInsideContainerItems() {
        return !(getBlock() instanceof ShulkerBoxBlock);
    }

    @Override // net.minecraft.world.item.Item
    public void onDestroyed(final ItemEntity entity) {
        ItemContainerContents container = (ItemContainerContents) entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (container != null) {
            ItemUtils.onContainerDestroyed(entity, container.nonEmptyItemCopyStream());
        }
    }

    public static void setBlockEntityData(final ItemStack stack, final BlockEntityType<?> type, final TagValueOutput output) {
        output.discard("id");
        if (output.isEmpty()) {
            stack.remove(DataComponents.BLOCK_ENTITY_DATA);
            return;
        }
        BlockEntity.addEntityType(output, type);
        stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(type, output.buildResult()));
    }
}
