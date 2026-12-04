package net.minecraft.client.waypoints;

import com.mojang.datafixers.util.Either;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.TrackedWaypointManager;

/* loaded from: client (1).jar:net/minecraft/client/waypoints/ClientWaypointManager.class */
public class ClientWaypointManager implements TrackedWaypointManager {
    private final Map<Either<UUID, String>, TrackedWaypoint> waypoints = new ConcurrentHashMap();

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void trackWaypoint(final TrackedWaypoint waypoint) {
        this.waypoints.put(waypoint.id(), waypoint);
    }

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void updateWaypoint(final TrackedWaypoint waypoint) {
        TrackedWaypoint trackedWaypoint = this.waypoints.get(waypoint.id());
        if (trackedWaypoint != null) {
            trackedWaypoint.update(waypoint);
        }
    }

    @Override // net.minecraft.world.waypoints.WaypointManager
    public void untrackWaypoint(final TrackedWaypoint waypoint) {
        this.waypoints.remove(waypoint.id());
    }

    public boolean hasWaypoints() {
        return !this.waypoints.isEmpty();
    }

    public void forEachWaypoint(final Entity fromEntity, final Consumer<TrackedWaypoint> consumer) {
        this.waypoints.values().stream().sorted(Comparator.comparingDouble(waypoint -> {
            return waypoint.distanceSquared(fromEntity);
        }).reversed()).forEachOrdered(consumer);
    }
}
