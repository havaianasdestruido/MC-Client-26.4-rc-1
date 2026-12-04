package net.minecraft.world.level.levelgen.blending;

import com.google.common.primitives.Floats;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.CompositeDirection;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeChunk;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/BlendingData.class */
public class BlendingData {
    private static final float BLENDING_DENSITY_FACTOR = 0.1f;
    protected static final int CELL_WIDTH = 4;
    protected static final int CELL_HEIGHT = 8;
    protected static final int CELL_RATIO = 2;
    private static final float SOLID_DENSITY = 1.0f;
    private static final float AIR_DENSITY = -1.0f;
    private static final int CELLS_PER_SECTION_Y = 2;
    private final LevelHeightAccessor areaWithOldGeneration;
    protected static final float NO_VALUE = Float.MAX_VALUE;
    private boolean hasCalculatedData;
    private final float[] heights;
    private final List<List<Holder<Biome>>> biomes;
    private final transient float[][] densities = new float[CELL_COLUMN_COUNT];
    private static final int QUARTS_PER_SECTION = QuartPos.fromBlock(16);
    private static final int CELL_HORIZONTAL_MAX_INDEX_INSIDE = QUARTS_PER_SECTION - 1;
    private static final int CELL_HORIZONTAL_MAX_INDEX_OUTSIDE = QUARTS_PER_SECTION;
    private static final int CELL_COLUMN_INSIDE_COUNT = (2 * CELL_HORIZONTAL_MAX_INDEX_INSIDE) + 1;
    private static final int CELL_COLUMN_OUTSIDE_COUNT = (2 * CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) + 1;
    private static final int CELL_COLUMN_COUNT = CELL_COLUMN_INSIDE_COUNT + CELL_COLUMN_OUTSIDE_COUNT;
    private static final List<Block> SURFACE_BLOCKS = List.of((Object[]) new Block[]{Blocks.PODZOL, Blocks.GRAVEL, Blocks.GRASS_BLOCK, Blocks.STONE, Blocks.COARSE_DIRT, Blocks.SAND, Blocks.RED_SAND, Blocks.MYCELIUM, Blocks.SNOW_BLOCK, Blocks.TERRACOTTA, Blocks.DIRT});

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/BlendingData$BiomeConsumer.class */
    public interface BiomeConsumer {
        void consume(final int cellX, final int cellZ, final Holder<Biome> biome);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/BlendingData$DensityConsumer.class */
    public interface DensityConsumer {
        void consume(final int cellX, final int cellY, final int cellZ, final float density);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/BlendingData$HeightConsumer.class */
    public interface HeightConsumer {
        void consume(final int cellX, final int cellZ, final float height);
    }

    /* JADX WARN: Type inference failed for: r1v4, types: [float[], float[][]] */
    private BlendingData(final int minSection, final int maxSection, final Optional<float[]> heights) {
        this.heights = heights.orElseGet(() -> {
            return (float[]) Util.make(new float[CELL_COLUMN_COUNT], i -> {
                Arrays.fill(i, (float) NO_VALUE);
            });
        });
        ObjectArrayList<List<Holder<Biome>>> biomes = new ObjectArrayList<>(CELL_COLUMN_COUNT);
        biomes.size(CELL_COLUMN_COUNT);
        this.biomes = biomes;
        int minY = SectionPos.sectionToBlockCoord(minSection);
        int height = SectionPos.sectionToBlockCoord(maxSection) - minY;
        this.areaWithOldGeneration = LevelHeightAccessor.create(minY, height);
    }

    public static BlendingData unpack(final Packed packed) {
        if (packed == null) {
            return null;
        }
        return new BlendingData(packed.minSection(), packed.maxSection(), packed.heights());
    }

    public Packed pack() {
        boolean hasHeight = false;
        float[] fArr = this.heights;
        int length = fArr.length;
        int i = 0;
        while (true) {
            if (i >= length) {
                break;
            }
            float height = fArr[i];
            if (height == NO_VALUE) {
                i++;
            } else {
                hasHeight = true;
                break;
            }
        }
        return new Packed(this.areaWithOldGeneration.getMinSectionY(), this.areaWithOldGeneration.getMaxSectionY() + 1, hasHeight ? Optional.of(FloatArrays.copy(this.heights)) : Optional.empty());
    }

    public static BlendingData getOrUpdateBlendingData(final WorldGenRegion region, final int chunkX, final int chunkZ) {
        ChunkAccess chunk = region.getChunk(chunkX, chunkZ);
        BlendingData blendingData = chunk.getBlendingData();
        if (blendingData == null || chunk.getHighestGeneratedStatus().isBefore(ChunkStatus.NOISE_BIOMES)) {
            return null;
        }
        blendingData.calculateData(chunk, sideByGenerationAge(region, chunkX, chunkZ, false));
        return blendingData;
    }

    public static Set<CompositeDirection.Direction8> sideByGenerationAge(final WorldGenLevel region, final int chunkX, final int chunkZ, final boolean wantedOldGen) {
        CompositeDirection.Direction8[] values;
        Set<CompositeDirection.Direction8> sides = EnumSet.noneOf(CompositeDirection.Direction8.class);
        for (CompositeDirection.Direction8 direction8 : CompositeDirection.Direction8.values()) {
            int testChunkX = chunkX + direction8.getStepX();
            int testChunkZ = chunkZ + direction8.getStepZ();
            if (region.getChunk(testChunkX, testChunkZ).isOldNoiseGeneration() == wantedOldGen) {
                sides.add(direction8);
            }
        }
        return sides;
    }

    private void calculateData(final ChunkAccess chunk, final Set<CompositeDirection.Direction8> newSides) {
        if (this.hasCalculatedData) {
            return;
        }
        if (newSides.contains(CompositeDirection.Direction8.NORTH) || newSides.contains(CompositeDirection.Direction8.WEST) || newSides.contains(CompositeDirection.Direction8.NORTH_WEST)) {
            addValuesForColumn(getInsideIndex(0, 0), chunk, 0, 0);
        }
        if (newSides.contains(CompositeDirection.Direction8.NORTH)) {
            for (int i = 1; i < QUARTS_PER_SECTION; i++) {
                addValuesForColumn(getInsideIndex(i, 0), chunk, 4 * i, 0);
            }
        }
        if (newSides.contains(CompositeDirection.Direction8.WEST)) {
            for (int i2 = 1; i2 < QUARTS_PER_SECTION; i2++) {
                addValuesForColumn(getInsideIndex(0, i2), chunk, 0, 4 * i2);
            }
        }
        if (newSides.contains(CompositeDirection.Direction8.EAST)) {
            for (int i3 = 1; i3 < QUARTS_PER_SECTION; i3++) {
                addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, i3), chunk, 15, 4 * i3);
            }
        }
        if (newSides.contains(CompositeDirection.Direction8.SOUTH)) {
            for (int i4 = 0; i4 < QUARTS_PER_SECTION; i4++) {
                addValuesForColumn(getOutsideIndex(i4, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunk, 4 * i4, 15);
            }
        }
        if (newSides.contains(CompositeDirection.Direction8.EAST) && newSides.contains(CompositeDirection.Direction8.NORTH_EAST)) {
            addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, 0), chunk, 15, 0);
        }
        if (newSides.contains(CompositeDirection.Direction8.EAST) && newSides.contains(CompositeDirection.Direction8.SOUTH) && newSides.contains(CompositeDirection.Direction8.SOUTH_EAST)) {
            addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunk, 15, 15);
        }
        this.hasCalculatedData = true;
    }

    private void addValuesForColumn(final int index, final ChunkAccess chunk, final int blockX, final int blockZ) {
        if (this.heights[index] == NO_VALUE) {
            this.heights[index] = getHeightAtXZ(chunk, blockX, blockZ);
        }
        this.densities[index] = getDensityColumn(chunk, blockX, blockZ, Mth.floor(this.heights[index]));
        this.biomes.set(index, getBiomeColumn(chunk, blockX, blockZ));
    }

    private int getHeightAtXZ(final ChunkAccess chunk, final int blockX, final int blockZ) {
        int height;
        if (chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)) {
            height = Math.min(chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, blockX, blockZ), this.areaWithOldGeneration.getMaxY());
        } else {
            height = this.areaWithOldGeneration.getMaxY();
        }
        int minY = this.areaWithOldGeneration.getMinY();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(blockX, height, blockZ);
        while (pos.getY() > minY) {
            if (SURFACE_BLOCKS.contains(chunk.getBlockState(pos).getBlock())) {
                return pos.getY();
            }
            pos.move(Direction.DOWN);
        }
        return minY;
    }

    private static float read1(final ChunkAccess chunk, final BlockPos.MutableBlockPos pos) {
        return isGround(chunk, pos.move(Direction.DOWN)) ? 1.0f : -1.0f;
    }

    private static float read7(final ChunkAccess chunk, final BlockPos.MutableBlockPos pos) {
        float sum = 0.0f;
        for (int i = 0; i < 7; i++) {
            sum += read1(chunk, pos);
        }
        return sum;
    }

    private float[] getDensityColumn(final ChunkAccess chunk, final int x, final int z, final int height) {
        float[] densities = new float[cellCountPerColumn()];
        Arrays.fill(densities, -1.0f);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, this.areaWithOldGeneration.getMaxY() + 1, z);
        float last7 = read7(chunk, pos);
        for (int cellIndex = densities.length - 2; cellIndex >= 0; cellIndex--) {
            float one = read1(chunk, pos);
            float current7 = read7(chunk, pos);
            densities[cellIndex] = ((last7 + one) + current7) / 15.0f;
            last7 = current7;
        }
        int highestCellWithSurfaceIndex = getCellYIndex(Mth.floorDiv(height, 8));
        if (highestCellWithSurfaceIndex >= 0 && highestCellWithSurfaceIndex < densities.length - 1) {
            float inCellIndex = ((height + 0.5f) % 8.0f) / 8.0f;
            float amplitudeAboveToMakeSurfaceBeAtHeight = (1.0f - inCellIndex) / inCellIndex;
            float max = Math.max(amplitudeAboveToMakeSurfaceBeAtHeight, 1.0f) * 0.25f;
            densities[highestCellWithSurfaceIndex + 1] = (-amplitudeAboveToMakeSurfaceBeAtHeight) / max;
            densities[highestCellWithSurfaceIndex] = 1.0f / max;
        }
        return densities;
    }

    private List<Holder<Biome>> getBiomeColumn(final ChunkAccess chunk, final int blockX, final int blockZ) {
        NoiseBiomeChunk noiseBiomeChunk;
        Holder<Biome> biome;
        ObjectArrayList<Holder<Biome>> biomes = new ObjectArrayList<>(quartCountPerColumn());
        biomes.size(quartCountPerColumn());
        if (chunk instanceof ProtoChunk) {
            ProtoChunk protoChunk = (ProtoChunk) chunk;
            noiseBiomeChunk = protoChunk.getNoiseBiomeChunk();
        } else {
            noiseBiomeChunk = null;
        }
        for (int quartIndex = 0; quartIndex < biomes.size(); quartIndex++) {
            int quartY = quartIndex + QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());
            if (noiseBiomeChunk != null) {
                biome = noiseBiomeChunk.getNoiseBiome(QuartPos.fromBlock(blockX), quartY, QuartPos.fromBlock(blockZ));
            } else {
                biome = chunk.getBiome(blockX + 2, QuartPos.toBlock(quartY) + 2, blockZ + 2);
            }
            Holder<Biome> biome2 = biome;
            biomes.set(quartIndex, biome2);
        }
        return biomes;
    }

    private static boolean isGround(final ChunkAccess chunk, final BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        if (state.isAir() || state.is((TagKey) BlockTags.LEAVES) || state.is((TagKey) BlockTags.LOGS) || state.is((BlockState) Blocks.BROWN_MUSHROOM_BLOCK) || state.is((BlockState) Blocks.RED_MUSHROOM_BLOCK) || state.getCollisionShape(chunk, pos).isEmpty()) {
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getHeight(final int cellX, final int cellY, final int cellZ) {
        if (cellX == CELL_HORIZONTAL_MAX_INDEX_OUTSIDE || cellZ == CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return this.heights[getOutsideIndex(cellX, cellZ)];
        }
        if (cellX == 0 || cellZ == 0) {
            return this.heights[getInsideIndex(cellX, cellZ)];
        }
        return NO_VALUE;
    }

    private float getDensity(final float[] densityColumn, final int cellY) {
        if (densityColumn == null) {
            return NO_VALUE;
        }
        int yIndex = getCellYIndex(cellY);
        if (yIndex < 0 || yIndex >= densityColumn.length) {
            return NO_VALUE;
        }
        return densityColumn[yIndex] * 0.1f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getDensity(final int cellX, final int cellY, final int cellZ) {
        if (cellY == getMinY()) {
            return 0.1f;
        }
        if (cellX == CELL_HORIZONTAL_MAX_INDEX_OUTSIDE || cellZ == CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return getDensity(this.densities[getOutsideIndex(cellX, cellZ)], cellY);
        }
        if (cellX == 0 || cellZ == 0) {
            return getDensity(this.densities[getInsideIndex(cellX, cellZ)], cellY);
        }
        return NO_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void iterateBiomes(final int minCellX, final int quartY, final int minCellZ, final BiomeConsumer biomeConsumer) {
        Holder<Biome> value;
        if (quartY < QuartPos.fromBlock(this.areaWithOldGeneration.getMinY()) || quartY > QuartPos.fromBlock(this.areaWithOldGeneration.getMaxY())) {
            return;
        }
        int quartIndex = quartY - QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());
        for (int i = 0; i < this.biomes.size(); i++) {
            List<Holder<Biome>> biomeCell = this.biomes.get(i);
            if (biomeCell != null && (value = biomeCell.get(quartIndex)) != null) {
                biomeConsumer.consume(minCellX + getX(i), minCellZ + getZ(i), value);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void iterateHeights(final int minCellX, final int minCellZ, final HeightConsumer heightConsumer) {
        for (int i = 0; i < this.heights.length; i++) {
            float value = this.heights[i];
            if (value != NO_VALUE) {
                heightConsumer.consume(minCellX + getX(i), minCellZ + getZ(i), value);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void iterateDensities(final int minCellX, final int minCellZ, final int fromCellY, final int toCellY, final DensityConsumer densityConsumer) {
        int minCellY = getColumnMinY();
        int minYIndex = Math.max(0, fromCellY - minCellY);
        int maxYIndex = Math.min(cellCountPerColumn(), toCellY - minCellY);
        for (int i = 0; i < this.densities.length; i++) {
            float[] densityColumn = this.densities[i];
            if (densityColumn != null) {
                int testCellX = minCellX + getX(i);
                int testCellZ = minCellZ + getZ(i);
                for (int yIndex = minYIndex; yIndex < maxYIndex; yIndex++) {
                    densityConsumer.consume(testCellX, yIndex + minCellY, testCellZ, densityColumn[yIndex] * 0.1f);
                }
            }
        }
    }

    private int cellCountPerColumn() {
        return this.areaWithOldGeneration.getSectionsCount() * 2;
    }

    private int quartCountPerColumn() {
        return QuartPos.fromSection(this.areaWithOldGeneration.getSectionsCount());
    }

    private int getColumnMinY() {
        return getMinY() + 1;
    }

    private int getMinY() {
        return this.areaWithOldGeneration.getMinSectionY() * 2;
    }

    private int getCellYIndex(final int cellY) {
        return cellY - getColumnMinY();
    }

    private static int getInsideIndex(final int x, final int z) {
        return (CELL_HORIZONTAL_MAX_INDEX_INSIDE - x) + z;
    }

    private static int getOutsideIndex(final int x, final int z) {
        return ((CELL_COLUMN_INSIDE_COUNT + x) + CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) - z;
    }

    private static int getX(final int index) {
        if (index < CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_INSIDE - index);
        }
        int offsetIndex = index - CELL_COLUMN_INSIDE_COUNT;
        return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - offsetIndex);
    }

    private static int getZ(final int index) {
        if (index < CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(index - CELL_HORIZONTAL_MAX_INDEX_INSIDE);
        }
        int offsetIndex = index - CELL_COLUMN_INSIDE_COUNT;
        return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(offsetIndex - CELL_HORIZONTAL_MAX_INDEX_OUTSIDE);
    }

    private static int zeroIfNegative(final int value) {
        return value & ((value >> 31) ^ (-1));
    }

    public LevelHeightAccessor getAreaWithOldGeneration() {
        return this.areaWithOldGeneration;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/BlendingData$Packed.class */
    public static final class Packed extends Record {
        private final int minSection;
        private final int maxSection;
        private final Optional<float[]> heights;
        private static final Codec<float[]> FLOAT_ARRAY_CODEC = Codec.FLOAT.listOf().xmap((v0) -> {
            return Floats.toArray(v0);
        }, Floats::asList);
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.INT.fieldOf("min_section").forGetter((v0) -> {
                return v0.minSection();
            }), Codec.INT.fieldOf("max_section").forGetter((v0) -> {
                return v0.maxSection();
            }), FLOAT_ARRAY_CODEC.lenientOptionalFieldOf("heights").forGetter((v0) -> {
                return v0.heights();
            })).apply(i, (v1, v2, v3) -> {
                return new Packed(v1, v2, v3);
            });
        }).validate(Packed::validateArraySize);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.BlendingData.Packed.equals(java.lang.Object):boolean");
        }

        public Packed(int minSection, int maxSection, Optional<float[]> heights) {
            this.minSection = minSection;
            this.maxSection = maxSection;
            this.heights = heights;
        }

        public int minSection() {
            return this.minSection;
        }

        public int maxSection() {
            return this.maxSection;
        }

        public Optional<float[]> heights() {
            return this.heights;
        }

        private static DataResult<Packed> validateArraySize(final Packed blendingData) {
            if (blendingData.heights.isPresent() && blendingData.heights.get().length != BlendingData.CELL_COLUMN_COUNT) {
                return DataResult.error(() -> {
                    return "heights has to be of length " + BlendingData.CELL_COLUMN_COUNT;
                });
            }
            return DataResult.success(blendingData);
        }
    }
}
