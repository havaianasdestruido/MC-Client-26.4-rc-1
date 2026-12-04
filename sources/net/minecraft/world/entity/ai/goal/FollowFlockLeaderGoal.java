package net.minecraft.world.entity.ai.goal;

import com.mojang.datafixers.DataFixUtils;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/FollowFlockLeaderGoal.class */
public class FollowFlockLeaderGoal extends Goal {
    private static final int INTERVAL_TICKS = 200;
    private final AbstractSchoolingFish mob;
    private int timeToRecalcPath;
    private int nextStartTick;

    public FollowFlockLeaderGoal(final AbstractSchoolingFish mob) {
        this.mob = mob;
        this.nextStartTick = nextStartTick(mob);
    }

    protected int nextStartTick(final AbstractSchoolingFish mob) {
        return reducedTickDelay(200 + (mob.getRandom().nextInt(200) % 20));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.mob.hasFollowers()) {
            return false;
        }
        if (this.mob.isFollower()) {
            return true;
        }
        if (this.nextStartTick > 0) {
            this.nextStartTick--;
            return false;
        }
        this.nextStartTick = nextStartTick(this.mob);
        Predicate<AbstractSchoolingFish> predicate = fish -> {
            return fish.canBeFollowed() || !fish.isFollower();
        };
        List<? extends AbstractSchoolingFish> leadersWithSpaceOrNotFollowers = this.mob.level().getEntitiesOfClass(this.mob.getClass(), this.mob.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), predicate);
        AbstractSchoolingFish leader = (AbstractSchoolingFish) DataFixUtils.orElse(leadersWithSpaceOrNotFollowers.stream().filter((v0) -> {
            return v0.canBeFollowed();
        }).findAny(), this.mob);
        leader.addFollowers(leadersWithSpaceOrNotFollowers.stream().filter(fish2 -> {
            return !fish2.isFollower();
        }));
        return this.mob.isFollower();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.mob.isFollower() && this.mob.inRangeOfLeader();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.timeToRecalcPath = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.mob.stopFollowing();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        int i = this.timeToRecalcPath - 1;
        this.timeToRecalcPath = i;
        if (i > 0) {
            return;
        }
        this.timeToRecalcPath = adjustedTickDelay(10);
        this.mob.pathToLeader();
    }
}
