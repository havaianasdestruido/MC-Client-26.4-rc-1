package net.minecraft.world.entity.ai.control;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/FlyingMoveControl.class */
public class FlyingMoveControl<T extends Mob> extends MoveControl<T> {
    private final int maxTurn;
    private final boolean hoversInPlace;

    public FlyingMoveControl(final T mob, final int maxTurn, final boolean hoversInPlace) {
        super(mob);
        this.maxTurn = maxTurn;
        this.hoversInPlace = hoversInPlace;
    }

    @Override // net.minecraft.world.entity.ai.control.MoveControl
    public void tick() {
        float speed;
        if (this.operation == MoveControl.Operation.MOVE_TO) {
            this.operation = MoveControl.Operation.WAIT;
            this.mob.setNoGravity(true);
            double xd = this.wantedX - this.mob.getX();
            double yd = this.wantedY - this.mob.getY();
            double zd = this.wantedZ - this.mob.getZ();
            double dd = (xd * xd) + (yd * yd) + (zd * zd);
            if (dd < 2.500000277905201E-7d) {
                this.mob.setYya(0.0f);
                this.mob.setZza(0.0f);
                return;
            }
            float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
            this.mob.setYRot(rotlerp(this.mob.getYRot(), yRotD, 90.0f));
            if (this.mob.onGround()) {
                speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            } else {
                speed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.FLYING_SPEED));
            }
            this.mob.setSpeed(speed);
            double sd = Math.sqrt((xd * xd) + (zd * zd));
            if (Math.abs(yd) > 9.999999747378752E-6d || Math.abs(sd) > 9.999999747378752E-6d) {
                float xRotD = (float) (-(Mth.atan2(yd, sd) * 57.2957763671875d));
                this.mob.setXRot(rotlerp(this.mob.getXRot(), xRotD, this.maxTurn));
                this.mob.setYya(yd > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? speed : -speed);
                return;
            }
            return;
        }
        if (!this.hoversInPlace) {
            this.mob.setNoGravity(false);
        }
        this.mob.setYya(0.0f);
        this.mob.setZza(0.0f);
    }
}
