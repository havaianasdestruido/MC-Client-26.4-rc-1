package net.minecraft.client.gui;

import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/client/gui/GlyphSource.class */
public interface GlyphSource {
    BakedGlyph getGlyph(int codepoint);

    BakedGlyph getRandomGlyph(RandomSource random, int width);
}
