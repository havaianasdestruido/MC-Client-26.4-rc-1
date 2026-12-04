package net.minecraft.world.ticks;

import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/ticks/LevelTickAccess.class */
public interface LevelTickAccess<T> extends TickAccess<T> {
    boolean willTickThisTick(BlockPos pos, T type);
}
