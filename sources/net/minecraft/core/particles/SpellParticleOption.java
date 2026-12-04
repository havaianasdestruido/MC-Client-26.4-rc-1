package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;

/* loaded from: client (1).jar:net/minecraft/core/particles/SpellParticleOption.class */
public class SpellParticleOption implements ParticleOptions {
    private final ParticleType<SpellParticleOption> type;
    private final int color;
    private final float power;

    public static MapCodec<SpellParticleOption> codec(final ParticleType<SpellParticleOption> type) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color", -1).forGetter(o -> {
                return Integer.valueOf(o.color);
            }), Codec.FLOAT.optionalFieldOf("power", Float.valueOf(1.0f)).forGetter(o2 -> {
                return Float.valueOf(o2.power);
            })).apply(i, color, power -> {
                return new SpellParticleOption(type, color.intValue(), power.floatValue());
            });
        });
    }

    public static StreamCodec<? super ByteBuf, SpellParticleOption> streamCodec(final ParticleType<SpellParticleOption> type) {
        return StreamCodec.composite(ByteBufCodecs.INT, o -> {
            return Integer.valueOf(o.color);
        }, ByteBufCodecs.FLOAT, o2 -> {
            return Float.valueOf(o2.power);
        }, color, power -> {
            return new SpellParticleOption(type, color.intValue(), power.floatValue());
        });
    }

    private SpellParticleOption(final ParticleType<SpellParticleOption> type, final int color, final float power) {
        this.type = type;
        this.color = color;
        this.power = power;
    }

    @Override // net.minecraft.core.particles.ParticleOptions
    public ParticleType<SpellParticleOption> getType() {
        return this.type;
    }

    public float getRed() {
        return ARGB.red(this.color) / 255.0f;
    }

    public float getGreen() {
        return ARGB.green(this.color) / 255.0f;
    }

    public float getBlue() {
        return ARGB.blue(this.color) / 255.0f;
    }

    public float getPower() {
        return this.power;
    }

    public static SpellParticleOption create(final ParticleType<SpellParticleOption> type, final int color, final float power) {
        return new SpellParticleOption(type, color, power);
    }

    public static SpellParticleOption create(final ParticleType<SpellParticleOption> type, final float red, final float green, final float blue, final float power) {
        return create(type, ARGB.colorFromFloat(1.0f, red, green, blue), power);
    }
}
