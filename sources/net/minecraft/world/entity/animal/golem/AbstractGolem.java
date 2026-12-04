package net.minecraft.world.entity.animal.golem;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/golem/AbstractGolem.class */
public abstract class AbstractGolem extends PathfinderMob {
    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractGolem(final EntityType<? extends AbstractGolem> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return null;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return null;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override // net.minecraft.world.entity.Mob
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override // net.minecraft.world.entity.Mob
    public boolean removeWhenFarAway(final double distSqr) {
        return false;
    }
}
