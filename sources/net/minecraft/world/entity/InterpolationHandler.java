package net.minecraft.world.entity;

import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/InterpolationHandler.class */
public interface InterpolationHandler {
    public static final InterpolationHandler NO_OP = new NoOpInterpolationHandler();

    PositionAndRotation target();

    boolean interpolateTo(PositionPath position, float yRot, float xRot, boolean hasRotation);

    void interpolate();

    void applyPredictedMovement(Vec3 delta);

    boolean hasActiveInterpolation();

    void cancel();

    default InterpolationTracker interpolationTracker() {
        return InterpolationTracker.NO_OP;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/InterpolationHandler$NoOpInterpolationHandler.class */
    public static class NoOpInterpolationHandler implements InterpolationHandler {
        @Override // net.minecraft.world.entity.InterpolationHandler
        public PositionAndRotation target() {
            return null;
        }

        @Override // net.minecraft.world.entity.InterpolationHandler
        public boolean interpolateTo(final PositionPath position, final float yRot, final float xRot, final boolean hasRotation) {
            return false;
        }

        @Override // net.minecraft.world.entity.InterpolationHandler
        public void interpolate() {
        }

        @Override // net.minecraft.world.entity.InterpolationHandler
        public void applyPredictedMovement(final Vec3 delta) {
        }

        @Override // net.minecraft.world.entity.InterpolationHandler
        public boolean hasActiveInterpolation() {
            return false;
        }

        @Override // net.minecraft.world.entity.InterpolationHandler
        public void cancel() {
        }
    }
}
