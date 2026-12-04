package net.minecraft.world.ticks;

import java.util.function.Function;
import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/ticks/WorldGenTickAccess.class */
public class WorldGenTickAccess<T> implements LevelTickAccess<T> {
    private final Function<BlockPos, TickContainerAccess<T>> containerGetter;

    public WorldGenTickAccess(final Function<BlockPos, TickContainerAccess<T>> containerGetter) {
        this.containerGetter = containerGetter;
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public boolean hasScheduledTick(final BlockPos pos, final T type) {
        return this.containerGetter.apply(pos).hasScheduledTick(pos, type);
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public void schedule(final ScheduledTick<T> tick) {
        this.containerGetter.apply(tick.pos()).schedule(tick);
    }

    @Override // net.minecraft.world.ticks.LevelTickAccess
    public boolean willTickThisTick(final BlockPos pos, final T type) {
        return false;
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public int count() {
        return 0;
    }
}
