package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.SpecialGlyphs;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/AllMissingGlyphProvider.class */
public class AllMissingGlyphProvider implements GlyphProvider {
    private static final UnbakedGlyph MISSING_INSTANCE = new UnbakedGlyph() { // from class: net.minecraft.client.gui.font.AllMissingGlyphProvider.1
        @Override // com.mojang.blaze3d.font.UnbakedGlyph
        public GlyphInfo info() {
            return SpecialGlyphs.MISSING;
        }

        @Override // com.mojang.blaze3d.font.UnbakedGlyph
        public BakedGlyph bake(final UnbakedGlyph.Stitcher stitcher) {
            return stitcher.getMissing();
        }
    };

    @Override // com.mojang.blaze3d.font.GlyphProvider
    public UnbakedGlyph getGlyph(final int codepoint) {
        return MISSING_INSTANCE;
    }

    @Override // com.mojang.blaze3d.font.GlyphProvider
    public IntSet getSupportedGlyphs() {
        return IntSets.EMPTY_SET;
    }
}
