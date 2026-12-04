package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/LootItem.class */
public class LootItem extends SingleEntryContainerBase {
    public static final MapCodec<LootItem> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Item.CODEC.fieldOf(JigsawBlockEntity.NAME).forGetter(e -> {
            return e.item;
        })).and(uniformFields(i)).apply(i, (v1, v2, v3, v4, v5) -> {
            return new LootItem(v1, v2, v3, v4, v5);
        });
    });
    private final Holder<Item> item;

    private LootItem(final Holder<Item> item, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
        this.item = item;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<LootItem> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase
    public void createItemStack(final Consumer<ItemStack> output, final LootContext context) {
        output.accept(new ItemStack(this.item));
    }

    public static UniformContainerBase.Builder<?> lootTableItem(final ItemLike item) {
        return simpleBuilder(weight, quality, conditions, functions -> {
            return new LootItem(item.asItem().builtInRegistryHolder(), weight, quality, conditions, functions);
        });
    }
}
