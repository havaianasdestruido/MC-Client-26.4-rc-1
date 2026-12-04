package com.mojang.blaze3d.font;

import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Matrix;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

/* loaded from: client (1).jar:com/mojang/blaze3d/font/TrueTypeGlyphProvider.class */
public class TrueTypeGlyphProvider implements GlyphProvider {
    private ByteBuffer fontMemory;
    private FT_Face face;
    private final float oversample;
    private final CodepointMap<GlyphEntry> glyphs = new CodepointMap<>(x$0 -> {
        return new GlyphEntry[x$0];
    }, x$02 -> {
        return new GlyphEntry[x$02];
    });

    public TrueTypeGlyphProvider(final ByteBuffer fontMemory, final FT_Face face, final float size, final float oversample, final float shiftX, final float shiftY, final String skip) {
        this.fontMemory = fontMemory;
        this.face = face;
        this.oversample = oversample;
        IntArraySet intArraySet = new IntArraySet();
        IntStream codePoints = skip.codePoints();
        Objects.requireNonNull(intArraySet);
        codePoints.forEach(this::add);
        int pixelsPerEm = Math.round(size * oversample);
        FreeType.FT_Set_Pixel_Sizes(face, pixelsPerEm, pixelsPerEm);
        float transformX = shiftX * oversample;
        float transformY = (-shiftY) * oversample;
        MemoryStack stack = MemoryStack.stackPush();
        try {
            FT_Vector vector = FreeTypeUtil.setVector(FT_Vector.malloc(stack), transformX, transformY);
            FreeType.FT_Set_Transform(face, (FT_Matrix) null, vector);
            IntBuffer indexPtr = stack.mallocInt(1);
            int codepoint = (int) FreeType.FT_Get_First_Char(face, indexPtr);
            while (true) {
                int index = indexPtr.get(0);
                if (index == 0) {
                    break;
                }
                if (!intArraySet.contains(codepoint)) {
                    this.glyphs.put(codepoint, new GlyphEntry(index));
                }
                codepoint = (int) FreeType.FT_Get_Next_Char(face, codepoint, indexPtr);
            }
            if (stack != null) {
                stack.close();
            }
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // com.mojang.blaze3d.font.GlyphProvider
    public UnbakedGlyph getGlyph(final int codepoint) {
        GlyphEntry entry = this.glyphs.get(codepoint);
        if (entry != null) {
            return getOrLoadGlyphInfo(codepoint, entry);
        }
        return null;
    }

    private UnbakedGlyph getOrLoadGlyphInfo(final int codepoint, final GlyphEntry entry) {
        UnbakedGlyph result = entry.glyph;
        if (result == null) {
            FT_Face face = validateFontOpen();
            synchronized (face) {
                result = entry.glyph;
                if (result == null) {
                    result = loadGlyph(codepoint, face, entry.index);
                    entry.glyph = result;
                }
            }
        }
        return result;
    }

    private UnbakedGlyph loadGlyph(final int codepoint, final FT_Face face, final int index) {
        int errorCode = FreeType.FT_Load_Glyph(face, index, 4194312);
        if (errorCode != 0) {
            FreeTypeUtil.assertError(errorCode, String.format(Locale.ROOT, "Loading glyph U+%06X", Integer.valueOf(codepoint)));
        }
        FT_GlyphSlot glyph = face.glyph();
        if (glyph == null) {
            throw new NullPointerException(String.format(Locale.ROOT, "Glyph U+%06X not initialized", Integer.valueOf(codepoint)));
        }
        float scaledAdvance = FreeTypeUtil.x(glyph.advance());
        FT_Bitmap bitmap = glyph.bitmap();
        int left = glyph.bitmap_left();
        int top = glyph.bitmap_top();
        int width = bitmap.width();
        int height = bitmap.rows();
        if (width <= 0 || height <= 0) {
            return new EmptyGlyph(scaledAdvance / this.oversample);
        }
        return new Glyph(this, left, top, width, height, scaledAdvance, index);
    }

    private FT_Face validateFontOpen() {
        if (this.fontMemory == null || this.face == null) {
            throw new IllegalStateException("Provider already closed");
        }
        return this.face;
    }

    @Override // com.mojang.blaze3d.font.GlyphProvider, java.lang.AutoCloseable
    public void close() {
        if (this.face != null) {
            synchronized (FreeTypeUtil.LIBRARY_LOCK) {
                FreeTypeUtil.checkError(FreeType.FT_Done_Face(this.face), "Deleting face");
            }
            this.face = null;
        }
        MemoryUtil.memFree(this.fontMemory);
        this.fontMemory = null;
    }

    @Override // com.mojang.blaze3d.font.GlyphProvider
    public IntSet getSupportedGlyphs() {
        return this.glyphs.keySet();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/font/TrueTypeGlyphProvider$GlyphEntry.class */
    public static class GlyphEntry {
        private final int index;
        private volatile UnbakedGlyph glyph;

        private GlyphEntry(final int index) {
            this.index = index;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/blaze3d/font/TrueTypeGlyphProvider$Glyph.class */
    public class Glyph implements UnbakedGlyph {
        private final int width;
        private final int height;
        private final float bearingX;
        private final float bearingY;
        private final GlyphInfo info;
        private final int index;
        final /* synthetic */ TrueTypeGlyphProvider this$0;

        private Glyph(final TrueTypeGlyphProvider this$0, final float left, final float top, final int width, final int height, final float advance, final int index) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.width = width;
            this.height = height;
            this.info = GlyphInfo.simple(advance / this$0.oversample);
            this.bearingX = left / this$0.oversample;
            this.bearingY = top / this$0.oversample;
            this.index = index;
        }

        @Override // com.mojang.blaze3d.font.UnbakedGlyph
        public GlyphInfo info() {
            return this.info;
        }

        @Override // com.mojang.blaze3d.font.UnbakedGlyph
        public BakedGlyph bake(final UnbakedGlyph.Stitcher stitcher) {
            return stitcher.stitch(this.info, new GlyphBitmap(this) { // from class: com.mojang.blaze3d.font.TrueTypeGlyphProvider.Glyph.1
                final /* synthetic */ Glyph this$1;

                {
                    Objects.requireNonNull(this);
                    this.this$1 = this;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public int getPixelWidth() {
                    return this.this$1.width;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public int getPixelHeight() {
                    return this.this$1.height;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public float getOversample() {
                    return this.this$1.this$0.oversample;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public float getBearingLeft() {
                    return this.this$1.bearingX;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public float getBearingTop() {
                    return this.this$1.bearingY;
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public void upload(final int x, final int y, final GpuTexture texture) {
                    FT_Face face = this.this$1.this$0.validateFontOpen();
                    NativeImage image = new NativeImage(NativeImage.Format.LUMINANCE, this.this$1.width, this.this$1.height, false);
                    try {
                        if (image.copyFromFont(face, this.this$1.index)) {
                            image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture, 0, 0, x, y);
                        }
                        image.close();
                    } catch (Throwable th) {
                        try {
                            image.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }

                @Override // com.mojang.blaze3d.font.GlyphBitmap
                public boolean isColored() {
                    return false;
                }
            });
        }
    }
}
