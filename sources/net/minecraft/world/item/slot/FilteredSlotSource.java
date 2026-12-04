package net.minecraft.world.item.slot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.Holder;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/FilteredSlotSource.class */
public class FilteredSlotSource extends TransformedSlotSource {
    public static final MapCodec<FilteredSlotSource> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(ItemPredicate.CODEC.fieldOf("item_filter").forGetter(t -> {
            return t.filter;
        })).apply(i, FilteredSlotSource::new);
    });
    private final ItemPredicate filter;

    private FilteredSlotSource(final Holder<SlotSource> slotSource, final ItemPredicate filter) {
        super(slotSource);
        this.filter = filter;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource, net.minecraft.world.item.slot.SlotSource
    public MapCodec<FilteredSlotSource> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource
    protected SlotCollection transform(final SlotCollection slots) {
        return slots.filter(this.filter);
    }
}
