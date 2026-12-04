package net.minecraft.client.gui.font;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/GlyphStitcher.class */
public class GlyphStitcher implements AutoCloseable {
    private final TextureManager textureManager;
    private final Identifier texturePrefix;
    private final List<FontTexture> textures = new ArrayList();

    public GlyphStitcher(final TextureManager textureManager, final Identifier texturePrefix) {
        this.textureManager = textureManager;
        this.texturePrefix = texturePrefix;
    }

    public void reset() {
        this.textures.forEach((v0) -> {
            v0.close();
        });
        this.textures.clear();
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        reset();
    }

    public BakedSheetGlyph stitch(final GlyphInfo info, final GlyphBitmap glyphBitmap) {
        for (FontTexture texture : this.textures) {
            BakedSheetGlyph glyph = texture.add(info, glyphBitmap);
            if (glyph != null) {
                return glyph;
            }
        }
        int nextIndex = this.textures.size();
        Identifier name = textureName(nextIndex);
        boolean isColored = glyphBitmap.isColored();
        GlyphRenderTypes renderTypes = isColored ? GlyphRenderTypes.createForColorTexture(name) : GlyphRenderTypes.createForGrayscaleTexture(name);
        FontTexture texture2 = new FontTexture(this.textureManager, name, renderTypes, isColored);
        this.textures.add(texture2);
        return texture2.add(info, glyphBitmap);
    }

    private Identifier textureName(final int index) {
        return this.texturePrefix.withSuffix("/" + index);
    }
}
