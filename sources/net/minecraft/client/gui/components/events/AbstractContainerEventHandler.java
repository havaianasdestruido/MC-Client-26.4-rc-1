package net.minecraft.client.gui.components.events;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/events/AbstractContainerEventHandler.class */
public abstract class AbstractContainerEventHandler implements ContainerEventHandler {
    private GuiEventListener focused;
    private boolean isDragging;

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
}
