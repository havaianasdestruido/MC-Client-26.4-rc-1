package net.minecraft.gizmos;

/* loaded from: client (1).jar:net/minecraft/gizmos/GizmoCollector.class */
public interface GizmoCollector {
    public static final GizmoProperties IGNORED = new GizmoProperties() { // from class: net.minecraft.gizmos.GizmoCollector.1
        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties withEntityHitboxes() {
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties setAlwaysOnTop() {
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties persistForMillis(final int milliseconds) {
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties fadeOut() {
            return this;
        }
    };
    public static final GizmoCollector NOOP = gizmo -> {
        return IGNORED;
    };

    GizmoProperties add(final Gizmo gizmo);
}
