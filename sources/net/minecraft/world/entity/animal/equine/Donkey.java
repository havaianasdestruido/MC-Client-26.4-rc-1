package net.minecraft.world.entity.animal.equine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Donkey.class */
public class Donkey extends AbstractChestedHorse {
    public Donkey(final EntityType<? extends Donkey> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.DONKEY_AMBIENT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getAngrySound() {
        return SoundEvents.DONKEY_ANGRY;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.DONKEY_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.DONKEY_EAT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.DONKEY_HURT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal
    public boolean canMate(final Animal partner) {
        if (partner == this) {
            return false;
        }
        return ((partner instanceof Donkey) || (partner instanceof Horse)) && canParent() && ((AbstractHorse) partner).canParent();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public void playJumpSound() {
        playSound(SoundEvents.DONKEY_JUMP, 0.4f, 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        EntityType<? extends AbstractHorse> babyType = partner instanceof Horse ? EntityTypes.MULE : EntityTypes.DONKEY;
        AbstractHorse baby = (AbstractHorse) babyType.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            setOffspringAttributes(partner, baby);
        }
        return baby;
    }
}
