package net.minecraft.world.level.levelgen.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/GeodeFeature.class */
public final class GeodeFeature extends Record implements Feature {
    private final GeodeBlockSettings blockSettings;
    private final GeodeLayerSettings layerSettings;
    private final GeodeCrackSettings crackSettings;
    private final double usePotentialPlacementsChance;
    private final double useAlternateLayer0Chance;
    private final boolean placementsRequireLayer0Alternate;
    private final IntProvider outerWallDistance;
    private final IntProvider distributionPoints;
    private final IntProvider pointOffset;
    private final int minGenOffset;
    private final int maxGenOffset;
    private final double noiseMultiplier;
    private final int invalidBlocksThreshold;
    private static final NormalNoise NOISE_PARAMETERS = NormalNoise.createParity(-4, 1.0d);
    public static final Codec<Double> CHANCE_RANGE = Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
    public static final MapCodec<GeodeFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(GeodeBlockSettings.CODEC.fieldOf(StructureTemplate.BLOCKS_TAG).forGetter((v0) -> {
            return v0.blockSettings();
        }), GeodeLayerSettings.CODEC.fieldOf("layers").forGetter((v0) -> {
            return v0.layerSettings();
        }), GeodeCrackSettings.CODEC.fieldOf("crack").forGetter((v0) -> {
            return v0.crackSettings();
        }), CHANCE_RANGE.optionalFieldOf("use_potential_placements_chance", Double.valueOf(0.35d)).forGetter((v0) -> {
            return v0.usePotentialPlacementsChance();
        }), CHANCE_RANGE.optionalFieldOf("use_alternate_layer0_chance", Double.valueOf((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)).forGetter((v0) -> {
            return v0.useAlternateLayer0Chance();
        }), Codec.BOOL.optionalFieldOf("placements_require_layer0_alternate", true).forGetter((v0) -> {
            return v0.placementsRequireLayer0Alternate();
        }), IntProviders.codec(1, 20).optionalFieldOf("outer_wall_distance", UniformInt.of(4, 5)).forGetter((v0) -> {
            return v0.outerWallDistance();
        }), IntProviders.codec(1, 20).optionalFieldOf("distribution_points", UniformInt.of(3, 4)).forGetter((v0) -> {
            return v0.distributionPoints();
        }), IntProviders.codec(0, 10).optionalFieldOf("point_offset", UniformInt.of(1, 2)).forGetter((v0) -> {
            return v0.pointOffset();
        }), Codec.INT.optionalFieldOf("min_gen_offset", -16).forGetter((v0) -> {
            return v0.minGenOffset();
        }), Codec.INT.optionalFieldOf("max_gen_offset", 16).forGetter((v0) -> {
            return v0.maxGenOffset();
        }), CHANCE_RANGE.optionalFieldOf("noise_multiplier", Double.valueOf(0.05d)).forGetter((v0) -> {
            return v0.noiseMultiplier();
        }), Codec.INT.fieldOf("invalid_blocks_threshold").forGetter((v0) -> {
            return v0.invalidBlocksThreshold();
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13) -> {
            return new GeodeFeature(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13);
        });
    });
    private static final Direction[] DIRECTIONS = Direction.values();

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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.GeodeFeature.toString():java.lang.String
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.GeodeFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.GeodeFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.GeodeFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.GeodeFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.GeodeFeature.equals(java.lang.Object):boolean");
    }

    public GeodeFeature(GeodeBlockSettings blockSettings, GeodeLayerSettings layerSettings, GeodeCrackSettings crackSettings, double usePotentialPlacementsChance, double useAlternateLayer0Chance, boolean placementsRequireLayer0Alternate, IntProvider outerWallDistance, IntProvider distributionPoints, IntProvider pointOffset, int minGenOffset, int maxGenOffset, double noiseMultiplier, int invalidBlocksThreshold) {
        this.blockSettings = blockSettings;
        this.layerSettings = layerSettings;
        this.crackSettings = crackSettings;
        this.usePotentialPlacementsChance = usePotentialPlacementsChance;
        this.useAlternateLayer0Chance = useAlternateLayer0Chance;
        this.placementsRequireLayer0Alternate = placementsRequireLayer0Alternate;
        this.outerWallDistance = outerWallDistance;
        this.distributionPoints = distributionPoints;
        this.pointOffset = pointOffset;
        this.minGenOffset = minGenOffset;
        this.maxGenOffset = maxGenOffset;
        this.noiseMultiplier = noiseMultiplier;
        this.invalidBlocksThreshold = invalidBlocksThreshold;
    }

    public GeodeBlockSettings blockSettings() {
        return this.blockSettings;
    }

    public GeodeLayerSettings layerSettings() {
        return this.layerSettings;
    }

    public GeodeCrackSettings crackSettings() {
        return this.crackSettings;
    }

    public double usePotentialPlacementsChance() {
        return this.usePotentialPlacementsChance;
    }

    public double useAlternateLayer0Chance() {
        return this.useAlternateLayer0Chance;
    }

    public boolean placementsRequireLayer0Alternate() {
        return this.placementsRequireLayer0Alternate;
    }

    public IntProvider outerWallDistance() {
        return this.outerWallDistance;
    }

    public IntProvider distributionPoints() {
        return this.distributionPoints;
    }

    public IntProvider pointOffset() {
        return this.pointOffset;
    }

    public int minGenOffset() {
        return this.minGenOffset;
    }

    public int maxGenOffset() {
        return this.maxGenOffset;
    }

    public double noiseMultiplier() {
        return this.noiseMultiplier;
    }

    public int invalidBlocksThreshold() {
        return this.invalidBlocksThreshold;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<GeodeFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        List<Pair<BlockPos, Integer>> points = new ArrayList<>();
        int numPoints = this.distributionPoints.sample(random);
        Noise noise = NOISE_PARAMETERS.create(new WorldgenRandom(new LegacyRandomSource(level.getSeed())));
        List<BlockPos> crackPoints = new ArrayList<>();
        double crackSizeAdjustment = numPoints / this.outerWallDistance.maxInclusive();
        double innerAir = 1.0d / Math.sqrt(this.layerSettings.filling);
        double innermostBlockLayer = 1.0d / Math.sqrt(this.layerSettings.innerLayer + crackSizeAdjustment);
        double innerCrust = 1.0d / Math.sqrt(this.layerSettings.middleLayer + crackSizeAdjustment);
        double outerCrust = 1.0d / Math.sqrt(this.layerSettings.outerLayer + crackSizeAdjustment);
        double crackSize = 1.0d / Math.sqrt((this.crackSettings.baseCrackSize + (random.nextDouble() / 2.0d)) + (numPoints > 3 ? crackSizeAdjustment : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        boolean shouldGenerateCrack = ((double) random.nextFloat()) < this.crackSettings.generateCrackChance;
        int numInvalidPoints = 0;
        for (int i = 0; i < numPoints; i++) {
            int x = this.outerWallDistance.sample(random);
            int y = this.outerWallDistance.sample(random);
            int z = this.outerWallDistance.sample(random);
            BlockPos pos = origin.offset(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.is((HolderSet) this.blockSettings.invalidBlocks())) {
                numInvalidPoints++;
                if (numInvalidPoints > this.invalidBlocksThreshold) {
                    return false;
                }
            }
            points.add(Pair.of(pos, Integer.valueOf(this.pointOffset.sample(random))));
        }
        if (shouldGenerateCrack) {
            int offsetIndex = random.nextInt(4);
            int crackOffset = (numPoints * 2) + 1;
            if (offsetIndex == 0) {
                crackPoints.add(origin.offset(crackOffset, 7, 0));
                crackPoints.add(origin.offset(crackOffset, 5, 0));
                crackPoints.add(origin.offset(crackOffset, 1, 0));
            } else if (offsetIndex == 1) {
                crackPoints.add(origin.offset(0, 7, crackOffset));
                crackPoints.add(origin.offset(0, 5, crackOffset));
                crackPoints.add(origin.offset(0, 1, crackOffset));
            } else if (offsetIndex == 2) {
                crackPoints.add(origin.offset(crackOffset, 7, crackOffset));
                crackPoints.add(origin.offset(crackOffset, 5, crackOffset));
                crackPoints.add(origin.offset(crackOffset, 1, crackOffset));
            } else {
                crackPoints.add(origin.offset(0, 7, 0));
                crackPoints.add(origin.offset(0, 5, 0));
                crackPoints.add(origin.offset(0, 1, 0));
            }
        }
        List<BlockPos> potentialCrystalPlacements = new ArrayList<>();
        HolderSet<Block> cantReplace = this.blockSettings.cannotReplace();
        Predicate<BlockState> canReplace = s -> {
            return !s.is(cantReplace);
        };
        for (BlockPos pointInside : BlockPos.betweenClosed(origin.offset(this.minGenOffset, this.minGenOffset, this.minGenOffset), origin.offset(this.maxGenOffset, this.maxGenOffset, this.maxGenOffset))) {
            double noiseOffset = noise.get(pointInside.getX(), pointInside.getY(), pointInside.getZ()) * this.noiseMultiplier;
            double distSumShell = 0.0d;
            for (Pair<BlockPos, Integer> point : points) {
                distSumShell += Mth.invSqrt(pointInside.distSqr((Vec3i) point.getFirst()) + ((Integer) point.getSecond()).intValue()) + noiseOffset;
            }
            if (distSumShell >= outerCrust) {
                if (distSumShell >= innerAir) {
                    safeSetBlock(level, pointInside, this.blockSettings.fillingProvider().value().getState(level, random, pointInside), canReplace);
                } else {
                    double distSumCrack = 0.0d;
                    for (BlockPos point2 : crackPoints) {
                        distSumCrack += Mth.invSqrt(pointInside.distSqr(point2) + this.crackSettings.crackPointOffset) + noiseOffset;
                    }
                    if (shouldGenerateCrack && distSumCrack >= crackSize) {
                        safeSetBlock(level, pointInside, Blocks.AIR.defaultBlockState(), canReplace);
                        for (Direction direction : DIRECTIONS) {
                            BlockPos adjacentPos = pointInside.relative(direction);
                            FluidState adjacentFluidState = level.getFluidState(adjacentPos);
                            if (!adjacentFluidState.isEmpty()) {
                                level.scheduleTick(adjacentPos, adjacentFluidState.getType(), 0);
                            }
                        }
                    } else if (distSumShell >= innermostBlockLayer) {
                        boolean useAlternateLayer = ((double) random.nextFloat()) < this.useAlternateLayer0Chance;
                        if (useAlternateLayer) {
                            safeSetBlock(level, pointInside, this.blockSettings.alternateInnerLayerProvider().value().getState(level, random, pointInside), canReplace);
                        } else {
                            safeSetBlock(level, pointInside, this.blockSettings.innerLayerProvider().value().getState(level, random, pointInside), canReplace);
                        }
                        if (!this.placementsRequireLayer0Alternate || useAlternateLayer) {
                            if (random.nextFloat() < this.usePotentialPlacementsChance) {
                                potentialCrystalPlacements.add(pointInside.immutable());
                            }
                        }
                    } else if (distSumShell >= innerCrust) {
                        safeSetBlock(level, pointInside, this.blockSettings.middleLayerProvider().value().getState(level, random, pointInside), canReplace);
                    } else if (distSumShell >= outerCrust) {
                        safeSetBlock(level, pointInside, this.blockSettings.outerLayerProvider().value().getState(level, random, pointInside), canReplace);
                    }
                }
            }
        }
        List<BlockState> innerPlacements = this.blockSettings.innerPlacements();
        for (BlockPos crystalPos : potentialCrystalPlacements) {
            BlockState blockState = (BlockState) Util.getRandom(innerPlacements, random);
            Direction[] directionArr = DIRECTIONS;
            int length = directionArr.length;
            int i2 = 0;
            while (true) {
                if (i2 < length) {
                    Direction direction2 = directionArr[i2];
                    BlockState blockState2 = blockState.trySetValue(BlockStateProperties.FACING, direction2);
                    BlockPos placePos = crystalPos.relative(direction2);
                    BlockState placeState = level.getBlockState(placePos);
                    blockState = blockState2.trySetValue(BlockStateProperties.WATERLOGGED, Boolean.valueOf(placeState.getFluidState().isSource()));
                    if (!BuddingAmethystBlock.canClusterGrowAtState(placeState)) {
                        i2++;
                    } else {
                        safeSetBlock(level, placePos, blockState, canReplace);
                        break;
                    }
                }
            }
        }
        return true;
    }
}
