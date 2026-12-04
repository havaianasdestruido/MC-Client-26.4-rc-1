package net.minecraft.client.gui.screens.advancements;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/advancements/AdvancementsScreen.class */
public class AdvancementsScreen extends Screen implements ClientAdvancements.Listener {
    public static final int WINDOW_WIDTH = 252;
    public static final int WINDOW_HEIGHT = 140;
    private static final int WINDOW_INSIDE_X = 9;
    private static final int WINDOW_INSIDE_Y = 18;
    public static final int WINDOW_INSIDE_WIDTH = 234;
    public static final int WINDOW_INSIDE_HEIGHT = 113;
    private static final int WINDOW_TITLE_X = 8;
    private static final int WINDOW_TITLE_Y = 6;
    private static final int BACKGROUND_TEXTURE_WIDTH = 256;
    private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
    public static final int BACKGROUND_TILE_WIDTH = 16;
    public static final int BACKGROUND_TILE_HEIGHT = 16;
    public static final int BACKGROUND_TILE_COUNT_X = 14;
    public static final int BACKGROUND_TILE_COUNT_Y = 7;
    private static final double SCROLL_SPEED = 16.0d;
    private final HeaderAndFooterLayout layout;
    private final Screen lastScreen;
    private int leftPos;
    private int topPos;
    private final ClientAdvancements advancements;
    private final Map<AdvancementHolder, AdvancementTab> tabs;
    private AdvancementTab selectedTab;
    private boolean isScrolling;
    private static final Identifier WINDOW_LOCATION = Identifier.withDefaultNamespace("textures/gui/advancements/window.png");
    private static final Component VERY_SAD_LABEL = Component.translatable("advancements.sad_label");
    private static final Component NO_ADVANCEMENTS_LABEL = Component.translatable("advancements.empty");
    private static final Component TITLE = Component.translatable("gui.advancements");

    public AdvancementsScreen(final ClientAdvancements advancements) {
        this(advancements, null);
    }

    public AdvancementsScreen(final ClientAdvancements advancements, final Screen lastScreen) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.tabs = new LinkedHashMap();
        this.advancements = advancements;
        this.lastScreen = lastScreen;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v12, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        this.tabs.clear();
        this.selectedTab = null;
        this.advancements.setListener(this);
        if (this.selectedTab == null && !this.tabs.isEmpty()) {
            AdvancementTab firstTab = this.tabs.values().iterator().next();
            this.advancements.setSelectedTab(firstTab.getRootAdvancement(), true);
        } else {
            this.advancements.setSelectedTab(this.selectedTab == null ? null : this.selectedTab.getRootAdvancement(), true);
        }
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(200).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.leftPos = (this.width - WINDOW_WIDTH) / 2;
        this.topPos = (this.height - 140) / 2;
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.advancements.setListener(null);
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection != null) {
            connection.send(ServerboundSeenAdvancementsPacket.closedScreen());
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        if (this.selectedTab != null) {
            int mouseX = (int) this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
            int mouseY = (int) this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
            this.selectedTab.tick((mouseX - this.leftPos) - 9, (mouseY - this.topPos) - 18);
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (event.isLeftMouse()) {
            int xo = (this.width - WINDOW_WIDTH) / 2;
            int yo = (this.height - 140) / 2;
            Iterator<AdvancementTab> it = this.tabs.values().iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                AdvancementTab tab = it.next();
                if (tab.isMouseOver(xo, yo, event.x(), event.y())) {
                    this.advancements.setSelectedTab(tab.getRootAdvancement(), true);
                    break;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.minecraft.options.keyAdvancements.matches(event)) {
            if (this.lastScreen != null) {
                this.minecraft.gui.setScreen(this.lastScreen);
                return true;
            }
            this.minecraft.mouseHandler.grabMouse();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.nextStratum();
        extractInside(graphics);
        graphics.nextStratum();
        extractWindow(graphics);
        if (this.isScrolling && this.selectedTab != null) {
            if (this.selectedTab.canScrollHorizontally() && this.selectedTab.canScrollVertically()) {
                graphics.requestCursor(CursorTypes.RESIZE_ALL);
            } else if (this.selectedTab.canScrollHorizontally()) {
                graphics.requestCursor(CursorTypes.RESIZE_EW);
            } else if (this.selectedTab.canScrollVertically()) {
                graphics.requestCursor(CursorTypes.RESIZE_NS);
            }
        }
        extractTooltips(graphics);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
        if (!event.isLeftMouse()) {
            this.isScrolling = false;
            return false;
        } else if (!this.isScrolling) {
            this.isScrolling = true;
            return true;
        } else if (this.selectedTab != null) {
            this.selectedTab.scroll(dx, dy);
            return true;
        } else {
            return true;
        }
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler
    public boolean mouseReleased(final MouseButtonEvent event) {
        this.isScrolling = false;
        return super.mouseReleased(event);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        if (this.selectedTab != null) {
            this.selectedTab.scroll((-scrollX) * 16.0d, scrollY * 16.0d);
            return true;
        }
        return false;
    }

    private void extractInside(final GuiGraphicsExtractor graphics) {
        AdvancementTab tab = this.selectedTab;
        if (tab == null) {
            graphics.fill(this.leftPos + 9, this.topPos + 18, this.leftPos + 9 + WINDOW_INSIDE_WIDTH, this.topPos + 18 + 113, -16777216);
            int midX = this.leftPos + 9 + InputConstants.KEYCODE_U;
            Font font = this.font;
            Component component = NO_ADVANCEMENTS_LABEL;
            Objects.requireNonNull(this.font);
            graphics.centeredText(font, component, midX, ((this.topPos + 18) + 56) - (9 / 2), -1);
            Font font2 = this.font;
            Component component2 = VERY_SAD_LABEL;
            Objects.requireNonNull(this.font);
            graphics.centeredText(font2, component2, midX, ((this.topPos + 18) + 113) - 9, -1);
            return;
        }
        tab.extractContents(graphics, this.leftPos + 9, this.topPos + 18);
    }

    public void extractWindow(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, WINDOW_LOCATION, this.leftPos, this.topPos, 0.0f, 0.0f, WINDOW_WIDTH, 140, 256, 256);
        if (this.tabs.size() > 1) {
            Iterator<AdvancementTab> it = this.tabs.values().iterator();
            while (it.hasNext()) {
                AdvancementTab tab = it.next();
                tab.extractTab(graphics, this.leftPos, this.topPos, tab == this.selectedTab);
            }
            for (AdvancementTab tab2 : this.tabs.values()) {
                tab2.extractIcon(graphics, this.leftPos, this.topPos);
            }
        }
        graphics.text(this.font, this.selectedTab != null ? this.selectedTab.getTitle() : TITLE, this.leftPos + 8, this.topPos + 6, CommonColors.DARK_GRAY, false);
    }

    private void extractTooltips(final GuiGraphicsExtractor graphics) {
        if (this.selectedTab != null) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.leftPos + 9, this.topPos + 18);
            graphics.nextStratum();
            this.selectedTab.extractTooltips(graphics, this.leftPos, this.topPos);
            graphics.pose().popMatrix();
        }
        if (this.tabs.size() > 1) {
            for (AdvancementTab tab : this.tabs.values()) {
                if (tab.isMouseOver(this.leftPos, this.topPos, graphics.mouseX(), graphics.mouseY())) {
                    graphics.setTooltipForNextFrame(this.font, tab.getTitle(), graphics.mouseX(), graphics.mouseY());
                }
            }
        }
    }

    @Override // net.minecraft.client.multiplayer.ClientAdvancements.Listener
    public void onAdvancementsUpdated() {
        AdvancementTab newTab;
        Map<AdvancementHolder, AdvancementTab> oldTabs = Map.copyOf(this.tabs);
        this.tabs.clear();
        AdvancementTree tree = this.advancements.tree();
        for (AdvancementNode root : tree.roots()) {
            AdvancementHolder rootHolder = root.holder();
            if (!this.tabs.containsKey(rootHolder) && (newTab = AdvancementTab.create(this.minecraft, this, this.tabs.size(), root)) != null) {
                AdvancementTab oldTab = oldTabs.get(rootHolder);
                if (oldTab != null) {
                    newTab.copyPosition(oldTab);
                }
                this.tabs.put(rootHolder, newTab);
            }
        }
        for (AdvancementNode task : tree.tasks()) {
            AdvancementTab tab = getTab(task);
            if (tab != null) {
                tab.addAdvancement(task);
            }
        }
        for (AdvancementTab tab2 : this.tabs.values()) {
            tab2.centerIfNeeded();
        }
        this.advancements.progress().forEach(holder, progress -> {
            AdvancementWidget widget;
            AdvancementNode node = tree.get(holder);
            if (node != null && (widget = getAdvancementWidget(node)) != null) {
                widget.setProgress(progress);
            }
        });
        if (this.selectedTab != null) {
            this.selectedTab = this.tabs.get(this.selectedTab.getRootAdvancement());
        }
        if (this.selectedTab == null && !this.tabs.isEmpty()) {
            this.selectedTab = this.tabs.values().iterator().next();
            this.advancements.setSelectedTab(this.selectedTab.getRootAdvancement(), true);
        }
    }

    @Override // net.minecraft.client.multiplayer.ClientAdvancements.Listener
    public void onSelectedTabChanged(final AdvancementHolder selectedTab) {
        this.selectedTab = this.tabs.get(selectedTab);
    }

    @Override // net.minecraft.client.multiplayer.ClientAdvancements.Listener
    public void onAdvancementsCleared() {
        this.tabs.clear();
        this.selectedTab = null;
    }

    public AdvancementWidget getAdvancementWidget(final AdvancementNode node) {
        AdvancementTab tab = getTab(node);
        if (tab == null) {
            return null;
        }
        return tab.getWidget(node.holder());
    }

    private AdvancementTab getTab(final AdvancementNode node) {
        AdvancementNode root = node.root();
        return this.tabs.get(root.holder());
    }
}
