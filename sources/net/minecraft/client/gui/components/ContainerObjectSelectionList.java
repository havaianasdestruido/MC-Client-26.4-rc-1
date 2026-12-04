package net.minecraft.client.gui.components;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ContainerObjectSelectionList.class */
public abstract class ContainerObjectSelectionList<E extends Entry<E>> extends AbstractSelectionList<E> {
    public ContainerObjectSelectionList(final Minecraft minecraft, final int width, final int height, final int y, final int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        ComponentPath componentPath;
        if (getItemCount() == 0) {
            return null;
        }
        if (navigationEvent instanceof FocusNavigationEvent.ArrowNavigation) {
            FocusNavigationEvent.ArrowNavigation arrowNavigation = (FocusNavigationEvent.ArrowNavigation) navigationEvent;
            Entry entry = (Entry) getFocused();
            if (arrowNavigation.direction().getAxis() == ScreenAxis.HORIZONTAL && entry != null) {
                return ComponentPath.path(this, entry.nextFocusPath(navigationEvent));
            }
            int index = -1;
            ScreenDirection direction = arrowNavigation.direction();
            if (entry != null) {
                index = entry.children().indexOf(entry.getFocused());
            }
            if (index == -1) {
                switch (direction) {
                    case LEFT:
                        index = Integer.MAX_VALUE;
                        direction = ScreenDirection.DOWN;
                        break;
                    case RIGHT:
                        index = 0;
                        direction = ScreenDirection.DOWN;
                        break;
                    default:
                        index = 0;
                        break;
                }
            }
            Entry entry2 = entry;
            do {
                entry2 = (Entry) nextEntry(direction, e -> {
                    return !e.children().isEmpty();
                }, entry2);
                if (entry2 == null) {
                    return null;
                }
                componentPath = entry2.focusPathAtIndex(arrowNavigation, index);
            } while (componentPath == null);
            return ComponentPath.path(this, componentPath);
        }
        return super.nextFocusPath(navigationEvent);
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList, net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final GuiEventListener focused) {
        if (getFocused() == focused) {
            return;
        }
        super.setFocused(focused);
        if (focused == null) {
            setSelected(null);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractSelectionList
    protected boolean entriesCanBeSelected() {
        return false;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void updateWidgetNarration(final NarrationElementOutput output) {
        Entry entry = (Entry) getNarratedChild(output.narrationTrigger(), (Entry) getHovered(), (Entry) getFocused());
        if (entry != null) {
            entry.updateNarration(output.nest());
            GroupNarration.LIST.narratePosition(output, children(), entry);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ContainerObjectSelectionList$Entry.class */
    public static abstract class Entry<E extends Entry<E>> extends AbstractSelectionList.Entry<E> implements ContainerEventHandler {
        private GuiEventListener focused;
        private NarratableEntry lastNarratable;
        private boolean dragging;

        public abstract List<? extends NarratableEntry> narratables();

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

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public boolean isDragging() {
            return this.dragging;
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public void setDragging(final boolean dragging) {
            this.dragging = dragging;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            return super.mouseClicked(event, doubleClick);
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public void setFocused(final GuiEventListener focused) {
            if (this.focused != null) {
                this.focused.setFocused(false);
            }
            if (focused != null) {
                focused.setFocused(true);
            }
            this.focused = focused;
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public GuiEventListener getFocused() {
            return this.focused;
        }

        public ComponentPath focusPathAtIndex(final FocusNavigationEvent navigationEvent, final int currentIndex) {
            if (children().isEmpty()) {
                return null;
            }
            ComponentPath componentPath = children().get(Math.min(currentIndex, children().size() - 1)).nextFocusPath(navigationEvent);
            return ComponentPath.path(this, componentPath);
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
            int i;
            if (navigationEvent instanceof FocusNavigationEvent.ArrowNavigation) {
                FocusNavigationEvent.ArrowNavigation arrowNavigation = (FocusNavigationEvent.ArrowNavigation) navigationEvent;
                switch (arrowNavigation.direction()) {
                    case LEFT:
                        i = -1;
                        break;
                    case RIGHT:
                        i = 1;
                        break;
                    case UP:
                    case DOWN:
                        i = 0;
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                int delta = i;
                if (delta == 0) {
                    return null;
                }
                int index = Math.clamp(delta + children().indexOf(getFocused()), 0, children().size() - 1);
                int i2 = index;
                while (true) {
                    int i3 = i2;
                    if (i3 >= 0 && i3 < children().size()) {
                        GuiEventListener child = children().get(i3);
                        ComponentPath componentPath = child.nextFocusPath(navigationEvent);
                        if (componentPath == null) {
                            i2 = i3 + delta;
                        } else {
                            return ComponentPath.path(this, componentPath);
                        }
                    }
                }
            }
            return super.nextFocusPath(navigationEvent);
        }

        void updateNarration(final NarrationElementOutput output) {
            List<? extends NarratableEntry> narratables = narratables();
            Screen.NarratableSearchResult result = Screen.findNarratableWidget(narratables, this.lastNarratable, output.narrationTrigger());
            if (result != null) {
                if (result.priority().isTerminal()) {
                    this.lastNarratable = result.entry();
                }
                if (narratables.size() > 1) {
                    output.add(NarratedElementType.POSITION, Component.translatable("narrator.position.object_list", Integer.valueOf(result.index() + 1), Integer.valueOf(narratables.size())));
                }
                result.entry().updateNarration(output.nest());
            }
        }
    }
}
