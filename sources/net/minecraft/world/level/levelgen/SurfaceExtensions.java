package net.minecraft.world.level.levelgen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.levelgen.synth.Noise;

@Deprecated
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/SurfaceExtensions.class */
public class SurfaceExtensions {
    private static final BlockState PACKED_ICE = Blocks.PACKED_ICE.defaultBlockState();
    private static final BlockState SNOW_BLOCK = Blocks.SNOW_BLOCK.defaultBlockState();
    private final int seaLevel;
    private final PositionalRandomFactory noiseRandom;
    private final Noise badlandsPillarNoise;
    private final Noise badlandsPillarRoofNoise;
    private final Noise badlandsSurfaceNoise;
    private final Noise icebergPillarNoise;
    private final Noise icebergPillarRoofNoise;
    private final Noise icebergSurfaceNoise;

    public SurfaceExtensions(final RandomState randomState, final int seaLevel, final PositionalRandomFactory noiseRandom) {
        this.seaLevel = seaLevel;
        this.noiseRandom = noiseRandom;
        this.badlandsPillarNoise = randomState.getOrCreateNoise(Noises.BADLANDS_PILLAR);
        this.badlandsPillarRoofNoise = randomState.getOrCreateNoise(Noises.BADLANDS_PILLAR_ROOF);
        this.badlandsSurfaceNoise = randomState.getOrCreateNoise(Noises.BADLANDS_SURFACE);
        this.icebergPillarNoise = randomState.getOrCreateNoise(Noises.ICEBERG_PILLAR);
        this.icebergPillarRoofNoise = randomState.getOrCreateNoise(Noises.ICEBERG_PILLAR_ROOF);
        this.icebergSurfaceNoise = randomState.getOrCreateNoise(Noises.ICEBERG_SURFACE);
    }

    public void extendErodedBadlands(final NoiseColumn column, final int blockX, final int blockZ) {
        BlockState block;
        double pillarBuffer = Math.min(Math.abs(this.badlandsSurfaceNoise.get(blockX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ) * 8.25d), this.badlandsPillarNoise.get(blockX * 0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ * 0.2d) * 15.0f);
        if (pillarBuffer <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return;
        }
        double pillarFloor = Math.abs(this.badlandsPillarRoofNoise.get(blockX * 0.75d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ * 0.75d) * 1.5d);
        double extensionTop = 64.0d + Math.min(pillarBuffer * pillarBuffer * 2.5d, Math.ceil(pillarFloor * 50.0d) + 24.0d);
        int startBlockY = Math.min(Mth.floor(extensionTop), column.maxBlockY());
        if (column.topBlockY() + 1 > startBlockY) {
            return;
        }
        for (int y = startBlockY; y >= column.minBlockY() && (block = column.getBlock(y)) != NoiseColumn.SOLID; y--) {
            if (block.is((BlockState) Blocks.WATER)) {
                return;
            }
        }
        for (int y2 = startBlockY; y2 >= column.minBlockY() && column.isEmpty(y2); y2--) {
            column.setSolid(y2);
        }
    }

    public void extendFrozenOcean(final int minSurfaceLevel, final Biome surfaceBiome, final BlockColumn column, final int blockX, final int blockZ, final int height) {
        double iceberg = Math.min(Math.abs(this.icebergSurfaceNoise.get(blockX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ) * 8.25d), this.icebergPillarNoise.get(blockX * 1.28d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ * 1.28d) * 15.0f);
        if (iceberg <= 1.8d) {
            return;
        }
        double icebergRoof = Math.abs(this.icebergPillarRoofNoise.get(blockX * 1.17d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ * 1.17d) * 1.5d);
        double top = Math.min(iceberg * iceberg * 1.2d, Math.ceil(icebergRoof * 40.0d) + 14.0d);
        if (surfaceBiome.shouldMeltFrozenOceanIcebergSlightly(new BlockPos(blockX, this.seaLevel, blockZ), this.seaLevel)) {
            top -= 2.0d;
        }
        if (top <= 2.0d) {
            return;
        }
        double extensionBottom = (this.seaLevel - top) - 7.0d;
        double top2 = top + this.seaLevel;
        RandomSource random = this.noiseRandom.at(blockX, 0, blockZ);
        int maxSnowDepth = 2 + random.nextInt(4);
        int minSnowHeight = this.seaLevel + 18 + random.nextInt(10);
        int snowDepth = 0;
        for (int y = Math.max(height, ((int) top2) + 1); y >= minSurfaceLevel; y--) {
            BlockState block = column.getBlock(y);
            if ((block.isAir() && y < ((int) top2) && random.nextDouble() > 0.01d) || (block.is((BlockState) Blocks.WATER) && y > ((int) extensionBottom) && y < this.seaLevel && random.nextDouble() > 0.15d)) {
                if (snowDepth <= maxSnowDepth && y > minSnowHeight) {
                    column.setBlock(y, SNOW_BLOCK);
                    snowDepth++;
                } else {
                    column.setBlock(y, PACKED_ICE);
                }
            }
        }
    }
}
