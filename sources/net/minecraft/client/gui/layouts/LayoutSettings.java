package net.minecraft.client.gui.layouts;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/LayoutSettings.class */
public interface LayoutSettings {
    LayoutSettings padding(int padding);

    LayoutSettings padding(int horizontal, int vertical);

    LayoutSettings padding(int left, int top, int right, int bottom);

    LayoutSettings paddingLeft(int padding);

    LayoutSettings paddingTop(int padding);

    LayoutSettings paddingRight(int padding);

    LayoutSettings paddingBottom(int padding);

    LayoutSettings paddingHorizontal(int padding);

    LayoutSettings paddingVertical(int padding);

    LayoutSettings align(float xAlignment, float yAlignment);

    LayoutSettings alignHorizontally(float xAlignment);

    LayoutSettings alignVertically(float yAlignment);

    LayoutSettings copy();

    LayoutSettingsImpl getExposed();

    default LayoutSettings alignHorizontallyLeft() {
        return alignHorizontally(0.0f);
    }

    default LayoutSettings alignHorizontallyCenter() {
        return alignHorizontally(0.5f);
    }

    default LayoutSettings alignHorizontallyRight() {
        return alignHorizontally(1.0f);
    }

    default LayoutSettings alignVerticallyTop() {
        return alignVertically(0.0f);
    }

    default LayoutSettings alignVerticallyMiddle() {
        return alignVertically(0.5f);
    }

    default LayoutSettings alignVerticallyBottom() {
        return alignVertically(1.0f);
    }

    static LayoutSettings defaults() {
        return new LayoutSettingsImpl();
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/LayoutSettings$LayoutSettingsImpl.class */
    public static class LayoutSettingsImpl implements LayoutSettings {
        public int paddingLeft;
        public int paddingTop;
        public int paddingRight;
        public int paddingBottom;
        public float xAlignment;
        public float yAlignment;

        public LayoutSettingsImpl() {
        }

        public LayoutSettingsImpl(final LayoutSettingsImpl copy) {
            this.paddingLeft = copy.paddingLeft;
            this.paddingTop = copy.paddingTop;
            this.paddingRight = copy.paddingRight;
            this.paddingBottom = copy.paddingBottom;
            this.xAlignment = copy.xAlignment;
            this.yAlignment = copy.yAlignment;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl padding(final int padding) {
            return padding(padding, padding);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl padding(final int horizontal, final int vertical) {
            return paddingHorizontal(horizontal).paddingVertical(vertical);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl padding(final int left, final int top, final int right, final int bottom) {
            return paddingLeft(left).paddingRight(right).paddingTop(top).paddingBottom(bottom);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingLeft(final int padding) {
            this.paddingLeft = padding;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingTop(final int padding) {
            this.paddingTop = padding;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingRight(final int padding) {
            this.paddingRight = padding;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingBottom(final int padding) {
            this.paddingBottom = padding;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingHorizontal(final int padding) {
            return paddingLeft(padding).paddingRight(padding);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl paddingVertical(final int padding) {
            return paddingTop(padding).paddingBottom(padding);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl align(final float xAlignment, final float yAlignment) {
            this.xAlignment = xAlignment;
            this.yAlignment = yAlignment;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl alignHorizontally(final float xAlignment) {
            this.xAlignment = xAlignment;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl alignVertically(final float yAlignment) {
            this.yAlignment = yAlignment;
            return this;
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl copy() {
            return new LayoutSettingsImpl(this);
        }

        @Override // net.minecraft.client.gui.layouts.LayoutSettings
        public LayoutSettingsImpl getExposed() {
            return this;
        }
    }
}
