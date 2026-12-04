package net.minecraft.util;

import com.mojang.blaze3d.systems.RenderSystem;

/* loaded from: client (1).jar:net/minecraft/util/SmoothDouble.class */
public class SmoothDouble {
    private double targetValue;
    private double remainingValue;
    private double lastAmount;

    public double getNewDeltaValue(final double targetDelta, final double time) {
        this.targetValue += targetDelta;
        double delta = this.targetValue - this.remainingValue;
        double newLastAmount = Mth.lerp(0.5d, this.lastAmount, delta);
        double deltaSign = Math.signum(delta);
        if (deltaSign * delta > deltaSign * this.lastAmount) {
            delta = newLastAmount;
        }
        this.lastAmount = newLastAmount;
        this.remainingValue += delta * time;
        return delta * time;
    }

    public void reset() {
        this.targetValue = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.remainingValue = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.lastAmount = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }
}
