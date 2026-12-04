package net.minecraft.data.worldgen.placement;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.PileFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/placement/VillagePlacements.class */
public class VillagePlacements {
    public static final ResourceKey<PlacedFeature> PILE_HAY_VILLAGE = PlacementUtils.createKey("pile_hay");
    public static final ResourceKey<PlacedFeature> PILE_MELON_VILLAGE = PlacementUtils.createKey("pile_melon");
    public static final ResourceKey<PlacedFeature> PILE_SNOW_VILLAGE = PlacementUtils.createKey("pile_snow");
    public static final ResourceKey<PlacedFeature> PILE_ICE_VILLAGE = PlacementUtils.createKey("pile_ice");
    public static final ResourceKey<PlacedFeature> PILE_PUMPKIN_VILLAGE = PlacementUtils.createKey("pile_pumpkin");
    public static final ResourceKey<PlacedFeature> OAK_VILLAGE = PlacementUtils.createKey("oak");
    public static final ResourceKey<PlacedFeature> ACACIA_VILLAGE = PlacementUtils.createKey("acacia");
    public static final ResourceKey<PlacedFeature> SPRUCE_VILLAGE = PlacementUtils.createKey("spruce");
    public static final ResourceKey<PlacedFeature> PINE_VILLAGE = PlacementUtils.createKey("pine");
    public static final ResourceKey<PlacedFeature> PATCH_CACTUS_VILLAGE = PlacementUtils.createKey("patch_cactus");
    public static final ResourceKey<PlacedFeature> FLOWER_PLAIN_VILLAGE = PlacementUtils.createKey("flower_plain");
    public static final ResourceKey<PlacedFeature> PATCH_TAIGA_GRASS_VILLAGE = PlacementUtils.createKey("patch_taiga_grass");
    public static final ResourceKey<PlacedFeature> PATCH_BERRY_BUSH_VILLAGE = PlacementUtils.createKey("patch_berry_bush");

    public static void bootstrap(final BootstrapContext<PlacedFeature> context) {
        HolderGetter<S> lookup = context.lookup(Registries.FEATURE);
        Holder<Feature> pileHay = lookup.getOrThrow((ResourceKey<S>) PileFeatures.PILE_HAY);
        Holder<Feature> pileMelon = lookup.getOrThrow((ResourceKey<S>) PileFeatures.PILE_MELON);
        Holder<Feature> pileSnow = lookup.getOrThrow((ResourceKey<S>) PileFeatures.PILE_SNOW);
        Holder<Feature> pileIce = lookup.getOrThrow((ResourceKey<S>) PileFeatures.PILE_ICE);
        Holder<Feature> pilePumpkin = lookup.getOrThrow((ResourceKey<S>) PileFeatures.PILE_PUMPKIN);
        Holder<Feature> oak = lookup.getOrThrow((ResourceKey<S>) TreeFeatures.OAK);
        Holder<Feature> acacia = lookup.getOrThrow((ResourceKey<S>) TreeFeatures.ACACIA);
        Holder<Feature> spruce = lookup.getOrThrow((ResourceKey<S>) TreeFeatures.SPRUCE);
        Holder<Feature> pine = lookup.getOrThrow((ResourceKey<S>) TreeFeatures.PINE);
        Holder<Feature> cactus = lookup.getOrThrow((ResourceKey<S>) VegetationFeatures.CACTUS);
        Holder<Feature> flowerPlain = lookup.getOrThrow((ResourceKey<S>) VegetationFeatures.FLOWER_PLAIN);
        Holder<Feature> taigaGrass = lookup.getOrThrow((ResourceKey<S>) VegetationFeatures.TAIGA_GRASS);
        Holder<Feature> berryBush = lookup.getOrThrow((ResourceKey<S>) VegetationFeatures.BERRY_BUSH);
        PlacementUtils.register(context, PILE_HAY_VILLAGE, pileHay, new PlacementModifier[0]);
        PlacementUtils.register(context, PILE_MELON_VILLAGE, pileMelon, new PlacementModifier[0]);
        PlacementUtils.register(context, PILE_SNOW_VILLAGE, pileSnow, new PlacementModifier[0]);
        PlacementUtils.register(context, PILE_ICE_VILLAGE, pileIce, new PlacementModifier[0]);
        PlacementUtils.register(context, PILE_PUMPKIN_VILLAGE, pilePumpkin, new PlacementModifier[0]);
        PlacementUtils.register(context, OAK_VILLAGE, oak, PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING));
        PlacementUtils.register(context, ACACIA_VILLAGE, acacia, PlacementUtils.filteredByBlockSurvival(Blocks.ACACIA_SAPLING));
        PlacementUtils.register(context, SPRUCE_VILLAGE, spruce, PlacementUtils.filteredByBlockSurvival(Blocks.SPRUCE_SAPLING));
        PlacementUtils.register(context, PINE_VILLAGE, pine, PlacementUtils.filteredByBlockSurvival(Blocks.SPRUCE_SAPLING));
        PlacementUtils.register(context, PATCH_CACTUS_VILLAGE, cactus, CountPlacement.of(10), OffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(Blocks.CACTUS))));
        PlacementUtils.register(context, FLOWER_PLAIN_VILLAGE, flowerPlain, CountPlacement.of(64), OffsetPlacement.ofTriangle(6, 2), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE));
        PlacementUtils.register(context, PATCH_TAIGA_GRASS_VILLAGE, taigaGrass, CountPlacement.of(32), OffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE));
        PlacementUtils.register(context, PATCH_BERRY_BUSH_VILLAGE, berryBush, CountPlacement.of(96), OffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesBlocks(Direction.DOWN, Blocks.GRASS_BLOCK))));
    }
}
