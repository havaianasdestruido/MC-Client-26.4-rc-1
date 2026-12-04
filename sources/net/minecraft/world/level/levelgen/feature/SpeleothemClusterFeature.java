package net.minecraft.world.level.levelgen.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.feature.SpeleothemUtils;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/SpeleothemClusterFeature.class */
public final class SpeleothemClusterFeature extends Record implements Feature {
    private final BlockState baseBlock;
    private final BlockState pointedBlock;
    private final HolderSet<Block> replaceableBlocks;
    private final int floorToCeilingSearchRange;
    private final IntProvider height;
    private final IntProvider radius;
    private final int maxStalagmiteStalactiteHeightDiff;
    private final int heightDeviation;
    private final IntProvider speleothemBlockLayerThickness;
    private final FloatProvider density;
    private final FloatProvider wetness;
    private final float chanceOfSpeleothemAtMaxDistanceFromCenter;
    private final int maxDistanceFromEdgeAffectingChanceOfSpeleothem;
    private final int maxDistanceFromCenterAffectingHeightBias;
    private final PlacementOptions placementOptions;
    public static final MapCodec<SpeleothemClusterFeature> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockState.CODEC.fieldOf("base_block").forGetter((v0) -> {
            return v0.baseBlock();
        }), BlockState.CODEC.fieldOf("pointed_block").forGetter((v0) -> {
            return v0.pointedBlock();
        }), RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("replaceable_blocks").forGetter((v0) -> {
            return v0.replaceableBlocks();
        }), Codec.intRange(1, 512).fieldOf("floor_to_ceiling_search_range").forGetter((v0) -> {
            return v0.floorToCeilingSearchRange();
        }), IntProviders.codec(1, 128).fieldOf(Display.TAG_HEIGHT).forGetter((v0) -> {
            return v0.height();
        }), IntProviders.codec(1, 128).fieldOf("radius").forGetter((v0) -> {
            return v0.radius();
        }), Codec.intRange(0, 64).fieldOf("max_stalagmite_stalactite_height_diff").forGetter((v0) -> {
            return v0.maxStalagmiteStalactiteHeightDiff();
        }), Codec.intRange(1, 64).fieldOf("height_deviation").forGetter((v0) -> {
            return v0.heightDeviation();
        }), IntProviders.codec(0, 128).fieldOf("speleothem_block_layer_thickness").forGetter((v0) -> {
            return v0.speleothemBlockLayerThickness();
        }), FloatProviders.codec(0.0f, 2.0f).fieldOf("density").forGetter((v0) -> {
            return v0.density();
        }), FloatProviders.codec(0.0f, 2.0f).fieldOf("wetness").forGetter((v0) -> {
            return v0.wetness();
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("chance_of_speleothem_at_max_distance_from_center").forGetter((v0) -> {
            return v0.chanceOfSpeleothemAtMaxDistanceFromCenter();
        }), Codec.intRange(1, 64).fieldOf("max_distance_from_edge_affecting_chance_of_speleothem").forGetter((v0) -> {
            return v0.maxDistanceFromEdgeAffectingChanceOfSpeleothem();
        }), Codec.intRange(1, 64).fieldOf("max_distance_from_center_affecting_height_bias").forGetter((v0) -> {
            return v0.maxDistanceFromCenterAffectingHeightBias();
        }), PlacementOptions.CODEC.optionalFieldOf("placement_options", PlacementOptions.DEFAULT).forGetter((v0) -> {
            return v0.placementOptions();
        })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15) -> {
            return new SpeleothemClusterFeature(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, v11, v12, v13, v14, v15);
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.toString():java.lang.String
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
    public final java.lang.String toString() {
        /*
            r2 = this;
            r0 = r2
            // decode failed: Can't encode constant CLASS as encoded value
            r1 = -1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.toString():java.lang.String");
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
    /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.hashCode():int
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.hashCode():int");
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
    /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.equals(java.lang.Object):boolean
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
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.equals(java.lang.Object):boolean");
    }

    public SpeleothemClusterFeature(BlockState baseBlock, BlockState pointedBlock, HolderSet<Block> replaceableBlocks, int floorToCeilingSearchRange, IntProvider height, IntProvider radius, int maxStalagmiteStalactiteHeightDiff, int heightDeviation, IntProvider speleothemBlockLayerThickness, FloatProvider density, FloatProvider wetness, float chanceOfSpeleothemAtMaxDistanceFromCenter, int maxDistanceFromEdgeAffectingChanceOfSpeleothem, int maxDistanceFromCenterAffectingHeightBias, PlacementOptions placementOptions) {
        this.baseBlock = baseBlock;
        this.pointedBlock = pointedBlock;
        this.replaceableBlocks = replaceableBlocks;
        this.floorToCeilingSearchRange = floorToCeilingSearchRange;
        this.height = height;
        this.radius = radius;
        this.maxStalagmiteStalactiteHeightDiff = maxStalagmiteStalactiteHeightDiff;
        this.heightDeviation = heightDeviation;
        this.speleothemBlockLayerThickness = speleothemBlockLayerThickness;
        this.density = density;
        this.wetness = wetness;
        this.chanceOfSpeleothemAtMaxDistanceFromCenter = chanceOfSpeleothemAtMaxDistanceFromCenter;
        this.maxDistanceFromEdgeAffectingChanceOfSpeleothem = maxDistanceFromEdgeAffectingChanceOfSpeleothem;
        this.maxDistanceFromCenterAffectingHeightBias = maxDistanceFromCenterAffectingHeightBias;
        this.placementOptions = placementOptions;
    }

    public BlockState baseBlock() {
        return this.baseBlock;
    }

    public BlockState pointedBlock() {
        return this.pointedBlock;
    }

    public HolderSet<Block> replaceableBlocks() {
        return this.replaceableBlocks;
    }

    public int floorToCeilingSearchRange() {
        return this.floorToCeilingSearchRange;
    }

    public IntProvider height() {
        return this.height;
    }

    public IntProvider radius() {
        return this.radius;
    }

    public int maxStalagmiteStalactiteHeightDiff() {
        return this.maxStalagmiteStalactiteHeightDiff;
    }

    public int heightDeviation() {
        return this.heightDeviation;
    }

    public IntProvider speleothemBlockLayerThickness() {
        return this.speleothemBlockLayerThickness;
    }

    public FloatProvider density() {
        return this.density;
    }

    public FloatProvider wetness() {
        return this.wetness;
    }

    public float chanceOfSpeleothemAtMaxDistanceFromCenter() {
        return this.chanceOfSpeleothemAtMaxDistanceFromCenter;
    }

    public int maxDistanceFromEdgeAffectingChanceOfSpeleothem() {
        return this.maxDistanceFromEdgeAffectingChanceOfSpeleothem;
    }

    public int maxDistanceFromCenterAffectingHeightBias() {
        return this.maxDistanceFromCenterAffectingHeightBias;
    }

    public PlacementOptions placementOptions() {
        return this.placementOptions;
    }

    public SpeleothemClusterFeature(final BlockState baseBlock, final BlockState pointedBlock, final HolderSet<Block> replaceableBlocks, final int floorToCeilingSearchRange, final IntProvider height, final IntProvider radius, final int maxStalagmiteStalactiteHeightDiff, final int heightDeviation, final IntProvider speleothemBlockLayerThickness, final FloatProvider density, final FloatProvider wetness, final float chanceOfSpeleothemAtMaxDistanceFromCenter, final int maxDistanceFromEdgeAffectingChanceOfSpeleothem, final int maxDistanceFromCenterAffectingHeightBias) {
        this(baseBlock, pointedBlock, replaceableBlocks, floorToCeilingSearchRange, height, radius, maxStalagmiteStalactiteHeightDiff, heightDeviation, speleothemBlockLayerThickness, density, wetness, chanceOfSpeleothemAtMaxDistanceFromCenter, maxDistanceFromEdgeAffectingChanceOfSpeleothem, maxDistanceFromCenterAffectingHeightBias, PlacementOptions.DEFAULT);
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<SpeleothemClusterFeature> codec() {
        return CODEC;
    }

    private boolean canPlaceAt(final BlockState state, final boolean allowWaterPlacement) {
        return allowWaterPlacement ? SpeleothemUtils.isEmptyOrWater(state) : state.isAir();
    }

    private int getAvailableSpeleothemHeight(final WorldGenLevel level, final BlockPos basePos, final Direction direction, final int desiredHeight, final Predicate<BlockState> canPlace) {
        BlockPos pos = basePos;
        int availableHeight = 0;
        while (availableHeight < desiredHeight && canPlace.test(level.getBlockState(pos))) {
            availableHeight++;
            pos = pos.relative(direction);
        }
        return availableHeight;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        if (!SpeleothemUtils.isEmptyOrWater(level, origin)) {
            return false;
        }
        int height = this.height.sample(random);
        float wetness = this.wetness.sample(random);
        float density = this.density.sample(random);
        int xRadius = this.radius.sample(random);
        int zRadius = this.radius.sample(random);
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dz = -zRadius; dz <= zRadius; dz++) {
                double chanceOfStalagmiteOrStalactite = getChanceOfStalagmiteOrStalactite(xRadius, zRadius, dx, dz);
                BlockPos pos = origin.offset(dx, 0, dz);
                placeColumn(level, random, pos, dx, dz, wetness, chanceOfStalagmiteOrStalactite, height, density);
            }
        }
        return true;
    }

    private void placeColumn(final WorldGenLevel level, final RandomSource random, final BlockPos pos, final int dx, final int dz, final float chanceOfWater, final double chanceOfStalagmiteOrStalactite, final int clusterHeight, final float density) {
        Column column;
        int stalactiteHeight;
        int stalagmiteHeight;
        int actualStalactiteHeight;
        int actualStalagmiteHeight;
        Predicate<BlockState> canPlace = state -> {
            return canPlaceAt(state, placementOptions().allowWaterPlacement);
        };
        Optional<Column> baseColumn = Column.scan(level, pos, this.floorToCeilingSearchRange, canPlace, SpeleothemUtils::isNeitherEmptyNorWater);
        if (baseColumn.isEmpty()) {
            return;
        }
        Column scannedColumn = baseColumn.get();
        Column placementColumn = filterPlacementColumn(scannedColumn);
        OptionalInt ceiling = placementColumn.getCeiling();
        OptionalInt baseFloor = placementColumn.getFloor();
        if (ceiling.isEmpty() && baseFloor.isEmpty()) {
            return;
        }
        boolean wantPool = random.nextFloat() < chanceOfWater;
        if (wantPool && baseFloor.isPresent() && canPlacePool(level, pos.atY(baseFloor.getAsInt()))) {
            int baseFloorY = baseFloor.getAsInt();
            column = placementColumn.withFloor(OptionalInt.of(baseFloorY - 1));
            level.setBlock(pos.atY(baseFloorY), Blocks.WATER.defaultBlockState(), 2);
        } else {
            column = placementColumn;
        }
        OptionalInt floor = column.getFloor();
        boolean wantStalactite = random.nextDouble() < chanceOfStalagmiteOrStalactite;
        if (ceiling.isPresent() && wantStalactite && !isLava(level, pos.atY(ceiling.getAsInt()))) {
            int ceilingThickness = this.speleothemBlockLayerThickness.sample(random);
            replaceBlocksWithBaseBlocks(level, pos.atY(ceiling.getAsInt()), ceilingThickness, Direction.UP);
            int maxHeightForThisColumn = getMaxHeightForThisColumn(scannedColumn, clusterHeight);
            if (placementOptions().placementMode == PlacementMode.FLOOR_AND_CEILING && floor.isPresent()) {
                maxHeightForThisColumn = Math.min(clusterHeight, ceiling.getAsInt() - floor.getAsInt());
            }
            stalactiteHeight = getSpeleothemHeight(random, dx, dz, density, maxHeightForThisColumn);
        } else {
            stalactiteHeight = 0;
        }
        boolean wantStalagmite = random.nextDouble() < chanceOfStalagmiteOrStalactite;
        if (floor.isPresent() && wantStalagmite && !isLava(level, pos.atY(floor.getAsInt()))) {
            int floorThickness = this.speleothemBlockLayerThickness.sample(random);
            replaceBlocksWithBaseBlocks(level, pos.atY(floor.getAsInt()), floorThickness, Direction.DOWN);
            if (ceiling.isPresent()) {
                stalagmiteHeight = Math.max(0, stalactiteHeight + Mth.randomBetweenInclusive(random, -this.maxStalagmiteStalactiteHeightDiff, this.maxStalagmiteStalactiteHeightDiff));
            } else {
                stalagmiteHeight = getSpeleothemHeight(random, dx, dz, density, getMaxHeightForThisColumn(scannedColumn, clusterHeight));
            }
        } else {
            stalagmiteHeight = 0;
        }
        if (ceiling.isPresent() && floor.isPresent() && ceiling.getAsInt() - stalactiteHeight <= floor.getAsInt() + stalagmiteHeight) {
            int floorY = floor.getAsInt();
            int ceilingY = ceiling.getAsInt();
            int lowestStalactiteBottom = Math.max(ceilingY - stalactiteHeight, floorY + 1);
            int highestStalagmiteTop = Math.min(floorY + stalagmiteHeight, ceilingY - 1);
            int actualStalactiteBottom = Mth.randomBetweenInclusive(random, lowestStalactiteBottom, highestStalagmiteTop + 1);
            int actualStalagmiteTop = actualStalactiteBottom - 1;
            actualStalactiteHeight = ceilingY - actualStalactiteBottom;
            actualStalagmiteHeight = actualStalagmiteTop - floorY;
        } else {
            actualStalactiteHeight = stalactiteHeight;
            actualStalagmiteHeight = stalagmiteHeight;
        }
        if (ceiling.isPresent()) {
            actualStalactiteHeight = getAvailableSpeleothemHeight(level, pos.atY(ceiling.getAsInt() - 1), Direction.DOWN, actualStalactiteHeight, canPlace);
        }
        if (floor.isPresent()) {
            actualStalagmiteHeight = getAvailableSpeleothemHeight(level, pos.atY(floor.getAsInt() + 1), Direction.UP, actualStalagmiteHeight, canPlace);
        }
        boolean mergeTips = random.nextBoolean() && actualStalactiteHeight > 0 && actualStalagmiteHeight > 0 && column.getHeight().isPresent() && actualStalactiteHeight + actualStalagmiteHeight == column.getHeight().getAsInt();
        if (ceiling.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, pos.atY(ceiling.getAsInt() - 1), Direction.DOWN, actualStalactiteHeight, mergeTips, this.baseBlock.getBlock(), this.pointedBlock.getBlock(), this.replaceableBlocks, placementOptions().baseBlockTransformer);
        }
        if (floor.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, pos.atY(floor.getAsInt() + 1), Direction.UP, actualStalagmiteHeight, mergeTips, this.baseBlock.getBlock(), this.pointedBlock.getBlock(), this.replaceableBlocks, placementOptions().baseBlockTransformer);
        }
    }

    Column filterPlacementColumn(final Column scannedColumn) {
        OptionalInt floor = placementOptions().placementMode != PlacementMode.CEILING_ONLY ? scannedColumn.getFloor() : OptionalInt.empty();
        OptionalInt ceiling = placementOptions().placementMode != PlacementMode.FLOOR_ONLY ? scannedColumn.getCeiling() : OptionalInt.empty();
        return Column.create(floor, ceiling);
    }

    int getMaxHeightForThisColumn(final Column scannedColumn, final int clusterHeight) {
        if (placementOptions().placementMode != PlacementMode.FLOOR_AND_CEILING && scannedColumn.getHeight().isPresent()) {
            return Math.min(clusterHeight, scannedColumn.getHeight().getAsInt());
        }
        return clusterHeight;
    }

    private boolean isLava(final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos).is((BlockState) Blocks.LAVA);
    }

    private int getSpeleothemHeight(final RandomSource random, final int dx, final int dz, final float density, final int maxHeight) {
        if (random.nextFloat() > density) {
            return 0;
        }
        int distanceFromCenter = Math.abs(dx) + Math.abs(dz);
        float heightMean = (float) Mth.clampedMap(distanceFromCenter, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.maxDistanceFromCenterAffectingHeightBias, maxHeight / 2.0d, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        return (int) randomBetweenBiased(random, 0.0f, maxHeight, heightMean, this.heightDeviation);
    }

    private boolean canPlacePool(final WorldGenLevel level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is((BlockState) Blocks.WATER) || state.is((BlockState) this.baseBlock.getBlock()) || state.is((BlockState) this.pointedBlock.getBlock()) || level.getBlockState(pos.above()).getFluidState().is((TagKey) FluidTags.WATER)) {
            return false;
        }
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (!canBeAdjacentToWater(level, pos.relative(direction))) {
                return false;
            }
        }
        return canBeAdjacentToWater(level, pos.below());
    }

    private boolean canBeAdjacentToWater(final LevelAccessor level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is((TagKey) BlockTags.BASE_STONE_OVERWORLD) || state.getFluidState().is((TagKey) FluidTags.WATER);
    }

    private void replaceBlocksWithBaseBlocks(final WorldGenLevel level, final BlockPos firstPos, final int maxCount, final Direction direction) {
        BlockPos.MutableBlockPos pos = firstPos.mutable();
        for (int i = 0; i < maxCount && SpeleothemUtils.placeBaseBlockIfPossible(level, pos, this.baseBlock.getBlock(), this.replaceableBlocks); i++) {
            pos.move(direction);
        }
    }

    private double getChanceOfStalagmiteOrStalactite(final int xRadius, final int zRadius, final int dx, final int dz) {
        int xDistanceFromEdge = xRadius - Math.abs(dx);
        int zDistanceFromEdge = zRadius - Math.abs(dz);
        int distanceFromEdge = Math.min(xDistanceFromEdge, zDistanceFromEdge);
        return Mth.clampedMap(distanceFromEdge, 0.0f, this.maxDistanceFromEdgeAffectingChanceOfSpeleothem, this.chanceOfSpeleothemAtMaxDistanceFromCenter, 1.0f);
    }

    private static float randomBetweenBiased(final RandomSource random, final float min, final float maxExclusive, final float mean, final float deviation) {
        return ClampedNormalFloat.sample(random, mean, deviation, min, maxExclusive);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/SpeleothemClusterFeature$PlacementMode.class */
    public enum PlacementMode implements StringRepresentable {
        FLOOR_AND_CEILING("floor_and_ceiling"),
        FLOOR_ONLY("floor_only"),
        CEILING_ONLY("ceiling_only");
        
        public static final Codec<PlacementMode> CODEC = StringRepresentable.fromEnum(PlacementMode::values);
        private final String name;

        PlacementMode(final String name) {
            this.name = name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/SpeleothemClusterFeature$PlacementOptions.class */
    public static final class PlacementOptions extends Record {
        private final PlacementMode placementMode;
        private final SpeleothemUtils.BaseBlockTransformer baseBlockTransformer;
        private final boolean allowWaterPlacement;
        public static final PlacementOptions DEFAULT = new PlacementOptions(PlacementMode.FLOOR_AND_CEILING, SpeleothemUtils.BaseBlockTransformer.NONE, true);
        public static final Codec<PlacementOptions> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(PlacementMode.CODEC.fieldOf("placement_mode").forGetter((v0) -> {
                return v0.placementMode();
            }), SpeleothemUtils.BaseBlockTransformer.CODEC.fieldOf("base_block_transformer").forGetter((v0) -> {
                return v0.baseBlockTransformer();
            }), Codec.BOOL.fieldOf("allow_water_placement").forGetter((v0) -> {
                return v0.allowWaterPlacement();
            })).apply(i, (v1, v2, v3) -> {
                return new PlacementOptions(v1, v2, v3);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.feature.SpeleothemClusterFeature.PlacementOptions.equals(java.lang.Object):boolean");
        }

        public PlacementOptions(PlacementMode placementMode, SpeleothemUtils.BaseBlockTransformer baseBlockTransformer, boolean allowWaterPlacement) {
            this.placementMode = placementMode;
            this.baseBlockTransformer = baseBlockTransformer;
            this.allowWaterPlacement = allowWaterPlacement;
        }

        public PlacementMode placementMode() {
            return this.placementMode;
        }

        public SpeleothemUtils.BaseBlockTransformer baseBlockTransformer() {
            return this.baseBlockTransformer;
        }

        public boolean allowWaterPlacement() {
            return this.allowWaterPlacement;
        }
    }
}
