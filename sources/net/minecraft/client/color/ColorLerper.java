package net.minecraft.client.color;

import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ColorCollection;

/* loaded from: client (1).jar:net/minecraft/client/color/ColorLerper.class */
public class ColorLerper {
    public static final DyeColor[] MUSIC_NOTE_DYES = {DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.CYAN, DyeColor.GREEN, DyeColor.LIME, DyeColor.YELLOW, DyeColor.ORANGE, DyeColor.PINK, DyeColor.RED, DyeColor.MAGENTA};
    private static final ColorCollection<Integer> SHEEP_COLORS = ColorCollection.zipMap(ColorCollection.VALUES, CommonColors.TEXTURE_TINT_COLORS, dye, color -> {
        return Integer.valueOf(getModifiedColor(dye, color.intValue(), 0.75f));
    });
    private static final ColorCollection<Integer> MUSIC_NOTE_COLORS = ColorCollection.zipMap(ColorCollection.VALUES, CommonColors.TEXTURE_TINT_COLORS, dye, color -> {
        return Integer.valueOf(getModifiedColor(dye, color.intValue(), 1.25f));
    });

    public static int getLerpedColor(final Type type, final float tick) {
        int tickCount = Mth.floor(tick);
        int value = tickCount / type.colorDuration;
        int colorCount = type.dyes.length;
        int c1 = value % colorCount;
        int c2 = (value + 1) % colorCount;
        float subStep = ((tickCount % type.colorDuration) + Mth.frac(tick)) / type.colorDuration;
        int color1 = type.getColor(type.dyes[c1]);
        int color2 = type.getColor(type.dyes[c2]);
        return ARGB.srgbLerp(subStep, color1, color2);
    }

    private static int getModifiedColor(final DyeColor color, final int src, final float brightness) {
        if (color == DyeColor.WHITE) {
            return -1644826;
        }
        return ARGB.color(255, Math.clamp(Mth.floor(ARGB.red(src) * brightness), 0, 255), Math.clamp(Mth.floor(ARGB.green(src) * brightness), 0, 255), Math.clamp(Mth.floor(ARGB.blue(src) * brightness), 0, 255));
    }

    /* loaded from: client (1).jar:net/minecraft/client/color/ColorLerper$Type.class */
    public enum Type {
        SHEEP(25, DyeColor.values(), ColorLerper.SHEEP_COLORS),
        MUSIC_NOTE(30, ColorLerper.MUSIC_NOTE_DYES, ColorLerper.MUSIC_NOTE_COLORS);
        
        private final int colorDuration;
        private final ColorCollection<Integer> colors;
        private final DyeColor[] dyes;

        Type(final int colorDuration, final DyeColor[] dyes, final ColorCollection colors) {
            this.colorDuration = colorDuration;
            this.colors = colors;
            this.dyes = dyes;
        }

        public final int getColor(final DyeColor dyeColor) {
            return this.colors.pick(dyeColor).intValue();
        }
    }
}
