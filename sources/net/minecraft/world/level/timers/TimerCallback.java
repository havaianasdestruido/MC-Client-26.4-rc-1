package net.minecraft.world.level.timers;

import com.mojang.serialization.MapCodec;

/* loaded from: client (1).jar:net/minecraft/world/level/timers/TimerCallback.class */
public interface TimerCallback<T> {
    void handle(final T context, TimerQueue<T> queue, long time);

    MapCodec<? extends TimerCallback<T>> codec();
}
