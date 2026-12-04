package com.mojang.blaze3d.font;

import net.minecraft.client.gui.font.glyphs.BakedGlyph;

/* loaded from: client (1).jar:com/mojang/blaze3d/font/UnbakedGlyph.class */
public interface UnbakedGlyph {

    /* loaded from: client (1).jar:com/mojang/blaze3d/font/UnbakedGlyph$Stitcher.class */
    public interface Stitcher {
        BakedGlyph stitch(GlyphInfo info, GlyphBitmap glyphBitmap);

        BakedGlyph getMissing();
    }

    GlyphInfo info();

    BakedGlyph bake(Stitcher stitcher);
}
