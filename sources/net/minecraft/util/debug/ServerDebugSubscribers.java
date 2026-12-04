package net.minecraft.util.debug;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.DevUtil;

/* loaded from: client (1).jar:net/minecraft/util/debug/ServerDebugSubscribers.class */
public class ServerDebugSubscribers {
    private final MinecraftServer server;
    private final Map<DebugSubscription<?>, List<ServerPlayer>> enabledSubscriptions = new HashMap();

    public ServerDebugSubscribers(final MinecraftServer server) {
        this.server = server;
    }

    private List<ServerPlayer> getSubscribersFor(final DebugSubscription<?> subscription) {
        return this.enabledSubscriptions.getOrDefault(subscription, List.of());
    }

    public void tick() {
        this.enabledSubscriptions.values().forEach((v0) -> {
            v0.clear();
        });
        for (ServerPlayer player : this.server.getPlayerList().getPlayers()) {
            for (DebugSubscription<?> subscription : player.debugSubscriptions()) {
                this.enabledSubscriptions.computeIfAbsent(subscription, s -> {
                    return new ArrayList();
                }).add(player);
            }
        }
        this.enabledSubscriptions.values().removeIf((v0) -> {
            return v0.isEmpty();
        });
    }

    public void broadcastToAll(final DebugSubscription<?> subscription, final Packet<?> packet) {
        for (ServerPlayer player : getSubscribersFor(subscription)) {
            player.connection.send(packet);
        }
    }

    public Set<DebugSubscription<?>> enabledSubscriptions() {
        return Set.copyOf(this.enabledSubscriptions.keySet());
    }

    public boolean hasAnySubscriberFor(final DebugSubscription<?> subscription) {
        return !getSubscribersFor(subscription).isEmpty();
    }

    public boolean hasRequiredPermissions(final ServerPlayer player) {
        NameAndId nameAndId = player.nameAndId();
        if (DevUtil.IS_RUNNING_IN_IDE && this.server.isSingleplayerOwner(nameAndId)) {
            return true;
        }
        return this.server.getPlayerList().isOp(nameAndId);
    }
}
