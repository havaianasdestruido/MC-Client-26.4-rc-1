package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.network.chat.ComponentUtils;

/* loaded from: client (1).jar:net/minecraft/util/CubicSpline.class */
public interface CubicSpline<I> {
    void forEachCoordinate(Consumer<I> consumer);

    <R extends BoundedFloatFunction<?>> CubicSpline<R> mapCoordinates(Function<I, R> mapper);

    Interval range();

    @VisibleForDebug
    String parityString();

    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.sample(net.minecraft.util.CubicSpline<I>, C):float
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    static <C, I extends net.minecraft.util.BoundedFloatFunction<C>> float sample(net.minecraft.util.CubicSpline<I> r5, C r6) {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r7
            r3 = -1
            r4 = r5
            r5 = 0
            short r4 = r4[r5]
            java.lang.MatchException r5 = new java.lang.MatchException
            r6 = r5
            r7 = 0
            r8 = 0
            r6.<init>(r7, r8)
            throw r5
            r0 = r7
            net.minecraft.util.CubicSpline$Multipoint r0 = (net.minecraft.util.CubicSpline.Multipoint) r0
            r9 = r0
            r0 = r9
            r1 = r6
            float r0 = net.minecraft.util.CubicSpline.Multipoint.sample(r0, r1)
            goto L4c
            r1 = r7
            net.minecraft.util.CubicSpline$Constant r1 = (net.minecraft.util.CubicSpline.Constant) r1
            r10 = r1
            r1 = r10
            float r1 = r1.value()
            return r0
            r0 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.sample(net.minecraft.util.CubicSpline, java.lang.Object):float");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x000B: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x000B: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.asSampler(net.minecraft.util.CubicSpline<I>):net.minecraft.util.BoundedFloatFunction<C>
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    static <C, I extends net.minecraft.util.BoundedFloatFunction<C>> net.minecraft.util.BoundedFloatFunction<C> asSampler(net.minecraft.util.CubicSpline<I> r5) {
        /*
            r0 = r5
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r6 = r0
            r0 = 0
            r7 = r0
            r0 = r6
            r1 = r7
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r7
            r3 = -1
            r4 = r5
            r5 = 0
            r192 = r5
            r5 = 0
            r6 = r5
            r7 = 0
            r8 = 0
            r6.<init>(r7, r8)
            throw r5
            r0 = r6
            net.minecraft.util.CubicSpline$Multipoint r0 = (net.minecraft.util.CubicSpline.Multipoint) r0
            r8 = r0
            net.minecraft.util.CubicSpline$1 r0 = new net.minecraft.util.CubicSpline$1
            r1 = r0
            r2 = r8
            r1.<init>()
            goto L50
            r1 = r6
            net.minecraft.util.CubicSpline$Constant r1 = (net.minecraft.util.CubicSpline.Constant) r1
            r9 = r1
            r1 = r9
            float r1 = r1.value()
            net.minecraft.util.BoundedFloatFunction r1 = net.minecraft.util.BoundedFloatFunction.constant(r1)
            return r0
            r0 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.asSampler(net.minecraft.util.CubicSpline):net.minecraft.util.BoundedFloatFunction");
    }

    @VisibleForDebug
    /* loaded from: client (1).jar:net/minecraft/util/CubicSpline$Multipoint.class */
    public static final class Multipoint<I extends BoundedFloatFunction<?>> extends Record implements CubicSpline<I> {
        private final I coordinate;
        private final float[] locations;
        private final List<CubicSpline<I>> values;
        private final float[] derivatives;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Multipoint.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Multipoint.toString():java.lang.String");
        }

        public I coordinate() {
            return this.coordinate;
        }

        public float[] locations() {
            return this.locations;
        }

        public List<CubicSpline<I>> values() {
            return this.values;
        }

        public float[] derivatives() {
            return this.derivatives;
        }

        public Multipoint(I coordinate, float[] locations, List<CubicSpline<I>> values, float[] derivatives) {
            validateSizes(locations, values, derivatives);
            this.coordinate = coordinate;
            this.locations = locations;
            this.values = values;
            this.derivatives = derivatives;
        }

        @Override // net.minecraft.util.CubicSpline
        public Interval range() {
            int lastIndex = this.locations.length - 1;
            float minValue = Float.POSITIVE_INFINITY;
            float maxValue = Float.NEGATIVE_INFINITY;
            Interval inputRange = this.coordinate.range();
            if (inputRange.isNaI()) {
                return inputRange;
            }
            if (inputRange.min() < this.locations[0]) {
                Interval firstRange = ((CubicSpline) this.values.getFirst()).range();
                float edge1 = linearExtend(inputRange.min(), this.locations, firstRange.min(), this.derivatives, 0);
                float edge2 = linearExtend(inputRange.min(), this.locations, firstRange.max(), this.derivatives, 0);
                minValue = Math.min(Float.POSITIVE_INFINITY, Math.min(edge1, edge2));
                maxValue = Math.max(Float.NEGATIVE_INFINITY, Math.max(edge1, edge2));
            }
            if (inputRange.max() > this.locations[lastIndex]) {
                Interval lastRange = this.values.get(lastIndex).range();
                float edge12 = linearExtend(inputRange.max(), this.locations, lastRange.min(), this.derivatives, lastIndex);
                float edge22 = linearExtend(inputRange.max(), this.locations, lastRange.max(), this.derivatives, lastIndex);
                minValue = Math.min(minValue, Math.min(edge12, edge22));
                maxValue = Math.max(maxValue, Math.max(edge12, edge22));
            }
            List<Interval> valueRanges = List.copyOf(Lists.transform(this.values, (v0) -> {
                return v0.range();
            }));
            for (Interval range : valueRanges) {
                minValue = Math.min(minValue, range.min());
                maxValue = Math.max(maxValue, range.max());
            }
            for (int i = 0; i < lastIndex; i++) {
                float x1 = this.locations[i];
                float x2 = this.locations[i + 1];
                float xDiff = x2 - x1;
                Interval range1 = valueRanges.get(i);
                Interval range2 = valueRanges.get(i + 1);
                float min1 = range1.min();
                float max1 = range1.max();
                float min2 = range2.min();
                float max2 = range2.max();
                float d1 = this.derivatives[i];
                float d2 = this.derivatives[i + 1];
                if (d1 != 0.0f || d2 != 0.0f) {
                    float p1 = d1 * xDiff;
                    float p2 = d2 * xDiff;
                    float minLerp1 = Math.min(min1, min2);
                    float maxLerp1 = Math.max(max1, max2);
                    float minA = (p1 - max2) + min1;
                    float maxA = (p1 - min2) + max1;
                    float minB = ((-p2) + min2) - max1;
                    float maxB = ((-p2) + max2) - min1;
                    float minLerp2 = Math.min(minA, minB);
                    float maxLerp2 = Math.max(maxA, maxB);
                    minValue = Math.min(minValue, minLerp1 + (0.25f * minLerp2));
                    maxValue = Math.max(maxValue, maxLerp1 + (0.25f * maxLerp2));
                }
            }
            return Interval.of(minValue, maxValue);
        }

        private static float linearExtend(final float input, final float[] locations, final float value, final float[] derivatives, final int index) {
            float derivative = derivatives[index];
            if (derivative == 0.0f) {
                return value;
            }
            return value + (derivative * (input - locations[index]));
        }

        private static <I> void validateSizes(final float[] locations, final List<CubicSpline<I>> values, final float[] derivatives) {
            if (locations.length != values.size() || locations.length != derivatives.length) {
                throw new IllegalArgumentException("All lengths must be equal, got: " + locations.length + " " + values.size() + " " + derivatives.length);
            }
            if (locations.length == 0) {
                throw new IllegalArgumentException("Cannot create a multipoint spline with no points");
            }
        }

        public static <C, I extends BoundedFloatFunction<C>> float sample(final Multipoint<I> sampler, final C c) {
            return sample(((Multipoint) sampler).coordinate, ((Multipoint) sampler).derivatives, ((Multipoint) sampler).locations, ((Multipoint) sampler).values, c);
        }

        private static <C, I extends BoundedFloatFunction<C>> float sample(final I coordinate, final float[] derivatives, final float[] locations, final List<CubicSpline<I>> values, final C c) {
            float input = coordinate.apply(c);
            if (Float.isNaN(input)) {
                return Float.NaN;
            }
            int lastIndex = locations.length - 1;
            if (input <= locations[0]) {
                return linearExtend(input, locations, CubicSpline.sample((CubicSpline) values.getFirst(), c), derivatives, 0);
            }
            if (input >= locations[lastIndex]) {
                return linearExtend(input, locations, CubicSpline.sample(values.get(lastIndex), c), derivatives, lastIndex);
            }
            int i2 = 1;
            while (i2 < locations.length - 1 && input >= locations[i2]) {
                i2++;
            }
            int i1 = i2 - 1;
            float x1 = locations[i1];
            float x2 = locations[i2];
            float y1 = CubicSpline.sample(values.get(i1), c);
            float y2 = CubicSpline.sample(values.get(i2), c);
            float dx = x2 - x1;
            float dy = y2 - y1;
            float t = (input - x1) / dx;
            float a = (derivatives[i1] * dx) - dy;
            float b = ((-derivatives[i2]) * dx) + dy;
            return Mth.lerp(t, y1, y2) + (t * (1.0f - t) * Mth.lerp(t, a, b));
        }

        @Override // net.minecraft.util.CubicSpline
        @VisibleForTesting
        public String parityString() {
            return "Spline{coordinate=" + String.valueOf(this.coordinate) + ", locations=" + toString(this.locations) + ", derivatives=" + toString(this.derivatives) + ", values=" + ((String) this.values.stream().map((v0) -> {
                return v0.parityString();
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT, "[", "]"))) + "}";
        }

        private static String toString(final float[] arr) {
            return "[" + ((String) IntStream.range(0, arr.length).mapToDouble(i -> {
                return arr[i];
            }).mapToObj(f -> {
                return String.format(Locale.ROOT, "%.3f", Double.valueOf(f));
            }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT))) + "]";
        }

        @Override // net.minecraft.util.CubicSpline
        public void forEachCoordinate(final Consumer<I> consumer) {
            consumer.accept(this.coordinate);
            for (CubicSpline<I> spline : this.values) {
                spline.forEachCoordinate(consumer);
            }
        }

        @Override // net.minecraft.util.CubicSpline
        public <R extends BoundedFloatFunction<?>> Multipoint<R> mapCoordinates(final Function<I, R> mapper) {
            return new Multipoint<>(mapper.apply(this.coordinate), this.locations, this.values.stream().map(v -> {
                return v.mapCoordinates(mapper);
            }).toList(), this.derivatives);
        }

        public boolean equals(final Object obj) {
            if (obj instanceof Multipoint) {
                Multipoint<?> multipoint = (Multipoint) obj;
                return Objects.equals(this.coordinate, multipoint.coordinate) && Arrays.equals(this.locations, multipoint.locations) && Arrays.equals(this.derivatives, multipoint.derivatives) && Objects.equals(this.values, multipoint.values);
            }
            return false;
        }

        public int hashCode() {
            return Objects.hash(this.coordinate, Integer.valueOf(Arrays.hashCode(this.locations)), this.values, Integer.valueOf(Arrays.hashCode(this.derivatives)));
        }

        public static <I extends BoundedFloatFunction<?>> Codec<Multipoint<I>> codec(final Codec<I> coordinateCodec, final Codec<CubicSpline<I>> subSplineCodec) {
            return RecordCodecBuilder.create(i -> {
                return i.group(coordinateCodec.fieldOf("coordinate").forGetter((v0) -> {
                    return v0.coordinate();
                }), ExtraCodecs.nonEmptyList(Point.codec(subSplineCodec).listOf()).fieldOf("points").forGetter((v0) -> {
                    return v0.packToPoints();
                })).apply(i, Multipoint::createFromPoints);
            });
        }

        private List<Point<I>> packToPoints() {
            int pointCount = this.locations.length;
            List<Point<I>> list = new ArrayList<>(pointCount);
            for (int p = 0; p < pointCount; p++) {
                list.add(new Point<>(this.locations[p], this.values.get(p), this.derivatives[p]));
            }
            return list;
        }

        private static <I extends BoundedFloatFunction<?>> Multipoint<I> createFromPoints(final I coordinate, final List<Point<I>> points) {
            int pointCount = points.size();
            float[] locations = new float[pointCount];
            ImmutableList.Builder<CubicSpline<I>> values = ImmutableList.builderWithExpectedSize(pointCount);
            float[] derivatives = new float[pointCount];
            for (int p = 0; p < pointCount; p++) {
                Point<I> point = points.get(p);
                locations[p] = point.location();
                values.add(point.value());
                derivatives[p] = point.derivative();
            }
            return new Multipoint<>(coordinate, locations, values.build(), derivatives);
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/util/CubicSpline$Multipoint$Point.class */
        public static final class Point<I extends BoundedFloatFunction<?>> extends Record {
            private final float location;
            private final CubicSpline<I> value;
            private final float derivative;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Multipoint.Point.toString():java.lang.String
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = 0
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Multipoint.Point.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Multipoint.Point.hashCode():int
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = 0
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Multipoint.Point.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
                	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
                	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
                */
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Multipoint.Point.equals(java.lang.Object):boolean
                jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
                	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
                	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
                	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
                	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
                	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
                	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
                	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
                	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
                	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
                	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = 0
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Multipoint.Point.equals(java.lang.Object):boolean");
            }

            private Point(float location, CubicSpline<I> value, float derivative) {
                this.location = location;
                this.value = value;
                this.derivative = derivative;
            }

            public float location() {
                return this.location;
            }

            public CubicSpline<I> value() {
                return this.value;
            }

            public float derivative() {
                return this.derivative;
            }

            public static <I extends BoundedFloatFunction<?>> Codec<Point<I>> codec(final Codec<CubicSpline<I>> subSplineCodec) {
                return RecordCodecBuilder.create(i -> {
                    return i.group(Codec.FLOAT.fieldOf("location").forGetter((v0) -> {
                        return v0.location();
                    }), subSplineCodec.fieldOf("value").forGetter((v0) -> {
                        return v0.value();
                    }), Codec.FLOAT.fieldOf("derivative").forGetter((v0) -> {
                        return v0.derivative();
                    })).apply(i, (v1, v2, v3) -> {
                        return new Point(v1, v2, v3);
                    });
                });
            }
        }
    }

    @VisibleForDebug
    /* loaded from: client (1).jar:net/minecraft/util/CubicSpline$Constant.class */
    public static final class Constant<I> extends Record implements CubicSpline<I> {
        private final float value;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Constant.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Constant.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Constant.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Constant.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.CubicSpline.Constant.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = 0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.Constant.equals(java.lang.Object):boolean");
        }

        public float value() {
            return this.value;
        }

        public Constant(float value) {
            this.value = value;
        }

        @Override // net.minecraft.util.CubicSpline
        public String parityString() {
            return String.format(Locale.ROOT, "k=%.3f", Float.valueOf(this.value));
        }

        @Override // net.minecraft.util.CubicSpline
        public Interval range() {
            return Interval.ofExact(this.value);
        }

        @Override // net.minecraft.util.CubicSpline
        public void forEachCoordinate(final Consumer<I> consumer) {
        }

        @Override // net.minecraft.util.CubicSpline
        public <R extends BoundedFloatFunction<?>> CubicSpline<R> mapCoordinates(final Function<I, R> mapper) {
            return this;
        }
    }

    static <I extends BoundedFloatFunction<?>> Codec<CubicSpline<I>> codec(final Codec<I> coordinateCodec) {
        return Codec.recursive("CubicSpline", subSplineCodec -> {
            return Codec.either(Codec.FLOAT, Multipoint.codec(coordinateCodec, subSplineCodec)).xmap(e -> {
                return (CubicSpline) e.map((v1) -> {
                    return new Constant(v1);
                }, m -> {
                    return m;
                });
            }, 
            /*  JADX ERROR: Method code generation error
                jadx.core.utils.exceptions.CodegenException: Error generate insn: 0x001a: RETURN  
                  (wrap: com.mojang.serialization.Codec : 0x0015: INVOKE  (r0v2 com.mojang.serialization.Codec A[REMOVE]) = 
                  (wrap: com.mojang.serialization.Codec : 0x0008: INVOKE  (r0v1 com.mojang.serialization.Codec A[REMOVE]) = 
                  (wrap: com.mojang.serialization.codecs.PrimitiveCodec : 0x0000: SGET  (r0v0 com.mojang.serialization.codecs.PrimitiveCodec A[REMOVE]) =  com.mojang.serialization.Codec.FLOAT com.mojang.serialization.codecs.PrimitiveCodec)
                  (wrap: com.mojang.serialization.Codec : 0x0005: INVOKE  (r1v1 com.mojang.serialization.Codec A[REMOVE]) = 
                  (r4v0 'coordinateCodec' com.mojang.serialization.Codec A[D('coordinateCodec' com.mojang.serialization.Codec)])
                  (r5v0 'subSplineCodec' com.mojang.serialization.Codec A[D('subSplineCodec' com.mojang.serialization.Codec)])
                 type: STATIC call: net.minecraft.util.CubicSpline.Multipoint.codec(com.mojang.serialization.Codec, com.mojang.serialization.Codec):com.mojang.serialization.Codec)
                 type: STATIC call: com.mojang.serialization.Codec.either(com.mojang.serialization.Codec, com.mojang.serialization.Codec):com.mojang.serialization.Codec)
                  (wrap: java.util.function.Function : 0x000b: INVOKE_CUSTOM (r1v2 java.util.function.Function A[REMOVE]) = 
                 handle type: INVOKE_STATIC
                 lambda: java.util.function.Function.apply(java.lang.Object):java.lang.Object
                 call insn: ?: INVOKE  (v0 com.mojang.datafixers.util.Either) type: STATIC call: net.minecraft.util.CubicSpline.lambda$codec$1(com.mojang.datafixers.util.Either):net.minecraft.util.CubicSpline)
                  (wrap: java.util.function.Function : 0x0010: INVOKE_CUSTOM (r2v1 java.util.function.Function A[REMOVE]) = 
                 handle type: INVOKE_STATIC
                 lambda: java.util.function.Function.apply(java.lang.Object):java.lang.Object
                 call insn: ?: INVOKE  (v0 net.minecraft.util.CubicSpline) type: STATIC call: net.minecraft.util.CubicSpline.lambda$codec$3(net.minecraft.util.CubicSpline):com.mojang.datafixers.util.Either)
                 type: INTERFACE call: com.mojang.serialization.Codec.xmap(java.util.function.Function, java.util.function.Function):com.mojang.serialization.Codec)
                 in method: net.minecraft.util.CubicSpline.lambda$codec$0(com.mojang.serialization.Codec, com.mojang.serialization.Codec):com.mojang.serialization.Codec, file: client (1).jar:net/minecraft/util/CubicSpline.class
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:309)
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:272)
                	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:91)
                	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
                	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:296)
                	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:275)
                	at jadx.core.codegen.InsnGen.makeInlinedLambdaMethod(InsnGen.java:1025)
                	at jadx.core.codegen.InsnGen.makeInvokeLambda(InsnGen.java:924)
                	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:815)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
                	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
                	at jadx.core.codegen.InsnGen.generateMethodArguments(InsnGen.java:1097)
                	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:872)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
                	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:367)
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:302)
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:272)
                	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:91)
                	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
                	at jadx.core.dex.regions.Region.generate(Region.java:35)
                	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
                	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:296)
                	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:275)
                	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:377)
                	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:306)
                	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$2(ClassGen.java:272)
                	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(Unknown Source)
                	at java.base/java.util.ArrayList.forEach(Unknown Source)
                	at java.base/java.util.stream.SortedOps$RefSortingSink.end(Unknown Source)
                	at java.base/java.util.stream.Sink$ChainedReference.end(Unknown Source)
                Caused by: java.lang.NullPointerException
                	at jadx.core.codegen.InsnGen.makeInlinedLambdaMethod(InsnGen.java:1010)
                	at jadx.core.codegen.InsnGen.makeInvokeLambda(InsnGen.java:924)
                	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:815)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
                	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
                	at jadx.core.codegen.InsnGen.generateMethodArguments(InsnGen.java:1097)
                	at jadx.core.codegen.InsnGen.makeInvoke(InsnGen.java:872)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:421)
                	at jadx.core.codegen.InsnGen.addWrappedArg(InsnGen.java:144)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:120)
                	at jadx.core.codegen.InsnGen.addArg(InsnGen.java:107)
                	at jadx.core.codegen.InsnGen.makeInsnBody(InsnGen.java:367)
                	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:302)
                	... 38 more
                */
            /*
                com.mojang.serialization.codecs.PrimitiveCodec r0 = com.mojang.serialization.Codec.FLOAT
                r1 = r4
                r2 = r5
                com.mojang.serialization.Codec r1 = net.minecraft.util.CubicSpline.Multipoint.codec(r1, r2)
                com.mojang.serialization.Codec r0 = com.mojang.serialization.Codec.either(r0, r1)
                com.mojang.serialization.Codec r1 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                    return lambda$codec$1(v0);
                }
                com.mojang.serialization.Codec r2 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                    return lambda$codec$3(v0);
                }
                com.mojang.serialization.Codec r0 = r0.xmap(r1, r2)
                return r0
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.CubicSpline.lambda$codec$0(com.mojang.serialization.Codec, com.mojang.serialization.Codec):com.mojang.serialization.Codec");
        });
    }

    static <I> CubicSpline<I> constant(final float value) {
        return new Constant(value);
    }

    /* JADX WARN: Incorrect types in method signature: <I::Lnet/minecraft/util/BoundedFloatFunction<*>;>(TI;)Lnet/minecraft/util/CubicSpline$Builder<TI;>; */
    static Builder builder(final BoundedFloatFunction coordinate) {
        return new Builder(coordinate);
    }

    /* JADX WARN: Incorrect types in method signature: <I::Lnet/minecraft/util/BoundedFloatFunction<*>;>(TI;Lit/unimi/dsi/fastutil/floats/Float2FloatFunction;)Lnet/minecraft/util/CubicSpline$Builder<TI;>; */
    static Builder builder(final BoundedFloatFunction coordinate, final Float2FloatFunction valueTransformer) {
        return new Builder(coordinate, valueTransformer);
    }

    /* loaded from: client (1).jar:net/minecraft/util/CubicSpline$Builder.class */
    public static final class Builder<I extends BoundedFloatFunction<?>> {
        private final I coordinate;
        private final Float2FloatFunction valueTransformer;
        private final FloatList locations;
        private final List<CubicSpline<I>> values;
        private final FloatList derivatives;

        private Builder(final I coordinate) {
            this(coordinate, Float2FloatFunction.identity());
        }

        private Builder(final I coordinate, final Float2FloatFunction valueTransformer) {
            this.locations = new FloatArrayList();
            this.values = new ArrayList();
            this.derivatives = new FloatArrayList();
            this.coordinate = coordinate;
            this.valueTransformer = valueTransformer;
        }

        public Builder<I> addPoint(final float location, final float value) {
            return addPoint(location, new Constant(((Float) this.valueTransformer.apply(Float.valueOf(value))).floatValue()), 0.0f);
        }

        public Builder<I> addPoint(final float location, final float value, final float derivative) {
            return addPoint(location, new Constant(((Float) this.valueTransformer.apply(Float.valueOf(value))).floatValue()), derivative);
        }

        public Builder<I> addPoint(final float location, final CubicSpline<I> sampler) {
            return addPoint(location, sampler, 0.0f);
        }

        private Builder<I> addPoint(final float location, final CubicSpline<I> sampler, final float derivative) {
            if (!this.locations.isEmpty() && location <= this.locations.getFloat(this.locations.size() - 1)) {
                throw new IllegalArgumentException("Please register points in ascending order");
            }
            this.locations.add(location);
            this.values.add(sampler);
            this.derivatives.add(derivative);
            return this;
        }

        public CubicSpline<I> build() {
            if (this.locations.isEmpty()) {
                throw new IllegalStateException("No elements added");
            }
            return new Multipoint(this.coordinate, this.locations.toFloatArray(), List.copyOf(this.values), this.derivatives.toFloatArray());
        }
    }
}
