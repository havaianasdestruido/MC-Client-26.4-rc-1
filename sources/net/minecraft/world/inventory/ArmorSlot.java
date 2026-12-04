package net.minecraft.world.inventory;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ArmorSlot.class */
public class ArmorSlot extends Slot {
    private final LivingEntity owner;
    private final EquipmentSlot slot;
    private final Identifier emptyIcon;

    public ArmorSlot(final Container inventory, final LivingEntity owner, final EquipmentSlot slot, final int slotIndex, final int x, final int y, final Identifier emptyIcon) {
        super(inventory, slotIndex, x, y, Slot.Section.EQUIPMENT);
        this.owner = owner;
        this.slot = slot;
        this.emptyIcon = emptyIcon;
    }

    @Override // net.minecraft.world.inventory.Slot
    public void setByPlayer(final ItemStack itemStack, final ItemStack previous) {
        this.owner.onEquipItem(this.slot, previous, itemStack);
        super.setByPlayer(itemStack, previous);
    }

    @Override // net.minecraft.world.inventory.Slot
    public int getMaxStackSize() {
        return 1;
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPlace(final ItemStack itemStack) {
        return this.owner.isEquippableInSlot(itemStack, this.slot);
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean isActive() {
        return this.owner.canUseSlot(this.slot);
    }

    @Override // net.minecraft.world.inventory.Slot
    public boolean mayPickup(final Player player) {
        ItemStack itemStack = getItem();
        if (!itemStack.isEmpty() && !player.isCreative() && EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
            return false;
        }
        return super.mayPickup(player);
    }

    @Override // net.minecraft.world.inventory.Slot
    public Identifier getNoItemIcon() {
        return this.emptyIcon;
    }

    @Override // net.minecraft.world.inventory.Slot
    public Component getNarrationName() {
        return Component.translatable("narration.slot.name." + this.slot.getName());
    }
}
