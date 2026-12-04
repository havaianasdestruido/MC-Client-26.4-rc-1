package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/TagEntry.class */
public class TagEntry extends ExpandableContainerBase {
    public static final MapCodec<TagEntry> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(e -> {
            return e.tag;
        })).and(expandableFields(i)).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new TagEntry(v1, v2, v3, v4, v5, v6);
        });
    });
    private final HolderSet<Item> tag;

    private TagEntry(final HolderSet<Item> tag, final boolean expand, final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(expand, weight, quality, condition, modifier);
        this.tag = tag;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase, net.minecraft.world.level.storage.loot.entries.UniformContainerBase, net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public MapCodec<TagEntry> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase
    protected boolean addExpandedEntries(final Consumer<LootPoolEntry> output) {
        Iterator<Item> it = this.tag.iterator();
        while (it.hasNext()) {
            final Holder<Item> item = (Holder) it.next();
            output.accept(new UniformContainerBase.EntryBase(this) { // from class: net.minecraft.world.level.storage.loot.entries.TagEntry.1
                /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
                {
                    super(this);
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
                public void createItemStack(final Consumer<ItemStack> output2, final LootContext context) {
                    output2.accept(new ItemStack(item));
                }
            });
        }
        return true;
    }

    @Override // net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase
    protected boolean addUnexpandedEntry(final Consumer<LootPoolEntry> output) {
        output.accept(new UniformContainerBase.EntryBase(this) { // from class: net.minecraft.world.level.storage.loot.entries.TagEntry.2
            final /* synthetic */ TagEntry this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
            public void createItemStack(final Consumer<ItemStack> output2, final LootContext context) {
                this.this$0.tag.forEach(item -> {
                    output2.accept(new ItemStack(item));
                });
            }
        });
        return true;
    }

    public static UniformContainerBase.Builder<?> tagContents(final HolderSet<Item> tag) {
        return simpleBuilder(weight, quality, conditions, functions -> {
            return new TagEntry(tag, false, weight, quality, conditions, functions);
        });
    }

    public static UniformContainerBase.Builder<?> expandTag(final HolderSet<Item> tag) {
        return simpleBuilder(weight, quality, conditions, functions -> {
            return new TagEntry(tag, true, weight, quality, conditions, functions);
        });
    }
}
