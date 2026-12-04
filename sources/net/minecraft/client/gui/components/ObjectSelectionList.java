package net.minecraft.client.gui.components;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ObjectSelectionList.class */
public abstract class ObjectSelectionList<E extends Entry<E>> extends AbstractSelectionList<E> {
    private static final Component USAGE_NARRATION = Component.translatable("narration.selection.usage");

    public ObjectSelectionList(final Minecraft minecraft, final int width, final int height, final int y, final int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        if (getItemCount() == 0) {
            return null;
        }
        if (isFocused() && (navigationEvent instanceof FocusNavigationEvent.ArrowNavigation)) {
            FocusNavigationEvent.ArrowNavigation arrowNavigation = (FocusNavigationEvent.ArrowNavigation) navigationEvent;
            Entry entry = (Entry) nextEntry(arrowNavigation.direction());
            if (entry != null) {
                return ComponentPath.path(this, ComponentPath.leaf(entry));
            }
            setFocused((GuiEventListener) null);
            setSelected(null);
            return null;
        } else if (!isFocused()) {
            Entry entry2 = (Entry) getSelected();
            if (entry2 == null) {
                entry2 = (Entry) nextEntry(navigationEvent.getVerticalDirectionForInitialFocus());
            }
            if (entry2 == null) {
                return null;
            }
            return ComponentPath.path(this, ComponentPath.leaf(entry2));
        } else {
            return null;
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        Entry entry = (Entry) getNarratedChild(output.narrationTrigger(), (Entry) getHovered(), (Entry) getSelected());
        if (entry != null) {
            GroupNarration.LIST.narratePosition(output.nest(), children(), entry);
            entry.updateNarration(output);
        }
        if (isFocused()) {
            output.add(NarratedElementType.USAGE, USAGE_NARRATION);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ObjectSelectionList$Entry.class */
    public static abstract class Entry<E extends Entry<E>> extends AbstractSelectionList.Entry<E> implements NarrationSupplier {
        public abstract Component getNarration();

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement, net.minecraft.client.gui.components.events.GuiEventListener
        public /* bridge */ /* synthetic */ ScreenRectangle getRectangle() {
            return super.getRectangle();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ void visitWidgets(final Consumer widgetVisitor) {
            super.visitWidgets(widgetVisitor);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ int getHeight() {
            return super.getHeight();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ int getWidth() {
            return super.getWidth();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ int getY() {
            return super.getY();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ int getX() {
            return super.getX();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentRight() {
            return super.getContentRight();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentXMiddle() {
            return super.getContentXMiddle();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentWidth() {
            return super.getContentWidth();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentBottom() {
            return super.getContentBottom();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentYMiddle() {
            return super.getContentYMiddle();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentHeight() {
            return super.getContentHeight();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentY() {
            return super.getContentY();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ int getContentX() {
            return super.getContentX();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ void setHeight(final int height) {
            super.setHeight(height);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public /* bridge */ /* synthetic */ void setWidth(final int width) {
            super.setWidth(width);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ void setY(final int y) {
            super.setY(y);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.layouts.LayoutElement
        public /* bridge */ /* synthetic */ void setX(final int x) {
            super.setX(x);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public /* bridge */ /* synthetic */ boolean isMouseOver(final double mx, final double my) {
            return super.isMouseOver(mx, my);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public /* bridge */ /* synthetic */ boolean isFocused() {
            return super.isFocused();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public /* bridge */ /* synthetic */ void setFocused(final boolean focused) {
            super.setFocused(focused);
        }

        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            return event.isLeftMouse();
        }

        @Override // net.minecraft.client.gui.narration.NarrationSupplier
        public void updateNarration(final NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, getNarration());
        }
    }
}
