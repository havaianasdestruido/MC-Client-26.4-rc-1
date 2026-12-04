package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/color/item/ItemTintSource.class */
public interface ItemTintSource {
    int calculate(ItemStack itemStack, ClientLevel level, LivingEntity owner);

    MapCodec<? extends ItemTintSource> type();
}
