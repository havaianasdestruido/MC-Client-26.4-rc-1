package net.minecraft.world;

import net.minecraft.util.TimeUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/* loaded from: client (1).jar:net/minecraft/world/TickRateManager.class */
public class TickRateManager {
    public static final float MIN_TICKRATE = 1.0f;
    protected float tickrate = 20.0f;
    protected long nanosecondsPerTick = TimeUtil.NANOSECONDS_PER_SECOND / 20;
    protected int frozenTicksToRun = 0;
    protected boolean runGameElements = true;
    protected boolean isFrozen = false;

    public void setTickRate(final float rate) {
        this.tickrate = Math.max(rate, 1.0f);
        this.nanosecondsPerTick = (long) (TimeUtil.NANOSECONDS_PER_SECOND / this.tickrate);
    }

    public float tickrate() {
        return this.tickrate;
    }

    public float millisecondsPerTick() {
        return ((float) this.nanosecondsPerTick) / ((float) TimeUtil.NANOSECONDS_PER_MILLISECOND);
    }

    public long nanosecondsPerTick() {
        return this.nanosecondsPerTick;
    }

    public boolean runsNormally() {
        return this.runGameElements;
    }

    public boolean isSteppingForward() {
        return this.frozenTicksToRun > 0;
    }

    public void setFrozenTicksToRun(final int timeout) {
        this.frozenTicksToRun = timeout;
    }

    public int frozenTicksToRun() {
        return this.frozenTicksToRun;
    }

    public void setFrozen(final boolean state) {
        this.isFrozen = state;
    }

    public boolean isFrozen() {
        return this.isFrozen;
    }

    public void tick() {
        this.runGameElements = !this.isFrozen || this.frozenTicksToRun > 0;
        if (this.frozenTicksToRun > 0) {
            this.frozenTicksToRun--;
        }
    }

    public boolean isEntityFrozen(final Entity entity) {
        return (runsNormally() || (entity instanceof Player) || entity.countPlayerPassengers() > 0) ? false : true;
    }
}
