package net.minecraft.world.entity;

import java.util.function.Consumer;

/* loaded from: client (1).jar:net/minecraft/world/entity/AnimationState.class */
public class AnimationState {
    private static final int STOPPED = Integer.MIN_VALUE;
    private int startTick = Integer.MIN_VALUE;

    public void start(final int tickCount) {
        this.startTick = tickCount;
    }

    public void startIfStopped(final int tickCount) {
        if (!isStarted()) {
            start(tickCount);
        }
    }

    public void animateWhen(final boolean condition, final int tickCount) {
        if (condition) {
            startIfStopped(tickCount);
        } else {
            stop();
        }
    }

    public void stop() {
        this.startTick = Integer.MIN_VALUE;
    }

    public void ifStarted(final Consumer<AnimationState> timer) {
        if (isStarted()) {
            timer.accept(this);
        }
    }

    public void fastForward(final int ticks, final float timeScale) {
        if (!isStarted()) {
            return;
        }
        this.startTick -= (int) (ticks * timeScale);
    }

    public long getTimeInMillis(final float ageInTicks) {
        float timeInTicks = ageInTicks - this.startTick;
        return timeInTicks * 50.0f;
    }

    public boolean isStarted() {
        return this.startTick != Integer.MIN_VALUE;
    }

    public void copyFrom(final AnimationState state) {
        this.startTick = state.startTick;
    }
}
