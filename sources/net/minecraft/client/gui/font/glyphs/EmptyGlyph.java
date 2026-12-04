package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.UnbakedGlyph;
import java.util.Objects;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Style;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/glyphs/EmptyGlyph.class */
public class EmptyGlyph implements UnbakedGlyph {
    private final GlyphInfo info;

    public EmptyGlyph(final float advance) {
        this.info = GlyphInfo.simple(advance);
    }

    @Override // com.mojang.blaze3d.font.UnbakedGlyph
    public GlyphInfo info() {
        return this.info;
    }

    @Override // com.mojang.blaze3d.font.UnbakedGlyph
    public BakedGlyph bake(final UnbakedGlyph.Stitcher stitcher) {
        return new BakedGlyph(this) { // from class: net.minecraft.client.gui.font.glyphs.EmptyGlyph.1
            final /* synthetic */ EmptyGlyph this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.client.gui.font.glyphs.BakedGlyph
            public GlyphInfo info() {
                return this.this$0.info;
            }

            @Override // net.minecraft.client.gui.font.glyphs.BakedGlyph
            public TextRenderable.Styled createGlyph(final float x, final float y, final int color, final int shadowColor, final Style style, final float boldOffset, final float shadowOffset) {
                return null;
            }
        };
    }
}
