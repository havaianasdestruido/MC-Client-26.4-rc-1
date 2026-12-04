package net.minecraft.world.waypoints;

import net.minecraft.world.waypoints.Waypoint;

/* loaded from: client (1).jar:net/minecraft/world/waypoints/WaypointManager.class */
public interface WaypointManager<T extends Waypoint> {
    void trackWaypoint(T waypoint);

    void updateWaypoint(T waypoint);

    void untrackWaypoint(T waypoint);
}
