package net.minecraft.world.item.component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/component/ConsumableListener.class */
public interface ConsumableListener {
    void onConsume(Level level, LivingEntity user, ItemStack stack, Consumable consumable);
}
