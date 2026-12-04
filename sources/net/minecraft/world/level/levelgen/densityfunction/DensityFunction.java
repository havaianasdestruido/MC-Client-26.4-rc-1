package net.minecraft.world.level.levelgen.densityfunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Interval;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.Upscaler;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunction.class */
public interface DensityFunction {
    public static final Codec<Holder<DensityFunction>> REFERENCE_CODEC = RegistryCodecs.holder(Registries.DENSITY_FUNCTION);
    public static final Codec<DensityFunction> CODEC = RegistryCodecs.holder(Registries.DENSITY_FUNCTION, DensityFunctions.DIRECT_CODEC).xmap(;
    public static final int AXIS_X = 1;
    public static final int AXIS_Y = 2;
    public static final int AXIS_Z = 4;
    public static final int NO_AXES = 0;
    public static final int ALL_AXES = 7;

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunction$Axes.class */
    public @interface Axes {
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunction$CompileContext.class */
    public interface CompileContext {
        Noise createNoiseSampler(Holder<NormalNoise> parameters);

        RandomSource createRandom(Identifier seed);

        @Deprecated
        RandomSource createEndIslandRandom();

        Upscaler.Cache upscalerCache();

        VerticalAnchor.Context verticalAnchors();
    }

    DensitySampler compileSampler(CompileContext context);

    DensityFunction rewriteChildren(DfRewriteRule rule);

    Interval range();

    int domainAxes();

    MapCodec<? extends DensityFunction> codec();

    static int axesFrom(final Direction.Axis axis) {
        switch (axis) {
            case X:
                return 1;
            case Y:
                return 2;
            case Z:
                return 4;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    static String idShortString(final Holder<?> inner) {
        return ((ResourceKey) inner.unwrapKey().orElseThrow()).identifier().toShortString();
    }

    @VisibleForDebug
    default String getDebugName() {
        Identifier key = BuiltInRegistries.DENSITY_FUNCTION_TYPE.getKey(codec());
        return ((Identifier) Objects.requireNonNull(key)).toShortString();
    }

    default DensityFunction clamp(final float min, final float max) {
        return DensityFunctions.clamp(this, min, max);
    }

    default DensityFunction abs() {
        return DensityFunctions.abs(this);
    }

    default DensityFunction square() {
        return DensityFunctions.square(this);
    }

    default DensityFunction cube() {
        return DensityFunctions.cube(this);
    }

    default DensityFunction sqrt() {
        return DensityFunctions.sqrt(this);
    }

    default DensityFunction halfNegative() {
        return DensityFunctions.halfNegative(this);
    }

    default DensityFunction quarterNegative() {
        return DensityFunctions.quarterNegative(this);
    }

    default DensityFunction reciprocal() {
        return DensityFunctions.reciprocal(this);
    }

    default DensityFunction negate() {
        return DensityFunctions.negate(this);
    }

    default DensityFunction squeeze() {
        return DensityFunctions.squeeze(this);
    }

    default DensityFunction log() {
        return DensityFunctions.log(this);
    }

    default DensityFunction sign() {
        return DensityFunctions.sign(this);
    }

    default DensityFunction add(final DensityFunction right) {
        return DensityFunctions.add(this, right);
    }

    default DensityFunction add(final float right) {
        return DensityFunctions.add(this, DensityFunctions.constant(right));
    }

    default DensityFunction sub(final DensityFunction right) {
        return DensityFunctions.sub(this, right);
    }

    default DensityFunction sub(final float right) {
        return DensityFunctions.sub(this, DensityFunctions.constant(right));
    }

    default DensityFunction mul(final DensityFunction right) {
        return DensityFunctions.mul(this, right);
    }

    default DensityFunction mul(final float right) {
        return DensityFunctions.mul(this, DensityFunctions.constant(right));
    }

    default DensityFunction div(final DensityFunction right) {
        return DensityFunctions.div(this, right);
    }

    default DensityFunction div(final float right) {
        return DensityFunctions.div(this, DensityFunctions.constant(right));
    }

    default DensityFunction pow(final DensityFunction exponent) {
        return DensityFunctions.pow(this, exponent);
    }

    default DensityFunction pow(final float exponent) {
        if (exponent == 0.5f) {
            return sqrt();
        }
        if (exponent == 2.0f) {
            return square();
        }
        if (exponent == 3.0f) {
            return cube();
        }
        return DensityFunctions.pow(this, DensityFunctions.constant(exponent));
    }
}
