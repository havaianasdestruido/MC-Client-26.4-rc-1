package net.minecraft.world.item.slot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/CompositeSlotSource.class */
public abstract class CompositeSlotSource implements SlotSource {
    protected final HolderSet<SlotSource> terms;
    private final Function<LootContext, SlotCollection> compositeSlotSource;

    @Override // net.minecraft.world.item.slot.SlotSource
    public abstract MapCodec<? extends CompositeSlotSource> codec();

    /* JADX INFO: Access modifiers changed from: protected */
    public CompositeSlotSource(final HolderSet<SlotSource> terms) {
        this.terms = terms;
        this.compositeSlotSource = group(terms);
    }

    private static Function<LootContext, SlotCollection> group(final HolderSet<SlotSource> terms) {
        if (!terms.isBound()) {
            return context -> {
                List<SlotCollection> collections = new ArrayList<>();
                Iterator i$ = terms.iterator();
                while (i$.hasNext()) {
                    Holder<SlotSource> term = (Holder) i$.next();
                    collections.add(term.value().provide(context));
                }
                return SlotCollection.concat(collections);
            };
        }
        switch (terms.size()) {
            case 0:
                return lootContext -> {
                    return SlotCollection.EMPTY;
                };
            case 1:
                Holder<SlotSource> term = terms.get(0);
                return context2 -> {
                    return ((SlotSource) term.value()).provide(context2);
                };
            case 2:
                Holder<SlotSource> first = terms.get(0);
                Holder<SlotSource> second = terms.get(1);
                return context3 -> {
                    return SlotCollection.concat(((SlotSource) first.value()).provide(context3), ((SlotSource) second.value()).provide(context3));
                };
            default:
                return context4 -> {
                    List<SlotCollection> collections = new ArrayList<>();
                    Iterator i$ = terms.iterator();
                    while (i$.hasNext()) {
                        Holder<SlotSource> term2 = (Holder) i$.next();
                        collections.add(term2.value().provide(context4));
                    }
                    return SlotCollection.concat(collections);
                };
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends CompositeSlotSource> MapCodec<T> createCodec(final Function<HolderSet<SlotSource>, T> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(SlotSources.LIST_CODEC.fieldOf("terms").forGetter(t -> {
                return t.terms;
            })).apply(i, factory);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends CompositeSlotSource> Codec<T> createInlineCodec(final Function<HolderSet<SlotSource>, T> factory) {
        return SlotSources.LIST_CODEC.xmap(factory, t -> {
            return t.terms;
        });
    }

    @Override // net.minecraft.world.item.slot.SlotSource
    public SlotCollection provide(final LootContext context) {
        return this.compositeSlotSource.apply(context);
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        Validatable.validateHolderSet(context, "terms", this.terms);
    }
}
