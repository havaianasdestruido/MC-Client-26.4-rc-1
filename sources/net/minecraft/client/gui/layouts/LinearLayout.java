package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/LinearLayout.class */
public class LinearLayout implements Layout {
    private final GridLayout wrapped;
    private final Orientation orientation;
    private int nextChildIndex;

    private LinearLayout(final Orientation orientation) {
        this(0, 0, orientation);
    }

    public LinearLayout(final int x, final int y, final Orientation orientation) {
        this.nextChildIndex = 0;
        this.wrapped = new GridLayout(x, y);
        this.orientation = orientation;
    }

    public LinearLayout spacing(final int spacing) {
        this.orientation.setSpacing(this.wrapped, spacing);
        return this;
    }

    public LayoutSettings newCellSettings() {
        return this.wrapped.newCellSettings();
    }

    public LayoutSettings defaultCellSetting() {
        return this.wrapped.defaultCellSetting();
    }

    public <T extends LayoutElement> T addChild(final T child, final LayoutSettings cellSettings) {
        Orientation orientation = this.orientation;
        GridLayout gridLayout = this.wrapped;
        int i = this.nextChildIndex;
        this.nextChildIndex = i + 1;
        return (T) orientation.addChild(gridLayout, child, i, cellSettings);
    }

    public <T extends LayoutElement> T addChild(final T child) {
        return (T) addChild((LinearLayout) child, newCellSettings());
    }

    public <T extends LayoutElement> T addChild(final T child, final Consumer<LayoutSettings> layoutSettingsAdjustments) {
        Orientation orientation = this.orientation;
        GridLayout gridLayout = this.wrapped;
        int i = this.nextChildIndex;
        this.nextChildIndex = i + 1;
        return (T) orientation.addChild(gridLayout, child, i, (LayoutSettings) Util.make(newCellSettings(), layoutSettingsAdjustments));
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        this.wrapped.visitChildren(layoutElementVisitor);
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void removeChildren() {
        this.wrapped.removeChildren();
        this.nextChildIndex = 0;
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void arrangeElements() {
        this.wrapped.arrangeElements();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return this.wrapped.getWidth();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getHeight() {
        return this.wrapped.getHeight();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        this.wrapped.setX(x);
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        this.wrapped.setY(y);
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getX() {
        return this.wrapped.getX();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getY() {
        return this.wrapped.getY();
    }

    public static LinearLayout vertical() {
        return new LinearLayout(Orientation.VERTICAL);
    }

    public static LinearLayout horizontal() {
        return new LinearLayout(Orientation.HORIZONTAL);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/LinearLayout$Orientation.class */
    public enum Orientation {
        HORIZONTAL,
        VERTICAL;

        private void setSpacing(final GridLayout gridLayout, final int spacing) {
            switch (ordinal()) {
                case 0:
                    gridLayout.columnSpacing(spacing);
                    return;
                case 1:
                    gridLayout.rowSpacing(spacing);
                    return;
                default:
                    return;
            }
        }

        public <T extends LayoutElement> T addChild(final GridLayout gridLayout, final T child, final int index, final LayoutSettings cellSettings) {
            switch (ordinal()) {
                case 0:
                    return (T) gridLayout.addChild((GridLayout) child, 0, index, cellSettings);
                case 1:
                    return (T) gridLayout.addChild((GridLayout) child, index, 0, cellSettings);
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }
}
