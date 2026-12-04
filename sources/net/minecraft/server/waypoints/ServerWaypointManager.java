package net.minecraft.server.waypoints;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.Table;
import com.google.common.collect.Tables;
import com.google.common.collect.UnmodifiableIterator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.waypoints.WaypointManager;
import net.minecraft.world.waypoints.WaypointTransmitter;

/* loaded from: client (1).jar:net/minecraft/server/waypoints/ServerWaypointManager.class */
public class ServerWaypointManager implements WaypointManager<WaypointTransmitter> {
    private final Set<WaypointTransmitter> waypoints = new HashSet();
    private final Set<ServerPlayer> players = new HashSet();
    private final Table<ServerPlayer, WaypointTransmitter, WaypointTransmitter.Connection> connections = HashBasedTable.create();

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void trackWaypoint(final WaypointTransmitter waypoint) {
        this.waypoints.add(waypoint);
        for (ServerPlayer player : this.players) {
            createConnection(player, waypoint);
        }
    }

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void updateWaypoint(final WaypointTransmitter waypoint) {
        if (!this.waypoints.contains(waypoint)) {
            return;
        }
        Map<ServerPlayer, WaypointTransmitter.Connection> playerConnection = Tables.transpose(this.connections).row(waypoint);
        Sets.SetView<ServerPlayer> potentialPlayers = Sets.difference(this.players, playerConnection.keySet());
        UnmodifiableIterator it = ImmutableSet.copyOf(playerConnection.entrySet()).iterator();
        while (it.hasNext()) {
            Map.Entry<ServerPlayer, WaypointTransmitter.Connection> waypointConnection = (Map.Entry) it.next();
            updateConnection(waypointConnection.getKey(), waypoint, waypointConnection.getValue());
        }
        UnmodifiableIterator it2 = potentialPlayers.iterator();
        while (it2.hasNext()) {
            ServerPlayer player = (ServerPlayer) it2.next();
            createConnection(player, waypoint);
        }
    }

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void untrackWaypoint(final WaypointTransmitter waypoint) {
        this.connections.column(waypoint).forEach(player, connection -> {
            connection.disconnect();
        });
        Tables.transpose(this.connections).row(waypoint).clear();
        this.waypoints.remove(waypoint);
    }

    public void addPlayer(final ServerPlayer player) {
        this.players.add(player);
        for (WaypointTransmitter waypoint : this.waypoints) {
            createConnection(player, waypoint);
        }
        if (player.isTransmittingWaypoint()) {
            trackWaypoint((WaypointTransmitter) player);
        }
    }

    public void updatePlayer(final ServerPlayer player) {
        Map<WaypointTransmitter, WaypointTransmitter.Connection> waypointConnections = this.connections.row(player);
        Sets.SetView<WaypointTransmitter> potentialWaypoints = Sets.difference(this.waypoints, waypointConnections.keySet());
        UnmodifiableIterator it = ImmutableSet.copyOf(waypointConnections.entrySet()).iterator();
        while (it.hasNext()) {
            Map.Entry<WaypointTransmitter, WaypointTransmitter.Connection> waypointConnection = (Map.Entry) it.next();
            updateConnection(player, waypointConnection.getKey(), waypointConnection.getValue());
        }
        UnmodifiableIterator it2 = potentialWaypoints.iterator();
        while (it2.hasNext()) {
            WaypointTransmitter waypoint = (WaypointTransmitter) it2.next();
            createConnection(player, waypoint);
        }
    }

    public void removePlayer(final ServerPlayer player) {
        this.connections.row(player).values().removeIf(connection -> {
            connection.disconnect();
            return true;
        });
        untrackWaypoint((WaypointTransmitter) player);
        this.players.remove(player);
    }

    public void breakAllConnections() {
        this.connections.values().forEach((v0) -> {
            v0.disconnect();
        });
        this.connections.clear();
    }

    public void remakeConnections(final WaypointTransmitter waypoint) {
        for (ServerPlayer player : this.players) {
            createConnection(player, waypoint);
        }
    }

    public Set<WaypointTransmitter> transmitters() {
        return this.waypoints;
    }

    private static boolean isLocatorBarEnabledFor(final ServerPlayer player) {
        return ((Boolean) player.level().getGameRules().get(GameRules.LOCATOR_BAR)).booleanValue();
    }

    private void createConnection(final ServerPlayer player, final WaypointTransmitter waypoint) {
        if (player == waypoint || !isLocatorBarEnabledFor(player)) {
            return;
        }
        waypoint.makeWaypointConnectionWith(player).ifPresentOrElse(connection -> {
            this.connections.put(player, waypoint, connection);
            connection.connect();
        }, () -> {
            WaypointTransmitter.Connection connection2 = (WaypointTransmitter.Connection) this.connections.remove(player, waypoint);
            if (connection2 != null) {
                connection2.disconnect();
            }
        });
    }

    private void updateConnection(final ServerPlayer player, final WaypointTransmitter waypoint, final WaypointTransmitter.Connection connection) {
        if (player == waypoint || !isLocatorBarEnabledFor(player)) {
            return;
        }
        if (!connection.isBroken()) {
            connection.update();
        } else {
            waypoint.makeWaypointConnectionWith(player).ifPresentOrElse(newConnection -> {
                newConnection.connect();
                this.connections.put(player, waypoint, newConnection);
            }, () -> {
                connection.disconnect();
                this.connections.remove(player, waypoint);
            });
        }
    }
}
