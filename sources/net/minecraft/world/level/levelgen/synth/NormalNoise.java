package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.synth.NoiseStack;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NormalNoise.class */
public final class NormalNoise {
    private static final double SAMPLE_COUNT = 2.0d;
    private static final double INPUT_FACTOR = 1.0181268882175227d;
    @VisibleForTesting
    public static final double TARGET_DEVIATION = 0.3333333333333333d;
    private static final int MAX_OCTAVE_COUNT = 32;
    private static final double MAX_AMPLITUDE = 1000000.0d;
    private static final double PERSISTENCE = 0.5d;
    private static final double LACUNARITY = 2.0d;
    public static final Codec<NormalNoise> DIRECT_CODEC = Parameters.CODEC.xmap(NormalNoise::new, n -> {
        return n.parameters;
    });
    public static final Codec<Holder<NormalNoise>> CODEC = RegistryCodecs.holder(Registries.NOISE, DIRECT_CODEC);
    private final Parameters parameters;
    private final List<OctaveInfo> octaves;
    private final double normalizationFactor;
    private final Interval range;

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NormalNoise$Normalization.class */
    public enum Normalization {
        DISABLED,
        ENABLED,
        LEGACY;
        
        public static final Codec<Normalization> CODEC = Codec.either(Codec.BOOL, Codec.STRING.validate(string -> {
            return string.equals("legacy") ? DataResult.success(string) : DataResult.error(() -> {
                return "Invalid normalization type: " + string;
            });
        })).xmap(either -> {
            return (Normalization) either.map(enabled -> {
                return enabled.booleanValue() ? ENABLED : DISABLED;
            }, str -> {
                return LEGACY;
            });
        }, normalization -> {
            switch (normalization.ordinal()) {
                case 0:
                    return Either.left(false);
                case 1:
                    return Either.left(true);
                case 2:
                    return Either.right("legacy");
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        });
    }

    private NormalNoise(final Parameters parameters) {
        this.parameters = parameters;
        this.octaves = buildOctaves(parameters.baseOctave, parameters.baseAmplitude, parameters.octaveCount, parameters.normalize != Normalization.DISABLED, parameters.amplitudeModifiers);
        double targetAmplitude = this.octaves.stream().mapToDouble((v0) -> {
            return v0.absAmplitude();
        }).sum();
        double normalizationFactor = computeNormalizationFactor(targetAmplitude, this.octaves);
        if (parameters.normalize == Normalization.LEGACY && normalizationFactor != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            double parityNormalizationFactor = computeParityNormalizationFactor(parameters.baseAmplitude, parameters.octaveCount, parameters.amplitudeModifiers);
            targetAmplitude *= parityNormalizationFactor / normalizationFactor;
            normalizationFactor = parityNormalizationFactor;
        }
        this.normalizationFactor = normalizationFactor;
        this.range = Interval.ofSymmetric((float) (targetAmplitude * 0.3333333333333333d * 6.0d));
    }

    private static List<OctaveInfo> buildOctaves(final int baseOctave, final double baseAmplitude, final int octaveCount, final boolean normalize, final DoubleList amplitudeModifiers) {
        double frequency = Math.pow(2.0d, baseOctave);
        double amplitude = baseAmplitude;
        if (normalize) {
            amplitude *= Math.pow(0.5d, -(octaveCount - 1)) / (Math.pow(0.5d, -octaveCount) - 1.0d);
        }
        ImmutableList.Builder<OctaveInfo> octaves = ImmutableList.builderWithExpectedSize(octaveCount);
        for (int i = 0; i < octaveCount; i++) {
            double amplitudeModifier = getAmplitudeModifier(amplitudeModifiers, i);
            if (amplitudeModifier != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double modifiedAmplitude = amplitude * amplitudeModifier;
                octaves.add(new OctaveInfo(baseOctave + i, frequency, modifiedAmplitude));
            }
            frequency *= 2.0d;
            amplitude *= 0.5d;
        }
        return octaves.build();
    }

    private static double getAmplitudeModifier(final DoubleList amplitudeModifiers, final int index) {
        if (amplitudeModifiers.isEmpty()) {
            return 1.0d;
        }
        return amplitudeModifiers.getDouble(index);
    }

    private static double computeNormalizationFactor(final double targetAmplitude, final List<OctaveInfo> octaves) {
        double inputDeviation = estimateDeviation(octaves);
        if (inputDeviation == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        double inputSumDeviation = inputDeviation * Math.sqrt(2.0d);
        double targetDeviation = targetAmplitude * 0.3333333333333333d;
        return targetDeviation / inputSumDeviation;
    }

    private static double estimateDeviation(final List<OctaveInfo> octaves) {
        double variance = 0.0d;
        for (OctaveInfo octave : octaves) {
            double layerDeviation = 0.2702247831245211d * octave.absAmplitude();
            variance += Mth.square(layerDeviation);
        }
        return Math.sqrt(variance);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static NormalNoise createParity(final int firstOctave, final DoubleList amplitudes) {
        if (amplitudes.isEmpty()) {
            throw new IllegalArgumentException("Need at least 1 amplitude");
        }
        Builder parameters = builder();
        parameters.setBaseOctave(firstOctave);
        parameters.setOctaveCount(amplitudes.size());
        parameters.setBaseAmplitude(computeParityBaseAmplitude(parameters.baseOctave, amplitudes));
        for (int i = 0; i < amplitudes.size(); i++) {
            double modifier = amplitudes.getDouble(i);
            if (modifier != 1.0d) {
                parameters.setAmplitudeModifier(i, modifier);
            }
        }
        return parameters.build();
    }

    public static NormalNoise createParity(final int firstOctave, final double... amplitudes) {
        return createParity(firstOctave, DoubleList.of(amplitudes));
    }

    private static double computeParityBaseAmplitude(final int baseOctave, final DoubleList amplitudes) {
        List<OctaveInfo> octaves = buildOctaves(baseOctave, 1.0d, amplitudes.size(), true, amplitudes);
        double targetAmplitude = octaves.stream().mapToDouble((v0) -> {
            return v0.absAmplitude();
        }).sum();
        double newNormalizationFactor = computeNormalizationFactor(targetAmplitude, octaves);
        if (newNormalizationFactor == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return 1.0d;
        }
        double oldNormalizationFactor = computeParityNormalizationFactor(1.0d, amplitudes.size(), amplitudes);
        return oldNormalizationFactor / newNormalizationFactor;
    }

    private static double computeParityNormalizationFactor(final double baseAmplitude, final int octaveCount, final DoubleList amplitudeModifiers) {
        int minOctave = Integer.MAX_VALUE;
        int maxOctave = Integer.MIN_VALUE;
        for (int i = 0; i < octaveCount; i++) {
            double modifier = getAmplitudeModifier(amplitudeModifiers, i);
            if (modifier != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                minOctave = Math.min(minOctave, i);
                maxOctave = Math.max(maxOctave, i);
            }
        }
        return ((baseAmplitude * 0.5d) * 0.3333333333333333d) / parityExpectedDeviation(maxOctave - minOctave);
    }

    private static double parityExpectedDeviation(final int octaveSpan) {
        return 0.1d * (1.0d + (1.0d / (octaveSpan + 1)));
    }

    public Noise create(final RandomSource random) {
        PositionalRandomFactory firstRandom = random.forkPositional();
        PositionalRandomFactory secondRandom = random.forkPositional();
        NoiseStack.Builder stack = NoiseStack.builder();
        for (OctaveInfo octave : this.octaves) {
            String octaveSeed = octave.seed();
            Noise firstNoise = new PerlinNoise(firstRandom.fromHashOf(octaveSeed));
            Noise secondNoise = new PerlinNoise(secondRandom.fromHashOf(octaveSeed));
            float valueFactor = (float) (this.normalizationFactor * octave.amplitude);
            stack.add(firstNoise, octave.frequency, valueFactor);
            stack.add(secondNoise, octave.frequency * INPUT_FACTOR, valueFactor);
        }
        return stack.build();
    }

    @Deprecated
    public Noise createForLegacyNetherBiome(final RandomSource random) {
        DoubleList amplitudes = this.parameters.amplitudeModifiers();
        if (amplitudes.isEmpty()) {
            amplitudes = new DoubleArrayList(Collections.nCopies(this.parameters.octaveCount(), Double.valueOf(1.0d)));
        }
        NoiseStack first = LegacyFbmInitializer.createForLegacyNetherBiome(random, this.parameters.baseOctave(), amplitudes);
        NoiseStack second = LegacyFbmInitializer.createForLegacyNetherBiome(random, this.parameters.baseOctave(), amplitudes);
        float valueFactor = (float) (this.normalizationFactor * this.parameters.baseAmplitude());
        return NoiseStack.builder().addStack(first, 1.0d, valueFactor).addStack(second, INPUT_FACTOR, valueFactor).build();
    }

    public Interval range() {
        return this.range;
    }

    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof NormalNoise) {
            NormalNoise noise = (NormalNoise) obj;
            if (this.parameters.equals(noise.parameters)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.parameters.hashCode();
    }

    public String toString() {
        return "NormalNoise[parameters=" + String.valueOf(this.parameters) + "]";
    }

    @VisibleForTesting
    public void parityConfigString(final StringBuilder sb, final RandomSource random) {
        sb.append("NormalNoise {");
        sb.append("first: ");
        perlinParityConfigString(sb, random);
        sb.append(", second: ");
        perlinParityConfigString(sb, random);
        sb.append("}");
    }

    @VisibleForTesting
    private void perlinParityConfigString(final StringBuilder sb, final RandomSource random) {
        sb.append("PerlinNoise{");
        List<String> amplitudeStrings = IntStream.range(0, this.parameters.octaveCount).mapToDouble(i -> {
            return getAmplitudeModifier(this.parameters.amplitudeModifiers, i);
        }).mapToObj(d -> {
            return String.format(Locale.ROOT, "%.2f", Double.valueOf(d));
        }).toList();
        sb.append("first octave: ").append(this.parameters.baseOctave).append(", amplitudes: ").append(amplitudeStrings).append(", noise levels: [");
        PositionalRandomFactory positional = random.forkPositional();
        for (int i2 = 0; i2 < this.parameters.octaveCount; i2++) {
            sb.append(i2).append(": ");
            int octaveIndex = this.parameters.baseOctave + i2;
            Optional<OctaveInfo> octave = this.octaves.stream().filter(info -> {
                return info.octaveIndex == octaveIndex;
            }).findFirst();
            if (octave.isPresent()) {
                new PerlinNoise(positional.fromHashOf(octave.get().seed())).parityConfigString(sb);
            } else {
                sb.append("null");
            }
            sb.append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
        }
        sb.append("]");
        sb.append("}");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NormalNoise$OctaveInfo.class */
    public static final class OctaveInfo extends Record {
        private final int octaveIndex;
        private final double frequency;
        private final double amplitude;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.OctaveInfo.equals(java.lang.Object):boolean");
        }

        private OctaveInfo(int octaveIndex, double frequency, double amplitude) {
            this.octaveIndex = octaveIndex;
            this.frequency = frequency;
            this.amplitude = amplitude;
        }

        public int octaveIndex() {
            return this.octaveIndex;
        }

        public double frequency() {
            return this.frequency;
        }

        public double amplitude() {
            return this.amplitude;
        }

        public String seed() {
            return "octave_" + this.octaveIndex;
        }

        public double absAmplitude() {
            return Math.abs(this.amplitude);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NormalNoise$Builder.class */
    public static class Builder {
        private int baseOctave;
        private double baseAmplitude = 1.0d;
        private int octaveCount = 1;
        private Normalization normalize = Normalization.ENABLED;
        private DoubleList amplitudeModifiers = DoubleList.of();

        private Builder() {
        }

        public Builder setBaseAmplitude(final double baseAmplitude) {
            this.baseAmplitude = baseAmplitude;
            return this;
        }

        public Builder setBaseOctave(final int baseOctave) {
            this.baseOctave = baseOctave;
            return this;
        }

        public Builder setOctaveCount(final int octaveCount) {
            if (!this.amplitudeModifiers.isEmpty()) {
                throw new IllegalArgumentException("Cannot set octave count after setting amplitude modifier");
            }
            this.octaveCount = octaveCount;
            return this;
        }

        public Builder setNormalize(final boolean normalize) {
            this.normalize = normalize ? Normalization.ENABLED : Normalization.DISABLED;
            return this;
        }

        @Deprecated
        public Builder setLegacyNormalization() {
            this.normalize = Normalization.LEGACY;
            return this;
        }

        public Builder setAmplitudeModifier(final int index, final double value) {
            if (index < 0 || index >= this.octaveCount) {
                throw new IllegalArgumentException(index + " outside of octave range [0; " + this.octaveCount + ")");
            }
            if (this.amplitudeModifiers.isEmpty()) {
                this.amplitudeModifiers = new DoubleArrayList(this.octaveCount);
                for (int i = 0; i < this.octaveCount; i++) {
                    this.amplitudeModifiers.add(1.0d);
                }
            }
            this.amplitudeModifiers.set(index, value);
            return this;
        }

        public NormalNoise build() {
            Parameters parameters = new Parameters(this.baseAmplitude, this.baseOctave, this.octaveCount, this.normalize, this.amplitudeModifiers);
            return new NormalNoise(parameters);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/synth/NormalNoise$Parameters.class */
    public static final class Parameters extends Record {
        private final double baseAmplitude;
        private final int baseOctave;
        private final int octaveCount;
        private final Normalization normalize;
        private final DoubleList amplitudeModifiers;
        private static final Codec<DoubleList> AMPLITUDE_MODIFIERS_CODEC = Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (double) NormalNoise.MAX_AMPLITUDE).listOf(0, 32).xmap((v1) -> {
            return new DoubleArrayList(v1);
        }, Function.identity());
        public static final Codec<Parameters> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.doubleRange(9.999999747378752E-6d, (double) NormalNoise.MAX_AMPLITUDE).optionalFieldOf("base_amplitude", Double.valueOf(1.0d)).forGetter((v0) -> {
                return v0.baseAmplitude();
            }), Codec.intRange(-32, 32).fieldOf("base_octave").forGetter((v0) -> {
                return v0.baseOctave();
            }), Codec.intRange(1, 32).optionalFieldOf("octave_count", 1).forGetter((v0) -> {
                return v0.octaveCount();
            }), Normalization.CODEC.optionalFieldOf("normalize", Normalization.ENABLED).forGetter((v0) -> {
                return v0.normalize();
            }), AMPLITUDE_MODIFIERS_CODEC.optionalFieldOf("amplitude_modifiers", DoubleList.of()).forGetter((v0) -> {
                return v0.amplitudeModifiers();
            })).apply(i, (v1, v2, v3, v4, v5) -> {
                return new Parameters(v1, v2, v3, v4, v5);
            });
        }).validate(Parameters::validate);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.synth.NormalNoise.Parameters.equals(java.lang.Object):boolean");
        }

        private Parameters(double baseAmplitude, int baseOctave, int octaveCount, Normalization normalize, DoubleList amplitudeModifiers) {
            this.baseAmplitude = baseAmplitude;
            this.baseOctave = baseOctave;
            this.octaveCount = octaveCount;
            this.normalize = normalize;
            this.amplitudeModifiers = amplitudeModifiers;
        }

        public double baseAmplitude() {
            return this.baseAmplitude;
        }

        public int baseOctave() {
            return this.baseOctave;
        }

        public int octaveCount() {
            return this.octaveCount;
        }

        public Normalization normalize() {
            return this.normalize;
        }

        public DoubleList amplitudeModifiers() {
            return this.amplitudeModifiers;
        }

        private static DataResult<Parameters> validate(final Parameters parameters) {
            if (!parameters.amplitudeModifiers().isEmpty() && parameters.amplitudeModifiers().size() != parameters.octaveCount()) {
                return DataResult.error(() -> {
                    return "amplitude_modifiers had size " + parameters.amplitudeModifiers().size() + ", but octave_count was " + parameters.octaveCount();
                });
            }
            return DataResult.success(parameters);
        }
    }
}
