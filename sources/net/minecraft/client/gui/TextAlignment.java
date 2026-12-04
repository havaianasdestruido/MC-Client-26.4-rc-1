package net.minecraft.client.gui;

import net.minecraft.util.FormattedCharSequence;

/* loaded from: client (1).jar:net/minecraft/client/gui/TextAlignment.class */
public enum TextAlignment {
    LEFT { // from class: net.minecraft.client.gui.TextAlignment.1
        @Override // net.minecraft.client.gui.TextAlignment
        public int calculateLeft(final int anchor, final int width) {
            return anchor;
        }

        @Override // net.minecraft.client.gui.TextAlignment
        public int calculateLeft(final int anchor, final Font font, final FormattedCharSequence text) {
            return anchor;
        }
    },
    CENTER { // from class: net.minecraft.client.gui.TextAlignment.2
        @Override // net.minecraft.client.gui.TextAlignment
        public int calculateLeft(final int anchor, final int width) {
            return anchor - (width / 2);
        }
    },
    RIGHT { // from class: net.minecraft.client.gui.TextAlignment.3
        @Override // net.minecraft.client.gui.TextAlignment
        public int calculateLeft(final int anchor, final int width) {
            return anchor - width;
        }
    };

    public abstract int calculateLeft(int anchor, int width);

    public int calculateLeft(final int anchor, final Font font, final FormattedCharSequence text) {
        return calculateLeft(anchor, font.width(text));
    }
}
