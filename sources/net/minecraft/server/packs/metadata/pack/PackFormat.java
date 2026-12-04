package net.minecraft.server.packs.metadata.pack;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/metadata/pack/PackFormat.class */
public final class PackFormat extends Record implements Comparable<PackFormat> {
    private final int major;
    private final int minor;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<PackFormat> BOTTOM_CODEC = fullCodec(0);
    public static final Codec<PackFormat> TOP_CODEC = fullCodec(Integer.MAX_VALUE);

    /* loaded from: client (1).jar:net/minecraft/server/packs/metadata/pack/PackFormat$IntermediaryFormatHolder.class */
    public interface IntermediaryFormatHolder {
        IntermediaryFormat format();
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.packs.metadata.pack.PackFormat.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.packs.metadata.pack.PackFormat.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.packs.metadata.pack.PackFormat.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.packs.metadata.pack.PackFormat.equals(java.lang.Object):boolean");
    }

    public PackFormat(int major, int minor) {
        this.major = major;
        this.minor = minor;
    }

    public int major() {
        return this.major;
    }

    public int minor() {
        return this.minor;
    }

    private static Codec<PackFormat> fullCodec(final int defaultMinor) {
        return ExtraCodecs.compactListCodec(ExtraCodecs.NON_NEGATIVE_INT, ExtraCodecs.NON_NEGATIVE_INT.listOf(1, 256)).xmap(list -> {
            return list.size() > 1 ? of(((Integer) list.getFirst()).intValue(), ((Integer) list.get(1)).intValue()) : of(((Integer) list.getFirst()).intValue(), defaultMinor);
        }, pf -> {
            return pf.minor != defaultMinor ? List.of(Integer.valueOf(pf.major()), Integer.valueOf(pf.minor())) : List.of(Integer.valueOf(pf.major()));
        });
    }

    /* loaded from: client (1).jar:net/minecraft/server/packs/metadata/pack/PackFormat$IntermediaryFormat.class */
    public static final class IntermediaryFormat extends Record {
        private final Optional<PackFormat> min;
        private final Optional<PackFormat> max;
        private final Optional<Integer> format;
        private final Optional<InclusiveRange<Integer>> supported;
        private static final MapCodec<IntermediaryFormat> PACK_CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(PackFormat.BOTTOM_CODEC.optionalFieldOf("min_format").forGetter((v0) -> {
                return v0.min();
            }), PackFormat.TOP_CODEC.optionalFieldOf("max_format").forGetter((v0) -> {
                return v0.max();
            }), Codec.INT.optionalFieldOf("pack_format").forGetter((v0) -> {
                return v0.format();
            }), InclusiveRange.codec(Codec.INT).optionalFieldOf("supported_formats").forGetter((v0) -> {
                return v0.supported();
            })).apply(i, IntermediaryFormat::new);
        });
        public static final MapCodec<IntermediaryFormat> OVERLAY_CODEC = RecordCodecBuilder.mapCodec(i -> {
            return i.group(PackFormat.BOTTOM_CODEC.optionalFieldOf("min_format").forGetter((v0) -> {
                return v0.min();
            }), PackFormat.TOP_CODEC.optionalFieldOf("max_format").forGetter((v0) -> {
                return v0.max();
            }), InclusiveRange.codec(Codec.INT).optionalFieldOf("formats").forGetter((v0) -> {
                return v0.supported();
            })).apply(i, min, max, formats -> {
                return new IntermediaryFormat(min, max, min.map((v0) -> {
                    return v0.major();
                }), formats);
            });
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.packs.metadata.pack.PackFormat.IntermediaryFormat.equals(java.lang.Object):boolean");
        }

        public IntermediaryFormat(Optional<PackFormat> min, Optional<PackFormat> max, Optional<Integer> format, Optional<InclusiveRange<Integer>> supported) {
            this.min = min;
            this.max = max;
            this.format = format;
            this.supported = supported;
        }

        public Optional<PackFormat> min() {
            return this.min;
        }

        public Optional<PackFormat> max() {
            return this.max;
        }

        public Optional<Integer> format() {
            return this.format;
        }

        public Optional<InclusiveRange<Integer>> supported() {
            return this.supported;
        }

        public static IntermediaryFormat fromRange(final InclusiveRange<PackFormat> range, final int lastPreMinorVersion) {
            InclusiveRange<S> map = range.map((v0) -> {
                return v0.major();
            });
            return new IntermediaryFormat(Optional.of(range.minInclusive()), Optional.of(range.maxInclusive()), map.isValueInRange(Integer.valueOf(lastPreMinorVersion)) ? Optional.of((Integer) map.minInclusive()) : Optional.empty(), map.isValueInRange(Integer.valueOf(lastPreMinorVersion)) ? Optional.of(new InclusiveRange((Integer) map.minInclusive(), (Integer) map.maxInclusive())) : Optional.empty());
        }

        public int effectiveMinMajorVersion() {
            if (this.min.isPresent()) {
                if (this.supported.isPresent()) {
                    return Math.min(this.min.get().major(), this.supported.get().minInclusive().intValue());
                }
                return this.min.get().major();
            } else if (this.supported.isPresent()) {
                return this.supported.get().minInclusive().intValue();
            } else {
                return Integer.MAX_VALUE;
            }
        }

        public DataResult<InclusiveRange<PackFormat>> validate(final int lastPreMinorVersion, final boolean hasPackFormatField, final boolean requireOldField, final String context, final String oldFieldName) {
            if (this.min.isPresent() != this.max.isPresent()) {
                return DataResult.error(() -> {
                    return context + " missing field, must declare both min_format and max_format";
                });
            }
            if (requireOldField && this.supported.isEmpty()) {
                return DataResult.error(() -> {
                    return context + " missing required field " + oldFieldName + ", must be present in all overlays for any overlays to work across game versions";
                });
            }
            if (this.min.isPresent()) {
                return validateNewFormat(lastPreMinorVersion, hasPackFormatField, requireOldField, context, oldFieldName);
            }
            if (this.supported.isPresent()) {
                return validateOldFormat(lastPreMinorVersion, hasPackFormatField, context, oldFieldName);
            }
            if (hasPackFormatField && this.format.isPresent()) {
                int mainFormat = this.format.get().intValue();
                if (mainFormat > lastPreMinorVersion) {
                    return DataResult.error(() -> {
                        return context + " declares support for version newer than " + lastPreMinorVersion + ", but is missing mandatory fields min_format and max_format";
                    });
                }
                return DataResult.success(new InclusiveRange(PackFormat.of(mainFormat)));
            }
            return DataResult.error(() -> {
                return context + " could not be parsed, missing format version information";
            });
        }

        private DataResult<InclusiveRange<PackFormat>> validateNewFormat(final int lastPreMinorVersion, final boolean hasPackFormatField, final boolean requireOldField, final String context, final String oldFieldName) {
            String packFormatError;
            int majorMin = this.min.get().major();
            int majorMax = this.max.get().major();
            if (this.min.get().compareTo(this.max.get()) > 0) {
                return DataResult.error(() -> {
                    return context + " min_format (" + String.valueOf(this.min.get()) + ") is greater than max_format (" + String.valueOf(this.max.get()) + ")";
                });
            }
            if (majorMin > lastPreMinorVersion && !requireOldField) {
                if (this.supported.isPresent()) {
                    return DataResult.error(() -> {
                        return context + " key " + oldFieldName + " is deprecated starting from pack format " + (lastPreMinorVersion + 1) + ". Remove " + oldFieldName + " from your pack.mcmeta.";
                    });
                }
                if (hasPackFormatField && this.format.isPresent() && (packFormatError = validatePackFormatForRange(majorMin, majorMax)) != null) {
                    return DataResult.error(() -> {
                        return packFormatError;
                    });
                }
            } else if (this.supported.isPresent()) {
                InclusiveRange<Integer> oldSupportedVersions = this.supported.get();
                if (oldSupportedVersions.minInclusive().intValue() != majorMin) {
                    return DataResult.error(() -> {
                        return context + " version declaration mismatch between " + oldFieldName + " (from " + String.valueOf(oldSupportedVersions.minInclusive()) + ") and min_format (" + String.valueOf(this.min.get()) + ")";
                    });
                }
                if (oldSupportedVersions.maxInclusive().intValue() != majorMax && oldSupportedVersions.maxInclusive().intValue() != lastPreMinorVersion) {
                    return DataResult.error(() -> {
                        return context + " version declaration mismatch between " + oldFieldName + " (up to " + String.valueOf(oldSupportedVersions.maxInclusive()) + ") and max_format (" + String.valueOf(this.max.get()) + ")";
                    });
                }
                if (hasPackFormatField) {
                    if (this.format.isPresent()) {
                        String packFormatError2 = validatePackFormatForRange(majorMin, majorMax);
                        if (packFormatError2 != null) {
                            return DataResult.error(() -> {
                                return packFormatError2;
                            });
                        }
                    } else {
                        return DataResult.error(() -> {
                            return context + " declares support for formats up to " + lastPreMinorVersion + ", but game versions supporting formats 15 to " + lastPreMinorVersion + " require a pack_format field. Add \"pack_format\": " + majorMin + " or require a version greater or equal to " + (lastPreMinorVersion + 1) + ".0.";
                        });
                    }
                }
            } else {
                return DataResult.error(() -> {
                    return context + " declares support for format " + majorMin + ", but game versions supporting formats 15 to " + lastPreMinorVersion + " require a " + oldFieldName + " field. Add \"" + oldFieldName + "\": [" + majorMin + ", " + lastPreMinorVersion + "] or require a version greater or equal to " + (lastPreMinorVersion + 1) + ".0.";
                });
            }
            return DataResult.success(new InclusiveRange(this.min.get(), this.max.get()));
        }

        private DataResult<InclusiveRange<PackFormat>> validateOldFormat(final int lastPreMinorVersion, final boolean hasPackFormatField, final String context, final String oldFieldName) {
            InclusiveRange<Integer> oldSupportedVersions = this.supported.get();
            int min = oldSupportedVersions.minInclusive().intValue();
            int max = oldSupportedVersions.maxInclusive().intValue();
            if (max > lastPreMinorVersion) {
                return DataResult.error(() -> {
                    return context + " declares support for version newer than " + lastPreMinorVersion + ", but is missing mandatory fields min_format and max_format";
                });
            }
            if (hasPackFormatField) {
                if (this.format.isPresent()) {
                    String packFormatError = validatePackFormatForRange(min, max);
                    if (packFormatError != null) {
                        return DataResult.error(() -> {
                            return packFormatError;
                        });
                    }
                } else {
                    return DataResult.error(() -> {
                        return context + " declares support for formats up to " + lastPreMinorVersion + ", but game versions supporting formats 15 to " + lastPreMinorVersion + " require a pack_format field. Add \"pack_format\": " + min + " or require a version greater or equal to " + (lastPreMinorVersion + 1) + ".0.";
                    });
                }
            }
            return DataResult.success(new InclusiveRange(Integer.valueOf(min), Integer.valueOf(max)).map((v0) -> {
                return PackFormat.of(v0);
            }));
        }

        private String validatePackFormatForRange(final int min, final int max) {
            int mainFormat = this.format.get().intValue();
            if (mainFormat < min || mainFormat > max) {
                return "Pack declared support for versions " + min + " to " + max + " but declared main format is " + mainFormat;
            }
            if (mainFormat < 15) {
                return "Multi-version packs cannot support minimum version of less than 15, since this will leave versions in range unable to load pack.";
            }
            return null;
        }
    }

    public static <ResultType, HolderType extends IntermediaryFormatHolder> DataResult<List<ResultType>> validateHolderList(final List<HolderType> list, final int lastPreMinorVersion, final BiFunction<HolderType, InclusiveRange<PackFormat>, ResultType> constructor) {
        int minVersion = list.stream().map((v0) -> {
            return v0.format();
        }).mapToInt((v0) -> {
            return v0.effectiveMinMajorVersion();
        }).min().orElse(Integer.MAX_VALUE);
        List<ResultType> result = new ArrayList<>(list.size());
        for (HolderType entry : list) {
            IntermediaryFormat format = entry.format();
            if (format.min().isEmpty() && format.max().isEmpty() && format.supported().isEmpty()) {
                LOGGER.warn("Unknown or broken overlay entry {}", entry);
            } else {
                DataResult<InclusiveRange<PackFormat>> entryResult = format.validate(lastPreMinorVersion, false, minVersion <= lastPreMinorVersion, "Overlay \"" + String.valueOf(entry) + "\"", "formats");
                if (entryResult.isSuccess()) {
                    result.add(constructor.apply(entry, (InclusiveRange) entryResult.getOrThrow()));
                } else {
                    DataResult.Error error = (DataResult.Error) entryResult.error().get();
                    Objects.requireNonNull(error);
                    return DataResult.error(this::message);
                }
            }
        }
        return DataResult.success(List.copyOf(result));
    }

    @VisibleForTesting
    public static int lastPreMinorVersion(final PackType type) {
        switch (type) {
            case CLIENT_RESOURCES:
                return 64;
            case SERVER_DATA:
                return 81;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public static MapCodec<InclusiveRange<PackFormat>> packCodec(final PackType type) {
        int lastPreMinorVersion = lastPreMinorVersion(type);
        return IntermediaryFormat.PACK_CODEC.flatXmap(intermediaryFormat -> {
            return intermediaryFormat.validate(lastPreMinorVersion, true, false, "Pack", "supported_formats");
        }, range -> {
            return DataResult.success(IntermediaryFormat.fromRange(range, lastPreMinorVersion));
        });
    }

    public static PackFormat of(final int major, final int minor) {
        return new PackFormat(major, minor);
    }

    public static PackFormat of(final int major) {
        return new PackFormat(major, 0);
    }

    public InclusiveRange<PackFormat> minorRange() {
        return new InclusiveRange<>(this, of(this.major, Integer.MAX_VALUE));
    }

    @Override // java.lang.Comparable
    public int compareTo(final PackFormat other) {
        int majorDiff = Integer.compare(major(), other.major());
        if (majorDiff != 0) {
            return majorDiff;
        }
        return Integer.compare(minor(), other.minor());
    }

    public String toString() {
        return this.minor == Integer.MAX_VALUE ? String.format(Locale.ROOT, "%d.*", Integer.valueOf(major())) : String.format(Locale.ROOT, "%d.%d", Integer.valueOf(major()), Integer.valueOf(minor()));
    }
}
