package net.minecraft.util;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/util/Interval.class */
public final class Interval {
    public static final Interval NaI = new Interval(Float.NaN, Float.NaN);
    public static final Interval INFINITE = new Interval(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY);
    private static final Interval NEGATIVE_ONE_TO_ONE = new Interval(-1.0f, 1.0f);
    private static final Interval ZERO_TO_ONE = new Interval(0.0f, 1.0f);
    private final float min;
    private final float max;

    private Interval(final float min, final float max) {
        this.min = min;
        this.max = max;
    }

    public static Interval of(final float min, final float max) {
        if (max < min) {
            throw new IllegalArgumentException("max (" + max + ") < min (" + min + ")");
        }
        if (Float.isNaN(min) || Float.isNaN(max)) {
            throw new IllegalArgumentException("Bounds cannot include NaN [" + min + "; " + max + "]: use Interval.NaI explicitly");
        }
        if (min == Float.NEGATIVE_INFINITY && max == Float.POSITIVE_INFINITY) {
            return INFINITE;
        }
        if (max == 1.0f) {
            if (min == 0.0f) {
                return ZERO_TO_ONE;
            }
            if (min == -1.0f) {
                return NEGATIVE_ONE_TO_ONE;
            }
        }
        return new Interval(min, max);
    }

    public static Interval ofSymmetric(final float range) {
        return of(-range, range);
    }

    public static Interval ofExact(final float value) {
        return of(value, value);
    }

    public static Interval encapsulating(final List<Interval> intervals) {
        if (intervals.isEmpty()) {
            throw new IllegalArgumentException("At least one interval required");
        }
        float min = Float.POSITIVE_INFINITY;
        float max = Float.NEGATIVE_INFINITY;
        for (Interval interval : intervals) {
            if (!interval.isNaI()) {
                min = Math.min(interval.min, min);
                max = Math.max(interval.max, max);
            }
        }
        if (max < min) {
            return NaI;
        }
        return of(min, max);
    }

    public static Interval encapsulating(final Interval... intervals) {
        return encapsulating(List.of((Object[]) intervals));
    }

    public static Interval encapsulating(final float first, final float second) {
        if (Float.isNaN(first) && Float.isNaN(second)) {
            return NaI;
        }
        if (Float.isNaN(first)) {
            return ofExact(second);
        }
        if (Float.isNaN(second)) {
            return ofExact(first);
        }
        return of(Math.min(first, second), Math.max(first, second));
    }

    private static Interval encapsulating(final Interval first, final float second) {
        if (Float.isNaN(second)) {
            return first;
        }
        if (first.isNaI()) {
            return ofExact(second);
        }
        return of(Math.min(first.min(), second), Math.max(first.max(), second));
    }

    public static Interval add(final Interval left, final Interval right) {
        float min = left.min + right.min;
        float max = left.max + right.max;
        if (Float.isNaN(min) || Float.isNaN(max)) {
            return NaI;
        }
        return of(min, max);
    }

    public static Interval sub(final Interval left, final Interval right) {
        float min = left.min - right.max;
        float max = left.max - right.min;
        if (Float.isNaN(min) || Float.isNaN(max)) {
            return NaI;
        }
        return of(min, max);
    }

    public static Interval mul(final Interval left, final Interval right) {
        if (left.isNaI() || right.isNaI()) {
            return NaI;
        }
        float minMin = mulBound(left.min, right.min);
        float minMax = mulBound(left.min, right.max);
        float maxMin = mulBound(left.max, right.min);
        float maxMax = mulBound(left.max, right.max);
        return of(Math.min(Math.min(minMin, minMax), Math.min(maxMin, maxMax)), Math.max(Math.max(minMin, minMax), Math.max(maxMin, maxMax)));
    }

    private static float mulBound(final float left, final float right) {
        if (left == 0.0f || right == 0.0f) {
            return 0.0f;
        }
        return left * right;
    }

    public static Interval reciprocal(final Interval input) {
        if (input.isNaI() || (input.min == 0.0f && input.max == 0.0f)) {
            return NaI;
        }
        if (!input.contains(0.0f)) {
            return of(1.0f / input.max, 1.0f / input.min);
        }
        if (input.max == 0.0f) {
            return of(Float.NEGATIVE_INFINITY, 1.0f / input.min);
        }
        if (input.min == 0.0f) {
            return of(1.0f / input.max, Float.POSITIVE_INFINITY);
        }
        return INFINITE;
    }

    public static Interval div(final Interval left, final Interval right) {
        return mul(left, reciprocal(right));
    }

    public static Interval min(final Interval left, final Interval right) {
        if (left.isNaI() || right.isNaI()) {
            return NaI;
        }
        return of(Math.min(left.min, right.min), Math.min(left.max, right.max));
    }

    public static Interval max(final Interval left, final Interval right) {
        if (left.isNaI() || right.isNaI()) {
            return NaI;
        }
        return of(Math.max(left.min, right.min), Math.max(left.max, right.max));
    }

    public static Interval clamp(final Interval input, final float min, final float max) {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") > max (" + max + ")");
        }
        if (input.isNaI()) {
            return NaI;
        }
        if (input.min >= max) {
            return of(max, max);
        }
        if (input.max <= min) {
            return of(min, min);
        }
        return of(Math.max(input.min, min), Math.min(input.max, max));
    }

    public static Interval abs(final Interval input) {
        if (input.isNaI()) {
            return NaI;
        }
        float max = Math.max(Math.abs(input.min), Math.abs(input.max));
        if (input.contains(0.0f)) {
            return of(0.0f, max);
        }
        return of(Math.min(Math.abs(input.min), Math.abs(input.max)), max);
    }

    public static Interval square(final Interval input) {
        if (input.isNaI()) {
            return NaI;
        }
        float max = Math.max(Mth.square(input.min), Mth.square(input.max));
        if (input.contains(0.0f)) {
            return of(0.0f, max);
        }
        return of(Math.min(Mth.square(input.min), Mth.square(input.max)), max);
    }

    public static Interval pow(final Interval base, final Interval exponent) {
        if (base.isNaI() || exponent.isNaI()) {
            return NaI;
        }
        if (base.min() == base.max()) {
            return pow(base.min(), exponent);
        }
        Interval result = encapsulating(pow(base.min(), exponent), pow(base.max(), exponent));
        if (base.contains(0.0f)) {
            if (base.max() > 0.0f) {
                result = encapsulating(result, pow(0.0f, exponent));
            }
            if (base.min() < 0.0f) {
                result = encapsulating(result, pow(-0.0f, exponent));
            }
        }
        return result;
    }

    private static Interval pow(final float base, final Interval exponent) {
        if (Float.isNaN(base) || exponent.isNaI()) {
            return NaI;
        }
        if (exponent.min() == exponent.max()) {
            float value = (float) Math.pow(base, exponent.min());
            return Float.isNaN(value) ? NaI : ofExact(value);
        } else if (base == 0.0f) {
            return mul(powZeroBase(exponent), ofExact(Math.copySign(1.0f, base)));
        } else {
            if (base == 1.0f) {
                return ofExact(1.0f);
            }
            if (base > 0.0f) {
                return powPositiveBase(base, exponent);
            }
            return powNegativeBase(base, exponent);
        }
    }

    private static Interval powPositiveBase(final float base, final Interval exponent) {
        if (Float.isFinite(exponent.min()) && Float.isFinite(exponent.max())) {
            return encapsulating((float) Math.pow(base, exponent.min()), (float) Math.pow(base, exponent.max()));
        }
        return powInfiniteExponent(base, exponent);
    }

    private static Interval powZeroBase(final Interval exponent) {
        if (exponent.contains(0.0f)) {
            if (exponent.max() == 0.0f) {
                return of(1.0f, Float.POSITIVE_INFINITY);
            }
            if (exponent.min() == 0.0f) {
                return ZERO_TO_ONE;
            }
            return of(0.0f, Float.POSITIVE_INFINITY);
        } else if (exponent.max() < 0.0f) {
            return ofExact(Float.POSITIVE_INFINITY);
        } else {
            return ofExact(0.0f);
        }
    }

    private static Interval powInfiniteExponent(final float base, final Interval exponent) {
        if (Float.isInfinite(exponent.min()) && Float.isInfinite(exponent.max())) {
            return of(0.0f, Float.POSITIVE_INFINITY);
        }
        if (Float.isInfinite(exponent.min())) {
            if (base < 1.0f) {
                return of((float) Math.pow(base, exponent.max()), Float.POSITIVE_INFINITY);
            }
            return of(0.0f, (float) Math.pow(base, exponent.max()));
        } else if (base < 1.0f) {
            return of(0.0f, (float) Math.pow(base, exponent.min()));
        } else {
            return of((float) Math.pow(base, exponent.min()), Float.POSITIVE_INFINITY);
        }
    }

    private static Interval powNegativeBase(final float base, final Interval exponent) {
        float exponentMinInt = (float) Math.ceil(exponent.min());
        float exponentMaxInt = (float) Math.floor(exponent.max());
        if (exponentMaxInt < exponentMinInt) {
            return NaI;
        }
        float baseToMinInt = (float) Math.pow(base, exponentMinInt);
        float baseToMaxInt = (float) Math.pow(base, exponentMaxInt);
        Interval result = encapsulating(baseToMinInt, baseToMaxInt);
        if (Float.isInfinite(exponentMinInt)) {
            result = encapsulating(result, -baseToMinInt);
        } else if (exponentMinInt + 1.0f < exponentMaxInt) {
            result = encapsulating(result, (float) Math.pow(base, exponentMinInt + 1.0f));
        }
        if (Float.isInfinite(exponentMaxInt)) {
            result = encapsulating(result, -baseToMaxInt);
        } else if (exponentMaxInt - 1.0f > exponentMinInt) {
            result = encapsulating(result, (float) Math.pow(base, exponentMaxInt - 1.0f));
        }
        return result;
    }

    public static Interval log(final Interval input) {
        if (input.max() < 0.0f) {
            return NaI;
        }
        Interval clippedInput = max(input, ofExact(0.0f));
        return mapMonotonic(clippedInput, x -> {
            return (float) Math.log(x);
        });
    }

    public static Interval mapMonotonic(final Interval input, final FloatUnaryOperator monotonicOp) {
        if (input.isNaI()) {
            return NaI;
        }
        float mappedMin = monotonicOp.apply(input.min);
        float mappedMax = monotonicOp.apply(input.max);
        if (Float.isNaN(mappedMin) || Float.isNaN(mappedMax)) {
            throw new IllegalStateException("Monotonic operator should not produce NaN");
        }
        return of(Math.min(mappedMin, mappedMax), Math.max(mappedMin, mappedMax));
    }

    public static Interval lerp(final Interval alpha, final Interval first, final Interval second) {
        if (alpha.isNaI() || first.isNaI() || second.isNaI()) {
            return NaI;
        }
        return encapsulating(lerp(alpha, first.min, second.min), lerp(alpha, first.max, second.min), lerp(alpha, first.min, second.max), lerp(alpha, first.max, second.max));
    }

    public static Interval lerp(final Interval alpha, final float first, final float second) {
        if (alpha.isNaI() || Float.isNaN(first) || Float.isNaN(second)) {
            return NaI;
        }
        if (Float.isFinite(first) && Float.isFinite(second)) {
            return lerpFiniteBounds(alpha, first, second);
        }
        return lerpInfiniteBounds(alpha, first, second);
    }

    private static Interval lerpFiniteBounds(final Interval alpha, final float first, final float second) {
        return encapsulating(lerpFiniteBound(alpha.min, first, second), lerpFiniteBound(alpha.max, first, second));
    }

    private static float lerpFiniteBound(final float alpha, final float first, final float second) {
        return first + mulBound(alpha, second - first);
    }

    private static Interval lerpInfiniteBounds(final Interval alpha, final float first, final float second) {
        if (first == second) {
            return ofExact(first);
        }
        float newMin = lerpInfiniteBound(alpha.min, first, second);
        float newMax = lerpInfiniteBound(alpha.max, first, second);
        if (Float.isNaN(newMin) || Float.isNaN(newMax)) {
            return NaI;
        }
        return encapsulating(newMin, newMax);
    }

    private static float lerpInfiniteBound(final float alpha, final float first, final float second) {
        float firstPart = mulBound(1.0f - alpha, first);
        float secondPart = mulBound(alpha, second);
        if (Float.isInfinite(firstPart) && Float.isInfinite(secondPart)) {
            if (alpha <= 0.0f) {
                return second > first ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY;
            } else if (alpha >= 1.0f) {
                return second > first ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
            } else {
                return Float.NaN;
            }
        }
        return firstPart + secondPart;
    }

    public static Interval sign(final Interval input) {
        if (input.isNaI()) {
            return NaI;
        }
        if (input.min() == input.max()) {
            return ofExact(Math.signum(input.min()));
        }
        if (!input.contains(0.0f)) {
            return ofExact(input.min() > 0.0f ? 1.0f : -1.0f);
        } else if (input.min() == 0.0f) {
            return of(0.0f, 1.0f);
        } else {
            if (input.max() == 0.0f) {
                return of(-1.0f, 0.0f);
            }
            return of(-1.0f, 1.0f);
        }
    }

    public boolean contains(final float value) {
        return value >= this.min && value <= this.max;
    }

    public boolean intersects(final Interval other) {
        return this.min <= other.max && this.max >= other.min;
    }

    public boolean isNaI() {
        return this == NaI;
    }

    public float min() {
        return this.min;
    }

    public float max() {
        return this.max;
    }

    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof Interval) {
            Interval interval = (Interval) obj;
            if (this.min == interval.min && this.max == interval.max) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        int hash = Float.hashCode(this.min);
        return (hash * 31) + Float.hashCode(this.max);
    }

    public String toString() {
        if (isNaI()) {
            return "[NaN]";
        }
        return "[" + this.min + "; " + this.max + "]";
    }
}
