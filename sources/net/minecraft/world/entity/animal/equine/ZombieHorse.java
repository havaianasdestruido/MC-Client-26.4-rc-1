package net.minecraft.world.entity.animal.equine;

import java.util.Objects;
import java.util.function.DoubleSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/ZombieHorse.class */
public class ZombieHorse extends AbstractHorse {
    private static final float SPEED_FACTOR = 42.16f;
    private static final double BASE_JUMP_STRENGTH = 0.5d;
    private static final double PER_RANDOM_JUMP_STRENGTH = 0.06666666666666667d;
    private static final double BASE_SPEED = 9.0d;
    private static final double PER_RANDOM_SPEED = 1.0d;
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.ZOMBIE_HORSE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityTypes.ZOMBIE_HORSE.getHeight() - 0.25f, 0.0f)).scale(0.7f);

    public ZombieHorse(final EntityType<? extends ZombieHorse> type, final Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 25.0d);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        setPersistenceRequired();
        return super.interact(player, hand, location);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public boolean isMobControlled() {
        return getFirstPassenger() instanceof Mob;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void randomizeAttributes(final RandomSource random) {
        AttributeInstance attribute = getAttribute(Attributes.JUMP_STRENGTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(generateZombieHorseJumpStrength(this::nextDouble));
        AttributeInstance attribute2 = getAttribute(Attributes.MOVEMENT_SPEED);
        Objects.requireNonNull(random);
        attribute2.setBaseValue(generateZombieHorseSpeed(this::nextDouble));
    }

    private static double generateZombieHorseJumpStrength(final DoubleSupplier probabilityProvider) {
        return 0.5d + (probabilityProvider.getAsDouble() * PER_RANDOM_JUMP_STRENGTH) + (probabilityProvider.getAsDouble() * PER_RANDOM_JUMP_STRENGTH) + (probabilityProvider.getAsDouble() * PER_RANDOM_JUMP_STRENGTH);
    }

    private static double generateZombieHorseSpeed(final DoubleSupplier probabilityProvider) {
        return (((BASE_SPEED + (probabilityProvider.getAsDouble() * 1.0d)) + (probabilityProvider.getAsDouble() * 1.0d)) + (probabilityProvider.getAsDouble() * 1.0d)) / 42.15999984741211d;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_HORSE_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_HORSE_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ZOMBIE_HORSE_HURT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getAngrySound() {
        return SoundEvents.ZOMBIE_HORSE_ANGRY;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.ZOMBIE_HORSE_EAT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.ZOMBIE_HORSE.create(level, EntitySpawnReason.BREEDING);
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canFallInLove() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25d, i -> {
            return i.is((TagKey) ItemTags.ZOMBIE_HORSE_FOOD);
        }, false));
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        Zombie zombie;
        if (spawnReason == EntitySpawnReason.NATURAL && (zombie = EntityTypes.ZOMBIE.create(level(), EntitySpawnReason.JOCKEY)) != null) {
            zombie.snapTo(getX(), getY(), getZ(), getYRot(), 0.0f);
            zombie.finalizeSpawn(level, difficulty, spawnReason, null);
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
            zombie.startRiding(this, false, false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        boolean shouldOpenInventory = !isBaby() && isTamed() && player.isSecondaryUseActive();
        if (isVehicle() || shouldOpenInventory) {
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

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return isTamed() || !isMobControlled();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.ZOMBIE_HORSE_FOOD);
    }

    @Override // net.minecraft.world.entity.Mob
    protected EquipmentSlot sunProtectionSlot() {
        return EquipmentSlot.BODY;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Leashable
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04d, 0.41d, 0.18d, 0.73d);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.Mob
    public float chargeSpeedModifier() {
        return 1.4f;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canAgeUp() {
        return false;
    }
}
