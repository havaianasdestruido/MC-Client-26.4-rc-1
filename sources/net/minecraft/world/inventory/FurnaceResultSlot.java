package net.minecraft.world.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/inventory/FurnaceResultSlot.class */
public class FurnaceResultSlot extends Slot {
    private final Player player;
    private int removeCount;

    public FurnaceResultSlot(final Player player, final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y, Slot.Section.RESULT);
        this.player = player;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return false;
    }

    @Override // net.minecraft.world.inventory.Slot
    public Component getNarrationName() {
        return Component.translatable("narration.slot.name.result");
    }

    @Override // net.minecraft.world.inventory.Slot
    public ItemStack remove(final int amount) {
        if (hasItem()) {
            this.removeCount += Math.min(amount, getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override // net.minecraft.world.inventory.Slot
    public void onTake(final Player player, final ItemStack carried) {
        checkTakeAchievements(carried);
        super.onTake(player, carried);
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void onQuickCraft(final ItemStack picked, final int count) {
        this.removeCount += count;
        checkTakeAchievements(picked);
    }

    @Override // net.minecraft.world.inventory.Slot
    protected void checkTakeAchievements(final ItemStack carried) {
        carried.onCraftedBy(this.player, this.removeCount);
        Player player = this.player;
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            Container container = this.container;
            if (container instanceof AbstractFurnaceBlockEntity) {
                AbstractFurnaceBlockEntity abstractFurnaceBlockEntity = (AbstractFurnaceBlockEntity) container;
                abstractFurnaceBlockEntity.awardUsedRecipesAndPopExperience(serverPlayer);
            }
        }
        this.removeCount = 0;
    }
}
