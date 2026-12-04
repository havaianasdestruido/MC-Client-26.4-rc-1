package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/WaterFogEnvironment.class */
public class WaterFogEnvironment extends FogEnvironment {
    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public void setupFog(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker) {
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        fog.environmentalStart = ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_START_DISTANCE, partialTicks)).floatValue();
        fog.environmentalEnd = ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_END_DISTANCE, partialTicks)).floatValue();
        Entity entity = camera.entity();
        if (entity instanceof LocalPlayer) {
            LocalPlayer player = (LocalPlayer) entity;
            fog.environmentalEnd *= Math.max(0.25f, player.getWaterVision());
        }
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean isApplicable(final FogType fogType, final Entity entity) {
        return fogType == FogType.WATER;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public Vector3fc getBaseColor(final ClientLevel level, final Camera camera, final int renderDistance, final float partialTicks) {
        return (Vector3fc) camera.attributeProbe().getValue(EnvironmentAttributes.WATER_FOG_COLOR, partialTicks);
    }
}
