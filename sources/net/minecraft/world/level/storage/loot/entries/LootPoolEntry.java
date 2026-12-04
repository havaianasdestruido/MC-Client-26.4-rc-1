package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/LootPoolEntry.class */
public interface LootPoolEntry {
    int getWeight(final float luck);

    void createItemStack(Consumer<ItemStack> output, LootContext context);
}
