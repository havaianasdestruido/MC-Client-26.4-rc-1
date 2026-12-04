package net.minecraft.world.level.levelgen.synth;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/SimplexNoise.class */
public class SimplexNoise extends GradientNoise {
    public static final double STANDARD_DEVIATION = 0.42544d;
    public static final Interval RANGE = Interval.ofSymmetric(2.0f);
    private static final double SQRT_3 = Math.sqrt(3.0d);
    private static final double F2 = 0.5d * (SQRT_3 - 1.0d);
    private static final double G2 = (3.0d - SQRT_3) / 6.0d;

    public SimplexNoise(final RandomSource random) {
        super(random);
    }

    public SimplexNoise(final RandomSource random, final boolean discardNoiseOffset) {
        super(random, discardNoiseOffset ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : 256.0d);
    }

    @Override // net.minecraft.world.level.levelgen.synth.Noise
    public Interval range() {
        return RANGE;
    }

    private double getCornerNoise3D(final int index, final double x, final double y, final double z, final double base) {
        double n0;
        double t0 = ((base - (x * x)) - (y * y)) - (z * z);
        if (t0 < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            n0 = 0.0d;
        } else {
            double t02 = t0 * t0;
            n0 = t02 * t02 * GRADIENT[index].dot(x, y, z);
        }
        return n0;
    }

    @Override // net.minecraft.world.level.levelgen.synth.Noise
    public float get(final double _xin, final double _yin) {
        int i1;
        int j1;
        double xin = _xin + this.offsetX;
        double yin = _yin + this.offsetY;
        double s = (xin + yin) * F2;
        int i = Mth.floor(xin + s);
        int j = Mth.floor(yin + s);
        double t = (i + j) * G2;
        double X0 = i - t;
        double Y0 = j - t;
        double x0 = xin - X0;
        double y0 = yin - Y0;
        if (x0 > y0) {
            i1 = 1;
            j1 = 0;
        } else {
            i1 = 0;
            j1 = 1;
        }
        double x1 = (x0 - i1) + G2;
        double y1 = (y0 - j1) + G2;
        double x2 = (x0 - 1.0d) + (2.0d * G2);
        double y2 = (y0 - 1.0d) + (2.0d * G2);
        int ii = i & 255;
        int jj = j & 255;
        int gi0 = permute(ii + permute(jj)) % 12;
        int gi1 = permute((ii + i1) + permute(jj + j1)) % 12;
        int gi2 = permute((ii + 1) + permute(jj + 1)) % 12;
        double n0 = getCornerNoise3D(gi0, x0, y0, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
        double n1 = getCornerNoise3D(gi1, x1, y1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
        double n2 = getCornerNoise3D(gi2, x2, y2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
        return (float) (70.0d * (n0 + n1 + n2));
    }

    @Override // net.minecraft.world.level.levelgen.synth.Noise
    public float get(final double _xin, final double _yin, final double _zin) {
        int i1;
        int j1;
        int k1;
        int i2;
        int j2;
        int k2;
        double xin = _xin + this.offsetX;
        double yin = _yin + this.offsetY;
        double zin = _zin + this.offsetZ;
        double s = (xin + yin + zin) * 0.3333333333333333d;
        int i = Mth.floor(xin + s);
        int j = Mth.floor(yin + s);
        int k = Mth.floor(zin + s);
        double t = (i + j + k) * 0.16666666666666666d;
        double X0 = i - t;
        double Y0 = j - t;
        double Z0 = k - t;
        double x0 = xin - X0;
        double y0 = yin - Y0;
        double z0 = zin - Z0;
        if (x0 >= y0) {
            if (y0 >= z0) {
                i1 = 1;
                j1 = 0;
                k1 = 0;
                i2 = 1;
                j2 = 1;
                k2 = 0;
            } else if (x0 >= z0) {
                i1 = 1;
                j1 = 0;
                k1 = 0;
                i2 = 1;
                j2 = 0;
                k2 = 1;
            } else {
                i1 = 0;
                j1 = 0;
                k1 = 1;
                i2 = 1;
                j2 = 0;
                k2 = 1;
            }
        } else if (y0 < z0) {
            i1 = 0;
            j1 = 0;
            k1 = 1;
            i2 = 0;
            j2 = 1;
            k2 = 1;
        } else if (x0 < z0) {
            i1 = 0;
            j1 = 1;
            k1 = 0;
            i2 = 0;
            j2 = 1;
            k2 = 1;
        } else {
            i1 = 0;
            j1 = 1;
            k1 = 0;
            i2 = 1;
            j2 = 1;
            k2 = 0;
        }
        double x1 = (x0 - i1) + 0.16666666666666666d;
        double y1 = (y0 - j1) + 0.16666666666666666d;
        double z1 = (z0 - k1) + 0.16666666666666666d;
        double x2 = (x0 - i2) + 0.3333333333333333d;
        double y2 = (y0 - j2) + 0.3333333333333333d;
        double z2 = (z0 - k2) + 0.3333333333333333d;
        double x3 = (x0 - 1.0d) + 0.5d;
        double y3 = (y0 - 1.0d) + 0.5d;
        double z3 = (z0 - 1.0d) + 0.5d;
        int ii = i & 255;
        int jj = j & 255;
        int kk = k & 255;
        int gi0 = permute(ii + permute(jj + permute(kk))) % 12;
        int gi1 = permute((ii + i1) + permute((jj + j1) + permute(kk + k1))) % 12;
        int gi2 = permute((ii + i2) + permute((jj + j2) + permute(kk + k2))) % 12;
        int gi3 = permute((ii + 1) + permute((jj + 1) + permute(kk + 1))) % 12;
        double n0 = getCornerNoise3D(gi0, x0, y0, z0, 0.6d);
        double n1 = getCornerNoise3D(gi1, x1, y1, z1, 0.6d);
        double n2 = getCornerNoise3D(gi2, x2, y2, z2, 0.6d);
        double n3 = getCornerNoise3D(gi3, x3, y3, z3, 0.6d);
        return (float) (32.0d * (n0 + n1 + n2 + n3));
    }
}
