package net.minecraft.world.entity.ai.goal;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/LeapAtTargetGoal.class */
public class LeapAtTargetGoal extends Goal {
    private final Mob mob;
    private LivingEntity target;
    private final float yd;

    public LeapAtTargetGoal(final Mob mob, final float yd) {
        this.mob = mob;
        this.yd = yd;
        setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.mob.hasControllingPassenger()) {
            return false;
        }
        this.target = this.mob.getTarget();
        if (this.target == null) {
            return false;
        }
        double d = this.mob.distanceToSqr(this.target);
        if (d < 4.0d || d > 16.0d || !this.mob.onGround() || this.mob.getRandom().nextInt(reducedTickDelay(5)) != 0) {
            return false;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return !this.mob.onGround();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        Vec3 movement = this.mob.getDeltaMovement();
        Vec3 delta = new Vec3(this.target.getX() - this.mob.getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.target.getZ() - this.mob.getZ());
        if (delta.lengthSqr() > 1.0E-7d) {
            delta = delta.normalize().scale(0.4d).add(movement.scale(0.2d));
        }
        this.mob.setDeltaMovement(delta.x, this.yd, delta.z);
    }
}
