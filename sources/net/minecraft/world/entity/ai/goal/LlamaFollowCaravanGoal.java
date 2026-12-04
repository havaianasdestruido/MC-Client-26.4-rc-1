package net.minecraft.world.entity.ai.goal;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/LlamaFollowCaravanGoal.class */
public class LlamaFollowCaravanGoal extends Goal {
    public final Llama llama;
    private double speedModifier;
    private static final int CARAVAN_LIMIT = 8;
    private int distCheckCounter;

    public LlamaFollowCaravanGoal(final Llama llama, final double speedModifier) {
        this.llama = llama;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.llama.isLeashed() || this.llama.inCaravan()) {
            return false;
        }
        List<Entity> llamas = this.llama.level().getEntities(this.llama, this.llama.getBoundingBox().inflate(9.0d, 4.0d, 9.0d), e -> {
            return e.is((Entity) EntityTypes.LLAMA) || e.is((Entity) EntityTypes.TRADER_LLAMA);
        });
        Llama closest = null;
        double closestDistSquare = Double.MAX_VALUE;
        for (Entity entity : llamas) {
            Llama candidate = (Llama) entity;
            if (candidate.inCaravan() && !candidate.hasCaravanTail()) {
                double distSquare = this.llama.distanceToSqr(candidate);
                if (distSquare <= closestDistSquare) {
                    closestDistSquare = distSquare;
                    closest = candidate;
                }
            }
        }
        if (closest == null) {
            for (Entity entity2 : llamas) {
                Llama candidate2 = (Llama) entity2;
                if (candidate2.isLeashed() && !candidate2.hasCaravanTail()) {
                    double distSquare2 = this.llama.distanceToSqr(candidate2);
                    if (distSquare2 <= closestDistSquare) {
                        closestDistSquare = distSquare2;
                        closest = candidate2;
                    }
                }
            }
        }
        if (closest == null || closestDistSquare < 4.0d) {
            return false;
        }
        if (!closest.isLeashed() && !firstIsLeashed(closest, 1)) {
            return false;
        }
        this.llama.joinCaravan(closest);
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        if (!this.llama.inCaravan() || !this.llama.getCaravanHead().isAlive() || !firstIsLeashed(this.llama, 0)) {
            return false;
        }
        double distSqr = this.llama.distanceToSqr(this.llama.getCaravanHead());
        if (distSqr > 676.0d) {
            if (this.speedModifier <= 3.0d) {
                this.speedModifier *= 1.2d;
                this.distCheckCounter = reducedTickDelay(40);
                return true;
            } else if (this.distCheckCounter == 0) {
                return false;
            }
        }
        if (this.distCheckCounter > 0) {
            this.distCheckCounter--;
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.llama.leaveCaravan();
        this.speedModifier = 2.1d;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        if (!this.llama.inCaravan() || (this.llama.getLeashHolder() instanceof LeashFenceKnotEntity)) {
            return;
        }
        Llama follows = this.llama.getCaravanHead();
        double distanceTo = this.llama.distanceTo(follows);
        Vec3 delta = new Vec3(follows.getX() - this.llama.getX(), follows.getY() - this.llama.getY(), follows.getZ() - this.llama.getZ()).normalize().scale(Math.max(distanceTo - 2.0d, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        this.llama.getNavigation().moveTo(this.llama.getX() + delta.x, this.llama.getY() + delta.y, this.llama.getZ() + delta.z, this.speedModifier);
    }

    private boolean firstIsLeashed(final Llama currentMob, int counter) {
        if (counter <= 8 && currentMob.inCaravan()) {
            if (currentMob.getCaravanHead().isLeashed()) {
                return true;
            }
            return firstIsLeashed(currentMob.getCaravanHead(), counter + 1);
        }
        return false;
    }
}
