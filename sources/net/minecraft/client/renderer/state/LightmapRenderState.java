package net.minecraft.client.renderer.state;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/LightmapRenderState.class */
public class LightmapRenderState {
    public float blockFactor;
    public float skyFactor;
    public float brightness;
    public float darknessEffectScale;
    public float nightVisionEffectIntensity;
    public float bossOverlayWorldDarkening;
    public boolean needsUpdate = false;
    public Vector3fc blockLightTint = LightmapRenderStateExtractor.WHITE;
    public Vector3fc skyLightColor = LightmapRenderStateExtractor.WHITE;
    public Vector3fc ambientColor = LightmapRenderStateExtractor.WHITE;
    public Vector3fc nightVisionColor = LightmapRenderStateExtractor.WHITE;
}
