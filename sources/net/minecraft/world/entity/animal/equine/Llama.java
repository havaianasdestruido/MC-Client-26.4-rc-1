package net.minecraft.world.entity.animal.equine;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Llama.class */
public class Llama extends AbstractChestedHorse implements RangedAttackMob {
    private static final int MAX_STRENGTH = 5;
    private static final EntityDataAccessor<Integer> DATA_STRENGTH_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_VARIANT_ID = SynchedEntityData.defineId(Llama.class, EntityDataSerializers.INT);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.LLAMA.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityTypes.LLAMA.getHeight() - 0.25f, -0.3f)).scale(0.5f);
    private boolean didSpit;
    private Llama caravanHead;
    private Llama caravanTail;

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Llama$Variant.class */
    public enum Variant implements StringRepresentable {
        CREAMY(0, "creamy"),
        WHITE(1, "white"),
        BROWN(2, "brown"),
        GRAY(3, "gray");
        
        private final int id;
        private final String name;
        public static final Variant DEFAULT = CREAMY;
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.getId();
        }, ByIdMap.OutOfBoundsStrategy.CLAMP);
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC = Codec.INT.xmap((v0) -> {
            return byId(v0);
        }, (v0) -> {
            return v0.getId();
        });

        Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return this.id;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    public Llama(final EntityType<? extends Llama> type, final Level level) {
        super(type, level);
        getNavigation().setRequiredPathLength(40.0f);
    }

    public boolean isTraderLlama() {
        return false;
    }

    private void setStrength(final int strength) {
        this.entityData.set(DATA_STRENGTH_ID, Integer.valueOf(Math.max(1, Math.min(5, strength))));
    }

    private void setRandomStrength(final RandomSource random) {
        int maxStrength = random.nextFloat() < 0.04f ? 5 : 3;
        setStrength(1 + random.nextInt(maxStrength));
    }

    public int getStrength() {
        return ((Integer) this.entityData.get(DATA_STRENGTH_ID)).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(Axolotl.VARIANT_TAG, Variant.LEGACY_CODEC, getVariant());
        output.putInt("Strength", getStrength());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        setStrength(input.getIntOr("Strength", 0));
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read(Axolotl.VARIANT_TAG, Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2d));
        this.goalSelector.addGoal(2, new LlamaFollowCaravanGoal(this, 2.0999999046325684d));
        this.goalSelector.addGoal(3, new RangedAttackGoal(this, 1.25d, 40, 20.0f));
        this.goalSelector.addGoal(3, new PanicGoal(this, 1.2d));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0d));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.25d, i -> {
            return i.is((TagKey) ItemTags.LLAMA_TEMPT_ITEMS);
        }, false));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.0d));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7d));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new LlamaHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new LlamaAttackWolfGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseChestedHorseAttributes();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_STRENGTH_ID, 0);
        entityData.define(DATA_VARIANT_ID, 0);
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_VARIANT_ID)).intValue());
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_VARIANT_ID, Integer.valueOf(variant.id));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.LLAMA_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.LLAMA_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.LLAMA_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.LLAMA_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.LLAMA_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected boolean handleEating(final Player player, final ItemStack itemStack) {
        int ageUp = 0;
        int temper = 0;
        float heal = 0.0f;
        boolean itemUsed = false;
        if (itemStack.is((ItemStack) Items.WHEAT)) {
            ageUp = 10;
            temper = 3;
            heal = 2.0f;
        } else if (itemStack.is((ItemStack) Items.HAY_BLOCK)) {
            ageUp = 90;
            temper = 6;
            heal = 10.0f;
            if (isTamed() && getAge() == 0 && canFallInLove()) {
                itemUsed = true;
                setInLove(player);
            }
        }
        if (canHealNaturally() && heal > 0.0f) {
            healNaturally(heal);
            itemUsed = true;
        }
        if (isBaby() && ageUp > 0 && !isAgeLocked()) {
            level().addParticle(ParticleTypes.HAPPY_VILLAGER, getRandomX(1.0d), getRandomY() + 0.5d, getRandomZ(1.0d), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (!level().isClientSide()) {
                ageUp(ageUp);
                itemUsed = true;
            }
        }
        if (temper > 0 && ((itemUsed || !isTamed()) && getTemper() < getMaxTemper() && !level().isClientSide())) {
            modifyTemper(temper);
            itemUsed = true;
        }
        if (itemUsed && !isSilent()) {
            SoundEvent eatingSound = getEatingSound();
            if (eatingSound != null) {
                level().playSound((Entity) null, getX(), getY(), getZ(), getEatingSound(), getSoundSource(), 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
            }
        }
        return itemUsed;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return isDeadOrDying() || isEating();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Variant variant;
        RandomSource random = level.getRandom();
        setRandomStrength(random);
        if (groupData instanceof LlamaGroupData) {
            variant = ((LlamaGroupData) groupData).variant;
        } else {
            variant = (Variant) Util.getRandom(Variant.values(), random);
            groupData = new LlamaGroupData(variant);
        }
        setVariant(variant);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Llama$LlamaGroupData.class */
    private static class LlamaGroupData extends AgeableMob.AgeableMobGroupData {
        public final Variant variant;

        private LlamaGroupData(final Variant variant) {
            super(true);
            this.variant = variant;
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected boolean canPerformRearing() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getAngrySound() {
        return SoundEvents.LLAMA_ANGRY;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.LLAMA_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.LLAMA_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.LLAMA_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.LLAMA_EAT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Entity
    protected void playStepSound(final BlockPos pos, final BlockState blockState) {
        playSound(SoundEvents.LLAMA_STEP, 0.15f, 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse
    public SoundEvent getChestEquipSound() {
        return SoundEvents.LLAMA_CHEST;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.animal.equine.AbstractHorse
    public int getInventoryColumns() {
        if (hasChest()) {
            return getStrength();
        }
        return 0;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public int getMaxTemper() {
        return 30;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner != this && (partner instanceof Llama)) {
            Llama llama = (Llama) partner;
            if (canParent() && llama.canParent()) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public Llama getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Llama baby = makeNewLlama();
        if (baby != null) {
            setOffspringAttributes(partner, baby);
            Llama otherLlama = (Llama) partner;
            int babyStrength = this.random.nextInt(Math.max(getStrength(), otherLlama.getStrength())) + 1;
            if (this.random.nextFloat() < 0.03f) {
                babyStrength++;
            }
            baby.setStrength(babyStrength);
            baby.setVariant(this.random.nextBoolean() ? getVariant() : otherLlama.getVariant());
        }
        return baby;
    }

    protected Llama makeNewLlama() {
        return EntityTypes.LLAMA.create(level(), EntitySpawnReason.BREEDING);
    }

    private void spit(final LivingEntity target) {
        LlamaSpit spit = new LlamaSpit(level(), this);
        double xd = target.getX() - getX();
        double yd = target.getY(0.3333333333333333d) - spit.getY();
        double zd = target.getZ() - getZ();
        double yo = Math.sqrt((xd * xd) + (zd * zd)) * 0.20000000298023224d;
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Projectile.spawnProjectileUsingShoot(spit, serverLevel, ItemStack.EMPTY, xd, yd + yo, zd, 1.5f, rangedAttackUncertainty(serverLevel));
        }
        if (!isSilent()) {
            level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.LLAMA_SPIT, getSoundSource(), 1.0f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f));
        }
        this.didSpit = true;
    }

    private void setDidSpit(final boolean b) {
        this.didSpit = b;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean causeFallDamage(final double fallDistance, final float damageModifier, final DamageSource damageSource) {
        int dmg = calculateFallDamage(fallDistance, damageModifier);
        if (dmg <= 0) {
            return false;
        }
        if (fallDistance >= 6.0d) {
            hurt(damageSource, dmg);
            propagateFallToPassengers(fallDistance, damageModifier, damageSource);
        }
        playBlockFallSound();
        return true;
    }

    public void leaveCaravan() {
        if (this.caravanHead != null) {
            this.caravanHead.caravanTail = null;
        }
        this.caravanHead = null;
    }

    public void joinCaravan(final Llama tail) {
        this.caravanHead = tail;
        this.caravanHead.caravanTail = this;
    }

    public boolean hasCaravanTail() {
        return this.caravanTail != null;
    }

    public boolean inCaravan() {
        return this.caravanHead != null;
    }

    public Llama getCaravanHead() {
        return this.caravanHead;
    }

    @Override // net.minecraft.world.entity.PathfinderMob
    protected double followLeashSpeed() {
        return 2.0d;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Leashable
    public boolean supportQuadLeash() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void followMommy(final ServerLevel level) {
        if (!inCaravan() && isBaby()) {
            super.followMommy(level);
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public boolean canEatGrass() {
        return false;
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public void performRangedAttack(final LivingEntity target, final float power) {
        spit(target);
    }

    @Override // net.minecraft.world.entity.monster.RangedAttackMob
    public float rangedAttackUncertainty(final Level level) {
        return 10.0f;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.75d * getEyeHeight(), getBbWidth() * 0.5d);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Entity
    protected Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        return getDefaultPassengerAttachmentPoint(this, passenger, dimensions.attachments());
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Llama$LlamaHurtByTargetGoal.class */
    private static class LlamaHurtByTargetGoal extends HurtByTargetGoal {
        public LlamaHurtByTargetGoal(final Llama llama) {
            super(llama, new Class[0]);
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            Mob mob = this.mob;
            if (mob instanceof Llama) {
                Llama llama = (Llama) mob;
                if (llama.didSpit) {
                    llama.setDidSpit(false);
                    return false;
                }
            }
            return super.canContinueToUse();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Llama$LlamaAttackWolfGoal.class */
    private static class LlamaAttackWolfGoal extends NearestAttackableTargetGoal<Wolf> {
        public LlamaAttackWolfGoal(final Llama llama) {
            super(llama, Wolf.class, 16, false, true, target, level -> {
                return !((Wolf) target).isTame();
            });
        }

        @Override // net.minecraft.world.entity.ai.goal.target.TargetGoal
        protected double getFollowDistance() {
            return super.getFollowDistance() * 0.25d;
        }
    }
}
