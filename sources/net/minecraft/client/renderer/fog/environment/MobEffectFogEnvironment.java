package net.minecraft.client.renderer.fog.environment;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/MobEffectFogEnvironment.class */
public abstract class MobEffectFogEnvironment extends FogEnvironment {
    public abstract Holder<MobEffect> getMobEffect();

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean providesColor() {
        return false;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean modifiesDarkness() {
        return true;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean isApplicable(final FogType fogType, final Entity entity) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            if (livingEntity.hasEffect(getMobEffect())) {
                return true;
            }
        }
        return false;
    }
}
