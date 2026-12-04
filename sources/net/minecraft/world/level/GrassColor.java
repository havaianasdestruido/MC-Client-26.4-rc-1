package net.minecraft.world.level;

/* loaded from: client (1).jar:net/minecraft/world/level/GrassColor.class */
public class GrassColor {
    private static int[] pixels = new int[65536];

    public static void init(final int[] pixels2) {
        pixels = pixels2;
    }

    public static int get(final double temp, final double rain) {
        return ColorMapColorUtil.get(temp, rain, pixels, -65281);
    }

    public static int getDefaultColor() {
        return get(0.5d, 1.0d);
    }
}
