package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/EmptyLootItem.class */
public class EmptyLootItem extends SingleEntryContainerBase {
    public static final MapCodec<EmptyLootItem> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return uniformFields(i).apply(i, (v1, v2, v3, v4) -> {
            return new EmptyLootItem(v1, v2, v3, v4);
        });
    });

    private EmptyLootItem(final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<EmptyLootItem> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase
    public void createItemStack(final Consumer<ItemStack> output, final LootContext context) {
    }

    public static UniformContainerBase.Builder<?> emptyItem() {
        return simpleBuilder(EmptyLootItem::new);
    }
}
