package net.minecraft.client.gui.components.tabs;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/LoadingTab.class */
public class LoadingTab implements Tab {
    private final Component loadingTitle;
    protected final LinearLayout layout = LinearLayout.vertical();

    public LoadingTab(final Font font, final Component loadingTitle) {
        this.loadingTitle = loadingTitle;
        LoadingDotsWidget loadingDotsWidget = new LoadingDotsWidget(font, loadingTitle);
        this.layout.defaultCellSetting().alignVerticallyMiddle().alignHorizontallyCenter();
        this.layout.addChild((LinearLayout) loadingDotsWidget, layoutSettings -> {
            layoutSettings.paddingBottom(30);
        });
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public Component getTabExtraNarration() {
        return this.loadingTitle;
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public void visitChildren(final Consumer<AbstractWidget> childrenConsumer) {
        this.layout.visitWidgets(childrenConsumer);
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public void doLayout(final ScreenRectangle screenRectangle) {
        this.layout.arrangeElements();
        FrameLayout.alignInRectangle(this.layout, screenRectangle, 0.5f, 0.5f);
    }

    @Override // net.minecraft.client.gui.components.tabs.Tab
    public Layout getLayout() {
        return this.layout;
    }
}
