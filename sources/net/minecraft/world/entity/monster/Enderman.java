package net.minecraft.world.entity.monster;

import com.google.common.annotations.VisibleForTesting;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.PotionTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/Enderman.class */
public class Enderman extends Monster implements NeutralMob {
    public static final int MAX_TELEPORT_RADIUS = 32;
    public static final int MAX_TELEPORT_DIAMETER = 64;
    private static final int DELAY_BETWEEN_CREEPY_STARE_SOUND = 400;
    private static final int MIN_DEAGGRESSION_TIME = 600;
    private int lastStareSound;
    private int targetChangeTime;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    private static final Identifier SPEED_MODIFIER_ATTACKING_ID = Identifier.withDefaultNamespace("attacking");
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(SPEED_MODIFIER_ATTACKING_ID, 0.15000000596046448d, AttributeModifier.Operation.ADD_VALUE);
    private static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE = SynchedEntityData.defineId(Enderman.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    private static final EntityDataAccessor<Boolean> DATA_CREEPY = SynchedEntityData.defineId(Enderman.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_STARED_AT = SynchedEntityData.defineId(Enderman.class, EntityDataSerializers.BOOLEAN);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);

    public Enderman(final EntityType<? extends Enderman> type, final Level level) {
        super(type, level);
        this.lastStareSound = ChunkSkyLightSources.NEGATIVE_INFINITY;
        setPathfindingMalus(PathType.WATER, -1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EndermanFreezeWhenLookedAt(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0d, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0d, 0.0f));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(10, new EndermanLeaveBlockGoal(this));
        this.goalSelector.addGoal(11, new EndermanTakeBlockGoal(this));
        this.targetSelector.addGoal(1, new EndermanLookForPlayerGoal(this, this::isAngryAt));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal((Mob) this, Endermite.class, true, false));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal(this, false));
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.PathfinderMob
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.ATTACK_DAMAGE, 7.0d).add(Attributes.FOLLOW_RANGE, 64.0d).add(Attributes.STEP_HEIGHT, 1.0d);
    }

    @Override // net.minecraft.world.entity.Mob
    public void setTarget(final LivingEntity target) {
        super.setTarget(target);
        AttributeInstance movementSpeed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (target == null) {
            this.targetChangeTime = 0;
            this.entityData.set(DATA_CREEPY, false);
            this.entityData.set(DATA_STARED_AT, false);
            movementSpeed.removeModifier(SPEED_MODIFIER_ATTACKING_ID);
            return;
        }
        this.targetChangeTime = this.tickCount;
        this.entityData.set(DATA_CREEPY, true);
        if (!movementSpeed.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
            movementSpeed.addTransientModifier(SPEED_MODIFIER_ATTACKING);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_CARRY_STATE, Optional.empty());
        entityData.define(DATA_CREEPY, false);
        entityData.define(DATA_STARED_AT, false);
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void startPersistentAngerTimer() {
        setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerEndTime(final long endTime) {
        this.persistentAngerEndTime = endTime;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public long getPersistentAngerEndTime() {
        return this.persistentAngerEndTime;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> persistentAngerTarget) {
        this.persistentAngerTarget = persistentAngerTarget;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    public void playStareSound() {
        if (this.tickCount >= this.lastStareSound + 400) {
            this.lastStareSound = this.tickCount;
            if (!isSilent()) {
                level().playLocalSound(getX(), getEyeY(), getZ(), SoundEvents.ENDERMAN_STARE, getSoundSource(), 2.5f, 1.0f, false);
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_CREEPY.equals(accessor) && hasBeenStaredAt() && level().isClientSide()) {
            playStareSound();
        }
        super.onSyncedDataUpdated(accessor);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        BlockState blockState = getCarriedBlock();
        if (blockState != null) {
            output.store("carriedBlockState", BlockState.CODEC, blockState);
        }
        addPersistentAngerSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setCarriedBlock((BlockState) input.read("carriedBlockState", BlockState.CODEC).filter(blockState -> {
            return !blockState.isAir();
        }).orElse(null));
        readPersistentAngerSaveData(level(), input);
    }

    private boolean isBeingStaredBy(final Player player) {
        if (!LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player)) {
            return false;
        }
        return isLookingAtMe(player, 0.025d, true, false, getEyeY());
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (level().isClientSide()) {
            for (int i = 0; i < 2; i++) {
                level().addParticle(ParticleTypes.PORTAL, getRandomX(0.5d), getRandomY() - 0.25d, getRandomZ(0.5d), (this.random.nextDouble() - 0.5d) * 2.0d, -this.random.nextDouble(), (this.random.nextDouble() - 0.5d) * 2.0d);
            }
        }
        this.jumping = false;
        if (!level().isClientSide()) {
            updatePersistentAnger((ServerLevel) level(), true);
        }
        super.aiStep();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isSensitiveToWater() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        if (level.isBrightOutside() && this.tickCount >= this.targetChangeTime + 600) {
            float br = getLightLevelDependentMagicValue();
            if (br > 0.5f && level.canSeeSky(blockPosition()) && this.random.nextFloat() * 30.0f < (br - 0.4f) * 2.0f) {
                setTarget(null);
                teleport();
            }
        }
        super.customServerAiStep(level);
    }

    protected boolean teleport() {
        if (level().isClientSide() || !isAlive()) {
            return false;
        }
        double xx = getX() + ((this.random.nextDouble() - 0.5d) * 64.0d);
        double yy = getY() + (this.random.nextInt(64) - 32);
        double zz = getZ() + ((this.random.nextDouble() - 0.5d) * 64.0d);
        return teleport(xx, yy, zz);
    }

    private boolean teleportTowards(final Entity entity) {
        Vec3 dir = new Vec3(getX() - entity.getX(), getY(0.5d) - entity.getEyeY(), getZ() - entity.getZ()).normalize();
        double xx = (getX() + ((this.random.nextDouble() - 0.5d) * 8.0d)) - (dir.x * 16.0d);
        double yy = (getY() + (this.random.nextInt(16) - 8)) - (dir.y * 16.0d);
        double zz = (getZ() + ((this.random.nextDouble() - 0.5d) * 8.0d)) - (dir.z * 16.0d);
        return teleport(xx, yy, zz);
    }

    @VisibleForTesting
    public boolean teleport(final double x, final double y, final double z) {
        if (isPassenger()) {
            return false;
        }
        Vec3 oldPos = position();
        boolean result = randomTeleport(x, y, z, true, BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO);
        if (result) {
            Level level = level();
            level.gameEvent(GameEvent.TELEPORT, oldPos, GameEvent.Context.of(this));
            if (!isSilent()) {
                BlockPos oldBlockPos = BlockPos.containing(oldPos);
                int packedDiff = BlockUtil.clampedPackDifferenceInPosition(oldBlockPos, blockPosition(), 127, 127, 127);
                level.levelEvent(LevelEvent.PARTICLES_ENDERMAN_TELEPORT, oldBlockPos, packedDiff);
                level.playSound((Entity) null, this.xo, this.yo, this.zo, SoundEvents.ENDERMAN_TELEPORT, getSoundSource());
                playSound(SoundEvents.ENDERMAN_TELEPORT);
            }
        }
        return result;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canRandomlyTeleportTo(final double x, final double y, final double z) {
        BlockPos posBelow = BlockPos.containing(x, y, z).below();
        BlockState stateBelow = level().getBlockState(posBelow);
        return !stateBelow.getFluidState().is((TagKey) FluidTags.WATER);
    }

    private void repeatedlyTryToTeleport() {
        if (!isPassenger()) {
            for (int i = 0; i < 64 && !teleport(); i++) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isCreepy() ? SoundEvents.ENDERMAN_SCREAM : SoundEvents.ENDERMAN_AMBIENT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    public SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ENDERMAN_HURT;
    }

    @Override // net.minecraft.world.entity.monster.Monster, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void dropCustomDeathLoot(final ServerLevel level, final DamageSource source, final boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        BlockState carryingBlock = getCarriedBlock();
        if (carryingBlock != null) {
            ItemStack fakeTool = new ItemStack(Items.DIAMOND_AXE);
            EnchantmentHelper.enchantItemFromProvider(fakeTool, level.registryAccess(), VanillaEnchantmentProviders.ENDERMAN_LOOT_DROP, level.getCurrentDifficultyAt(blockPosition()), getRandom());
            LootParams.Builder params = new LootParams.Builder((ServerLevel) level()).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.TOOL, fakeTool).withOptionalParameter(LootContextParams.THIS_ENTITY, this);
            List<ItemStack> blockDrops = carryingBlock.getDrops(params);
            for (ItemStack itemStack : blockDrops) {
                spawnAtLocation(level, itemStack);
            }
        }
    }

    public void setCarriedBlock(final BlockState carryingBlock) {
        this.entityData.set(DATA_CARRY_STATE, Optional.ofNullable(carryingBlock));
    }

    public BlockState getCarriedBlock() {
        return (BlockState) ((Optional) this.entityData.get(DATA_CARRY_STATE)).orElse(null);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        AbstractThrownPotion abstractThrownPotion;
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        Entity directEntity = source.getDirectEntity();
        if (directEntity instanceof AbstractThrownPotion) {
            AbstractThrownPotion potion = (AbstractThrownPotion) directEntity;
            abstractThrownPotion = potion;
        } else {
            abstractThrownPotion = null;
        }
        AbstractThrownPotion thrownPotion = abstractThrownPotion;
        if (source.is(DamageTypeTags.IS_PROJECTILE) && !isPassenger()) {
            repeatedlyTryToTeleport();
            return false;
        } else if (thrownPotion != null) {
            boolean hurtWithCleanWater = hurtWithCleanWater(level, source, thrownPotion, damage);
            repeatedlyTryToTeleport();
            return hurtWithCleanWater;
        } else {
            boolean result = super.hurtServer(level, source, damage);
            if (!(source.getEntity() instanceof LivingEntity) && this.random.nextInt(10) != 0) {
                teleport();
            }
            return result;
        }
    }

    private boolean hurtWithCleanWater(final ServerLevel level, final DamageSource source, final AbstractThrownPotion thrownPotion, final float damage) {
        ItemStack potionItemStack = thrownPotion.getItem();
        PotionContents potionContents = (PotionContents) potionItemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (potionContents.is(PotionTags.HURTS_WATER_SENSITIVE_ENTITIES)) {
            return super.hurtServer(level, source, damage);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean projectileReceivesSideEffectsOnHit(final boolean wasHurt) {
        return wasHurt;
    }

    public boolean isCreepy() {
        return ((Boolean) this.entityData.get(DATA_CREEPY)).booleanValue();
    }

    public boolean hasBeenStaredAt() {
        return ((Boolean) this.entityData.get(DATA_STARED_AT)).booleanValue();
    }

    public void setBeingStaredAt() {
        this.entityData.set(DATA_STARED_AT, true);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || getCarriedBlock() != null;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Enderman$EndermanLookForPlayerGoal.class */
    private static class EndermanLookForPlayerGoal extends NearestAttackableTargetGoal<Player> {
        private final Enderman enderman;
        private Player pendingTarget;
        private int aggroTime;
        private int teleportTime;
        private final TargetingConditions startAggroTargetConditions;
        private final TargetingConditions continueAggroTargetConditions;
        private final TargetingConditions.Selector isAngerInducing;

        public EndermanLookForPlayerGoal(final Enderman enderman, final TargetingConditions.Selector isAngryAt) {
            super(enderman, Player.class, 10, false, false, isAngryAt);
            this.continueAggroTargetConditions = TargetingConditions.forCombat().ignoreLineOfSight();
            this.enderman = enderman;
            this.isAngerInducing = target, level -> {
                return (enderman.isBeingStaredBy((Player) target) || enderman.isAngryAt(target, level)) && !enderman.hasIndirectPassenger(target);
            };
            this.startAggroTargetConditions = TargetingConditions.forCombat().range(getFollowDistance()).selector(this.isAngerInducing);
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            this.pendingTarget = getServerLevel(this.enderman).getNearestPlayer(this.startAggroTargetConditions.range(getFollowDistance()), this.enderman);
            return this.pendingTarget != null;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.aggroTime = adjustedTickDelay(5);
            this.teleportTime = 0;
            this.enderman.setBeingStaredAt();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.pendingTarget = null;
            super.stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            if (this.pendingTarget != null) {
                if (!this.isAngerInducing.test(this.pendingTarget, getServerLevel(this.enderman))) {
                    return false;
                }
                this.enderman.lookAt(this.pendingTarget, 10.0f, 10.0f);
                return true;
            }
            if (this.target != null) {
                if (this.enderman.hasIndirectPassenger(this.target)) {
                    return false;
                }
                if (this.continueAggroTargetConditions.test(getServerLevel(this.enderman), this.enderman, this.target)) {
                    return true;
                }
            }
            return super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.enderman.getTarget() == null) {
                super.setTarget(null);
            }
            if (this.pendingTarget != null) {
                int i = this.aggroTime - 1;
                this.aggroTime = i;
                if (i <= 0) {
                    this.target = this.pendingTarget;
                    this.pendingTarget = null;
                    super.start();
                    return;
                }
                return;
            }
            if (this.target != null && !this.enderman.isPassenger()) {
                if (this.enderman.isBeingStaredBy((Player) this.target)) {
                    if (this.target.distanceToSqr(this.enderman) < 16.0d) {
                        this.enderman.teleport();
                    }
                    this.teleportTime = 0;
                } else if (this.target.distanceToSqr(this.enderman) > 256.0d) {
                    int i2 = this.teleportTime;
                    this.teleportTime = i2 + 1;
                    if (i2 >= adjustedTickDelay(30) && this.enderman.teleportTowards(this.target)) {
                        this.teleportTime = 0;
                    }
                }
            }
            super.tick();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Enderman$EndermanFreezeWhenLookedAt.class */
    private static class EndermanFreezeWhenLookedAt extends Goal {
        private final Enderman enderman;
        private LivingEntity target;

        public EndermanFreezeWhenLookedAt(final Enderman enderman) {
            this.enderman = enderman;
            setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            this.target = this.enderman.getTarget();
            LivingEntity livingEntity = this.target;
            if (!(livingEntity instanceof Player)) {
                return false;
            }
            Player playerTarget = (Player) livingEntity;
            double dist = this.target.distanceToSqr(this.enderman);
            if (dist > 256.0d) {
                return false;
            }
            return this.enderman.isBeingStaredBy(playerTarget);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.enderman.getNavigation().stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.enderman.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Enderman$EndermanLeaveBlockGoal.class */
    private static class EndermanLeaveBlockGoal extends Goal {
        private final Enderman enderman;

        public EndermanLeaveBlockGoal(final Enderman enderman) {
            this.enderman = enderman;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.enderman.getCarriedBlock() != null && ((Boolean) getServerLevel(this.enderman).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && this.enderman.getRandom().nextInt(reducedTickDelay(LevelEvent.PARTICLES_SHOOT_SMOKE)) == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            RandomSource random = this.enderman.getRandom();
            Level level = this.enderman.level();
            int xt = Mth.floor((this.enderman.getX() - 1.0d) + (random.nextDouble() * 2.0d));
            int yt = Mth.floor(this.enderman.getY() + (random.nextDouble() * 2.0d));
            int zt = Mth.floor((this.enderman.getZ() - 1.0d) + (random.nextDouble() * 2.0d));
            BlockPos pos = new BlockPos(xt, yt, zt);
            BlockState targetState = level.getBlockState(pos);
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            BlockState carried = this.enderman.getCarriedBlock();
            if (carried == null) {
                return;
            }
            BlockState carried2 = Block.updateFromNeighbourShapes(carried, this.enderman.level(), pos);
            if (canPlaceBlock(level, pos, carried2, targetState, belowState, below)) {
                level.setBlockAndUpdate(pos, carried2);
                level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this.enderman, carried2));
                this.enderman.setCarriedBlock(null);
            }
        }

        private boolean canPlaceBlock(final Level level, final BlockPos pos, final BlockState carried, final BlockState targetState, final BlockState belowState, final BlockPos below) {
            return targetState.isAir() && !belowState.isAir() && !belowState.is((BlockState) Blocks.BEDROCK) && belowState.isCollisionShapeFullBlock(level, below) && carried.canSurvive(level, pos) && level.getEntities(this.enderman, AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(pos))).isEmpty();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/monster/Enderman$EndermanTakeBlockGoal.class */
    private static class EndermanTakeBlockGoal extends Goal {
        private final Enderman enderman;

        public EndermanTakeBlockGoal(final Enderman enderman) {
            this.enderman = enderman;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.enderman.getCarriedBlock() == null && ((Boolean) getServerLevel(this.enderman).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && this.enderman.getRandom().nextInt(reducedTickDelay(20)) == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            RandomSource random = this.enderman.getRandom();
            Level level = this.enderman.level();
            int xt = Mth.floor((this.enderman.getX() - 2.0d) + (random.nextDouble() * 4.0d));
            int yt = Mth.floor(this.enderman.getY() + (random.nextDouble() * 3.0d));
            int zt = Mth.floor((this.enderman.getZ() - 2.0d) + (random.nextDouble() * 4.0d));
            BlockPos pos = new BlockPos(xt, yt, zt);
            BlockState blockState = level.getBlockState(pos);
            Vec3 from = new Vec3(this.enderman.getBlockX() + 0.5d, yt + 0.5d, this.enderman.getBlockZ() + 0.5d);
            Vec3 to = new Vec3(xt + 0.5d, yt + 0.5d, zt + 0.5d);
            BlockHitResult result = level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.enderman));
            boolean reachable = result.getBlockPos().equals(pos);
            if (blockState.is((TagKey) BlockTags.ENDERMAN_HOLDABLE) && reachable) {
                level.removeBlock(pos, false);
                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(this.enderman, blockState));
                this.enderman.setCarriedBlock(blockState.getBlock().defaultBlockState());
            }
        }
    }
}
