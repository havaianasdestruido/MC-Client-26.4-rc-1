package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;

/* loaded from: client (1).jar:net/minecraft/client/gui/layouts/Layout.class */
public interface Layout extends LayoutElement {
    void visitChildren(Consumer<LayoutElement> layoutElementVisitor);

    void removeChildren();

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    default void visitWidgets(final Consumer<AbstractWidget> widgetVisitor) {
        visitChildren(child -> {
            child.visitWidgets(widgetVisitor);
        });
    }

    default void arrangeElements() {
        visitChildren(child -> {
            if (child instanceof Layout) {
                Layout layout = (Layout) child;
                layout.arrangeElements();
            }
        });
    }
}
