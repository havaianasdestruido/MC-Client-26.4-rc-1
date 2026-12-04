package net.minecraft.world.entity.ai.control;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/SmoothSwimmingMoveControl.class */
public class SmoothSwimmingMoveControl<T extends Mob> extends MoveControl<T> {
    private static final float FULL_SPEED_TURN_THRESHOLD = 10.0f;
    private static final float STOP_TURN_THRESHOLD = 60.0f;
    private final int maxTurnX;
    private final int maxTurnY;
    private final float inWaterSpeedModifier;
    private final float outsideWaterSpeedModifier;
    private final boolean applyGravity;

    public SmoothSwimmingMoveControl(final T mob, final int maxTurnX, final int maxTurnY, final float inWaterSpeedModifier, final float outsideWaterSpeedModifier, final boolean applyGravity) {
        super(mob);
        this.maxTurnX = maxTurnX;
        this.maxTurnY = maxTurnY;
        this.inWaterSpeedModifier = inWaterSpeedModifier;
        this.outsideWaterSpeedModifier = outsideWaterSpeedModifier;
        this.applyGravity = applyGravity;
    }

    @Override // net.minecraft.world.entity.ai.control.MoveControl
    public void tick() {
        if (this.applyGravity && this.mob.isInWater()) {
            this.mob.addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        if (this.operation != MoveControl.Operation.MOVE_TO || this.mob.getNavigation().isDone()) {
            this.mob.setSpeed(0.0f);
            this.mob.setXxa(0.0f);
            this.mob.setYya(0.0f);
            this.mob.setZza(0.0f);
            return;
        }
        double xd = this.wantedX - this.mob.getX();
        double yd = this.wantedY - this.mob.getY();
        double zd = this.wantedZ - this.mob.getZ();
        double dd = (xd * xd) + (yd * yd) + (zd * zd);
        if (dd < 2.500000277905201E-7d) {
            this.mob.setZza(0.0f);
            return;
        }
        float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
        this.mob.setYRot(rotlerp(this.mob.getYRot(), yRotD, this.maxTurnY));
        this.mob.yBodyRot = this.mob.getYRot();
        this.mob.yHeadRot = this.mob.getYRot();
        float speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if (this.mob.isInWater()) {
            this.mob.setSpeed(speed * this.inWaterSpeedModifier);
            double sqrt = Math.sqrt((xd * xd) + (zd * zd));
            if (Math.abs(yd) > 9.999999747378752E-6d || Math.abs(sqrt) > 9.999999747378752E-6d) {
                float xRotD = -((float) (Mth.atan2(yd, sqrt) * 57.2957763671875d));
                this.mob.setXRot(rotateTowards(this.mob.getXRot(), Math.clamp(Mth.wrapDegrees(xRotD), -this.maxTurnX, this.maxTurnX), 5.0f));
            }
            float cos = Mth.cos(this.mob.getXRot() * 0.017453292f);
            float sin = Mth.sin(this.mob.getXRot() * 0.017453292f);
            this.mob.zza = cos * speed;
            this.mob.yya = (-sin) * speed;
            return;
        }
        float leftToTurn = Math.abs(Mth.wrapDegrees(this.mob.getYRot() - yRotD));
        float turningSpeedFactor = getTurningSpeedFactor(leftToTurn);
        this.mob.setSpeed(speed * this.outsideWaterSpeedModifier * turningSpeedFactor);
    }

    private static float getTurningSpeedFactor(final float leftToTurn) {
        return 1.0f - Math.clamp((leftToTurn - 10.0f) / 50.0f, 0.0f, 1.0f);
    }
}
