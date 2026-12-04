package net.minecraft.world.phys;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/world/phys/Vec2.class */
public class Vec2 {
    public static final Vec2 ZERO = new Vec2(0.0f, 0.0f);
    public static final Vec2 ONE = new Vec2(1.0f, 1.0f);
    public static final Vec2 UNIT_X = new Vec2(1.0f, 0.0f);
    public static final Vec2 NEG_UNIT_X = new Vec2(-1.0f, 0.0f);
    public static final Vec2 UNIT_Y = new Vec2(0.0f, 1.0f);
    public static final Vec2 NEG_UNIT_Y = new Vec2(0.0f, -1.0f);
    public static final Codec<Vec2> CODEC = Codec.FLOAT.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 2).map(floats -> {
            return new Vec2(((Float) floats.get(0)).floatValue(), ((Float) floats.get(1)).floatValue());
        });
    }, vec -> {
        return List.of(Float.valueOf(vec.x), Float.valueOf(vec.y));
    });
    public final float x;
    public final float y;

    public Vec2(final float x, final float y) {
        this.x = x;
        this.y = y;
    }

    public Vec2 scale(final float s) {
        return new Vec2(this.x * s, this.y * s);
    }

    public float dot(final Vec2 v) {
        return (this.x * v.x) + (this.y * v.y);
    }

    public Vec2 add(final Vec2 rhs) {
        return new Vec2(this.x + rhs.x, this.y + rhs.y);
    }

    public Vec2 add(final float v) {
        return new Vec2(this.x + v, this.y + v);
    }

    public boolean equals(final Object rhs) {
        if (this == rhs) {
            return true;
        }
        if (rhs instanceof Vec2) {
            Vec2 other = (Vec2) rhs;
            return this.x == other.x && this.y == other.y;
        }
        return false;
    }

    public int hashCode() {
        return Objects.hash(Float.valueOf(this.x), Float.valueOf(this.y));
    }

    public Vec2 normalized() {
        float dist = Mth.sqrt((this.x * this.x) + (this.y * this.y));
        return dist < 1.0E-4f ? ZERO : new Vec2(this.x / dist, this.y / dist);
    }

    public float length() {
        return Mth.sqrt((this.x * this.x) + (this.y * this.y));
    }

    public float lengthSquared() {
        return (this.x * this.x) + (this.y * this.y);
    }

    public float distanceToSqr(final Vec2 p) {
        float xd = p.x - this.x;
        float yd = p.y - this.y;
        return (xd * xd) + (yd * yd);
    }

    public Vec2 negated() {
        return new Vec2(-this.x, -this.y);
    }

    public Vec2 rotate(final double angleRadians) {
        float cosine = Mth.cos(angleRadians);
        float sine = Mth.sin(angleRadians);
        return new Vec2((this.x * cosine) - (this.y * sine), (this.y * cosine) + (this.x * sine));
    }
}
