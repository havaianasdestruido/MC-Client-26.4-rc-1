package net.minecraft.client.particle;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.function.Function;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/* loaded from: client (1).jar:net/minecraft/client/particle/SingleQuadParticle.class */
public abstract class SingleQuadParticle extends Particle {
    protected float quadSize;
    protected float rCol;
    protected float gCol;
    protected float bCol;
    protected float alpha;
    protected float roll;
    protected float oRoll;
    protected TextureAtlasSprite sprite;
    protected UvFlip uvFlip;

    /* loaded from: client (1).jar:net/minecraft/client/particle/SingleQuadParticle$FacingCameraMode.class */
    public interface FacingCameraMode {
        public static final FacingCameraMode LOOKAT_XYZ = target, camera, partialTickTime -> {
            target.set(camera.rotation());
        };
        public static final FacingCameraMode LOOKAT_Y = target, camera, partialTickTime -> {
            target.set(0.0f, camera.rotation().y, 0.0f, camera.rotation().w);
        };

        void setRotation(final Quaternionf target, final Camera camera, final float partialTickTime);
    }

    protected abstract Layer getLayer();

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/particle/SingleQuadParticle$UvFlip.class */
    public enum UvFlip {
        NONE,
        HORIZONTAL,
        VERTICAL,
        BOTH;
        
        private static final UvFlip[] VALUES = values();

        public static UvFlip random(final RandomSource random) {
            return VALUES[random.nextInt(VALUES.length)];
        }

        public static UvFlip randomHorizontal(final RandomSource random) {
            return random.nextBoolean() ? HORIZONTAL : NONE;
        }

        public boolean flipU() {
            return this == HORIZONTAL || this == BOTH;
        }

        public boolean flipV() {
            return this == VERTICAL || this == BOTH;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SingleQuadParticle(final ClientLevel level, final double x, final double y, final double z, final TextureAtlasSprite sprite) {
        super(level, x, y, z);
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
        this.alpha = 1.0f;
        this.uvFlip = UvFlip.NONE;
        this.sprite = sprite;
        this.quadSize = 0.1f * ((this.random.nextFloat() * 0.5f) + 0.5f) * 2.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SingleQuadParticle(final ClientLevel level, final double x, final double y, final double z, final double xa, final double ya, final double za, final TextureAtlasSprite sprite) {
        super(level, x, y, z, xa, ya, za);
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
        this.alpha = 1.0f;
        this.uvFlip = UvFlip.NONE;
        this.sprite = sprite;
        this.quadSize = 0.1f * ((this.random.nextFloat() * 0.5f) + 0.5f) * 2.0f;
    }

    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_XYZ;
    }

    public void extract(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final float partialTickTime) {
        Quaternionf rotation = new Quaternionf();
        getFacingCameraMode().setRotation(rotation, camera, partialTickTime);
        if (this.roll != 0.0f) {
            rotation.rotateZ(Mth.lerp(partialTickTime, this.oRoll, this.roll));
        }
        extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void extractRotatedQuad(final QuadParticleRenderState particleTypeRenderState, final Camera camera, final Quaternionf rotation, final float partialTickTime) {
        Vec3 pos = camera.position();
        float x = (float) (Mth.lerp(partialTickTime, this.xo, this.x) - pos.x());
        float y = (float) (Mth.lerp(partialTickTime, this.yo, this.y) - pos.y());
        float z = (float) (Mth.lerp(partialTickTime, this.zo, this.z) - pos.z());
        extractRotatedQuad(particleTypeRenderState, rotation, x, y, z, partialTickTime);
    }

    protected void extractRotatedQuad(final QuadParticleRenderState particleTypeRenderState, final Quaternionf rotation, final float x, final float y, final float z, final float partialTickTime) {
        particleTypeRenderState.add(getLayer(), x, y, z, rotation.x, rotation.y, rotation.z, rotation.w, getQuadSize(partialTickTime), getU0(), getU1(), getV0(), getV1(), ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol), getLightCoords(partialTickTime));
    }

    public float getQuadSize(final float a) {
        return this.quadSize;
    }

    @Override // net.minecraft.client.particle.Particle
    public Particle scale(final float scale) {
        this.quadSize *= scale;
        return super.scale(scale);
    }

    @Override // net.minecraft.client.particle.Particle
    public ParticleRenderType getGroup() {
        return ParticleRenderType.SINGLE_QUADS;
    }

    public void setSpriteFromAge(final SpriteSet sprites) {
        if (!this.removed) {
            setSprite(sprites.get(this.age, this.lifetime));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setSprite(final TextureAtlasSprite icon) {
        this.sprite = icon;
    }

    protected float getU0() {
        return this.uvFlip.flipU() ? this.sprite.getU1() : this.sprite.getU0();
    }

    protected float getU1() {
        return this.uvFlip.flipU() ? this.sprite.getU0() : this.sprite.getU1();
    }

    protected float getV0() {
        return this.uvFlip.flipV() ? this.sprite.getV1() : this.sprite.getV0();
    }

    protected float getV1() {
        return this.uvFlip.flipV() ? this.sprite.getV0() : this.sprite.getV1();
    }

    public void setColor(final float r, final float g, final float b) {
        this.rCol = r;
        this.gCol = g;
        this.bCol = b;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setAlpha(final float alpha) {
        this.alpha = alpha;
    }

    @Override // net.minecraft.client.particle.Particle
    public String toString() {
        String simpleName = getClass().getSimpleName();
        double d = this.x;
        double d2 = this.y;
        double d3 = this.z;
        float f = this.rCol;
        float f2 = this.gCol;
        float f3 = this.bCol;
        float f4 = this.alpha;
        int i = this.age;
        return simpleName + ", Pos (" + d + "," + simpleName + "," + d2 + "), RGBA (" + simpleName + "," + d3 + "," + simpleName + "," + f + "), Age " + f2;
    }

    /* loaded from: client (1).jar:net/minecraft/client/particle/SingleQuadParticle$Layer.class */
    public static final class Layer extends Record {
        private final boolean translucent;
        private final Identifier textureAtlasLocation;
        private final Function<OitStage, RenderPipeline> pipelineProvider;
        public static final Layer OPAQUE_TERRAIN = new Layer(false, TextureAtlas.LOCATION_BLOCKS, stage -> {
            if (stage == null) {
                return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.OPAQUE, stage));
            }
            return null;
        });
        public static final Layer TRANSLUCENT_TERRAIN = new Layer(true, TextureAtlas.LOCATION_BLOCKS, stage -> {
            return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, stage));
        });
        public static final Layer OPAQUE_ITEMS = new Layer(false, TextureAtlas.LOCATION_ITEMS, stage -> {
            if (stage == null) {
                return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.OPAQUE, stage));
            }
            return null;
        });
        public static final Layer TRANSLUCENT_ITEMS = new Layer(true, TextureAtlas.LOCATION_ITEMS, stage -> {
            return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, stage));
        });
        public static final Layer OPAQUE = new Layer(false, TextureAtlas.LOCATION_PARTICLES, stage -> {
            if (stage == null) {
                return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.OPAQUE, stage));
            }
            return null;
        });
        public static final Layer TRANSLUCENT = new Layer(true, TextureAtlas.LOCATION_PARTICLES, stage -> {
            return RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.TRANSLUCENT, stage));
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.particle.SingleQuadParticle.Layer.toString():java.lang.String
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
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.particle.SingleQuadParticle.Layer.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.particle.SingleQuadParticle.Layer.hashCode():int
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
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.particle.SingleQuadParticle.Layer.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.particle.SingleQuadParticle.Layer.equals(java.lang.Object):boolean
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
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.particle.SingleQuadParticle.Layer.equals(java.lang.Object):boolean");
        }

        public Layer(boolean translucent, Identifier textureAtlasLocation, Function<OitStage, RenderPipeline> pipelineProvider) {
            this.translucent = translucent;
            this.textureAtlasLocation = textureAtlasLocation;
            this.pipelineProvider = pipelineProvider;
        }

        public boolean translucent() {
            return this.translucent;
        }

        public Identifier textureAtlasLocation() {
            return this.textureAtlasLocation;
        }

        public Function<OitStage, RenderPipeline> pipelineProvider() {
            return this.pipelineProvider;
        }

        public static Layer bySprite(final TextureAtlasSprite sprite) {
            boolean translucent = sprite.transparency().hasTranslucent();
            return sprite.atlasLocation().equals(TextureAtlas.LOCATION_BLOCKS) ? translucent ? TRANSLUCENT_TERRAIN : OPAQUE_TERRAIN : sprite.atlasLocation().equals(TextureAtlas.LOCATION_ITEMS) ? translucent ? TRANSLUCENT_ITEMS : OPAQUE_ITEMS : translucent ? TRANSLUCENT : OPAQUE;
        }
    }
}
