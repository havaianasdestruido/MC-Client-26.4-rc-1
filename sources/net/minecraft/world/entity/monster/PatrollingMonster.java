package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/PatrollingMonster.class */
public abstract class PatrollingMonster extends Monster {
    private static final boolean DEFAULT_PATROL_LEADER = false;
    private static final boolean DEFAULT_PATROLLING = false;
    private BlockPos patrolTarget;
    private boolean patrolLeader;
    private boolean patrolling;

    /* JADX INFO: Access modifiers changed from: protected */
    public PatrollingMonster(final EntityType<? extends PatrollingMonster> type, final Level level) {
        super(type, level);
        this.patrolLeader = false;
        this.patrolling = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new LongDistancePatrolGoal(this, 0.7d, 0.595d));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("patrol_target", BlockPos.CODEC, this.patrolTarget);
        output.putBoolean("PatrolLeader", this.patrolLeader);
        output.putBoolean("Patrolling", this.patrolling);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.patrolTarget = (BlockPos) input.read("patrol_target", BlockPos.CODEC).orElse(null);
        this.patrolLeader = input.getBooleanOr("PatrolLeader", false);
        this.patrolling = input.getBooleanOr("Patrolling", false);
    }

    public boolean canBeLeader() {
        return true;
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        if (spawnReason != EntitySpawnReason.PATROL && spawnReason != EntitySpawnReason.EVENT && spawnReason != EntitySpawnReason.STRUCTURE && level.getRandom().nextFloat() < 0.06f && canBeLeader()) {
            this.patrolLeader = true;
        }
        if (isPatrolLeader()) {
            setItemSlot(EquipmentSlot.HEAD, Raid.getOminousBannerInstance(registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN)));
            setDropChance(EquipmentSlot.HEAD, 2.0f);
        }
        if (spawnReason == EntitySpawnReason.PATROL) {
            this.patrolling = true;
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public static boolean checkPatrollingMonsterSpawnRules(final EntityType<? extends PatrollingMonster> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 8) {
            return false;
        }
        return checkAnyLightMonsterSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return !this.patrolling || distSqr > 16384.0d;
    }

    public void setPatrolTarget(final BlockPos target) {
        this.patrolTarget = target;
        this.patrolling = true;
    }

    public BlockPos getPatrolTarget() {
        return this.patrolTarget;
    }

    public boolean hasPatrolTarget() {
        return this.patrolTarget != null;
    }

    public void setPatrolLeader(final boolean isLeader) {
        this.patrolLeader = isLeader;
        this.patrolling = true;
    }

    public boolean isPatrolLeader() {
        return this.patrolLeader;
    }

    public boolean canJoinPatrol() {
        return true;
    }

    public void findPatrolTarget() {
        this.patrolTarget = blockPosition().offset((-500) + this.random.nextInt(1000), 0, (-500) + this.random.nextInt(1000));
        this.patrolling = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isPatrolling() {
        return this.patrolling;
    }

    protected void setPatrolling(final boolean value) {
        this.patrolling = value;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/PatrollingMonster$LongDistancePatrolGoal.class */
    public static class LongDistancePatrolGoal<T extends PatrollingMonster> extends Goal {
        private static final int NAVIGATION_FAILED_COOLDOWN = 200;
        private final T mob;
        private final double speedModifier;
        private final double leaderSpeedModifier;
        private long cooldownUntil = -1;

        public LongDistancePatrolGoal(final T mob, final double speedModifier, final double leaderSpeedModifier) {
            this.mob = mob;
            this.speedModifier = speedModifier;
            this.leaderSpeedModifier = leaderSpeedModifier;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            boolean isOnCooldown = this.mob.level().getGameTime() < this.cooldownUntil;
            return this.mob.isPatrolling() && this.mob.getTarget() == null && !this.mob.hasControllingPassenger() && this.mob.hasPatrolTarget() && !isOnCooldown;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            boolean patrolLeader = this.mob.isPatrolLeader();
            PathNavigation navigation = this.mob.getNavigation();
            if (navigation.isDone()) {
                List<PatrollingMonster> companions = findPatrolCompanions();
                if (this.mob.isPatrolling() && companions.isEmpty()) {
                    this.mob.setPatrolling(false);
                } else if (!patrolLeader || !this.mob.getPatrolTarget().closerToCenterThan(this.mob.position(), 10.0d)) {
                    Vec3 longDistanceTarget = Vec3.atBottomCenterOf(this.mob.getPatrolTarget());
                    Vec3 selfVector = this.mob.position();
                    Vec3 distance = selfVector.subtract(longDistanceTarget);
                    Vec3 moveTarget = distance.yRot(90.0f).scale(0.4d).add(longDistanceTarget).subtract(selfVector).normalize().scale(10.0d).add(selfVector);
                    BlockPos pathTarget = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(moveTarget));
                    if (!navigation.moveTo(pathTarget.getX(), pathTarget.getY(), pathTarget.getZ(), patrolLeader ? this.leaderSpeedModifier : this.speedModifier)) {
                        moveRandomly();
                        this.cooldownUntil = this.mob.level().getGameTime() + 200;
                    } else if (patrolLeader) {
                        for (PatrollingMonster companion : companions) {
                            companion.setPatrolTarget(pathTarget);
                        }
                    }
                } else {
                    this.mob.findPatrolTarget();
                }
            }
        }

        private List<PatrollingMonster> findPatrolCompanions() {
            return this.mob.level().getEntitiesOfClass(PatrollingMonster.class, this.mob.getBoundingBox().inflate(16.0d), mob -> {
                return mob.canJoinPatrol() && mob != this.mob;
            });
        }

        private boolean moveRandomly() {
            RandomSource random = this.mob.getRandom();
            BlockPos pathTarget = this.mob.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.mob.blockPosition().offset((-8) + random.nextInt(16), 0, (-8) + random.nextInt(16)));
            return this.mob.getNavigation().moveTo(pathTarget.getX(), pathTarget.getY(), pathTarget.getZ(), this.speedModifier);
        }
    }
}
