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

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/DarknessFogEnvironment.class */
public class DarknessFogEnvironment extends MobEffectFogEnvironment {
    @Override // net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment
    public Holder<MobEffect> getMobEffect() {
        return MobEffects.DARKNESS;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public void setupFog(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker) {
        LivingEntity livingEntity;
        MobEffectInstance effect;
        Entity entity = camera.entity();
        if ((entity instanceof LivingEntity) && (effect = (livingEntity = (LivingEntity) entity).getEffect(getMobEffect())) != null) {
            float distance = Mth.lerp(effect.getBlendFactor(livingEntity, deltaTracker.getGameTimeDeltaPartialTick(false)), renderDistance, 15.0f);
            fog.environmentalStart = distance * 0.75f;
            fog.environmentalEnd = distance;
            fog.skyEnd = distance;
            fog.cloudEnd = distance;
        }
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public float getModifiedDarkness(final LivingEntity entity, final float darkness, final float partialTickTime) {
        MobEffectInstance instance = entity.getEffect(getMobEffect());
        return instance != null ? Math.max(instance.getBlendFactor(entity, partialTickTime), darkness) : darkness;
    }
}
