package net.minecraft.world.level.biome;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/BiomeSource.class */
public abstract class BiomeSource {
    public static final Codec<BiomeSource> CODEC = BuiltInRegistries.BIOME_SOURCE.byNameCodec().dispatchStable((v0) -> {
        return v0.codec();
    }, Function.identity());
    private final Supplier<Set<Holder<Biome>>> possibleBiomes = Suppliers.memoize(() -> {
        return (Set) collectPossibleBiomes().distinct().collect(ImmutableSet.toImmutableSet());
    });

    protected abstract MapCodec<? extends BiomeSource> codec();

    protected abstract Stream<Holder<Biome>> collectPossibleBiomes();

    public abstract NoiseBiomeResolver createResolver(Climate.Sampler sampler);

    public Set<Holder<Biome>> possibleBiomes() {
        return this.possibleBiomes.get();
    }

    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int x, final int y, final int z, final int searchRadius, final Predicate<Holder<Biome>> allowed, final RandomSource random, final RandomState randomState) {
        return findBiomeHorizontal(x, y, z, searchRadius, 1, allowed, random, false, randomState);
    }

    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final BlockPos origin, final int searchRadius, final int sampleResolutionHorizontal, final int sampleResolutionVertical, final Predicate<Holder<Biome>> allowed, final RandomState randomState, final LevelReader level) {
        Set<Holder<Biome>> candidateBiomes = (Set) possibleBiomes().stream().filter(allowed).collect(Collectors.toUnmodifiableSet());
        if (candidateBiomes.isEmpty()) {
            return null;
        }
        NoiseBiomeResolver resolver = createCachingResolver(randomState);
        int sampleRadius = Math.floorDiv(searchRadius, sampleResolutionHorizontal);
        int[] sampleYs = Mth.outFromOrigin(origin.getY(), level.getMinY() + 1, level.getMaxY() + 1, sampleResolutionVertical).toArray();
        for (BlockPos.MutableBlockPos sampleColumn : BlockPos.spiralAround(BlockPos.ZERO, sampleRadius, Direction.EAST, Direction.SOUTH)) {
            int blockX = origin.getX() + (sampleColumn.getX() * sampleResolutionHorizontal);
            int blockZ = origin.getZ() + (sampleColumn.getZ() * sampleResolutionHorizontal);
            int noiseX = QuartPos.fromBlock(blockX);
            int noiseZ = QuartPos.fromBlock(blockZ);
            for (int blockY : sampleYs) {
                int noiseY = QuartPos.fromBlock(blockY);
                Holder<Biome> biome = resolver.getNoiseBiome(noiseX, noiseY, noiseZ);
                if (candidateBiomes.contains(biome)) {
                    return Pair.of(new BlockPos(blockX, blockY, blockZ), biome);
                }
            }
        }
        return null;
    }

    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int originX, final int originY, final int originZ, final int searchRadius, final int skipSteps, final Predicate<Holder<Biome>> allowed, final RandomSource random, final boolean findClosest, final RandomState randomState) {
        int noiseCenterX = QuartPos.fromBlock(originX);
        int noiseCenterZ = QuartPos.fromBlock(originZ);
        int noiseRadius = QuartPos.fromBlock(searchRadius);
        int noiseY = QuartPos.fromBlock(originY);
        NoiseBiomeResolver resolver = createCachingResolver(randomState);
        Pair<BlockPos, Holder<Biome>> result = null;
        int found = 0;
        int startRadius = findClosest ? 0 : noiseRadius;
        int i = startRadius;
        while (true) {
            int currentRadius = i;
            if (currentRadius <= noiseRadius) {
                int i2 = (SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD || SharedConstants.debugGenerateSquareTerrainWithoutNoise) ? 0 : -currentRadius;
                while (true) {
                    int z = i2;
                    if (z <= currentRadius) {
                        boolean zEdge = Math.abs(z) == currentRadius;
                        int i3 = -currentRadius;
                        while (true) {
                            int x = i3;
                            if (x <= currentRadius) {
                                if (findClosest) {
                                    boolean xEdge = Math.abs(x) == currentRadius;
                                    if (!xEdge && !zEdge) {
                                        i3 = x + skipSteps;
                                    }
                                }
                                int noiseX = noiseCenterX + x;
                                int noiseZ = noiseCenterZ + z;
                                Holder<Biome> biome = resolver.getNoiseBiome(noiseX, noiseY, noiseZ);
                                if (allowed.test(biome)) {
                                    if (result == null || random.nextInt(found + 1) == 0) {
                                        BlockPos resultPos = new BlockPos(QuartPos.toBlock(noiseX), originY, QuartPos.toBlock(noiseZ));
                                        if (findClosest) {
                                            return Pair.of(resultPos, biome);
                                        }
                                        result = Pair.of(resultPos, biome);
                                    }
                                    found++;
                                } else {
                                    continue;
                                }
                                i3 = x + skipSteps;
                            }
                        }
                    }
                    i2 = z + skipSteps;
                }
            } else {
                return result;
            }
            i = currentRadius + skipSteps;
        }
    }

    public final NoiseBiomeResolver createUncachedResolver(final RandomState randomState) {
        return createResolver(randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED));
    }

    public final NoiseBiomeResolver createCachingResolver(final RandomState randomState) {
        SamplerContext context = SamplerContext.builder().enableCaches().build();
        return createResolver(randomState.createClimateSampler(context));
    }

    public NoiseBiomeResolver createResolverForChunk(final Climate.Sampler sampler, final int minQuartX, final int minQuartY, final int minQuartZ, final int quartSizeX, final int quartSizeY, final int quartSizeZ) {
        return createResolver(sampler);
    }

    public void addDebugInfo(final BiConsumer<String, String> addFact, final BlockPos feetPos, final Climate.Sampler sampler) {
    }
}
