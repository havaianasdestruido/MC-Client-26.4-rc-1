package net.minecraft.world.entity.animal.equine;

import java.util.Objects;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Horse.class */
public class Horse extends AbstractHorse {
    private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(Horse.class, EntityDataSerializers.INT);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.HORSE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityTypes.HORSE.getHeight() - 0.125f, 0.0f)).scale(0.7f);
    private static final int DEFAULT_VARIANT = 0;

    public Horse(final EntityType<? extends Horse> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void randomizeAttributes(final RandomSource random) {
        AttributeInstance attribute = getAttribute(Attributes.MAX_HEALTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(generateMaxHealth(this::nextInt));
        AttributeInstance attribute2 = getAttribute(Attributes.MOVEMENT_SPEED);
        Objects.requireNonNull(random);
        attribute2.setBaseValue(generateSpeed(this::nextDouble));
        AttributeInstance attribute3 = getAttribute(Attributes.JUMP_STRENGTH);
        Objects.requireNonNull(random);
        attribute3.setBaseValue(generateJumpStrength(this::nextDouble));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_TYPE_VARIANT, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(Axolotl.VARIANT_TAG, getTypeVariant());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setTypeVariant(input.getIntOr(Axolotl.VARIANT_TAG, 0));
    }

    private void setTypeVariant(final int i) {
        this.entityData.set(DATA_ID_TYPE_VARIANT, Integer.valueOf(i));
    }

    private int getTypeVariant() {
        return ((Integer) this.entityData.get(DATA_ID_TYPE_VARIANT)).intValue();
    }

    private void setVariantAndMarkings(final Variant variant, final Markings markings) {
        setTypeVariant((variant.getId() & 255) | ((markings.getId() << 8) & 65280));
    }

    public Variant getVariant() {
        return Variant.byId(getTypeVariant() & 255);
    }

    private void setVariant(final Variant variant) {
        setTypeVariant((variant.getId() & 255) | (getTypeVariant() & CommonColors.YELLOW));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.HORSE_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.HORSE_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.HORSE_VARIANT) {
            setVariant((Variant) castComponentValue(DataComponents.HORSE_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    public Markings getMarkings() {
        return Markings.byId((getTypeVariant() & 65280) >> 8);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public void playGallopSound(final BlockSoundSet blockSoundSet) {
        super.playGallopSound(blockSoundSet);
        if (this.random.nextInt(10) == 0) {
            playSound(isBaby() ? SoundEvents.HORSE_BREATHE_BABY : SoundEvents.HORSE_BREATHE, blockSoundSet.volume() * 0.6f, blockSoundSet.pitch());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return isBaby() ? SoundEvents.HORSE_AMBIENT_BABY : SoundEvents.HORSE_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return isBaby() ? SoundEvents.HORSE_DEATH_BABY : SoundEvents.HORSE_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return isBaby() ? SoundEvents.HORSE_EAT_BABY : SoundEvents.HORSE_EAT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return isBaby() ? SoundEvents.HORSE_HURT_BABY : SoundEvents.HORSE_HURT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getAngrySound() {
        return isBaby() ? SoundEvents.HORSE_ANGRY_BABY : SoundEvents.HORSE_ANGRY;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        boolean shouldOpenInventory = !isBaby() && isTamed() && player.isSecondaryUseActive();
        if (isVehicle() || shouldOpenInventory || (isBaby() && player.isHolding(Items.GOLDEN_DANDELION))) {
            return super.mobInteract(player, hand);
        }
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty()) {
            if (isFood(itemStack)) {
                return fedFood(player, itemStack);
            }
            if (!isTamed()) {
                makeMad();
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner == this) {
            return false;
        }
        return ((partner instanceof Donkey) || (partner instanceof Horse)) && canParent() && ((AbstractHorse) partner).canParent();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Variant variant;
        Markings markings;
        if (partner instanceof Donkey) {
            Mule baby = EntityTypes.MULE.create(level, EntitySpawnReason.BREEDING);
            if (baby != null) {
                setOffspringAttributes(partner, baby);
            }
            return baby;
        }
        Horse horsePartner = (Horse) partner;
        Horse baby2 = EntityTypes.HORSE.create(level, EntitySpawnReason.BREEDING);
        if (baby2 != null) {
            int selectSkin = this.random.nextInt(9);
            if (selectSkin < 4) {
                variant = getVariant();
            } else if (selectSkin < 8) {
                variant = horsePartner.getVariant();
            } else {
                variant = (Variant) Util.getRandom(Variant.values(), this.random);
            }
            int selectMarking = this.random.nextInt(5);
            if (selectMarking < 2) {
                markings = getMarkings();
            } else if (selectMarking < 4) {
                markings = horsePartner.getMarkings();
            } else {
                markings = (Markings) Util.getRandom(Markings.values(), this.random);
            }
            baby2.setVariantAndMarkings(variant, markings);
            setOffspringAttributes(partner, baby2);
        }
        return baby2;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void hurtArmor(final DamageSource damageSource, final float damage) {
        doHurtEquipment(damageSource, damage, EquipmentSlot.BODY);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData groupData) {
        Variant variant;
        RandomSource random = level.getRandom();
        if (groupData instanceof HorseGroupData) {
            variant = ((HorseGroupData) groupData).variant;
        } else {
            variant = (Variant) Util.getRandom(Variant.values(), random);
            groupData = new HorseGroupData(variant);
        }
        setVariantAndMarkings(variant, (Markings) Util.getRandom(Markings.values(), random));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Horse$HorseGroupData.class */
    public static class HorseGroupData extends AgeableMob.AgeableMobGroupData {
        public final Variant variant;

        public HorseGroupData(final Variant variant) {
            super(true);
            this.variant = variant;
        }
    }
}
