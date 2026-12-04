package net.minecraft.server.jsonrpc;

import net.minecraft.core.Holder;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.BanlistService;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.server.jsonrpc.methods.IpBanlistService;
import net.minecraft.server.jsonrpc.methods.OperatorService;
import net.minecraft.server.jsonrpc.methods.ServerStateService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.level.gamerules.GameRule;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/JsonRpcNotificationService.class */
public class JsonRpcNotificationService implements NotificationService {
    private final ManagementServer managementServer;
    private final MinecraftApi minecraftApi;

    public JsonRpcNotificationService(final MinecraftApi minecraftApi, final ManagementServer managementServer) {
        this.minecraftApi = minecraftApi;
        this.managementServer = managementServer;
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerJoined(final ServerPlayer player) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_JOINED, PlayerDto.from(player));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerLeft(final ServerPlayer player) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_LEFT, PlayerDto.from(player));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverStarted() {
        broadcastNotification(OutgoingRpcMethods.SERVER_STARTED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverShuttingDown() {
        broadcastNotification(OutgoingRpcMethods.SERVER_SHUTTING_DOWN);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveStarted() {
        broadcastNotification(OutgoingRpcMethods.SERVER_SAVE_STARTED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverSaveCompleted() {
        broadcastNotification(OutgoingRpcMethods.SERVER_SAVE_COMPLETED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void serverActivityOccured() {
        broadcastNotification(OutgoingRpcMethods.SERVER_ACTIVITY_OCCURRED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeStarted() {
        broadcastNotification(OutgoingRpcMethods.WORLD_UPGRADE_STARTED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeProgress(final float progressPercentage) {
        broadcastNotification(OutgoingRpcMethods.WORLD_UPGRADE_PROGRESS, Float.valueOf(progressPercentage));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFinished() {
        broadcastNotification(OutgoingRpcMethods.WORLD_UPGRADE_FINISHED);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void worldUpgradeFailed(final String reason) {
        broadcastNotification(OutgoingRpcMethods.WORLD_UPGRADE_FAILED, reason);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerOped(final ServerOpListEntry operator) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_OPED, OperatorService.OperatorDto.from(operator));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerDeoped(final ServerOpListEntry operator) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_DEOPED, OperatorService.OperatorDto.from(operator));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerAddedToAllowlist(final NameAndId player) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_ADDED_TO_ALLOWLIST, PlayerDto.from(player));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerRemovedFromAllowlist(final NameAndId player) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_REMOVED_FROM_ALLOWLIST, PlayerDto.from(player));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipBanned(final IpBanListEntry ban) {
        broadcastNotification(OutgoingRpcMethods.IP_BANNED, IpBanlistService.IpBanDto.from(ban));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void ipUnbanned(final String ip) {
        broadcastNotification(OutgoingRpcMethods.IP_UNBANNED, ip);
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerBanned(final UserBanListEntry ban) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_BANNED, BanlistService.UserBanDto.from(ban));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void playerUnbanned(final NameAndId player) {
        broadcastNotification(OutgoingRpcMethods.PLAYER_UNBANNED, PlayerDto.from(player));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public <T> void onGameRuleChanged(final GameRule<T> gameRule, final T value) {
        broadcastNotification(OutgoingRpcMethods.GAMERULE_CHANGED, GameRulesService.getTypedRule(this.minecraftApi, gameRule, value));
    }

    @Override // net.minecraft.server.notifications.NotificationService
    public void statusHeartbeat() {
        broadcastNotification(OutgoingRpcMethods.STATUS_HEARTBEAT, ServerStateService.status(this.minecraftApi));
    }

    private void broadcastNotification(final Holder.Reference<? extends OutgoingRpcMethod<Void, ?>> method) {
        this.managementServer.forEachConnection(connection -> {
            connection.sendNotification(method);
        });
    }

    private <Params> void broadcastNotification(final Holder.Reference<? extends OutgoingRpcMethod<Params, ?>> method, final Params params) {
        this.managementServer.forEachConnection(connection -> {
            connection.sendNotification(method, params);
        });
    }
}
