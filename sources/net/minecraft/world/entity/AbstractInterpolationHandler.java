package net.minecraft.world.entity;

import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/AbstractInterpolationHandler.class */
public abstract class AbstractInterpolationHandler implements InterpolationHandler {
    protected final Entity entity;
    protected int interpolationSteps;
    protected final PositionAndRotation.Mutable lastPositionAndRotation = new PositionAndRotation.Mutable();

    protected abstract PositionAndRotation.Mutable interpolationData();

    protected abstract void startInterpolating(PositionPath position, float yRot, float xRot);

    protected abstract void doInterpolate();

    public AbstractInterpolationHandler(final Entity entity, final int interpolationSteps) {
        this.entity = entity;
        this.interpolationSteps = interpolationSteps;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public PositionAndRotation target() {
        if (hasActiveInterpolation()) {
            return interpolationData().immutable();
        }
        return null;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public boolean interpolateTo(final PositionPath position, final float yRot, final float xRot, final boolean hasRotation) {
        PositionAndRotation current = hasActiveInterpolation() ? interpolationData() : this.entity.storePositionAndRotation();
        interpolateTo(position != null ? position : PositionPath.of(current.position()), hasRotation ? yRot : current.yRot(), hasRotation ? xRot : current.xRot());
        return true;
    }

    protected void interpolateTo(final PositionPath position, final float yRot, final float xRot) {
        if (this.interpolationSteps == 0) {
            this.entity.snapTo(position.endPosition(), yRot, xRot);
            cancel();
        } else if (hasActiveInterpolation() && interpolationData().is(position.endPosition(), yRot, xRot)) {
        } else {
            startInterpolating(position, yRot, xRot);
            setLastPositionAndRotation();
            this.entity.onInterpolationStart(this);
        }
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public void applyPredictedMovement(final Vec3 delta) {
        adjustInterpolationPosition(delta);
        this.lastPositionAndRotation.addDelta(delta);
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public void interpolate() {
        if (!hasActiveInterpolation()) {
            cancel();
            return;
        }
        adjustInterpolationTargetFromDeltas();
        doInterpolate();
        setLastPositionAndRotation();
    }

    private void adjustInterpolationPosition(final Vec3 delta) {
        Vec3 adjustedPosition = interpolationData().position().add(delta);
        if (this.entity.level().noCollision(this.entity, this.entity.makeBoundingBox(adjustedPosition))) {
            interpolationData().addDelta(delta);
        }
    }

    private void adjustInterpolationTargetFromDeltas() {
        Vec3 deltaSinceLastInterpolation = this.entity.position().subtract(this.lastPositionAndRotation.position());
        if (deltaSinceLastInterpolation.lengthSqr() > 9.999999747378752E-6d) {
            adjustInterpolationPosition(deltaSinceLastInterpolation);
        }
        float deltaYRotSinceLastInterpolation = this.entity.getYRot() - this.lastPositionAndRotation.yRot();
        float deltaXRotSinceLastInterpolation = this.entity.getXRot() - this.lastPositionAndRotation.xRot();
        interpolationData().addRotation(deltaYRotSinceLastInterpolation, deltaXRotSinceLastInterpolation);
    }

    private void setLastPositionAndRotation() {
        this.lastPositionAndRotation.set(this.entity.position(), this.entity.getYRot(), this.entity.getXRot());
    }
}
