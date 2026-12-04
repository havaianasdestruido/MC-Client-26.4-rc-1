package net.minecraft.client.gui.layouts;

import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/AbstractLayout.class */
public abstract class AbstractLayout implements Layout {
    private int x;
    private int y;
    protected int width;
    protected int height;

    public AbstractLayout(final int x, final int y, final int width, final int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        visitChildren(child -> {
            int newChildX = child.getX() + (x - getX());
            child.setX(newChildX);
        });
        this.x = x;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        visitChildren(child -> {
            int newChildY = child.getY() + (y - getY());
            child.setY(newChildY);
        });
        this.y = y;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getX() {
        return this.x;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getY() {
        return this.y;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return this.width;
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getHeight() {
        return this.height;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/AbstractLayout$AbstractChildWrapper.class */
    public static abstract class AbstractChildWrapper {
        public final LayoutElement child;
        public final LayoutSettings.LayoutSettingsImpl layoutSettings;

        /* JADX INFO: Access modifiers changed from: protected */
        public AbstractChildWrapper(final LayoutElement child, final LayoutSettings layoutSettings) {
            this.child = child;
            this.layoutSettings = layoutSettings.getExposed();
        }

        public int getHeight() {
            return this.child.getHeight() + this.layoutSettings.paddingTop + this.layoutSettings.paddingBottom;
        }

        public int getWidth() {
            return this.child.getWidth() + this.layoutSettings.paddingLeft + this.layoutSettings.paddingRight;
        }

        public void setX(final int x, final int availableSpace) {
            float leastOffset = this.layoutSettings.paddingLeft;
            float mostOffset = (availableSpace - this.child.getWidth()) - this.layoutSettings.paddingRight;
            int offset = (int) Mth.lerp(this.layoutSettings.xAlignment, leastOffset, mostOffset);
            this.child.setX(offset + x);
        }

        public void setY(final int y, final int availableSpace) {
            float leastOffset = this.layoutSettings.paddingTop;
            float mostOffset = (availableSpace - this.child.getHeight()) - this.layoutSettings.paddingBottom;
            int offset = Math.round(Mth.lerp(this.layoutSettings.yAlignment, leastOffset, mostOffset));
            this.child.setY(offset + y);
        }
    }
}
