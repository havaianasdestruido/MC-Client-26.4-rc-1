package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/DynamicLoot.class */
public class DynamicLoot extends SingleEntryContainerBase {
    public static final MapCodec<DynamicLoot> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Identifier.CODEC.fieldOf(JigsawBlockEntity.NAME).forGetter(e -> {
            return e.name;
        })).and(uniformFields(i)).apply(i, (v1, v2, v3, v4, v5) -> {
            return new DynamicLoot(v1, v2, v3, v4, v5);
        });
    });
    private final Identifier name;

    private DynamicLoot(final Identifier name, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
        this.name = name;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<DynamicLoot> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase
    public void createItemStack(final Consumer<ItemStack> output, final LootContext context) {
        context.addDynamicDrops(this.name, output);
    }

    public static UniformContainerBase.Builder<?> dynamicEntry(final Identifier name) {
        return simpleBuilder(weight, quality, conditions, functions -> {
            return new DynamicLoot(name, weight, quality, conditions, functions);
        });
    }
}
