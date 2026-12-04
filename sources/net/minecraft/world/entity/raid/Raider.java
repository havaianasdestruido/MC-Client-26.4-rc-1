package net.minecraft.world.entity.raid;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PathfindToRaidGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/raid/Raider.class */
public abstract class Raider extends PatrollingMonster {
    protected static final EntityDataAccessor<Boolean> IS_CELEBRATING = SynchedEntityData.defineId(Raider.class, EntityDataSerializers.BOOLEAN);
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> {
        return !e.hasPickUpDelay() && e.isAlive() && ItemStack.matches(e.getItem(), Raid.getOminousBannerInstance(e.registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN)));
    };
    private static final int DEFAULT_WAVE = 0;
    private static final boolean DEFAULT_CAN_JOIN_RAID = false;
    protected Raid raid;
    private int wave;
    private boolean canJoinRaid;
    private int ticksOutsideRaid;

    public abstract void applyRaidBuffs(final ServerLevel level, final int wave, final boolean isCaptain);

    public abstract SoundEvent getCelebrateSound();

    /* JADX INFO: Access modifiers changed from: protected */
    public Raider(final EntityType<? extends Raider> type, final Level level) {
        super(type, level);
        this.wave = 0;
        this.canJoinRaid = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new ObtainRaidLeaderBannerGoal(this, this));
        this.goalSelector.addGoal(3, new PathfindToRaidGoal(this));
        this.goalSelector.addGoal(4, new RaiderMoveThroughVillageGoal(this, 1.0499999523162842d, 1));
        this.goalSelector.addGoal(5, new RaiderCelebration(this, this));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(IS_CELEBRATING, false);
    }

    public boolean canJoinRaid() {
        return this.canJoinRaid;
    }

    public void setCanJoinRaid(final boolean canJoinRaid) {
        this.canJoinRaid = canJoinRaid;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        Raid nearbyRaid;
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (isAlive()) {
                Raid currentRaid = getCurrentRaid();
                if (canJoinRaid()) {
                    if (currentRaid == null) {
                        if (level().getGameTime() % 20 == 0 && (nearbyRaid = level2.getRaidAt(blockPosition())) != null && Raids.canJoinRaid(this)) {
                            nearbyRaid.joinRaid(level2, nearbyRaid.getGroupsSpawned(), this, null, true);
                        }
                    } else {
                        LivingEntity target = getTarget();
                        if (target != null && (target.is((LivingEntity) EntityTypes.PLAYER) || target.is((LivingEntity) EntityTypes.IRON_GOLEM))) {
                            this.noActionTime = 0;
                        }
                    }
                }
            }
        }
        super.aiStep();
    }

    @Override // net.minecraft.world.entity.monster.Monster
    protected void updateNoActionTime() {
        this.noActionTime += 2;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Entity killer = source.getEntity();
            Raid raidWhenKilled = getCurrentRaid();
            if (raidWhenKilled != null) {
                if (isPatrolLeader()) {
                    raidWhenKilled.removeLeader(getWave());
                }
                if (killer != null && killer.is((Entity) EntityTypes.PLAYER)) {
                    raidWhenKilled.addHeroOfTheVillage(killer);
                }
                raidWhenKilled.removeFromRaid(serverLevel, this, false);
            }
        }
        super.die(source);
    }

    @Override // net.minecraft.world.entity.monster.PatrollingMonster
    public boolean canJoinPatrol() {
        return !hasActiveRaid();
    }

    public void setCurrentRaid(final Raid raid) {
        this.raid = raid;
    }

    public Raid getCurrentRaid() {
        return this.raid;
    }

    public boolean isCaptain() {
        ItemStack banner = getItemBySlot(EquipmentSlot.HEAD);
        boolean hasCaptainBanner = !banner.isEmpty() && ItemStack.matches(banner, Raid.getOminousBannerInstance(registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN)));
        boolean patrolLeader = isPatrolLeader();
        return hasCaptainBanner && patrolLeader;
    }

    public boolean hasRaid() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            return (getCurrentRaid() == null && serverLevel.getRaidAt(blockPosition()) == null) ? false : true;
        }
        return false;
    }

    public boolean hasActiveRaid() {
        return getCurrentRaid() != null && getCurrentRaid().isActive();
    }

    public void setWave(final int wave) {
        this.wave = wave;
    }

    public int getWave() {
        return this.wave;
    }

    public boolean isCelebrating() {
        return ((Boolean) this.entityData.get(IS_CELEBRATING)).booleanValue();
    }

    public void setCelebrating(final boolean celebrating) {
        this.entityData.set(IS_CELEBRATING, Boolean.valueOf(celebrating));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Wave", this.wave);
        output.putBoolean("CanJoinRaid", this.canJoinRaid);
        if (this.raid != null) {
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                level2.getRaids().getId(this.raid).ifPresent(id -> {
                    output.putInt("RaidId", id);
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.wave = input.getIntOr("Wave", 0);
        this.canJoinRaid = input.getBooleanOr("CanJoinRaid", false);
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            input.getInt("RaidId").ifPresent(raidId -> {
                this.raid = level2.getRaids().get(raidId.intValue());
                if (this.raid != null) {
                    this.raid.addWaveMob(level2, this.wave, this, false);
                    if (isPatrolLeader()) {
                        this.raid.setLeader(this.wave, this);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        boolean hasRaidLeader = hasActiveRaid() && getCurrentRaid().getLeader(getWave()) != null;
        if (hasActiveRaid() && !hasRaidLeader && ItemStack.matches(itemStack, Raid.getOminousBannerInstance(registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN)))) {
            EquipmentSlot slot = EquipmentSlot.HEAD;
            ItemStack current = getItemBySlot(slot);
            double dropChance = getDropChances().byEquipment(slot);
            if (!current.isEmpty() && Math.max(this.random.nextFloat() - 0.1f, 0.0f) < dropChance) {
                spawnAtLocation(level, current);
            }
            onItemPickup(entity);
            setItemSlot(slot, itemStack);
            take(entity, itemStack.getCount());
            entity.discard();
            getCurrentRaid().setLeader(getWave(), this);
            setPatrolLeader(true);
            return;
        }
        super.pickUpItem(level, entity);
    }

    @Override // net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        if (getCurrentRaid() == null) {
            return super.removeWhenFarAway(distSqr);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || getCurrentRaid() != null;
    }

    public int getTicksOutsideRaid() {
        return this.ticksOutsideRaid;
    }

    public void setTicksOutsideRaid(final int ticksOutsideRaid) {
        this.ticksOutsideRaid = ticksOutsideRaid;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (hasActiveRaid()) {
            getCurrentRaid().updateBossbar();
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.monster.PatrollingMonster, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        setCanJoinRaid((is((Raider) EntityTypes.WITCH) && spawnReason == EntitySpawnReason.NATURAL) ? false : true);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/raid/Raider$ObtainRaidLeaderBannerGoal.class */
    public class ObtainRaidLeaderBannerGoal<T extends Raider> extends Goal {
        private final T mob;
        private Int2LongOpenHashMap unreachableBannerCache;
        private Path pathToBanner;
        private ItemEntity pursuedBannerItemEntity;
        final /* synthetic */ Raider this$0;

        public ObtainRaidLeaderBannerGoal(final Raider this$0, final T mob) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.unreachableBannerCache = new Int2LongOpenHashMap();
            this.mob = mob;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (cannotPickUpBanner()) {
                return false;
            }
            Int2LongOpenHashMap tempCache = new Int2LongOpenHashMap();
            double followRange = this.this$0.getAttributeValue(Attributes.FOLLOW_RANGE);
            List<ItemEntity> items = this.mob.level().getEntitiesOfClass(ItemEntity.class, this.mob.getBoundingBox().inflate(followRange, 8.0d, followRange), Raider.ALLOWED_ITEMS);
            for (ItemEntity banner : items) {
                long unreachableUntilTime = this.unreachableBannerCache.getOrDefault(banner.getId(), Long.MIN_VALUE);
                if (this.this$0.level().getGameTime() < unreachableUntilTime) {
                    tempCache.put(banner.getId(), unreachableUntilTime);
                } else {
                    Path path = this.mob.getNavigation().createPath(banner, 1);
                    if (path != null && path.canReach()) {
                        this.pathToBanner = path;
                        this.pursuedBannerItemEntity = banner;
                        return true;
                    }
                    tempCache.put(banner.getId(), this.this$0.level().getGameTime() + 600);
                }
            }
            this.unreachableBannerCache = tempCache;
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (this.pursuedBannerItemEntity == null || this.pathToBanner == null || this.pursuedBannerItemEntity.isRemoved() || this.pathToBanner.isDone() || cannotPickUpBanner()) {
                return false;
            }
            return true;
        }

        private boolean cannotPickUpBanner() {
            if (!this.mob.hasActiveRaid() || this.mob.getCurrentRaid().isOver() || !this.mob.canBeLeader() || ItemStack.matches(this.mob.getItemBySlot(EquipmentSlot.HEAD), Raid.getOminousBannerInstance(this.mob.registryAccess().lookupOrThrow((ResourceKey) Registries.BANNER_PATTERN)))) {
                return true;
            }
            Raider leader = this.this$0.raid.getLeader(this.mob.getWave());
            if (leader != null && leader.isAlive()) {
                return true;
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.mob.getNavigation().moveTo(this.pathToBanner, 1.149999976158142d);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.pathToBanner = null;
            this.pursuedBannerItemEntity = null;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.pursuedBannerItemEntity != null && this.pursuedBannerItemEntity.closerThan(this.mob, 1.414d)) {
                this.mob.pickUpItem(getServerLevel(this.this$0.level()), this.pursuedBannerItemEntity);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/raid/Raider$RaiderCelebration.class */
    public class RaiderCelebration extends Goal {
        private final Raider mob;
        final /* synthetic */ Raider this$0;

        public RaiderCelebration(final Raider this$0, final Raider mob) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.mob = mob;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            Raid currentRaid = this.mob.getCurrentRaid();
            return this.mob.isAlive() && this.mob.getTarget() == null && currentRaid != null && currentRaid.isLoss();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.mob.setCelebrating(true);
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.mob.setCelebrating(false);
            super.stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (!this.mob.isSilent() && this.mob.random.nextInt(adjustedTickDelay(100)) == 0) {
                this.this$0.makeSound(this.this$0.getCelebrateSound());
            }
            if (!this.mob.isPassenger() && this.mob.random.nextInt(adjustedTickDelay(50)) == 0) {
                this.mob.getJumpControl().jump();
            }
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/raid/Raider$HoldGroundAttackGoal.class */
    protected static class HoldGroundAttackGoal extends Goal {
        private final Raider mob;
        private final float hostileRadiusSqr;
        public final TargetingConditions shoutTargeting = TargetingConditions.forNonCombat().range(8.0d).ignoreLineOfSight().ignoreInvisibilityTesting();

        public HoldGroundAttackGoal(final AbstractIllager mob, final float hostileRadius) {
            this.mob = mob;
            this.hostileRadiusSqr = hostileRadius * hostileRadius;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity lastHurtByMob = this.mob.getLastHurtByMob();
            return this.mob.getCurrentRaid() == null && this.mob.isPatrolling() && this.mob.getTarget() != null && !this.mob.isAggressive() && (lastHurtByMob == null || !lastHurtByMob.is((LivingEntity) EntityTypes.PLAYER));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.mob.getNavigation().stop();
            List<Raider> nearbyEntities = getServerLevel(this.mob).getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0d, 8.0d, 8.0d));
            for (Raider entity : nearbyEntities) {
                entity.setTarget(this.mob.getTarget());
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            LivingEntity target = this.mob.getTarget();
            if (target != null) {
                List<Raider> nearbyEntities = getServerLevel(this.mob).getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0d, 8.0d, 8.0d));
                for (Raider entity : nearbyEntities) {
                    entity.setTarget(target);
                    entity.setAggressive(true);
                }
                this.mob.setAggressive(true);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.mob.getTarget();
            if (target == null) {
                return;
            }
            if (this.mob.distanceToSqr(target) > this.hostileRadiusSqr) {
                this.mob.getLookControl().setLookAt(target, 30.0f, 30.0f);
                if (this.mob.random.nextInt(50) == 0) {
                    this.mob.playAmbientSound();
                }
            } else {
                this.mob.setAggressive(true);
            }
            super.tick();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/raid/Raider$RaiderMoveThroughVillageGoal.class */
    public static class RaiderMoveThroughVillageGoal extends Goal {
        private final Raider raider;
        private final double speedModifier;
        private BlockPos poiPos;
        private final List<BlockPos> visited = new ArrayList();
        private final int distanceToPoi;
        private boolean stuck;

        public RaiderMoveThroughVillageGoal(final Raider mob, final double speedModifier, final int distanceToPoi) {
            this.raider = mob;
            this.speedModifier = speedModifier;
            this.distanceToPoi = distanceToPoi;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            updateVisited();
            return isValidRaid() && hasSuitablePoi() && this.raider.getTarget() == null;
        }

        private boolean isValidRaid() {
            return this.raider.hasActiveRaid() && !this.raider.getCurrentRaid().isOver();
        }

        private boolean hasSuitablePoi() {
            ServerLevel level = (ServerLevel) this.raider.level();
            BlockPos pos = this.raider.blockPosition();
            Optional<BlockPos> homePos = level.getPoiManager().getRandom(p -> {
                return p.is(PoiTypeIds.HOME);
            }, this::hasNotVisited, PoiManager.Occupancy.ANY, pos, 48, this.raider.random);
            if (homePos.isEmpty()) {
                return false;
            }
            this.poiPos = homePos.get().immutable();
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return (this.raider.getNavigation().isDone() || this.raider.getTarget() != null || this.poiPos.closerToCenterThan(this.raider.position(), (double) (this.raider.getBbWidth() + ((float) this.distanceToPoi))) || this.stuck) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            if (this.poiPos.closerToCenterThan(this.raider.position(), this.distanceToPoi)) {
                this.visited.add(this.poiPos);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.raider.setNoActionTime(0);
            this.raider.getNavigation().moveTo(this.poiPos.getX(), this.poiPos.getY(), this.poiPos.getZ(), this.speedModifier);
            this.stuck = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.raider.getNavigation().isDone()) {
                Vec3 poiVec = Vec3.atBottomCenterOf(this.poiPos);
                Vec3 nextPos = DefaultRandomPos.getPosTowards(this.raider, 16, 7, poiVec, 0.3141592741012573d);
                if (nextPos == null) {
                    nextPos = DefaultRandomPos.getPosTowards(this.raider, 8, 7, poiVec, 1.5707963705062866d);
                }
                if (nextPos == null) {
                    this.stuck = true;
                } else {
                    this.raider.getNavigation().moveTo(nextPos.x, nextPos.y, nextPos.z, this.speedModifier);
                }
            }
        }

        private boolean hasNotVisited(final BlockPos poi) {
            for (BlockPos visitedPoi : this.visited) {
                if (Objects.equals(poi, visitedPoi)) {
                    return false;
                }
            }
            return true;
        }

        private void updateVisited() {
            if (this.visited.size() > 2) {
                this.visited.remove(0);
            }
        }
    }
}
