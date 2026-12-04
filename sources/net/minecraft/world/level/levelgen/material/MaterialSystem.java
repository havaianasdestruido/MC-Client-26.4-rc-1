package net.minecraft.world.level.levelgen.material;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceExtensions;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.synth.Noise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/material/MaterialSystem.class */
public class MaterialSystem {
    private static final BlockState WHITE_TERRACOTTA = Blocks.DYED_TERRACOTTA.white().defaultBlockState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.DYED_TERRACOTTA.orange().defaultBlockState();
    private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
    private static final BlockState YELLOW_TERRACOTTA = Blocks.DYED_TERRACOTTA.yellow().defaultBlockState();
    private static final BlockState BROWN_TERRACOTTA = Blocks.DYED_TERRACOTTA.brown().defaultBlockState();
    private static final BlockState RED_TERRACOTTA = Blocks.DYED_TERRACOTTA.red().defaultBlockState();
    private static final BlockState LIGHT_GRAY_TERRACOTTA = Blocks.DYED_TERRACOTTA.lightGray().defaultBlockState();
    private final int seaLevel;
    private final DensityFunction preliminarySurfaceFunction;
    private final BlockState[] clayBands;
    private final Noise clayBandsOffsetNoise;
    private final PositionalRandomFactory noiseRandom;
    private final Noise surfaceNoise;
    private final Noise surfaceSecondaryNoise;
    private final SurfaceExtensions surfaceExtensions;

    public MaterialSystem(final RandomState randomState, final int seaLevel, final DensityFunction preliminarySurfaceFunction, final PositionalRandomFactory noiseRandom) {
        this.seaLevel = seaLevel;
        this.preliminarySurfaceFunction = preliminarySurfaceFunction;
        this.noiseRandom = noiseRandom;
        this.clayBandsOffsetNoise = randomState.getOrCreateNoise(Noises.CLAY_BANDS_OFFSET);
        this.clayBands = generateBands(noiseRandom.fromHashOf(Identifier.withDefaultNamespace("clay_bands")));
        this.surfaceNoise = randomState.getOrCreateNoise(Noises.SURFACE);
        this.surfaceSecondaryNoise = randomState.getOrCreateNoise(Noises.SURFACE_SECONDARY);
        this.surfaceExtensions = new SurfaceExtensions(randomState, seaLevel, noiseRandom);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getSurfaceDepth(final int blockX, final int blockZ) {
        double noiseValue = this.surfaceNoise.get(blockX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ);
        return (int) ((noiseValue * 2.75d) + 3.0d + (this.noiseRandom.at(blockX, 0, blockZ).nextDouble() * 0.25d));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public double getSurfaceSecondary(final int blockX, final int blockZ) {
        return this.surfaceSecondaryNoise.get(blockX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, blockZ);
    }

    public int getSeaLevel() {
        return this.seaLevel;
    }

    private static BlockState[] generateBands(final RandomSource random) {
        BlockState[] clayBands = new BlockState[192];
        Arrays.fill(clayBands, TERRACOTTA);
        int i = 0;
        while (i < clayBands.length) {
            int i2 = i + random.nextInt(5) + 1;
            if (i2 < clayBands.length) {
                clayBands[i2] = ORANGE_TERRACOTTA;
            }
            i = i2 + 1;
        }
        makeBands(random, clayBands, 1, YELLOW_TERRACOTTA);
        makeBands(random, clayBands, 2, BROWN_TERRACOTTA);
        makeBands(random, clayBands, 1, RED_TERRACOTTA);
        int whiteBandCount = random.nextIntBetweenInclusive(9, 15);
        int i3 = 0;
        int i4 = 0;
        while (true) {
            int start = i4;
            if (i3 >= whiteBandCount || start >= clayBands.length) {
                break;
            }
            clayBands[start] = WHITE_TERRACOTTA;
            if (start - 1 > 0 && random.nextBoolean()) {
                clayBands[start - 1] = LIGHT_GRAY_TERRACOTTA;
            }
            if (start + 1 < clayBands.length && random.nextBoolean()) {
                clayBands[start + 1] = LIGHT_GRAY_TERRACOTTA;
            }
            i3++;
            i4 = start + random.nextInt(16) + 4;
        }
        return clayBands;
    }

    private static void makeBands(final RandomSource random, final BlockState[] clayBands, final int baseWidth, final BlockState state) {
        int bandCount = random.nextIntBetweenInclusive(6, 15);
        for (int i = 0; i < bandCount; i++) {
            int width = baseWidth + random.nextInt(3);
            int start = random.nextInt(clayBands.length);
            for (int p = 0; start + p < clayBands.length && p < width; p++) {
                clayBands[start + p] = state;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getBand(final int worldX, final int y, final int worldZ) {
        int offset = Math.round(this.clayBandsOffsetNoise.get(worldX, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, worldZ) * 4.0f);
        return this.clayBands[((y + offset) + this.clayBands.length) % this.clayBands.length];
    }

    public DensityFunction preliminarySurfaceFunction() {
        return this.preliminarySurfaceFunction;
    }

    public SurfaceExtensions surfaceExtensions() {
        return this.surfaceExtensions;
    }
}
