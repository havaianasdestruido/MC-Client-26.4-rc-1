package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.RandomState;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/FixedBiomeSource.class */
public class FixedBiomeSource extends BiomeSource implements NoiseBiomeResolver {
    public static final MapCodec<FixedBiomeSource> CODEC = Biome.CODEC.fieldOf("biome").xmap(FixedBiomeSource::new, s -> {
        return s.biome;
    }).stable();
    private final Holder<Biome> biome;

    public FixedBiomeSource(final Holder<Biome> biome) {
        this.biome = biome;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(this.biome);
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected MapCodec<FixedBiomeSource> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    public NoiseBiomeResolver createResolver(final Climate.Sampler sampler) {
        return this;
    }

    @Override // net.minecraft.world.level.biome.NoiseBiomeResolver
    public Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
        return this.biome;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int originX, final int originY, final int originZ, final int r, final int skipStep, final Predicate<Holder<Biome>> allowed, final RandomSource random, final boolean findClosest, final RandomState randomState) {
        if (allowed.test(this.biome)) {
            if (findClosest) {
                return Pair.of(new BlockPos(originX, originY, originZ), this.biome);
            }
            return Pair.of(new BlockPos((originX - r) + random.nextInt((r * 2) + 1), originY, (originZ - r) + random.nextInt((r * 2) + 1)), this.biome);
        }
        return null;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final BlockPos origin, final int searchRadius, final int sampleResolutionHorizontal, final int sampleResolutionVertical, final Predicate<Holder<Biome>> allowed, final RandomState randomState, final LevelReader level) {
        if (allowed.test(this.biome)) {
            return Pair.of(origin.atY(Math.clamp(origin.getY(), level.getMinY() + 1, level.getMaxY() + 1)), this.biome);
        }
        return null;
    }

    @Override // net.minecraft.world.level.biome.NoiseBiomeResolver
    public Set<Holder<Biome>> getBiomesWithin(final int x, final int y, final int z, final int radius) {
        return Set.of(this.biome);
    }
}
