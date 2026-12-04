package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/SmoothSwimmingLookControl.class */
public class SmoothSwimmingLookControl extends StandardLookControl {
    private final int maxYRotFromCenter;
    private static final int HEAD_TILT_X = 10;
    private static final int HEAD_TILT_Y = 20;

    public SmoothSwimmingLookControl(final Mob mob, final int maxYRotFromCenter) {
        super(mob);
        this.maxYRotFromCenter = maxYRotFromCenter;
    }

    @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
    public void tick() {
        if (this.lookAtCooldown > 0) {
            this.lookAtCooldown--;
            getYRotD().ifPresent(yRotD -> {
                this.mob.yHeadRot = rotateTowards(this.mob.yHeadRot, yRotD.floatValue() + 20.0f, this.yMaxRotSpeed);
            });
            getXRotD().ifPresent(xRotD -> {
                this.mob.setXRot(rotateTowards(this.mob.getXRot(), xRotD.floatValue() + 10.0f, this.xMaxRotAngle));
            });
        } else {
            if (this.mob.getNavigation().isDone()) {
                this.mob.setXRot(rotateTowards(this.mob.getXRot(), 0.0f, 5.0f));
            }
            this.mob.yHeadRot = rotateTowards(this.mob.yHeadRot, this.mob.yBodyRot, this.yMaxRotSpeed);
        }
        float headDiffBody = Mth.wrapDegrees(this.mob.yHeadRot - this.mob.yBodyRot);
        if (headDiffBody < (-this.maxYRotFromCenter)) {
            this.mob.yBodyRot -= 4.0f;
        } else if (headDiffBody > this.maxYRotFromCenter) {
            this.mob.yBodyRot += 4.0f;
        }
    }
}
