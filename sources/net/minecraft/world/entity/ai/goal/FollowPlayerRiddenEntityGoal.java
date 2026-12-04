package net.minecraft.world.entity.ai.goal;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/FollowPlayerRiddenEntityGoal.class */
public class FollowPlayerRiddenEntityGoal extends Goal {
    private int timeToRecalcPath;
    private final PathfinderMob mob;
    private final Class<? extends Entity> entityTypeToFollow;
    private Player following;
    private FollowEntityGoal currentGoal;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/FollowPlayerRiddenEntityGoal$FollowEntityGoal.class */
    private enum FollowEntityGoal {
        GO_TO_ENTITY,
        GO_IN_ENTITY_DIRECTION
    }

    public FollowPlayerRiddenEntityGoal(final PathfinderMob mob, final Class<? extends Entity> entityTypeToFollow) {
        this.mob = mob;
        this.entityTypeToFollow = entityTypeToFollow;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.following != null && this.following.hasMovedHorizontallyRecently()) {
            return true;
        }
        List<? extends Entity> entities = this.mob.level().getEntitiesOfClass(this.entityTypeToFollow, this.mob.getBoundingBox().inflate(5.0d));
        for (Entity entity : entities) {
            LivingEntity controllingPassenger = entity.getControllingPassenger();
            if (controllingPassenger instanceof Player) {
                Player controllingPlayer = (Player) controllingPassenger;
                if (controllingPlayer.hasMovedHorizontallyRecently()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean isInterruptable() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.following != null && this.following.isPassenger() && this.following.hasMovedHorizontallyRecently();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        List<? extends Entity> entities = this.mob.level().getEntitiesOfClass(this.entityTypeToFollow, this.mob.getBoundingBox().inflate(5.0d));
        Iterator<? extends Entity> it = entities.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Entity entity = (Entity) it.next();
            LivingEntity controllingPassenger = entity.getControllingPassenger();
            if (controllingPassenger instanceof Player) {
                Player player = (Player) controllingPassenger;
                this.following = player;
                break;
            }
        }
        this.timeToRecalcPath = 0;
        this.currentGoal = FollowEntityGoal.GO_TO_ENTITY;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.following = null;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        float speed = this.currentGoal == FollowEntityGoal.GO_IN_ENTITY_DIRECTION ? 0.01f : 0.015f;
        this.mob.moveRelative(speed, new Vec3(this.mob.xxa, this.mob.yya, this.mob.zza));
        this.mob.move(MoverType.SELF, this.mob.getDeltaMovement());
        int i = this.timeToRecalcPath - 1;
        this.timeToRecalcPath = i;
        if (i > 0) {
            return;
        }
        this.timeToRecalcPath = adjustedTickDelay(10);
        if (this.currentGoal == FollowEntityGoal.GO_TO_ENTITY) {
            BlockPos behindEntityPos = this.following.blockPosition().relative(this.following.getDirection().getOpposite()).offset(0, -1, 0);
            this.mob.getNavigation().moveTo(behindEntityPos.getX(), behindEntityPos.getY(), behindEntityPos.getZ(), 1.0d);
            if (this.mob.distanceTo(this.following) < 4.0f) {
                this.timeToRecalcPath = 0;
                this.currentGoal = FollowEntityGoal.GO_IN_ENTITY_DIRECTION;
            }
        } else if (this.currentGoal == FollowEntityGoal.GO_IN_ENTITY_DIRECTION) {
            Direction direction = this.following.getMotionDirection();
            BlockPos goTo = this.following.blockPosition().relative(direction, 10);
            this.mob.getNavigation().moveTo(goTo.getX(), goTo.getY() - 1, goTo.getZ(), 1.0d);
            if (this.mob.distanceTo(this.following) > 12.0f) {
                this.timeToRecalcPath = 0;
                this.currentGoal = FollowEntityGoal.GO_TO_ENTITY;
            }
        }
    }
}
