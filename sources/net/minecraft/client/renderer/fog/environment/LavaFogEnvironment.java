package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/LavaFogEnvironment.class */
public class LavaFogEnvironment extends FogEnvironment {
    private static final Vector3fc COLOR = ARGB.vector3fFromRGB24(-6743808);

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public Vector3fc getBaseColor(final ClientLevel level, final Camera camera, final int renderDistance, final float partialTicks) {
        return COLOR;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public void setupFog(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker) {
        if (camera.entity().isSpectator()) {
            fog.environmentalStart = -8.0f;
            fog.environmentalEnd = renderDistance * 0.5f;
        } else {
            Entity entity = camera.entity();
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                if (livingEntity.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                    fog.environmentalStart = 0.0f;
                    fog.environmentalEnd = 5.0f;
                }
            }
            fog.environmentalStart = 0.25f;
            fog.environmentalEnd = 1.0f;
        }
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean isApplicable(final FogType fogType, final Entity entity) {
        return fogType == FogType.LAVA;
    }
}
