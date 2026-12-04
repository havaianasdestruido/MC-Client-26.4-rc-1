package net.minecraft.client.renderer.pipeline.variant;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import java.util.List;
import net.minecraft.client.model.geom.PartNames;

/* loaded from: client (1).jar:net/minecraft/client/renderer/pipeline/variant/EntityRenderPipelineVariant.class */
public final class EntityRenderPipelineVariant extends Record implements RenderPipelineVariant {
    private final String name;
    private final ColorTargetState nonOitColorTargetState;
    private final DepthStencilState nonOitDepthStencilState;
    private final Lighting lighting;
    private final boolean supportsOit;
    private final boolean hasOverlay;
    private final boolean hasAlphaCutout;
    private final boolean hasBackFaceCulling;
    private final boolean hasGlint;
    private final boolean isEmissive;
    private final boolean applyTextureMatrix;
    private final boolean dissolve;
    private final boolean additive;
    private static final VariantValuesList<EntityRenderPipelineVariant> VALUES = new VariantValuesList<>();
    public static final EntityRenderPipelineVariant SOLID = VALUES.add(new EntityRenderPipelineVariant("solid", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.DEFAULT, false, true, false, true, false, false, false, false, false));
    public static final EntityRenderPipelineVariant SOLID_GLINT = VALUES.add(new EntityRenderPipelineVariant("solid_glint", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.DEFAULT, false, true, false, true, true, false, false, false, false));
    public static final EntityRenderPipelineVariant CUTOUT = VALUES.add(new EntityRenderPipelineVariant("cutout", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.PER_FACE, false, true, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant CUTOUT_CULL = VALUES.add(new EntityRenderPipelineVariant("cutout_cull", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.DEFAULT, false, true, true, true, false, false, false, false, false));
    public static final EntityRenderPipelineVariant CUTOUT_DISSOLVE = VALUES.add(new EntityRenderPipelineVariant("cutout_dissolve", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.PER_FACE, false, true, true, false, false, false, false, true, false));
    public static final EntityRenderPipelineVariant ARMOR_CUTOUT_NO_CULL = VALUES.add(new EntityRenderPipelineVariant("armor_cutout_no_cull", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.PER_FACE, false, false, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant ARMOR_CUTOUT_NO_CULL_GLINT = VALUES.add(new EntityRenderPipelineVariant("armor_cutout_no_cull_glint", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.PER_FACE, false, false, true, false, true, false, false, false, false));
    public static final EntityRenderPipelineVariant ARMOR_DECAL_CUTOUT_NO_CULL = VALUES.add(new EntityRenderPipelineVariant("armor_decal_cutout_no_cull", ColorTargetState.DEFAULT, new DepthStencilState(CompareOp.EQUAL, false), Lighting.PER_FACE, false, false, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant WOLF_ARMOR_CRACKS = VALUES.add(new EntityRenderPipelineVariant("wolf_armor_cracks", new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, Lighting.PER_FACE, false, false, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant END_CRYSTAL_BEAM = VALUES.add(new EntityRenderPipelineVariant("end_crystal_beam", ColorTargetState.DEFAULT, DepthStencilState.DEFAULT, Lighting.DEFAULT, false, false, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant BANNER_PATTERN = VALUES.add(new EntityRenderPipelineVariant("banner_pattern", new ColorTargetState(BlendFunction.TRANSLUCENT), new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), Lighting.DEFAULT, false, false, false, true, false, false, false, false, false));
    public static final EntityRenderPipelineVariant TRANSLUCENT = VALUES.add(new EntityRenderPipelineVariant("translucent", new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, Lighting.PER_FACE, true, true, true, false, false, false, false, false, false));
    public static final EntityRenderPipelineVariant TRANSLUCENT_CULL = VALUES.add(new EntityRenderPipelineVariant("translucent_cull", new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, Lighting.DEFAULT, true, true, true, true, false, false, false, false, false));
    public static final EntityRenderPipelineVariant TRANSLUCENT_EMISSIVE = VALUES.add(new EntityRenderPipelineVariant("translucent_emissive", new ColorTargetState(BlendFunction.TRANSLUCENT), new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), Lighting.PER_FACE, true, true, true, false, false, true, false, false, false));
    public static final EntityRenderPipelineVariant BREEZE_WIND = VALUES.add(new EntityRenderPipelineVariant("breeze_wind", new ColorTargetState(BlendFunction.TRANSLUCENT), DepthStencilState.DEFAULT, Lighting.NONE, true, false, true, false, false, false, true, false, false));
    public static final EntityRenderPipelineVariant EYES = VALUES.add(new EntityRenderPipelineVariant(PartNames.EYES, new ColorTargetState(BlendFunction.TRANSLUCENT), new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false), Lighting.NONE, true, false, true, true, false, true, false, false, false));
    public static final EntityRenderPipelineVariant ENERGY_SWIRL = VALUES.add(new EntityRenderPipelineVariant("energy_swirl", new ColorTargetState(BlendFunction.ADDITIVE), DepthStencilState.DEFAULT, Lighting.NONE, true, false, true, false, false, true, true, false, true));

    /* loaded from: client (1).jar:net/minecraft/client/renderer/pipeline/variant/EntityRenderPipelineVariant$Lighting.class */
    public enum Lighting {
        NONE,
        DEFAULT,
        PER_FACE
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.toString():java.lang.String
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
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.hashCode():int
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
    public final int hashCode() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.equals(java.lang.Object):boolean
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
    public final boolean equals(java.lang.Object r4) {
        /*
            r3 = this;
            r0 = r3
            r1 = r4
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant.equals(java.lang.Object):boolean");
    }

    public EntityRenderPipelineVariant(String name, ColorTargetState nonOitColorTargetState, DepthStencilState nonOitDepthStencilState, Lighting lighting, boolean supportsOit, boolean hasOverlay, boolean hasAlphaCutout, boolean hasBackFaceCulling, boolean hasGlint, boolean isEmissive, boolean applyTextureMatrix, boolean dissolve, boolean additive) {
        this.name = name;
        this.nonOitColorTargetState = nonOitColorTargetState;
        this.nonOitDepthStencilState = nonOitDepthStencilState;
        this.lighting = lighting;
        this.supportsOit = supportsOit;
        this.hasOverlay = hasOverlay;
        this.hasAlphaCutout = hasAlphaCutout;
        this.hasBackFaceCulling = hasBackFaceCulling;
        this.hasGlint = hasGlint;
        this.isEmissive = isEmissive;
        this.applyTextureMatrix = applyTextureMatrix;
        this.dissolve = dissolve;
        this.additive = additive;
    }

    @Override // net.minecraft.client.renderer.pipeline.variant.RenderPipelineVariant
    public String name() {
        return this.name;
    }

    public ColorTargetState nonOitColorTargetState() {
        return this.nonOitColorTargetState;
    }

    public DepthStencilState nonOitDepthStencilState() {
        return this.nonOitDepthStencilState;
    }

    public Lighting lighting() {
        return this.lighting;
    }

    @Override // net.minecraft.client.renderer.pipeline.variant.RenderPipelineVariant
    public boolean supportsOit() {
        return this.supportsOit;
    }

    public boolean hasOverlay() {
        return this.hasOverlay;
    }

    public boolean hasAlphaCutout() {
        return this.hasAlphaCutout;
    }

    public boolean hasBackFaceCulling() {
        return this.hasBackFaceCulling;
    }

    public boolean hasGlint() {
        return this.hasGlint;
    }

    public boolean isEmissive() {
        return this.isEmissive;
    }

    public boolean applyTextureMatrix() {
        return this.applyTextureMatrix;
    }

    public boolean dissolve() {
        return this.dissolve;
    }

    public boolean additive() {
        return this.additive;
    }

    public static List<EntityRenderPipelineVariant> values() {
        return VALUES.values();
    }
}
