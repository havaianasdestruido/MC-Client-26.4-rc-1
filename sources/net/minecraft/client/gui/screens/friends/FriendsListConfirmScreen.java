package net.minecraft.client.gui.screens.friends;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.net.URI;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PrivacyConfirmLinkScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListConfirmScreen.class */
public class FriendsListConfirmScreen extends ConfirmScreen {
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("friends/background_dark");
    private static final Component USAGE_FOCUSED = Component.translatable("narration.link.usage.focused");
    private static final Component USAGE_HOVERED = Component.translatable("narration.link.usage.hovered");
    private static final int PANEL_PADDING = 10;
    private static final int BG_BORDER_WIDTH = 8;

    public FriendsListConfirmScreen(final BooleanConsumer callback, final Component title, final Component message, final Component yesButton, final Component noButton) {
        super(callback, title, message, yesButton, noButton);
    }

    @Override // net.minecraft.client.gui.screens.ConfirmScreen
    protected LayoutElement addMessage() {
        LinearLayout content = LinearLayout.vertical();
        content.defaultCellSetting().alignHorizontallyCenter().alignVerticallyMiddle().padding(10, 5, 10, 5);
        FocusableTextWidget focusable = FocusableTextWidget.builder(this.message, this.font).maxWidth(this.width - 180).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.NEVER).build();
        focusable.setMaxRows(15);
        focusable.setComponentClickHandler(style -> {
            ClickEvent patt1$temp = style.getClickEvent();
            if (patt1$temp instanceof ClickEvent.OpenUrl) {
                ClickEvent.OpenUrl $b$0 = (ClickEvent.OpenUrl) patt1$temp;
                try {
                    URI patt2$temp = $b$0.uri();
                    PrivacyConfirmLinkScreen.confirmLinkNow(this, patt2$temp);
                } catch (Throwable th) {
                    throw new MatchException(th.toString(), th);
                }
            }
        });
        focusable.setNarrateMessage(false);
        focusable.setUsageNarration(USAGE_FOCUSED, USAGE_HOVERED);
        content.addChild(focusable);
        return content;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND_SPRITE, (this.layout.getX() - 10) - 8, (this.layout.getY() - 10) - 8, this.layout.getWidth() + 20 + 16 + 1, this.layout.getHeight() + 20 + 16 + 1);
    }
}
