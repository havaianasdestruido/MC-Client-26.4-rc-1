package net.minecraft.server.notifications;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.level.gamerules.GameRule;

/* loaded from: client (1).jar:net/minecraft/server/notifications/EmptyNotificationService.class */
public class EmptyNotificationService implements NotificationService {
    @Override // net.minecraft.server.notifications.NotificationService
    public void playerJoined(final ServerPlayer player) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerLeft(final ServerPlayer player) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverStarted() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverShuttingDown() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveStarted() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveCompleted() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverActivityOccured() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeStarted() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeProgress(final float progressPercentage) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFinished() {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFailed(final String reason) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerOped(final ServerOpListEntry operator) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerDeoped(final ServerOpListEntry operator) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerAddedToAllowlist(final NameAndId player) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerRemovedFromAllowlist(final NameAndId player) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipBanned(final IpBanListEntry ban) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipUnbanned(final String ip) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerBanned(final UserBanListEntry ban) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerUnbanned(final NameAndId player) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public <T> void onGameRuleChanged(final GameRule<T> gameRule, final T value) {
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void statusHeartbeat() {
    }
}
