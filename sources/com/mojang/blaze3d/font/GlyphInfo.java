package com.mojang.blaze3d.font;

/* loaded from: client (1).jar:com/mojang/blaze3d/font/GlyphInfo.class */
public interface GlyphInfo {
    float getAdvance();

    default float getAdvance(final boolean bold) {
        return getAdvance() + (bold ? getBoldOffset() : 0.0f);
    }

    default float getBoldOffset() {
        return 1.0f;
    }

    default float getShadowOffset() {
        return 1.0f;
    }

    static GlyphInfo simple(final float advance) {
        return () -> {
            return advance;
        };
    }
}
