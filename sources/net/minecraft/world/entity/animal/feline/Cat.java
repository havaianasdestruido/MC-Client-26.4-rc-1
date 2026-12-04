package net.minecraft.world.entity.animal.feline;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.CatLieOnBlockGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.CatSoundVariant;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/feline/Cat.class */
public class Cat extends TamableAnimal {
    public static final double TEMPT_SPEED_MOD = 0.6d;
    public static final double WALK_SPEED_MOD = 0.8d;
    public static final double SPRINT_SPEED_MOD = 1.33d;
    private static final EntityDataAccessor<Holder<CatVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.CAT_VARIANT);
    private static final EntityDataAccessor<Boolean> IS_LYING = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RELAX_STATE_ONE = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Holder<CatSoundVariant>> DATA_SOUND_VARIANT_ID = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.CAT_SOUND_VARIANT);
    private static final ResourceKey<CatVariant> DEFAULT_VARIANT = CatVariants.BLACK;
    private static final DyeColor DEFAULT_COLLAR_COLOR = DyeColor.RED;
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.3f, 0.35f).withEyeHeight(0.34375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.3125f, 0.0f));
    private CatAvoidEntityGoal<Player> avoidPlayersGoal;
    private TemptGoal temptGoal;
    private float lieDownAmount;
    private float lieDownAmountO;
    private float lieDownAmountTail;
    private float lieDownAmountOTail;
    private boolean isLyingOnTopOfSleepingPlayer;
    private float relaxStateOneAmount;
    private float relaxStateOneAmountO;

    public Cat(final EntityType<? extends Cat> type, final Level level) {
        super(type, level);
        reassessTameGoals();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.temptGoal = new CatTemptGoal(this, 0.6d, i -> {
            return i.is((TagKey) ItemTags.CAT_FOOD);
        }, true);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TamableAnimal.TamableAnimalPanicGoal(this, 1.5d));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new CatRelaxOnOwnerGoal(this));
        this.goalSelector.addGoal(4, this.temptGoal);
        this.goalSelector.addGoal(5, new CatLieOnBlockGoal(this, 1.1d, 8));
        this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0d, 10.0f, 5.0f));
        this.goalSelector.addGoal(7, new CatSitOnBlockGoal(this, 0.8d));
        this.goalSelector.addGoal(8, new LeapAtTargetGoal(this, 0.3f));
        this.goalSelector.addGoal(9, new OcelotAttackGoal(this));
        this.goalSelector.addGoal(10, new BreedGoal(this, 0.8d));
        this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.8d, 1.0000001E-5f));
        this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.targetSelector.addGoal(1, new NonTameRandomTargetGoal(this, Rabbit.class, false, null));
        this.targetSelector.addGoal(1, new NonTameRandomTargetGoal(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    public Holder<CatVariant> getVariant() {
        return (Holder) this.entityData.get(DATA_VARIANT_ID);
    }

    private void setVariant(final Holder<CatVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    private Holder<CatSoundVariant> getSoundVariant() {
        return (Holder) this.entityData.get(DATA_SOUND_VARIANT_ID);
    }

    private void setSoundVariant(final Holder<CatSoundVariant> soundVariant) {
        this.entityData.set(DATA_SOUND_VARIANT_ID, soundVariant);
    }

    private CatSoundVariant.CatSoundSet getSoundSet() {
        return isBaby() ? getSoundVariant().value().babySounds() : getSoundVariant().value().adultSounds();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.CAT_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        if (type == DataComponents.CAT_SOUND_VARIANT) {
            return (T) castComponentValue(type, getSoundVariant());
        }
        if (type == DataComponents.CAT_COLLAR) {
            return (T) castComponentValue(type, getCollarColor());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.CAT_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.CAT_SOUND_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.CAT_COLLAR);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.CAT_VARIANT) {
            setVariant((Holder) castComponentValue(DataComponents.CAT_VARIANT, value));
            return true;
        } else if (type == DataComponents.CAT_SOUND_VARIANT) {
            setSoundVariant((Holder) castComponentValue(DataComponents.CAT_SOUND_VARIANT, value));
            return true;
        } else if (type == DataComponents.CAT_COLLAR) {
            setCollarColor((DyeColor) castComponentValue(DataComponents.CAT_COLLAR, value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }

    public void setLying(final boolean value) {
        this.entityData.set(IS_LYING, Boolean.valueOf(value));
    }

    public boolean isLying() {
        return ((Boolean) this.entityData.get(IS_LYING)).booleanValue();
    }

    private void setRelaxStateOne(final boolean value) {
        this.entityData.set(RELAX_STATE_ONE, Boolean.valueOf(value));
    }

    private boolean isRelaxStateOne() {
        return ((Boolean) this.entityData.get(RELAX_STATE_ONE)).booleanValue();
    }

    public DyeColor getCollarColor() {
        return DyeColor.byId(((Integer) this.entityData.get(DATA_COLLAR_COLOR)).intValue());
    }

    private void setCollarColor(final DyeColor color) {
        this.entityData.set(DATA_COLLAR_COLOR, Integer.valueOf(color.getId()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        Registry<CatSoundVariant> catSoundVariants = registryAccess().lookupOrThrow((ResourceKey) Registries.CAT_SOUND_VARIANT);
        entityData.define(DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(registryAccess(), DEFAULT_VARIANT));
        EntityDataAccessor<Holder<CatSoundVariant>> entityDataAccessor = DATA_SOUND_VARIANT_ID;
        Optional<Holder.Reference<CatSoundVariant>> optional = catSoundVariants.get(CatSoundVariants.CLASSIC);
        Objects.requireNonNull(catSoundVariants);
        entityData.define(entityDataAccessor, (Holder) optional.or(this::getAny).orElseThrow());
        entityData.define(IS_LYING, false);
        entityData.define(RELAX_STATE_ONE, false);
        entityData.define(DATA_COLLAR_COLOR, Integer.valueOf(DEFAULT_COLLAR_COLOR.getId()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, getVariant());
        getSoundVariant().unwrapKey().ifPresent(soundVariant -> {
            output.store("sound_variant", ResourceKey.codec(Registries.CAT_SOUND_VARIANT), soundVariant);
        });
        output.store("CollarColor", DyeColor.LEGACY_ID_CODEC, getCollarColor());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.TamableAnimal, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, Registries.CAT_VARIANT).ifPresent(this::setVariant);
        input.read("sound_variant", ResourceKey.codec(Registries.CAT_SOUND_VARIANT)).flatMap(soundVariant -> {
            return registryAccess().lookupOrThrow((ResourceKey) Registries.CAT_SOUND_VARIANT).get(soundVariant);
        }).ifPresent(this::setSoundVariant);
        setCollarColor((DyeColor) input.read("CollarColor", DyeColor.LEGACY_ID_CODEC).orElse(DEFAULT_COLLAR_COLOR));
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public void customServerAiStep(final ServerLevel level) {
        if (getMoveControl().hasWanted()) {
            double speed = getMoveControl().getSpeedModifier();
            if (speed == 0.6d) {
                setPose(Pose.CROUCHING);
                setSprinting(false);
                return;
            } else if (speed == 1.33d) {
                setPose(Pose.STANDING);
                setSprinting(true);
                return;
            } else {
                setPose(Pose.STANDING);
                setSprinting(false);
                return;
            }
        }
        setPose(Pose.STANDING);
        setSprinting(false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isTame()) {
            if (isInLove()) {
                return (SoundEvent) getSoundSet().purrSound().map((v0) -> {
                    return v0.value();
                }).orElse(null);
            }
            if (this.random.nextInt(4) == 0) {
                return (SoundEvent) getSoundSet().purreowSound().map((v0) -> {
                    return v0.value();
                }).orElse(null);
            }
            return (SoundEvent) getSoundSet().ambientSound().map((v0) -> {
                return v0.value();
            }).orElse(null);
        }
        return (SoundEvent) getSoundSet().strayAmbientSound().map((v0) -> {
            return v0.value();
        }).orElse(null);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 120;
    }

    public void hiss() {
        getSoundSet().hissSound().ifPresent(this::makeSound);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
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

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.ATTACK_DAMAGE, 3.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal
    public void playEatingSound() {
        getSoundSet().eatSound().ifPresent(this::playSound);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (this.temptGoal != null && this.temptGoal.isRunning() && !isTame() && this.tickCount % 100 == 0) {
            getSoundSet().begForFoodSound().ifPresent(this::playSound);
        }
        handleLieDown();
    }

    private void handleLieDown() {
        if ((isLying() || isRelaxStateOne()) && this.tickCount % 5 == 0) {
            getSoundSet().purrSound().ifPresent(s -> {
                playSound(s, 0.6f + (0.4f * (this.random.nextFloat() - this.random.nextFloat())), 1.0f);
            });
        }
        updateLieDownAmount();
        updateRelaxStateOneAmount();
        this.isLyingOnTopOfSleepingPlayer = false;
        if (isLying()) {
            BlockPos catPos = blockPosition();
            List<Player> players = level().getEntitiesOfClass(Player.class, new AABB(catPos).inflate(2.0d, 2.0d, 2.0d));
            for (Player player : players) {
                if (player.isSleeping()) {
                    this.isLyingOnTopOfSleepingPlayer = true;
                    return;
                }
            }
        }
    }

    public boolean isLyingOnTopOfSleepingPlayer() {
        return this.isLyingOnTopOfSleepingPlayer;
    }

    private void updateLieDownAmount() {
        this.lieDownAmountO = this.lieDownAmount;
        this.lieDownAmountOTail = this.lieDownAmountTail;
        if (isLying()) {
            this.lieDownAmount = Math.min(1.0f, this.lieDownAmount + 0.15f);
            this.lieDownAmountTail = Math.min(1.0f, this.lieDownAmountTail + 0.08f);
            return;
        }
        this.lieDownAmount = Math.max(0.0f, this.lieDownAmount - 0.22f);
        this.lieDownAmountTail = Math.max(0.0f, this.lieDownAmountTail - 0.13f);
    }

    private void updateRelaxStateOneAmount() {
        this.relaxStateOneAmountO = this.relaxStateOneAmount;
        if (isRelaxStateOne()) {
            this.relaxStateOneAmount = Math.min(1.0f, this.relaxStateOneAmount + 0.1f);
        } else {
            this.relaxStateOneAmount = Math.max(0.0f, this.relaxStateOneAmount - 0.13f);
        }
    }

    public float getLieDownAmount(final float a) {
        return Mth.lerp(a, this.lieDownAmountO, this.lieDownAmount);
    }

    public float getLieDownAmountTail(final float a) {
        return Mth.lerp(a, this.lieDownAmountOTail, this.lieDownAmountTail);
    }

    public float getRelaxStateOneAmount(final float a) {
        return Mth.lerp(a, this.relaxStateOneAmountO, this.relaxStateOneAmount);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Cat getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Cat baby = EntityTypes.CAT.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && (partner instanceof Cat)) {
            Cat partnerCat = (Cat) partner;
            if (this.random.nextBoolean()) {
                baby.setVariant(getVariant());
            } else {
                baby.setVariant(partnerCat.getVariant());
            }
            if (isTame()) {
                baby.setOwnerReference(getOwnerReference());
                baby.setTame(true, true);
                DyeColor parent1CollarColor = getCollarColor();
                DyeColor parent2CollarColor = partnerCat.getCollarColor();
                baby.setCollarColor(DyeColor.getMixedColor(level, parent1CollarColor, parent2CollarColor));
            }
        }
        return baby;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (isTame() && (partner instanceof Cat)) {
            Cat cat = (Cat) partner;
            return cat.isTame() && super.canMate(partner);
        }
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        SpawnGroupData groupData2 = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, blockPosition()), Registries.CAT_VARIANT).ifPresent((v1) -> {
            setVariant(v1);
        });
        setSoundVariant(CatSoundVariants.pickRandomSoundVariant(registryAccess(), level.getRandom()));
        return groupData2;
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isTame()) {
            if (isOwnedBy(player)) {
                if (itemStack.is((TagKey) ItemTags.CAT_COLLAR_DYES)) {
                    DyeColor color = (DyeColor) itemStack.get(DataComponents.DYE);
                    if (color != null && color != getCollarColor()) {
                        if (!level().isClientSide()) {
                            level().playSound((Entity) null, this, SoundEvents.DYE_USE, SoundSource.PLAYERS);
                            setCollarColor(color);
                            itemStack.consume(1, player);
                            setPersistenceRequired();
                        }
                        return InteractionResult.SUCCESS;
                    }
                } else if (isFood(itemStack) && canHealNaturally()) {
                    if (!level().isClientSide()) {
                        feed(player, hand, itemStack, 1.0f, 1.0f);
                    }
                    return InteractionResult.SUCCESS;
                }
                InteractionResult parentInteraction = super.mobInteract(player, hand);
                if (!parentInteraction.consumesAction()) {
                    setOrderedToSit(!isOrderedToSit());
                    return InteractionResult.SUCCESS;
                }
                return parentInteraction;
            }
        } else if (isFood(itemStack)) {
            if (!level().isClientSide()) {
                usePlayerItem(player, hand, itemStack);
                tryToTame(player);
                setPersistenceRequired();
                playEatingSound();
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult interact = super.mobInteract(player, hand);
        if (interact.consumesAction()) {
            setPersistenceRequired();
        }
        return interact;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.CAT_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return !isTame() && this.tickCount > 2400;
    }

    @Override // net.minecraft.world.entity.TamableAnimal
    public void setTame(final boolean isTame, final boolean includeSideEffects) {
        super.setTame(isTame, includeSideEffects);
        reassessTameGoals();
    }

    protected void reassessTameGoals() {
        if (this.avoidPlayersGoal == null) {
            this.avoidPlayersGoal = new CatAvoidEntityGoal<>(this, Player.class, 16.0f, 0.8d, 1.33d);
        }
        this.goalSelector.removeGoal(this.avoidPlayersGoal);
        if (!isTame()) {
            this.goalSelector.addGoal(4, this.avoidPlayersGoal);
        }
    }

    private void tryToTame(final Player player) {
        if (this.random.nextInt(3) == 0) {
            tame(player);
            setOrderedToSit(true);
            level().broadcastEntityEvent(this, (byte) 7);
            return;
        }
        level().broadcastEntityEvent(this, (byte) 6);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isSteppingCarefully() {
        return isCrouching() || super.isSteppingCarefully();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/feline/Cat$CatAvoidEntityGoal.class */
    public static class CatAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
        private final Cat cat;

        public CatAvoidEntityGoal(final Cat cat, final Class<T> avoidClass, final float maxDist, final double walkSpeedModifier, final double sprintSpeedModifier) {
            super(cat, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            this.cat = cat;
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.cat.isTame() && super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.AvoidEntityGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return !this.cat.isTame() && super.canContinueToUse();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/feline/Cat$CatTemptGoal.class */
    private static class CatTemptGoal extends TemptGoal {
        private Player selectedPlayer;
        private final Cat cat;

        public CatTemptGoal(final Cat mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare) {
            super(mob, speedModifier, items, canScare);
            this.cat = mob;
        }

        @Override // net.minecraft.world.entity.ai.goal.TemptGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            super.tick();
            if (this.selectedPlayer == null && this.mob.getRandom().nextInt(adjustedTickDelay(600)) == 0) {
                this.selectedPlayer = this.player;
            } else if (this.mob.getRandom().nextInt(adjustedTickDelay(500)) == 0) {
                this.selectedPlayer = null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.entity.ai.goal.TemptGoal
        public boolean canScare() {
            if (this.selectedPlayer != null && this.selectedPlayer.equals(this.player)) {
                return false;
            }
            return super.canScare();
        }

        @Override // net.minecraft.world.entity.ai.goal.TemptGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && !this.cat.isTame();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/feline/Cat$CatRelaxOnOwnerGoal.class */
    private static class CatRelaxOnOwnerGoal extends Goal {
        private final Cat cat;
        private Player ownerPlayer;
        private BlockPos goalPos;
        private int onBedTicks;

        public CatRelaxOnOwnerGoal(final Cat cat) {
            this.cat = cat;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!this.cat.isTame() || this.cat.isOrderedToSit()) {
                return false;
            }
            LivingEntity owner = this.cat.getOwner();
            if (owner instanceof Player) {
                Player playerOwner = (Player) owner;
                this.ownerPlayer = playerOwner;
                if (!owner.isSleeping() || this.cat.distanceToSqr(this.ownerPlayer) > 100.0d) {
                    return false;
                }
                BlockPos ownerPos = this.ownerPlayer.blockPosition();
                BlockState ownerPosState = this.cat.level().getBlockState(ownerPos);
                if (ownerPosState.is((TagKey) BlockTags.CATS_CAN_LIE_ON)) {
                    Optional map = ownerPosState.getOptionalValue(BedBlock.FACING).map(bedDir -> {
                        return ownerPos.relative(bedDir.getOpposite());
                    });
                    Objects.requireNonNull(ownerPos);
                    this.goalPos = (BlockPos) map.orElseGet(this::immutable);
                    return !spaceIsOccupied();
                }
                return false;
            }
            return false;
        }

        private boolean spaceIsOccupied() {
            List<Cat> cats = this.cat.level().getEntitiesOfClass(Cat.class, new AABB(this.goalPos).inflate(2.0d));
            for (Cat otherCat : cats) {
                if (otherCat != this.cat && (otherCat.isLying() || otherCat.isRelaxStateOne())) {
                    return true;
                }
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return (!this.cat.isTame() || this.cat.isOrderedToSit() || this.ownerPlayer == null || !this.ownerPlayer.isSleeping() || this.goalPos == null || spaceIsOccupied()) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            if (this.goalPos != null) {
                this.cat.setInSittingPose(false);
                this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.100000023841858d);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.cat.setLying(false);
            if (this.ownerPlayer.getSleepTimer() >= 100 && this.cat.level().getRandom().nextFloat() < ((Float) this.cat.level().environmentAttributes().getValue(EnvironmentAttributes.CAT_WAKING_UP_GIFT_CHANCE, this.cat.position())).floatValue()) {
                giveMorningGift();
            }
            this.onBedTicks = 0;
            this.cat.setRelaxStateOne(false);
            this.cat.getNavigation().stop();
        }

        private void giveMorningGift() {
            RandomSource random = this.cat.getRandom();
            BlockPos.MutableBlockPos catPos = new BlockPos.MutableBlockPos();
            catPos.set(this.cat.isLeashed() ? this.cat.getLeashHolder().blockPosition() : this.cat.blockPosition());
            this.cat.randomTeleport((catPos.getX() + random.nextInt(11)) - 5, (catPos.getY() + random.nextInt(5)) - 2, (catPos.getZ() + random.nextInt(11)) - 5, false, BlockTags.CAT_DOES_NOT_TELEPORT_TO);
            catPos.set(this.cat.blockPosition());
            this.cat.dropFromGiftLootTable(getServerLevel(this.cat), BuiltInLootTables.CAT_MORNING_GIFT, level, itemStack -> {
                level.addFreshEntity(new ItemEntity(level, catPos.getX() - Mth.sin(this.cat.yBodyRot * 0.017453292f), catPos.getY(), catPos.getZ() + Mth.cos(this.cat.yBodyRot * 0.017453292f), itemStack));
            });
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (this.ownerPlayer != null && this.goalPos != null) {
                this.cat.setInSittingPose(false);
                this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.100000023841858d);
                if (this.cat.distanceToSqr(this.ownerPlayer) < 2.5d) {
                    this.onBedTicks++;
                    if (this.onBedTicks > adjustedTickDelay(16)) {
                        this.cat.setLying(true);
                        this.cat.setRelaxStateOne(false);
                        return;
                    }
                    this.cat.lookAt(this.ownerPlayer, 45.0f, 45.0f);
                    this.cat.setRelaxStateOne(true);
                    return;
                }
                this.cat.setLying(false);
            }
        }
    }
}
