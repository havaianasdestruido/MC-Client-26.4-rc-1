package net.minecraft.client.gui.components;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/ScrollableLayout.class */
public class ScrollableLayout implements Layout {
    private static final int DEFAULT_SCROLLBAR_SPACING = 4;
    private final Layout content;
    private final Container container;
    private final ReserveStrategy reserveStrategy;
    private final GroupNarration groupNarration;
    private int scrollbarSpacing;
    private int minWidth;
    private int minHeight;
    private int maxHeight;
    private float yAlignment;

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ScrollableLayout$ReserveStrategy.class */
    public enum ReserveStrategy {
        RIGHT,
        BOTH
    }

    public ScrollableLayout(final Minecraft minecraft, final Layout content, final int maxHeight) {
        this(minecraft, content, maxHeight, AbstractScrollArea.defaultSettings(10), 4, ReserveStrategy.BOTH, null);
    }

    public ScrollableLayout(final Minecraft minecraft, final Layout content, final int maxHeight, final AbstractScrollArea.ScrollbarSettings scrollbarSettings, final int scrollbarSpacing, final ReserveStrategy reserveStrategy, final GroupNarration groupNarration) {
        this.content = content;
        this.maxHeight = maxHeight;
        this.reserveStrategy = reserveStrategy;
        this.groupNarration = groupNarration;
        this.scrollbarSpacing = scrollbarSpacing;
        this.container = new Container(this, minecraft, 0, maxHeight, scrollbarSettings);
    }

    public void setScrollbarSpacing(final int scrollbarSpacing) {
        this.scrollbarSpacing = scrollbarSpacing;
    }

    public void setMinWidth(final int minWidth) {
        this.minWidth = minWidth;
        this.container.setWidth(Math.max(this.content.getWidth(), minWidth));
    }

    public void setMinHeight(final int minHeight) {
        this.minHeight = minHeight;
        this.container.setHeight(Math.max(this.content.getHeight(), minHeight));
    }

    public void setMaxHeight(final int maxHeight) {
        this.maxHeight = maxHeight;
        this.container.setHeight(Math.min(this.content.getHeight(), maxHeight));
        this.container.refreshScrollAmount();
    }

    public void alignVertically(final float yAlignment) {
        this.yAlignment = yAlignment;
    }

    public void alignVerticallyTop() {
        alignVertically(0.0f);
    }

    public void alignVerticallyMiddle() {
        alignVertically(0.5f);
    }

    public void alignVerticallyBottom() {
        alignVertically(1.0f);
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void arrangeElements() {
        int scrollbarReserve;
        this.content.arrangeElements();
        int contentWidth = this.content.getWidth();
        switch (this.reserveStrategy.ordinal()) {
            case 0:
                scrollbarReserve = this.container.scrollbarReserve();
                break;
            case 1:
                scrollbarReserve = 2 * this.container.scrollbarReserve();
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        int scrollbarReserve2 = scrollbarReserve;
        this.container.setWidth(Math.max(contentWidth, this.minWidth) + scrollbarReserve2);
        this.container.setHeight(Math.clamp(this.container.getHeight(), this.minHeight, this.maxHeight));
        this.container.refreshChildren();
        this.container.refreshScrollAmount();
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void visitChildren(final Consumer<LayoutElement> layoutElementVisitor) {
        layoutElementVisitor.accept(this.container);
    }

    @Override // net.minecraft.client.gui.layouts.Layout
    public void removeChildren() {
        this.container.children().clear();
        this.content.removeChildren();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setX(final int x) {
        this.container.setX(x);
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public void setY(final int y) {
        this.container.setY(y);
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getX() {
        return this.container.getX();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getY() {
        return this.container.getY();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getWidth() {
        return this.container.getWidth();
    }

    @Override // net.minecraft.client.gui.layouts.LayoutElement
    public int getHeight() {
        return this.container.getHeight();
    }

    public double getScrollAmount() {
        return this.container.scrollAmount();
    }

    public void setScrollAmount(final double scrollAmount) {
        this.container.setScrollAmount(scrollAmount);
    }

    public void setTabGroup(final int tabGroup) {
        this.container.setTabOrderGroup(tabGroup);
        this.container.children.forEach(child -> {
            child.setTabOrderGroup(tabGroup);
        });
    }

    public void allowTabNavigationInside(final boolean allowTabNavigationInside) {
        this.container.allowTabNavigationInside(allowTabNavigationInside);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/ScrollableLayout$Container.class */
    private class Container extends AbstractContainerWidget {
        private final Minecraft minecraft;
        private final List<AbstractWidget> children;
        final /* synthetic */ ScrollableLayout this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public Container(final ScrollableLayout this$0, final Minecraft minecraft, final int width, final int height, final AbstractScrollArea.ScrollbarSettings scrollbarSettings) {
            super(0, 0, width, height, CommonComponents.EMPTY, scrollbarSettings);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.children = new ArrayList();
            this.minecraft = minecraft;
            refreshChildren();
        }

        public void refreshChildren() {
            this.children.clear();
            Layout layout = this.this$0.content;
            List<AbstractWidget> list = this.children;
            Objects.requireNonNull(list);
            layout.visitWidgets((v1) -> {
                r1.add(v1);
            });
        }

        @Override // net.minecraft.client.gui.components.AbstractScrollArea
        protected int contentHeight() {
            return this.this$0.content.getHeight();
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            graphics.enableScissor(getX(), getY(), getX() + this.width, getY() + this.height);
            for (AbstractWidget child : this.children) {
                if (child.getBottom() >= getY() && child.getY() <= getBottom()) {
                    child.extractRenderState(graphics);
                }
            }
            graphics.disableScissor();
            extractScrollbar(graphics);
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
        public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
            return NarratableEntry.NarrationPriority.of(isFocused(), getHoveredChild() != null, narrationTrigger);
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        protected void updateWidgetNarration(final NarrationElementOutput output) {
            if (this.this$0.groupNarration == null) {
                return;
            }
            List<AbstractWidget> visibleChildren = this.children.stream().filter((v0) -> {
                return v0.isVisible();
            }).toList();
            AbstractWidget narrated = (AbstractWidget) getNarratedChild(output.narrationTrigger(), getHoveredChild(), getFocusedChild());
            if (narrated != null) {
                narrated.updateNarration(output.nest());
                this.this$0.groupNarration.narratePosition(output, visibleChildren, narrated);
            }
            if (isFocused()) {
                this.this$0.groupNarration.narrateUsage(output, visibleChildren);
            }
        }

        private AbstractWidget getHoveredChild() {
            for (AbstractWidget child : this.children) {
                if (child.isHovered()) {
                    return child;
                }
            }
            return null;
        }

        private AbstractWidget getFocusedChild() {
            GuiEventListener focused = getFocused();
            if (focused instanceof AbstractWidget) {
                AbstractWidget widget = (AbstractWidget) focused;
                return widget;
            }
            return null;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
        public ScreenRectangle getBorderForArrowNavigation(final ScreenDirection opposite) {
            GuiEventListener focused = getFocused();
            return focused != null ? focused.getBorderForArrowNavigation(opposite) : new ScreenRectangle(getX(), getY(), this.width, contentHeight()).getBorder(opposite);
        }

        @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.events.ContainerEventHandler
        public void setFocused(final GuiEventListener focused) {
            super.setFocused(focused);
            if (focused == null || !this.minecraft.getLastInputType().isKeyboard()) {
                return;
            }
            ScreenRectangle area = getRectangle();
            ScreenRectangle focusedRect = focused.getRectangle();
            int topDelta = focusedRect.top() - area.top();
            int bottomDelta = focusedRect.bottom() - area.bottom();
            double scrollRate = scrollRate();
            if (topDelta < 0) {
                setScrollAmount((scrollAmount() + topDelta) - scrollRate);
            } else if (bottomDelta > 0) {
                setScrollAmount(scrollAmount() + bottomDelta + scrollRate);
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
        public void setX(final int x) {
            super.setX(x);
            this.this$0.content.setX(x + (this.this$0.reserveStrategy == ReserveStrategy.BOTH ? scrollbarReserve() : 0));
        }

        private int verticalOffset() {
            int remainingHeight = this.height - contentHeight();
            return Math.round(this.this$0.yAlignment * remainingHeight) - ((int) scrollAmount());
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement
        public void setY(final int y) {
            super.setY(y);
            this.this$0.content.setY(y + verticalOffset());
        }

        private int scrollbarReserve() {
            return this.this$0.scrollbarSpacing + scrollbarWidth();
        }

        @Override // net.minecraft.client.gui.components.AbstractScrollArea
        public void setScrollAmount(final double scrollAmount) {
            super.setScrollAmount(scrollAmount);
            this.this$0.content.setY(getRectangle().top() + verticalOffset());
        }

        @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override // net.minecraft.client.gui.narration.NarratableEntry
        public Collection<? extends NarratableEntry> getNarratables() {
            return this.this$0.groupNarration != null ? List.of(this) : this.children;
        }
    }
}
