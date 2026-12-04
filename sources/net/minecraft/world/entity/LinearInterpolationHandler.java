package net.minecraft.world.entity;

import net.minecraft.core.PositionAndRotation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/LinearInterpolationHandler.class */
public class LinearInterpolationHandler extends AbstractInterpolationHandler {
    public static final int DEFAULT_INTERPOLATION_STEPS = 3;
    private final InterpolationData interpolationData;

    private LinearInterpolationHandler(final Entity entity, final int interpolationSteps) {
        super(entity, interpolationSteps);
        this.interpolationData = new InterpolationData();
    }

    public static InterpolationHandler create(final Entity entity, final int interpolationSteps) {
        if (entity.level().isClientSide()) {
            return new LinearInterpolationHandler(entity, interpolationSteps);
        }
        return InterpolationHandler.NO_OP;
    }

    public static InterpolationHandler create(final Entity entity) {
        return create(entity, 3);
    }

    public void setInterpolationLength(final int steps) {
        this.interpolationSteps = steps;
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected PositionAndRotation.Mutable interpolationData() {
        return this.interpolationData;
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected void startInterpolating(final PositionPath position, final float yRot, final float xRot) {
        this.interpolationData.set(position.endPosition(), yRot, xRot);
        this.interpolationData.remainingSteps = this.interpolationSteps;
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected void doInterpolate() {
        double alpha = 1.0d / this.interpolationData.remainingSteps;
        Vec3 newPosition = this.entity.position().lerp(this.interpolationData.position(), alpha);
        float newYRot = (float) Mth.rotLerp(alpha, this.entity.getYRot(), this.interpolationData.yRot());
        float newXRot = (float) Mth.lerp(alpha, this.entity.getXRot(), this.interpolationData.xRot());
        this.entity.setPos(newPosition);
        this.entity.setRot(newYRot, newXRot);
        this.interpolationData.remainingSteps--;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public boolean hasActiveInterpolation() {
        return this.interpolationData.remainingSteps > 0;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public void cancel() {
        this.interpolationData.remainingSteps = 0;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/LinearInterpolationHandler$InterpolationData.class */
    private static class InterpolationData extends PositionAndRotation.Mutable {
        private int remainingSteps;

        private InterpolationData() {
        }
    }
}
