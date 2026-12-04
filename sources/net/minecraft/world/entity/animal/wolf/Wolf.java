package net.minecraft.world.entity.animal.wolf;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/wolf/Wolf.class */
public class Wolf extends TamableAnimal implements NeutralMob {
    private static final float START_HEALTH = 8.0f;
    private static final float TAME_HEALTH = 40.0f;
    private static final float ARMOR_REPAIR_UNIT = 0.125f;
    public static final float DEFAULT_TAIL_ANGLE = 0.62831855f;
    private float interestedAngle;
    private float interestedAngleO;
    private boolean isWet;
    private boolean isShaking;
    private float shakeAnim;
    private float shakeAnimO;
    private EntityReference<LivingEntity> persistentAngerTarget;
    private static final EntityDataAccessor<Boolean> DATA_INTERESTED_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> DATA_ANGER_END_TIME = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Holder<WolfVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.WOLF_VARIANT);
    private static final EntityDataAccessor<Holder<WolfSoundVariant>> DATA_SOUND_VARIANT_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.WOLF_SOUND_VARIANT);
    public static final TargetingConditions.Selector PREY_SELECTOR = target, level -> {
        return target.is((LivingEntity) EntityTypes.SHEEP) || target.is((LivingEntity) EntityTypes.RABBIT) || target.is((LivingEntity) EntityTypes.FOX);
    };
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.3f, 0.425f).withEyeHeight(0.34375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.4375f, 0.0f));
    private static final DyeColor DEFAULT_COLLAR_COLOR = DyeColor.RED;
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);

    public Wolf(final EntityType<? extends Wolf> type, final Level level) {
        super(type, level);
        setTame(false, false);
        setPathfindingMalus(PathType.POWDER_SNOW, -1.0f);
        setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, -1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TamableAnimal.TamableAnimalPanicGoal(this, 1.5d, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new WolfAvoidEntityGoal(this, this, Llama.class, 24.0f, 1.5d, 1.5d));
        this.goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.4f));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0d, true));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0d, 10.0f, 2.0f));
        this.goalSelector.addGoal(7, new BreedGoal(this, 1.0d));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.goalSelector.addGoal(9, new BegGoal(this, 8.0f));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal(this, Animal.class, false, PREY_SELECTOR));
        this.targetSelector.addGoal(6, new NonTameRandomTargetGoal(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
        this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, AbstractSkeleton.class, false));
        this.targetSelector.addGoal(8, new ResetUniversalAngerTargetGoal(this, true));
    }

    public Identifier getTexture() {
        WolfVariant variant = getVariant().value();
        WolfVariant.AssetInfo assetInfo = isBaby() ? variant.babyInfo() : variant.adultInfo();
        if (isTame()) {
            return assetInfo.tame().texturePath();
        }
        if (isAngry()) {
            return assetInfo.angry().texturePath();
        }
        return assetInfo.wild().texturePath();
    }

    private Holder<WolfVariant> getVariant() {
        return (Holder) this.entityData.get(DATA_VARIANT_ID);
    }

    private void setVariant(final Holder<WolfVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    private Holder<WolfSoundVariant> getSoundVariant() {
        return (Holder) this.entityData.get(DATA_SOUND_VARIANT_ID);
    }

    private WolfSoundVariant.WolfSoundSet getSoundSet() {
        return isBaby() ? getSoundVariant().value().babySounds() : getSoundVariant().value().adultSounds();
    }

    private void setSoundVariant(final Holder<WolfSoundVariant> soundVariant) {
        this.entityData.set(DATA_SOUND_VARIANT_ID, soundVariant);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.WOLF_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        if (type == DataComponents.WOLF_SOUND_VARIANT) {
            return (T) castComponentValue(type, getSoundVariant());
        }
        if (type == DataComponents.WOLF_COLLAR) {
            return (T) castComponentValue(type, getCollarColor());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.WOLF_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.WOLF_SOUND_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.WOLF_COLLAR);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.WOLF_VARIANT) {
            setVariant((Holder) castComponentValue(DataComponents.WOLF_VARIANT, value));
            return true;
        } else if (type == DataComponents.WOLF_SOUND_VARIANT) {
            setSoundVariant((Holder) castComponentValue(DataComponents.WOLF_SOUND_VARIANT, value));
            return true;
        } else if (type == DataComponents.WOLF_COLLAR) {
            setCollarColor((DyeColor) castComponentValue(DataComponents.WOLF_COLLAR, value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.MAX_HEALTH, 8.0d).add(Attributes.ATTACK_DAMAGE, 4.0d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        Registry<WolfSoundVariant> wolfSoundVariants = registryAccess().lookupOrThrow((ResourceKey) Registries.WOLF_SOUND_VARIANT);
        entityData.define(DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(registryAccess(), WolfVariants.DEFAULT));
        EntityDataAccessor<Holder<WolfSoundVariant>> entityDataAccessor = DATA_SOUND_VARIANT_ID;
        Optional<Holder.Reference<WolfSoundVariant>> optional = wolfSoundVariants.get(WolfSoundVariants.CLASSIC);
        Objects.requireNonNull(wolfSoundVariants);
        entityData.define(entityDataAccessor, (Holder) optional.or(this::getAny).orElseThrow());
        entityData.define(DATA_INTERESTED_ID, false);
        entityData.define(DATA_COLLAR_COLOR, Integer.valueOf(DEFAULT_COLLAR_COLOR.getId()));
        entityData.define(DATA_ANGER_END_TIME, -1L);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        getSoundSet().stepSound().ifPresent(s -> {
            playSound(s, 0.15f, 1.0f);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("CollarColor", DyeColor.LEGACY_ID_CODEC, getCollarColor());
        VariantUtils.writeVariant(output, getVariant());
        addPersistentAngerSaveData(output);
        getSoundVariant().unwrapKey().ifPresent(soundVariant -> {
            output.store("sound_variant", ResourceKey.codec(Registries.WOLF_SOUND_VARIANT), soundVariant);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, Registries.WOLF_VARIANT).ifPresent(this::setVariant);
        setCollarColor((DyeColor) input.read("CollarColor", DyeColor.LEGACY_ID_CODEC).orElse(DEFAULT_COLLAR_COLOR));
        readPersistentAngerSaveData(level(), input);
        input.read("sound_variant", ResourceKey.codec(Registries.WOLF_SOUND_VARIANT)).flatMap(soundVariant -> {
            return registryAccess().lookupOrThrow((ResourceKey) Registries.WOLF_SOUND_VARIANT).get(soundVariant);
        }).ifPresent(this::setSoundVariant);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/wolf/Wolf$WolfPackData.class */
    public static class WolfPackData extends AgeableMob.AgeableMobGroupData {
        public final Holder<WolfVariant> type;

        public WolfPackData(final Holder<WolfVariant> type) {
            super(false);
            this.type = type;
        }
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        if (groupData instanceof WolfPackData) {
            WolfPackData wolfGroupData = (WolfPackData) groupData;
            setVariant(wolfGroupData.type);
        } else {
            Optional<? extends Holder<WolfVariant>> selectedVariant = VariantUtils.selectVariantToSpawn(SpawnContext.create(level, blockPosition()), Registries.WOLF_VARIANT);
            if (selectedVariant.isPresent()) {
                setVariant((Holder) selectedVariant.get());
                groupData = new WolfPackData((Holder) selectedVariant.get());
            }
        }
        setSoundVariant(WolfSoundVariants.pickRandomSoundVariant(registryAccess(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isAngry()) {
            return (SoundEvent) getSoundSet().growlSound().map((v0) -> {
                return v0.value();
            }).orElse(null);
        }
        if (this.random.nextInt(3) == 0) {
            if (isTame() && getHealth() < 20.0f) {
                return (SoundEvent) getSoundSet().whineSound().map((v0) -> {
                    return v0.value();
                }).orElse(null);
            }
            return (SoundEvent) getSoundSet().pantSound().map((v0) -> {
                return v0.value();
            }).orElse(null);
        }
        return (SoundEvent) getSoundSet().ambientSound().map((v0) -> {
            return v0.value();
        }).orElse(null);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        if (canArmorAbsorb(source)) {
            return SoundEvents.WOLF_ARMOR_DAMAGE;
        }
        return (SoundEvent) getSoundSet().hurtSound().map((v0) -> {
            return v0.value();
        }).orElse(null);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return (SoundEvent) getSoundSet().deathSound().map((v0) -> {
            return v0.value();
        }).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 0.4f;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() && this.isWet && !this.isShaking && !isPathFinding() && onGround()) {
            this.isShaking = true;
            this.shakeAnim = 0.0f;
            this.shakeAnimO = 0.0f;
            level().broadcastEntityEvent(this, (byte) 8);
        }
        if (!level().isClientSide()) {
            updatePersistentAnger((ServerLevel) level(), true);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!isAlive()) {
            return;
        }
        this.interestedAngleO = this.interestedAngle;
        if (isInterested()) {
            this.interestedAngle += (1.0f - this.interestedAngle) * 0.4f;
        } else {
            this.interestedAngle += (0.0f - this.interestedAngle) * 0.4f;
        }
        if (isInWaterOrRain()) {
            this.isWet = true;
            if (this.isShaking && !level().isClientSide()) {
                level().broadcastEntityEvent(this, (byte) 56);
                cancelShake();
            }
        } else if ((this.isWet || this.isShaking) && this.isShaking) {
            if (this.shakeAnim == 0.0f) {
                playSound(SoundEvents.WOLF_SHAKE, getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
                gameEvent(GameEvent.ENTITY_ACTION);
            }
            this.shakeAnimO = this.shakeAnim;
            this.shakeAnim += 0.05f;
            if (this.shakeAnimO >= 2.0f) {
                this.isWet = false;
                this.isShaking = false;
                this.shakeAnimO = 0.0f;
                this.shakeAnim = 0.0f;
            }
            if (this.shakeAnim > 0.4f) {
                float yt = (float) getY();
                int shakeCount = (int) (Mth.sin((this.shakeAnim - 0.4f) * 3.1415927f) * 7.0f);
                Vec3 movement = getDeltaMovement();
                for (int i = 0; i < shakeCount; i++) {
                    float xo = ((this.random.nextFloat() * 2.0f) - 1.0f) * getBbWidth() * 0.5f;
                    float zo = ((this.random.nextFloat() * 2.0f) - 1.0f) * getBbWidth() * 0.5f;
                    level().addParticle(ParticleTypes.SPLASH, getX() + xo, yt + 0.8f, getZ() + zo, movement.x, movement.y, movement.z);
                }
            }
        }
    }

    private void cancelShake() {
        this.isShaking = false;
        this.shakeAnim = 0.0f;
        this.shakeAnimO = 0.0f;
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.LivingEntity
    public void die(final DamageSource source) {
        this.isWet = false;
        this.isShaking = false;
        this.shakeAnimO = 0.0f;
        this.shakeAnim = 0.0f;
        super.die(source);
    }

    public float getWetShade(final float a) {
        if (!this.isWet) {
            return 1.0f;
        }
        return Math.min(0.75f + ((Mth.lerp(a, this.shakeAnimO, this.shakeAnim) / 2.0f) * 0.25f), 1.0f);
    }

    public float getShakeAnim(final float a) {
        return Mth.lerp(a, this.shakeAnimO, this.shakeAnim);
    }

    public float getHeadRollAngle(final float a) {
        return Mth.lerp(a, this.interestedAngleO, this.interestedAngle) * 0.15f * 3.1415927f;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxHeadXRot() {
        if (isInSittingPose()) {
            return 20;
        }
        return super.getMaxHeadXRot();
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isInvulnerableTo(level, source)) {
            return false;
        }
        setOrderedToSit(false);
        return super.hurtServer(level, source, damage);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.LivingEntity
    public void actuallyHurt(final ServerLevel level, final DamageSource source, final float damage) {
        if (!canArmorAbsorb(source)) {
            super.actuallyHurt(level, source, damage);
            return;
        }
        ItemStack armorBefore = getBodyArmorItem();
        int damageBefore = armorBefore.getDamageValue();
        int maxDamage = armorBefore.getMaxDamage();
        armorBefore.hurtAndBreak(Mth.ceil(damage), this, EquipmentSlot.BODY);
        if (Crackiness.WOLF_ARMOR.byDamage(damageBefore, maxDamage) != Crackiness.WOLF_ARMOR.byDamage(getBodyArmorItem())) {
            playSound(SoundEvents.WOLF_ARMOR_CRACK);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.ARMADILLO_SCUTE), getX(), getY() + 1.0d, getZ(), 20, 0.2d, 0.1d, 0.2d, 0.1d);
        }
    }

    private boolean canArmorAbsorb(final DamageSource source) {
        return getBodyArmorItem().is((ItemStack) Items.WOLF_ARMOR) && !source.is(DamageTypeTags.BYPASSES_WOLF_ARMOR);
    }

    @Override // net.minecraft.world.entity.TamableAnimal
    protected void applyTamingSideEffects() {
        if (isTame()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0d);
            setHealth(TAME_HEALTH);
            return;
        }
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(8.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void hurtArmor(final DamageSource damageSource, final float damage) {
        doHurtEquipment(damageSource, damage, EquipmentSlot.BODY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public boolean canShearEquipment(final Player player) {
        return isOwnedBy(player);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isTame()) {
            if (isFood(itemStack) && canHealNaturally()) {
                feed(player, hand, itemStack, 2.0f, 2.0f);
                return InteractionResult.SUCCESS;
            }
            if (itemStack.is((TagKey) ItemTags.WOLF_COLLAR_DYES) && isOwnedBy(player)) {
                DyeColor color = (DyeColor) itemStack.get(DataComponents.DYE);
                if (color != null && color != getCollarColor()) {
                    level().playSound(player, this, SoundEvents.DYE_USE, SoundSource.PLAYERS);
                    setCollarColor(color);
                    itemStack.consume(1, player);
                    return InteractionResult.SUCCESS;
                }
            } else if (isEquippableInSlot(itemStack, EquipmentSlot.BODY) && !isWearingBodyArmor() && isOwnedBy(player) && !isBaby()) {
                setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, itemStack.copyWithCount(1));
                itemStack.consume(1, player);
                return InteractionResult.SUCCESS;
            } else if (isInSittingPose() && isWearingBodyArmor() && isOwnedBy(player) && getBodyArmorItem().isDamaged() && getBodyArmorItem().isValidRepairItem(itemStack)) {
                itemStack.shrink(1);
                playSound(SoundEvents.WOLF_ARMOR_REPAIR);
                ItemStack armor = getBodyArmorItem();
                int repairUnit = (int) (armor.getMaxDamage() * ARMOR_REPAIR_UNIT);
                armor.setDamageValue(Math.max(0, armor.getDamageValue() - repairUnit));
                return InteractionResult.SUCCESS;
            }
            InteractionResult interactionResult = super.mobInteract(player, hand);
            if (!interactionResult.consumesAction() && isOwnedBy(player)) {
                setOrderedToSit(!isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                setTarget(null);
                return InteractionResult.SUCCESS.withoutItem();
            }
            return interactionResult;
        } else if (!level().isClientSide() && itemStack.is((ItemStack) Items.BONE) && !isAngry()) {
            itemStack.consume(1, player);
            tryToTame(player);
            return InteractionResult.SUCCESS_SERVER;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    private void tryToTame(final Player player) {
        if (this.random.nextInt(3) == 0) {
            tame(player);
            this.navigation.stop();
            setTarget(null);
            setOrderedToSit(true);
            level().broadcastEntityEvent(this, (byte) 7);
            return;
        }
        level().broadcastEntityEvent(this, (byte) 6);
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 8) {
            this.isShaking = true;
            this.shakeAnim = 0.0f;
            this.shakeAnimO = 0.0f;
        } else if (id == 56) {
            cancelShake();
        } else {
            super.handleEntityEvent(id);
        }
    }

    public float getTailAngle() {
        if (isAngry()) {
            return 1.5393804f;
        }
        if (isTame()) {
            float maxHealth = getMaxHealth();
            float damageRatio = (maxHealth - getHealth()) / maxHealth;
            return (0.55f - (damageRatio * 0.4f)) * 3.1415927f;
        }
        return 0.62831855f;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.WOLF_FOOD);
    }

    @Override // net.minecraft.world.entity.Mob
    public int getMaxSpawnClusterSize() {
        return 8;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public long getPersistentAngerEndTime() {
        return ((Long) this.entityData.get(DATA_ANGER_END_TIME)).longValue();
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerEndTime(final long endTime) {
        this.entityData.set(DATA_ANGER_END_TIME, Long.valueOf(endTime));
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void startPersistentAngerTimer() {
        setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override // net.minecraft.world.entity.NeutralMob
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> persistentAngerTarget) {
        this.persistentAngerTarget = persistentAngerTarget;
    }

    public DyeColor getCollarColor() {
        return DyeColor.byId(((Integer) this.entityData.get(DATA_COLLAR_COLOR)).intValue());
    }

    private void setCollarColor(final DyeColor color) {
        this.entityData.set(DATA_COLLAR_COLOR, Integer.valueOf(color.getId()));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Wolf getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Wolf baby = EntityTypes.WOLF.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && (partner instanceof Wolf)) {
            Wolf partnerWolf = (Wolf) partner;
            if (this.random.nextBoolean()) {
                baby.setVariant(getVariant());
            } else {
                baby.setVariant(partnerWolf.getVariant());
            }
            if (isTame()) {
                baby.setOwnerReference(getOwnerReference());
                baby.setTame(true, true);
                DyeColor parent1CollarColor = getCollarColor();
                DyeColor parent2CollarColor = partnerWolf.getCollarColor();
                baby.setCollarColor(DyeColor.getMixedColor(level, parent1CollarColor, parent2CollarColor));
            }
            baby.setSoundVariant(WolfSoundVariants.pickRandomSoundVariant(registryAccess(), this.random));
        }
        return baby;
    }

    public void setIsInterested(final boolean value) {
        this.entityData.set(DATA_INTERESTED_ID, Boolean.valueOf(value));
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner != this && isTame() && (partner instanceof Wolf)) {
            Wolf wolf = (Wolf) partner;
            return wolf.isTame() && !wolf.isInSittingPose() && isInLove() && wolf.isInLove();
        }
        return false;
    }

    public boolean isInterested() {
        return ((Boolean) this.entityData.get(DATA_INTERESTED_ID)).booleanValue();
    }

    @Override // net.minecraft.world.entity.TamableAnimal
    public boolean wantsToAttack(final LivingEntity target, final LivingEntity owner) {
        if ((target instanceof Creeper) || (target instanceof Ghast) || (target instanceof ArmorStand)) {
            return false;
        }
        if (target instanceof Wolf) {
            Wolf wolfTarget = (Wolf) target;
            return (wolfTarget.isTame() && wolfTarget.getOwner() == owner) ? false : true;
        }
        if (target instanceof Player) {
            Player playerTarget = (Player) target;
            if (owner instanceof Player) {
                Player playerOwner = (Player) owner;
                if (!playerOwner.canHarmPlayer(playerTarget)) {
                    return false;
                }
            }
        }
        if (target instanceof AbstractHorse) {
            AbstractHorse horse = (AbstractHorse) target;
            if (horse.isTamed()) {
                return false;
            }
        }
        if (target instanceof TamableAnimal) {
            TamableAnimal animal = (TamableAnimal) target;
            if (animal.isTame()) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return !isAngry();
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.6f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    public static boolean checkWolfSpawnRules(final EntityType<Wolf> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.WOLVES_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/wolf/Wolf$WolfAvoidEntityGoal.class */
    private class WolfAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
        private final Wolf wolf;
        final /* synthetic */ Wolf this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public WolfAvoidEntityGoal(final Wolf this$0, final Wolf wolf, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(wolf, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.wolf = wolf;
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && (this.toAvoid instanceof Llama) && !this.wolf.isTame() && avoidLlama((Llama) this.toAvoid);
        }

        private boolean avoidLlama(final Llama llama) {
            return llama.getStrength() >= this.this$0.random.nextInt(5);
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.setTarget(null);
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.this$0.setTarget(null);
            super.tick();
        }
    }
}
