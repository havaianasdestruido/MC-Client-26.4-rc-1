package net.minecraft.server.notifications;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.level.gamerules.GameRule;

/* loaded from: client (1).jar:net/minecraft/server/notifications/NotificationManager.class */
public class NotificationManager implements NotificationService {
    private final List<NotificationService> notificationServices = new ArrayList();
    private DedicatedServer server;

    public void registerService(final NotificationService notificationService) {
        this.notificationServices.add(notificationService);
    }

    public void setServer(final DedicatedServer server) {
        if (this.server != null) {
            throw new IllegalStateException("Server already set");
        }
        this.server = server;
    }

    public DedicatedServer server() {
        return this.server;
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerJoined(final ServerPlayer player) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerJoined(player);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerLeft(final ServerPlayer player) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerLeft(player);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverStarted() {
        this.notificationServices.forEach((v0) -> {
            v0.serverStarted();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverShuttingDown() {
        this.notificationServices.forEach((v0) -> {
            v0.serverShuttingDown();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveStarted() {
        this.notificationServices.forEach((v0) -> {
            v0.serverSaveStarted();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveCompleted() {
        this.notificationServices.forEach((v0) -> {
            v0.serverSaveCompleted();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverActivityOccured() {
        this.notificationServices.forEach((v0) -> {
            v0.serverActivityOccured();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeStarted() {
        this.notificationServices.forEach(notificationService -> {
            notificationService.worldUpgradeStarted();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeProgress(final float progressPercentage) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.worldUpgradeProgress(progressPercentage);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFinished() {
        this.notificationServices.forEach(notificationService -> {
            notificationService.worldUpgradeFinished();
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFailed(final String reason) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.worldUpgradeFailed(reason);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerOped(final ServerOpListEntry operator) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerOped(operator);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerDeoped(final ServerOpListEntry operator) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerDeoped(operator);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerAddedToAllowlist(final NameAndId player) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerAddedToAllowlist(player);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerRemovedFromAllowlist(final NameAndId player) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerRemovedFromAllowlist(player);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipBanned(final IpBanListEntry ban) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.ipBanned(ban);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipUnbanned(final String ip) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.ipUnbanned(ip);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerBanned(final UserBanListEntry ban) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerBanned(ban);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerUnbanned(final NameAndId player) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.playerUnbanned(player);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public <T> void onGameRuleChanged(final GameRule<T> gameRule, final T value) {
        this.notificationServices.forEach(notificationService -> {
            notificationService.onGameRuleChanged(gameRule, value);
        });
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void statusHeartbeat() {
        this.notificationServices.forEach((v0) -> {
            v0.statusHeartbeat();
        });
    }
}
