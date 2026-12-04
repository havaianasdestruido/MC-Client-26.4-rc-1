package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.response.PresenceResponse;
import com.mojang.authlib.services.response.PresenceStatus;
import com.mojang.authlib.services.response.PresenceStatusDto;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PresenceHandler.class */
public class PresenceHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Duration BACKUP_POLL_INTERVAL = Duration.ofMinutes(5);
    private static final Duration MIN_PRESENCE_POST_INTERVAL = Duration.ofSeconds(5);
    private final Minecraft minecraft;
    private final FriendsService friendsService;
    private PresenceResponse latestPresence = new PresenceResponse(new ArrayList());
    private Instant lastPresencePost = Instant.EPOCH;
    private PresenceStatus lastPostedStatus;

    public PresenceHandler(final Minecraft minecraft, final FriendsService friendsService) {
        this.minecraft = minecraft;
        this.friendsService = friendsService;
    }

    private void updatePresence(final PresenceStatus publicPresenceStatus) {
        this.lastPresencePost = Instant.now();
        this.lastPostedStatus = publicPresenceStatus;
        CompletableFuture.runAsync(() -> {
            PresenceResponse newPresence = postPresence(publicPresenceStatus);
            if (newPresence == null) {
                return;
            }
            this.minecraft.execute(() -> {
                setLatestPresence(newPresence);
            });
        }, Util.nonCriticalIoPool());
    }

    public void updatePresenceWith(final PresenceStatusDto presenceStatusDto) {
        this.minecraft.execute(() -> {
            List<PresenceStatusDto> presence = new ArrayList<>(this.latestPresence.presence());
            for (PresenceStatusDto presenceStatus : presence) {
                if (presenceStatus.profileId().equals(presenceStatusDto.profileId())) {
                    if (presenceStatusDto.lastUpdated().isAfter(presenceStatus.lastUpdated())) {
                        presence.set(presence.indexOf(presenceStatus), presenceStatusDto);
                        setLatestPresence(new PresenceResponse(presence));
                        return;
                    }
                    return;
                }
            }
            presence.add(presenceStatusDto);
            setLatestPresence(new PresenceResponse(presence));
        });
    }

    private void setLatestPresence(final PresenceResponse newPresence) {
        boolean refreshPresence = !Objects.equals(this.latestPresence, newPresence);
        this.latestPresence = newPresence;
        if (refreshPresence) {
            Screen screen = this.minecraft.gui.screen();
            if (screen instanceof PresenceAwareScreen) {
                PresenceAwareScreen presenceAwareScreen = (PresenceAwareScreen) screen;
                presenceAwareScreen.applyPresenceUpdate(this.latestPresence);
            }
        }
    }

    private PresenceResponse postPresence(final PresenceStatus status) {
        try {
            return this.friendsService.presence(status.name());
        } catch (Exception e) {
            LOGGER.warn("Failed to post presence {}", status, e);
            return null;
        }
    }

    private boolean isPresenceSharingDisabled() {
        PlayerSocialManager socialManager = this.minecraft.getPlayerSocialManager();
        return !socialManager.isFriendListEnabled() || socialManager.getFriends().isEmpty();
    }

    public void tick() {
        if (isPresenceSharingDisabled()) {
            return;
        }
        Duration sinceLastPresencePost = Duration.between(this.lastPresencePost, Instant.now());
        if (sinceLastPresencePost.compareTo(MIN_PRESENCE_POST_INTERVAL) < 0) {
            return;
        }
        PresenceStatus publicPresenceStatus = getPublicPresenceStatus();
        boolean ownPresenceChanged = publicPresenceStatus != this.lastPostedStatus;
        Duration pollInterval = (Duration) this.friendsService.getPresencePollInterval().orElse(BACKUP_POLL_INTERVAL);
        boolean backupPollDue = sinceLastPresencePost.compareTo(pollInterval) >= 0;
        if (ownPresenceChanged || backupPollDue) {
            updatePresence(publicPresenceStatus);
        }
    }

    public void sendOfflinePresence() {
        if (isPresenceSharingDisabled()) {
            return;
        }
        Util.ioPool().execute(() -> {
            postPresence(PresenceStatus.OFFLINE);
        });
    }

    public PresenceResponse getLatestPresence() {
        return this.latestPresence;
    }

    public PresenceStatus getPublicPresenceStatus() {
        switch (this.minecraft.options.sharePresence().get()) {
            case NONE:
                return PresenceStatus.OFFLINE;
            case LIMITED:
                return PresenceStatus.ONLINE;
            case ALL:
                return getPresenceStatus();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private PresenceStatus getPresenceStatus() {
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        if (singleplayerServer != null) {
            if (singleplayerServer.getMultiplayerScope() == MinecraftServer.MultiplayerScope.LAN) {
                return PresenceStatus.PLAYING_HOSTED_SERVER;
            }
            return PresenceStatus.PLAYING_OFFLINE;
        }
        ServerData server = this.minecraft.getCurrentServer();
        if (server != null) {
            return server.isRealm() ? PresenceStatus.PLAYING_REALMS : PresenceStatus.PLAYING_SERVER;
        }
        return PresenceStatus.ONLINE;
    }
}
