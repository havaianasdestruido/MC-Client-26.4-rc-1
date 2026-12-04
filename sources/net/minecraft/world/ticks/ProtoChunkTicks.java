package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/ticks/ProtoChunkTicks.class */
public class ProtoChunkTicks<T> implements TickContainerAccess<T>, SerializableTickContainer<T> {
    private final List<SavedTick<T>> ticks = new ArrayList();
    private final Set<SavedTick<?>> ticksPerPosition = new ObjectOpenCustomHashSet(SavedTick.UNIQUE_TICK_HASH);

    @Override // net.minecraft.world.ticks.TickAccess
    public void schedule(final ScheduledTick<T> tick) {
        SavedTick<T> newTick = new SavedTick<>(tick.type(), tick.pos(), 0, tick.priority());
        schedule(newTick);
    }

    private void schedule(final SavedTick<T> newTick) {
        if (this.ticksPerPosition.add(newTick)) {
            this.ticks.add(newTick);
        }
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public boolean hasScheduledTick(final BlockPos pos, final T type) {
        return this.ticksPerPosition.contains(SavedTick.probe(type, pos));
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public int count() {
        return this.ticks.size();
    }

    @Override // net.minecraft.world.ticks.SerializableTickContainer
    public List<SavedTick<T>> pack(final long currentTick) {
        return this.ticks;
    }

    public List<SavedTick<T>> scheduledTicks() {
        return List.copyOf(this.ticks);
    }

    public static <T> ProtoChunkTicks<T> load(final List<SavedTick<T>> ticks) {
        ProtoChunkTicks<T> result = new ProtoChunkTicks<>();
        Objects.requireNonNull(result);
        ticks.forEach(this::schedule);
        return result;
    }
}
