package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/core/particles/DustColorTransitionOptions.class */
public class DustColorTransitionOptions extends ScalableParticleOptionsBase {
    public static final int SCULK_PARTICLE_COLOR = 3790560;
    public static final DustColorTransitionOptions SCULK_TO_REDSTONE = new DustColorTransitionOptions(SCULK_PARTICLE_COLOR, DustParticleOptions.REDSTONE_PARTICLE_COLOR, 1.0f);
    public static final MapCodec<DustColorTransitionOptions> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("from_color").forGetter(o -> {
            return Integer.valueOf(o.fromColor);
        }), ExtraCodecs.RGB_COLOR_CODEC.fieldOf("to_color").forGetter(o2 -> {
            return Integer.valueOf(o2.toColor);
        }), SCALE.fieldOf("scale").forGetter((v0) -> {
            return v0.getScale();
        })).apply(i, (v1, v2, v3) -> {
            return new DustColorTransitionOptions(v1, v2, v3);
        });
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, DustColorTransitionOptions> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, o -> {
        return Integer.valueOf(o.fromColor);
    }, ByteBufCodecs.INT, o2 -> {
        return Integer.valueOf(o2.toColor);
    }, ByteBufCodecs.FLOAT, (v0) -> {
        return v0.getScale();
    }, (v1, v2, v3) -> {
        return new DustColorTransitionOptions(v1, v2, v3);
    });
    private final int fromColor;
    private final int toColor;

    public DustColorTransitionOptions(final int fromColor, final int toColor, final float scale) {
        super(scale);
        this.fromColor = fromColor;
        this.toColor = toColor;
    }

    public Vector3f getFromColor() {
        return ARGB.vector3fFromRGB24(this.fromColor);
    }

    public Vector3f getToColor() {
        return ARGB.vector3fFromRGB24(this.toColor);
    }

    @Override // net.minecraft.core.particles.ParticleOptions
    public ParticleType<DustColorTransitionOptions> getType() {
        return ParticleTypes.DUST_COLOR_TRANSITION;
    }
}
