package net.minecraft.client.gui.screens.friends;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/OutgoingEntry.class */
public class OutgoingEntry extends AbstractFriendsEntryContainerWidget {
    public static final int SPRITE_TEXTURE_SIZE = 12;
    private final SpriteIconButton revokeButton;
    public static final WidgetSprites REVOKE_SPRITE = new WidgetSprites(Identifier.withDefaultNamespace("friends/cancel"));
    private static final Component REVOKE_INVITE = Component.translatable("gui.friends.cancel_request");

    public OutgoingEntry(final Minecraft minecraft, final int width, final FriendsListActions friendsListActions, final PlayerSocialManager.PlayerData playerData) {
        super(minecraft, width, playerData.id(), playerData.name());
        Button.CreateNarration narration = getSpriteIconNarration(Component.translatable("gui.friends.narration.button.cancel_request", playerData.name()));
        this.revokeButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(REVOKE_INVITE, button -> {
            friendsListActions.revokeOutgoingFriendRequest(this.playerId);
        }, true).size(20, 20)).sprite(REVOKE_SPRITE, 12, 12).tooltip(REVOKE_INVITE)).createNarration(narration)).switchToLoadingAfterPress()).build();
        addChild(this.revokeButton);
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    public void disable() {
        this.revokeButton.active = false;
    }

    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget
    protected Component getEntryNarration() {
        return Component.translatable("gui.friends.narration.entry.outgoing", this.playerName);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.friends.AbstractFriendsEntryContainerWidget, net.minecraft.client.gui.components.AbstractWidget
    public void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        super.extractWidgetRenderState(graphics);
        this.revokeButton.setPosition((getX() + getWidth()) - this.revokeButton.getWidth(), getY() + ((getHeight() - this.revokeButton.getHeight()) / 2));
        this.revokeButton.extractRenderState(graphics);
    }
}
