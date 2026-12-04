package net.minecraft.world.entity.npc;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/ClientSideMerchant.class */
public class ClientSideMerchant implements Merchant {
    private final Player source;
    private MerchantOffers offers = new MerchantOffers();
    private int xp;

    public ClientSideMerchant(final Player source) {
        this.source = source;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public Player getTradingPlayer() {
        return this.source;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void setTradingPlayer(final Player player) {
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void overrideOffers(final MerchantOffers offers) {
        this.offers = offers;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void notifyTrade(final MerchantOffer offer) {
        offer.increaseUses();
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void notifyTradeUpdated(final ItemStack itemStack) {
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean isClientSide() {
        return this.source.level().isClientSide();
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean stillValid(final Player player) {
        return this.source == player;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public int getVillagerXp() {
        return this.xp;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public void overrideXp(final int xp) {
        this.xp = xp;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public boolean showProgressBar() {
        return true;
    }

    @Override // net.minecraft.world.item.trading.Merchant
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }
}
