package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/NestedLootTable.class */
public class NestedLootTable extends ExpandableContainerBase {
    public static final MapCodec<NestedLootTable> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(LootTable.LIST_CODEC.fieldOf("value").forGetter(e -> {
            return e.value;
        })).and(expandableFields(i)).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new NestedLootTable(v1, v2, v3, v4, v5, v6);
        });
    });
    private final HolderSet<LootTable> value;

    private NestedLootTable(final HolderSet<LootTable> value, final boolean expand, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(expand, weight, quality, condition, modifier);
        this.value = value;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<NestedLootTable> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase
    protected boolean addExpandedEntries(final Consumer<LootPoolEntry> output) {
        Iterator<LootTable> it = this.value.iterator();
        while (it.hasNext()) {
            final Holder<LootTable> table = (Holder) it.next();
            output.accept(new UniformContainerBase.EntryBase(this) { // from class: net.minecraft.world.level.storage.loot.entries.NestedLootTable.1
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                {
                    super(this);
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
                public void createItemStack(final Consumer<ItemStack> output2, final LootContext context) {
                    ((LootTable) table.value()).getRandomItemsRaw(context, output2);
                }
            });
        }
        return true;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase
    protected boolean addUnexpandedEntry(final Consumer<LootPoolEntry> output) {
        output.accept(new UniformContainerBase.EntryBase(this) { // from class: net.minecraft.world.level.storage.loot.entries.NestedLootTable.2
            final /* synthetic */ NestedLootTable this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
            public void createItemStack(final Consumer<ItemStack> output2, final LootContext context) {
                this.this$0.value.forEach(t -> {
                    ((LootTable) t.value()).getRandomItemsRaw(context, output2);
                });
            }
        });
        return true;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer, net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        super.validate(context);
        Validatable.validateHolderSet(context, "value", this.value);
    }

    public static UniformContainerBase.Builder<?> lootTableReference(final Holder<LootTable> table) {
        return simpleBuilder(weight, quality, conditions, functions -> {
            return new NestedLootTable(HolderSet.direct(table), false, weight, quality, conditions, functions);
        });
    }

    public static UniformContainerBase.Builder<?> inlineLootTable(final LootTable table) {
        return lootTableReference(Holder.direct(table));
    }
}
