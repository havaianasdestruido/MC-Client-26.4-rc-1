package net.minecraft.world.level.storage.loot.providers.nbt;

import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/nbt/NbtProvider.class */
public interface NbtProvider extends Validatable {
    Tag get(LootContext context);

    MapCodec<? extends NbtProvider> codec();
}
