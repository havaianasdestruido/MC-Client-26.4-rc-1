package net.minecraft.world.entity.animal.equine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/Mule.class */
public class Mule extends AbstractChestedHorse {
    public Mule(final EntityType<? extends Mule> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.MULE_AMBIENT;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getAngrySound() {
        return SoundEvents.MULE_ANGRY;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.MULE_DEATH;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected SoundEvent getEatingSound() {
        return SoundEvents.MULE_EAT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.MULE_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public void playJumpSound() {
        playSound(SoundEvents.MULE_JUMP, 0.4f, 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractChestedHorse
    public SoundEvent getChestEquipSound() {
        return SoundEvents.MULE_CHEST;
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityTypes.MULE.create(level, EntitySpawnReason.BREEDING);
    }
}
