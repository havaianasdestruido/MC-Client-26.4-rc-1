package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/MatchingBiomesPredicate.class */
public class MatchingBiomesPredicate implements BlockPredicate {
    public static final MapCodec<MatchingBiomesPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(RegistryCodecs.holderSet(Registries.BIOME).fieldOf("biomes").forGetter(c -> {
            return c.biomes;
        })).apply(i, MatchingBiomesPredicate::new);
    });
    private final HolderSet<Biome> biomes;

    public MatchingBiomesPredicate(final HolderSet<Biome> biomes) {
        this.biomes = biomes;
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor worldGenLevel, final BlockPos blockPos) {
        return this.biomes.contains(worldGenLevel.getBiome(blockPos));
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BIOMES;
    }
}
