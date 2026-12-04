package net.minecraft.world.inventory;

import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/* loaded from: client (1).jar:net/minecraft/world/inventory/CartographyTableMenu.class */
public class CartographyTableMenu extends AbstractContainerMenu {
    public static final int MAP_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int USE_ROW_SLOT_START = 30;
    private static final int USE_ROW_SLOT_END = 39;
    private final ContainerLevelAccess access;
    private long lastSoundTime;
    public final Container container;
    private final ResultContainer resultContainer;

    public CartographyTableMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public CartographyTableMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
        super(MenuType.CARTOGRAPHY_TABLE, containerId);
        this.container = new SimpleContainer(this, 2) { // from class: net.minecraft.world.inventory.CartographyTableMenu.1
            final /* synthetic */ CartographyTableMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.SimpleContainer, net.minecraft.world.Container
            public void setChanged() {
                this.this$0.slotsChanged(this);
                super.setChanged();
            }
        };
        this.resultContainer = new ResultContainer(this) { // from class: net.minecraft.world.inventory.CartographyTableMenu.2
            final /* synthetic */ CartographyTableMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.ResultContainer, net.minecraft.world.Container
            public void setChanged() {
                this.this$0.slotsChanged(this);
                super.setChanged();
            }
        };
        this.access = access;
        addSlot(new Slot(this, this.container, 0, 15, 15, Slot.Section.INPUT) { // from class: net.minecraft.world.inventory.CartographyTableMenu.3
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.has(DataComponents.MAP_ID);
            }
        });
        addSlot(new Slot(this, this.container, 1, 15, 52, Slot.Section.SECOND_INPUT) { // from class: net.minecraft.world.inventory.CartographyTableMenu.4
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return itemStack.is((ItemStack) Items.PAPER) || itemStack.is((ItemStack) Items.MAP) || itemStack.is((ItemStack) Items.GLASS_PANE);
            }
        });
        addSlot(new Slot(this, this.resultContainer, 2, 145, 39, Slot.Section.RESULT) { // from class: net.minecraft.world.inventory.CartographyTableMenu.5
            final /* synthetic */ CartographyTableMenu this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.inventory.Slot
            public boolean mayPlace(final ItemStack itemStack) {
                return false;
            }

            @Override // net.minecraft.world.inventory.Slot
            public void onTake(final Player player, final ItemStack carried) {
                this.this$0.slots.get(0).remove(1);
                this.this$0.slots.get(1).remove(1);
                carried.getItem().onCraftedBy(carried, player);
                access.execute(level, pos -> {
                    long gameTime = level.getGameTime();
                    if (this.this$0.lastSoundTime != gameTime) {
                        level.playSound((Entity) null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS);
                        this.this$0.lastSoundTime = gameTime;
                    }
                });
                super.onTake(player, carried);
            }

            @Override // net.minecraft.world.inventory.Slot
            public ItemStack safeClone(final Player player) {
                ItemStack result = super.safeClone(player);
                result.getItem().onCraftedBy(result, player);
                return result;
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return stillValid(this.access, player, Blocks.CARTOGRAPHY_TABLE);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void slotsChanged(final Container container) {
        ItemStack mapStack = this.container.getItem(0);
        ItemStack additionalStack = this.container.getItem(1);
        ItemStack resultStack = this.resultContainer.getItem(2);
        if (!resultStack.isEmpty() && (mapStack.isEmpty() || additionalStack.isEmpty())) {
            this.resultContainer.removeItemNoUpdate(2);
        } else if (!mapStack.isEmpty() && !additionalStack.isEmpty()) {
            setupResultSlot(mapStack, additionalStack, resultStack);
        }
    }

    private void setupResultSlot(final ItemStack mapStack, final ItemStack additionalStack, final ItemStack resultStack) {
        this.access.execute(level, pos -> {
            ItemStack result;
            MapItemSavedData mapData = MapItem.getSavedData(mapStack, level);
            if (mapData == null) {
                return;
            }
            if (additionalStack.is((ItemStack) Items.PAPER) && mapStack.is((TagKey) ItemTags.EXTENDABLE_MAPS) && !mapData.locked && mapData.scale < 4) {
                result = mapStack.copyWithCount(1);
                result.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
                broadcastChanges();
            } else if (additionalStack.is((ItemStack) Items.GLASS_PANE) && !mapData.locked) {
                result = mapStack.copyWithCount(1);
                result.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.LOCK);
                broadcastChanges();
            } else if (additionalStack.is((ItemStack) Items.MAP)) {
                result = mapStack.copyWithCount(2);
                broadcastChanges();
            } else {
                this.resultContainer.removeItemNoUpdate(2);
                broadcastChanges();
                return;
            }
            if (!ItemStack.matches(result, resultStack)) {
                this.resultContainer.setItem(2, result);
                broadcastChanges();
            }
        });
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
        return target.container != this.resultContainer && super.canTakeItemForPickAll(carried, target);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == 2) {
                stack.getItem().onCraftedBy(stack, player);
                if (!moveItemStackTo(stack, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex == 1 || slotIndex == 0) {
                if (!moveItemStackTo(stack, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.has(DataComponents.MAP_ID)) {
                if (!moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.is((ItemStack) Items.PAPER) || stack.is((ItemStack) Items.MAP) || stack.is((ItemStack) Items.GLASS_PANE)) {
                if (!moveItemStackTo(stack, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 3 && slotIndex < 30) {
                if (!moveItemStackTo(stack, 30, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 30 && slotIndex < 39 && !moveItemStackTo(stack, 3, 30, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            slot.setChanged();
            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
            broadcastChanges();
        }
        return clicked;
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(2);
        this.access.execute(level, pos -> {
            clearContainer(player, this.container);
        });
    }
}
