package net.minecraft.world.entity.ai.control;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/StandardLookControl.class */
public class StandardLookControl implements LookControl {
    protected final Mob mob;
    protected float yMaxRotSpeed;
    protected float xMaxRotAngle;
    protected int lookAtCooldown;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;

    public StandardLookControl(final Mob mob) {
        this.mob = mob;
    }

    @Override // net.minecraft.world.entity.ai.control.LookControl
    public void setLookAt(final double x, final double y, final double z) {
        setLookAt(x, y, z, this.mob.getHeadRotSpeed(), this.mob.getMaxHeadXRot());
    }

    @Override // net.minecraft.world.entity.ai.control.LookControl
    public void setLookAt(final double x, final double y, final double z, final float yMaxRotSpeed, final float xMaxRotAngle) {
        this.wantedX = x;
        this.wantedY = y;
        this.wantedZ = z;
        this.yMaxRotSpeed = yMaxRotSpeed;
        this.xMaxRotAngle = xMaxRotAngle;
        this.lookAtCooldown = 2;
    }

    @Override // net.minecraft.world.entity.ai.control.LookControl
    public void tick() {
        if (resetXRotOnTick()) {
            this.mob.setXRot(0.0f);
        }
        if (this.lookAtCooldown > 0) {
            this.lookAtCooldown--;
            getYRotD().ifPresent(yRotD -> {
                this.mob.yHeadRot = rotateTowards(this.mob.yHeadRot, yRotD.floatValue(), this.yMaxRotSpeed);
            });
            getXRotD().ifPresent(xRotD -> {
                this.mob.setXRot(rotateTowards(this.mob.getXRot(), xRotD.floatValue(), this.xMaxRotAngle));
            });
        } else {
            this.mob.yHeadRot = rotateTowards(this.mob.yHeadRot, this.mob.yBodyRot, 10.0f);
        }
        clampHeadRotationToBody();
    }

    protected void clampHeadRotationToBody() {
        if (!this.mob.getNavigation().isDone()) {
            this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, this.mob.getMaxHeadYRot());
        }
    }

    protected boolean resetXRotOnTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.control.LookControl
    public boolean isLookingAtTarget() {
        return this.lookAtCooldown > 0;
    }

    @Override // net.minecraft.world.entity.ai.control.LookControl
    public Vec3 getWantedPosition() {
        return new Vec3(this.wantedX, this.wantedY, this.wantedZ);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Optional<Float> getXRotD() {
        double xd = this.wantedX - this.mob.getX();
        double yd = this.wantedY - this.mob.getEyeY();
        double zd = this.wantedZ - this.mob.getZ();
        double sd = Math.sqrt((xd * xd) + (zd * zd));
        return (Math.abs(yd) > 9.999999747378752E-6d || Math.abs(sd) > 9.999999747378752E-6d) ? Optional.of(Float.valueOf((float) (-(Mth.atan2(yd, sd) * 57.2957763671875d)))) : Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Optional<Float> getYRotD() {
        double xd = this.wantedX - this.mob.getX();
        double zd = this.wantedZ - this.mob.getZ();
        return (Math.abs(zd) > 9.999999747378752E-6d || Math.abs(xd) > 9.999999747378752E-6d) ? Optional.of(Float.valueOf(((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f)) : Optional.empty();
    }
}
