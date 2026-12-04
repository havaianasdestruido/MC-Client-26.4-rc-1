package net.minecraft.world.level.levelgen.synth;

import java.util.Locale;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NoiseUtils.class */
public class NoiseUtils {
    public static double biasTowardsExtreme(final double noise, final double factor) {
        return noise + ((Math.sin(3.141592653589793d * noise) * factor) / 3.141592653589793d);
    }

    public static void parityNoiseOctaveConfigString(final StringBuilder sb, final double xo, final double yo, final double zo, final byte[] p) {
        sb.append(String.format(Locale.ROOT, "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d", Float.valueOf((float) xo), Float.valueOf((float) yo), Float.valueOf((float) zo), Byte.valueOf(p[0]), Byte.valueOf(p[255])));
    }

    public static void parityNoiseOctaveConfigString(final StringBuilder sb, final double xo, final double yo, final double zo, final int[] p) {
        sb.append(String.format(Locale.ROOT, "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d", Float.valueOf((float) xo), Float.valueOf((float) yo), Float.valueOf((float) zo), Integer.valueOf(p[0]), Integer.valueOf(p[255])));
    }
}
