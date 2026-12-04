package net.minecraft.world.entity.animal.camel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/camel/CamelHusk.class */
public class CamelHusk extends Camel {
    public CamelHusk(final EntityType<? extends Camel> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return true;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public boolean isMobControlled() {
        return getFirstPassenger() instanceof Mob;
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        setPersistenceRequired();
        return super.interact(player, hand, location);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Leashable
    public boolean canBeLeashed() {
        return !isMobControlled();
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean isFood(final ItemStack itemStack) {
        return itemStack.is((TagKey) ItemTags.CAMEL_HUSK_FOOD);
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.Mob
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_HUSK_AMBIENT;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public Camel getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }

    @Override // net.minecraft.world.entity.animal.Animal
    public boolean canFallInLove() {
        return false;
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public boolean canBeABaby() {
        return false;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAMEL_HUSK_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.CAMEL_HUSK_HURT;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Entity
    protected void playStepSound(final BlockPos pos, final BlockState blockState) {
        if (blockState.is((TagKey) BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS)) {
            playSound(SoundEvents.CAMEL_HUSK_STEP_SAND, 0.4f, 1.0f);
        } else {
            playSound(SoundEvents.CAMEL_HUSK_STEP, 0.4f, 1.0f);
        }
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel
    protected SoundEvent getDashingSound() {
        return SoundEvents.CAMEL_HUSK_DASH;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel
    protected SoundEvent getDashReadySound() {
        return SoundEvents.CAMEL_HUSK_DASH_READY;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.CAMEL_HUSK_EAT;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel
    protected SoundEvent getStandUpSound() {
        return SoundEvents.CAMEL_HUSK_STAND;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel
    protected SoundEvent getSitDownSound() {
        return SoundEvents.CAMEL_HUSK_SIT;
    }

    @Override // net.minecraft.world.entity.animal.camel.Camel, net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Saddleable
    public Holder<SoundEvent> getSaddleEquipSound() {
        return SoundEvents.CAMEL_HUSK_SADDLE;
    }

    @Override // net.minecraft.world.entity.Mob
    public float chargeSpeedModifier() {
        return 4.0f;
    }
}
