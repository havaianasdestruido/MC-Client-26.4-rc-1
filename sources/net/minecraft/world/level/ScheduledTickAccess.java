package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;

/* loaded from: client (1).jar:net/minecraft/world/level/ScheduledTickAccess.class */
public interface ScheduledTickAccess {
    <T> ScheduledTick<T> createTick(BlockPos pos, T type, int tickDelay, TickPriority priority);

    <T> ScheduledTick<T> createTick(BlockPos pos, T type, int tickDelay);

    LevelTickAccess<Block> getBlockTicks();

    LevelTickAccess<Fluid> getFluidTicks();

    default void scheduleTick(final BlockPos pos, final Block type, final int tickDelay, final TickPriority priority) {
        getBlockTicks().schedule(createTick(pos, type, tickDelay, priority));
    }

    default void scheduleTick(final BlockPos pos, final Block type, final int tickDelay) {
        getBlockTicks().schedule(createTick(pos, type, tickDelay));
    }

    default void scheduleTick(final BlockPos pos, final Fluid type, final int tickDelay, final TickPriority priority) {
        getFluidTicks().schedule(createTick(pos, type, tickDelay, priority));
    }

    default void scheduleTick(final BlockPos pos, final Fluid type, final int tickDelay) {
        getFluidTicks().schedule(createTick(pos, type, tickDelay));
    }
}
