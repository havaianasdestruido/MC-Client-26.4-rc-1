package net.minecraft.client.gui.screens.debug;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.debug.DebugEntryEnvironmentAttribute;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeDebugger;
import net.minecraft.world.attribute.EnvironmentAttributeLayerValues;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen.class */
public class DebugEnvironmentAttributeOptionsScreen extends Screen {
    private static final Component TITLE = Component.literal("Environment Attributes");
    private static final Component ATTRIBUTES_TAB = Component.literal("Attributes");
    private static final Component LAYERS_TAB = Component.literal("Layers");
    private static final Component SEARCH_HINT = Component.literal("Search").withStyle(EditBox.SEARCH_HINT_STYLE);
    private static final Component NONE = Component.literal("(none)");
    private static final int SPACING = 3;
    private static final int SEARCH_BOX_HEIGHT = 15;
    private static final int ITEM_HEIGHT = 15;
    private static final int LAYER_ITEM_HEIGHT = 25;
    private static final int ROW_WIDTH = 310;
    private static final int ROW_PADDING = 5;
    private static final int SCROLLBAR_MARGIN = 20;
    private final HeaderAndFooterLayout layout;
    private final TabManager tabManager;
    private final Screen parent;
    private MenuTabBar tabBar;

    public DebugEnvironmentAttributeOptionsScreen(final Screen parent) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.tabManager = new TabManager(x$0 -> {
            this.addRenderableWidget(x$0);
        }, x$02 -> {
            this.removeWidget(x$02);
        });
        this.parent = parent;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.tabBar = (MenuTabBar) addRenderableWidget(MenuTabBar.builder(this.tabManager, this.width).addTab(ATTRIBUTES_TAB, new AttributesTab(this)).addTab(LAYERS_TAB, new LayersTab(this)).build());
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        this.tabBar.selectTab(0, false);
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBlurredBackground(final GuiGraphicsExtractor graphics) {
        this.minecraft.gui.hud.extractDebugOverlay(graphics);
        super.extractBlurredBackground(graphics);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.tabBar == null) {
            return;
        }
        this.tabBar.arrangeElements(this.width);
        this.layout.setHeaderHeight(this.tabBar.getRectangle().bottom() + 3);
        this.layout.arrangeElements();
        this.tabManager.setTabArea(new ScreenRectangle(0, this.layout.getHeaderHeight(), this.width, this.layout.getContentHeight()));
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        return (this.tabBar != null && this.tabBar.keyPressed(event)) || super.keyPressed(event);
    }

    private int rowWidth() {
        return Math.min(this.width - 20, 310);
    }

    private Component clip(final String text, final int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return Component.literal(text);
        }
        return Component.literal(this.font.plainSubstrByWidth(text, maxWidth - this.font.width(CommonComponents.ELLIPSIS)) + CommonComponents.ELLIPSIS.getString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean matches(final String text, final String filter) {
        return filter.isEmpty() || text.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$AttributesTab.class */
    private class AttributesTab extends GridLayoutTab {
        private final AttributeList list;
        private final EditBox search;
        final /* synthetic */ DebugEnvironmentAttributeOptionsScreen this$0;

        private AttributesTab(final DebugEnvironmentAttributeOptionsScreen this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.list = new AttributeList(this$0);
            this.search = new EditBox(this$0.font, 310, 15, DebugEnvironmentAttributeOptionsScreen.SEARCH_HINT);
            this.search.setHint(DebugEnvironmentAttributeOptionsScreen.SEARCH_HINT);
            EditBox editBox = this.search;
            AttributeList attributeList = this.list;
            Objects.requireNonNull(attributeList);
            editBox.setResponder(this::filterEntries);
            this.layout.rowSpacing(3);
            this.layout.addChild((GridLayout) this.search, 0, 0, (v0) -> {
                v0.alignHorizontallyCenter();
            });
            this.layout.addChild(this.list, 1, 0);
        }

        @Override // net.minecraft.client.gui.components.tabs.GridLayoutTab, net.minecraft.client.gui.components.tabs.Tab
        public void doLayout(final ScreenRectangle area) {
            this.search.setWidth(this.this$0.rowWidth());
            int listTop = area.top() + 15 + 3;
            this.list.updateSizeAndPosition(area.width(), (area.height() - 15) - 3, listTop);
            super.doLayout(area);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$LayersTab.class */
    private class LayersTab extends GridLayoutTab {
        private final LayerList list;
        final /* synthetic */ DebugEnvironmentAttributeOptionsScreen this$0;

        private LayersTab(final DebugEnvironmentAttributeOptionsScreen this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.list = new LayerList(this$0);
            this.layout.addChild(this.list, 0, 0);
        }

        @Override // net.minecraft.client.gui.components.tabs.GridLayoutTab, net.minecraft.client.gui.components.tabs.Tab
        public void doLayout(final ScreenRectangle area) {
            this.list.refreshEntries();
            this.list.updateSizeAndPosition(this.this$0.width, area.height(), area.top());
            super.doLayout(area);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$AttributeList.class */
    private class AttributeList extends ObjectSelectionList<Entry> {
        final /* synthetic */ DebugEnvironmentAttributeOptionsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private AttributeList(final DebugEnvironmentAttributeOptionsScreen this$0) {
            super(this$0.minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 15);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            filterEntries(LocalTime.ROOT_LOCALE);
            EnvironmentAttribute<?> attribute = DebugEntryEnvironmentAttribute.getAttribute();
            setSelected((Entry) children().stream().filter(entry -> {
                return Objects.equals(entry.attribute, attribute);
            }).findFirst().orElse(null));
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return this.this$0.rowWidth();
        }

        private void filterEntries(final String filter) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(new Entry(this, null, DebugEnvironmentAttributeOptionsScreen.NONE));
            Stream sorted = BuiltInRegistries.ENVIRONMENT_ATTRIBUTE.listElements().map(holder -> {
                return new Entry(this, (EnvironmentAttribute) holder.value(), Component.literal(holder.key().identifier().toString()));
            }).filter(entry -> {
                return DebugEnvironmentAttributeOptionsScreen.matches(entry.name.getString(), filter);
            }).sorted(Comparator.comparing(entry2 -> {
                return entry2.name.getString();
            }));
            Objects.requireNonNull(arrayList);
            sorted.forEach((v1) -> {
                r1.add(v1);
            });
            replaceEntries(arrayList);
            refreshScrollAmount();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry entry) {
            super.setSelected((AttributeList) entry);
            if (entry != null) {
                DebugEntryEnvironmentAttribute.setAttribute(entry.attribute);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$AttributeList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final EnvironmentAttribute<?> attribute;
            private final Component name;
            final /* synthetic */ AttributeList this$1;

            private Entry(final AttributeList this$1, final EnvironmentAttribute<?> attribute, final Component name) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.attribute = attribute;
                this.name = name;
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                graphics.text(this.this$1.this$0.font, this.this$1.this$0.clip(this.name.getString(), getContentWidth() - 10), getContentX() + 5, getContentY() + 2, -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                this.this$1.setSelected(this);
                return super.mouseClicked(event, doubleClick);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$LayerList.class */
    public class LayerList extends ContainerObjectSelectionList<Entry> {
        final /* synthetic */ DebugEnvironmentAttributeOptionsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private LayerList(final DebugEnvironmentAttributeOptionsScreen this$0) {
            super(this$0.minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 25);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return this.this$0.rowWidth();
        }

        private void refreshEntries() {
            ArrayList arrayList = new ArrayList();
            EnvironmentAttribute<?> environmentAttribute = DebugEntryEnvironmentAttribute.getAttribute();
            if (this.minecraft.level != null && environmentAttribute != null) {
                EnvironmentAttributeLayerValues layerValues = EnvironmentAttributeDebugger.getValuePerLayer(this.minecraft.level, environmentAttribute, this.minecraft.gameRenderer.mainCamera().position());
                for (EnvironmentAttributeLayerValues.LayerValue layer : layerValues.layers()) {
                    if (layer.layerIndex() >= 0) {
                        arrayList.add(new Entry(this, environmentAttribute, layer));
                    }
                }
            }
            replaceEntries(arrayList);
            refreshScrollAmount();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/debug/DebugEnvironmentAttributeOptionsScreen$LayerList$Entry.class */
        public class Entry extends ContainerObjectSelectionList.Entry<Entry> {
            private final CycleButton<Boolean> toggle;

            private Entry(final LayerList this$1, final EnvironmentAttribute<?> attribute, final EnvironmentAttributeLayerValues.LayerValue layer) {
                Objects.requireNonNull(this$1);
                this.toggle = CycleButton.onOffBuilder(!layer.disabled()).create(0, 0, 310, 20, Component.literal(layer.layerIndex() + ". " + layer.kind()), abstractCycleButton, enabled -> {
                    EnvironmentAttributeDebugger.setLayerDisabled((Level) Objects.requireNonNull(this$1.minecraft.level), attribute, layer.layerIndex(), !enabled.booleanValue());
                });
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                this.toggle.setRectangle(getContentWidth(), 20, getContentX(), getContentY());
                this.toggle.extractRenderState(graphics);
            }

            @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
            public List<? extends GuiEventListener> children() {
                return List.of(this.toggle);
            }

            @Override // net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry
            public List<? extends NarratableEntry> narratables() {
                return List.of(this.toggle);
            }
        }
    }
}
