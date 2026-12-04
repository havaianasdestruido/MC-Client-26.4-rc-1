package net.minecraft.data.worldgen.placement;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseBasedCountPlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/placement/AquaticPlacements.class */
public class AquaticPlacements {
    public static final ResourceKey<PlacedFeature> SEAGRASS_WARM = PlacementUtils.createKey("seagrass_warm");
    public static final ResourceKey<PlacedFeature> SEAGRASS_NORMAL = PlacementUtils.createKey("seagrass_normal");
    public static final ResourceKey<PlacedFeature> SEAGRASS_COLD = PlacementUtils.createKey("seagrass_cold");
    public static final ResourceKey<PlacedFeature> SEAGRASS_RIVER = PlacementUtils.createKey("seagrass_river");
    public static final ResourceKey<PlacedFeature> SEAGRASS_SWAMP = PlacementUtils.createKey("seagrass_swamp");
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_WARM = PlacementUtils.createKey("seagrass_deep_warm");
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP = PlacementUtils.createKey("seagrass_deep");
    public static final ResourceKey<PlacedFeature> SEAGRASS_DEEP_COLD = PlacementUtils.createKey("seagrass_deep_cold");
    public static final ResourceKey<PlacedFeature> SEA_PICKLE = PlacementUtils.createKey("sea_pickle");
    public static final ResourceKey<PlacedFeature> KELP_COLD = PlacementUtils.createKey("kelp_cold");
    public static final ResourceKey<PlacedFeature> KELP_WARM = PlacementUtils.createKey("kelp_warm");
    public static final ResourceKey<PlacedFeature> WARM_OCEAN_VEGETATION = PlacementUtils.createKey("warm_ocean_vegetation");

    private static List<PlacementModifier> seagrassPlacement(final int count) {
        return List.of(InSquarePlacement.spread(), CountPlacement.of(count), OffsetPlacement.ofTriangle(7, 0), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.WATER)), BiomeFilter.biome());
    }

    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        HolderGetter<S> lookup = context.lookup(Registries.FEATURE);
        Holder.Reference orThrow = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.SEAGRASS_SHORT);
        Holder.Reference orThrow2 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.SEAGRASS_SLIGHTLY_LESS_SHORT);
        Holder.Reference orThrow3 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.SEAGRASS_MID);
        Holder.Reference orThrow4 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.SEAGRASS_TALL);
        Holder.Reference orThrow5 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.SEA_PICKLE);
        Holder.Reference orThrow6 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.KELP);
        Holder.Reference orThrow7 = lookup.getOrThrow((ResourceKey<S>) AquaticFeatures.WARM_OCEAN_VEGETATION);
        PlacementUtils.register(context, SEAGRASS_WARM, orThrow, seagrassPlacement(80));
        PlacementUtils.register(context, SEAGRASS_NORMAL, orThrow, seagrassPlacement(48));
        PlacementUtils.register(context, SEAGRASS_COLD, orThrow, seagrassPlacement(32));
        PlacementUtils.register(context, SEAGRASS_RIVER, orThrow2, seagrassPlacement(48));
        PlacementUtils.register(context, SEAGRASS_SWAMP, orThrow3, seagrassPlacement(64));
        PlacementUtils.register(context, SEAGRASS_DEEP_WARM, orThrow4, seagrassPlacement(80));
        PlacementUtils.register(context, SEAGRASS_DEEP, orThrow4, seagrassPlacement(48));
        PlacementUtils.register(context, SEAGRASS_DEEP_COLD, orThrow4, seagrassPlacement(40));
        PlacementUtils.register(context, SEA_PICKLE, orThrow5, RarityFilter.onAverageOnceEvery(16), InSquarePlacement.spread(), CountPlacement.of(20), OffsetPlacement.ofTriangle(7, 0), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.WATER)), BiomeFilter.biome());
        BlockPredicateFilter kelpPlacementFilter = BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.WATER), BlockPredicate.matchesBlocks(Direction.UP, Blocks.WATER), BlockPredicate.hasSturdyFace(Direction.DOWN, Direction.UP), BlockPredicate.not(BlockPredicate.matchesTag(Direction.DOWN, BlockTags.CANNOT_SUPPORT_KELP))));
        PlacementUtils.register(context, KELP_COLD, orThrow6, NoiseBasedCountPlacement.of(120, 80.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, kelpPlacementFilter, BiomeFilter.biome());
        PlacementUtils.register(context, KELP_WARM, orThrow6, NoiseBasedCountPlacement.of(80, 80.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, kelpPlacementFilter, BiomeFilter.biome());
        PlacementUtils.register(context, WARM_OCEAN_VEGETATION, orThrow7, NoiseBasedCountPlacement.of(20, 400.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome());
    }
}
