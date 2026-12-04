package net.minecraft.client.gui.screens.friends;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsOverlayTabButton.class */
public class FriendsOverlayTabButton extends TabButton {
    private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("friends/tab_selected"), Identifier.withDefaultNamespace("friends/tab"), Identifier.withDefaultNamespace("friends/tab_focused"), Identifier.withDefaultNamespace("friends/tab_highlighted"));
    private static final int SELECTED_OFFSET = 1;
    private static final int TEXT_MARGIN = 1;
    private static final int UNDERLINE_HEIGHT = 1;
    private static final int UNDERLINE_MARGIN_X = 4;
    private static final int UNDERLINE_MARGIN_BOTTOM = 2;

    public FriendsOverlayTabButton(final TabManager tabManager, final Tab tab, final int width, final int height, final Component label) {
        super(tabManager, tab, width, height, label);
    }

    @Override // net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, SPRITES.get(isSelected(), isHighlighted()), getX(), getY(), this.width, this.height);
        Font font = Minecraft.getInstance().font;
        int underlineColor = this.active ? -1 : CommonColors.LIGHT_GRAY;
        if (isSelected()) {
            renderFocusUnderline(graphics, font, underlineColor);
        }
        renderLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        handleCursor(graphics);
    }

    private void renderLabel(final ActiveTextCollector output) {
        int left = getX() + 1;
        int top = getY() + (isSelected() ? 0 : 1);
        int right = (getX() + getWidth()) - 1;
        int bottom = getY() + getHeight();
        output.acceptScrollingWithDefaultCenter(getMessage(), left, right, top, bottom);
    }

    private void renderFocusUnderline(final GuiGraphicsExtractor graphics, final Font font, final int color) {
        int width = Math.min(font.width(getMessage()), getWidth() - 4);
        int left = getX() + ((getWidth() - width) / 2);
        int top = (getY() + getHeight()) - 2;
        graphics.fill(left, top, left + width, top + 1, color);
    }
}
