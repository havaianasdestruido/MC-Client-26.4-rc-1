package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/fog/environment/AtmosphericFogEnvironment.class */
public class AtmosphericFogEnvironment extends FogEnvironment {
    private static final int MIN_RAIN_FOG_SKY_LIGHT = 8;
    private static final float RAIN_FOG_START_OFFSET = -160.0f;
    private static final float RAIN_FOG_END_OFFSET = -256.0f;
    private float rainFogMultiplier;

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public Vector3fc getBaseColor(final ClientLevel level, final Camera camera, final int renderDistance, final float partialTicks) {
        Vector3fc fogColor = (Vector3fc) camera.attributeProbe().getValue(EnvironmentAttributes.FOG_COLOR, partialTicks);
        if (renderDistance >= 4) {
            float sunAngle = ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, partialTicks)).floatValue() * 0.017453292f;
            float sunX = Mth.sin((double) sunAngle) > 0.0f ? -1.0f : 1.0f;
            Vector3fc forwardVector = camera.isPanoramicMode() ? camera.panoramicForwards() : camera.forwardVector();
            float lookingAtTheSunFactor = forwardVector.dot(sunX, 0.0f, 0.0f);
            if (lookingAtTheSunFactor > 0.0f) {
                Vector4fc color = (Vector4fc) camera.attributeProbe().getValue(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, partialTicks);
                float alpha = color.w();
                if (alpha > 0.0f) {
                    fogColor = ARGB.srgbLerp(lookingAtTheSunFactor * alpha, fogColor, (Vector3fc) new Vector3f().set(color));
                }
            }
        }
        Vector3fc skyColor = (Vector3fc) camera.attributeProbe().getValue(EnvironmentAttributes.SKY_COLOR, partialTicks);
        Vector3fc skyColor2 = applyWeatherDarken(skyColor, level.getRainLevel(partialTicks), level.getThunderLevel(partialTicks));
        float skyFogEnd = Math.min(((Float) camera.attributeProbe().getValue(EnvironmentAttributes.SKY_FOG_END_DISTANCE, partialTicks)).floatValue() / 16.0f, renderDistance);
        float skyColorMixFactor = Mth.clampedLerp(skyFogEnd / 32.0f, 0.25f, 1.0f);
        return ARGB.srgbLerp(1.0f - ((float) Math.pow(skyColorMixFactor, 0.25d)), fogColor, (Vector3fc) new Vector3f().set(skyColor2));
    }

    private static Vector3fc applyWeatherDarken(Vector3fc color, final float rainLevel, final float thunderLevel) {
        if (rainLevel > 0.0f) {
            float rainColorModifier = 1.0f - (rainLevel * 0.5f);
            float rainBlueColorModifier = 1.0f - (rainLevel * 0.4f);
            color = ARGB.scaleRGB(color, rainColorModifier, rainColorModifier, rainBlueColorModifier);
        }
        if (thunderLevel > 0.0f) {
            color = ARGB.scaleRGB(color, 1.0f - (thunderLevel * 0.5f));
        }
        return color;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public void setupFog(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker) {
        updateRainFogState(camera, level, deltaTracker);
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        fog.environmentalStart = ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.FOG_START_DISTANCE, partialTicks)).floatValue();
        fog.environmentalEnd = ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.FOG_END_DISTANCE, partialTicks)).floatValue();
        fog.environmentalStart += RAIN_FOG_START_OFFSET * this.rainFogMultiplier;
        float minRainFogEnd = Math.min(96.0f, fog.environmentalEnd);
        fog.environmentalEnd = Math.max(minRainFogEnd, fog.environmentalEnd + (RAIN_FOG_END_OFFSET * this.rainFogMultiplier));
        fog.skyEnd = Math.min(renderDistance, ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.SKY_FOG_END_DISTANCE, partialTicks)).floatValue());
        fog.cloudEnd = Math.min(Minecraft.getInstance().options.cloudRange().get().intValue() * 16, ((Float) camera.attributeProbe().getValue(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, partialTicks)).floatValue());
        if (Minecraft.getInstance().gui.hud.getBossOverlay().shouldCreateWorldFog()) {
            fog.environmentalStart = Math.min(fog.environmentalStart, 10.0f);
            fog.environmentalEnd = Math.min(fog.environmentalEnd, 96.0f);
            fog.skyEnd = fog.environmentalEnd;
            fog.cloudEnd = fog.environmentalEnd;
        }
    }

    private void updateRainFogState(final Camera camera, final ClientLevel level, final DeltaTracker deltaTracker) {
        BlockPos blockPos = camera.blockPosition();
        Biome biome = level.getBiome(blockPos).value();
        float deltaTicks = deltaTracker.getGameTimeDeltaTicks();
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        boolean rainsInBiome = biome.hasPrecipitation();
        float skyLightLevelMultiplier = Math.clamp((level.getLightEngine().getLayerListener(LightLayer.SKY).getLightValue(blockPos) - 8.0f) / 7.0f, 0.0f, 1.0f);
        float targetRainFogMultiplier = level.getRainLevel(partialTicks) * skyLightLevelMultiplier * (rainsInBiome ? 1.0f : 0.5f);
        this.rainFogMultiplier += (targetRainFogMultiplier - this.rainFogMultiplier) * deltaTicks * 0.2f;
    }

    @Override // net.minecraft.client.renderer.fog.environment.FogEnvironment
    public boolean isApplicable(final FogType fogType, final Entity entity) {
        return fogType == FogType.ATMOSPHERIC;
    }
}
