package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphInfo;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/glyphs/BakedGlyph.class */
public interface BakedGlyph {
    GlyphInfo info();

    TextRenderable.Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset);
}
