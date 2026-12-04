package net.minecraft.world.entity.animal.fish;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/AbstractSchoolingFish.class */
public abstract class AbstractSchoolingFish extends AbstractFish {
    private AbstractSchoolingFish leader;
    private int schoolSize;

    public AbstractSchoolingFish(final EntityType<? extends AbstractSchoolingFish> type, final Level level) {
        super(type, level);
        this.schoolSize = 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(5, new FollowFlockLeaderGoal(this));
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob
    public int getMaxSpawnClusterSize() {
        return getMaxSchoolSize();
    }

    public int getMaxSchoolSize() {
        return super.getMaxSpawnClusterSize();
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish
    protected boolean canRandomSwim() {
        return !isFollower();
    }

    public boolean isFollower() {
        return this.leader != null && this.leader.isAlive();
    }

    public AbstractSchoolingFish startFollowing(final AbstractSchoolingFish leader) {
        this.leader = leader;
        leader.addFollower();
        return leader;
    }

    public void stopFollowing() {
        this.leader.removeFollower();
        this.leader = null;
    }

    private void addFollower() {
        this.schoolSize++;
    }

    private void removeFollower() {
        this.schoolSize--;
    }

    public boolean canBeFollowed() {
        return hasFollowers() && this.schoolSize < getMaxSchoolSize();
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (hasFollowers() && level().getRandom().nextInt(200) == 1) {
            List<? extends AbstractFish> neighbors = level().getEntitiesOfClass(getClass(), getBoundingBox().inflate(8.0d, 8.0d, 8.0d));
            if (neighbors.size() <= 1) {
                this.schoolSize = 1;
            }
        }
    }

    public boolean hasFollowers() {
        return this.schoolSize > 1;
    }

    public boolean inRangeOfLeader() {
        return distanceToSqr(this.leader) <= 121.0d;
    }

    public void pathToLeader() {
        if (isFollower()) {
            getNavigation().moveTo(this.leader, 1.0d);
        }
    }

    public void addFollowers(final Stream<? extends AbstractSchoolingFish> abstractSchoolingFishStream) {
        abstractSchoolingFishStream.limit(getMaxSchoolSize() - this.schoolSize).filter(f -> {
            return f != this;
        }).forEach(otherFish -> {
            otherFish.startFollowing(this);
        });
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        if (groupData == null) {
            groupData = new SchoolSpawnGroupData(this);
        } else {
            startFollowing(((SchoolSpawnGroupData) groupData).leader);
        }
        return groupData;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/AbstractSchoolingFish$SchoolSpawnGroupData.class */
    public static class SchoolSpawnGroupData implements SpawnGroupData {
        public final AbstractSchoolingFish leader;

        public SchoolSpawnGroupData(final AbstractSchoolingFish leader) {
            this.leader = leader;
        }
    }
}
