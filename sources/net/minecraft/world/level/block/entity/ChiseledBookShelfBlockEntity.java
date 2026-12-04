package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ChiseledBookShelfBlockEntity.class */
public class ChiseledBookShelfBlockEntity extends BlockEntity implements ListBackedContainer {
    public static final int MAX_BOOKS_IN_STORAGE = 6;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int DEFAULT_LAST_INTERACTED_SLOT = -1;
    private final NonNullList<ItemStack> items;
    private int lastInteractedSlot;

    public ChiseledBookShelfBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.CHISELED_BOOKSHELF, worldPosition, blockState);
        this.items = NonNullList.withSize(6, ItemStack.EMPTY);
        this.lastInteractedSlot = -1;
    }

    private void updateState(final int interactedSlot) {
        if (interactedSlot < 0 || interactedSlot >= 6) {
            LOGGER.error("Expected slot 0-5, got {}", Integer.valueOf(interactedSlot));
            return;
        }
        this.lastInteractedSlot = interactedSlot;
        BlockState updatedState = getBlockState();
        for (int slot = 0; slot < ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.size(); slot++) {
            boolean slotIsOccupied = !getItem(slot).isEmpty();
            BooleanProperty slotProperty = ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(slot);
            updatedState = updatedState.setValue(slotProperty, Boolean.valueOf(slotIsOccupied));
        }
        ((Level) Objects.requireNonNull(this.level)).setBlockAndUpdate(this.worldPosition, updatedState);
        this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.worldPosition, GameEvent.Context.of(updatedState));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.lastInteractedSlot = input.getIntOr("last_interacted_slot", -1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items, true);
        output.putInt("last_interacted_slot", this.lastInteractedSlot);
    }

    @Override // net.minecraft.world.Container
    public int getMaxStackSize() {
        return 1;
    }

    @Override // net.minecraft.world.level.block.entity.ListBackedContainer
    public boolean acceptsItemType(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.BOOKSHELF_BOOKS);
    }

    @Override // net.minecraft.world.level.block.entity.ListBackedContainer, net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        ItemStack retrievedItem = (ItemStack) Objects.requireNonNullElse(getItems().get(slot), ItemStack.EMPTY);
        getItems().set(slot, ItemStack.EMPTY);
        if (!retrievedItem.isEmpty()) {
            updateState(slot);
        }
        return retrievedItem;
    }

    @Override // net.minecraft.world.level.block.entity.ListBackedContainer, net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        if (acceptsItemType(itemStack)) {
            getItems().set(slot, itemStack);
            updateState(slot);
        } else if (itemStack.isEmpty()) {
            removeItem(slot, getMaxStackSize());
        }
    }

    @Override // net.minecraft.world.Container
    public boolean canTakeItem(final Container into, final int slot, final ItemStack itemStack) {
        return into.hasAnyMatching(toItem -> {
            if (toItem.isEmpty()) {
                return true;
            }
            return ItemStack.isSameItemSameComponents(itemStack, toItem) && toItem.getCount() + itemStack.getCount() <= into.getMaxStackSize(toItem);
        });
    }

    @Override // net.minecraft.world.level.block.entity.ListBackedContainer
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    public int getLastInteractedSlot() {
        return this.lastInteractedSlot;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void applyImplicitComponents(final DataComponentGetter components) {
        super.applyImplicitComponents(components);
        ((ItemContainerContents) components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)).copyInto(this.items);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard(ContainerHelper.TAG_ITEMS);
    }
}
