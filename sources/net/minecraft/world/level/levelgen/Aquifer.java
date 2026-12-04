package net.minecraft.world.level.levelgen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.Arrays;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.apache.commons.lang3.mutable.MutableDouble;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Aquifer.class */
public interface Aquifer {

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Aquifer$FluidPicker.class */
    public interface FluidPicker {
        FluidStatus computeFluid(final int blockX, final int blockY, final int blockZ);
    }

    BlockState computeSubstance(int blockX, int blockY, int blockZ, double density);

    boolean shouldScheduleFluidUpdate();

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Aquifer$Config.class */
    public static final class Config extends Record {
        private final DensityFunction barrierNoise;
        private final DensityFunction fluidLevelFloodednessNoise;
        private final DensityFunction fluidLevelSpreadNoise;
        private final DensityFunction lavaNoise;
        private final DensityFunction exclusion;
        private final DensityFunction surfaceLevel;
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(DensityFunction.CODEC.fieldOf("barrier").forGetter((v0) -> {
                return v0.barrierNoise();
            }), DensityFunction.CODEC.fieldOf("fluid_level_floodedness").forGetter((v0) -> {
                return v0.fluidLevelFloodednessNoise();
            }), DensityFunction.CODEC.fieldOf("fluid_level_spread").forGetter((v0) -> {
                return v0.fluidLevelSpreadNoise();
            }), DensityFunction.CODEC.fieldOf("lava").forGetter((v0) -> {
                return v0.lavaNoise();
            }), DensityFunction.CODEC.fieldOf("exclusion").forGetter((v0) -> {
                return v0.exclusion();
            }), DensityFunction.CODEC.fieldOf("surface_level").forGetter((v0) -> {
                return v0.surfaceLevel();
            })).apply(i, Config::new);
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.Config.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.Config.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.Config.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.Config.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.Config.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.Config.equals(java.lang.Object):boolean");
        }

        public Config(DensityFunction barrierNoise, DensityFunction fluidLevelFloodednessNoise, DensityFunction fluidLevelSpreadNoise, DensityFunction lavaNoise, DensityFunction exclusion, DensityFunction surfaceLevel) {
            this.barrierNoise = barrierNoise;
            this.fluidLevelFloodednessNoise = fluidLevelFloodednessNoise;
            this.fluidLevelSpreadNoise = fluidLevelSpreadNoise;
            this.lavaNoise = lavaNoise;
            this.exclusion = exclusion;
            this.surfaceLevel = surfaceLevel;
        }

        public DensityFunction barrierNoise() {
            return this.barrierNoise;
        }

        public DensityFunction fluidLevelFloodednessNoise() {
            return this.fluidLevelFloodednessNoise;
        }

        public DensityFunction fluidLevelSpreadNoise() {
            return this.fluidLevelSpreadNoise;
        }

        public DensityFunction lavaNoise() {
            return this.lavaNoise;
        }

        public DensityFunction exclusion() {
            return this.exclusion;
        }

        public DensityFunction surfaceLevel() {
            return this.surfaceLevel;
        }

        public Aquifer create(final DensitySamplerSet cachingSamplers, final PositionalRandomFactory positionalRandomFactory, final DensityVolume volume, final FluidPicker fluidRule) {
            return new NoiseBasedAquifer(cachingSamplers, this, positionalRandomFactory, volume, fluidRule);
        }

        public Config rewrite(final DfRewriteRule rule) {
            return new Config(rule.rewrite(this.barrierNoise), rule.rewrite(this.fluidLevelFloodednessNoise), rule.rewrite(this.fluidLevelSpreadNoise), rule.rewrite(this.lavaNoise), rule.rewrite(this.exclusion), rule.rewrite(this.surfaceLevel));
        }
    }

    static Aquifer createDisabled(final FluidPicker fluidRule) {
        return new Aquifer() { // from class: net.minecraft.world.level.levelgen.Aquifer.1
            @Override // net.minecraft.world.level.levelgen.Aquifer
            public BlockState computeSubstance(final int blockX, final int blockY, final int blockZ, final double density) {
                if (density > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    return NoiseColumn.SOLID;
                }
                return FluidPicker.this.computeFluid(blockX, blockY, blockZ).at(blockY);
            }

            @Override // net.minecraft.world.level.levelgen.Aquifer
            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Aquifer$NoiseBasedAquifer.class */
    public static class NoiseBasedAquifer implements Aquifer {
        private static final int X_RANGE = 10;
        private static final int Y_RANGE = 9;
        private static final int Z_RANGE = 10;
        private static final int X_SEPARATION = 6;
        private static final int Y_SEPARATION = 3;
        private static final int Z_SEPARATION = 6;
        private static final int X_SPACING = 16;
        private static final int Y_SPACING = 12;
        private static final int Z_SPACING = 16;
        private static final int X_SPACING_SHIFT = 4;
        private static final int Z_SPACING_SHIFT = 4;
        private static final int MAX_REASONABLE_DISTANCE_TO_AQUIFER_CENTER = 11;
        private static final int SAMPLE_OFFSET_X = -5;
        private static final int SAMPLE_OFFSET_Y = 1;
        private static final int SAMPLE_OFFSET_Z = -5;
        private static final int MIN_CELL_SAMPLE_X = 0;
        private static final int MIN_CELL_SAMPLE_Y = -1;
        private static final int MIN_CELL_SAMPLE_Z = 0;
        private static final int MAX_CELL_SAMPLE_X = 1;
        private static final int MAX_CELL_SAMPLE_Y = 1;
        private static final int MAX_CELL_SAMPLE_Z = 1;
        private final DensitySampler.Bound barrierNoise;
        private final DensitySampler.Bound fluidLevelFloodednessNoise;
        private final DensitySampler.Bound fluidLevelSpreadNoise;
        private final DensitySampler.Bound lavaNoise;
        private final PositionalRandomFactory positionalRandomFactory;
        private final FluidStatus[] aquiferCache;
        private final long[] aquiferLocationCache;
        private final FluidPicker globalFluidPicker;
        private final DensitySampler.Bound exclusion;
        private boolean shouldScheduleFluidUpdate;
        private final int skipSamplingAboveY;
        private final int minGridX;
        private final int minGridY;
        private final int minGridZ;
        private final int gridSizeX;
        private final int gridSizeZ;
        private final DensitySampler.Bound surfaceLevel;
        private final Long2IntMap surfaceLevelCache = new Long2IntOpenHashMap();
        private static final double FLOWING_UPDATE_SIMULARITY = similarity(Mth.square(10), Mth.square(12));
        private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = {new int[]{0, 0}, new int[]{-2, -1}, new int[]{-1, -1}, new int[]{0, -1}, new int[]{1, -1}, new int[]{-3, 0}, new int[]{-2, 0}, new int[]{-1, 0}, new int[]{1, 0}, new int[]{-2, 1}, new int[]{-1, 1}, new int[]{0, 1}, new int[]{1, 1}};

        private NoiseBasedAquifer(final DensitySamplerSet cachingSamplers, final Config config, final PositionalRandomFactory positionalRandomFactory, final DensityVolume volume, final FluidPicker globalFluidPicker) {
            this.barrierNoise = cachingSamplers.get(config.barrierNoise());
            this.fluidLevelFloodednessNoise = cachingSamplers.get(config.fluidLevelFloodednessNoise());
            this.fluidLevelSpreadNoise = cachingSamplers.get(config.fluidLevelSpreadNoise());
            this.lavaNoise = cachingSamplers.get(config.lavaNoise());
            this.exclusion = cachingSamplers.get(config.exclusion());
            this.surfaceLevel = cachingSamplers.get(config.surfaceLevel());
            this.positionalRandomFactory = positionalRandomFactory;
            this.minGridX = gridX(volume.minBlockX() - 5) + 0;
            this.globalFluidPicker = globalFluidPicker;
            int maxGridX = gridX(volume.maxBlockX() - 5) + 1;
            this.gridSizeX = (maxGridX - this.minGridX) + 1;
            this.minGridY = gridY(volume.minBlockY() + 1) - 1;
            int maxGridY = gridY(volume.maxBlockY() + 1) + 1;
            int gridSizeY = (maxGridY - this.minGridY) + 1;
            this.minGridZ = gridZ(volume.minBlockZ() - 5) + 0;
            int maxGridZ = gridZ(volume.maxBlockZ() - 5) + 1;
            this.gridSizeZ = (maxGridZ - this.minGridZ) + 1;
            int totalGridSize = this.gridSizeX * gridSizeY * this.gridSizeZ;
            this.aquiferCache = new FluidStatus[totalGridSize];
            this.aquiferLocationCache = new long[totalGridSize];
            Arrays.fill(this.aquiferLocationCache, (long) DynamicGraphMinFixedPoint.SOURCE);
            int maxAdjustedSurfaceLevel = adjustSurfaceLevel(maxSurfaceLevel(fromGridX(this.minGridX, 0), fromGridZ(this.minGridZ, 0), fromGridX(maxGridX, 9), fromGridZ(maxGridZ, 9)));
            int skipSamplingAboveGridY = gridY(maxAdjustedSurfaceLevel + 12) - (-1);
            this.skipSamplingAboveY = fromGridY(skipSamplingAboveGridY, 11) - 1;
        }

        private int surfaceLevel(final int blockX, final int blockZ) {
            int quantizedX = QuartPos.toBlock(QuartPos.fromBlock(blockX));
            int quantizedZ = QuartPos.toBlock(QuartPos.fromBlock(blockZ));
            return this.surfaceLevelCache.computeIfAbsent(ChunkPos.pack(quantizedX, quantizedZ), k -> {
                return Mth.floor(this.surfaceLevel.sampleValue(quantizedX, 0, quantizedZ));
            });
        }

        private int maxSurfaceLevel(final int minBlockX, final int minBlockZ, final int maxBlockX, final int maxBlockZ) {
            int minQuartX = QuartPos.fromBlock(minBlockX);
            int maxQuartX = QuartPos.fromBlock(maxBlockX);
            int minQuartZ = QuartPos.fromBlock(minBlockZ);
            int maxQuartZ = QuartPos.fromBlock(maxBlockZ);
            DensityVolume volume = new DensityVolume((maxQuartX - minQuartX) + 1, 1, (maxQuartZ - minQuartZ) + 1, QuartPos.toBlock(minQuartX), 0, QuartPos.toBlock(minQuartZ), 4, 1, 4);
            ScopedDensityBuffer buffer = this.surfaceLevel.sampleVolume(volume);
            int maxY = Integer.MIN_VALUE;
            for (int x = 0; x < volume.sizeX(); x++) {
                try {
                    for (int z = 0; z < volume.sizeZ(); z++) {
                        int surfaceLevel = Mth.floor(buffer.get(volume.indexUnchecked(x, 0, z)));
                        this.surfaceLevelCache.put(ChunkPos.pack(volume.blockX(x), volume.blockZ(z)), surfaceLevel);
                        if (surfaceLevel > maxY) {
                            maxY = surfaceLevel;
                        }
                    }
                } catch (Throwable th) {
                    if (buffer != null) {
                        try {
                            buffer.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            int i = maxY;
            if (buffer != null) {
                buffer.close();
            }
            return i;
        }

        private int getIndex(final int gridX, final int gridY, final int gridZ) {
            int x = gridX - this.minGridX;
            int y = gridY - this.minGridY;
            int z = gridZ - this.minGridZ;
            return (((y * this.gridSizeZ) + z) * this.gridSizeX) + x;
        }

        @Override // net.minecraft.world.level.levelgen.Aquifer
        public BlockState computeSubstance(final int blockX, final int blockY, final int blockZ, final double density) {
            long location;
            if (density > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.shouldScheduleFluidUpdate = false;
                return NoiseColumn.SOLID;
            }
            FluidStatus globalFluid = this.globalFluidPicker.computeFluid(blockX, blockY, blockZ);
            if (blockY > this.skipSamplingAboveY) {
                this.shouldScheduleFluidUpdate = false;
                return globalFluid.at(blockY);
            } else if (globalFluid.at(blockY).is((BlockState) Blocks.LAVA)) {
                this.shouldScheduleFluidUpdate = false;
                return SharedConstants.DEBUG_DISABLE_FLUID_GENERATION ? Blocks.AIR.defaultBlockState() : Blocks.LAVA.defaultBlockState();
            } else {
                int xAnchor = gridX(blockX - 5);
                int yAnchor = gridY(blockY + 1);
                int zAnchor = gridZ(blockZ - 5);
                int distanceSqr1 = Integer.MAX_VALUE;
                int distanceSqr2 = Integer.MAX_VALUE;
                int distanceSqr3 = Integer.MAX_VALUE;
                int distanceSqr4 = Integer.MAX_VALUE;
                int closestIndex1 = 0;
                int closestIndex2 = 0;
                int closestIndex3 = 0;
                int closestIndex4 = 0;
                for (int x1 = 0; x1 <= 1; x1++) {
                    for (int y1 = -1; y1 <= 1; y1++) {
                        for (int z1 = 0; z1 <= 1; z1++) {
                            int spacedGridX = xAnchor + x1;
                            int spacedGridY = yAnchor + y1;
                            int spacedGridZ = zAnchor + z1;
                            int index = getIndex(spacedGridX, spacedGridY, spacedGridZ);
                            long existingLocation = this.aquiferLocationCache[index];
                            if (existingLocation != DynamicGraphMinFixedPoint.SOURCE) {
                                location = existingLocation;
                            } else {
                                RandomSource random = this.positionalRandomFactory.at(spacedGridX, spacedGridY, spacedGridZ);
                                location = BlockPos.asLong(fromGridX(spacedGridX, random.nextInt(10)), fromGridY(spacedGridY, random.nextInt(9)), fromGridZ(spacedGridZ, random.nextInt(10)));
                                this.aquiferLocationCache[index] = location;
                            }
                            int dx = BlockPos.getX(location) - blockX;
                            int dy = BlockPos.getY(location) - blockY;
                            int dz = BlockPos.getZ(location) - blockZ;
                            int newDistance = (dx * dx) + (dy * dy) + (dz * dz);
                            if (distanceSqr1 >= newDistance) {
                                closestIndex4 = closestIndex3;
                                closestIndex3 = closestIndex2;
                                closestIndex2 = closestIndex1;
                                closestIndex1 = index;
                                distanceSqr4 = distanceSqr3;
                                distanceSqr3 = distanceSqr2;
                                distanceSqr2 = distanceSqr1;
                                distanceSqr1 = newDistance;
                            } else if (distanceSqr2 >= newDistance) {
                                closestIndex4 = closestIndex3;
                                closestIndex3 = closestIndex2;
                                closestIndex2 = index;
                                distanceSqr4 = distanceSqr3;
                                distanceSqr3 = distanceSqr2;
                                distanceSqr2 = newDistance;
                            } else if (distanceSqr3 >= newDistance) {
                                closestIndex4 = closestIndex3;
                                closestIndex3 = index;
                                distanceSqr4 = distanceSqr3;
                                distanceSqr3 = newDistance;
                            } else if (distanceSqr4 >= newDistance) {
                                closestIndex4 = index;
                                distanceSqr4 = newDistance;
                            }
                        }
                    }
                }
                FluidStatus closestStatus1 = getAquiferStatus(closestIndex1);
                double similarity12 = similarity(distanceSqr1, distanceSqr2);
                BlockState fluidState = closestStatus1.at(blockY);
                BlockState actualFluidState = SharedConstants.DEBUG_DISABLE_FLUID_GENERATION ? Blocks.AIR.defaultBlockState() : fluidState;
                if (similarity12 <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    if (similarity12 >= FLOWING_UPDATE_SIMULARITY) {
                        this.shouldScheduleFluidUpdate = !closestStatus1.equals(getAquiferStatus(closestIndex2));
                    } else {
                        this.shouldScheduleFluidUpdate = false;
                    }
                    return actualFluidState;
                } else if (fluidState.is((BlockState) Blocks.WATER) && this.globalFluidPicker.computeFluid(blockX, blockY - 1, blockZ).at(blockY - 1).is((BlockState) Blocks.LAVA)) {
                    this.shouldScheduleFluidUpdate = true;
                    return actualFluidState;
                } else {
                    MutableDouble barrierNoiseValue = new MutableDouble(Double.NaN);
                    FluidStatus closestStatus2 = getAquiferStatus(closestIndex2);
                    double barrier12 = similarity12 * calculatePressure(blockX, blockY, blockZ, barrierNoiseValue, closestStatus1, closestStatus2);
                    if (density + barrier12 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        this.shouldScheduleFluidUpdate = false;
                        return NoiseColumn.SOLID;
                    }
                    FluidStatus closestStatus3 = getAquiferStatus(closestIndex3);
                    double similarity13 = similarity(distanceSqr1, distanceSqr3);
                    if (similarity13 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        double barrier13 = similarity12 * similarity13 * calculatePressure(blockX, blockY, blockZ, barrierNoiseValue, closestStatus1, closestStatus3);
                        if (density + barrier13 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                            this.shouldScheduleFluidUpdate = false;
                            return NoiseColumn.SOLID;
                        }
                    }
                    double similarity23 = similarity(distanceSqr2, distanceSqr3);
                    if (similarity23 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                        double barrier23 = similarity12 * similarity23 * calculatePressure(blockX, blockY, blockZ, barrierNoiseValue, closestStatus2, closestStatus3);
                        if (density + barrier23 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                            this.shouldScheduleFluidUpdate = false;
                            return NoiseColumn.SOLID;
                        }
                    }
                    boolean mayFlow12 = !closestStatus1.equals(closestStatus2);
                    boolean mayFlow23 = similarity23 >= FLOWING_UPDATE_SIMULARITY && !closestStatus2.equals(closestStatus3);
                    boolean mayFlow13 = similarity13 >= FLOWING_UPDATE_SIMULARITY && !closestStatus1.equals(closestStatus3);
                    if (mayFlow12 || mayFlow23 || mayFlow13) {
                        this.shouldScheduleFluidUpdate = true;
                    } else {
                        this.shouldScheduleFluidUpdate = similarity13 >= FLOWING_UPDATE_SIMULARITY && similarity(distanceSqr1, distanceSqr4) >= FLOWING_UPDATE_SIMULARITY && !closestStatus1.equals(getAquiferStatus(closestIndex4));
                    }
                    return actualFluidState;
                }
            }
        }

        @Override // net.minecraft.world.level.levelgen.Aquifer
        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }

        private static double similarity(final int distanceSqr1, final int distanceSqr2) {
            return 1.0d - ((distanceSqr2 - distanceSqr1) / 25.0d);
        }

        private double calculatePressure(final int blockX, final int blockY, final int blockZ, final MutableDouble barrierNoiseValue, final FluidStatus statusClosest1, final FluidStatus statusClosest2) {
            double gradient;
            double noiseValue;
            BlockState type1 = statusClosest1.at(blockY);
            BlockState type2 = statusClosest2.at(blockY);
            if (type1.is((BlockState) Blocks.LAVA) && type2.is((BlockState) Blocks.WATER)) {
                return 2.0d;
            }
            if (type1.is((BlockState) Blocks.WATER) && type2.is((BlockState) Blocks.LAVA)) {
                return 2.0d;
            }
            int fluidYDiff = Math.abs(statusClosest1.fluidLevel - statusClosest2.fluidLevel);
            if (fluidYDiff == 0) {
                return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }
            double averageFluidY = 0.5d * (statusClosest1.fluidLevel + statusClosest2.fluidLevel);
            double howFarAboveAverageFluidPoint = (blockY + 0.5d) - averageFluidY;
            double baseValue = fluidYDiff / 2.0d;
            double distanceFromBarrierEdgeTowardsMiddle = baseValue - Math.abs(howFarAboveAverageFluidPoint);
            if (howFarAboveAverageFluidPoint > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double centerPoint = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE + distanceFromBarrierEdgeTowardsMiddle;
                if (centerPoint > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    gradient = centerPoint / 1.5d;
                } else {
                    gradient = centerPoint / 2.5d;
                }
            } else {
                double centerPoint2 = 3.0d + distanceFromBarrierEdgeTowardsMiddle;
                if (centerPoint2 > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    gradient = centerPoint2 / 3.0d;
                } else {
                    gradient = centerPoint2 / 10.0d;
                }
            }
            if (gradient < -2.0d || gradient > 2.0d) {
                noiseValue = 0.0d;
            } else {
                double currentNoiseValue = barrierNoiseValue.doubleValue();
                if (Double.isNaN(currentNoiseValue)) {
                    double barrierNoise = this.barrierNoise.sampleValue(blockX, blockY, blockZ);
                    barrierNoiseValue.setValue(barrierNoise);
                    noiseValue = barrierNoise;
                } else {
                    noiseValue = currentNoiseValue;
                }
            }
            return 2.0d * (noiseValue + gradient);
        }

        private static int gridX(final int blockCoord) {
            return blockCoord >> 4;
        }

        private static int fromGridX(final int gridCoord, final int blockOffset) {
            return (gridCoord << 4) + blockOffset;
        }

        private static int gridY(final int blockCoord) {
            return Math.floorDiv(blockCoord, 12);
        }

        private static int fromGridY(final int gridCoord, final int blockOffset) {
            return (gridCoord * 12) + blockOffset;
        }

        private static int gridZ(final int blockCoord) {
            return blockCoord >> 4;
        }

        private static int fromGridZ(final int gridCoord, final int blockOffset) {
            return (gridCoord << 4) + blockOffset;
        }

        private FluidStatus getAquiferStatus(final int index) {
            FluidStatus oldStatus = this.aquiferCache[index];
            if (oldStatus != null) {
                return oldStatus;
            }
            long location = this.aquiferLocationCache[index];
            FluidStatus status = computeFluid(BlockPos.getX(location), BlockPos.getY(location), BlockPos.getZ(location));
            this.aquiferCache[index] = status;
            return status;
        }

        private FluidStatus computeFluid(final int x, final int y, final int z) {
            int[][] iArr;
            FluidStatus globalFluid = this.globalFluidPicker.computeFluid(x, y, z);
            int lowestPreliminarySurface = Integer.MAX_VALUE;
            int topOfAquiferCell = y + 12;
            int bottomOfAquiferCell = y - 12;
            boolean surfaceAtCenterIsUnderGlobalFluidLevel = false;
            for (int[] offset : SURFACE_SAMPLING_OFFSETS_IN_CHUNKS) {
                int sampleX = x + SectionPos.sectionToBlockCoord(offset[0]);
                int sampleZ = z + SectionPos.sectionToBlockCoord(offset[1]);
                int surfaceLevel = surfaceLevel(sampleX, sampleZ);
                int adjustedSurfaceLevel = adjustSurfaceLevel(surfaceLevel);
                boolean start = offset[0] == 0 && offset[1] == 0;
                if (start && bottomOfAquiferCell > adjustedSurfaceLevel) {
                    return globalFluid;
                }
                boolean topOfAquiferCellPokesAboveSurface = topOfAquiferCell > adjustedSurfaceLevel;
                if (topOfAquiferCellPokesAboveSurface || start) {
                    FluidStatus globalFluidAtSurface = this.globalFluidPicker.computeFluid(sampleX, adjustedSurfaceLevel, sampleZ);
                    if (globalFluidAtSurface.at(adjustedSurfaceLevel).isAir()) {
                        continue;
                    } else {
                        if (start) {
                            surfaceAtCenterIsUnderGlobalFluidLevel = true;
                        }
                        if (topOfAquiferCellPokesAboveSurface) {
                            return globalFluidAtSurface;
                        }
                    }
                }
                lowestPreliminarySurface = Math.min(lowestPreliminarySurface, surfaceLevel);
            }
            int fluidSurfaceLevel = computeSurfaceLevel(x, y, z, globalFluid, lowestPreliminarySurface, surfaceAtCenterIsUnderGlobalFluidLevel);
            return new FluidStatus(fluidSurfaceLevel, computeFluidType(x, y, z, globalFluid, fluidSurfaceLevel));
        }

        private int adjustSurfaceLevel(final int preliminarySurfaceLevel) {
            return preliminarySurfaceLevel + 8;
        }

        private int computeSurfaceLevel(final int x, final int y, final int z, final FluidStatus globalFluid, final int lowestSurfaceLevel, final boolean surfaceAtCenterIsUnderGlobalFluidLevel) {
            double partiallyFloodedness;
            double fullyFloodidness;
            int fluidSurfaceLevel;
            if (this.exclusion.sampleValue(x, y, z) > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                partiallyFloodedness = -1.0d;
                fullyFloodidness = -1.0d;
            } else {
                int distanceBelowSurface = adjustSurfaceLevel(lowestSurfaceLevel) - y;
                double floodednessFactor = surfaceAtCenterIsUnderGlobalFluidLevel ? Mth.clampedMap(distanceBelowSurface, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 64.0d, 1.0d, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                double floodednessNoiseValue = Math.clamp(this.fluidLevelFloodednessNoise.sampleValue(x, y, z), -1.0d, 1.0d);
                double fullyFloodedThreshold = Mth.map(floodednessFactor, 1.0d, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.3d, 0.8d);
                double partiallyFloodedThreshold = Mth.map(floodednessFactor, 1.0d, (double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.8d, 0.4d);
                partiallyFloodedness = floodednessNoiseValue - partiallyFloodedThreshold;
                fullyFloodidness = floodednessNoiseValue - fullyFloodedThreshold;
            }
            if (fullyFloodidness > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                fluidSurfaceLevel = globalFluid.fluidLevel;
            } else if (partiallyFloodedness > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                fluidSurfaceLevel = computeRandomizedFluidSurfaceLevel(x, y, z, lowestSurfaceLevel);
            } else {
                fluidSurfaceLevel = DimensionType.WAY_BELOW_MIN_Y;
            }
            return fluidSurfaceLevel;
        }

        private int computeRandomizedFluidSurfaceLevel(final int x, final int y, final int z, final int lowestSurfaceLevel) {
            int fluidLevelCellX = Math.floorDiv(x, 16);
            int fluidLevelCellY = Math.floorDiv(y, 40);
            int fluidLevelCellZ = Math.floorDiv(z, 16);
            int fluidCellMiddleY = (fluidLevelCellY * 40) + 20;
            double fluidLevelSpread = this.fluidLevelSpreadNoise.sampleValue(fluidLevelCellX, fluidLevelCellY, fluidLevelCellZ) * 10.0f;
            int fluidLevelSpreadQuantized = Mth.quantize(fluidLevelSpread, 3);
            int targetFluidSurfaceLevel = fluidCellMiddleY + fluidLevelSpreadQuantized;
            return Math.min(lowestSurfaceLevel, targetFluidSurfaceLevel);
        }

        private BlockState computeFluidType(final int x, final int y, final int z, final FluidStatus globalFluid, final int fluidSurfaceLevel) {
            BlockState fluidType = globalFluid.fluidType;
            if (fluidSurfaceLevel <= -10 && fluidSurfaceLevel != DimensionType.WAY_BELOW_MIN_Y && globalFluid.fluidType != Blocks.LAVA.defaultBlockState()) {
                int fluidTypeCellX = Math.floorDiv(x, 64);
                int fluidTypeCellY = Math.floorDiv(y, 40);
                int fluidTypeCellZ = Math.floorDiv(z, 64);
                double lavaNoiseValue = this.lavaNoise.sampleValue(fluidTypeCellX, fluidTypeCellY, fluidTypeCellZ);
                if (Math.abs(lavaNoiseValue) > 0.3d) {
                    fluidType = Blocks.LAVA.defaultBlockState();
                }
            }
            return fluidType;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/Aquifer$FluidStatus.class */
    public static final class FluidStatus extends Record {
        private final int fluidLevel;
        private final BlockState fluidType;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.Aquifer.FluidStatus.equals(java.lang.Object):boolean");
        }

        public FluidStatus(int fluidLevel, BlockState fluidType) {
            this.fluidLevel = fluidLevel;
            this.fluidType = fluidType;
        }

        public int fluidLevel() {
            return this.fluidLevel;
        }

        public BlockState fluidType() {
            return this.fluidType;
        }

        public BlockState at(final int blockY) {
            return blockY < this.fluidLevel ? this.fluidType : NoiseColumn.AIR;
        }
    }
}
