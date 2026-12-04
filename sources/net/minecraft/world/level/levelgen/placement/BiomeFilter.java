package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/BiomeFilter.class */
public class BiomeFilter implements PlacementFilter {
    private static final BiomeFilter INSTANCE = new BiomeFilter();
    public static final MapCodec<BiomeFilter> CODEC = MapCodec.unit(() -> {
        return INSTANCE;
    });

    private BiomeFilter() {
    }

    public static BiomeFilter biome() {
        return INSTANCE;
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementFilter
    public boolean shouldPlace(final PlacementContext context, final RandomSource random, final BlockPos origin) {
        PlacedFeature feature = context.topFeature().orElseThrow(() -> {
            return new IllegalStateException("Tried to biome check an unregistered feature, or a feature that should not restrict the biome");
        });
        Holder<Biome> biome = context.level().getBiome(origin);
        return context.generator().getBiomeGenerationSettings(biome).hasFeature(feature);
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementFilter, net.minecraft.world.level.levelgen.placement.PlacementModifier
    public MapCodec<BiomeFilter> codec() {
        return CODEC;
    }
}
