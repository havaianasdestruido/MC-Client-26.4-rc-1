package net.minecraft.world.entity.animal.pig;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.PigSoundVariant;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/pig/Pig.class */
public class Pig extends Animal implements ItemSteerable {
    private static final EntityDataAccessor<Integer> DATA_BOOST_TIME = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Holder<PigVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.PIG_VARIANT);
    private static final EntityDataAccessor<Holder<PigSoundVariant>> DATA_SOUND_VARIANT_ID = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.PIG_SOUND_VARIANT);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.45f, 0.45f).withEyeHeight(0.40625f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.5f, 0.0f));
    private final ItemBasedSteering steering;

    public Pig(final EntityType<? extends Pig> type, final Level level) {
        super(type, level);
        this.steering = new ItemBasedSteering(this.entityData, DATA_BOOST_TIME);
    }

    @Override // net.minecraft.world.entity.Mob
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25d));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0d));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2d, i -> {
            return i.is((ItemStack) Items.CARROT_ON_A_STICK);
        }, false));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2d, i2 -> {
            return i2.is((TagKey) ItemTags.PIG_FOOD);
        }, false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1d));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0d));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0d).add(Attributes.MOVEMENT_SPEED, 0.25d);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        if (isSaddled()) {
            Entity firstPassenger = getFirstPassenger();
            if (firstPassenger instanceof Player) {
                Player player = (Player) firstPassenger;
                if (player.isHolding(Items.CARROT_ON_A_STICK)) {
                    return player;
                }
            }
        }
        return super.getControllingPassenger();
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_BOOST_TIME.equals(accessor) && level().isClientSide()) {
            this.steering.onSynced();
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        Registry<PigSoundVariant> pigSoundVariants = registryAccess().lookupOrThrow((ResourceKey) Registries.PIG_SOUND_VARIANT);
        entityData.define(DATA_BOOST_TIME, 0);
        entityData.define(DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(registryAccess(), PigVariants.DEFAULT));
        EntityDataAccessor<Holder<PigSoundVariant>> entityDataAccessor = DATA_SOUND_VARIANT_ID;
        Optional<Holder.Reference<PigSoundVariant>> optional = pigSoundVariants.get(PigSoundVariants.CLASSIC);
        Objects.requireNonNull(pigSoundVariants);
        entityData.define(entityDataAccessor, (Holder) optional.or(this::getAny).orElseThrow());
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, getVariant());
        getSoundVariant().unwrapKey().ifPresent(soundVariant -> {
            output.store("sound_variant", ResourceKey.codec(Registries.PIG_SOUND_VARIANT), soundVariant);
        });
        this.steering.save(output);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, Registries.PIG_VARIANT).ifPresent(this::setVariant);
        input.read("sound_variant", ResourceKey.codec(Registries.PIG_SOUND_VARIANT)).flatMap(soundVariant -> {
            return registryAccess().lookupOrThrow((ResourceKey) Registries.PIG_SOUND_VARIANT).get(soundVariant);
        }).ifPresent(this::setSoundVariant);
        this.steering.load(input);
    }

    @Override // net.minecraft.world.entity.Mob
    protected SoundEvent getAmbientSound() {
        return (SoundEvent) getSoundSet().ambientSound().map((v0) -> {
            return v0.value();
        }).orElse(null);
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

    @Override // net.minecraft.world.entity.animal.Animal
    protected void playEatingSound() {
        getSoundSet().eatSound().ifPresent(this::makeSound);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void playStepSound(final BlockPos pos, final BlockState blockState) {
        getSoundSet().stepSound().ifPresent(s -> {
            playSound(s, 0.15f, 1.0f);
        });
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        boolean hasFood = isFood(player.getItemInHand(hand));
        if (!hasFood && isSaddled() && !isVehicle() && !player.isSecondaryUseActive()) {
            if (!level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult interactionResult = super.mobInteract(player, hand);
        if (!interactionResult.consumesAction()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (isEquippableInSlot(itemStack, EquipmentSlot.SADDLE)) {
                return itemStack.interactLivingEntity(player, this, hand);
            }
            return InteractionResult.PASS;
        }
        return interactionResult;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        if (slot == EquipmentSlot.SADDLE) {
            return isAlive() && !isBaby();
        }
        return super.canUseSlot(slot);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }

    @Override // net.minecraft.world.entity.Saddleable
    public Holder<SoundEvent> getSaddleEquipSound() {
        return SoundEvents.PIG_SADDLE;
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            ZombifiedPiglin zombifiedPiglin = (ZombifiedPiglin) convertTo(EntityTypes.ZOMBIFIED_PIGLIN, ConversionParams.single(this, false, true), zp -> {
                zp.populateDefaultEquipmentSlots(getRandom(), level.getCurrentDifficultyAt(blockPosition()));
                zp.setPersistenceRequired();
            });
            if (zombifiedPiglin == null) {
                super.thunderHit(level, lightningBolt);
                return;
            }
            return;
        }
        super.thunderHit(level, lightningBolt);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickRidden(final Player controller, final Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        setRot(controller.getYRot(), controller.getXRot() * 0.5f);
        float yRot = getYRot();
        this.yHeadRot = yRot;
        this.yBodyRot = yRot;
        this.yRotO = yRot;
        this.steering.tickBoost();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected Vec3 getRiddenInput(final Player controller, final Vec3 selfInput) {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float getRiddenSpeed(final Player controller) {
        return (float) (getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.225d * this.steering.boostFactor());
    }

    @Override // net.minecraft.world.entity.ItemSteerable
    public boolean boost() {
        return this.steering.boost(getRandom());
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Pig getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Pig baby = EntityTypes.PIG.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && (partner instanceof Pig)) {
            Pig partnerPig = (Pig) partner;
            baby.setVariant(this.random.nextBoolean() ? getVariant() : partnerPig.getVariant());
        }
        return baby;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.PIG_FOOD);
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.6f * getEyeHeight(), getBbWidth() * 0.4f);
    }

    private void setVariant(final Holder<PigVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    public Holder<PigVariant> getVariant() {
        return (Holder) this.entityData.get(DATA_VARIANT_ID);
    }

    private Holder<PigSoundVariant> getSoundVariant() {
        return (Holder) this.entityData.get(DATA_SOUND_VARIANT_ID);
    }

    private void setSoundVariant(final Holder<PigSoundVariant> soundVariant) {
        this.entityData.set(DATA_SOUND_VARIANT_ID, soundVariant);
    }

    private PigSoundVariant.PigSoundSet getSoundSet() {
        return isBaby() ? getSoundVariant().value().babySounds() : getSoundVariant().value().adultSounds();
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.PIG_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        if (type == DataComponents.PIG_SOUND_VARIANT) {
            return (T) castComponentValue(type, getSoundVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.PIG_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.PIG_SOUND_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.PIG_VARIANT) {
            setVariant((Holder) castComponentValue(DataComponents.PIG_VARIANT, value));
            return true;
        } else if (type == DataComponents.PIG_SOUND_VARIANT) {
            setSoundVariant((Holder) castComponentValue(DataComponents.PIG_SOUND_VARIANT, value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, blockPosition()), Registries.PIG_VARIANT).ifPresent((v1) -> {
            setVariant(v1);
        });
        setSoundVariant(PigSoundVariants.pickRandomSoundVariant(registryAccess(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
}
