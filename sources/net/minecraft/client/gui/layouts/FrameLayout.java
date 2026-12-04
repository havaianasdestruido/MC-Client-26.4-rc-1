package net.minecraft.client.gui.layouts;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.layouts.AbstractLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/FrameLayout.class */
public class FrameLayout extends AbstractLayout {
    private final List<ChildContainer> children;
    private int minWidth;
    private int minHeight;
    private final LayoutSettings defaultChildLayoutSettings;

    public FrameLayout() {
        this(0, 0, 0, 0);
    }

    public FrameLayout(final int minWidth, final int minHeight) {
        this(0, 0, minWidth, minHeight);
    }

    public FrameLayout(final int x, final int y, final int minWidth, final int minHeight) {
        super(x, y, minWidth, minHeight);
        this.children = new ArrayList();
        this.defaultChildLayoutSettings = LayoutSettings.defaults().align(0.5f, 0.5f);
        setMinDimensions(minWidth, minHeight);
    }

    public FrameLayout setMinDimensions(final int minWidth, final int minHeight) {
        return setMinWidth(minWidth).setMinHeight(minHeight);
    }

    public FrameLayout setMinHeight(final int minHeight) {
        this.minHeight = minHeight;
        return this;
    }

    public FrameLayout setMinWidth(final int minWidth) {
        this.minWidth = minWidth;
        return this;
    }

    public LayoutSettings newChildLayoutSettings() {
        return this.defaultChildLayoutSettings.copy();
    }

    public LayoutSettings defaultChildLayoutSetting() {
        return this.defaultChildLayoutSettings;
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void arrangeElements() {
        super.arrangeElements();
        int resultWidth = this.minWidth;
        int resultHeight = this.minHeight;
        for (ChildContainer child : this.children) {
            resultWidth = Math.max(resultWidth, child.getWidth());
            resultHeight = Math.max(resultHeight, child.getHeight());
        }
        for (ChildContainer child2 : this.children) {
            child2.setX(getX(), resultWidth);
            child2.setY(getY(), resultHeight);
        }
        this.width = resultWidth;
        this.height = resultHeight;
    }

    public <T extends LayoutElement> T addChild(final T child) {
        return (T) addChild((FrameLayout) child, newChildLayoutSettings());
    }

    public <T extends LayoutElement> T addChild(final T child, final LayoutSettings childLayoutSettings) {
        this.children.add(new ChildContainer(child, childLayoutSettings));
        return child;
    }

    public <T extends LayoutElement> T addChild(final T child, final Consumer<LayoutSettings> layoutSettingsAdjustments) {
        return (T) addChild((FrameLayout) child, (LayoutSettings) Util.make(newChildLayoutSettings(), layoutSettingsAdjustments));
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        this.children.forEach(wrapper -> {
            layoutElementVisitor.accept(wrapper.child);
        });
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void removeChildren() {
        this.children.clear();
    }

    public static void centerInRectangle(final LayoutElement widget, final int x, final int y, final int width, final int height) {
        alignInRectangle(widget, x, y, width, height, 0.5f, 0.5f);
    }

    public static void centerInRectangle(final LayoutElement widget, final ScreenRectangle rectangle) {
        centerInRectangle(widget, rectangle.position().x(), rectangle.position().y(), rectangle.width(), rectangle.height());
    }

    public static void alignInRectangle(final LayoutElement widget, final ScreenRectangle rectangle, final float alignX, final float alignY) {
        alignInRectangle(widget, rectangle.left(), rectangle.top(), rectangle.width(), rectangle.height(), alignX, alignY);
    }

    public static void alignInRectangle(final LayoutElement widget, final int x, final int y, final int width, final int height, final float alignX, final float alignY) {
        int width2 = widget.getWidth();
        Objects.requireNonNull(widget);
        alignInDimension(x, width, width2, (v1) -> {
            r3.setX(v1);
        }, alignX);
        int height2 = widget.getHeight();
        Objects.requireNonNull(widget);
        alignInDimension(y, height, height2, (v1) -> {
            r3.setY(v1);
        }, alignY);
    }

    public static void alignInDimension(final int pos, final int length, final int widgetLength, final Consumer<Integer> setWidgetPos, final float align) {
        int offset = (int) Mth.lerp(align, 0.0f, length - widgetLength);
        setWidgetPos.accept(Integer.valueOf(pos + offset));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/layouts/FrameLayout$ChildContainer.class */
    public static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
        protected ChildContainer(final LayoutElement child, final LayoutSettings layoutSettings) {
            super(child, layoutSettings);
        }
    }
}
