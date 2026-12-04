package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/BlindnessFogEnvironment.class */
public class BlindnessFogEnvironment extends MobEffectFogEnvironment {
    @Override // net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment
    public Holder<MobEffect> getMobEffect() {
        return MobEffects.BLINDNESS;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public void setupFog(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker) {
        Entity entity = camera.entity();
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) entity;
            MobEffectInstance effect = livingEntity.getEffect(getMobEffect());
            if (effect != null) {
                float distance = effect.isInfiniteDuration() ? 5.0f : Mth.lerp(Math.min(1.0f, effect.getDuration() / 20.0f), renderDistance, 5.0f);
                fog.environmentalStart = distance * 0.25f;
                fog.environmentalEnd = distance;
                fog.skyEnd = distance * 0.8f;
                fog.cloudEnd = distance * 0.8f;
            }
        }
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public float getModifiedDarkness(final LivingEntity entity, float darkness, final float partialTickTime) {
        MobEffectInstance instance = entity.getEffect(getMobEffect());
        if (instance != null) {
            if (instance.endsWithin(19)) {
                darkness = Math.max(instance.getDuration() / 20.0f, darkness);
            } else {
                darkness = 1.0f;
            }
        }
        return darkness;
    }
}
