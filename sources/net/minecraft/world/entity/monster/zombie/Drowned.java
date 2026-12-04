package net.minecraft.world.entity.monster.zombie;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned.class */
public class Drowned extends Zombie implements RangedAttackMob {
    public static final float NAUTILUS_SHELL_CHANCE = 0.03f;
    private static final float ZOMBIE_NAUTILUS_JOCKEY_CHANCE = 0.5f;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.49f, 0.98f).withEyeHeight(0.775f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, 0.0f, 0.1875f, 0.0f));
    private boolean searchingForLand;
    private float rangedAttackUncertainty;

    public Drowned(final EntityType<? extends Drowned> type, final Level level) {
        super(type, level);
        this.rangedAttackUncertainty = -1.0f;
        this.moveControl = new DrownedMoveControl(this);
        setPathfindingMalus(PathType.WATER, 0.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.STEP_HEIGHT, 1.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public PathNavigation createNavigation(final Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new DrownedGoToWaterGoal(this, 1.0d));
        this.goalSelector.addGoal(2, new DrownedTridentAttackGoal(this, 1.0d, 40, 10.0f));
        this.goalSelector.addGoal(2, new DrownedAttackGoal(this, 1.0d, false));
        this.goalSelector.addGoal(5, new DrownedGoToBeachGoal(this, 1.0d));
        this.goalSelector.addGoal(6, new DrownedSwimUpGoal(this, 1.0d, level().getSeaLevel()));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0d));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Drowned.class).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, target, level -> {
            return okTarget(target);
        }));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal((Mob) this, Axolotl.class, true, false));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        ZombieNautilus zombieNautilus;
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        if (getItemBySlot(EquipmentSlot.OFFHAND).isEmpty() && level.getRandom().nextFloat() < 0.03f) {
            setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.NAUTILUS_SHELL));
            setGuaranteedDrop(EquipmentSlot.OFFHAND);
        }
        if ((spawnReason == EntitySpawnReason.NATURAL || spawnReason == EntitySpawnReason.STRUCTURE) && getMainHandItem().is((ItemStack) Items.TRIDENT) && level.getRandom().nextFloat() < 0.5f && !isBaby() && !level.getBiome(blockPosition()).is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS) && (zombieNautilus = EntityTypes.ZOMBIE_NAUTILUS.create(level(), EntitySpawnReason.JOCKEY)) != null) {
            if (spawnReason == EntitySpawnReason.STRUCTURE) {
                zombieNautilus.setPersistenceRequired();
            }
            zombieNautilus.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
            zombieNautilus.finalizeSpawn(level, difficulty, spawnReason, null);
            startRiding(zombieNautilus, false, false);
            level.addFreshEntity(zombieNautilus);
        }
        return groupData2;
    }

    public static boolean checkDrownedSpawnRules(final EntityType<Drowned> type, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (!level.getFluidState(pos.below()).is((TagKey) FluidTags.WATER) && !EntitySpawnReason.isSpawner(spawnReason)) {
            return false;
        }
        Holder<Biome> biome = level.getBiome(pos);
        boolean canMonsterSpawn = level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.ignoresLightRequirements(spawnReason) || isDarkEnoughToSpawn(level, pos, random)) && (EntitySpawnReason.isSpawner(spawnReason) || level.getFluidState(pos).is((TagKey) FluidTags.WATER));
        if (canMonsterSpawn && (EntitySpawnReason.isSpawner(spawnReason) || spawnReason == EntitySpawnReason.REINFORCEMENT)) {
            return true;
        }
        return biome.is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS) ? random.nextInt(15) == 0 && canMonsterSpawn : random.nextInt(40) == 0 && isDeepEnoughToSpawn(level, pos) && canMonsterSpawn;
    }

    private static boolean isDeepEnoughToSpawn(final LevelAccessor level, final BlockPos pos) {
        return pos.getY() < level.getSeaLevel() - 5;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isInWater()) {
            return SoundEvents.DROWNED_AMBIENT_WATER;
        }
        return SoundEvents.DROWNED_AMBIENT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (isInWater()) {
            return SoundEvents.DROWNED_HURT_WATER;
        }
        return SoundEvents.DROWNED_HURT;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        if (isInWater()) {
            return SoundEvents.DROWNED_DEATH_WATER;
        }
        return SoundEvents.DROWNED_DEATH;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected int getFreezingConversionSound() {
        return LevelEvent.SOUND_DROWNED_TO_ZOMBIE;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected SoundEvent getStepSound() {
        return SoundEvents.DROWNED_STEP;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Entity
    protected SoundEvent getSwimSound() {
        return SoundEvents.DROWNED_SWIM;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean canSpawnInLiquids() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (random.nextFloat() > 0.9d) {
            int rand = random.nextInt(16);
            if (rand < 10) {
                setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
            } else {
                setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public boolean canReplaceCurrentItem(final ItemStack newItemStack, final ItemStack currentItemStack, final EquipmentSlot slot) {
        if (currentItemStack.is((ItemStack) Items.NAUTILUS_SHELL)) {
            return false;
        }
        return super.canReplaceCurrentItem(newItemStack, currentItemStack, slot);
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected boolean convertsInWater() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie
    protected EntityType<? extends Zombie> convertsToWhenFreezing() {
        return EntityTypes.ZOMBIE;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }

    public boolean okTarget(final LivingEntity target) {
        if (target != null) {
            if (level().isBrightOutside() && !target.isInWater()) {
                return false;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushedByFluid() {
        return !isSwimming();
    }

    public boolean wantsToSwim() {
        if (this.searchingForLand) {
            return true;
        }
        LivingEntity target = getTarget();
        if (target != null && target.isInWater()) {
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void travelInWater(final Vec3 input, final double baseGravity, final boolean isFalling, final double oldY) {
        if (isUnderWater() && wantsToSwim()) {
            moveRelative(0.01f, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9d));
            return;
        }
        super.travelInWater(input, baseGravity, isFalling, oldY);
    }

    @Override // net.minecraft.world.entity.Entity
    public void updateSwimming() {
        if (!level().isClientSide()) {
            setSwimming(isEffectiveAi() && isUnderWater() && wantsToSwim());
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isVisuallySwimming() {
        return isSwimming() && !isPassenger();
    }

    protected boolean closeToNextPos() {
        BlockPos pos;
        Path path = getNavigation().getPath();
        if (path != null && (pos = path.getTarget()) != null) {
            double sqrDistToNextPos = distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
            if (sqrDistToNextPos < 4.0d) {
                return true;
            }
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        ItemStack mainHandItem = getMainHandItem();
        ItemStack tridentItemStack = mainHandItem.is((ItemStack) Items.TRIDENT) ? mainHandItem : new ItemStack(Items.TRIDENT);
        ThrownTrident trident = new ThrownTrident(level(), this, tridentItemStack);
        double xd = target.getX() - getX();
        double yd = target.getY(0.3333333333333333d) - trident.getY();
        double zd = target.getZ() - getZ();
        double distanceToTarget = Math.sqrt((xd * xd) + (zd * zd));
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileUsingShoot(trident, serverLevel, tridentItemStack, xd, yd + (distanceToTarget * trident.getTrajectoryCorrectionFactor()), zd, 1.6f, rangedAttackUncertainty(serverLevel));
        }
        playSound(SoundEvents.DROWNED_SHOOT, 1.0f, 1.0f / ((getRandom().nextFloat() * 0.4f) + 0.8f));
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public float rangedAttackUncertainty(final Level level) {
        return this.rangedAttackUncertainty < 0.0f ? super.rangedAttackUncertainty(level) : this.rangedAttackUncertainty;
    }

    @VisibleForTesting
    public void setRangedAttackUncertainty(final float rangedAttackUncertainty) {
        this.rangedAttackUncertainty = rangedAttackUncertainty;
    }

    @Override // net.minecraft.world.entity.Mob
    public TagKey<Item> getPreferredWeaponType() {
        return ItemTags.DROWNED_PREFERRED_WEAPONS;
    }

    public void setSearchingForLand(final boolean searchingForLand) {
        this.searchingForLand = searchingForLand;
    }

    public boolean isSearchingForLand() {
        return this.searchingForLand;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedTridentAttackGoal.class */
    private static class DrownedTridentAttackGoal extends RangedAttackGoal {
        private final Drowned drowned;

        public DrownedTridentAttackGoal(final RangedAttackMob mob, final double speedModifier, final int attackInterval, final float attackRadius) {
            super(mob, speedModifier, attackInterval, attackRadius);
            this.drowned = (Drowned) mob;
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && this.drowned.getMainHandItem().is((ItemStack) Items.TRIDENT);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.drowned.setAggressive(true);
            this.drowned.startUsingItem(InteractionHand.MAIN_HAND);
        }

        @Override // net.minecraft.world.entity.ai.goal.RangedAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
            this.drowned.stopUsingItem();
            this.drowned.setAggressive(false);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedSwimUpGoal.class */
    private static class DrownedSwimUpGoal extends Goal {
        private final Drowned drowned;
        private final double speedModifier;
        private final int seaLevel;
        private boolean stuck;

        public DrownedSwimUpGoal(final Drowned drowned, final double speedModifier, final int seaLevel) {
            this.drowned = drowned;
            this.speedModifier = speedModifier;
            this.seaLevel = seaLevel;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.drowned.level().isBrightOutside() && this.drowned.isInWater() && this.drowned.getY() < ((double) (this.seaLevel - 2));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return canUse() && !this.stuck;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.drowned.getY() < this.seaLevel - 1) {
                if (this.drowned.getNavigation().isDone() || this.drowned.closeToNextPos()) {
                    Vec3 nextPos = DefaultRandomPos.getPosTowards(this.drowned, 4, 8, new Vec3(this.drowned.getX(), this.seaLevel - 1, this.drowned.getZ()), 1.5707963705062866d);
                    if (nextPos == null) {
                        this.stuck = true;
                    } else {
                        this.drowned.getNavigation().moveTo(nextPos.x, nextPos.y, nextPos.z, this.speedModifier);
                    }
                }
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.drowned.setSearchingForLand(true);
            this.stuck = false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.drowned.setSearchingForLand(false);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedGoToBeachGoal.class */
    private static class DrownedGoToBeachGoal extends MoveToBlockGoal {
        private final Drowned drowned;

        public DrownedGoToBeachGoal(final Drowned drowned, final double speedModifier) {
            super(drowned, speedModifier, 8, 2);
            this.drowned = drowned;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && !this.drowned.level().isBrightOutside() && this.drowned.isInWater() && this.drowned.getY() >= ((double) (this.drowned.level().getSeaLevel() - 3));
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            BlockPos above = pos.above();
            if (!level.isEmptyBlock(above) || !level.isEmptyBlock(above.above())) {
                return false;
            }
            return level.getBlockState(pos).entityCanStandOn(level, pos, this.drowned);
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.drowned.setSearchingForLand(false);
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            super.stop();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedGoToWaterGoal.class */
    private static class DrownedGoToWaterGoal extends Goal {
        private final PathfinderMob mob;
        private double wantedX;
        private double wantedY;
        private double wantedZ;
        private final double speedModifier;
        private final Level level;

        public DrownedGoToWaterGoal(final PathfinderMob mob, final double speedModifier) {
            this.mob = mob;
            this.speedModifier = speedModifier;
            this.level = mob.level();
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            Vec3 pos;
            if (!this.level.isBrightOutside() || this.mob.isInWater() || (pos = getWaterPos()) == null) {
                return false;
            }
            this.wantedX = pos.x;
            this.wantedY = pos.y;
            this.wantedZ = pos.z;
            return true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return !this.mob.getNavigation().isDone();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
        }

        private Vec3 getWaterPos() {
            RandomSource random = this.mob.getRandom();
            BlockPos pos = this.mob.blockPosition();
            for (int i = 0; i < 10; i++) {
                BlockPos randomPos = pos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
                if (this.level.getBlockState(randomPos).is((BlockState) Blocks.WATER)) {
                    return Vec3.atBottomCenterOf(randomPos);
                }
            }
            return null;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedAttackGoal.class */
    private static class DrownedAttackGoal extends ZombieAttackGoal {
        private final Drowned drowned;

        public DrownedAttackGoal(final Drowned drowned, final double speedModifier, final boolean trackTarget) {
            super(drowned, speedModifier, trackTarget);
            this.drowned = drowned;
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && this.drowned.okTarget(this.drowned.getTarget());
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.drowned.okTarget(this.drowned.getTarget());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/zombie/Drowned$DrownedMoveControl.class */
    private static class DrownedMoveControl<T extends Drowned> extends MoveControl<T> {
        public DrownedMoveControl(final T drowned) {
            super(drowned);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            LivingEntity target = ((Drowned) this.mob).getTarget();
            if (((Drowned) this.mob).wantsToSwim() && ((Drowned) this.mob).isInWater()) {
                if ((target != null && target.getY() > ((Drowned) this.mob).getY()) || ((Drowned) this.mob).isSearchingForLand()) {
                    ((Drowned) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.002d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
                if (this.operation != MoveControl.Operation.MOVE_TO || ((Drowned) this.mob).getNavigation().isDone()) {
                    ((Drowned) this.mob).setSpeed(0.0f);
                    return;
                }
                double xd = this.wantedX - ((Drowned) this.mob).getX();
                double yd = this.wantedY - ((Drowned) this.mob).getY();
                double zd = this.wantedZ - ((Drowned) this.mob).getZ();
                double dd = Math.sqrt((xd * xd) + (yd * yd) + (zd * zd));
                double yd2 = yd / dd;
                float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
                ((Drowned) this.mob).setYRot(rotlerp(((Drowned) this.mob).getYRot(), yRotD, 90.0f));
                ((Drowned) this.mob).yBodyRot = ((Drowned) this.mob).getYRot();
                float targetSpeed = (float) (this.speedModifier * ((Drowned) this.mob).getAttributeValue(Attributes.MOVEMENT_SPEED));
                float newSpeed = Mth.lerp(0.125f, ((Drowned) this.mob).getSpeed(), targetSpeed);
                ((Drowned) this.mob).setSpeed(newSpeed);
                ((Drowned) this.mob).addDeltaMovement(newSpeed * xd * 0.005d, newSpeed * yd2 * 0.1d, newSpeed * zd * 0.005d);
                return;
            }
            if (!((Drowned) this.mob).onGround()) {
                ((Drowned) this.mob).addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.008d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            super.tick();
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void rideTick() {
        super.rideTick();
        Entity controlledVehicle = getControlledVehicle();
        if (controlledVehicle instanceof PathfinderMob) {
            PathfinderMob entity = (PathfinderMob) controlledVehicle;
            this.yBodyRot = entity.yBodyRot;
        }
    }

    @Override // net.minecraft.world.entity.monster.zombie.Zombie, net.minecraft.world.entity.Mob
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.SPEARS)) {
            return false;
        }
        return super.wantsToPickUp(level, itemStack);
    }
}
