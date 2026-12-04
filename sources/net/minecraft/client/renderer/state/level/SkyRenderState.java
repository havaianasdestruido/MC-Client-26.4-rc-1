package net.minecraft.client.renderer.state.level;

import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3fc;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/SkyRenderState.class */
public class SkyRenderState {
    public boolean hasSkyOccluder;
    public float occluderStartAngle;
    public float occluderEndAngle;
    public float sunAngle;
    public float moonAngle;
    public float starAngle;
    public float rainBrightness;
    public float starBrightness;
    public Vector4fc sunriseAndSunsetColor;
    public Vector3fc skyColor;
    public float endFlashIntensity;
    public float endFlashXAngle;
    public float endFlashYAngle;
    public DimensionType.Skybox skybox = DimensionType.Skybox.NONE;
    public MoonPhase moonPhase = MoonPhase.FULL_MOON;

    public void reset() {
        this.skybox = DimensionType.Skybox.NONE;
        this.hasSkyOccluder = false;
    }
}
