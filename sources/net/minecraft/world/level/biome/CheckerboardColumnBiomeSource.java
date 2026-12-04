package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Climate;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/CheckerboardColumnBiomeSource.class */
public class CheckerboardColumnBiomeSource extends BiomeSource implements NoiseBiomeResolver {
    public static final MapCodec<CheckerboardColumnBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(s -> {
            return s.allowedBiomes;
        }), Codec.intRange(0, 62).optionalFieldOf("scale", 2).forGetter(s2 -> {
            return Integer.valueOf(s2.size);
        })).apply(i, (v1, v2) -> {
            return new CheckerboardColumnBiomeSource(v1, v2);
        });
    });
    private final HolderSet<Biome> allowedBiomes;
    private final int bitShift;
    private final int size;

    public CheckerboardColumnBiomeSource(final HolderSet<Biome> allowedBiomes, final int size) {
        this.allowedBiomes = allowedBiomes;
        this.bitShift = size + 2;
        this.size = size;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.allowedBiomes.stream();
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    public NoiseBiomeResolver createResolver(final Climate.Sampler sampler) {
        return this;
    }

    @Override // net.minecraft.world.level.biome.BiomeSource
    protected MapCodec<CheckerboardColumnBiomeSource> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.biome.NoiseBiomeResolver
    public Holder<Biome> getNoiseBiome(final int quartX, final int quartY, final int quartZ) {
        return this.allowedBiomes.get(Math.floorMod((quartX >> this.bitShift) + (quartZ >> this.bitShift), this.allowedBiomes.size()));
    }
}
