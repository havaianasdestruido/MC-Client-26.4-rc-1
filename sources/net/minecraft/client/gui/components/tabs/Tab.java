package net.minecraft.client.gui.components.tabs;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/Tab.class */
public interface Tab {
    void visitChildren(final Consumer<AbstractWidget> childrenConsumer);

    void doLayout(final ScreenRectangle screenRectangle);

    Layout getLayout();

    default Component getTabExtraNarration() {
        return CommonComponents.EMPTY;
    }
}
