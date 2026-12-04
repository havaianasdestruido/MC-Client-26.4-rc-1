package net.minecraft.client.gui.components.tabs;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/GridLayoutTab.class */
public class GridLayoutTab implements Tab {
    protected final GridLayout layout = new GridLayout();

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public void visitChildren(final Consumer<AbstractWidget> childrenConsumer) {
        this.layout.visitWidgets(childrenConsumer);
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public void doLayout(final ScreenRectangle screenRectangle) {
        this.layout.arrangeElements();
        FrameLayout.alignInRectangle(this.layout, screenRectangle, 0.5f, 0.16666667f);
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public Layout getLayout() {
        return this.layout;
    }
}
