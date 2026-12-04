package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/FeatureTypes.class */
public interface FeatureTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends Feature>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<BambooFeature>>) registry, "bamboo", BambooFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockBlobFeature>>) registry, "block_blob", BlockBlobFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockColumnFeature>>) registry, "block_column", BlockColumnFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlockPileFeature>>) registry, "block_pile", BlockPileFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BlueIceFeature>>) registry, "blue_ice", BlueIceFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BonusChestFeature>>) registry, "bonus_chest", BonusChestFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ChorusPlantFeature>>) registry, "chorus_plant", ChorusPlantFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CoralClawFeature>>) registry, "coral_claw", CoralClawFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CoralTreeFeature>>) registry, "coral_tree", CoralTreeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<CrevasseFeature>>) registry, "crevasse", CrevasseFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DeltaFeature>>) registry, "delta_feature", DeltaFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DiskFeature>>) registry, "disk", DiskFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndGatewayFeature>>) registry, "end_gateway", EndGatewayFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndIslandFeature>>) registry, "end_island", EndIslandFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndPlatformFeature>>) registry, "end_platform", EndPlatformFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndPodiumFeature>>) registry, "end_podium", EndPodiumFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EndSpikeFeature>>) registry, "end_spike", EndSpikeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FallenTreeFeature>>) registry, "fallen_tree", FallenTreeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FillLayerFeature>>) registry, "fill_layer", FillLayerFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FossilFeature>>) registry, "fossil", FossilFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SnowAndFreezeFeature>>) registry, "freeze_top_layer", SnowAndFreezeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<GeodeFeature>>) registry, "geode", GeodeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HugeBrownMushroomFeature>>) registry, "huge_brown_mushroom", HugeBrownMushroomFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HugeFungusFeature>>) registry, "huge_fungus", HugeFungusFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<HugeRedMushroomFeature>>) registry, "huge_red_mushroom", HugeRedMushroomFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<IcebergFeature>>) registry, "iceberg", IcebergFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LakeFeature>>) registry, "lake", LakeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LargeSpeleothemFeature>>) registry, "large_speleothem", LargeSpeleothemFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MonsterRoomFeature>>) registry, "monster_room", MonsterRoomFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<MultifaceGrowthFeature>>) registry, "multiface_growth", MultifaceGrowthFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ReplaceBlobsFeature>>) registry, "netherrack_replace_blobs", ReplaceBlobsFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NoOpFeature>>) registry, "no_op", NoOpFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<OreFeature>>) registry, "ore", OreFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<OverlayFeature>>) registry, "overlay", OverlayFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ProjectedRandomPatchySquare>>) registry, "projected_random_patchy_square", ProjectedRandomPatchySquare.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomBooleanSelectorFeature>>) registry, "random_boolean_selector", RandomBooleanSelectorFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomNeighborSpreadFeature>>) registry, "random_neighbor_spread", RandomNeighborSpreadFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomSelectorFeature>>) registry, "random_selector", RandomSelectorFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ReplaceBlockFeature>>) registry, "replace_single_block", ReplaceBlockFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RootSystemFeature>>) registry, "root_system", RootSystemFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ScatteredOreFeature>>) registry, "scattered_ore", ScatteredOreFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SculkPatchFeature>>) registry, "sculk_patch", SculkPatchFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SequenceFeature>>) registry, "sequence", SequenceFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SimpleBlockFeature>>) registry, "simple_block", SimpleBlockFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SimpleRandomSelectorFeature>>) registry, "simple_random_selector", SimpleRandomSelectorFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SingleBlockPillarFeature>>) registry, "single_block_pillar", SingleBlockPillarFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpeleothemFeature>>) registry, "speleothem", SpeleothemFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpeleothemClusterFeature>>) registry, "speleothem_cluster", SpeleothemClusterFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpikeFeature>>) registry, "spike", SpikeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SpringFeature>>) registry, "spring_feature", SpringFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SteppedColumnClusterFeature>>) registry, "stepped_column_cluster", SteppedColumnClusterFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TemplateFeature>>) registry, "template", TemplateFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TreeFeature>>) registry, "tree", TreeFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UnderwaterMagmaFeature>>) registry, "underwater_magma", UnderwaterMagmaFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<VegetationPatchFeature>>) registry, "vegetation_patch", VegetationPatchFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<VinesFeature>>) registry, "vines", VinesFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<VoidStartPlatformFeature>>) registry, "void_start_platform", VoidStartPlatformFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WaterloggedVegetationPatchFeature>>) registry, "waterlogged_vegetation_patch", WaterloggedVegetationPatchFeature.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeightedRandomSelectorFeature>>) registry, "weighted_random_selector", WeightedRandomSelectorFeature.CODEC);
    }
}
