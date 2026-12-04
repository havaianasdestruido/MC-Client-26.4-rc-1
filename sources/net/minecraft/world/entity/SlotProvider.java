package net.minecraft.world.entity;

import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.item.slot.SlotCollection;

/* loaded from: client (1).jar:net/minecraft/world/entity/SlotProvider.class */
public interface SlotProvider {
    SlotAccess getSlot(int slot);

    default SlotCollection getSlotsFromRange(final IntList slots) {
        List<SlotAccess> slotList = slots.intStream().mapToObj(this::getSlot).filter((v0) -> {
            return Objects.nonNull(v0);
        }).toList();
        return SlotCollection.of(slotList);
    }
}
