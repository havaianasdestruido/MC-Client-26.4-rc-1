package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/* loaded from: client (1).jar:net/minecraft/core/particles/ScalableParticleOptionsBase.class */
public abstract class ScalableParticleOptionsBase implements ParticleOptions {
    public static final float MIN_SCALE = 0.01f;
    public static final float MAX_SCALE = 4.0f;
    protected static final Codec<Float> SCALE = Codec.FLOAT.validate(v -> {
        if (v.floatValue() >= 0.01f && v.floatValue() <= 4.0f) {
            return DataResult.success(v);
        }
        return DataResult.error(() -> {
            return "Value must be within range [0.01;4.0]: " + v;
        });
    });
    private final float scale;

    public ScalableParticleOptionsBase(final float scale) {
        this.scale = Math.clamp(scale, 0.01f, 4.0f);
    }

    public float getScale() {
        return this.scale;
    }
}
