package net.minecraft.client.gui.components.tabs;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/MenuTabBar.class */
public class MenuTabBar extends TabNavigationBar {
    private static final int HEIGHT = 24;
    private static final int MAX_WIDTH = 400;
    private static final int MARGIN = 14;

    public MenuTabBar(final int x, final int y, final int width, final int height, final TabManager tabManager, final Map<TabNavigationBar.Align, TabNavigationBar.TabGroup> tabGroups, final Component name) {
        super(x, y, width, height, LinearLayout.Orientation.HORIZONTAL, 0, tabManager, tabGroups, name);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/MenuTabBar$Builder.class */
    public static class Builder extends TabNavigationBar.Builder {
        private Builder(final TabManager tabManager, final int width) {
            super(tabManager, 0, 0, width, 24, LinearLayout.Orientation.HORIZONTAL);
        }

        public Builder addTab(final Component label, final Tab tab) {
            super.addTab(new MenuTabButton(this.tabManager, tab, 0, this.height, label), tab);
            return this;
        }

        @Override // net.minecraft.client.gui.components.tabs.TabNavigationBar.Builder
        public MenuTabBar build() {
            return new MenuTabBar(this.x, this.y, this.width, this.height, this.tabManager, this.groups, this.name);
        }
    }

    public static Builder builder(final TabManager tabManager, final int width) {
        return new Builder(tabManager, width);
    }

    @Override // net.minecraft.client.gui.components.tabs.TabNavigationBar, net.minecraft.client.gui.components.AbstractWidget
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, Screen.HEADER_SEPARATOR, 0, (this.layout.getY() + this.layout.getHeight()) - 2, 0.0f, 0.0f, ((TabButton) this.tabButtons.getFirst()).getX(), 2, 32, 2);
        int afterLastTab = ((TabButton) this.tabButtons.get(this.tabButtons.size() - 1)).getRight();
        graphics.blit(GuiPipeline.TEXTURED, Screen.HEADER_SEPARATOR, afterLastTab, (this.layout.getY() + this.layout.getHeight()) - 2, 0.0f, 0.0f, this.width, 2, 32, 2);
        super.extractWidgetRenderState(graphics);
    }

    @Override // net.minecraft.client.gui.components.tabs.TabNavigationBar
    public void arrangeElements(final int width) {
        this.width = width;
        int tabsWidth = Math.min(400, width) - 28;
        int tabWidth = Mth.roundToward(tabsWidth / this.tabs.size(), 2);
        UnmodifiableIterator it = this.tabButtons.iterator();
        while (it.hasNext()) {
            TabButton button = (TabButton) it.next();
            button.setWidth(tabWidth);
        }
        this.layout.arrangeElements();
        this.layout.setX(Mth.roundToward((width - tabsWidth) / 2, 2));
        this.layout.setY(0);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/components/tabs/MenuTabBar$MenuTabButton.class */
    public static class MenuTabButton extends TabButton {
        private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/tab_selected"), Identifier.withDefaultNamespace("widget/tab"), Identifier.withDefaultNamespace("widget/tab_selected_highlighted"), Identifier.withDefaultNamespace("widget/tab_highlighted"));
        private static final int SELECTED_OFFSET = 3;
        private static final int TEXT_MARGIN = 1;
        private static final int UNDERLINE_HEIGHT = 1;
        private static final int UNDERLINE_MARGIN_X = 4;
        private static final int UNDERLINE_MARGIN_BOTTOM = 2;

        public MenuTabButton(final TabManager tabManager, final Tab tab, final int width, final int height, final Component label) {
            super(tabManager, tab, width, height, label);
        }

        @Override // net.minecraft.client.gui.components.AbstractWidget
        protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SPRITES.get(isSelected(), isHighlighted()), getX(), getY(), this.width, this.height);
            Font font = Minecraft.getInstance().font;
            int underlineColor = this.active ? -1 : CommonColors.LIGHT_GRAY;
            if (isSelected()) {
                extractMenuBackground(graphics, getX() + 2, getY() + 2, getRight() - 2, getBottom());
                extractFocusUnderline(graphics, font, underlineColor);
            }
            extractLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
            handleCursor(graphics);
        }

        protected void extractMenuBackground(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1) {
            Screen.extractMenuBackgroundTexture(graphics, Screen.MENU_BACKGROUND, x0, y0, 0.0f, 0.0f, x1 - x0, y1 - y0);
        }

        private void extractLabel(final ActiveTextCollector output) {
            int left = getX() + 1;
            int top = getY() + (isSelected() ? 0 : 3);
            int right = (getX() + getWidth()) - 1;
            int bottom = getY() + getHeight();
            output.acceptScrollingWithDefaultCenter(getMessage(), left, right, top, bottom);
        }

        private void extractFocusUnderline(final GuiGraphicsExtractor graphics, final Font font, final int color) {
            int width = Math.min(font.width(getMessage()), getWidth() - 4);
            int left = getX() + ((getWidth() - width) / 2);
            int top = (getY() + getHeight()) - 2;
            graphics.fill(left, top, left + width, top + 1, color);
        }
    }
}
