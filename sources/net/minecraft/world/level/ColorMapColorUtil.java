package net.minecraft.world.level;

/* loaded from: client (1).jar:net/minecraft/world/level/ColorMapColorUtil.class */
public interface ColorMapColorUtil {
    static int get(final double temp, double rain, final int[] pixels, final int defaultMapColor) {
        int x = (int) ((1.0d - temp) * 255.0d);
        int y = (int) ((1.0d - (rain * temp)) * 255.0d);
        int index = (y << 8) | x;
        if (index >= pixels.length) {
            return defaultMapColor;
        }
        return pixels[index];
    }
}
