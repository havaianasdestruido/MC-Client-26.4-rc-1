package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/ticks/TickAccess.class */
public interface TickAccess<T> {
    void schedule(ScheduledTick<T> tick);

    boolean hasScheduledTick(BlockPos pos, T type);

    int count();
}
