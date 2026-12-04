package net.minecraft.world.clock;

/* loaded from: client (1).jar:net/minecraft/world/clock/ClockInstance.class */
public interface ClockInstance {
    long totalTicks();

    float partialTick();

    float rate();

    boolean isPaused();
}
