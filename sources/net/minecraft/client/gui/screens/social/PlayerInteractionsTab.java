package net.minecraft.client.gui.screens.social;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.PrivacyConfirmLinkScreen;
import net.minecraft.client.gui.screens.friends.AbstractFriendsTab;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerInteractionsTab.class */
public class PlayerInteractionsTab extends AbstractFriendsTab {
    private static final Component EMPTY = Component.translatable("gui.player_interactions.empty").withStyle(ChatFormatting.GRAY);
    public static final Component EMPTY_SEARCH = Component.translatable("gui.player_interactions.search.no_results").withStyle(ChatFormatting.GRAY);
    public static final Component EMPTY_MUTED = Component.translatable("gui.player_interactions.empty_muted").withStyle(ChatFormatting.GRAY);
    private static final Component MICROSOFT_ACCOUNT_LINK = Component.translatable("gui.player_interactions.empty_blocked.link").withStyle(style -> {
        return style.withUnderlined(true).withColor(ChatFormatting.GRAY).withClickEvent(new ClickEvent.OpenUrl(CommonLinks.BLOCKING_HELP));
    });
    public static final Component EMPTY_BLOCKED = Component.translatable("gui.player_interactions.empty_blocked", MICROSOFT_ACCOUNT_LINK).withStyle(ChatFormatting.GRAY);
    private static final Component MANAGE_ACCOUNT_FOOTER = Component.translatable("gui.player_interactions.manage_account_footer", MICROSOFT_ACCOUNT_LINK).withStyle(ChatFormatting.GRAY);
    private static final int HEADER_VERTICAL_PADDING = 5;
    private final SocialInteractionsScreen screen;
    private final SocialInteractionsScreen.Page page;
    private boolean isEmpty;

    public PlayerInteractionsTab(final Minecraft minecraft, final SocialInteractionsScreen screen, final SocialInteractionsScreen.Page page, final int width, final int height, final LinearLayout widgets) {
        super(minecraft, width, height);
        this.screen = screen;
        this.page = page;
        LinearLayout header = (LinearLayout) this.headerFrame.addChild(LinearLayout.vertical());
        header.addChild(widgets, settings -> {
            settings.paddingVertical(5).alignHorizontallyCenter();
        });
        header.addChild(ImageWidget.sprite(width, 2, LIST_SEPARATOR_TOP));
        rearrangeElements();
    }

    public SocialInteractionsScreen.Page getPage() {
        return this.page;
    }

    public void replaceEntries(final List<PlayerEntry> entries, final boolean filterEmpty) {
        if (entries.isEmpty()) {
            showEmpty(EMPTY_SEARCH);
            return;
        }
        this.scrollableLayout.alignVerticallyTop();
        this.scrollableContent.removeChildren();
        this.scrollableContent.addChild(SpacerElement.height(3));
        LinearLayout linearLayout = this.scrollableContent;
        Objects.requireNonNull(linearLayout);
        entries.forEach((v1) -> {
            r1.addChild(v1);
        });
        this.isEmpty = false;
        if (filterEmpty && this.page == SocialInteractionsScreen.Page.BLOCKED) {
            showManageAccountFooter(this.screen, MANAGE_ACCOUNT_FOOTER);
        }
    }

    public void addEntry(final PlayerEntry entry, final boolean filterEmpty) {
        if (this.isEmpty) {
            replaceEntries(List.of(entry), filterEmpty);
        } else {
            this.scrollableContent.addChild(entry);
        }
    }

    private void showEmpty(final Component message) {
        MultiLineTextWidget text = createCenteredText(message, this.screen.getFont(), getListContentWidth());
        text.setComponentClickHandler(style -> {
            ClickEvent patt1$temp = style.getClickEvent();
            if (patt1$temp instanceof ClickEvent.OpenUrl) {
                ClickEvent.OpenUrl $b$0 = (ClickEvent.OpenUrl) patt1$temp;
                try {
                    URI patt2$temp = $b$0.uri();
                    PrivacyConfirmLinkScreen.confirmLinkNow(this.screen, patt2$temp);
                } catch (Throwable th) {
                    throw new MatchException(th.toString(), th);
                }
            }
        });
        showCenteredContent(text);
        this.isEmpty = true;
    }

    public void showEmpty() {
        switch (this.page) {
            case ALL:
                showEmpty(EMPTY);
                return;
            case MUTED:
                showEmpty(EMPTY_MUTED);
                return;
            case BLOCKED:
                showEmpty(EMPTY_BLOCKED);
                return;
            default:
                return;
        }
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsTab
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND_LIGHT_SPRITE, this.headerFrame.getX(), this.headerFrame.getY(), this.headerFrame.getWidth(), this.headerFrame.getHeight() - 2);
    }
}
