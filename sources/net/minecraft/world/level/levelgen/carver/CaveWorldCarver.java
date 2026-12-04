package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/carver/CaveWorldCarver.class */
public final class CaveWorldCarver extends Record implements WorldCarver {
    private final float probability;
    private final HeightProvider y;
    private final IntProvider count;
    private final FloatProvider thickness;
    private final boolean weirdThicknessBias;
    private final FloatProvider roomVerticalRadiusMultiplier;
    private final FloatProvider horizontalRadiusMultiplier;
    private final FloatProvider verticalRadiusMultiplier;
    private final FloatProvider startVerticalRadiusMultiplier;
    private final FloatProvider floorLevel;
    public static final MapCodec<CaveWorldCarver> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.floatRange(0.0f, 1.0f).fieldOf("probability").forGetter(c -> {
            return Float.valueOf(c.probability);
        }), HeightProvider.CODEC.fieldOf("y").forGetter(c2 -> {
            return c2.y;
        }), IntProviders.NON_NEGATIVE_CODEC.fieldOf(ItemInstance.FIELD_COUNT).forGetter(c3 -> {
            return c3.count;
        }), FloatProviders.codec(0.0f).fieldOf("thickness").forGetter(c4 -> {
            return c4.thickness;
        }), Codec.BOOL.optionalFieldOf("weird_thickness_bias", false).forGetter(c5 -> {
            return Boolean.valueOf(c5.weirdThicknessBias);
        }), FloatProviders.CODEC.fieldOf("room_vertical_radius_multiplier").forGetter(c6 -> {
            return c6.roomVerticalRadiusMultiplier;
        }), FloatProviders.CODEC.fieldOf("horizontal_radius_multiplier").forGetter(c7 -> {
            return c7.horizontalRadiusMultiplier;
        }), FloatProviders.CODEC.fieldOf("vertical_radius_multiplier").forGetter(c8 -> {
            return c8.verticalRadiusMultiplier;
        }), FloatProviders.CODEC.optionalFieldOf("start_vertical_radius_multiplier", ConstantFloat.of(1.0f)).forGetter(c9 -> {
            return c9.startVerticalRadiusMultiplier;
        }), FloatProviders.codec(-1.0f, 1.0f).fieldOf("floor_level").forGetter(c10 -> {
            return c10.floorLevel;
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
            return new CaveWorldCarver(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.carver.CaveWorldCarver.equals(java.lang.Object):boolean");
    }

    public CaveWorldCarver(float probability, HeightProvider y, IntProvider count, FloatProvider thickness, boolean weirdThicknessBias, FloatProvider roomVerticalRadiusMultiplier, FloatProvider horizontalRadiusMultiplier, FloatProvider verticalRadiusMultiplier, FloatProvider startVerticalRadiusMultiplier, FloatProvider floorLevel) {
        this.probability = probability;
        this.y = y;
        this.count = count;
        this.thickness = thickness;
        this.weirdThicknessBias = weirdThicknessBias;
        this.roomVerticalRadiusMultiplier = roomVerticalRadiusMultiplier;
        this.horizontalRadiusMultiplier = horizontalRadiusMultiplier;
        this.verticalRadiusMultiplier = verticalRadiusMultiplier;
        this.startVerticalRadiusMultiplier = startVerticalRadiusMultiplier;
        this.floorLevel = floorLevel;
    }

    public float probability() {
        return this.probability;
    }

    public HeightProvider y() {
        return this.y;
    }

    public IntProvider count() {
        return this.count;
    }

    public FloatProvider thickness() {
        return this.thickness;
    }

    public boolean weirdThicknessBias() {
        return this.weirdThicknessBias;
    }

    public FloatProvider roomVerticalRadiusMultiplier() {
        return this.roomVerticalRadiusMultiplier;
    }

    public FloatProvider horizontalRadiusMultiplier() {
        return this.horizontalRadiusMultiplier;
    }

    public FloatProvider verticalRadiusMultiplier() {
        return this.verticalRadiusMultiplier;
    }

    public FloatProvider startVerticalRadiusMultiplier() {
        return this.startVerticalRadiusMultiplier;
    }

    public FloatProvider floorLevel() {
        return this.floorLevel;
    }

    @Override // net.minecraft.world.level.levelgen.carver.WorldCarver
    public boolean isStartChunk(final RandomSource random) {
        return random.nextFloat() <= this.probability;
    }

    @Override // net.minecraft.world.level.levelgen.carver.WorldCarver
    public boolean carve(final VerticalAnchor.Context verticalAnchorContext, final RandomSource random, final ChunkPos chunkPos, final ChunkPos sourceChunkPos, final CarverOutput output) {
        int maxDistance = SectionPos.sectionToBlockCoord((getRange() * 2) - 1);
        int caveCount = this.count.sample(random);
        for (int cave = 0; cave < caveCount; cave++) {
            double x = sourceChunkPos.getBlockX(random.nextInt(16));
            double y = this.y.sample(random, verticalAnchorContext);
            double z = sourceChunkPos.getBlockZ(random.nextInt(16));
            double horizontalRadiusMultiplier = this.horizontalRadiusMultiplier.sample(random);
            double verticalRadiusMultiplier = this.verticalRadiusMultiplier.sample(random);
            double startVerticalRadiusMultiplier = this.startVerticalRadiusMultiplier.sample(random);
            double floorLevel = this.floorLevel.sample(random);
            WorldCarver.CarveSkipChecker skipChecker = xd, yd, zd, worldY -> {
                return shouldSkip(xd, yd, zd, floorLevel);
            };
            int tunnels = 1;
            if (random.nextInt(4) == 0) {
                double yScale = this.roomVerticalRadiusMultiplier.sample(random);
                float thickness = 1.0f + (random.nextFloat() * 6.0f);
                createRoom(chunkPos, x, y, z, thickness, yScale, output, skipChecker);
                tunnels = 1 + random.nextInt(4);
            }
            for (int i = 0; i < tunnels; i++) {
                float horizontalRotation = random.nextFloat() * 6.2831855f;
                float verticalRotation = (random.nextFloat() - 0.5f) / 4.0f;
                float thickness2 = getThickness(random);
                int distance = maxDistance - random.nextInt(maxDistance / 4);
                createTunnel(chunkPos, random.nextLong(), x, y, z, horizontalRadiusMultiplier, verticalRadiusMultiplier, thickness2, horizontalRotation, verticalRotation, 0, distance, startVerticalRadiusMultiplier, output, skipChecker);
            }
        }
        return true;
    }

    private float getThickness(final RandomSource random) {
        float thickness = this.thickness.sample(random);
        if (this.weirdThicknessBias && random.nextInt(10) == 0) {
            thickness *= (random.nextFloat() * random.nextFloat() * 3.0f) + 1.0f;
        }
        return thickness;
    }

    private void createRoom(final ChunkPos chunkPos, final double x, final double y, final double z, final float thickness, final double yScale, final CarverOutput output, final WorldCarver.CarveSkipChecker skipChecker) {
        double horizontalRadius = 1.5d + (Mth.sin(1.5707963705062866d) * thickness);
        double verticalRadius = horizontalRadius * yScale;
        WorldCarver.carveEllipsoid(chunkPos, x + 1.0d, y, z, horizontalRadius, verticalRadius, output, skipChecker);
    }

    private void createTunnel(final ChunkPos chunkPos, final long tunnelSeed, double x, double y, double z, final double horizontalRadiusMultiplier, final double verticalRadiusMultiplier, final float thickness, float horizontalRotation, float verticalRotation, final int step, final int dist, final double yScale, final CarverOutput output, final WorldCarver.CarveSkipChecker skipChecker) {
        RandomSource random = RandomSource.createThreadLocalInstance(tunnelSeed);
        int splitPoint = random.nextInt(dist / 2) + (dist / 4);
        boolean steep = random.nextInt(6) == 0;
        float yRota = 0.0f;
        float xRota = 0.0f;
        for (int currentStep = step; currentStep < dist; currentStep++) {
            double horizontalRadius = 1.5d + (Mth.sin((3.1415927f * currentStep) / dist) * thickness);
            double verticalRadius = horizontalRadius * yScale;
            float cosX = Mth.cos(verticalRotation);
            x += Mth.cos(horizontalRotation) * cosX;
            y += Mth.sin(verticalRotation);
            z += Mth.sin(horizontalRotation) * cosX;
            verticalRotation = (verticalRotation * (steep ? 0.92f : 0.7f)) + (xRota * 0.1f);
            horizontalRotation += yRota * 0.1f;
            xRota = (xRota * 0.9f) + ((random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0f);
            yRota = (yRota * 0.75f) + ((random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0f);
            if (currentStep == splitPoint && thickness > 1.0f) {
                createTunnel(chunkPos, random.nextLong(), x, y, z, horizontalRadiusMultiplier, verticalRadiusMultiplier, (random.nextFloat() * 0.5f) + 0.5f, horizontalRotation - 1.5707964f, verticalRotation / 3.0f, currentStep, dist, 1.0d, output, skipChecker);
                createTunnel(chunkPos, random.nextLong(), x, y, z, horizontalRadiusMultiplier, verticalRadiusMultiplier, (random.nextFloat() * 0.5f) + 0.5f, horizontalRotation + 1.5707964f, verticalRotation / 3.0f, currentStep, dist, 1.0d, output, skipChecker);
                return;
            }
            if (random.nextInt(4) != 0) {
                if (!WorldCarver.canReach(chunkPos, x, z, currentStep, dist, thickness)) {
                    return;
                }
                WorldCarver.carveEllipsoid(chunkPos, x, y, z, horizontalRadius * horizontalRadiusMultiplier, verticalRadius * verticalRadiusMultiplier, output, skipChecker);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean shouldSkip(final double xd, final double yd, final double zd, final double floorLevel) {
        return yd <= floorLevel || ((xd * xd) + (yd * yd)) + (zd * zd) >= 1.0d;
    }

    @Override // net.minecraft.world.level.levelgen.carver.WorldCarver
    public MapCodec<CaveWorldCarver> codec() {
        return MAP_CODEC;
    }
}
