package net.minecraft.world.level.levelgen.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/IcebergFeature.class */
public final class IcebergFeature extends Record implements Feature {
    private final BlockState state;
    public static final MapCodec<IcebergFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockState.CODEC.fieldOf(StructureTemplate.BLOCK_TAG_STATE).forGetter((v0) -> {
            return v0.state();
        })).apply(i, IcebergFeature::new);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.IcebergFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.IcebergFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.IcebergFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.IcebergFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.IcebergFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.IcebergFeature.equals(java.lang.Object):boolean");
    }

    public IcebergFeature(BlockState state) {
        this.state = state;
    }

    public BlockState state() {
        return this.state;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<IcebergFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, BlockPos origin) {
        BlockPos origin2 = new BlockPos(origin.getX(), chunkGenerator.getSeaLevel(), origin.getZ());
        boolean snowOnTop = random.nextDouble() > 0.7d;
        BlockState mainBlockState = this.state;
        double shapeAngle = random.nextDouble() * 2.0d * 3.141592653589793d;
        int shapeEllipseA = 11 - random.nextInt(5);
        int shapeEllipseC = 3 + random.nextInt(3);
        boolean isEllipse = random.nextDouble() > 0.7d;
        int overWaterHeight = isEllipse ? random.nextInt(6) + 6 : random.nextInt(15) + 3;
        if (!isEllipse && random.nextDouble() > 0.9d) {
            overWaterHeight += random.nextInt(19) + 7;
        }
        int underWaterHeight = Math.min(overWaterHeight + random.nextInt(11), 18);
        int width = Math.min((overWaterHeight + random.nextInt(7)) - random.nextInt(5), 11);
        int a = isEllipse ? shapeEllipseA : 11;
        for (int xo = -a; xo < a; xo++) {
            for (int zo = -a; zo < a; zo++) {
                for (int yOff = 0; yOff < overWaterHeight; yOff++) {
                    int radius = isEllipse ? heightDependentRadiusEllipse(yOff, overWaterHeight, width) : heightDependentRadiusRound(random, yOff, overWaterHeight, width);
                    if (isEllipse || xo < radius) {
                        generateIcebergBlock(level, random, origin2, overWaterHeight, xo, yOff, zo, radius, a, isEllipse, shapeEllipseC, shapeAngle, snowOnTop, mainBlockState);
                    }
                }
            }
        }
        smooth(level, origin2, width, overWaterHeight, isEllipse, shapeEllipseA);
        for (int xo2 = -a; xo2 < a; xo2++) {
            for (int zo2 = -a; zo2 < a; zo2++) {
                for (int yOff2 = -1; yOff2 > (-underWaterHeight); yOff2--) {
                    int newA = isEllipse ? Mth.ceil(a * (1.0f - (((float) Math.pow(yOff2, 2.0d)) / (underWaterHeight * 8.0f)))) : a;
                    int radius2 = heightDependentRadiusSteep(random, -yOff2, underWaterHeight, width);
                    if (xo2 < radius2) {
                        generateIcebergBlock(level, random, origin2, underWaterHeight, xo2, yOff2, zo2, radius2, newA, isEllipse, shapeEllipseC, shapeAngle, snowOnTop, mainBlockState);
                    }
                }
            }
        }
        boolean doCutOut = isEllipse ? random.nextDouble() > 0.1d : random.nextDouble() > 0.7d;
        if (doCutOut) {
            generateCutOut(random, level, width, overWaterHeight, origin2, isEllipse, shapeEllipseA, shapeAngle, shapeEllipseC);
            return true;
        }
        return true;
    }

    private void generateCutOut(final RandomSource random, final LevelAccessor level, final int width, final int height, final BlockPos globalOrigin, final boolean isEllipse, final int shapeEllipseA, final double shapeAngle, final int shapeEllipseC) {
        int randomSignX = random.nextBoolean() ? -1 : 1;
        int randomSignZ = random.nextBoolean() ? -1 : 1;
        int xOff = random.nextInt(Math.max((width / 2) - 2, 1));
        if (random.nextBoolean()) {
            xOff = ((width / 2) + 1) - random.nextInt(Math.max((width - (width / 2)) - 1, 1));
        }
        int zOff = random.nextInt(Math.max((width / 2) - 2, 1));
        if (random.nextBoolean()) {
            zOff = ((width / 2) + 1) - random.nextInt(Math.max((width - (width / 2)) - 1, 1));
        }
        if (isEllipse) {
            int nextInt = random.nextInt(Math.max(shapeEllipseA - 5, 1));
            zOff = nextInt;
            xOff = nextInt;
        }
        BlockPos localOrigin = new BlockPos(randomSignX * xOff, 0, randomSignZ * zOff);
        double angle = isEllipse ? shapeAngle + 1.5707963267948966d : random.nextDouble() * 2.0d * 3.141592653589793d;
        for (int yOff = 0; yOff < height - 3; yOff++) {
            int radius = heightDependentRadiusRound(random, yOff, height, width);
            carve(radius, yOff, globalOrigin, level, false, angle, localOrigin, shapeEllipseA, shapeEllipseC);
        }
        for (int yOff2 = -1; yOff2 > (-height) + random.nextInt(5); yOff2--) {
            int radius2 = heightDependentRadiusSteep(random, -yOff2, height, width);
            carve(radius2, yOff2, globalOrigin, level, true, angle, localOrigin, shapeEllipseA, shapeEllipseC);
        }
    }

    private void carve(final int radius, final int yOff, final BlockPos globalOrigin, final LevelAccessor level, final boolean underWater, final double angle, final BlockPos localOrigin, final int shapeEllipseA, final int shapeEllipseC) {
        int a = radius + 1 + (shapeEllipseA / 3);
        int c = (Math.min(radius - 3, 3) + (shapeEllipseC / 2)) - 1;
        for (int xo = -a; xo < a; xo++) {
            for (int zo = -a; zo < a; zo++) {
                double signedDist = signedDistanceEllipse(xo, zo, localOrigin, a, c, angle);
                if (signedDist < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    BlockPos pos = globalOrigin.offset(xo, yOff, zo);
                    BlockState state = level.getBlockState(pos);
                    if (isIcebergState(state) || state.is((BlockState) Blocks.SNOW_BLOCK)) {
                        if (underWater) {
                            setBlock(level, pos, Blocks.WATER.defaultBlockState());
                        } else {
                            setBlock(level, pos, Blocks.AIR.defaultBlockState());
                            removeFloatingSnowLayer(level, pos);
                        }
                    }
                }
            }
        }
    }

    private void removeFloatingSnowLayer(final LevelAccessor level, final BlockPos pos) {
        if (level.getBlockState(pos.above()).is((BlockState) Blocks.SNOW)) {
            setBlock(level, pos.above(), Blocks.AIR.defaultBlockState());
        }
    }

    private void generateIcebergBlock(final LevelAccessor level, final RandomSource random, final BlockPos origin, final int height, final int xo, final int yOff, final int zo, final int radius, final int a, final boolean isEllipse, final int shapeEllipseC, final double shapeAngle, final boolean snowOnTop, final BlockState mainBlockState) {
        double signedDist = isEllipse ? signedDistanceEllipse(xo, zo, BlockPos.ZERO, a, getEllipseC(yOff, height, shapeEllipseC), shapeAngle) : signedDistanceCircle(xo, zo, BlockPos.ZERO, radius, random);
        if (signedDist < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            BlockPos pos = origin.offset(xo, yOff, zo);
            double compareVal = isEllipse ? -0.5d : (-6) - random.nextInt(3);
            if (signedDist > compareVal && random.nextDouble() > 0.9d) {
                return;
            }
            setIcebergBlock(pos, level, random, height - yOff, height, isEllipse, snowOnTop, mainBlockState);
        }
    }

    private void setIcebergBlock(final BlockPos pos, final LevelAccessor level, final RandomSource random, final int hDiff, final int height, final boolean isEllipse, final boolean snowOnTop, final BlockState mainBlockState) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.is((BlockState) Blocks.SNOW_BLOCK) || state.is((BlockState) Blocks.ICE) || state.is((BlockState) Blocks.WATER)) {
            boolean randomness = !isEllipse || random.nextDouble() > 0.05d;
            int divisor = isEllipse ? 3 : 2;
            if (snowOnTop && !state.is((BlockState) Blocks.WATER) && hDiff <= random.nextInt(Math.max(1, height / divisor)) + (height * 0.6d) && randomness) {
                setBlock(level, pos, Blocks.SNOW_BLOCK.defaultBlockState());
            } else {
                setBlock(level, pos, mainBlockState);
            }
        }
    }

    private int getEllipseC(final int yOff, final int height, final int shapeEllipseC) {
        int c = shapeEllipseC;
        if (yOff > 0 && height - yOff <= 3) {
            c -= 4 - (height - yOff);
        }
        return c;
    }

    private double signedDistanceCircle(final int xo, final int zo, final BlockPos origin, final int radius, final RandomSource random) {
        float off = (10.0f * Math.clamp(random.nextFloat(), 0.2f, 0.8f)) / radius;
        return ((off + Math.pow(xo - origin.getX(), 2.0d)) + Math.pow(zo - origin.getZ(), 2.0d)) - Math.pow(radius, 2.0d);
    }

    private double signedDistanceEllipse(final int xo, final int zo, final BlockPos origin, final int a, final int c, final double angle) {
        return (Math.pow((((xo - origin.getX()) * Math.cos(angle)) - ((zo - origin.getZ()) * Math.sin(angle))) / a, 2.0d) + Math.pow((((xo - origin.getX()) * Math.sin(angle)) + ((zo - origin.getZ()) * Math.cos(angle))) / c, 2.0d)) - 1.0d;
    }

    private int heightDependentRadiusRound(final RandomSource random, final int yOff, final int height, final int width) {
        float k = 3.5f - random.nextFloat();
        float scale = (1.0f - (((float) Math.pow(yOff, 2.0d)) / (height * k))) * width;
        if (height > 15 + random.nextInt(5)) {
            int tempYOff = yOff < 3 + random.nextInt(6) ? yOff / 2 : yOff;
            scale = (1.0f - (tempYOff / ((height * k) * 0.4f))) * width;
        }
        return Mth.ceil(scale / 2.0f);
    }

    private int heightDependentRadiusEllipse(final int yOff, final int height, final int width) {
        float scale = (1.0f - (((float) Math.pow(yOff, 2.0d)) / (height * 1.0f))) * width;
        return Mth.ceil(scale / 2.0f);
    }

    private int heightDependentRadiusSteep(final RandomSource random, final int yOff, final int height, final int width) {
        float k = 1.0f + (random.nextFloat() / 2.0f);
        float scale = (1.0f - (yOff / (height * k))) * width;
        return Mth.ceil(scale / 2.0f);
    }

    private static boolean isIcebergState(final BlockState state) {
        return state.is((BlockState) Blocks.PACKED_ICE) || state.is((BlockState) Blocks.SNOW_BLOCK) || state.is((BlockState) Blocks.BLUE_ICE);
    }

    private boolean belowIsAir(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.below()).isAir();
    }

    private void smooth(final LevelAccessor level, final BlockPos origin, final int width, final int height, final boolean isEllipse, final int shapeEllipseA) {
        int a = isEllipse ? shapeEllipseA : width / 2;
        for (int x = -a; x <= a; x++) {
            for (int z = -a; z <= a; z++) {
                for (int yOff = 0; yOff <= height; yOff++) {
                    BlockPos pos = origin.offset(x, yOff, z);
                    BlockState state = level.getBlockState(pos);
                    if (isIcebergState(state) || state.is((BlockState) Blocks.SNOW)) {
                        if (belowIsAir(level, pos)) {
                            setBlock(level, pos, Blocks.AIR.defaultBlockState());
                            setBlock(level, pos.above(), Blocks.AIR.defaultBlockState());
                        } else if (isIcebergState(state)) {
                            BlockState[] sides = {level.getBlockState(pos.west()), level.getBlockState(pos.east()), level.getBlockState(pos.north()), level.getBlockState(pos.south())};
                            int counter = 0;
                            for (BlockState side : sides) {
                                if (!isIcebergState(side)) {
                                    counter++;
                                }
                            }
                            if (counter >= 3) {
                                setBlock(level, pos, Blocks.AIR.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
    }
}
