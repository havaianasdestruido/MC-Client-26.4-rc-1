package net.minecraft.world.inventory;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/inventory/BeaconMenu.class */
public class BeaconMenu extends AbstractContainerMenu {
    private static final int PAYMENT_SLOT = 0;
    private static final int SLOT_COUNT = 1;
    private static final int DATA_COUNT = 3;
    private static final int INV_SLOT_START = 1;
    private static final int INV_SLOT_END = 28;
    private static final int USE_ROW_SLOT_START = 28;
    private static final int USE_ROW_SLOT_END = 37;
    private static final int NO_EFFECT = 0;
    private final Container beacon;
    private final PaymentSlot paymentSlot;
    private final ContainerLevelAccess access;
    private final ContainerData beaconData;

    public BeaconMenu(final int containerId, final Container inventory) {
        this(containerId, inventory, new SimpleContainerData(3), ContainerLevelAccess.NULL);
    }

    public BeaconMenu(final int containerId, final Container inventory, final ContainerData beaconData, final ContainerLevelAccess access) {
        super(MenuType.BEACON, containerId);
        this.beacon = new SimpleContainer(this, 1) { // from class: net.minecraft.world.inventory.BeaconMenu.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.Container
            public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
                return itemStack.is((TagKey) ItemTags.BEACON_PAYMENT_ITEMS);
            }

            @Override // net.minecraft.world.Container
            public int getMaxStackSize() {
                return 1;
            }
        };
        checkContainerDataCount(beaconData, 3);
        this.beaconData = beaconData;
        this.access = access;
        this.paymentSlot = new PaymentSlot(this.beacon, 0, 136, 110);
        addSlot(this.paymentSlot);
        addDataSlots(beaconData);
        addStandardInventorySlots(inventory, 36, 137);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void removed(final Player player) {
        super.removed(player);
        if (player.level().isClientSide()) {
            return;
        }
        ItemStack itemStack = this.paymentSlot.remove(this.paymentSlot.getMaxStackSize());
        if (!itemStack.isEmpty()) {
            player.drop(itemStack, false, Prediction.SERVER_ONLY);
        }
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public boolean stillValid(final Player player) {
        return stillValid(this.access, player, Blocks.BEACON);
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public void setData(final int id, final int value) {
        super.setData(id, value);
        broadcastChanges();
    }

    @Override // net.minecraft.world.inventory.AbstractContainerMenu
    public ItemStack quickMoveStack(final Player player, final int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == 0) {
                if (!moveItemStackTo(stack, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (!this.paymentSlot.hasItem() && this.paymentSlot.mayPlace(stack) && stack.getCount() == 1) {
                if (!moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 1 && slotIndex < 28) {
                if (!moveItemStackTo(stack, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (slotIndex >= 28 && slotIndex < 37) {
                if (!moveItemStackTo(stack, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 1, 37, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return clicked;
    }

    public int getLevels() {
        return this.beaconData.get(0);
    }

    public static int encodeEffect(final Holder<MobEffect> mobEffect) {
        if (mobEffect == null) {
            return 0;
        }
        return BuiltInRegistries.MOB_EFFECT.asHolderIdMap().getId(mobEffect) + 1;
    }

    public static Holder<MobEffect> decodeEffect(final int id) {
        if (id == 0) {
            return null;
        }
        return BuiltInRegistries.MOB_EFFECT.asHolderIdMap().byId(id - 1);
    }

    public Holder<MobEffect> getPrimaryEffect() {
        return decodeEffect(this.beaconData.get(1));
    }

    public Holder<MobEffect> getSecondaryEffect() {
        return decodeEffect(this.beaconData.get(2));
    }

    public boolean updateEffects(final Optional<Holder<MobEffect>> primary, final Optional<Holder<MobEffect>> secondary) {
        if (this.paymentSlot.hasItem()) {
            int levels = getLevels();
            Holder<MobEffect> primaryEffect = primary.orElse(null);
            Holder<MobEffect> secondaryEffect = secondary.orElse(null);
            if (!BeaconBlockEntity.validateEffects(primaryEffect, secondaryEffect, levels)) {
                return false;
            }
            this.beaconData.set(1, encodeEffect(primaryEffect));
            this.beaconData.set(2, encodeEffect(secondaryEffect));
            this.paymentSlot.remove(1);
            this.access.execute((v0, v1) -> {
                v0.blockEntityChanged(v1);
            });
            return true;
        }
        return false;
    }

    public boolean hasPayment() {
        return !this.beacon.getItem(0).isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/inventory/BeaconMenu$PaymentSlot.class */
    public static class PaymentSlot extends Slot {
        public PaymentSlot(final Container container, final int slot, final int x, final int y) {
            super(container, slot, x, y, Slot.Section.INPUT);
        }

        @Override // net.minecraft.world.inventory.Slot
        public boolean mayPlace(final ItemStack itemStack) {
            return itemStack.is((TagKey) ItemTags.BEACON_PAYMENT_ITEMS);
        }

        @Override // net.minecraft.world.inventory.Slot
        public int getMaxStackSize() {
            return 1;
        }
    }
}
