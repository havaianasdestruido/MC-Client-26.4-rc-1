package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.levelgen.feature.CuboidPlacement;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/PlacementModifierTypes.class */
public interface PlacementModifierTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends PlacementModifier>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<BlockPredicateFilter>>) registry, "block_predicate_filter", BlockPredicateFilter.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RarityFilter>>) registry, "rarity_filter", RarityFilter.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomChancePlacement>>) registry, "random_chance", RandomChancePlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SurfaceRelativeThresholdFilter>>) registry, "surface_relative_threshold_filter", SurfaceRelativeThresholdFilter.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SurfaceWaterDepthFilter>>) registry, "surface_water_depth_filter", SurfaceWaterDepthFilter.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BiomeFilter>>) registry, "biome", BiomeFilter.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CountPlacement>>) registry, ItemInstance.FIELD_COUNT, CountPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NoiseBasedCountPlacement>>) registry, "noise_based_count", NoiseBasedCountPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NoiseThresholdCountPlacement>>) registry, "noise_threshold_count", NoiseThresholdCountPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CountOnEveryLayerPlacement>>) registry, "count_on_every_layer", CountOnEveryLayerPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CuboidPlacement>>) registry, "cuboid", CuboidPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnvironmentScanPlacement>>) registry, "environment_scan", EnvironmentScanPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HeightmapPlacement>>) registry, "heightmap", HeightmapPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HeightRangePlacement>>) registry, "height_range", HeightRangePlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<InSquarePlacement>>) registry, "in_square", InSquarePlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<OffsetPlacement>>) registry, "offset", OffsetPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomlySelectedPlacement>>) registry, "randomly_selected", RandomlySelectedPlacement.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FixedPlacement>>) registry, "fixed_placement", FixedPlacement.CODEC);
    }
}
