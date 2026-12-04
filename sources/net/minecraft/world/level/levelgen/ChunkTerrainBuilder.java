package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.BlockRule;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/ChunkTerrainBuilder.class */
public class ChunkTerrainBuilder {
    private static final MaterialRule DISABLED_MATERIAL_RULE = new BlockRule(Blocks.STONE.defaultBlockState());
    private final MaterialRuleContext ruleContext;
    private final RuleEvaluator ruleEvaluator;
    private final SurfaceExtensions surfaceExtensions;
    private final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

    public ChunkTerrainBuilder(final RandomState randomState, final DensitySamplerSet densitySamplers, final DensityVolume expectedVolume, final MaterialRule materialRule, final BiomeResolver biomeResolver, final Set<Holder<Biome>> possibleBiomes) {
        this.ruleContext = new MaterialRuleContext(randomState.materialSystem(), randomState, expectedVolume, densitySamplers, biomeResolver, possibleBiomes);
        MaterialRule modifiedRule = SharedConstants.DEBUG_DISABLE_SURFACE ? DISABLED_MATERIAL_RULE : materialRule;
        this.ruleEvaluator = modifiedRule.compile(this.ruleContext);
        this.surfaceExtensions = randomState.materialSystem().surfaceExtensions();
    }

    public void fillChunk(final ChunkAccess chunk, final NoiseChunk noiseChunk, final CarvingMask carvingMask) {
        LevelChunkSection[] sections;
        LevelChunkSection[] sections2;
        DensityVolume volume = noiseChunk.volume();
        for (LevelChunkSection section : chunk.getSections()) {
            section.acquire();
        }
        for (int x = 0; x < volume.sizeX(); x++) {
            try {
                int blockX = volume.blockX(x);
                for (int z = 0; z < volume.sizeZ(); z++) {
                    int blockZ = volume.blockZ(z);
                    NoiseColumn column = noiseChunk.prepareColumn(x, z);
                    int initialHeight = column.topBlockY() + 1;
                    Holder<Biome> surfaceBiome = chunk.getBiome(blockX, initialHeight, blockZ);
                    if (surfaceBiome.is(Biomes.ERODED_BADLANDS)) {
                        this.surfaceExtensions.extendErodedBadlands(column, blockX, blockZ);
                    }
                    CarvingMask.Column carvingColumn = carvingMask != null ? carvingMask.getColumn(x, z) : null;
                    fillColumn(chunk, column, blockX, blockZ, carvingColumn, noiseChunk.aquifer());
                    if (surfaceBiome.is(Biomes.FROZEN_OCEAN) || surfaceBiome.is(Biomes.DEEP_FROZEN_OCEAN)) {
                        BlockColumn blockColumn = createBlockColumn(chunk, blockX, blockZ, carvingColumn);
                        this.surfaceExtensions.extendFrozenOcean(this.ruleContext.getMinSurfaceLevel(), surfaceBiome.value(), blockColumn, blockX, blockZ, initialHeight);
                    }
                }
            } finally {
                for (LevelChunkSection section2 : chunk.getSections()) {
                    section2.release();
                }
            }
        }
    }

    private BlockColumn createBlockColumn(final ChunkAccess chunk, final int blockX, final int blockZ, final CarvingMask.Column carvingColumn) {
        final LevelHeightAccessor generationHeight = chunk.getHeightAccessorForGeneration();
        final int localX = SectionPos.sectionRelative(blockX);
        final int localZ = SectionPos.sectionRelative(blockZ);
        return new BlockColumn(this) { // from class: net.minecraft.world.level.levelgen.ChunkTerrainBuilder.1
            private final BlockPos.MutableBlockPos mutablePos;

            {
                Objects.requireNonNull(this);
                this.mutablePos = new BlockPos.MutableBlockPos().set(blockX, 0, blockZ);
            }

            @Override // net.minecraft.world.level.chunk.BlockColumn
            public BlockState getBlock(final int blockY) {
                return chunk.getBlockState(this.mutablePos.setY(blockY));
            }

            @Override // net.minecraft.world.level.chunk.BlockColumn
            public void setBlock(final int blockY, final BlockState state) {
                if (generationHeight.isOutsideBuildHeight(blockY)) {
                    return;
                }
                if (carvingColumn != null && carvingColumn.isCarved(blockY)) {
                    return;
                }
                ChunkTerrainBuilder.setBlock(chunk, localX, blockY, localZ, state);
                if (!state.getFluidState().isEmpty()) {
                    chunk.markPosForPostProcessing(this.mutablePos.setY(blockY));
                }
            }
        };
    }

    @VisibleForTesting
    public void fillColumn(final ChunkAccess chunk, final NoiseColumn column, final int blockX, final int blockZ, final CarvingMask.Column carvingColumn, final Aquifer aquifer) {
        BlockPos.MutableBlockPos mutablePos = this.mutablePos.setX(blockX).setZ(blockZ);
        int localX = SectionPos.sectionRelative(blockX);
        int localZ = SectionPos.sectionRelative(blockZ);
        LevelHeightAccessor heightAccessor = chunk.getHeightAccessorForGeneration();
        int minGenerationY = heightAccessor.getMinY();
        int maxGenerationY = heightAccessor.getMaxY();
        this.ruleContext.updateXZ(blockX, blockZ, column.surfaceGradientX(), column.surfaceGradientZ());
        int solidAboveDepth = 0;
        int fluidHeight = Integer.MIN_VALUE;
        int nextCeilingY = Integer.MAX_VALUE;
        boolean carvedTopBlock = false;
        for (int y = column.topIndexY(); y >= 0; y--) {
            int blockY = column.blockY(y);
            boolean inReplaceableRange = blockY >= minGenerationY && blockY <= maxGenerationY;
            mutablePos.setY(blockY);
            boolean carved = carvingColumn != null && carvingColumn.isCarved(blockY);
            BlockState noiseBlock = column.getBlockForIndex(y);
            if (noiseBlock == NoiseColumn.AIR) {
                solidAboveDepth = 0;
                fluidHeight = Integer.MIN_VALUE;
                carvedTopBlock &= carved;
            } else if (noiseBlock != NoiseColumn.SOLID) {
                if (fluidHeight == Integer.MIN_VALUE) {
                    fluidHeight = blockY + 1;
                }
                if (inReplaceableRange) {
                    setBlock(chunk, localX, blockY, localZ, noiseBlock);
                    if (column.scheduleFluidUpdateForIndex(y)) {
                        chunk.markPosForPostProcessing(mutablePos);
                    }
                }
                carvedTopBlock &= carved;
            } else {
                if (y <= nextCeilingY) {
                    nextCeilingY = column.getCeilingBelowIndex(y);
                }
                solidAboveDepth++;
                if (inReplaceableRange) {
                    int solidBelowDepth = (y - nextCeilingY) + 1;
                    this.ruleContext.updateY(solidAboveDepth, solidBelowDepth, fluidHeight, blockY);
                    BlockState block = this.ruleEvaluator.tryApply(blockX, blockY, blockZ);
                    if (carved && (block == null || !block.is((TagKey) BlockTags.UNCARVABLE))) {
                        BlockState aquiferBlock = aquifer.computeSubstance(blockX, blockY, blockZ, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                        if (aquiferBlock == NoiseColumn.AIR) {
                            carvedTopBlock |= solidAboveDepth == 1;
                        } else if (aquiferBlock != NoiseColumn.SOLID) {
                            carvedTopBlock |= solidAboveDepth == 1;
                            setBlock(chunk, localX, blockY, localZ, aquiferBlock);
                            if (aquifer.shouldScheduleFluidUpdate()) {
                                chunk.markPosForPostProcessing(mutablePos);
                            }
                        }
                    }
                    if (carvedTopBlock) {
                        if (block != null && block.is((BlockState) Blocks.DIRT)) {
                            this.ruleContext.updateY(1, solidBelowDepth, fluidHeight, blockY);
                            block = this.ruleEvaluator.tryApply(blockX, blockY, blockZ);
                        }
                        carvedTopBlock = false;
                    }
                    if (block != null) {
                        setBlock(chunk, localX, blockY, localZ, block);
                        if (!block.getFluidState().isEmpty()) {
                            chunk.markPosForPostProcessing(mutablePos);
                        }
                    }
                }
            }
        }
    }

    private static void setBlock(final ChunkAccess chunk, final int x, final int blockY, final int z, final BlockState block) {
        LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(blockY));
        section.setBlockState(x, SectionPos.sectionRelative(blockY), z, block, false);
    }
}
