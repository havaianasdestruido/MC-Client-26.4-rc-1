package net.minecraft.gizmos;

/* loaded from: client (1).jar:net/minecraft/gizmos/GizmoProperties.class */
public interface GizmoProperties {
    GizmoProperties withEntityHitboxes();

    GizmoProperties setAlwaysOnTop();

    GizmoProperties persistForMillis(int milliseconds);

    GizmoProperties fadeOut();
}
