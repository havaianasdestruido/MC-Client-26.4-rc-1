package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/AgeableMob.class */
public abstract class AgeableMob extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> AGE_LOCKED = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
    public static final int BABY_START_AGE = -24000;
    public static final int AGE_LOCK_COOLDOWN_TICKS = 40;
    public static final float AGE_LOCK_DOWNWARDS_MOVING_PARTICLE_Y_OFFSET = 0.2f;
    private static final int FORCED_AGE_PARTICLE_TICKS = 40;
    protected static final int DEFAULT_AGE = 0;
    protected static final int DEFAULT_FORCED_AGE = 0;
    protected int age;
    protected int forcedAge;
    protected int forcedAgeTimer;
    protected int ageLockParticleTimer;

    public abstract AgeableMob getBreedOffspring(final ServerLevel level, AgeableMob partner);

    /* JADX INFO: Access modifiers changed from: protected */
    public AgeableMob(final EntityType<? extends AgeableMob> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.forcedAge = 0;
        this.ageLockParticleTimer = 0;
    }

    @Override // net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData == null) {
            groupData = new AgeableMobGroupData(true);
        }
        AgeableMobGroupData ageableMobGroupData = (AgeableMobGroupData) groupData;
        if (ageableMobGroupData.isShouldSpawnBaby() && ageableMobGroupData.getGroupSize() > 0 && level.getRandom().nextFloat() <= ageableMobGroupData.getBabySpawnChance()) {
            setAge(getBabyStartAge());
        }
        ageableMobGroupData.increaseGroupSizeByOne();
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemInHand = player.getItemInHand(hand);
        if (canUseGoldenDandelion(itemInHand, isBaby(), this.ageLockParticleTimer, this)) {
            setAgeLocked(this, this::isAgeLocked, player, itemInHand, mob -> {
                setAgeLockedData();
            });
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public static boolean canUseGoldenDandelion(final ItemStack itemInHand, final boolean isBaby, final int cooldown, final Mob mob) {
        return itemInHand.getItem() == Items.GOLDEN_DANDELION && isBaby && cooldown == 0 && !mob.is((TagKey) EntityTypeTags.CANNOT_BE_AGE_LOCKED);
    }

    private void setAgeLockedData() {
        setAgeLocked(!isAgeLocked());
        setAge(getBabyStartAge());
        this.ageLockParticleTimer = 40;
    }

    public static void setAgeLocked(final Mob mob, final Supplier<Boolean> isAgedLocked, final Player player, final ItemStack itemInHand, final Consumer<Mob> setAgeLockData) {
        setAgeLockData.accept(mob);
        itemInHand.consume(1, player);
        boolean isAgeLocked = isAgedLocked.get().booleanValue();
        if (isAgeLocked) {
            mob.setPersistenceRequired();
        }
        if (!mob.isSilent()) {
            mob.level().playSound((Entity) null, mob.blockPosition(), isAgeLocked ? SoundEvents.GOLDEN_DANDELION_USE : SoundEvents.GOLDEN_DANDELION_UNUSE, SoundSource.PLAYERS);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_BABY_ID, false);
        entityData.define(AGE_LOCKED, false);
    }

    public boolean canBreed() {
        return false;
    }

    public int getAge() {
        if (level().isClientSide()) {
            return ((Boolean) this.entityData.get(DATA_BABY_ID)).booleanValue() ? -1 : 1;
        }
        return this.age;
    }

    public void ageUp(final int seconds, final boolean forced) {
        int age = getAge();
        int age2 = age + (seconds * 20);
        if (age2 > 0) {
            age2 = 0;
        }
        int delta = age2 - age;
        setAge(age2);
        if (forced) {
            this.forcedAge += delta;
            if (this.forcedAgeTimer == 0) {
                this.forcedAgeTimer = 40;
            }
        }
        if (getAge() == 0) {
            setAge(this.forcedAge);
        }
    }

    public void ageUp(final int seconds) {
        ageUp(seconds, false);
    }

    public void setAge(final int newAge) {
        int oldAge = getAge();
        this.age = newAge;
        if ((oldAge < 0 && newAge >= 0) || (oldAge >= 0 && newAge < 0)) {
            this.entityData.set(DATA_BABY_ID, Boolean.valueOf(newAge < 0));
            ageBoundaryReached();
        }
    }

    public void setAgeLocked(final boolean locked) {
        this.entityData.set(AGE_LOCKED, Boolean.valueOf(locked));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (canBeABaby()) {
            output.putInt("Age", getAge());
            output.putInt("ForcedAge", this.forcedAge);
            output.putBoolean("AgeLocked", isAgeLocked());
        }
    }

    public boolean canBeABaby() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        if (canBeABaby()) {
            setAge(input.getIntOr("Age", 0));
            this.forcedAge = input.getIntOr("ForcedAge", 0);
            setAgeLocked(input.getBooleanOr("AgeLocked", false));
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_BABY_ID.equals(accessor)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (this.forcedAgeTimer > 0) {
                if (this.forcedAgeTimer % 4 == 0) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                this.forcedAgeTimer--;
            }
            if (isAlive()) {
                int age = getAge();
                if (canAgeUp()) {
                    setAge(age + 1);
                } else if (age > 0) {
                    setAge(age - 1);
                }
            }
        }
        this.ageLockParticleTimer = makeAgeLockedParticle(level, this, this.ageLockParticleTimer, isAgeLocked());
    }

    public boolean canAgeUp() {
        return isBaby() && !isAgeLocked();
    }

    public static int makeAgeLockedParticle(final Level level, final Mob mob, int ageLockParticleTimer, final boolean isAgeLocked) {
        if (ageLockParticleTimer > 0) {
            if (ageLockParticleTimer % 2 == 0 && (level instanceof ServerLevel)) {
                ServerLevel serverLevel = (ServerLevel) level;
                float yParticleOffset = isAgeLocked ? 0.2f : 0.0f;
                Vec3 spawnPosition = new Vec3(mob.getRandomX(1.0d), mob.getRandomY(0.2d) + mob.getBbHeight() + yParticleOffset, mob.getRandomZ(1.0d));
                serverLevel.sendParticles(isAgeLocked ? ParticleTypes.PAUSE_MOB_GROWTH : ParticleTypes.RESET_MOB_GROWTH, spawnPosition.x, spawnPosition.y, spawnPosition.z, 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            ageLockParticleTimer--;
        }
        return ageLockParticleTimer;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void ageBoundaryReached() {
        if (!isBaby() && isPassenger()) {
            Entity vehicle = getVehicle();
            if (vehicle instanceof AbstractBoat) {
                AbstractBoat boat = (AbstractBoat) vehicle;
                if (!boat.hasEnoughSpaceFor(this)) {
                    stopRiding();
                }
            }
        }
    }

    protected int getBabyStartAge() {
        return BABY_START_AGE;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public final boolean isBaby() {
        return canBeABaby() && getAge() < 0;
    }

    @Override // net.minecraft.world.entity.Mob
    public final void setBaby(final boolean baby) {
        if (canBeABaby()) {
            setAge(baby ? getBabyStartAge() : 0);
        }
    }

    public static int getSpeedUpSecondsWhenFeeding(final int ticksUntilAdult) {
        return (int) ((ticksUntilAdult / 20) * 0.1f);
    }

    @VisibleForTesting
    public int getForcedAge() {
        return this.forcedAge;
    }

    @VisibleForTesting
    public int getForcedAgeTimer() {
        return this.forcedAgeTimer;
    }

    public boolean isAgeLocked() {
        return ((Boolean) this.entityData.get(AGE_LOCKED)).booleanValue();
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/AgeableMob$AgeableMobGroupData.class */
    public static class AgeableMobGroupData implements SpawnGroupData {
        private int groupSize;
        private final boolean shouldSpawnBaby;
        private final float babySpawnChance;

        public AgeableMobGroupData(final boolean shouldSpawnBaby, final float babySpawnChance) {
            this.shouldSpawnBaby = shouldSpawnBaby;
            this.babySpawnChance = babySpawnChance;
        }

        public AgeableMobGroupData(final boolean shouldSpawnBaby) {
            this(shouldSpawnBaby, 0.05f);
        }

        public AgeableMobGroupData(final float babySpawnChance) {
            this(true, babySpawnChance);
        }

        public int getGroupSize() {
            return this.groupSize;
        }

        public void increaseGroupSizeByOne() {
            this.groupSize++;
        }

        public boolean isShouldSpawnBaby() {
            return this.shouldSpawnBaby;
        }

        public float getBabySpawnChance() {
            return this.babySpawnChance;
        }
    }
}
