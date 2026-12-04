package net.minecraft.world.item.slot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/ContentsSlotSource.class */
public class ContentsSlotSource extends TransformedSlotSource {
    public static final MapCodec<ContentsSlotSource> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(t -> {
            return t.component;
        })).apply(i, ContentsSlotSource::new);
    });
    private final ContainerComponentManipulator<?> component;

    private ContentsSlotSource(final Holder<SlotSource> slotSource, final ContainerComponentManipulator<?> component) {
        super(slotSource);
        this.component = component;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource, net.minecraft.world.item.slot.SlotSource
    public MapCodec<ContentsSlotSource> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.item.slot.TransformedSlotSource
    protected SlotCollection transform(final SlotCollection slots) {
        ContainerComponentManipulator<?> containerComponentManipulator = this.component;
        Objects.requireNonNull(containerComponentManipulator);
        return slots.flatMap(this::getSlots);
    }
}
