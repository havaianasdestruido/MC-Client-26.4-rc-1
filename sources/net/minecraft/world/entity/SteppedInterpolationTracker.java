package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/SteppedInterpolationTracker.class */
public class SteppedInterpolationTracker extends InterpolationHandler.NoOpInterpolationHandler implements InterpolationTracker {
    private final List<PositionStep> trackedSteps = new ArrayList();
    private int ticksSinceLastStep = -1;
    private Vec3 predictedDelta = Vec3.ZERO;
    private final Entity entity;

    public SteppedInterpolationTracker(final Entity entity) {
        this.entity = entity;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public InterpolationTracker interpolationTracker() {
        return this;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler.NoOpInterpolationHandler, net.minecraft.world.entity.InterpolationHandler
    public void applyPredictedMovement(final Vec3 delta) {
        this.predictedDelta = this.predictedDelta.add(delta);
    }

    private void addStep(final Vec3 pos) {
        if (this.ticksSinceLastStep > 0) {
            this.trackedSteps.add(new PositionStep(pos, this.ticksSinceLastStep));
            this.ticksSinceLastStep = 0;
        }
    }

    @Override // net.minecraft.world.entity.InterpolationTracker
    public void updateTracking(final Vec3 trackingPos) {
        if (this.predictedDelta.lengthSqr() > 9.999999747378752E-6d) {
            this.trackedSteps.replaceAll(step -> {
                return step.addDelta(this.predictedDelta);
            });
        }
        this.predictedDelta = Vec3.ZERO;
        this.ticksSinceLastStep++;
        if (this.entity.syncPosition) {
            this.entity.syncPosition = false;
            addStep(trackingPos);
        }
    }

    @Override // net.minecraft.world.entity.InterpolationTracker
    public PositionPath getPositionPath(final Vec3 currentPosition) {
        addStep(currentPosition);
        if (this.trackedSteps.isEmpty()) {
            return PositionPath.of(currentPosition);
        }
        return PositionPath.stepped(List.copyOf(this.trackedSteps), this.entity.needsSync);
    }

    @Override // net.minecraft.world.entity.InterpolationTracker
    public void clear() {
        this.trackedSteps.clear();
        this.ticksSinceLastStep = 0;
    }
}
