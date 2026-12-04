package net.minecraft.gizmos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/gizmos/SimpleGizmoCollector.class */
public class SimpleGizmoCollector implements GizmoCollector {
    private final List<GizmoInstance> gizmos = new ArrayList();
    private final List<GizmoInstance> temporaryGizmos = new ArrayList();

    @Override // net.minecraft.gizmos.GizmoCollector
    public GizmoProperties add(final Gizmo gizmo) {
        GizmoInstance instance = new GizmoInstance(gizmo);
        this.gizmos.add(instance);
        return instance;
    }

    public List<GizmoInstance> drainGizmos() {
        ArrayList<GizmoInstance> result = new ArrayList<>(this.gizmos);
        result.addAll(this.temporaryGizmos);
        long currentMillis = Util.getMillis();
        this.gizmos.removeIf(gizmo -> {
            return gizmo.getExpireTimeMillis() < currentMillis;
        });
        this.temporaryGizmos.clear();
        return result;
    }

    public List<GizmoInstance> getGizmos() {
        return this.gizmos;
    }

    public void addTemporaryGizmos(final Collection<GizmoInstance> gizmos) {
        this.temporaryGizmos.addAll(gizmos);
    }

    /* loaded from: client (1).jar:net/minecraft/gizmos/SimpleGizmoCollector$GizmoInstance.class */
    public static class GizmoInstance implements GizmoProperties {
        private final Gizmo gizmo;
        private boolean withEntityHitboxes;
        private boolean isAlwaysOnTop;
        private long startTimeMillis;
        private long expireTimeMillis;
        private boolean shouldFadeOut;

        private GizmoInstance(final Gizmo gizmo) {
            this.gizmo = gizmo;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties withEntityHitboxes() {
            this.withEntityHitboxes = true;
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties setAlwaysOnTop() {
            this.isAlwaysOnTop = true;
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties persistForMillis(final int milliseconds) {
            this.startTimeMillis = Util.getMillis();
            this.expireTimeMillis = this.startTimeMillis + milliseconds;
            return this;
        }

        @Override // net.minecraft.gizmos.GizmoProperties
        public GizmoProperties fadeOut() {
            this.shouldFadeOut = true;
            return this;
        }

        public float getAlphaMultiplier(final long currentMillis) {
            if (this.shouldFadeOut) {
                long duration = this.expireTimeMillis - this.startTimeMillis;
                long timeSinceStart = currentMillis - this.startTimeMillis;
                return 1.0f - Math.clamp(((float) timeSinceStart) / ((float) duration), 0.0f, 1.0f);
            }
            return 1.0f;
        }

        public boolean isWithEntityHitboxes() {
            return this.withEntityHitboxes;
        }

        public boolean isAlwaysOnTop() {
            return this.isAlwaysOnTop;
        }

        public long getExpireTimeMillis() {
            return this.expireTimeMillis;
        }

        public Gizmo gizmo() {
            return this.gizmo;
        }
    }
}
