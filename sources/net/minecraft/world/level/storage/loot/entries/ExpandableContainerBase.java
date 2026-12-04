package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/ExpandableContainerBase.class */
public abstract class ExpandableContainerBase extends UniformContainerBase {
    protected final boolean expand;

    @Override // net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public abstract MapCodec<? extends ExpandableContainerBase> codec();

    protected abstract boolean addExpandedEntries(Consumer<LootPoolEntry> output);

    protected abstract boolean addUnexpandedEntry(Consumer<LootPoolEntry> output);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends ExpandableContainerBase> Products.P5<RecordCodecBuilder.Mu<T>, Boolean, Integer, Integer, Optional<Holder<LootItemCondition>>, Optional<Holder<LootItemFunction>>> expandableFields(final RecordCodecBuilder.Instance<T> i) {
        return i.group(Codec.BOOL.optionalFieldOf("expand", false).forGetter(e -> {
            return Boolean.valueOf(e.expand);
        })).and(uniformFields(i));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ExpandableContainerBase(final boolean expand, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(weight, quality, condition, modifier);
        this.expand = expand;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public final boolean expandRaw(final LootContext context, final Consumer<LootPoolEntry> output) {
        if (this.expand) {
            return addExpandedEntries(output);
        }
        return addUnexpandedEntry(output);
    }
}
