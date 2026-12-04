package net.minecraft.world.level.levelgen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/MarsagliaPolarGaussian.class */
public class MarsagliaPolarGaussian {
    public final RandomSource randomSource;
    private double nextNextGaussian;
    private boolean haveNextNextGaussian;

    public MarsagliaPolarGaussian(final RandomSource randomSource) {
        this.randomSource = randomSource;
    }

    public void reset() {
        this.haveNextNextGaussian = false;
    }

    public double nextGaussian() {
        if (this.haveNextNextGaussian) {
            this.haveNextNextGaussian = false;
            return this.nextNextGaussian;
        }
        while (true) {
            double x = (2.0d * this.randomSource.nextDouble()) - 1.0d;
            double y = (2.0d * this.randomSource.nextDouble()) - 1.0d;
            double radiusSquared = Mth.square(x) + Mth.square(y);
            if (radiusSquared < 1.0d && radiusSquared != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double multiplier = Math.sqrt(((-2.0d) * Math.log(radiusSquared)) / radiusSquared);
                this.nextNextGaussian = y * multiplier;
                this.haveNextNextGaussian = true;
                return x * multiplier;
            }
        }
    }
}
