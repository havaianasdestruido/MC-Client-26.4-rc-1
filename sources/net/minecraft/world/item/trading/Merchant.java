package net.minecraft.world.item.trading;

import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/item/trading/Merchant.class */
public interface Merchant {
    void setTradingPlayer(Player player);

    Player getTradingPlayer();

    MerchantOffers getOffers();

    void overrideOffers(MerchantOffers offers);

    void notifyTrade(MerchantOffer offer);

    void notifyTradeUpdated(ItemStack itemStack);

    int getVillagerXp();

    void overrideXp(final int xp);

    boolean showProgressBar();

    SoundEvent getNotifyTradeSound();

    boolean isClientSide();

    boolean stillValid(Player player);

    default boolean canRestock() {
        return false;
    }

    default void openTradingScreen(final Player player, final Component title, final int level) {
        OptionalInt containerId = player.openMenu(new SimpleMenuProvider(id, inventory, p -> {
            return new MerchantMenu(id, inventory, this);
        }, title));
        if (containerId.isPresent()) {
            MerchantOffers offers = getOffers();
            if (!offers.isEmpty()) {
                player.sendMerchantOffers(containerId.getAsInt(), offers, level, getVillagerXp(), showProgressBar(), canRestock());
            }
        }
    }
}
