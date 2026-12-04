package net.minecraft.server.jsonrpc.internalapi;

import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/internalapi/MinecraftGameRuleServiceImpl.class */
public class MinecraftGameRuleServiceImpl implements MinecraftGameRuleService {
    private final NotificationManager notificationManager;
    private final JsonRpcLogger jsonrpcLogger;

    public MinecraftGameRuleServiceImpl(final NotificationManager notificationManager, final JsonRpcLogger jsonrpcLogger) {
        this.notificationManager = notificationManager;
        this.jsonrpcLogger = jsonrpcLogger;
    }

    private DedicatedServer server() {
        return (DedicatedServer) Objects.requireNonNull(this.notificationManager.server());
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftGameRuleService
    public <T> GameRulesService.GameRuleUpdate<T> updateGameRule(final GameRulesService.GameRuleUpdate<T> update, final ClientInfo clientInfo) {
        GameRule<T> gameRule = update.gameRule();
        MinecraftServer server = server();
        GameRules gameRules = server.getGameRules();
        T oldValue = (T) gameRules.get(gameRule);
        T newValue = update.value();
        gameRules.set(gameRule, newValue, server);
        this.jsonrpcLogger.log(clientInfo, "Game rule '{}' updated from '{}' to '{}'", gameRule.id(), gameRule.serialize(oldValue), gameRule.serialize(newValue));
        return update;
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftGameRuleService
    public <T> GameRulesService.GameRuleUpdate<T> getTypedRule(final GameRule<T> gameRule, final T value) {
        return new GameRulesService.GameRuleUpdate<>(gameRule, value);
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftGameRuleService
    public Stream<GameRule<?>> getAvailableGameRules() {
        return server().getGameRules().availableRules();
    }

    @Override // net.minecraft.server.jsonrpc.internalapi.MinecraftGameRuleService
    public <T> T getRuleValue(final GameRule<T> gameRule) {
        return (T) server().getGameRules().get(gameRule);
    }
}
