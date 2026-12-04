package net.minecraft.world.inventory;

import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;

/* loaded from: client (1).jar:net/minecraft/world/inventory/MerchantResultSlot.class */
public class MerchantResultSlot extends Slot {
    private final MerchantContainer slots;
    private final Player player;
    private int removeCount;
    private final Merchant merchant;

    public MerchantResultSlot(final Player player, final Merchant merchant, final MerchantContainer slots, final int id, final int x, final int y) {
        super(slots, id, x, y, Slot.Section.RESULT);
        this.player = player;
        this.merchant = merchant;
        this.slots = slots;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack remove(final int amount) {
        if (hasItem()) {
            this.removeCount += Math.min(amount, getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void onQuickCraft(final ItemStack picked, final int count) {
        this.removeCount += count;
        checkTakeAchievements(picked);
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void checkTakeAchievements(final ItemStack carried) {
        carried.onCraftedBy(this.player, this.removeCount);
        this.removeCount = 0;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPickup(final Player player) {
        MerchantOffer offer = this.slots.getActiveOffer();
        if (offer == null) {
            return false;
        }
        ItemStack buyA = this.slots.getItem(0);
        ItemStack buyB = this.slots.getItem(1);
        return (offer.satisfiedBy(buyA, buyB) || offer.satisfiedBy(buyB, buyA)) && super.mayPickup(player);
    }

    @Override // net.minecraft.world.inventory.Slot
    public void onTake(final Player player, final ItemStack carried) {
        checkTakeAchievements(carried);
        MerchantOffer offer = this.slots.getActiveOffer();
        if (offer != null) {
            ItemStack buyA = this.slots.getItem(0);
            ItemStack buyB = this.slots.getItem(1);
            if (offer.take(buyA, buyB) || offer.take(buyB, buyA)) {
                this.merchant.notifyTrade(offer);
                player.awardStat(Stats.TRADED_WITH_VILLAGER);
                this.slots.setItem(0, buyA);
                this.slots.setItem(1, buyB);
            }
            this.merchant.overrideXp(this.merchant.getVillagerXp() + offer.getXp());
        }
    }
}
