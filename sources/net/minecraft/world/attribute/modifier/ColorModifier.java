package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.LerpFunction;
import net.minecraft.world.entity.Display;
import org.joml.Vector3fc;
import org.joml.Vector4fc;

/* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/ColorModifier.class */
public interface ColorModifier<Subject, Argument> extends AttributeModifier<Subject, Argument> {
    public static final ArgbModifier<Vector3fc> ALPHA_BLEND_RGB = ARGB::alphaBlend;
    public static final ArgbModifier<Vector4fc> ALPHA_BLEND_ARGB = ARGB::alphaBlend;
    public static final RgbModifier<Vector3fc> ADD_RGB = ARGB::addRgb;
    public static final RgbModifier<Vector3fc> SUBTRACT_RGB = ARGB::subtractRgb;
    public static final RgbModifier<Vector3fc> MULTIPLY_RGB = ARGB::multiply;
    public static final RgbModifier<Vector4fc> ADD_ARGB = ARGB::addRgb;
    public static final RgbModifier<Vector4fc> SUBTRACT_ARGB = ARGB::subtractRgb;
    public static final ArgbModifier<Vector4fc> MULTIPLY_ARGB = ARGB::multiply;
    public static final ColorModifier<Vector3fc, BlendToGray> BLEND_TO_GRAY_RGB = new ColorModifier<Vector3fc, BlendToGray>() { // from class: net.minecraft.world.attribute.modifier.ColorModifier.1
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Vector3fc apply(final Vector3fc subject, final BlendToGray argument) {
            Vector3fc multipliedGreyscale = ARGB.scaleRGB(ARGB.greyscale(subject), argument.brightness);
            return ARGB.srgbLerp(argument.factor, subject, multipliedGreyscale);
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Codec<BlendToGray> argumentCodec(final EnvironmentAttribute<Vector3fc> type) {
            return BlendToGray.CODEC;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public LerpFunction<BlendToGray> argumentKeyframeLerp(final EnvironmentAttribute<Vector3fc> type) {
            return BlendToGray::lerp;
        }
    };
    public static final ColorModifier<Vector4fc, BlendToGray> BLEND_TO_GRAY_ARGB = new ColorModifier<Vector4fc, BlendToGray>() { // from class: net.minecraft.world.attribute.modifier.ColorModifier.2
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Vector4fc apply(final Vector4fc subject, final BlendToGray argument) {
            Vector4fc multipliedGreyscale = ARGB.scaleRGB(ARGB.greyscale(subject), argument.brightness);
            return ARGB.srgbLerp(argument.factor, subject, multipliedGreyscale);
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Codec<BlendToGray> argumentCodec(final EnvironmentAttribute<Vector4fc> type) {
            return BlendToGray.CODEC;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public LerpFunction<BlendToGray> argumentKeyframeLerp(final EnvironmentAttribute<Vector4fc> type) {
            return BlendToGray::lerp;
        }
    };

    /* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/ColorModifier$RgbModifier.class */
    public interface RgbModifier<Subject> extends ColorModifier<Subject, Vector3fc> {
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default Codec<Vector3fc> argumentCodec(final EnvironmentAttribute<Subject> type) {
            return ExtraCodecs.STRING_RGB_VEC3_COLOR;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default LerpFunction<Vector3fc> argumentKeyframeLerp(final EnvironmentAttribute<Subject> type) {
            return LerpFunction.ofColorVec3();
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/ColorModifier$ArgbModifier.class */
    public interface ArgbModifier<Subject> extends ColorModifier<Subject, Vector4fc> {
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default Codec<Vector4fc> argumentCodec(final EnvironmentAttribute<Subject> type) {
            return ExtraCodecs.STRING_ARGB_VEC4_COLOR;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default LerpFunction<Vector4fc> argumentKeyframeLerp(final EnvironmentAttribute<Subject> type) {
            return LerpFunction.ofColorVec4();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/ColorModifier$BlendToGray.class */
    public static final class BlendToGray extends Record {
        private final float brightness;
        private final float factor;
        public static final Codec<BlendToGray> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.floatRange(0.0f, 1.0f).fieldOf(Display.TAG_BRIGHTNESS).forGetter((v0) -> {
                return v0.brightness();
            }), Codec.floatRange(0.0f, 1.0f).fieldOf("factor").forGetter((v0) -> {
                return v0.factor();
            })).apply(i, (v1, v2) -> {
                return new BlendToGray(v1, v2);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.attribute.modifier.ColorModifier.BlendToGray.equals(java.lang.Object):boolean");
        }

        public BlendToGray(float brightness, float factor) {
            this.brightness = brightness;
            this.factor = factor;
        }

        public float brightness() {
            return this.brightness;
        }

        public float factor() {
            return this.factor;
        }

        public static BlendToGray lerp(final float alpha, final BlendToGray from, final BlendToGray to) {
            return new BlendToGray(Mth.lerp(alpha, from.brightness, to.brightness), Mth.lerp(alpha, from.factor, to.factor));
        }
    }
}
