package net.minecraft.world.level.biome;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.NoiseRouterData;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/TheEndBiomeSource.class */
public class TheEndBiomeSource extends BiomeSource {
    public static final MapCodec<TheEndBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(RegistryOps.retrieveElement(Biomes.THE_END), RegistryOps.retrieveElement(Biomes.END_HIGHLANDS), RegistryOps.retrieveElement(Biomes.END_MIDLANDS), RegistryOps.retrieveElement(Biomes.SMALL_END_ISLANDS), RegistryOps.retrieveElement(Biomes.END_BARRENS)).apply(i, i.stable((v1, v2, v3, v4, v5) -> {
            return new TheEndBiomeSource(v1, v2, v3, v4, v5);
        }));
    });
    private final Holder<Biome> end;
    private final Holder<Biome> highlands;
    private final Holder<Biome> midlands;
    private final Holder<Biome> islands;
    private final Holder<Biome> barrens;

    public static TheEndBiomeSource create(final HolderGetter<Biome> biomes) {
        return new TheEndBiomeSource(biomes.getOrThrow(Biomes.THE_END), biomes.getOrThrow(Biomes.END_HIGHLANDS), biomes.getOrThrow(Biomes.END_MIDLANDS), biomes.getOrThrow(Biomes.SMALL_END_ISLANDS), biomes.getOrThrow(Biomes.END_BARRENS));
    }

    private TheEndBiomeSource(final Holder<Biome> end, final Holder<Biome> highlands, final Holder<Biome> midlands, final Holder<Biome> islands, final Holder<Biome> barrens) {
        this.end = end;
        this.highlands = highlands;
        this.midlands = midlands;
        this.islands = islands;
        this.barrens = barrens;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of((Object[]) new Holder[]{this.end, this.highlands, this.midlands, this.islands, this.barrens});
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected MapCodec<TheEndBiomeSource> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    public NoiseBiomeResolver createResolver(final Climate.Sampler sampler) {
        return quartX, quartY, quartZ -> {
            return getNoiseBiome(quartX, quartY, quartZ, sampler);
        };
    }

    private Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ, final Climate.Sampler sampler) {
        int blockX = QuartPos.toBlock(quartX);
        int blockY = QuartPos.toBlock(quartY);
        int blockZ = QuartPos.toBlock(quartZ);
        int chunkX = SectionPos.blockToSectionCoord(blockX);
        int chunkZ = SectionPos.blockToSectionCoord(blockZ);
        if ((chunkX * chunkX) + (chunkZ * chunkZ) <= NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR) {
            return this.end;
        }
        int weirdBlockX = ((SectionPos.blockToSectionCoord(blockX) * 2) + 1) * 8;
        int weirdBlockZ = ((SectionPos.blockToSectionCoord(blockZ) * 2) + 1) * 8;
        double heightValue = sampler.erosion().sampleValue(weirdBlockX, blockY, weirdBlockZ);
        if (heightValue > 0.25d) {
            return this.highlands;
        }
        if (heightValue >= -0.0625d) {
            return this.midlands;
        }
        if (heightValue < -0.21875d) {
            return this.islands;
        }
        return this.barrens;
    }
}
