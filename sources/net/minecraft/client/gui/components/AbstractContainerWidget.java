package net.minecraft.client.gui.components;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/AbstractContainerWidget.class */
public abstract class AbstractContainerWidget extends AbstractScrollArea implements ContainerEventHandler {
    private GuiEventListener focused;
    private boolean isDragging;
    private boolean allowTabNavigationInside;

    public AbstractContainerWidget(final int x, final int y, final int width, final int height, final Component message) {
        super(x, y, width, height, message, AbstractScrollArea.ScrollbarSettings.NO_SCROLL);
        this.allowTabNavigationInside = true;
    }

    public AbstractContainerWidget(final int x, final int y, final int width, final int height, final Component message, final AbstractScrollArea.ScrollbarSettings scrollbarSettings) {
        super(x, y, width, height, message, scrollbarSettings);
        this.allowTabNavigationInside = true;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public final boolean isDragging() {
        return this.isDragging;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public final void setDragging(final boolean dragging) {
        this.isDragging = dragging;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public GuiEventListener getFocused() {
        return this.focused;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final GuiEventListener focused) {
        if (this.focused == focused) {
            return;
        }
        if (this.focused != null) {
            this.focused.setFocused(false);
        }
        if (focused != null) {
            focused.setFocused(true);
        }
        this.focused = focused;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        if (!isActive()) {
            return null;
        }
        if (!this.allowTabNavigationInside && (navigationEvent instanceof FocusNavigationEvent.TabNavigation)) {
            if (isFocused()) {
                return null;
            }
            return super.nextFocusPath(new FocusNavigationEvent.TabNavigation(true));
        }
        return super.nextFocusPath(navigationEvent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void allowTabNavigationInside(final boolean allowTabNavigationInside) {
        this.allowTabNavigationInside = allowTabNavigationInside;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        boolean scrolling = updateScrolling(event);
        return super.mouseClicked(event, doubleClick) || scrolling;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        super.mouseReleased(event);
        return super.mouseReleased(event);
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        super.mouseDragged(event, dx, dy);
        return super.mouseDragged(event, dx, dy);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean isFocused() {
        return super.isFocused();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final boolean focused) {
        super.setFocused(focused);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T> T getNarratedChild(final NarrationTrigger narrationTrigger, final T hovered, final T focused) {
        if (narrationTrigger == NarrationTrigger.KEYBOARD || hovered == null) {
            return focused;
        }
        return hovered;
    }
}
