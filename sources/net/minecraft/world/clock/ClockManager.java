package net.minecraft.world.clock;

import net.minecraft.core.Holder;

/* loaded from: client (1).jar:net/minecraft/world/clock/ClockManager.class */
public interface ClockManager {
    ClockInstance getInstance(Holder<WorldClock> definition);
}
