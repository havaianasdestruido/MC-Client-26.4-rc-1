package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gui.font.GlyphStitcher;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/glyphs/SpecialGlyphs.class */
public enum SpecialGlyphs implements GlyphInfo {
    WHITE(() -> {
        return generate(5, 8, x, y -> {
            return -1;
        });
    }),
    MISSING(() -> {
        return generate(5, 8, x, y -> {
            boolean edge = x == 0 || x + 1 == 5 || y == 0 || y + 1 == 8;
            return edge ? -1 : 0;
        });
    });
    
    private final NativeImage image;

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/font/glyphs/SpecialGlyphs$PixelProvider.class */
    public interface PixelProvider {
        int getColor(int x, int y);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static NativeImage generate(final int width, final int height, final PixelProvider pixelProvider) {
        NativeImage result = new NativeImage(NativeImage.Format.RGBA, width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result.setPixel(x, y, pixelProvider.getColor(x, y));
            }
        }
        result.untrack();
        return result;
    }

    SpecialGlyphs(final Supplier image) {
        this.image = (NativeImage) image.get();
    }

    @Override // com.mojang.blaze3d.font.GlyphInfo
    public float getAdvance() {
        return this.image.getWidth() + 1;
    }

    public BakedSheetGlyph bake(final GlyphStitcher stitcher) {
        return stitcher.stitch(this, new GlyphBitmap(this) { // from class: net.minecraft.client.gui.font.glyphs.SpecialGlyphs.1
            final /* synthetic */ SpecialGlyphs this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // com.mojang.blaze3d.font.GlyphBitmap
            public int getPixelWidth() {
                return this.this$0.image.getWidth();
            }

            @Override // com.mojang.blaze3d.font.GlyphBitmap
            public int getPixelHeight() {
                return this.this$0.image.getHeight();
            }

            @Override // com.mojang.blaze3d.font.GlyphBitmap
            public float getOversample() {
                return 1.0f;
            }

            @Override // com.mojang.blaze3d.font.GlyphBitmap
            public void upload(final int x, final int y, final GpuTexture texture) {
                this.this$0.image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture, 0, 0, x, y);
            }

            @Override // com.mojang.blaze3d.font.GlyphBitmap
            public boolean isColored() {
                return true;
            }
        });
    }
}
