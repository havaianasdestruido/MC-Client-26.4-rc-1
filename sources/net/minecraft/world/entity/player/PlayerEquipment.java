package net.minecraft.world.entity.player;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/PlayerEquipment.class */
public class PlayerEquipment extends EntityEquipment {
    private final Player player;

    public PlayerEquipment(final Player player) {
        this.player = player;
    }

    @Override // net.minecraft.world.entity.EntityEquipment
    public ItemStack set(final EquipmentSlot slot, final ItemStack itemStack) {
        if (slot == EquipmentSlot.MAINHAND) {
            return this.player.getInventory().setSelectedItem(itemStack);
        }
        return super.set(slot, itemStack);
    }

    @Override // net.minecraft.world.entity.EntityEquipment
    public ItemStack get(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            return this.player.getInventory().getSelectedItem();
        }
        return super.get(slot);
    }

    @Override // net.minecraft.world.entity.EntityEquipment
    public boolean isEmpty() {
        return this.player.getInventory().getSelectedItem().isEmpty() && super.isEmpty();
    }
}
