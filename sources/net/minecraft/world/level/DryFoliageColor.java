package net.minecraft.world.level;

/* loaded from: client (1).jar:net/minecraft/world/level/DryFoliageColor.class */
public class DryFoliageColor {
    public static final int FOLIAGE_DRY_DEFAULT = -10732494;
    private static int[] pixels = new int[65536];

    public static void init(final int[] pixels2) {
        pixels = pixels2;
    }

    public static int get(final double temp, final double rain) {
        return ColorMapColorUtil.get(temp, rain, pixels, FOLIAGE_DRY_DEFAULT);
    }
}
