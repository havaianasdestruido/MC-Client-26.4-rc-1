package net.minecraft.client.gui.screens.friends;

import com.mojang.authlib.services.response.PresenceResponse;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.PlayerOptionsScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.PresenceAwareScreen;
import net.minecraft.world.entity.player.PlayerSkin;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendOptionsScreen.class */
public class FriendOptionsScreen extends PlayerOptionsScreen implements PresenceAwareScreen {
    public FriendOptionsScreen(final Screen lastScreen, final UUID playerId, final String playerName, final FriendsListActions friendsListActions, final Supplier<PlayerSkin> skinGetter, final boolean skinReportable, final boolean chatReportable, final boolean hasRecentMessages) {
        super(lastScreen, playerId, playerName, friendsListActions, skinGetter, skinReportable, chatReportable, hasRecentMessages);
    }

    @Override // net.minecraft.client.gui.screens.social.PlayerOptionsScreen
    protected void refreshDisplayedStatus(final PlayerSocialManager playerSocialManager) {
        this.profileWidget.statusWidget().applyVisibility(playerSocialManager.getVisibility(this.playerId));
        applyPresenceUpdate(playerSocialManager.getPresenceHandler().getLatestPresence());
    }

    @Override // net.minecraft.client.gui.screens.social.PresenceAwareScreen
    public void applyPresenceUpdate(final PresenceResponse latestPresence) {
        this.profileWidget.statusWidget().applyPresenceForProfile(latestPresence, this.playerId);
    }
}
