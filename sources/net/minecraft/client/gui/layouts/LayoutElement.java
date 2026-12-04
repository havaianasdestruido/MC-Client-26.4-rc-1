package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/LayoutElement.class */
public interface LayoutElement {
    void setX(int x);

    void setY(int y);

    int getX();

    int getY();

    int getWidth();

    int getHeight();

    void visitWidgets(final Consumer<AbstractWidget> widgetVisitor);

    default ScreenRectangle getRectangle() {
        return new ScreenRectangle(getX(), getY(), getWidth(), getHeight());
    }

    default void setPosition(final int x, final int y) {
        setX(x);
        setY(y);
    }
}
