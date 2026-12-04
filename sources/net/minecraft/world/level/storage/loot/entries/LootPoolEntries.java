package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/LootPoolEntries.class */
public class LootPoolEntries {
    public static final Codec<LootPoolEntryContainer> CODEC = BuiltInRegistries.LOOT_POOL_ENTRY_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });

    public static void bootstrap(final WritableRegistry<MapCodec<? extends LootPoolEntryContainer>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<EmptyLootItem>>) registry, "empty", EmptyLootItem.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LootItem>>) registry, DecoratedPotBlockEntity.TAG_ITEM, LootItem.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NestedLootTable>>) registry, "loot_table", NestedLootTable.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DynamicLoot>>) registry, "dynamic", DynamicLoot.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TagEntry>>) registry, "tag", TagEntry.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SlotLoot>>) registry, "slots", SlotLoot.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<AlternativesEntry>>) registry, "alternatives", AlternativesEntry.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SequentialEntry>>) registry, "sequence", SequentialEntry.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EntryGroup>>) registry, "group", EntryGroup.MAP_CODEC);
    }
}
