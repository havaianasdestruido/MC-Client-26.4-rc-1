package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetContainerLootTable.class */
public class SetContainerLootTable extends LootItemConditionalFunction {
    public static final Codec<Holder.Reference<LootTable>> ID_ONLY_CODEC = LootTable.CODEC.comapFlatMap(holder -> {
        if (holder instanceof Holder.Reference) {
            Holder.Reference<LootTable> tag = (Holder.Reference) holder;
            return DataResult.success(tag);
        }
        return DataResult.error(() -> {
            return "Only tag names supported";
        });
    }, holder2 -> {
        return holder2;
    });
    public static final MapCodec<SetContainerLootTable> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ID_ONLY_CODEC.fieldOf("loot_table_id").forGetter(f -> {
            return f.lootTableId;
        }), Codec.LONG.optionalFieldOf("seed", 0L).forGetter(f2 -> {
            return Long.valueOf(f2.seed);
        }))).apply(i, (v1, v2, v3) -> {
            return new SetContainerLootTable(v1, v2, v3);
        });
    });
    private final Holder.Reference<LootTable> lootTableId;
    private final long seed;

    private SetContainerLootTable(final Optional<Holder<LootItemCondition>> condition, final Holder.Reference<LootTable> lootTableId, final long seed) {
        super(condition);
        this.lootTableId = lootTableId;
        this.seed = seed;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetContainerLootTable> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected void validateCustom(final ValidationContext context) {
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        itemStack.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(this.lootTableId.key(), this.seed));
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(final Holder.Reference<LootTable> value) {
        return simpleBuilder(conditions -> {
            return new SetContainerLootTable(conditions, value, 0L);
        });
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(final Holder.Reference<LootTable> value, final long seed) {
        return simpleBuilder(conditions -> {
            return new SetContainerLootTable(conditions, value, seed);
        });
    }
}
