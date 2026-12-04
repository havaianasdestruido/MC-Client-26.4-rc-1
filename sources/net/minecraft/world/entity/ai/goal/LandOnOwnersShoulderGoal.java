package net.minecraft.world.entity.ai.goal;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.parrot.ShoulderRidingEntity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/LandOnOwnersShoulderGoal.class */
public class LandOnOwnersShoulderGoal extends Goal {
    private final ShoulderRidingEntity entity;
    private boolean isSittingOnShoulder;

    public LandOnOwnersShoulderGoal(final ShoulderRidingEntity entity) {
        this.entity = entity;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        LivingEntity owner = this.entity.getOwner();
        if (owner instanceof ServerPlayer) {
            ServerPlayer owner2 = (ServerPlayer) owner;
            boolean ownerThatCanBeSatOn = (owner2.isSpectator() || owner2.getAbilities().flying || owner2.isInWater() || owner2.isInPowderSnow) ? false : true;
            return !this.entity.isOrderedToSit() && ownerThatCanBeSatOn && this.entity.canSitOnShoulder();
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean isInterruptable() {
        return !this.isSittingOnShoulder;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.isSittingOnShoulder = false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        if (this.isSittingOnShoulder || this.entity.isInSittingPose() || this.entity.isLeashed()) {
            return;
        }
        LivingEntity owner = this.entity.getOwner();
        if (owner instanceof ServerPlayer) {
            ServerPlayer owner2 = (ServerPlayer) owner;
            if (this.entity.getBoundingBox().intersects(owner2.getBoundingBox())) {
                this.isSittingOnShoulder = this.entity.setEntityOnShoulder(owner2);
            }
        }
    }
}
