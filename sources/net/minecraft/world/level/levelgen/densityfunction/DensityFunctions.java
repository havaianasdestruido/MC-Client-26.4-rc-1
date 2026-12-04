package net.minecraft.world.level.levelgen.densityfunction;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.ConstantFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.DistanceToPointFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.EndIslandFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.GradientFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.NoiseFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.ShiftNoiseFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.SimpleDensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.BinaryFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.BlendDensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.ClampFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.DomainWarpFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.FindTopSurfaceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.IntervalSelectFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.LerpFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.PowFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.RangeChoiceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.RoundFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SliceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.UnaryFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunctions.class */
public final class DensityFunctions {
    public static final float MAX_REASONABLE_NOISE_VALUE = 1000000.0f;
    public static final Codec<Float> NOISE_VALUE_CODEC = Codec.floatRange(-1000000.0f, 1000000.0f);
    private static final Codec<DensityFunction> FULL_DIRECT_CODEC = BuiltInRegistries.DENSITY_FUNCTION_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());
    public static final Codec<DensityFunction> DIRECT_CODEC = Codec.either(NOISE_VALUE_CODEC, FULL_DIRECT_CODEC).xmap(either -> {
        return (DensityFunction) either.map((v0) -> {
            return constant(v0);
        }, Function.identity());
    }, ;
    private static final ConstantFunction ZERO = new ConstantFunction(0.0f);

    public static void bootstrap(final WritableRegistry<MapCodec<? extends DensityFunction>> registry) {
        SimpleDensityFunction[] values;
        UnaryFunction.Type[] values2;
        RoundFunction.Type[] values3;
        BinaryFunction.Type[] values4;
        register(registry, "constant", ConstantFunction.CODEC);
        for (SimpleDensityFunction simple : SimpleDensityFunction.values()) {
            register(registry, simple.id(), simple.codec());
        }
        register(registry, "noise", NoiseFunction.CODEC);
        register(registry, "end_outer_islands", EndIslandFunction.CODEC);
        register(registry, "distance_to_point", DistanceToPointFunction.CODEC);
        register(registry, "gradient", GradientFunction.CODEC);
        register(registry, "shift_a", ShiftNoiseFunction.ShiftA.CODEC);
        register(registry, "shift_b", ShiftNoiseFunction.ShiftB.CODEC);
        register(registry, "shift", ShiftNoiseFunction.Shift.CODEC);
        for (UnaryFunction.Type unary : UnaryFunction.Type.values()) {
            register(registry, unary.id, unary.codec);
        }
        for (RoundFunction.Type type : RoundFunction.Type.values()) {
            register(registry, type.id, type.codec);
        }
        for (BinaryFunction.Type binary : BinaryFunction.Type.values()) {
            register(registry, binary.id, binary.codec);
        }
        register(registry, "pow", PowFunction.CODEC);
        register(registry, "spline", SplineFunction.CODEC);
        register(registry, "lerp", LerpFunction.CODEC);
        register(registry, "clamp", ClampFunction.CODEC);
        register(registry, "range_choice", RangeChoiceFunction.CODEC);
        register(registry, "interval_select", IntervalSelectFunction.CODEC);
        register(registry, "cache", CacheFunction.CODEC);
        register(registry, "blend_density", BlendDensityFunction.CODEC);
        register(registry, "upscale", UpscaleFunction.CODEC);
        register(registry, "slice", SliceFunction.CODEC);
        register(registry, "find_top_surface", FindTopSurfaceFunction.CODEC);
        register(registry, "domain_warp", DomainWarpFunction.CODEC);
        register(registry, "old_blended_noise", BlendedNoise.CODEC);
    }

    private static void register(final WritableRegistry<MapCodec<? extends DensityFunction>> registry, final String name, final MapCodec<? extends DensityFunction> codec) {
        Registry.register((WritableRegistry<? super MapCodec<? extends DensityFunction>>) registry, name, codec);
    }

    private DensityFunctions() {
    }

    public static DensityFunction zero() {
        return ZERO;
    }

    public static DensityFunction constant(final float value) {
        return new ConstantFunction(value);
    }

    public static DensityFunction abs(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.ABS, input);
    }

    public static DensityFunction square(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.SQUARE, input);
    }

    public static DensityFunction cube(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.CUBE, input);
    }

    public static DensityFunction sqrt(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.SQRT, input);
    }

    public static DensityFunction halfNegative(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.HALF_NEGATIVE, input);
    }

    public static DensityFunction quarterNegative(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.QUARTER_NEGATIVE, input);
    }

    public static DensityFunction reciprocal(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.RECIPROCAL, input);
    }

    public static DensityFunction negate(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.NEGATE, input);
    }

    public static DensityFunction squeeze(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.SQUEEZE, input);
    }

    public static DensityFunction log(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.LOG, input);
    }

    public static DensityFunction sign(final DensityFunction input) {
        return new UnaryFunction(UnaryFunction.Type.SIGN, input);
    }

    public static DensityFunction nearestNeighborUpscale(final DensityFunction input, final int cellSizeXz, final int cellSizeY) {
        return upscale(input, UpscaleFunction.Mode.NEAREST_NEIGHBOR, cellSizeXz, cellSizeY);
    }

    public static DensityFunction linearUpscale(final DensityFunction input, final int cellSizeXz, final int cellSizeY) {
        return upscale(input, UpscaleFunction.Mode.INTERPOLATE_LINEAR, cellSizeXz, cellSizeY);
    }

    public static DensityFunction cubicUpscale(final DensityFunction input, final int cellSizeXz, final int cellSizeY) {
        return upscale(input, UpscaleFunction.Mode.INTERPOLATE_CUBIC, cellSizeXz, cellSizeY);
    }

    public static DensityFunction cubicBSplineUpscale(final DensityFunction input, final int cellSizeXz, final int cellSizeY) {
        return upscale(input, UpscaleFunction.Mode.B_SPLINE_CUBIC, cellSizeXz, cellSizeY);
    }

    public static UpscaleFunction upscale(final DensityFunction input, final UpscaleFunction.Mode mode, final int cellSizeXz, final int cellSizeY) {
        return upscale(input, mode, cellSizeXz, mode, cellSizeY);
    }

    public static UpscaleFunction upscale(final DensityFunction input, final UpscaleFunction.Mode modeXz, final int cellSizeXz, final UpscaleFunction.Mode modeY, final int cellSizeY) {
        UpscaleFunction.Axis xz = new UpscaleFunction.Axis(modeXz, cellSizeXz);
        UpscaleFunction.Axis y = new UpscaleFunction.Axis(modeY, cellSizeY);
        return new UpscaleFunction(input, xz, y, xz);
    }

    public static DensityFunction cache(final DensityFunction function) {
        return new CacheFunction(function);
    }

    public static DensityFunction mappedNoise(final Holder<NormalNoise> noiseData, @Deprecated final double xzScale, final double yScale, final float minTarget, final float maxTarget) {
        DensityFunction noise = new NoiseFunction(noiseData, xzScale, yScale, zero(), zero(), zero());
        return remap(noise, -1.0f, 1.0f, minTarget, maxTarget);
    }

    public static DensityFunction mappedNoise(final Holder<NormalNoise> noiseData, final double yScale, final float minTarget, final float maxTarget) {
        return mappedNoise(noiseData, 1.0d, yScale, minTarget, maxTarget);
    }

    public static DensityFunction mappedNoise(final Holder<NormalNoise> noiseData, final float minTarget, final float maxTarget) {
        return mappedNoise(noiseData, 1.0d, 1.0d, minTarget, maxTarget);
    }

    public static DensityFunction shiftedNoise2d(final DensityFunction shiftX, final DensityFunction shiftZ, final double xzScale, final Holder<NormalNoise> noiseData) {
        return new NoiseFunction(noiseData, xzScale, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, shiftX, zero(), shiftZ);
    }

    public static DensityFunction noise(final Holder<NormalNoise> noiseData) {
        return noise(noiseData, 1.0d, 1.0d);
    }

    public static DensityFunction noise(final Holder<NormalNoise> noiseData, final double xzScale, final double yScale) {
        return new NoiseFunction(noiseData, xzScale, yScale, zero(), zero(), zero());
    }

    public static DensityFunction noise(final Holder<NormalNoise> noiseData, final double yScale) {
        return noise(noiseData, 1.0d, yScale);
    }

    public static DensityFunction rangeChoice(final DensityFunction input, final float minInclusive, final float maxExclusive, final DensityFunction whenInRange, final DensityFunction whenOutOfRange) {
        return new RangeChoiceFunction(input, minInclusive, maxExclusive, whenInRange, whenOutOfRange);
    }

    public static DensityFunction intervalSelect(final DensityFunction input, final FloatList thresholds, final List<DensityFunction> functions) {
        return new IntervalSelectFunction(input, thresholds, functions);
    }

    public static DensityFunction shiftA(final Holder<NormalNoise> noiseData) {
        return new ShiftNoiseFunction.ShiftA(noiseData);
    }

    public static DensityFunction shiftB(final Holder<NormalNoise> noiseData) {
        return new ShiftNoiseFunction.ShiftB(noiseData);
    }

    public static DensityFunction shift(final Holder<NormalNoise> noiseData) {
        return new ShiftNoiseFunction.Shift(noiseData);
    }

    public static DensityFunction blendDensity(final DensityFunction input) {
        return new BlendDensityFunction(input);
    }

    public static DensityFunction endOuterIslands() {
        return new EndIslandFunction();
    }

    public static DensityFunction distanceToPoint(final Vec3i point, final DistanceMetric metric) {
        return new DistanceToPointFunction(point, metric);
    }

    public static DensityFunction add(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.ADD, left, right);
    }

    public static DensityFunction sub(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.SUB, left, right);
    }

    public static DensityFunction mul(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.MUL, left, right);
    }

    public static DensityFunction div(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.DIV, left, right);
    }

    public static DensityFunction pow(final DensityFunction base, final DensityFunction exponent) {
        return new PowFunction(base, exponent);
    }

    public static DensityFunction clamp(final DensityFunction input, final float min, final float max) {
        return new ClampFunction(input, min, max);
    }

    public static DensityFunction min(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.MIN, left, right);
    }

    public static DensityFunction max(final DensityFunction left, final DensityFunction right) {
        return new BinaryFunction(BinaryFunction.Type.MAX, left, right);
    }

    public static DensityFunction spline(final CubicSpline<SplineFunction.Coordinate> spline) {
        return new SplineFunction(spline);
    }

    public static DensityFunction sliceY(final DensityFunction input, final int y) {
        return slice(Direction.Axis.Y, y, input);
    }

    public static DensityFunction slice(final Direction.Axis axis, final int coordinate, final DensityFunction input) {
        return new SliceFunction(axis, coordinate, input);
    }

    public static DensityFunction yClampedGradient(final int fromY, final int toY, final float fromValue, final float toValue) {
        return new GradientFunction(Direction.Axis.Y, TilingMode.CLAMP_TO_EDGE, new GradientFunction.Coordinate.Absolute(fromY), new GradientFunction.Coordinate.Absolute(toY), fromValue, toValue);
    }

    public static DensityFunction yClampedGradient(final VerticalAnchor fromY, final VerticalAnchor toY, final float fromValue, final float toValue) {
        return new GradientFunction(Direction.Axis.Y, TilingMode.CLAMP_TO_EDGE, new GradientFunction.Coordinate.YAnchor(fromY), new GradientFunction.Coordinate.YAnchor(toY), fromValue, toValue);
    }

    public static DensityFunction gradient(final Direction.Axis axis, final TilingMode tiling, final int fromCoordinate, final int toCoordinate, final float fromValue, final float toValue) {
        return new GradientFunction(axis, tiling, new GradientFunction.Coordinate.Absolute(fromCoordinate), new GradientFunction.Coordinate.Absolute(toCoordinate), fromValue, toValue);
    }

    public static DensityFunction domainWarp(final DensityFunction input, final DensityFunction offsetX, final DensityFunction offsetY, final DensityFunction offsetZ) {
        return new DomainWarpFunction(input, offsetX, offsetY, offsetZ);
    }

    public static DensityFunction blendAlpha() {
        return SimpleDensityFunction.BLEND_ALPHA;
    }

    public static DensityFunction blendOffset() {
        return SimpleDensityFunction.BLEND_OFFSET;
    }

    public static DensityFunction beardifier() {
        return SimpleDensityFunction.BEARDIFIER;
    }

    public static DensityFunction lerp(final DensityFunction alpha, final DensityFunction first, final DensityFunction second) {
        return new LerpFunction(alpha, first, second);
    }

    public static DensityFunction lerp(final DensityFunction factor, final float first, final DensityFunction second) {
        return lerp(factor, constant(first), second);
    }

    public static DensityFunction round(final RoundFunction.Type type, final DensityFunction input, final DensityFunction multiple) {
        return new RoundFunction(type, input, multiple);
    }

    public static DensityFunction round(final RoundFunction.Type type, final DensityFunction input) {
        return round(type, input, constant(1.0f));
    }

    public static DensityFunction floor(final DensityFunction input, final DensityFunction multiple) {
        return round(RoundFunction.Type.FLOOR, input, multiple);
    }

    public static DensityFunction floor(final DensityFunction input) {
        return floor(input, constant(1.0f));
    }

    public static DensityFunction round(final DensityFunction input, final DensityFunction multiple) {
        return round(RoundFunction.Type.ROUND, input, multiple);
    }

    public static DensityFunction round(final DensityFunction input) {
        return round(input, constant(1.0f));
    }

    public static DensityFunction ceil(final DensityFunction input, final DensityFunction multiple) {
        return round(RoundFunction.Type.CEIL, input, multiple);
    }

    public static DensityFunction ceil(final DensityFunction input) {
        return ceil(input, constant(1.0f));
    }

    public static DensityFunction truncate(final DensityFunction input, final DensityFunction multiple) {
        return round(RoundFunction.Type.TRUNCATE, input, multiple);
    }

    public static DensityFunction truncate(final DensityFunction input) {
        return truncate(input, constant(1.0f));
    }

    public static DensityFunction findTopSurface(final DensityFunction density, final DensityFunction upperBound, final int lowerBound, final int stepSize) {
        return new FindTopSurfaceFunction(density, upperBound, lowerBound, stepSize);
    }

    public static DensityFunction remap(final DensityFunction input, final float fromMin, final float fromMax, final float toMin, final float toMax) {
        float factor = (toMax - toMin) / (fromMax - fromMin);
        float offset = toMin - (fromMin * factor);
        if (offset == 0.0f) {
            return input.mul(factor);
        }
        return input.mul(factor).add(offset);
    }

    public static DensityFunction clampedMap(final DensityFunction input, final float fromMin, final float fromMax, final float toMin, final float toMax) {
        return remap(input.clamp(fromMin, fromMax), fromMin, fromMax, toMin, toMax);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/DensityFunctions$HolderHolder.class */
    public static final class HolderHolder implements DensityFunction {
        private static final int UNCOMPUTED_DOMAIN_AXES = -1;
        private final Holder<DensityFunction> function;
        private Interval range;
        private int domainAxes = -1;

        public HolderHolder(final Holder<DensityFunction> function) {
            this.function = function;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public DensitySampler compileSampler(final DensityFunction.CompileContext context) {
            return this.function.value().compileSampler(context);
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public DensityFunction rewriteChildren(final DfRewriteRule rule) {
            DensityFunction newFunction = rule.rewrite(this.function.value());
            if (newFunction == this.function.value()) {
                return this;
            }
            return newFunction;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public Interval range() {
            if (this.range == null) {
                this.range = this.function.value().range();
            }
            return this.range;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public int domainAxes() {
            if (this.domainAxes == -1) {
                this.domainAxes = this.function.value().domainAxes();
            }
            return this.domainAxes;
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public MapCodec<HolderHolder> codec() {
            throw new UnsupportedOperationException("Calling .codec() on HolderHolder");
        }

        @Override // net.minecraft.world.level.levelgen.densityfunction.DensityFunction
        public String getDebugName() {
            return DensityFunction.idShortString(this.function);
        }

        public Holder<DensityFunction> function() {
            return this.function;
        }

        public boolean equals(final Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj instanceof HolderHolder) {
                HolderHolder holderHolder = (HolderHolder) obj;
                if (this.function.equals(holderHolder.function)) {
                    return true;
                }
            }
            return false;
        }

        public int hashCode() {
            return this.function.hashCode();
        }

        public String toString() {
            return "HolderHolder[" + String.valueOf(this.function) + "]";
        }
    }
}
