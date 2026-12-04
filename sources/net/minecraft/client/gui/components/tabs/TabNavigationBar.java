package net.minecraft.client.gui.components.tabs;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/TabNavigationBar.class */
public class TabNavigationBar extends AbstractContainerWidget {
    private static final int NO_TAB = -1;
    private static final Component USAGE_NARRATION = Component.translatable("narration.tab_navigation.usage");
    private static final Component USAGE_NARRATION_MAC = Component.translatable("narration.tab_navigation.mac.usage");
    private static final GroupNarration GROUP_NARRATION = GroupNarration.list("narrator.position.tab");
    private static final GroupNarration NAMED_GROUP_NARRATION = GroupNarration.list("narrator.position.tab.index");
    protected final FrameLayout layout;
    private final TabManager tabManager;
    protected final ImmutableList<Tab> tabs;
    protected final ImmutableList<TabButton> tabButtons;

    /* JADX INFO: Access modifiers changed from: protected */
    public TabNavigationBar(final int x, final int y, final int width, final int height, final LinearLayout.Orientation orientation, final int spacing, final TabManager tabManager, final Map<Align, TabGroup> tabGroups, final Component name) {
        super(x, y, width, height, name);
        this.tabManager = tabManager;
        this.layout = new FrameLayout();
        this.layout.setPosition(x, y);
        this.layout.setMinWidth(width);
        this.layout.setMinHeight(height);
        ImmutableList.Builder<TabButton> tabButtonBuilder = ImmutableList.builder();
        ImmutableList.Builder<Tab> tabsBuilder = ImmutableList.builder();
        boolean horizontal = orientation == LinearLayout.Orientation.HORIZONTAL;
        for (Align alignment : tabGroups.keySet()) {
            TabGroup tabGroup = tabGroups.get(alignment);
            LinearLayout linearLayout = new LinearLayout(0, 0, orientation).spacing(spacing);
            LayoutSettings settings = this.layout.newChildLayoutSettings();
            this.layout.addChild((FrameLayout) linearLayout, horizontal ? settings.alignHorizontally(alignment.value) : settings.alignVertically(alignment.value));
            for (TabButton tabButton : tabGroup.tabButtons()) {
                tabButtonBuilder.add(tabButton);
                linearLayout.addChild(tabButton);
            }
            tabsBuilder.addAll(tabGroup.tabs());
        }
        this.tabButtons = tabButtonBuilder.build();
        this.tabs = tabsBuilder.build();
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.components.AbstractScrollArea
    protected int contentHeight() {
        return this.height;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/TabNavigationBar$TabGroup.class */
    public static final class TabGroup {
        private final List<TabButton> tabButtons = new ArrayList();
        private final List<Tab> tabs = new ArrayList();

        protected TabGroup() {
        }

        public void add(final TabButton button, final Tab tab) {
            this.tabButtons.add(button);
            this.tabs.add(tab);
        }

        public List<TabButton> tabButtons() {
            return Collections.unmodifiableList(this.tabButtons);
        }

        public List<Tab> tabs() {
            return Collections.unmodifiableList(this.tabs);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/TabNavigationBar$Align.class */
    public enum Align {
        LEFT_OR_TOP(0.0f),
        CENTER(0.5f),
        RIGHT_OR_BOTTOM(1.0f);
        
        private final float value;

        Align(final float value) {
            this.value = value;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/TabNavigationBar$Builder.class */
    public static class Builder {
        protected final int x;
        protected final int y;
        protected final int width;
        protected final int height;
        protected final LinearLayout.Orientation orientation;
        protected final TabManager tabManager;
        protected int spacing;
        protected final Map<Align, TabGroup> groups = new EnumMap(Align.class);
        protected Component name = CommonComponents.EMPTY;

        /* JADX INFO: Access modifiers changed from: protected */
        public Builder(final TabManager tabManager, final int x, final int y, final int width, final int height, final LinearLayout.Orientation orientation) {
            this.tabManager = tabManager;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.orientation = orientation;
        }

        public Builder spacing(final int spacing) {
            this.spacing = spacing;
            return this;
        }

        public Builder name(final Component name) {
            this.name = name;
            return this;
        }

        public Builder addTabToGroup(final Align align, final TabButton button, final Tab tab) {
            group(align).add(button, tab);
            return this;
        }

        public Builder addTab(final TabButton button, final Tab tab) {
            group(Align.LEFT_OR_TOP).add(button, tab);
            return this;
        }

        private TabGroup group(final Align align) {
            return this.groups.computeIfAbsent(align, align2 -> {
                return new TabGroup();
            });
        }

        public TabNavigationBar build() {
            return new TabNavigationBar(this.x, this.y, this.width, this.height, this.orientation, this.spacing, this.tabManager, this.groups, this.name);
        }
    }

    public static Builder builder(final TabManager tabManager, final int x, final int y, final int width, final int height) {
        return builder(tabManager, x, y, width, height, LinearLayout.Orientation.HORIZONTAL);
    }

    public static Builder builder(final TabManager tabManager, final int x, final int y, final int width, final int height, final LinearLayout.Orientation orientation) {
        return new Builder(tabManager, x, y, width, height, orientation);
    }

    public void arrangeElements(final int width) {
        this.layout.setPosition(getX(), getY());
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean isMouseOver(final double mouseX, final double mouseY) {
        AtomicBoolean mouseOver = new AtomicBoolean();
        this.layout.visitChildren(child -> {
            if (child.getRectangle().containsPoint((int) mouseX, (int) mouseY)) {
                mouseOver.set(true);
            }
        });
        return mouseOver.get();
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final boolean focused) {
        super.setFocused(focused);
        if (getFocused() != null) {
            setFocused((GuiEventListener) null);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.events.ContainerEventHandler
    public void setFocused(final GuiEventListener focused) {
        super.setFocused(focused);
        if (focused instanceof TabButton) {
            TabButton button = (TabButton) focused;
            if (button.isActive()) {
                this.tabManager.setCurrentTab(button.tab(), true);
            }
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractContainerWidget, net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.components.events.ContainerEventHandler
    public ComponentPath nextFocusPath(final FocusNavigationEvent navigationEvent) {
        TabButton button;
        if (!isFocused() && (button = currentTabButton()) != null) {
            return ComponentPath.path(this, ComponentPath.leaf(button));
        }
        if (navigationEvent instanceof FocusNavigationEvent.TabNavigation) {
            return null;
        }
        return super.nextFocusPath(navigationEvent);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public List<? extends GuiEventListener> children() {
        return this.tabButtons;
    }

    public List<Tab> getTabs() {
        return this.tabs;
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.narration.NarratableEntry
    public NarratableEntry.NarrationPriority narrationPriority(final NarrationTrigger narrationTrigger) {
        return NarratableEntry.NarrationPriority.of(isFocused(), getHoveredTabButton() != null, narrationTrigger);
    }

    @Override // net.minecraft.client.gui.narration.NarratableEntry
    public Collection<? extends NarratableEntry> getNarratables() {
        if (currentTabButton() == null && getHoveredTabButton() == null) {
            return List.of();
        }
        return super.getNarratables();
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    protected void updateWidgetNarration(final NarrationElementOutput output) {
        TabButton narrated = (TabButton) getNarratedChild(output.narrationTrigger(), getHoveredTabButton(), currentTabButton());
        if (narrated != null) {
            if (getMessage().equals(CommonComponents.EMPTY)) {
                GROUP_NARRATION.narratePosition(output.nest(), this.tabButtons, narrated);
            } else {
                Component position = NAMED_GROUP_NARRATION.createPositionNarration(this.tabButtons, narrated);
                if (position != null) {
                    output.nest().add(NarratedElementType.POSITION, Component.translatable("narrator.position.tab.named", getMessage(), position));
                }
            }
            narrated.updateNarration(output);
        }
        if (isFocused()) {
            output.add(NarratedElementType.USAGE, InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY ? USAGE_NARRATION_MAC : USAGE_NARRATION);
        }
    }

    private TabButton getHoveredTabButton() {
        UnmodifiableIterator it = this.tabButtons.iterator();
        while (it.hasNext()) {
            TabButton button = (TabButton) it.next();
            if (button.isHovered()) {
                return button;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        UnmodifiableIterator it = this.tabButtons.iterator();
        while (it.hasNext()) {
            TabButton value = (TabButton) it.next();
            value.extractRenderState(graphics);
        }
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget, net.minecraft.client.gui.layouts.LayoutElement, net.minecraft.client.gui.components.events.GuiEventListener
    public ScreenRectangle getRectangle() {
        return this.layout.getRectangle();
    }

    public void selectTab(final int index, final boolean playSound) {
        if (isFocused()) {
            setFocused((GuiEventListener) this.tabButtons.get(index));
        } else if (((TabButton) this.tabButtons.get(index)).isActive()) {
            this.tabManager.setCurrentTab((Tab) this.tabs.get(index), playSound);
        }
    }

    public void setTabActiveState(final int index, final boolean active) {
        if (index >= 0 && index < this.tabButtons.size()) {
            ((TabButton) this.tabButtons.get(index)).active = active;
        }
    }

    public void setTabTooltip(final int index, final Tooltip hint) {
        if (index >= 0 && index < this.tabButtons.size()) {
            ((TabButton) this.tabButtons.get(index)).setTooltip(hint);
        }
    }

    @Override // net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        int tabIndex;
        if (event.hasControlDownWithQuirk() && (tabIndex = getNextTabIndex(event)) != -1) {
            selectTab(Math.clamp(tabIndex, 0, this.tabs.size() - 1), true);
            return true;
        }
        return false;
    }

    private int getNextTabIndex(final KeyEvent event) {
        return getNextTabIndex(currentTabIndex(), event);
    }

    private int getNextTabIndex(final int currentTab, final KeyEvent event) {
        OptionalInt numericKeyValue = InputConstants.getKey(event).getNumericKeyValue();
        if (numericKeyValue.isPresent()) {
            return Math.floorMod(numericKeyValue.getAsInt() - 1, 10);
        }
        if (event.isCycleFocus() && currentTab != -1) {
            int nextTabIndex = event.hasShiftDown() ? currentTab - 1 : currentTab + 1;
            int index = Math.floorMod(nextTabIndex, this.tabs.size());
            if (((TabButton) this.tabButtons.get(index)).active) {
                return index;
            }
            return getNextTabIndex(index, event);
        }
        return -1;
    }

    private int currentTabIndex() {
        Tab currentTab = this.tabManager.getCurrentTab();
        int index = this.tabs.indexOf(currentTab);
        if (index != -1) {
            return index;
        }
        return -1;
    }

    public TabButton currentTabButton() {
        int index = currentTabIndex();
        if (index != -1) {
            return (TabButton) this.tabButtons.get(index);
        }
        return null;
    }
}
