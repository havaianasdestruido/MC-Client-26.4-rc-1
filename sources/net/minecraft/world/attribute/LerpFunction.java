package net.minecraft.world.attribute;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Vector3fc;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/world/attribute/LerpFunction.class */
public interface LerpFunction<T> {
    public static final LerpFunction<?> CONSTANT = ofStep(1.0f);

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/LerpFunction$AlphaScaler.class */
    public interface AlphaScaler<T> {
        T apply(T item, float alpha);
    }

    T apply(float alpha, T from, T to);

    static LerpFunction<Float> ofFloat() {
        return (v0, v1, v2) -> {
            return Mth.lerp(v0, v1, v2);
        };
    }

    static LerpFunction<Integer> ofInteger() {
        return (v0, v1, v2) -> {
            return Mth.lerpInt(v0, v1, v2);
        };
    }

    static LerpFunction<Float> ofDegrees(final float maxDelta) {
        return alpha, from, to -> {
            float delta = Mth.wrapDegrees(to.floatValue() - from.floatValue());
            if (Math.abs(delta) >= maxDelta) {
                return to;
            }
            return Float.valueOf(from.floatValue() + (alpha * delta));
        };
    }

    static <T> LerpFunction<T> ofConstant() {
        return (LerpFunction<T>) CONSTANT;
    }

    static <T> LerpFunction<T> ofStep(final float threshold) {
        return alpha, from, to -> {
            return alpha >= threshold ? to : from;
        };
    }

    static LerpFunction<Integer> ofColor() {
        return (v0, v1, v2) -> {
            return ARGB.srgbLerp(v0, v1, v2);
        };
    }

    static LerpFunction<Vector3fc> ofColorVec3() {
        return ARGB::srgbLerp;
    }

    static LerpFunction<Vector4fc> ofColorVec4() {
        return ARGB::srgbLerp;
    }

    static <T> LerpFunction<List<T>> ofListCrossFade(final AlphaScaler<T> scaler) {
        return alpha, from, to -> {
            if (alpha == 0.0f) {
                return from;
            }
            if (alpha == 1.0f) {
                return to;
            }
            ImmutableList.Builder<T> builder = ImmutableList.builderWithExpectedSize(from.size() + to.size());
            for (Object obj : from) {
                builder.add(scaler.apply(obj, 1.0f - alpha));
            }
            for (Object obj2 : to) {
                builder.add(scaler.apply(obj2, alpha));
            }
            return builder.build();
        };
    }
}
