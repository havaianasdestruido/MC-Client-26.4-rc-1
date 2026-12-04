package net.minecraft.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/FriendsButton.class */
public class FriendsButton extends SpriteIconButton {
    private static final Tooltip TOOLTIP = Tooltip.create(Component.translatable("gui.friends.open.tooltip"));
    private static final Component MESSAGE = Component.translatable("gui.friends.open");
    private static final Button.CreateNarration NARRATION = supplier -> {
        return Component.translatable("gui.friends.open.narration");
    };
    private static final Identifier[] NOTIFICATION_ICONS = {Identifier.withDefaultNamespace("notification/1"), Identifier.withDefaultNamespace("notification/2"), Identifier.withDefaultNamespace("notification/3"), Identifier.withDefaultNamespace("notification/4"), Identifier.withDefaultNamespace("notification/5"), Identifier.withDefaultNamespace("notification/more")};
    private static final ScaledWidgetSprites SPRITE = new ScaledWidgetSprites(Identifier.withDefaultNamespace("friends/friends"), 16);
    private int incomingRequestCount;

    public FriendsButton(final int width, final Button.OnPress onPress, final boolean friendsAvailable) {
        super(0, 0, width, 20, MESSAGE, SPRITE, SpriteIconButton.DisplayState.ICON_ONLY, onPress, friendsAvailable ? TOOLTIP : null, NARRATION, false);
        this.active = friendsAvailable;
        refreshIncomingRequestCount();
    }

    public void refreshIncomingRequestCount() {
        Minecraft minecraft = Minecraft.getInstance();
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        if (!playerSocialManager.isFriendListEnabled()) {
            this.incomingRequestCount = 0;
        } else {
            this.incomingRequestCount = playerSocialManager.getIncomingRequests().size();
        }
    }

    @Override // net.minecraft.client.gui.components.SpriteIconButton, net.minecraft.client.gui.components.LoadingButton, net.minecraft.client.gui.components.AbstractButton
    public void extractContents(final GuiGraphicsExtractor graphics) {
        super.extractContents(graphics);
        if (isActive() && this.incomingRequestCount > 0) {
            int iconIndex = Math.min(this.incomingRequestCount, 6) - 1;
            graphics.blitSprite(GuiPipeline.TEXTURED, NOTIFICATION_ICONS[iconIndex], (getX() + getWidth()) - 5, getY() - 3, 8, 8, this.alpha);
        }
    }
}
