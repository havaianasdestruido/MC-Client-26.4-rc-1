package net.minecraft.client.gui.components;

import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/StringWidget.class */
public class StringWidget extends AbstractStringWidget {
    private static final int TEXT_MARGIN = 2;
    private int maxWidth;
    private int cachedWidth;
    private boolean cachedWidthDirty;
    private TextOverflow textOverflow;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/StringWidget$TextOverflow.class */
    public enum TextOverflow {
        CLAMPED,
        SCROLLING
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public StringWidget(final net.minecraft.network.chat.Component r9, final net.minecraft.client.gui.Font r10) {
        /*
            r8 = this;
            r0 = r8
            r1 = 0
            r2 = 0
            r3 = r10
            r4 = r9
            net.minecraft.util.FormattedCharSequence r4 = r4.getVisualOrderText()
            int r3 = r3.width(r4)
            r4 = r10
            java.lang.Object r4 = java.util.Objects.requireNonNull(r4)
            r4 = 9
            r5 = r9
            r6 = r10
            r0.<init>(r1, r2, r3, r4, r5, r6)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.StringWidget.<init>(net.minecraft.network.chat.Component, net.minecraft.client.gui.Font):void");
    }

    public StringWidget(final int width, final int height, final Component message, final Font font) {
        this(0, 0, width, height, message, font);
    }

    public StringWidget(final int x, final int y, final int width, final int height, final Component message, final Font font) {
        super(x, y, width, height, message, font);
        this.maxWidth = 0;
        this.cachedWidth = 0;
        this.cachedWidthDirty = true;
        this.textOverflow = TextOverflow.CLAMPED;
        this.active = false;
    }

    @Override // net.minecraft.client.gui.components.AbstractStringWidget, net.minecraft.client.gui.components.AbstractWidget
    public void setMessage(final Component message) {
        super.setMessage(message);
        this.cachedWidthDirty = true;
    }

    public StringWidget setMaxWidth(final int maxWidth) {
        return setMaxWidth(maxWidth, TextOverflow.CLAMPED);
    }

    public StringWidget setMaxWidth(final int maxWidth, final TextOverflow textOverflow) {
        this.maxWidth = maxWidth;
        this.textOverflow = textOverflow;
        return this;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        if (this.maxWidth > 0) {
            if (this.cachedWidthDirty) {
                this.cachedWidth = Math.min(this.maxWidth, getFont().width(getMessage().getVisualOrderText()));
                this.cachedWidthDirty = false;
            }
            return this.cachedWidth;
        }
        return super.getWidth();
    }

    @Override // net.minecraft.client.gui.components.AbstractStringWidget
    public void visitLines(final ActiveTextCollector output) {
        Component message = getMessage();
        Font font = getFont();
        int maxWidth = this.maxWidth > 0 ? this.maxWidth : getWidth();
        int textWidth = font.width(message);
        int x = getX();
        int y = getY();
        int height = getHeight();
        Objects.requireNonNull(font);
        int y2 = y + ((height - 9) / 2);
        boolean textOverflow = textWidth > maxWidth;
        if (textOverflow) {
            switch (this.textOverflow.ordinal()) {
                case 0:
                    output.accept(x, y2, ComponentRenderUtils.clipText(message, font, maxWidth));
                    return;
                case 1:
                    extractScrollingStringOverContents(output, message, 2);
                    return;
                default:
                    return;
            }
        }
        output.accept(x, y2, message.getVisualOrderText());
    }
}
