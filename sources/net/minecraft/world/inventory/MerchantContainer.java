package net.minecraft.world.inventory;

import java.util.Iterator;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/* loaded from: client (1).jar:net/minecraft/world/inventory/MerchantContainer.class */
public class MerchantContainer implements Container {
    private final Merchant merchant;
    private final NonNullList<ItemStack> itemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
    private MerchantOffer activeOffer;
    private int selectionHint;
    private int futureXp;

    public MerchantContainer(final Merchant villager) {
        this.merchant = villager;
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return this.itemStacks.size();
    }

    @Override // net.minecraft.world.Container
    public boolean isEmpty() {
        Iterator<ItemStack> it = this.itemStacks.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        return this.itemStacks.get(slot);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        ItemStack itemStack = this.itemStacks.get(slot);
        if (slot == 2 && !itemStack.isEmpty()) {
            return ContainerHelper.removeItem(this.itemStacks, slot, itemStack.getCount());
        }
        ItemStack result = ContainerHelper.removeItem(this.itemStacks, slot, count);
        if (!result.isEmpty() && isPaymentSlot(slot)) {
            updateSellItem();
        }
        return result;
    }

    private boolean isPaymentSlot(final int slot) {
        return slot == 0 || slot == 1;
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.takeItem(this.itemStacks, slot);
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        this.itemStacks.set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
        if (isPaymentSlot(slot)) {
            updateSellItem();
        }
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return this.merchant.getTradingPlayer() == player;
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
        updateSellItem();
    }

    public void updateSellItem() {
        ItemStack buyA;
        ItemStack buyB;
        this.activeOffer = null;
        if (this.itemStacks.get(0).isEmpty()) {
            buyA = this.itemStacks.get(1);
            buyB = ItemStack.EMPTY;
        } else {
            buyA = this.itemStacks.get(0);
            buyB = this.itemStacks.get(1);
        }
        if (buyA.isEmpty()) {
            setItem(2, ItemStack.EMPTY);
            this.futureXp = 0;
            return;
        }
        MerchantOffers offers = this.merchant.getOffers();
        if (!offers.isEmpty()) {
            MerchantOffer offer = offers.getRecipeFor(buyA, buyB, this.selectionHint);
            if (offer == null || offer.isOutOfStock()) {
                this.activeOffer = offer;
                offer = offers.getRecipeFor(buyB, buyA, this.selectionHint);
            }
            if (offer != null && !offer.isOutOfStock()) {
                this.activeOffer = offer;
                setItem(2, offer.assemble());
                this.futureXp = offer.getXp();
            } else {
                setItem(2, ItemStack.EMPTY);
                this.futureXp = 0;
            }
        }
        this.merchant.notifyTradeUpdated(getItem(2));
    }

    public MerchantOffer getActiveOffer() {
        return this.activeOffer;
    }

    public void setSelectionHint(final int selectionHint) {
        this.selectionHint = selectionHint;
        updateSellItem();
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        this.itemStacks.clear();
    }

    public int getFutureXp() {
        return this.futureXp;
    }
}
