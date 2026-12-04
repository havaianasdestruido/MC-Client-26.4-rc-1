package net.minecraft.world.entity;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/entity/SlotAccess.class */
public interface SlotAccess {
    ItemStack get();

    boolean set(ItemStack itemStack);

    static SlotAccess of(final Supplier<ItemStack> getter, final Consumer<ItemStack> setter) {
        return new SlotAccess() { // from class: net.minecraft.world.entity.SlotAccess.1
            @Override // net.minecraft.world.entity.SlotAccess
            public ItemStack get() {
                return (ItemStack) getter.get();
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public boolean set(final ItemStack itemStack) {
                setter.accept(itemStack);
                return true;
            }
        };
    }

    static SlotAccess forEquipmentSlot(final LivingEntity entity, final EquipmentSlot slot, final Predicate<ItemStack> validator) {
        return new SlotAccess() { // from class: net.minecraft.world.entity.SlotAccess.2
            @Override // net.minecraft.world.entity.SlotAccess
            public ItemStack get() {
                return LivingEntity.this.getItemBySlot(slot);
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public boolean set(final ItemStack itemStack) {
                if (!validator.test(itemStack)) {
                    return false;
                }
                LivingEntity.this.setItemSlot(slot, itemStack);
                return true;
            }
        };
    }

    static SlotAccess forEquipmentSlot(final LivingEntity entity, final EquipmentSlot slot) {
        return forEquipmentSlot(entity, slot, stack -> {
            return true;
        });
    }

    static SlotAccess forListElement(final List<ItemStack> stacks, final int index) {
        return new SlotAccess() { // from class: net.minecraft.world.entity.SlotAccess.3
            @Override // net.minecraft.world.entity.SlotAccess
            public ItemStack get() {
                return (ItemStack) stacks.get(index);
            }

            @Override // net.minecraft.world.entity.SlotAccess
            public boolean set(final ItemStack itemStack) {
                stacks.set(index, itemStack);
                return true;
            }
        };
    }
}
