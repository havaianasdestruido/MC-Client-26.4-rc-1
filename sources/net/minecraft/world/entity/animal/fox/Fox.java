package net.minecraft.world.entity.animal.fox;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.JumpGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox.class */
public class Fox extends Animal {
    private static final float BABY_SCALE = 0.6f;
    private static final int FLAG_SITTING = 1;
    public static final int FLAG_CROUCHING = 4;
    public static final int FLAG_INTERESTED = 8;
    public static final int FLAG_POUNCING = 16;
    private static final int FLAG_SLEEPING = 32;
    private static final int FLAG_FACEPLANTED = 64;
    private static final int FLAG_DEFENDING = 128;
    private static final int MIN_TICKS_BEFORE_EAT = 600;
    private static final boolean DEFAULT_SLEEPING = false;
    private static final boolean DEFAULT_SITTING = false;
    private static final boolean DEFAULT_CROUCHING = false;
    private Goal landTargetGoal;
    private Goal turtleEggTargetGoal;
    private Goal fishTargetGoal;
    private float interestedAngle;
    private float interestedAngleO;
    private float crouchAmount;
    private float crouchAmountO;
    private static final float MAX_CROUCH_AMOUNT = 5.0f;
    private int ticksSinceEaten;
    private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_TRUSTED_ID_0 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_TRUSTED_ID_1 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> {
        return !e.hasPickUpDelay() && e.isAlive();
    };
    private static final Predicate<Entity> TRUSTED_TARGET_SELECTOR = entity -> {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            return livingEntity.getLastHurtMob() != null && livingEntity.getLastHurtMobTimestamp() < livingEntity.tickCount + 600;
        }
        return false;
    };
    private static final Predicate<Entity> STALKABLE_PREY = entity -> {
        return (entity instanceof Chicken) || (entity instanceof Rabbit);
    };
    private static final Predicate<Entity> AVOID_PLAYERS = entity -> {
        return !entity.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    };
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.FOX.getDimensions().scale(0.6f).withEyeHeight(0.34375f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.375f, 0.0f));
    private static final Codec<List<EntityReference<LivingEntity>>> TRUSTED_LIST_CODEC = EntityReference.codec().listOf();

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$Variant.class */
    public enum Variant implements StringRepresentable {
        RED(0, "red"),
        SNOW(1, "snow");
        
        private final int id;
        private final String name;
        public static final Variant DEFAULT = RED;
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.getId();
        });

        Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int getId() {
            return this.id;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }

        public static Variant byBiome(final Holder<Biome> biome) {
            return biome.is(BiomeTags.SPAWNS_SNOW_FOXES) ? SNOW : RED;
        }
    }

    public Fox(final EntityType<? extends Fox> type, final Level level) {
        super(type, level);
        this.lookControl = new FoxLookControl(this);
        this.moveControl = new FoxMoveControl(this);
        setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, 0.0f);
        setPathfindingMalus(PathType.DAMAGING, 0.0f);
        setCanPickUpLoot(true);
        getNavigation().setRequiredPathLength(32.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_TRUSTED_ID_0, Optional.empty());
        entityData.define(DATA_TRUSTED_ID_1, Optional.empty());
        entityData.define(DATA_TYPE_ID, Integer.valueOf(Variant.DEFAULT.getId()));
        entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void registerGoals() {
        this.landTargetGoal = new NearestAttackableTargetGoal(this, Animal.class, 10, false, false, target, level -> {
            return (target instanceof Chicken) || (target instanceof Rabbit);
        });
        this.turtleEggTargetGoal = new NearestAttackableTargetGoal(this, Turtle.class, 10, false, false, Turtle.BABY_ON_LAND_SELECTOR);
        this.fishTargetGoal = new NearestAttackableTargetGoal(this, AbstractFish.class, 20, false, false, target2, level2 -> {
            return target2 instanceof AbstractSchoolingFish;
        });
        this.goalSelector.addGoal(0, new FoxFloatGoal(this));
        this.goalSelector.addGoal(0, new ClimbOnTopOfPowderSnowGoal(this, level()));
        this.goalSelector.addGoal(1, new FaceplantGoal(this));
        this.goalSelector.addGoal(2, new FoxPanicGoal(this, 2.2d));
        this.goalSelector.addGoal(3, new FoxBreedGoal(this, 1.0d));
        this.goalSelector.addGoal(4, new AvoidEntityGoal(this, Player.class, 16.0f, 1.6d, 1.4d, entity -> {
            return (!AVOID_PLAYERS.test(entity) || trusts(entity) || isDefending()) ? false : true;
        }));
        this.goalSelector.addGoal(4, new AvoidEntityGoal(this, Wolf.class, 8.0f, 1.6d, 1.4d, entity2 -> {
            return (((Wolf) entity2).isTame() || isDefending()) ? false : true;
        }));
        this.goalSelector.addGoal(4, new AvoidEntityGoal(this, PolarBear.class, 8.0f, 1.6d, 1.4d, entity3 -> {
            return !isDefending();
        }));
        this.goalSelector.addGoal(5, new StalkPreyGoal(this));
        this.goalSelector.addGoal(6, new FoxPounceGoal(this));
        this.goalSelector.addGoal(6, new SeekShelterGoal(this, 1.25d));
        this.goalSelector.addGoal(7, new FoxMeleeAttackGoal(this, 1.2000000476837158d, true));
        this.goalSelector.addGoal(7, new SleepGoal(this));
        this.goalSelector.addGoal(8, new FoxFollowParentGoal(this, 1.25d));
        this.goalSelector.addGoal(9, new FoxStrollThroughVillageGoal(this, 32, 200));
        this.goalSelector.addGoal(10, new FoxEatBerriesGoal(this, 1.2000000476837158d, 12, 1));
        this.goalSelector.addGoal(10, new LeapAtTargetGoal(this, 0.4f));
        this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.goalSelector.addGoal(11, new FoxSearchForItemsGoal(this));
        this.goalSelector.addGoal(12, new FoxLookAtPlayerGoal(this, this, Player.class, 24.0f));
        this.goalSelector.addGoal(13, new PerchAndSearchGoal(this));
        this.targetSelector.addGoal(3, new DefendTrustedTargetGoal(this, LivingEntity.class, false, false, target3, level3 -> {
            return TRUSTED_TARGET_SELECTOR.test(target3) && !trusts(target3);
        }));
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (!level().isClientSide() && isAlive() && isEffectiveAi()) {
            this.ticksSinceEaten++;
            ItemStack itemInMouth = getItemBySlot(EquipmentSlot.MAINHAND);
            if (canEat(itemInMouth)) {
                if (this.ticksSinceEaten > 600) {
                    ItemStack remainingFood = itemInMouth.finishUsingItem(level(), this);
                    if (!remainingFood.isEmpty()) {
                        setItemSlot(EquipmentSlot.MAINHAND, remainingFood);
                    }
                    this.ticksSinceEaten = 0;
                } else if (this.ticksSinceEaten > 560 && this.random.nextFloat() < 0.1f) {
                    playEatingSound();
                    level().broadcastEntityEvent(this, (byte) 45);
                }
            }
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive()) {
                setIsCrouching(false);
                setIsInterested(false);
            }
        }
        if (isSleeping() || isImmobile()) {
            this.jumping = false;
            this.xxa = 0.0f;
            this.zza = 0.0f;
        }
        super.aiStep();
        if (isDefending() && this.random.nextFloat() < 0.05f) {
            playSound(SoundEvents.FOX_AGGRO);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return isDeadOrDying();
    }

    private boolean canEat(final ItemStack itemInMouth) {
        return isConsumableFood(itemInMouth) && getTarget() == null && onGround() && !isSleeping();
    }

    private boolean isConsumableFood(final ItemStack itemStack) {
        return itemStack.has(DataComponents.FOOD) && itemStack.has(DataComponents.CONSUMABLE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        ItemStack heldInMouth;
        if (random.nextFloat() < 0.2f) {
            float odds = random.nextFloat();
            if (odds < 0.05f) {
                heldInMouth = new ItemStack(Items.EMERALD);
            } else if (odds < 0.2f) {
                heldInMouth = new ItemStack(Items.EGG);
            } else if (odds < 0.4f) {
                heldInMouth = random.nextBoolean() ? new ItemStack(Items.RABBIT_FOOT) : new ItemStack(Items.RABBIT_HIDE);
            } else if (odds < 0.6f) {
                heldInMouth = new ItemStack(Items.WHEAT);
            } else if (odds < 0.8f) {
                heldInMouth = new ItemStack(Items.LEATHER);
            } else {
                heldInMouth = new ItemStack(Items.FEATHER);
            }
            setItemSlot(EquipmentSlot.MAINHAND, heldInMouth);
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 45) {
            ItemStack mouthItem = getItemBySlot(EquipmentSlot.MAINHAND);
            if (!mouthItem.isEmpty()) {
                ItemParticleOption breakParticle = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(mouthItem));
                for (int i = 0; i < 8; i++) {
                    Vec3 direction = new Vec3((this.random.nextFloat() - 0.5d) * 0.1d, (this.random.nextFloat() * 0.1d) + 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).xRot((-getXRot()) * 0.017453292f).yRot((-getYRot()) * 0.017453292f);
                    level().addParticle(breakParticle, getX() + (getLookAngle().x / 2.0d), getY(), getZ() + (getLookAngle().z / 2.0d), direction.x, direction.y + 0.05d, direction.z);
                }
                return;
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896d).add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.ATTACK_DAMAGE, 2.0d).add(Attributes.SAFE_FALL_DISTANCE, 5.0d).add(Attributes.FOLLOW_RANGE, 32.0d);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Fox getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Fox baby = EntityTypes.FOX.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            baby.setVariant(this.random.nextBoolean() ? getVariant() : ((Fox) partner).getVariant());
        }
        return baby;
    }

    public static boolean checkFoxSpawnRules(final EntityType<Fox> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.FOXES_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Holder<Biome> biome = level.getBiome(blockPosition());
        Variant variant = Variant.byBiome(biome);
        boolean isBaby = false;
        if (groupData instanceof FoxGroupData) {
            FoxGroupData foxGroupData = (FoxGroupData) groupData;
            variant = foxGroupData.variant;
            if (foxGroupData.getGroupSize() >= 2) {
                isBaby = true;
            }
        } else {
            groupData = new FoxGroupData(variant);
        }
        setVariant(variant);
        if (isBaby) {
            setAge(AgeableMob.BABY_START_AGE);
        }
        if (level instanceof ServerLevel) {
            setTargetGoals();
        }
        populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    private void setTargetGoals() {
        if (getVariant() == Variant.RED) {
            this.targetSelector.addGoal(4, this.landTargetGoal);
            this.targetSelector.addGoal(4, this.turtleEggTargetGoal);
            this.targetSelector.addGoal(6, this.fishTargetGoal);
            return;
        }
        this.targetSelector.addGoal(4, this.fishTargetGoal);
        this.targetSelector.addGoal(6, this.landTargetGoal);
        this.targetSelector.addGoal(6, this.turtleEggTargetGoal);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    protected void playEatingSound() {
        playSound(SoundEvents.FOX_EAT);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_TYPE_ID)).intValue());
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_TYPE_ID, Integer.valueOf(variant.getId()));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.FOX_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.FOX_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.FOX_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.FOX_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    private Stream<EntityReference<LivingEntity>> getTrustedEntities() {
        return Stream.concat(((Optional) this.entityData.get(DATA_TRUSTED_ID_0)).stream(), ((Optional) this.entityData.get(DATA_TRUSTED_ID_1)).stream());
    }

    private void addTrustedEntity(final LivingEntity entity) {
        addTrustedEntity(EntityReference.of(entity));
    }

    private void addTrustedEntity(final EntityReference<LivingEntity> reference) {
        if (((Optional) this.entityData.get(DATA_TRUSTED_ID_0)).isPresent()) {
            this.entityData.set(DATA_TRUSTED_ID_1, Optional.of(reference));
        } else {
            this.entityData.set(DATA_TRUSTED_ID_0, Optional.of(reference));
        }
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Trusted", TRUSTED_LIST_CODEC, getTrustedEntities().toList());
        output.putBoolean("Sleeping", isSleeping());
        output.store("Type", Variant.CODEC, getVariant());
        output.putBoolean("Sitting", isSitting());
        output.putBoolean("Crouching", isCrouching());
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        clearTrusted();
        ((List) input.read("Trusted", TRUSTED_LIST_CODEC).orElse(List.of())).forEach(this::addTrustedEntity);
        setSleeping(input.getBooleanOr("Sleeping", false));
        setVariant((Variant) input.read("Type", Variant.CODEC).orElse(Variant.DEFAULT));
        setSitting(input.getBooleanOr("Sitting", false));
        setIsCrouching(input.getBooleanOr("Crouching", false));
        if (level() instanceof ServerLevel) {
            setTargetGoals();
        }
    }

    private void clearTrusted() {
        this.entityData.set(DATA_TRUSTED_ID_0, Optional.empty());
        this.entityData.set(DATA_TRUSTED_ID_1, Optional.empty());
    }

    public boolean isSitting() {
        return getFlag(1);
    }

    public void setSitting(final boolean value) {
        setFlag(1, value);
    }

    public boolean isFaceplanted() {
        return getFlag(64);
    }

    private void setFaceplanted(final boolean faceplanted) {
        setFlag(64, faceplanted);
    }

    private boolean isDefending() {
        return getFlag(128);
    }

    private void setDefending(final boolean defending) {
        setFlag(128, defending);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isSleeping() {
        return getFlag(32);
    }

    private void setSleeping(final boolean sleeping) {
        setFlag(32, sleeping);
    }

    private void setFlag(final int flag, final boolean value) {
        if (value) {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() | flag)));
        } else {
            this.entityData.set(DATA_FLAGS_ID, Byte.valueOf((byte) (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & (flag ^ (-1)))));
        }
    }

    private boolean getFlag(final int flag) {
        return (((Byte) this.entityData.get(DATA_FLAGS_ID)).byteValue() & flag) != 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && canPickUpLoot();
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean canHoldItem(final ItemStack itemStack) {
        ItemStack heldItemStack = getItemBySlot(EquipmentSlot.MAINHAND);
        return heldItemStack.isEmpty() || (this.ticksSinceEaten > 0 && isConsumableFood(itemStack) && !isConsumableFood(heldItemStack));
    }

    private void spitOutItem(final ItemStack itemStack) {
        if (itemStack.isEmpty() || level().isClientSide()) {
            return;
        }
        ItemEntity thrownItem = new ItemEntity(level(), getX() + getLookAngle().x, getY() + 1.0d, getZ() + getLookAngle().z, itemStack);
        thrownItem.setPickUpDelay(40);
        thrownItem.setThrower(this);
        playSound(SoundEvents.FOX_SPIT);
        level().addFreshEntity(thrownItem);
    }

    private void dropItemStack(final ItemStack itemStack) {
        ItemEntity itemEntity = new ItemEntity(level(), getX(), getY(), getZ(), itemStack);
        level().addFreshEntity(itemEntity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        if (canHoldItem(itemStack)) {
            int count = itemStack.getCount();
            if (count > 1) {
                dropItemStack(itemStack.split(count - 1));
            }
            spitOutItem(getItemBySlot(EquipmentSlot.MAINHAND));
            onItemPickup(entity);
            setItemSlot(EquipmentSlot.MAINHAND, itemStack.split(1));
            setGuaranteedDrop(EquipmentSlot.MAINHAND);
            take(entity, itemStack.getCount());
            entity.discard();
            this.ticksSinceEaten = 0;
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (isEffectiveAi()) {
            boolean inWater = isInWater();
            Level level = level();
            if (inWater || getTarget() != null || level.isThundering()) {
                wakeUp();
            }
            if (inWater || isSleeping()) {
                setSitting(false);
            }
            if (isFaceplanted() && level.getRandom().nextFloat() < 0.2f) {
                BlockPos pos = blockPosition();
                BlockState state = level.getBlockState(pos);
                LevelEvent.playParticlesAndSoundDestroyBlock(this, level, pos, state);
            }
        }
        this.interestedAngleO = this.interestedAngle;
        if (isInterested()) {
            this.interestedAngle += (1.0f - this.interestedAngle) * 0.4f;
        } else {
            this.interestedAngle += (0.0f - this.interestedAngle) * 0.4f;
        }
        this.crouchAmountO = this.crouchAmount;
        if (isCrouching()) {
            this.crouchAmount += 0.2f;
            if (this.crouchAmount > 5.0f) {
                this.crouchAmount = 5.0f;
                return;
            }
            return;
        }
        this.crouchAmount = 0.0f;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.FOX_FOOD);
    }

    @Override // net.minecraft.world.entity.Mob
    protected void onOffspringSpawnedFromEgg(final Player spawner, final Mob offspring) {
        ((Fox) offspring).addTrustedEntity(spawner);
    }

    public boolean isPouncing() {
        return getFlag(16);
    }

    public void setIsPouncing(final boolean pouncing) {
        setFlag(16, pouncing);
    }

    public boolean isFullyCrouched() {
        return this.crouchAmount == 5.0f;
    }

    public void setIsCrouching(final boolean isCrouching) {
        setFlag(4, isCrouching);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isCrouching() {
        return getFlag(4);
    }

    public void setIsInterested(final boolean value) {
        setFlag(8, value);
    }

    public boolean isInterested() {
        return getFlag(8);
    }

    public float getHeadRollAngle(final float a) {
        return Mth.lerp(a, this.interestedAngleO, this.interestedAngle) * 0.11f * 3.1415927f;
    }

    public float getCrouchAmount(final float a) {
        return Mth.lerp(a, this.crouchAmountO, this.crouchAmount);
    }

    @Override // net.minecraft.world.entity.Mob
    public void setTarget(final LivingEntity target) {
        if (isDefending() && target == null) {
            setDefending(false);
        }
        super.setTarget(target);
    }

    private void wakeUp() {
        setSleeping(false);
    }

    private void clearStates() {
        setIsInterested(false);
        setIsCrouching(false);
        setSitting(false);
        setSleeping(false);
        setDefending(false);
        setFaceplanted(false);
    }

    public boolean canMove() {
        return (isSleeping() || isSitting() || isFaceplanted()) ? false : true;
    }

    @Override // net.minecraft.world.entity.Mob
    public void playAmbientSound() {
        SoundEvent ambient = getAmbientSound();
        if (ambient == SoundEvents.FOX_SCREECH) {
            playSound(ambient, 2.0f, getVoicePitch());
        } else {
            super.playAmbientSound();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        if (isSleeping()) {
            return SoundEvents.FOX_SLEEP;
        }
        if (!level().isBrightOutside() && this.random.nextFloat() < 0.1f) {
            List<Player> nearbyEntities = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(16.0d, 16.0d, 16.0d), EntitySelector.NO_SPECTATORS);
            if (nearbyEntities.isEmpty()) {
                return SoundEvents.FOX_SCREECH;
            }
        }
        return SoundEvents.FOX_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    private boolean trusts(final LivingEntity entity) {
        return getTrustedEntities().anyMatch(trusted -> {
            return trusted.matches(entity);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void dropAllDeathLoot(final ServerLevel level, final DamageSource source) {
        ItemStack itemStack = getItemBySlot(EquipmentSlot.MAINHAND);
        if (!itemStack.isEmpty()) {
            spawnAtLocation(level, itemStack);
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        super.dropAllDeathLoot(level, source);
    }

    public static boolean isPathClear(final Fox fox, final LivingEntity target) {
        double zdiff = target.getZ() - fox.getZ();
        double xdiff = target.getX() - fox.getX();
        double slope = zdiff / xdiff;
        for (int i = 0; i < 6; i++) {
            double z = slope == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : zdiff * (i / 6.0f);
            double x = slope == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? xdiff * (i / 6.0f) : z / slope;
            for (int j = 1; j < 4; j++) {
                if (!fox.level().getBlockState(BlockPos.containing(fox.getX() + x, fox.getY() + j, fox.getZ() + z)).canBeReplaced()) {
                    return false;
                }
            }
        }
        return true;
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxSearchForItemsGoal.class */
    private class FoxSearchForItemsGoal extends Goal {
        final /* synthetic */ Fox this$0;

        public FoxSearchForItemsGoal(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (!this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || this.this$0.getTarget() != null || this.this$0.getLastHurtByMob() != null || !this.this$0.canMove() || this.this$0.getRandom().nextInt(reducedTickDelay(10)) != 0) {
                return false;
            }
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Fox.ALLOWED_ITEMS);
            return !items.isEmpty() && this.this$0.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Fox.ALLOWED_ITEMS);
            ItemStack itemStack = this.this$0.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemStack.isEmpty() && !items.isEmpty()) {
                this.this$0.getNavigation().moveTo(items.get(0), 1.2000000476837158d);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            List<ItemEntity> items = this.this$0.level().getEntitiesOfClass(ItemEntity.class, this.this$0.getBoundingBox().inflate(8.0d, 8.0d, 8.0d), Fox.ALLOWED_ITEMS);
            if (!items.isEmpty()) {
                this.this$0.getNavigation().moveTo(items.get(0), 1.2000000476837158d);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxMoveControl.class */
    private static class FoxMoveControl<T extends Fox> extends MoveControl<T> {
        public FoxMoveControl(final T fox) {
            super(fox);
        }

        @Override // net.minecraft.world.entity.ai.control.MoveControl
        public void tick() {
            if (((Fox) this.mob).canMove()) {
                super.tick();
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$StalkPreyGoal.class */
    private class StalkPreyGoal extends Goal {
        final /* synthetic */ Fox this$0;

        public StalkPreyGoal(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target;
            return (this.this$0.isSleeping() || (target = this.this$0.getTarget()) == null || !target.isAlive() || !Fox.STALKABLE_PREY.test(target) || this.this$0.distanceToSqr(target) <= 36.0d || this.this$0.isCrouching() || this.this$0.isInterested() || this.this$0.jumping) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.setSitting(false);
            this.this$0.setFaceplanted(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            LivingEntity target = this.this$0.getTarget();
            if (target != null && Fox.isPathClear(this.this$0, target)) {
                this.this$0.setIsInterested(true);
                this.this$0.setIsCrouching(true);
                this.this$0.getNavigation().stop();
                this.this$0.getLookControl().setLookAt(target, this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
                return;
            }
            this.this$0.setIsInterested(false);
            this.this$0.setIsCrouching(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null) {
                return;
            }
            this.this$0.getLookControl().setLookAt(target, this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
            if (this.this$0.distanceToSqr(target) <= 36.0d) {
                this.this$0.setIsInterested(true);
                this.this$0.setIsCrouching(true);
                this.this$0.getNavigation().stop();
                return;
            }
            this.this$0.getNavigation().moveTo(target, 1.5d);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxMeleeAttackGoal.class */
    private class FoxMeleeAttackGoal extends MeleeAttackGoal {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxMeleeAttackGoal(final Fox this$0, final double speedModifier, final boolean trackTarget) {
            super(this$0, speedModifier, trackTarget);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal
        protected void checkAndPerformAttack(final LivingEntity target) {
            if (canPerformAttack(target)) {
                resetAttackCooldown();
                this.mob.doHurtTarget(getServerLevel(this.mob), target);
                this.this$0.playSound(SoundEvents.FOX_BITE);
            }
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.setIsInterested(false);
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.MeleeAttackGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return (this.this$0.isSitting() || this.this$0.isSleeping() || this.this$0.isCrouching() || this.this$0.isFaceplanted() || !super.canUse()) ? false : true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxBreedGoal.class */
    private class FoxBreedGoal extends BreedGoal {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxBreedGoal(final Fox this$0, final double speedModifier) {
            super(this$0, speedModifier);
            Objects.requireNonNull(this$0);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            ((Fox) this.animal).clearStates();
            ((Fox) this.partner).clearStates();
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.BreedGoal
        protected void breed() {
            Fox offspring = (Fox) this.animal.getBreedOffspring(this.level, this.partner);
            if (offspring == null) {
                return;
            }
            ServerPlayer animalLoveCause = this.animal.getLoveCause();
            ServerPlayer partnerLoveCause = this.partner.getLoveCause();
            ServerPlayer loveCause = animalLoveCause;
            if (animalLoveCause != null) {
                offspring.addTrustedEntity(animalLoveCause);
            } else {
                loveCause = partnerLoveCause;
            }
            if (partnerLoveCause != null && animalLoveCause != partnerLoveCause) {
                offspring.addTrustedEntity(partnerLoveCause);
            }
            if (loveCause != null) {
                loveCause.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, this.animal, this.partner, offspring);
            }
            this.animal.setAge(6000);
            this.partner.setAge(6000);
            this.animal.resetLove();
            this.partner.resetLove();
            offspring.setAge(AgeableMob.BABY_START_AGE);
            offspring.snapTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0f, 0.0f);
            this.level.addFreshEntityWithPassengers(offspring);
            this.level.broadcastEntityEvent(this.animal, (byte) 18);
            if (((Boolean) this.level.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), this.animal.getRandom().nextInt(7) + 1));
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$DefendTrustedTargetGoal.class */
    private class DefendTrustedTargetGoal extends NearestAttackableTargetGoal<LivingEntity> {
        private LivingEntity trustedLastHurtBy;
        private LivingEntity trustedLastHurt;
        private int timestamp;
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DefendTrustedTargetGoal(final Fox this$0, final Class<LivingEntity> targetType, final boolean mustSee, final boolean mustReach, final TargetingConditions.Selector subselector) {
            super(this$0, targetType, 10, mustSee, mustReach, subselector);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
                return false;
            }
            ServerLevel level = getServerLevel(this.this$0.level());
            for (EntityReference<LivingEntity> trustedReference : this.this$0.getTrustedEntities().toList()) {
                LivingEntity trustedEntity = trustedReference.getEntity(level, LivingEntity.class);
                if (trustedEntity != null) {
                    this.trustedLastHurt = trustedEntity;
                    this.trustedLastHurtBy = trustedEntity.getLastHurtByMob();
                    int timestamp = trustedEntity.getLastHurtByMobTimestamp();
                    return timestamp != this.timestamp && canAttack(this.trustedLastHurtBy, this.targetConditions);
                }
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal, net.minecraft.world.entity.ai.goal.target.TargetGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            setTarget(this.trustedLastHurtBy);
            this.target = this.trustedLastHurtBy;
            if (this.trustedLastHurt != null) {
                this.timestamp = this.trustedLastHurt.getLastHurtByMobTimestamp();
            }
            this.this$0.playSound(SoundEvents.FOX_AGGRO);
            this.this$0.setDefending(true);
            this.this$0.wakeUp();
            super.start();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$SeekShelterGoal.class */
    private class SeekShelterGoal extends FleeSunGoal {
        private int interval;
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SeekShelterGoal(final Fox this$0, final double speedModifier) {
            super(this$0, speedModifier);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.interval = reducedTickDelay(100);
        }

        @Override // net.minecraft.world.entity.ai.goal.FleeSunGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.this$0.isSleeping() || this.mob.getTarget() != null) {
                return false;
            }
            if (this.this$0.level().isThundering() && this.this$0.level().canSeeSky(this.mob.blockPosition())) {
                return setWantedPos();
            }
            if (this.interval > 0) {
                this.interval--;
                return false;
            }
            this.interval = 100;
            BlockPos pos = this.mob.blockPosition();
            return this.this$0.level().isBrightOutside() && this.this$0.level().canSeeSky(pos) && !((ServerLevel) this.this$0.level()).isVillage(pos) && setWantedPos();
        }

        @Override // net.minecraft.world.entity.ai.goal.FleeSunGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.clearStates();
            super.start();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxAlertableEntitiesSelector.class */
    public class FoxAlertableEntitiesSelector implements TargetingConditions.Selector {
        final /* synthetic */ Fox this$0;

        public FoxAlertableEntitiesSelector(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.targeting.TargetingConditions.Selector
        public boolean test(final LivingEntity target, final ServerLevel level) {
            if (target instanceof Fox) {
                return false;
            }
            if ((target instanceof Chicken) || (target instanceof Rabbit) || (target instanceof Monster)) {
                return true;
            }
            if (target instanceof TamableAnimal) {
                TamableAnimal tamableAnimal = (TamableAnimal) target;
                return !tamableAnimal.isTame();
            }
            if (target instanceof Player) {
                Player player = (Player) target;
                if (player.isSpectator() || player.isCreative()) {
                    return false;
                }
            }
            return (this.this$0.trusts(target) || target.isSleeping() || target.isDiscrete()) ? false : true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxBehaviorGoal.class */
    public abstract class FoxBehaviorGoal extends Goal {
        private final TargetingConditions alertableTargeting;
        final /* synthetic */ Fox this$0;

        private FoxBehaviorGoal(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.alertableTargeting = TargetingConditions.forCombat().range(12.0d).ignoreLineOfSight().selector(new FoxAlertableEntitiesSelector(this.this$0));
        }

        protected boolean hasShelter() {
            BlockPos foxPos = BlockPos.containing(this.this$0.getX(), this.this$0.getBoundingBox().maxY, this.this$0.getZ());
            return !this.this$0.level().canSeeSky(foxPos) && this.this$0.getWalkTargetValue(foxPos) >= 0.0f;
        }

        protected boolean alertable() {
            return !getServerLevel(this.this$0.level()).getNearbyEntities(LivingEntity.class, this.alertableTargeting, this.this$0, this.this$0.getBoundingBox().inflate(12.0d, 6.0d, 12.0d)).isEmpty();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$SleepGoal.class */
    private class SleepGoal extends FoxBehaviorGoal {
        private static final int WAIT_TIME_BEFORE_SLEEP = reducedTickDelay(140);
        private int countdown;
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SleepGoal(final Fox this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.countdown = this$0.random.nextInt(WAIT_TIME_BEFORE_SLEEP);
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            if (this.this$0.xxa == 0.0f && this.this$0.yya == 0.0f && this.this$0.zza == 0.0f) {
                return canSleep() || this.this$0.isSleeping();
            }
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return canSleep();
        }

        private boolean canSleep() {
            if (this.countdown <= 0) {
                return this.this$0.level().isBrightOutside() && hasShelter() && !alertable() && !this.this$0.isInPowderSnow;
            }
            this.countdown--;
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.countdown = this.this$0.random.nextInt(WAIT_TIME_BEFORE_SLEEP);
            this.this$0.clearStates();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.setSitting(false);
            this.this$0.setIsCrouching(false);
            this.this$0.setIsInterested(false);
            this.this$0.setJumping(false);
            this.this$0.setSleeping(true);
            this.this$0.getNavigation().stop();
            this.this$0.getMoveControl().setWantedPosition(this.this$0.getX(), this.this$0.getY(), this.this$0.getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$PerchAndSearchGoal.class */
    private class PerchAndSearchGoal extends FoxBehaviorGoal {
        private double relX;
        private double relZ;
        private int lookTime;
        private int looksRemaining;
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PerchAndSearchGoal(final Fox this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getLastHurtByMob() == null && this.this$0.getRandom().nextFloat() < 0.02f && !this.this$0.isSleeping() && this.this$0.getTarget() == null && this.this$0.getNavigation().isDone() && !alertable() && !this.this$0.isPouncing() && !this.this$0.isCrouching();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return this.looksRemaining > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            resetLook();
            this.looksRemaining = 2 + this.this$0.getRandom().nextInt(3);
            this.this$0.setSitting(true);
            this.this$0.getNavigation().stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setSitting(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.lookTime--;
            if (this.lookTime <= 0) {
                this.looksRemaining--;
                resetLook();
            }
            this.this$0.getLookControl().setLookAt(this.this$0.getX() + this.relX, this.this$0.getEyeY(), this.this$0.getZ() + this.relZ, this.this$0.getMaxHeadYRot(), this.this$0.getMaxHeadXRot());
        }

        private void resetLook() {
            double rnd = 6.283185307179586d * this.this$0.getRandom().nextDouble();
            this.relX = Math.cos(rnd);
            this.relZ = Math.sin(rnd);
            this.lookTime = adjustedTickDelay(80 + this.this$0.getRandom().nextInt(20));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxEatBerriesGoal.class */
    public class FoxEatBerriesGoal extends MoveToBlockGoal {
        private static final int WAIT_TICKS = 40;
        protected int ticksWaited;
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxEatBerriesGoal(final Fox this$0, final double speedModifier, final int searchRange, final int verticalSearchRange) {
            super(this$0, speedModifier, searchRange, verticalSearchRange);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public double acceptedDistance() {
            return 2.0d;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        public boolean shouldRecalculatePath() {
            return this.tryTicks % 100 == 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            BlockState blockState = level.getBlockState(pos);
            return (blockState.is((BlockState) Blocks.SWEET_BERRY_BUSH) && ((Integer) blockState.getValue(SweetBerryBushBlock.AGE)).intValue() >= 2) || CaveVines.hasGlowBerries(blockState);
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            if (isReachedTarget()) {
                if (this.ticksWaited >= 40) {
                    onReachedTarget();
                } else {
                    this.ticksWaited++;
                }
            } else if (!isReachedTarget() && this.this$0.random.nextFloat() < 0.05f) {
                this.this$0.playSound(SoundEvents.FOX_SNIFF);
            }
            super.tick();
        }

        protected void onReachedTarget() {
            if (!((Boolean) getServerLevel(this.this$0.level()).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                return;
            }
            BlockState state = this.this$0.level().getBlockState(this.blockPos);
            if (state.is((BlockState) Blocks.SWEET_BERRY_BUSH)) {
                pickSweetBerries(state);
            } else if (CaveVines.hasGlowBerries(state)) {
                pickGlowBerry(state);
            }
        }

        private void pickGlowBerry(final BlockState state) {
            CaveVines.use(this.this$0, state, this.this$0.level(), this.blockPos);
        }

        private void pickSweetBerries(final BlockState state) {
            int age = ((Integer) state.getValue(SweetBerryBushBlock.AGE)).intValue();
            state.setValue(SweetBerryBushBlock.AGE, 1);
            int count = 1 + this.this$0.level().getRandom().nextInt(2) + (age == 3 ? 1 : 0);
            ItemStack heldItem = this.this$0.getItemBySlot(EquipmentSlot.MAINHAND);
            if (heldItem.isEmpty()) {
                this.this$0.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SWEET_BERRIES));
                count--;
            }
            if (count > 0) {
                Block.popResource(this.this$0.level(), this.blockPos, new ItemStack(Items.SWEET_BERRIES, count));
            }
            this.this$0.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
            this.this$0.level().setBlock(this.blockPos, state.setValue(SweetBerryBushBlock.AGE, 1), 2);
            this.this$0.level().gameEvent(GameEvent.BLOCK_CHANGE, this.blockPos, GameEvent.Context.of(this.this$0));
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.this$0.isSleeping() && super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.ticksWaited = 0;
            this.this$0.setSitting(false);
            super.start();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxGroupData.class */
    public static class FoxGroupData extends AgeableMob.AgeableMobGroupData {
        public final Variant variant;

        public FoxGroupData(final Variant variant) {
            super(false);
            this.variant = variant;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FaceplantGoal.class */
    private class FaceplantGoal extends Goal {
        private int countdown;
        final /* synthetic */ Fox this$0;

        public FaceplantGoal(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.isFaceplanted();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return canUse() && this.countdown > 0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.countdown = adjustedTickDelay(40);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setFaceplanted(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            this.countdown--;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxPanicGoal.class */
    private class FoxPanicGoal extends PanicGoal {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxPanicGoal(final Fox this$0, final double speedModifier) {
            super(this$0, speedModifier);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.PanicGoal
        public boolean shouldPanic() {
            return !this.this$0.isDefending() && super.shouldPanic();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxStrollThroughVillageGoal.class */
    private class FoxStrollThroughVillageGoal extends StrollThroughVillageGoal {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxStrollThroughVillageGoal(final Fox this$0, final int searchRadius, final int interval) {
            super(this$0, interval);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.clearStates();
            super.start();
        }

        @Override // net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return super.canUse() && canFoxMove();
        }

        @Override // net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return super.canContinueToUse() && canFoxMove();
        }

        private boolean canFoxMove() {
            return (this.this$0.isSleeping() || this.this$0.isSitting() || this.this$0.isDefending() || this.this$0.getTarget() != null) ? false : true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxFloatGoal.class */
    private class FoxFloatGoal extends FloatGoal {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxFloatGoal(final Fox this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            super.start();
            this.this$0.clearStates();
        }

        @Override // net.minecraft.world.entity.ai.goal.FloatGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return this.this$0.getFluidHeight(this.fluid) > 0.25d || this.this$0.isInLava();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxPounceGoal.class */
    public class FoxPounceGoal extends JumpGoal {
        final /* synthetic */ Fox this$0;

        public FoxPounceGoal(final Fox this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            LivingEntity target;
            if (!this.this$0.isFullyCrouched() || (target = this.this$0.getTarget()) == null || !target.isAlive() || target.getMotionDirection() != target.getDirection()) {
                return false;
            }
            boolean hasClearPath = Fox.isPathClear(this.this$0, target);
            if (!hasClearPath) {
                this.this$0.getNavigation().createPath(target, 0);
                this.this$0.setIsCrouching(false);
                this.this$0.setIsInterested(false);
            }
            return hasClearPath;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            LivingEntity target = this.this$0.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            double yd = this.this$0.getDeltaMovement().y;
            return (yd * yd >= 0.05000000074505806d || Math.abs(this.this$0.getXRot()) >= 15.0f || !this.this$0.onGround()) && !this.this$0.isFaceplanted();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public boolean isInterruptable() {
            return false;
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.this$0.setJumping(true);
            this.this$0.setIsPouncing(true);
            this.this$0.setIsInterested(false);
            LivingEntity target = this.this$0.getTarget();
            if (target != null) {
                this.this$0.getLookControl().setLookAt(target, 60.0f, 30.0f);
                Vec3 uv = new Vec3(target.getX() - this.this$0.getX(), target.getY() - this.this$0.getY(), target.getZ() - this.this$0.getZ()).normalize();
                this.this$0.addDeltaMovement(uv.x * 0.8d, 0.9d, uv.z * 0.8d);
            }
            this.this$0.getNavigation().stop();
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void stop() {
            this.this$0.setIsCrouching(false);
            this.this$0.crouchAmount = 0.0f;
            this.this$0.crouchAmountO = 0.0f;
            this.this$0.setIsInterested(false);
            this.this$0.setIsPouncing(false);
        }

        @Override // net.minecraft.world.entity.ai.goal.Goal
        public void tick() {
            LivingEntity target = this.this$0.getTarget();
            if (target != null) {
                this.this$0.getLookControl().setLookAt(target, 60.0f, 30.0f);
            }
            if (!this.this$0.isFaceplanted()) {
                Vec3 movement = this.this$0.getDeltaMovement();
                if (movement.y * movement.y < 0.029999999329447746d && this.this$0.getXRot() != 0.0f) {
                    this.this$0.setXRot(Mth.rotLerp(0.2f, this.this$0.getXRot(), 0.0f));
                } else {
                    double direction = movement.horizontalDistance();
                    float upwardsBias = (!this.this$0.jumping || movement.y <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) ? 1.0f : 6.5f;
                    double biasedY = movement.y * upwardsBias;
                    double len = Math.sqrt((direction * direction) + (biasedY * biasedY));
                    if (len > 9.999999747378752E-6d) {
                        double rotation = Math.signum(-biasedY) * Math.acos(direction / len) * 57.2957763671875d;
                        this.this$0.setXRot((float) rotation);
                    }
                }
            }
            if (target != null && this.this$0.distanceTo(target) <= 2.0f) {
                this.this$0.doHurtTarget(getServerLevel(this.this$0.level()), target);
            } else if (this.this$0.getXRot() > 0.0f && this.this$0.onGround() && ((float) this.this$0.getDeltaMovement().y) != 0.0f && this.this$0.level().getBlockState(this.this$0.blockPosition()).is((BlockState) Blocks.SNOW)) {
                this.this$0.setXRot(60.0f);
                this.this$0.setTarget(null);
                this.this$0.setFaceplanted(true);
            }
        }
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.55f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxLookControl.class */
    public class FoxLookControl extends StandardLookControl {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxLookControl(final Fox this$0) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl, net.minecraft.world.entity.ai.control.LookControl
        public void tick() {
            if (!this.this$0.isSleeping()) {
                super.tick();
            }
        }

        @Override // net.minecraft.world.entity.ai.control.StandardLookControl
        protected boolean resetXRotOnTick() {
            return (this.this$0.isPouncing() || this.this$0.isCrouching() || this.this$0.isInterested() || this.this$0.isFaceplanted()) ? false : true;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxFollowParentGoal.class */
    private static class FoxFollowParentGoal extends FollowParentGoal {
        private final Fox fox;

        public FoxFollowParentGoal(final Fox fox, final double speedModifier) {
            super(fox, speedModifier);
            this.fox = fox;
        }

        @Override // net.minecraft.world.entity.ai.goal.FollowParentGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return !this.fox.isDefending() && super.canUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.FollowParentGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return !this.fox.isDefending() && super.canContinueToUse();
        }

        @Override // net.minecraft.world.entity.ai.goal.FollowParentGoal, net.minecraft.world.entity.ai.goal.Goal
        public void start() {
            this.fox.clearStates();
            super.start();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fox/Fox$FoxLookAtPlayerGoal.class */
    private class FoxLookAtPlayerGoal extends LookAtPlayerGoal {
        final /* synthetic */ Fox this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public FoxLookAtPlayerGoal(final Fox this$0, final Mob mob, final Class<? extends LivingEntity> lookAtType, final float lookDistance) {
            super(mob, lookAtType, lookDistance);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canUse() {
            return (!super.canUse() || this.this$0.isFaceplanted() || this.this$0.isInterested()) ? false : true;
        }

        @Override // net.minecraft.world.entity.ai.goal.LookAtPlayerGoal, net.minecraft.world.entity.ai.goal.Goal
        public boolean canContinueToUse() {
            return (!super.canContinueToUse() || this.this$0.isFaceplanted() || this.this$0.isInterested()) ? false : true;
        }
    }
}
