package net.minecraft.util;

import java.util.Objects;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/util/BoundedFloatFunction.class */
public interface BoundedFloatFunction<C> {
    public static final BoundedFloatFunction<Float> IDENTITY = new BoundedFloatFunction<Float>() { // from class: net.minecraft.util.BoundedFloatFunction.2
        @Override // net.minecraft.util.BoundedFloatFunction
        public float apply(final Float value) {
            return value.floatValue();
        }

        @Override // net.minecraft.util.BoundedFloatFunction
        public Interval range() {
            return Interval.INFINITE;
        }
    };

    float apply(final C c);

    Interval range();

    static <C> BoundedFloatFunction<C> constant(final float value) {
        final Interval range = Interval.ofExact(value);
        return new BoundedFloatFunction<C>() { // from class: net.minecraft.util.BoundedFloatFunction.1
            @Override // net.minecraft.util.BoundedFloatFunction
            public float apply(final C c) {
                return value;
            }

            @Override // net.minecraft.util.BoundedFloatFunction
            public Interval range() {
                return range;
            }
        };
    }

    default <C2> BoundedFloatFunction<C2> comap(final Function<C2, C> function) {
        return new BoundedFloatFunction<C2>(this) { // from class: net.minecraft.util.BoundedFloatFunction.3
            {
                Objects.requireNonNull(this);
            }

            /* JADX WARN: Multi-variable type inference failed */
            @Override // net.minecraft.util.BoundedFloatFunction
            public float apply(final C2 c2) {
                return this.apply(function.apply(c2));
            }

            @Override // net.minecraft.util.BoundedFloatFunction
            public Interval range() {
                return this.range();
            }
        };
    }
}
