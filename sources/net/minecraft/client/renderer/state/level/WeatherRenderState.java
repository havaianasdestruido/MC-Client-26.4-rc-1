package net.minecraft.client.renderer.state.level;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.WeatherEffectRenderer;

/* loaded from: client (1).jar:net/minecraft/client/renderer/state/level/WeatherRenderState.class */
public class WeatherRenderState {
    public final List<WeatherEffectRenderer.ColumnInstance> rainColumns = new ArrayList();
    public final List<WeatherEffectRenderer.ColumnInstance> snowColumns = new ArrayList();
    public float intensity;
    public int radius;

    public void reset() {
        this.rainColumns.clear();
        this.snowColumns.clear();
        this.intensity = 0.0f;
        this.radius = 0;
    }
}
