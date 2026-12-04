package net.minecraft.world.entity.animal.turtle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle.class */
public class Turtle extends Animal {
    private static final float BABY_SCALE = 0.3f;
    private static final boolean DEFAULT_HAS_EGG = false;
    private int layEggCounter;
    private BlockPos homePos;
    private BlockPos travelPos;
    private boolean goingHome;
    private static final EntityDataAccessor<Boolean> HAS_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LAYING_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.TURTLE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityTypes.TURTLE.getHeight(), -0.25f)).scale(0.3f);
    public static final TargetingConditions.Selector BABY_ON_LAND_SELECTOR = target, level -> {
        return target.isBaby() && !target.isInWater();
    };

    public Turtle(final EntityType<? extends Turtle> type, final Level level) {
        super(type, level);
        this.homePos = BlockPos.ZERO;
        setPathfindingMalus(PathType.WATER, 0.0f);
        setPathfindingMalus(PathType.DOOR_IRON_CLOSED, -1.0f);
        setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, -1.0f);
        setPathfindingMalus(PathType.DOOR_OPEN, -1.0f);
        this.moveControl = new TurtleMoveControl(this);
    }

    public void setHomePos(final BlockPos pos) {
        this.homePos = pos;
    }

    public BlockPos getHomePos() {
        return this.homePos;
    }

    public boolean hasEgg() {
        return ((Boolean) this.entityData.get(HAS_EGG)).booleanValue();
    }

    private void setHasEgg(final boolean onOff) {
        this.entityData.set(HAS_EGG, Boolean.valueOf(onOff));
    }

    public boolean isLayingEgg() {
        return ((Boolean) this.entityData.get(LAYING_EGG)).booleanValue();
    }

    private void setLayingEgg(final boolean on) {
        this.layEggCounter = on ? 1 : 0;
        this.entityData.set(LAYING_EGG, Boolean.valueOf(on));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(HAS_EGG, false);
        entityData.define(LAYING_EGG, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("home_pos", BlockPos.CODEC, this.homePos);
        output.putBoolean("has_egg", hasEgg());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        setHomePos((BlockPos) input.read("home_pos", BlockPos.CODEC).orElse(blockPosition()));
        super.readAdditionalSaveData(input);
        setHasEgg(input.getBooleanOr("has_egg", false));
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        setHomePos(blockPosition());
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public static boolean checkTurtleSpawnRules(final EntityType<Turtle> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return pos.getY() < level.getSeaLevel() + 4 && TurtleEggBlock.onSand(level, pos) && isBrightEnoughToSpawn(level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new TurtlePanicGoal(this, 1.2d));
        this.goalSelector.addGoal(1, new TurtleBreedGoal(this, 1.0d));
        this.goalSelector.addGoal(1, new TurtleLayEggGoal(this, 1.0d));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.1d, i -> {
            return i.is((TagKey) ItemTags.TURTLE_FOOD);
        }, false));
        this.goalSelector.addGoal(3, new TurtleGoToWaterGoal(this, 1.0d));
        this.goalSelector.addGoal(4, new TurtleGoHomeGoal(this, 1.0d));
        this.goalSelector.addGoal(7, new TurtleTravelGoal(this, 1.0d));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(9, new TurtleRandomStrollGoal(this, 1.0d, 100));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 30.0d).add(Attributes.MOVEMENT_SPEED, 0.25d).add(Attributes.STEP_HEIGHT, 1.0d);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 200;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (!isInWater() && onGround() && !isBaby()) {
            return SoundEvents.TURTLE_AMBIENT_LAND;
        }
        return super.getAmbientSound();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playSwimSound(final float volume) {
        super.playSwimSound(volume * 1.5f);
    }

    @Override // net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.TURTLE_SWIM;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isBaby()) {
            return SoundEvents.TURTLE_HURT_BABY;
        }
        return SoundEvents.TURTLE_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isBaby()) {
            return SoundEvents.TURTLE_DEATH_BABY;
        }
        return SoundEvents.TURTLE_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        SoundEvent sound = isBaby() ? SoundEvents.TURTLE_SHAMBLE_BABY : SoundEvents.TURTLE_SHAMBLE;
        playSound(sound, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canFallInLove() {
        return super.canFallInLove() && !hasEgg();
    }

    @Override // net.minecraft.world.entity.Entity
    protected float nextStep() {
        return this.moveDist + 0.15f;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public float getAgeScale() {
        return isBaby() ? 0.3f : 1.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new TurtlePathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.TURTLE.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.TURTLE_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if ((!this.goingHome && level.getFluidState(pos).is((TagKey) FluidTags.WATER)) || TurtleEggBlock.onSand(level, pos)) {
            return 10.0f;
        }
        return level.getPathfindingCostFromLightLevels(pos);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (isAlive() && isLayingEgg() && this.layEggCounter >= 1 && this.layEggCounter % 5 == 0) {
            BlockPos pos = blockPosition();
            if (TurtleEggBlock.onSand(level(), pos)) {
                LevelEvent.playParticlesAndSoundDestroyBlock(this, level(), pos, level().getBlockState(pos.below()));
                gameEvent(GameEvent.ENTITY_ACTION);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob
    public void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (isBaby()) {
            return;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (((Boolean) level2.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                dropFromGiftLootTable(level2, BuiltInLootTables.TURTLE_GROW, this::spawnAtLocation);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        moveRelative(0.1f, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9d));
        if (getTarget() == null) {
            if (!this.goingHome || !this.homePos.closerToCenterThan(position(), 20.0d)) {
                addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        hurtServer(level, damageSources().lightningBolt(), Float.MAX_VALUE);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtlePanicGoal.class */
    private static class TurtlePanicGoal extends PanicGoal {
        public TurtlePanicGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier);
        }

        @Override // net.minecraft.world.entity.ai.goal.PanicGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!shouldPanic()) {
                return false;
            }
            BlockPos blockPos = lookForWater(this.mob.level(), this.mob, 7);
            if (blockPos != null) {
                this.posX = blockPos.getX();
                this.posY = blockPos.getY();
                this.posZ = blockPos.getZ();
                return true;
            }
            return findRandomPosition();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleTravelGoal.class */
    private static class TurtleTravelGoal extends Goal {
        private final Turtle turtle;
        private final double speedModifier;
        private boolean stuck;

        public TurtleTravelGoal(final Turtle turtle, final double speedModifier) {
            this.turtle = turtle;
            this.speedModifier = speedModifier;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return (this.turtle.goingHome || this.turtle.hasEgg() || !this.turtle.isInWater()) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            RandomSource random = this.turtle.random;
            int xt = random.nextInt(LevelEvent.SOUND_BAT_LIFTOFF) - 512;
            int yt = random.nextInt(9) - 4;
            int zt = random.nextInt(LevelEvent.SOUND_BAT_LIFTOFF) - 512;
            if (yt + this.turtle.getY() > this.turtle.level().getSeaLevel() - 1) {
                yt = 0;
            }
            this.turtle.travelPos = BlockPos.containing(xt + this.turtle.getX(), yt + this.turtle.getY(), zt + this.turtle.getZ());
            this.stuck = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.turtle.travelPos == null) {
                this.stuck = true;
            } else if (this.turtle.getNavigation().isDone()) {
                Vec3 targetPos = Vec3.atBottomCenterOf(this.turtle.travelPos);
                Vec3 nextPos = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, targetPos, 0.3141592741012573d);
                if (nextPos == null) {
                    nextPos = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, targetPos, 1.5707963705062866d);
                }
                if (nextPos != null) {
                    int xc = Mth.floor(nextPos.x);
                    int zc = Mth.floor(nextPos.z);
                    if (!this.turtle.level().hasChunksAt(xc - 34, zc - 34, xc + 34, zc + 34)) {
                        nextPos = null;
                    }
                }
                if (nextPos == null) {
                    this.stuck = true;
                } else {
                    this.turtle.getNavigation().moveTo(nextPos.x, nextPos.y, nextPos.z, this.speedModifier);
                }
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return (this.turtle.getNavigation().isDone() || this.stuck || this.turtle.goingHome || this.turtle.isInLove() || this.turtle.hasEgg()) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.turtle.travelPos = null;
            super.stop();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleGoHomeGoal.class */
    private static class TurtleGoHomeGoal extends Goal {
        private final Turtle turtle;
        private final double speedModifier;
        private boolean stuck;
        private int closeToHomeTryTicks;
        private static final int GIVE_UP_TICKS = 600;

        public TurtleGoHomeGoal(final Turtle turtle, final double speedModifier) {
            this.turtle = turtle;
            this.speedModifier = speedModifier;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.turtle.isBaby()) {
                return false;
            }
            if (this.turtle.hasEgg()) {
                return true;
            }
            return this.turtle.getRandom().nextInt(reducedTickDelay(700)) == 0 && !this.turtle.homePos.closerToCenterThan(this.turtle.position(), 64.0d);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.turtle.goingHome = true;
            this.stuck = false;
            this.closeToHomeTryTicks = 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.turtle.goingHome = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return (this.turtle.homePos.closerToCenterThan(this.turtle.position(), 7.0d) || this.stuck || this.closeToHomeTryTicks > adjustedTickDelay(600)) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            BlockPos homePos = this.turtle.homePos;
            boolean closeToHome = homePos.closerToCenterThan(this.turtle.position(), 16.0d);
            if (closeToHome) {
                this.closeToHomeTryTicks++;
            }
            if (this.turtle.getNavigation().isDone()) {
                Vec3 homePosVec = Vec3.atBottomCenterOf(homePos);
                Vec3 nextPos = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, homePosVec, 0.3141592741012573d);
                if (nextPos == null) {
                    nextPos = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, homePosVec, 1.5707963705062866d);
                }
                if (nextPos != null && !closeToHome && !this.turtle.level().getBlockState(BlockPos.containing(nextPos)).is((BlockState) Blocks.WATER)) {
                    nextPos = DefaultRandomPos.getPosTowards(this.turtle, 16, 5, homePosVec, 1.5707963705062866d);
                }
                if (nextPos == null) {
                    this.stuck = true;
                } else {
                    this.turtle.getNavigation().moveTo(nextPos.x, nextPos.y, nextPos.z, this.speedModifier);
                }
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleBreedGoal.class */
    private static class TurtleBreedGoal extends BreedGoal {
        private final Turtle turtle;

        public TurtleBreedGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier);
            this.turtle = turtle;
        }

        @Override // net.minecraft.world.entity.ai.goal.BreedGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && !this.turtle.hasEgg();
        }

        @Override // net.minecraft.world.entity.ai.goal.BreedGoal
        protected void breed() {
            ServerPlayer loveCause = this.animal.getLoveCause();
            if (loveCause == null && this.partner.getLoveCause() != null) {
                loveCause = this.partner.getLoveCause();
            }
            if (loveCause != null) {
                loveCause.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, this.animal, this.partner, null);
            }
            this.turtle.setHasEgg(true);
            this.animal.setAge(6000);
            this.partner.setAge(6000);
            this.animal.resetLove();
            this.partner.resetLove();
            RandomSource random = this.animal.getRandom();
            if (((Boolean) getServerLevel(this.level).getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), random.nextInt(7) + 1));
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleLayEggGoal.class */
    private static class TurtleLayEggGoal extends MoveToBlockGoal {
        private final Turtle turtle;

        public TurtleLayEggGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier, 16);
            this.turtle = turtle;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.turtle.hasEgg() && this.turtle.homePos.closerToCenterThan(this.turtle.position(), 9.0d)) {
                return super.canUse();
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.turtle.hasEgg() && this.turtle.homePos.closerToCenterThan(this.turtle.position(), 9.0d);
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            super.tick();
            BlockPos turtlePos = this.turtle.blockPosition();
            if (!this.turtle.isInWater() && isReachedTarget()) {
                if (this.turtle.layEggCounter < 1) {
                    this.turtle.setLayingEgg(true);
                } else if (this.turtle.layEggCounter > adjustedTickDelay(200)) {
                    Level level = this.turtle.level();
                    if (!this.turtle.isSilent()) {
                        level.playSound((Entity) null, turtlePos, SoundEvents.TURTLE_LAY_EGG, SoundSource.BLOCKS, 0.3f, 0.9f + (level.getRandom().nextFloat() * 0.2f));
                    }
                    BlockPos eggPos = this.blockPos.above();
                    BlockState eggState = Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, Integer.valueOf(this.turtle.random.nextInt(4) + 1));
                    level.setBlockAndUpdate(eggPos, eggState);
                    level.gameEvent(GameEvent.BLOCK_PLACE, eggPos, GameEvent.Context.of(this.turtle, eggState));
                    this.turtle.setHasEgg(false);
                    this.turtle.setLayingEgg(false);
                    this.turtle.setInLoveTime(600);
                }
                if (this.turtle.isLayingEgg()) {
                    this.turtle.layEggCounter++;
                }
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            if (!level.isEmptyBlock(pos.above())) {
                return false;
            }
            return TurtleEggBlock.isSand(level, pos);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleRandomStrollGoal.class */
    private static class TurtleRandomStrollGoal extends RandomStrollGoal {
        private final Turtle turtle;

        private TurtleRandomStrollGoal(final Turtle turtle, final double speedModifier, final int interval) {
            super(turtle, speedModifier, interval);
            this.turtle = turtle;
        }

        @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!this.mob.isInWater() && !this.turtle.goingHome && !this.turtle.hasEgg()) {
                return super.canUse();
            }
            return false;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleGoToWaterGoal.class */
    private static class TurtleGoToWaterGoal extends MoveToBlockGoal {
        private static final int GIVE_UP_TICKS = 1200;
        private final Turtle turtle;

        private TurtleGoToWaterGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, turtle.isBaby() ? 2.0d : speedModifier, 24);
            this.turtle = turtle;
            this.verticalSearchStart = -1;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return !this.turtle.isInWater() && this.tryTicks <= 1200 && isValidTarget(this.turtle.level(), this.blockPos);
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.turtle.isBaby() && !this.turtle.isInWater()) {
                return super.canUse();
            }
            if (!this.turtle.goingHome && !this.turtle.isInWater() && !this.turtle.hasEgg()) {
                return super.canUse();
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public boolean shouldRecalculatePath() {
            return this.tryTicks % 160 == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            return level.getBlockState(pos).is((BlockState) Blocks.WATER);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtleMoveControl.class */
    private static class TurtleMoveControl<T extends Turtle> extends MoveControl<T> {
        public TurtleMoveControl(final T turtle) {
            super(turtle);
        }

        private void updateSpeed() {
            if (((Turtle) this.mob).isInWater()) {
                ((Turtle) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.005d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                if (!((Turtle) this.mob).getHomePos().closerToCenterThan(((Turtle) this.mob).position(), 16.0d)) {
                    ((Turtle) this.mob).setSpeed(Math.max(((Turtle) this.mob).getSpeed() / 2.0f, 0.08f));
                }
                if (((Turtle) this.mob).isBaby()) {
                    ((Turtle) this.mob).setSpeed(Math.max(((Turtle) this.mob).getSpeed() / 3.0f, 0.06f));
                }
            } else if (((Turtle) this.mob).onGround()) {
                ((Turtle) this.mob).setSpeed(Math.max(((Turtle) this.mob).getSpeed() / 2.0f, 0.06f));
            }
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            updateSpeed();
            if (this.operation != MoveControl.Operation.MOVE_TO || ((Turtle) this.mob).getNavigation().isDone()) {
                ((Turtle) this.mob).setSpeed(0.0f);
                return;
            }
            double xd = this.wantedX - ((Turtle) this.mob).getX();
            double yd = this.wantedY - ((Turtle) this.mob).getY();
            double zd = this.wantedZ - ((Turtle) this.mob).getZ();
            double dd = Math.sqrt((xd * xd) + (yd * yd) + (zd * zd));
            if (dd < 9.999999747378752E-6d) {
                ((Turtle) this.mob).setSpeed(0.0f);
                return;
            }
            double yd2 = yd / dd;
            float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
            ((Turtle) this.mob).setYRot(rotlerp(((Turtle) this.mob).getYRot(), yRotD, 90.0f));
            ((Turtle) this.mob).yBodyRot = ((Turtle) this.mob).getYRot();
            float targetSpeed = (float) (this.speedModifier * ((Turtle) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED));
            ((Turtle) this.mob).setSpeed(Mth.lerp(0.125f, ((Turtle) this.mob).getSpeed(), targetSpeed));
            ((Turtle) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ((Turtle) this.mob).getSpeed() * yd2 * 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/turtle/Turtle$TurtlePathNavigation.class */
    private static class TurtlePathNavigation extends AmphibiousPathNavigation {
        public TurtlePathNavigation(final Turtle mob, final Level level) {
            super(mob, level);
        }

        @Override // net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation, net.minecraft.world.entity.ai.navigation.PathNavigation
        public boolean isStableDestination(final BlockPos pos) {
            Mob mob = this.mob;
            if (mob instanceof Turtle) {
                Turtle turtle = (Turtle) mob;
                if (turtle.travelPos != null) {
                    return this.level.getBlockState(pos).is((BlockState) Blocks.WATER);
                }
            }
            return !this.level.getBlockState(pos.below()).isAir();
        }
    }
}
