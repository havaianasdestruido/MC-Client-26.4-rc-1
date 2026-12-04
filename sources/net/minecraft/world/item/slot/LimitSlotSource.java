package net.minecraft.world.item.slot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/LimitSlotSource.class */
public class LimitSlotSource extends TransformedSlotSource {
    public static final MapCodec<LimitSlotSource> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(ExtraCodecs.POSITIVE_INT.fieldOf("limit").forGetter(t -> {
            return Integer.valueOf(t.limit);
        })).apply(i, (v1, v2) -> {
            return new LimitSlotSource(v1, v2);
        });
    });
    private final int limit;

    private LimitSlotSource(final Holder<SlotSource> slotSource, final int limit) {
        super(slotSource);
        this.limit = limit;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource, net.minecraft.world.item.slot.SlotSource
    public MapCodec<LimitSlotSource> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource
    protected SlotCollection transform(final SlotCollection slots) {
        return slots.limit(this.limit);
    }
}
