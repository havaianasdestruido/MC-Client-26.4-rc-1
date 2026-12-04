package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.CompositeDirection;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/Blender.class */
public class Blender {
    private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0d;
    private final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData;
    private final Long2ObjectOpenHashMap<BlendingData> densityBlendingData;
    private final CarvingMask.Filter carvingFilter;
    public static final ContextKey<Blender> CONTEXT_KEY = ContextKey.vanilla("blender");
    public static final ContextKey<DensitySampler> ALPHA_KEY = ContextKey.vanilla("blender/alpha");
    public static final ContextKey<DensitySampler> OFFSET_KEY = ContextKey.vanilla("blender/offset");
    private static final Blender EMPTY = new Blender(new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap(), null) { // from class: net.minecraft.world.level.levelgen.blending.Blender.1
        @Override // net.minecraft.world.level.levelgen.blending.Blender
        protected BlendingOutput blendOffsetAndFactor(final int blockX, final int blockZ) {
            return new BlendingOutput(1.0f, 0.0f);
        }

        @Override // net.minecraft.world.level.levelgen.blending.Blender
        public float blendDensity(final int blockX, final int blockY, final int blockZ, final float noiseValue) {
            return noiseValue;
        }

        @Override // net.minecraft.world.level.levelgen.blending.Blender
        public NoiseBiomeResolver getBiomeResolver(final NoiseBiomeResolver noiseBiomeResolver) {
            return noiseBiomeResolver;
        }
    };
    private static final Noise SHIFT_NOISE = NoiseData.DEFAULT_SHIFT.create(new XoroshiroRandomSource(42));
    private static final int HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
    private static final int HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(HEIGHT_BLENDING_RANGE_CELLS + 3);
    private static final int DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/Blender$CellValueGetter.class */
    public interface CellValueGetter {
        float get(BlendingData data, int cellX, int cellY, int cellZ);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/Blender$DistanceGetter.class */
    public interface DistanceGetter {
        double getDistance(double x, double y, double z);
    }

    public static Blender empty() {
        return EMPTY;
    }

    public static Blender of(final WorldGenRegion region) {
        int chunkX;
        int chunkZ;
        BlendingData blendingData;
        if (SharedConstants.DEBUG_DISABLE_BLENDING || region == null) {
            return EMPTY;
        }
        ChunkPos centerPos = region.getCenter();
        if (!region.isOldChunkAround(centerPos, HEIGHT_BLENDING_RANGE_CHUNKS)) {
            return EMPTY;
        }
        Long2ObjectOpenHashMap<BlendingData> heightAndBiomeData = new Long2ObjectOpenHashMap<>();
        Long2ObjectOpenHashMap<BlendingData> densityData = new Long2ObjectOpenHashMap<>();
        int maxDistSq = Mth.square(HEIGHT_BLENDING_RANGE_CHUNKS + 1);
        for (int dx = -HEIGHT_BLENDING_RANGE_CHUNKS; dx <= HEIGHT_BLENDING_RANGE_CHUNKS; dx++) {
            for (int dz = -HEIGHT_BLENDING_RANGE_CHUNKS; dz <= HEIGHT_BLENDING_RANGE_CHUNKS; dz++) {
                if ((dx * dx) + (dz * dz) <= maxDistSq && (blendingData = BlendingData.getOrUpdateBlendingData(region, (chunkX = centerPos.x() + dx), (chunkZ = centerPos.z() + dz))) != null) {
                    heightAndBiomeData.put(ChunkPos.pack(chunkX, chunkZ), blendingData);
                    if (dx >= (-DENSITY_BLENDING_RANGE_CHUNKS) && dx <= DENSITY_BLENDING_RANGE_CHUNKS && dz >= (-DENSITY_BLENDING_RANGE_CHUNKS) && dz <= DENSITY_BLENDING_RANGE_CHUNKS) {
                        densityData.put(ChunkPos.pack(chunkX, chunkZ), blendingData);
                    }
                }
            }
        }
        ChunkAccess centerChunk = region.getChunk(centerPos.x(), centerPos.z());
        CarvingMask.Filter carvingFilter = createAroundOldChunksCarvingMaskFilter(region, centerChunk);
        if (heightAndBiomeData.isEmpty() && densityData.isEmpty() && carvingFilter == null) {
            return EMPTY;
        }
        return new Blender(heightAndBiomeData, densityData, carvingFilter);
    }

    private Blender(final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData, final Long2ObjectOpenHashMap<BlendingData> densityBlendingData, final CarvingMask.Filter carvingFilter) {
        this.heightAndBiomeBlendingData = heightAndBiomeBlendingData;
        this.densityBlendingData = densityBlendingData;
        this.carvingFilter = carvingFilter;
    }

    public boolean isEmpty() {
        return this.heightAndBiomeBlendingData.isEmpty() && this.densityBlendingData.isEmpty() && this.carvingFilter == null;
    }

    public OutputBuffer blendOffsetAndFactor(final DensityVolume volume) {
        int minCellX = QuartPos.fromBlock(volume.minBlockX());
        int minCellZ = QuartPos.fromBlock(volume.minBlockZ());
        int maxCellX = QuartPos.fromBlock(volume.maxBlockX()) + 1;
        int maxCellZ = QuartPos.fromBlock(volume.maxBlockZ()) + 1;
        int cellCountX = (maxCellX - minCellX) + 1;
        int cellCountZ = (maxCellZ - minCellZ) + 1;
        float[] alphas = new float[cellCountX * cellCountZ];
        float[] offsets = new float[cellCountX * cellCountZ];
        for (int cellZ = 0; cellZ < cellCountZ; cellZ++) {
            for (int cellX = 0; cellX < cellCountX; cellX++) {
                int index = cellX + (cellZ * cellCountX);
                BlendingOutput output = blendOffsetAndFactor(QuartPos.toBlock(minCellX + cellX), QuartPos.toBlock(minCellZ + cellZ));
                alphas[index] = output.alpha;
                offsets[index] = output.blendingOffset;
            }
        }
        return new OutputBuffer(this, minCellX, minCellZ, cellCountX, cellCountZ, alphas, offsets);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/Blender$BlendingOutput.class */
    public static final class BlendingOutput extends Record {
        private final float alpha;
        private final float blendingOffset;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.BlendingOutput.equals(java.lang.Object):boolean");
        }

        protected BlendingOutput(float alpha, float blendingOffset) {
            this.alpha = alpha;
            this.blendingOffset = blendingOffset;
        }

        public float alpha() {
            return this.alpha;
        }

        public float blendingOffset() {
            return this.blendingOffset;
        }
    }

    protected BlendingOutput blendOffsetAndFactor(final int blockX, final int blockZ) {
        int cellX = QuartPos.fromBlock(blockX);
        int cellZ = QuartPos.fromBlock(blockZ);
        float fixedHeight = getBlendingDataValue(cellX, 0, cellZ, (v0, v1, v2, v3) -> {
            return v0.getHeight(v1, v2, v3);
        });
        if (fixedHeight != Float.MAX_VALUE) {
            return new BlendingOutput(0.0f, (float) heightToOffset(fixedHeight));
        }
        MutableDouble totalWeight = new MutableDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        MutableDouble weightedHeights = new MutableDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        MutableDouble closestDistance = new MutableDouble(Double.POSITIVE_INFINITY);
        this.heightAndBiomeBlendingData.forEach(chunkPos, blendingData -> {
            blendingData.iterateHeights(QuartPos.fromSection(ChunkPos.getX(chunkPos)), QuartPos.fromSection(ChunkPos.getZ(chunkPos)), testCellX, testCellZ, height -> {
                double distance = Mth.length(cellX - testCellX, cellZ - testCellZ);
                if (distance > HEIGHT_BLENDING_RANGE_CELLS) {
                    return;
                }
                if (distance < closestDistance.doubleValue()) {
                    closestDistance.setValue(distance);
                }
                double weight = 1.0d / (((distance * distance) * distance) * distance);
                weightedHeights.add(height * weight);
                totalWeight.add(weight);
            });
        });
        if (closestDistance.doubleValue() == Double.POSITIVE_INFINITY) {
            return new BlendingOutput(1.0f, 0.0f);
        }
        double averageHeight = weightedHeights.doubleValue() / totalWeight.doubleValue();
        double alpha = Math.clamp(closestDistance.doubleValue() / (HEIGHT_BLENDING_RANGE_CELLS + 1), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        return new BlendingOutput((float) (((3.0d * alpha) * alpha) - (((2.0d * alpha) * alpha) * alpha)), (float) heightToOffset(averageHeight));
    }

    private static double heightToOffset(final double height) {
        double targetY = height + 0.5d;
        double targetYMod = Mth.positiveModulo(targetY, 8.0d);
        return (1.0d * (((32.0d * (targetY - 128.0d)) - ((3.0d * (targetY - 120.0d)) * targetYMod)) + ((3.0d * targetYMod) * targetYMod))) / (128.0d * (32.0d - (3.0d * targetYMod)));
    }

    public float blendDensity(final int blockX, final int blockY, final int blockZ, final float noiseValue) {
        int cellX = QuartPos.fromBlock(blockX);
        int cellY = blockY / 8;
        int cellZ = QuartPos.fromBlock(blockZ);
        float fixedDensity = getBlendingDataValue(cellX, cellY, cellZ, (v0, v1, v2, v3) -> {
            return v0.getDensity(v1, v2, v3);
        });
        if (fixedDensity != Float.MAX_VALUE) {
            return fixedDensity;
        }
        MutableDouble totalWeight = new MutableDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        MutableDouble weightedHeights = new MutableDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        MutableDouble closestDistance = new MutableDouble(Double.POSITIVE_INFINITY);
        this.densityBlendingData.forEach(chunkPos, blendingData -> {
            blendingData.iterateDensities(QuartPos.fromSection(ChunkPos.getX(chunkPos)), QuartPos.fromSection(ChunkPos.getZ(chunkPos)), cellY - 1, cellY + 1, testCellX, testCellY, testCellZ, density -> {
                double distance = Mth.length(cellX - testCellX, (cellY - testCellY) * 2, cellZ - testCellZ);
                if (distance > 2.0d) {
                    return;
                }
                if (distance < closestDistance.doubleValue()) {
                    closestDistance.setValue(distance);
                }
                double weight = 1.0d / (((distance * distance) * distance) * distance);
                weightedHeights.add(density * weight);
                totalWeight.add(weight);
            });
        });
        if (closestDistance.doubleValue() == Double.POSITIVE_INFINITY) {
            return noiseValue;
        }
        double averageDensity = weightedHeights.doubleValue() / totalWeight.doubleValue();
        double alpha = Math.clamp(closestDistance.doubleValue() / 3.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
        return (float) Mth.lerp(alpha, averageDensity, noiseValue);
    }

    private float getBlendingDataValue(final int cellX, final int cellY, final int cellZ, final CellValueGetter cellValueGetter) {
        int chunkX = QuartPos.toSection(cellX);
        int chunkZ = QuartPos.toSection(cellZ);
        boolean minX = (cellX & 3) == 0;
        boolean minZ = (cellZ & 3) == 0;
        float value = getBlendingDataValue(cellValueGetter, chunkX, chunkZ, cellX, cellY, cellZ);
        if (value == Float.MAX_VALUE) {
            if (minX && minZ) {
                value = getBlendingDataValue(cellValueGetter, chunkX - 1, chunkZ - 1, cellX, cellY, cellZ);
            }
            if (value == Float.MAX_VALUE) {
                if (minX) {
                    value = getBlendingDataValue(cellValueGetter, chunkX - 1, chunkZ, cellX, cellY, cellZ);
                }
                if (value == Float.MAX_VALUE && minZ) {
                    value = getBlendingDataValue(cellValueGetter, chunkX, chunkZ - 1, cellX, cellY, cellZ);
                }
            }
        }
        return value;
    }

    private float getBlendingDataValue(final CellValueGetter cellValueGetter, final int chunkX, final int chunkZ, final int cellX, final int cellY, final int cellZ) {
        BlendingData blendingData = (BlendingData) this.heightAndBiomeBlendingData.get(ChunkPos.pack(chunkX, chunkZ));
        if (blendingData != null) {
            return cellValueGetter.get(blendingData, cellX - QuartPos.fromSection(chunkX), cellY, cellZ - QuartPos.fromSection(chunkZ));
        }
        return Float.MAX_VALUE;
    }

    public NoiseBiomeResolver getBiomeResolver(final NoiseBiomeResolver noiseBiomeResolver) {
        return quartX, quartY, quartZ -> {
            Holder<Biome> biome = blendBiome(quartX, quartY, quartZ);
            if (biome == null) {
                return noiseBiomeResolver.getNoiseBiome(quartX, quartY, quartZ);
            }
            return biome;
        };
    }

    private Holder<Biome> blendBiome(final int quartX, final int quartY, final int quartZ) {
        MutableFloat closestDistance = new MutableFloat(Float.POSITIVE_INFINITY);
        MutableObject<Holder<Biome>> closestBiome = new MutableObject<>();
        this.heightAndBiomeBlendingData.forEach(chunkPos, blendingData -> {
            blendingData.iterateBiomes(QuartPos.fromSection(ChunkPos.getX(chunkPos)), quartY, QuartPos.fromSection(ChunkPos.getZ(chunkPos)), testCellX, testCellZ, biome -> {
                float distance = Mth.length(quartX - testCellX, quartZ - testCellZ);
                if (distance <= HEIGHT_BLENDING_RANGE_CELLS && distance < closestDistance.floatValue()) {
                    closestBiome.setValue(biome);
                    closestDistance.setValue(distance);
                }
            });
        });
        if (closestDistance.floatValue() == Float.POSITIVE_INFINITY) {
            return null;
        }
        float shiftNoise = SHIFT_NOISE.get(quartX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, quartZ) * 12.0f;
        float alpha = Math.clamp((closestDistance.floatValue() + shiftNoise) / (HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0f, 1.0f);
        if (alpha > 0.5f) {
            return null;
        }
        return (Holder) closestBiome.get();
    }

    public static void generateBorderTicks(final WorldGenRegion region, final ChunkAccess chunk) {
        if (SharedConstants.DEBUG_DISABLE_BLENDING) {
            return;
        }
        ChunkPos chunkPos = chunk.getPos();
        boolean oldNoiseGeneration = chunk.isOldNoiseGeneration();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos chunkOrigin = new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ());
        BlendingData blendingData = chunk.getBlendingData();
        if (blendingData == null) {
            return;
        }
        int oldMinY = blendingData.getAreaWithOldGeneration().getMinY();
        int oldMaxY = blendingData.getAreaWithOldGeneration().getMaxY();
        if (oldNoiseGeneration) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    generateBorderTick(chunk, pos.setWithOffset(chunkOrigin, x, oldMinY - 1, z));
                    generateBorderTick(chunk, pos.setWithOffset(chunkOrigin, x, oldMinY, z));
                    generateBorderTick(chunk, pos.setWithOffset(chunkOrigin, x, oldMaxY, z));
                    generateBorderTick(chunk, pos.setWithOffset(chunkOrigin, x, oldMaxY + 1, z));
                }
            }
        }
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (region.getChunk(chunkPos.x() + direction.getStepX(), chunkPos.z() + direction.getStepZ()).isOldNoiseGeneration() != oldNoiseGeneration) {
                int minX = direction == Direction.EAST ? 15 : 0;
                int maxX = direction == Direction.WEST ? 0 : 15;
                int minZ = direction == Direction.SOUTH ? 15 : 0;
                int maxZ = direction == Direction.NORTH ? 0 : 15;
                for (int x2 = minX; x2 <= maxX; x2++) {
                    for (int z2 = minZ; z2 <= maxZ; z2++) {
                        int maxY = Math.min(oldMaxY, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x2, z2)) + 1;
                        for (int y = oldMinY; y < maxY; y++) {
                            generateBorderTick(chunk, pos.setWithOffset(chunkOrigin, x2, y, z2));
                        }
                    }
                }
            }
        }
    }

    private static void generateBorderTick(final ChunkAccess chunk, final BlockPos pos) {
        BlockState blockState = chunk.getBlockState(pos);
        if (blockState.is((TagKey) BlockTags.LEAVES)) {
            chunk.markPosForPostProcessing(pos);
        }
        FluidState fluidState = chunk.getFluidState(pos);
        if (!fluidState.isEmpty()) {
            chunk.markPosForPostProcessing(pos);
        }
    }

    public CarvingMask.Filter getCarvingFilter() {
        return this.carvingFilter;
    }

    private static CarvingMask.Filter createAroundOldChunksCarvingMaskFilter(final WorldGenLevel region, final ChunkAccess chunk) {
        CompositeDirection.Direction8[] values;
        ChunkPos chunkPos = chunk.getPos();
        ImmutableMap.Builder<CompositeDirection.Direction8, BlendingData> builder = ImmutableMap.builder();
        for (CompositeDirection.Direction8 direction8 : CompositeDirection.Direction8.values()) {
            int testChunkX = chunkPos.x() + direction8.getStepX();
            int testChunkZ = chunkPos.z() + direction8.getStepZ();
            BlendingData blendingData = region.getChunk(testChunkX, testChunkZ).getBlendingData();
            if (blendingData != null) {
                builder.put(direction8, blendingData);
            }
        }
        ImmutableMap<CompositeDirection.Direction8, BlendingData> oldSidesBlendingData = builder.build();
        BlendingData centerBlendingData = chunk.getBlendingData();
        if (centerBlendingData == null && oldSidesBlendingData.isEmpty()) {
            return null;
        }
        DistanceGetter distanceGetter = makeOldChunkDistanceGetter(centerBlendingData, oldSidesBlendingData);
        return x, y, z -> {
            double shiftedX = x + 0.5d + (SHIFT_NOISE.get(x, y, z) * 4.0f);
            double shiftedY = y + 0.5d + (SHIFT_NOISE.get(y, z, x) * 4.0f);
            double shiftedZ = z + 0.5d + (SHIFT_NOISE.get(z, x, y) * 4.0f);
            return distanceGetter.getDistance(shiftedX, shiftedY, shiftedZ) < 4.0d;
        };
    }

    public static DistanceGetter makeOldChunkDistanceGetter(final BlendingData centerBlendingData, final Map<CompositeDirection.Direction8, BlendingData> oldSidesBlendingData) {
        List<DistanceGetter> distanceGetters = new ArrayList<>();
        if (centerBlendingData != null) {
            distanceGetters.add(makeOffsetOldChunkDistanceGetter(null, centerBlendingData));
        }
        oldSidesBlendingData.forEach(side, blendingData -> {
            distanceGetters.add(makeOffsetOldChunkDistanceGetter(side, blendingData));
        });
        return x, y, z -> {
            double closest = Double.POSITIVE_INFINITY;
            Iterator i$ = distanceGetters.iterator();
            while (i$.hasNext()) {
                DistanceGetter getter = (DistanceGetter) i$.next();
                double distance = getter.getDistance(x, y, z);
                if (distance < closest) {
                    closest = distance;
                }
            }
            return closest;
        };
    }

    private static DistanceGetter makeOffsetOldChunkDistanceGetter(final CompositeDirection.Direction8 offset, final BlendingData blendingData) {
        double offsetX = 0.0d;
        double offsetZ = 0.0d;
        if (offset != null) {
            for (Direction direction : offset.getDirections()) {
                offsetX += direction.getStepX() * 16;
                offsetZ += direction.getStepZ() * 16;
            }
        }
        double finalOffsetX = offsetX;
        double finalOffsetZ = offsetZ;
        double oldChunkYRadius = blendingData.getAreaWithOldGeneration().getHeight() / 2.0d;
        double oldChunkCenterY = blendingData.getAreaWithOldGeneration().getMinY() + oldChunkYRadius;
        return x, y, z -> {
            return distanceToCube((x - 8.0d) - finalOffsetX, y - oldChunkCenterY, (z - 8.0d) - finalOffsetZ, 8.0d, oldChunkYRadius, 8.0d);
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static double distanceToCube(final double x, final double y, final double z, final double radiusX, final double radiusY, final double radiusZ) {
        double deltaX = Math.abs(x) - radiusX;
        double deltaY = Math.abs(y) - radiusY;
        double deltaZ = Math.abs(z) - radiusZ;
        return Mth.length(Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, deltaX), Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, deltaY), Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, deltaZ));
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blending/Blender$OutputBuffer.class */
    public static final class OutputBuffer extends Record {
        private final Blender blender;
        private final int minCellX;
        private final int minCellZ;
        private final int cellCountX;
        private final int cellCountZ;
        private final float[] alphas;
        private final float[] offsets;
        private static final int NO_VALUE = -1;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.equals(java.lang.Object):boolean");
        }

        public OutputBuffer(Blender blender, int minCellX, int minCellZ, int cellCountX, int cellCountZ, float[] alphas, float[] offsets) {
            this.blender = blender;
            this.minCellX = minCellX;
            this.minCellZ = minCellZ;
            this.cellCountX = cellCountX;
            this.cellCountZ = cellCountZ;
            this.alphas = alphas;
            this.offsets = offsets;
        }

        public Blender blender() {
            return this.blender;
        }

        public int minCellX() {
            return this.minCellX;
        }

        public int minCellZ() {
            return this.minCellZ;
        }

        public int cellCountX() {
            return this.cellCountX;
        }

        public int cellCountZ() {
            return this.cellCountZ;
        }

        public float[] alphas() {
            return this.alphas;
        }

        public float[] offsets() {
            return this.offsets;
        }

        public DensitySampler createAlphaSampler() {
            return new DensitySampler(this) { // from class: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.1
                final /* synthetic */ OutputBuffer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
                public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
                    DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
                }

                @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
                public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
                    return this.this$0.getAlpha(blockX, blockZ);
                }
            };
        }

        public DensitySampler createOffsetSampler() {
            return new DensitySampler(this) { // from class: net.minecraft.world.level.levelgen.blending.Blender.OutputBuffer.2
                final /* synthetic */ OutputBuffer this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
                public void sampleVolume(final SamplerContext context, final DensityBuffer outputBuffer, final DensityVolume volume) {
                    DensitySampler.sampleVolumeNaive(context, outputBuffer, volume, this);
                }

                @Override // net.minecraft.world.level.levelgen.densityfunction.DensitySampler
                public float sampleValue(final SamplerContext context, final int blockX, final int blockY, final int blockZ) {
                    return this.this$0.getOffset(blockX, blockZ);
                }
            };
        }

        public float getAlpha(final int blockX, final int blockZ) {
            int index = getIndex(blockX, blockZ);
            if (index == -1) {
                return this.blender.blendOffsetAndFactor(blockX, blockZ).alpha();
            }
            return this.alphas[index];
        }

        public float getOffset(final int blockX, final int blockZ) {
            int index = getIndex(blockX, blockZ);
            if (index == -1) {
                return this.blender.blendOffsetAndFactor(blockX, blockZ).blendingOffset();
            }
            return this.offsets[index];
        }

        private int getIndex(final int blockX, final int blockZ) {
            int relativeX = QuartPos.fromBlock(blockX) - this.minCellX;
            int relativeZ = QuartPos.fromBlock(blockZ) - this.minCellZ;
            if (relativeX < 0 || relativeZ < 0 || relativeX >= this.cellCountX || relativeZ >= this.cellCountZ) {
                return -1;
            }
            return relativeX + (relativeZ * this.cellCountX);
        }
    }
}
