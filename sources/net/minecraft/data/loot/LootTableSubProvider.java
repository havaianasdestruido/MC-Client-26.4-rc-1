package net.minecraft.data.loot;

import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/data/loot/LootTableSubProvider.class */
public interface LootTableSubProvider {

    /* loaded from: client (1).jar:net/minecraft/data/loot/LootTableSubProvider$Context.class */
    public interface Context extends BootstrapContextAccess {
        Holder.Reference<LootTable> accept(ResourceKey<LootTable> key, LootTable.Builder value);
    }

    /* loaded from: client (1).jar:net/minecraft/data/loot/LootTableSubProvider$Factory.class */
    public interface Factory {
        LootTableSubProvider create(Context context);
    }

    void run();
}
