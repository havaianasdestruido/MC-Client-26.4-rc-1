package net.minecraft.world.entity.animal.golem;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveBackToVillageGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/golem/IronGolem.class */
public class IronGolem extends AbstractGolem implements NeutralMob {
    private static final int IRON_INGOT_HEAL_AMOUNT = 25;
    private static final boolean DEFAULT_PLAYER_CREATED = false;
    private int attackAnimationTick;
    private int offerFlowerTick;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(IronGolem.class, EntityDataSerializers.BYTE);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);

    public IronGolem(final EntityType<? extends IronGolem> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0d, true));
        this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 0.9d, 32.0f));
        this.goalSelector.addGoal(2, new MoveBackToVillageGoal(this, 0.6d, false));
        this.goalSelector.addGoal(4, new GolemRandomStrollInVillageGoal(this, 0.6d));
        this.goalSelector.addGoal(5, new OfferFlowerGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new DefendVillageTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Mob.class, 5, false, false, target, serverLevel -> {
            return (target instanceof Enemy) && !(target instanceof Creeper);
        }));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal(this, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0d).add(Attributes.MOVEMENT_SPEED, 0.25d).add(Attributes.KNOCKBACK_RESISTANCE, 1.0d).add(Attributes.ATTACK_DAMAGE, 15.0d).add(Attributes.STEP_HEIGHT, 1.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected int decreaseAirSupply(final int currentSupply) {
        return currentSupply;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
        if ((entity instanceof Enemy) && !(entity instanceof Creeper) && getRandom().nextInt(20) == 0) {
            setTarget((LivingEntity) entity);
        }
        super.doPush(entity);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (this.attackAnimationTick > 0) {
            this.attackAnimationTick--;
        }
        if (this.offerFlowerTick > 0) {
            this.offerFlowerTick--;
        }
        if (!level().isClientSide()) {
            updatePersistentAnger((ServerLevel) level(), true);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canSpawnSprintParticle() {
        return getDeltaMovement().horizontalDistanceSqr() > 2.500000277905201E-7d && this.random.nextInt(5) == 0;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        if ((isPlayerCreated() && target.is((LivingEntity) EntityTypes.PLAYER)) || target.is((LivingEntity) EntityTypes.CREEPER)) {
            return false;
        }
        return super.canAttack(target);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("PlayerCreated", isPlayerCreated());
        addPersistentAngerSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setPlayerCreated(input.getBooleanOr("PlayerCreated", false));
        readPersistentAngerSaveData(level(), input);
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

    private float getAttackDamage() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        double d;
        this.attackAnimationTick = 10;
        level.broadcastEntityEvent(this, (byte) 4);
        float attackDamage = getAttackDamage();
        float damage = ((int) attackDamage) > 0 ? (attackDamage / 2.0f) + this.random.nextInt((int) attackDamage) : attackDamage;
        DamageSource damageSource = damageSources().mobAttack(this);
        boolean hurt = target.hurtServer(level, damageSource, damage);
        if (hurt) {
            if (target instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) target;
                d = livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            } else {
                d = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }
            double knockbackResistance = d;
            double scale = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d - knockbackResistance);
            target.addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.4000000059604645d * scale, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK);
        return hurt;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        Crackiness.Level previousCrackiness = getCrackiness();
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (wasHurt && getCrackiness() != previousCrackiness) {
            playSound(SoundEvents.IRON_GOLEM_DAMAGE);
        }
        return wasHurt;
    }

    public Crackiness.Level getCrackiness() {
        return Crackiness.GOLEM.byFraction(getHealth() / getMaxHealth());
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.attackAnimationTick = 10;
            playSound(SoundEvents.IRON_GOLEM_ATTACK);
        } else if (id == 11) {
            this.offerFlowerTick = OfferFlowerGoal.OFFER_TICKS;
        } else if (id == 34) {
            this.offerFlowerTick = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public int getAttackAnimationTick() {
        return this.attackAnimationTick;
    }

    public void offerFlower(final boolean offer) {
        if (offer) {
            this.offerFlowerTick = OfferFlowerGoal.OFFER_TICKS;
            level().broadcastEntityEvent(this, (byte) 11);
            return;
        }
        this.offerFlowerTick = 0;
        level().broadcastEntityEvent(this, (byte) 34);
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override // net.minecraft.world.entity.animal.golem.AbstractGolem, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.is((ItemStack) Items.IRON_INGOT)) {
            return InteractionResult.PASS;
        }
        float healthBefore = getHealth();
        healNaturally(25.0f);
        if (getHealth() == healthBefore) {
            return InteractionResult.PASS;
        }
        float pitch = 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f);
        playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0f, pitch);
        itemStack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.IRON_GOLEM_STEP);
    }

    public int getOfferFlowerTick() {
        return this.offerFlowerTick;
    }

    public boolean isPlayerCreated() {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & 1) != 0;
    }

    public void setPlayerCreated(final boolean value) {
        byte current = ((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue();
        if (value) {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current | 1)));
        } else {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (current & (-2))));
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        super.die(source);
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean checkSpawnObstruction(final LevelReader level) {
        BlockPos pos = blockPosition();
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below.entityCanStandOn(level, belowPos, this)) {
            for (int i = 1; i < 3; i++) {
                BlockPos abovePos = pos.above(i);
                BlockState above = level.getBlockState(abovePos);
                if (!NaturalSpawner.isValidEmptySpawnBlock(level, abovePos, above, above.getFluidState(), EntityTypes.IRON_GOLEM)) {
                    return false;
                }
            }
            return NaturalSpawner.isValidEmptySpawnBlock(level, pos, level.getBlockState(pos), Fluids.EMPTY.defaultFluidState(), EntityTypes.IRON_GOLEM) && level.isUnobstructed(this);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.875f * getEyeHeight(), getBbWidth() * 0.4f);
    }
}
