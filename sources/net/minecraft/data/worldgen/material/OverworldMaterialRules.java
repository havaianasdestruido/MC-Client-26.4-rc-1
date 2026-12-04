package net.minecraft.data.worldgen.material;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.OreVeinRule;

/* loaded from: client (1).jar:net/minecraft/data/worldgen/material/OverworldMaterialRules.class */
public class OverworldMaterialRules {
    public static final ResourceKey<MaterialRule> OVERWORLD = createKey("overworld");
    public static final ResourceKey<MaterialRule> OVERWORLD_CAVES = createKey("overworld_caves");
    public static final ResourceKey<MaterialRule> OVERWORLD_FLOATING_ISLANDS = createKey("overworld_floating_islands");
    private static final ResourceKey<MaterialRule> SURFACE = createKey("overworld/surface");
    private static final ResourceKey<MaterialRule> UNDERGROUND = createKey("overworld/underground");
    private static final ResourceKey<MaterialRule> SULFUR_CAVE_BANDS = createKey("overworld/sulfur_cave_bands");
    private static final ResourceKey<MaterialRule> COPPER_ORE_VEIN = createKey("overworld/copper_ore_vein");
    private static final ResourceKey<MaterialRule> IRON_ORE_VEIN = createKey("overworld/iron_ore_vein");
    private static final ResourceKey<MaterialRule> ICE_CAVE_BANDS = createKey("overworld/ice_cave_bands");
    private static final ResourceKey<MaterialRule> BIOME_SURFACE = createKey("overworld/biome_surface");
    private static final ResourceKey<MaterialRule> DAPPLED_FOREST_SURFACE = createKey("overworld/biome_surface/dappled_forest");
    private static final ResourceKey<MaterialRule> DEFAULT_BIOME_SURFACE = createKey("overworld/biome_surface/default");
    private static final ResourceKey<MaterialRule> DRIPSTONE_CAVES_SURFACE = createKey("overworld/biome_surface/dripstone_caves");
    private static final ResourceKey<MaterialRule> FROZEN_PEAKS_SURFACE = createKey("overworld/biome_surface/frozen_peaks");
    private static final ResourceKey<MaterialRule> GROVE_SURFACE = createKey("overworld/biome_surface/grove");
    private static final ResourceKey<MaterialRule> ICE_SPIKES_SURFACE = createKey("overworld/biome_surface/ice_spikes");
    private static final ResourceKey<MaterialRule> JAGGED_PEAKS_SURFACE = createKey("overworld/biome_surface/jagged_peaks");
    private static final ResourceKey<MaterialRule> MANGROVE_SWAMP_SURFACE = createKey("overworld/biome_surface/mangrove_swamp");
    private static final ResourceKey<MaterialRule> MUSHROOM_FIELDS_SURFACE = createKey("overworld/biome_surface/mushroom_fields");
    private static final ResourceKey<MaterialRule> OLD_GROWTH_PINE_TAIGA_SURFACE = createKey("overworld/biome_surface/old_growth_pine_taiga");
    private static final ResourceKey<MaterialRule> SNOWY_SLOPES_SURFACE = createKey("overworld/biome_surface/snowy_slopes");
    private static final ResourceKey<MaterialRule> STONY_PEAKS_SURFACE = createKey("overworld/biome_surface/stony_peaks");
    private static final ResourceKey<MaterialRule> STONY_SHORE_SURFACE = createKey("overworld/biome_surface/stony_shore");
    private static final ResourceKey<MaterialRule> SULFUR_CAVES_SURFACE = createKey("overworld/biome_surface/sulfur_caves");
    private static final ResourceKey<MaterialRule> ICE_CAVES_SURFACE = createKey("overworld/biome_surface/ice_caves");
    private static final ResourceKey<MaterialRule> WINDSWEPT_GRAVELLY_HILLS_SURFACE = createKey("overworld/biome_surface/windswept_gravelly_hills");
    private static final ResourceKey<MaterialRule> WINDSWEPT_HILLS_SURFACE = createKey("overworld/biome_surface/windswept_hills");
    private static final ResourceKey<MaterialRule> WINDSWEPT_SAVANNA_SURFACE = createKey("overworld/biome_surface/windswept_savanna");
    private static final ResourceKey<MaterialRule> UNDER_BIOME_SURFACE = createKey("overworld/under_biome_surface");
    private static final ResourceKey<MaterialRule> DEFAULT_UNDER_BIOME_SURFACE = createKey("overworld/under_biome_surface/default");
    private static final ResourceKey<MaterialRule> FROZEN_PEAKS_UNDER_SURFACE = createKey("overworld/under_biome_surface/frozen_peaks");
    private static final ResourceKey<MaterialRule> GROVE_UNDER_SURFACE = createKey("overworld/under_biome_surface/grove");
    private static final ResourceKey<MaterialRule> JAGGED_PEAKS_UNDER_SURFACE = createKey("overworld/under_biome_surface/jagged_peaks");
    private static final ResourceKey<MaterialRule> SNOWY_SLOPES_UNDER_SURFACE = createKey("overworld/under_biome_surface/snowy_slopes");
    private static final ResourceKey<MaterialRule> WINDSWEPT_GRAVELLY_HILLS_UNDER_SURFACE = createKey("overworld/under_biome_surface/windswept_gravelly_hills");
    private static final ResourceKey<MaterialRule> WINDSWEPT_SAVANNA_UNDER_SURFACE = createKey("overworld/under_biome_surface/windswept_savanna");
    private static final ResourceKey<MaterialRule> SAND_OR_SANDSTONE_IF_CEILING = createKey("overworld/sand_or_sandstone_if_ceiling");
    private static final ResourceKey<MaterialRule> GRAVEL_OR_STONE_IF_CEILING = createKey("overworld/gravel_or_stone_if_ceiling");
    private static final ResourceKey<MaterialRule> POWDER_SNOW_SURFACE = createKey("overworld/powder_snow_surface");
    private static final ResourceKey<MaterialRule> POWDER_SNOW_UNDER_SURFACE = createKey("overworld/powder_snow_under_surface");
    private static final MaterialRule AIR = makeStateRule(Blocks.AIR);
    private static final MaterialRule WHITE_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.white());
    private static final MaterialRule ORANGE_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.orange());
    private static final MaterialRule TERRACOTTA = makeStateRule(Blocks.TERRACOTTA);
    private static final MaterialRule RED_SAND = makeStateRule(Blocks.RED_SAND);
    private static final MaterialRule RED_SANDSTONE = makeStateRule(Blocks.RED_SANDSTONE);
    private static final MaterialRule STONE = makeStateRule(Blocks.STONE);
    private static final MaterialRule DEEPSLATE = makeStateRule(Blocks.DEEPSLATE);
    private static final MaterialRule DIRT = makeStateRule(Blocks.DIRT);
    private static final MaterialRule PODZOL = makeStateRule(Blocks.PODZOL);
    private static final MaterialRule COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);
    private static final MaterialRule MYCELIUM = makeStateRule(Blocks.MYCELIUM);
    private static final MaterialRule GRASS_BLOCK = makeStateRule(Blocks.GRASS_BLOCK);
    private static final MaterialRule CALCITE = makeStateRule(Blocks.CALCITE);
    private static final MaterialRule GRAVEL = makeStateRule(Blocks.GRAVEL);
    private static final MaterialRule SAND = makeStateRule(Blocks.SAND);
    private static final MaterialRule SANDSTONE = makeStateRule(Blocks.SANDSTONE);
    private static final MaterialRule PACKED_ICE = makeStateRule(Blocks.PACKED_ICE);
    private static final MaterialRule SNOW_BLOCK = makeStateRule(Blocks.SNOW_BLOCK);
    private static final MaterialRule MUD = makeStateRule(Blocks.MUD);
    private static final MaterialRule POWDER_SNOW = makeStateRule(Blocks.POWDER_SNOW);
    private static final MaterialRule ICE = makeStateRule(Blocks.ICE);
    private static final MaterialRule WATER = makeStateRule(Blocks.WATER);
    private static final MaterialRule CINNABAR = makeStateRule(Blocks.CINNABAR);
    private static final MaterialRule SULFUR = makeStateRule(Blocks.SULFUR);

    private static ResourceKey<MaterialRule> createKey(final String name) {
        return ResourceKey.create(Registries.MATERIAL_RULE, Identifier.withDefaultNamespace(name));
    }

    private static MaterialRule makeStateRule(final Block block) {
        return MaterialRules.state(block.defaultBlockState());
    }

    public static void bootstrap(final BootstrapContext<MaterialRule> context) {
        HolderGetter<S> lookup = context.lookup(Registries.MATERIAL_RULE);
        HolderGetter<S> lookup2 = context.lookup(Registries.BIOME);
        MaterialRule sulfurCaveBands = MaterialRules.registerAndWrap(context, SULFUR_CAVE_BANDS, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.SULFUR_CAVE_GRADIENT, -0.4000000059604645d, -0.10000000149011612d), CINNABAR), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.SULFUR_CAVE_GRADIENT, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.4000000059604645d), SULFUR), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.SULFUR_CAVE_GRADIENT, 0.4000000059604645d), CINNABAR)));
        MaterialRule iceCaveBands = MaterialRules.registerAndWrap(context, ICE_CAVE_BANDS, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.ICE_CAVE_GRADIENT, -0.6000000238418579d, -0.5d), CALCITE), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.ICE_CAVE_GRADIENT, -0.5d, 0.20000000298023224d), PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.ICE_CAVE_GRADIENT, 0.20000000298023224d, 0.30000001192092896d), CALCITE), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.ICE_CAVE_GRADIENT, 0.30000001192092896d, 0.5d), PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition3d(Noises.ICE_CAVE_GRADIENT, 0.5d, 0.699999988079071d), CALCITE)));
        MaterialRule underground = MaterialRules.registerAndWrap(context, UNDERGROUND, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.SULFUR_CAVES), sulfurCaveBands), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.ICE_CAVES), iceCaveBands), MaterialRules.ifTrue(MaterialRules.verticalGradient("deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)), DEEPSLATE)));
        List<MaterialRule> oreVeins = registerOreVeins(context);
        MaterialRule surface = registerSurface(context, sulfurCaveBands, iceCaveBands);
        context.register(OVERWORLD, createOverworldLike(lookup, true, false, true, surface, underground, oreVeins));
        context.register(OVERWORLD_CAVES, createOverworldLike(lookup, false, true, true, surface, underground, oreVeins));
        context.register(OVERWORLD_FLOATING_ISLANDS, createOverworldLike(lookup, false, false, false, surface, underground, oreVeins));
    }

    private static MaterialRule registerSurface(final BootstrapContext<MaterialRule> context, final MaterialRule sulfurCaveBands, final MaterialRule iceCaveBands) {
        HolderGetter<S> lookup = context.lookup(Registries.MATERIAL_CONDITION);
        HolderGetter<S> lookup2 = context.lookup(Registries.BIOME);
        MaterialCondition woodedBadlandsTop = MaterialRules.yBlockCheck(VerticalAnchor.absolute(97), 2);
        MaterialCondition badlandsTop = MaterialRules.yBlockCheck(VerticalAnchor.absolute(256), 0);
        MaterialCondition badlandsHeightCondition = MaterialRules.yStartCheck(VerticalAnchor.absolute(63), -1);
        MaterialCondition badlandsMid = MaterialRules.yStartCheck(VerticalAnchor.absolute(74), 1);
        MaterialCondition mangroveSwampPuddleLevel = MaterialRules.yBlockCheck(VerticalAnchor.absolute(60), 0);
        MaterialCondition swampPuddleLevel = MaterialRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
        MaterialCondition aboveOverworldSeaLevel = MaterialRules.yBlockCheck(VerticalAnchor.absolute(63), 0);
        MaterialCondition onFloor = MaterialRules.getCondition(lookup, VanillaMaterialConditions.ON_FLOOR);
        MaterialCondition onCeiling = MaterialRules.getCondition(lookup, VanillaMaterialConditions.ON_CEILING);
        MaterialCondition underFloor = MaterialRules.getCondition(lookup, VanillaMaterialConditions.UNDER_FLOOR);
        MaterialCondition notUnderwater = MaterialRules.getCondition(lookup, VanillaMaterialConditions.NOT_UNDERWATER);
        MaterialCondition notUnderDeepWater = MaterialRules.getCondition(lookup, VanillaMaterialConditions.NOT_UNDER_DEEP_WATER);
        MaterialCondition hole = MaterialRules.hole();
        MaterialCondition frozenOcean = MaterialRules.isBiome(lookup2, Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
        MaterialCondition steep = MaterialRules.steep();
        MaterialRule defaultBiomeSurface = MaterialRules.registerAndWrap(context, DEFAULT_BIOME_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(notUnderwater, GRASS_BLOCK), DIRT));
        MaterialRule sandOrSandstoneIfCeiling = MaterialRules.registerAndWrap(context, SAND_OR_SANDSTONE_IF_CEILING, MaterialRules.sequence(MaterialRules.ifTrue(onCeiling, SANDSTONE), SAND));
        MaterialRule gravelOrStoneIfCeiling = MaterialRules.registerAndWrap(context, GRAVEL_OR_STONE_IF_CEILING, MaterialRules.sequence(MaterialRules.ifTrue(onCeiling, STONE), GRAVEL));
        MaterialCondition biomesWithSandAndSandstone = MaterialRules.isBiome(lookup2, Biomes.WARM_OCEAN, Biomes.BEACH, Biomes.SNOWY_BEACH);
        MaterialCondition biomesWithSandAndVeryDeepSandstone = MaterialRules.isBiome(lookup2, Biomes.DESERT);
        MaterialRule commonSurfaceAndUnderRules = MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.STONY_PEAKS), MaterialRules.registerAndWrap(context, STONY_PEAKS_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.CALCITE, -0.0125d, 0.0125d), CALCITE), STONE))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.STONY_SHORE), MaterialRules.registerAndWrap(context, STONY_SHORE_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.GRAVEL, -0.05d, 0.05d), gravelOrStoneIfCeiling), STONE))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WINDSWEPT_HILLS), MaterialRules.registerAndWrap(context, WINDSWEPT_HILLS_SURFACE, MaterialRules.ifTrue(surfaceNoiseAbove(1.0d), STONE))), MaterialRules.ifTrue(biomesWithSandAndSandstone, sandOrSandstoneIfCeiling), MaterialRules.ifTrue(biomesWithSandAndVeryDeepSandstone, sandOrSandstoneIfCeiling), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.DRIPSTONE_CAVES), MaterialRules.registerAndWrap(context, DRIPSTONE_CAVES_SURFACE, STONE)), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.SULFUR_CAVES), MaterialRules.registerAndWrap(context, SULFUR_CAVES_SURFACE, MaterialRules.sequence(sulfurCaveBands, STONE))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.ICE_CAVES), MaterialRules.registerAndWrap(context, ICE_CAVES_SURFACE, MaterialRules.sequence(iceCaveBands, STONE))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.MANGROVE_SWAMP), MaterialRules.registerAndWrap(context, MANGROVE_SWAMP_SURFACE, MUD)));
        MaterialRule powderSnowUnderRule = MaterialRules.registerAndWrap(context, POWDER_SNOW_UNDER_SURFACE, MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.POWDER_SNOW, 0.45d, 0.58d), MaterialRules.ifTrue(notUnderwater, POWDER_SNOW)));
        MaterialRule powderSnowSurfaceRule = MaterialRules.registerAndWrap(context, POWDER_SNOW_SURFACE, MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.POWDER_SNOW, 0.35d, 0.6d), MaterialRules.ifTrue(notUnderwater, POWDER_SNOW)));
        MaterialRule underBiomeSurfaceRule = MaterialRules.registerAndWrap(context, UNDER_BIOME_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.FROZEN_PEAKS), MaterialRules.registerAndWrap(context, FROZEN_PEAKS_UNDER_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(steep, PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.PACKED_ICE, -0.5d, 0.2d), PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.ICE, -0.0625d, 0.025d), ICE), MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.SNOWY_SLOPES), MaterialRules.registerAndWrap(context, SNOWY_SLOPES_UNDER_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(steep, STONE), powderSnowUnderRule, MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.JAGGED_PEAKS), MaterialRules.registerAndWrap(context, JAGGED_PEAKS_UNDER_SURFACE, STONE)), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.GROVE), MaterialRules.registerAndWrap(context, GROVE_UNDER_SURFACE, MaterialRules.sequence(powderSnowUnderRule, DIRT))), commonSurfaceAndUnderRules, MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WINDSWEPT_SAVANNA), MaterialRules.registerAndWrap(context, WINDSWEPT_SAVANNA_UNDER_SURFACE, MaterialRules.ifTrue(surfaceNoiseAbove(1.75d), STONE))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WINDSWEPT_GRAVELLY_HILLS), MaterialRules.registerAndWrap(context, WINDSWEPT_GRAVELLY_HILLS_UNDER_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(surfaceNoiseAbove(2.0d), gravelOrStoneIfCeiling), MaterialRules.ifTrue(surfaceNoiseAbove(1.0d), STONE), MaterialRules.ifTrue(surfaceNoiseAbove(-1.0d), DIRT), gravelOrStoneIfCeiling))), MaterialRules.registerAndWrap(context, DEFAULT_UNDER_BIOME_SURFACE, DIRT)));
        MaterialRule biomeSurfaceRule = MaterialRules.registerAndWrap(context, BIOME_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.FROZEN_PEAKS), MaterialRules.registerAndWrap(context, FROZEN_PEAKS_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(steep, PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.PACKED_ICE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d), PACKED_ICE), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.ICE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.025d), ICE), MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.SNOWY_SLOPES), MaterialRules.registerAndWrap(context, SNOWY_SLOPES_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(steep, STONE), powderSnowSurfaceRule, MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.JAGGED_PEAKS), MaterialRules.registerAndWrap(context, JAGGED_PEAKS_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(steep, STONE), MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.GROVE), MaterialRules.registerAndWrap(context, GROVE_SURFACE, MaterialRules.sequence(powderSnowSurfaceRule, MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK)))), commonSurfaceAndUnderRules, MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WINDSWEPT_SAVANNA), MaterialRules.registerAndWrap(context, WINDSWEPT_SAVANNA_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(surfaceNoiseAbove(1.75d), STONE), MaterialRules.ifTrue(surfaceNoiseAbove(-0.5d), COARSE_DIRT)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WINDSWEPT_GRAVELLY_HILLS), MaterialRules.registerAndWrap(context, WINDSWEPT_GRAVELLY_HILLS_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(surfaceNoiseAbove(2.0d), gravelOrStoneIfCeiling), MaterialRules.ifTrue(surfaceNoiseAbove(1.0d), STONE), MaterialRules.ifTrue(surfaceNoiseAbove(-1.0d), defaultBiomeSurface), gravelOrStoneIfCeiling))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA), MaterialRules.registerAndWrap(context, OLD_GROWTH_PINE_TAIGA_SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(surfaceNoiseAbove(1.75d), COARSE_DIRT), MaterialRules.ifTrue(surfaceNoiseAbove(-0.95d), PODZOL)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.ICE_SPIKES), MaterialRules.registerAndWrap(context, ICE_SPIKES_SURFACE, MaterialRules.ifTrue(notUnderwater, SNOW_BLOCK))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.MUSHROOM_FIELDS), MaterialRules.registerAndWrap(context, MUSHROOM_FIELDS_SURFACE, MYCELIUM)), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.DAPPLED_FOREST), MaterialRules.registerAndWrap(context, DAPPLED_FOREST_SURFACE, MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SMALL_PATCH, 1.2000000476837158d), COARSE_DIRT))), defaultBiomeSurface));
        MaterialCondition clayBand1 = MaterialRules.noiseCondition2d(Noises.SURFACE, -0.909d, -0.5454d);
        MaterialCondition clayBand2 = MaterialRules.noiseCondition2d(Noises.SURFACE, -0.1818d, 0.1818d);
        MaterialCondition clayBand3 = MaterialRules.noiseCondition2d(Noises.SURFACE, 0.5454d, 0.909d);
        return MaterialRules.registerAndWrap(context, SURFACE, MaterialRules.sequence(MaterialRules.ifTrue(onFloor, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WOODED_BADLANDS), MaterialRules.ifTrue(woodedBadlandsTop, MaterialRules.sequence(MaterialRules.ifTrue(clayBand1, COARSE_DIRT), MaterialRules.ifTrue(clayBand2, COARSE_DIRT), MaterialRules.ifTrue(clayBand3, COARSE_DIRT), defaultBiomeSurface))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.SWAMP), MaterialRules.ifTrue(swampPuddleLevel, MaterialRules.ifTrue(MaterialRules.not(aboveOverworldSeaLevel), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SWAMP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), WATER)))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.MANGROVE_SWAMP), MaterialRules.ifTrue(mangroveSwampPuddleLevel, MaterialRules.ifTrue(MaterialRules.not(aboveOverworldSeaLevel), MaterialRules.ifTrue(MaterialRules.noiseCondition2d(Noises.SWAMP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), WATER)))))), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS), MaterialRules.sequence(MaterialRules.ifTrue(onFloor, MaterialRules.sequence(MaterialRules.ifTrue(badlandsTop, ORANGE_TERRACOTTA), MaterialRules.ifTrue(badlandsMid, MaterialRules.sequence(MaterialRules.ifTrue(clayBand1, TERRACOTTA), MaterialRules.ifTrue(clayBand2, TERRACOTTA), MaterialRules.ifTrue(clayBand3, TERRACOTTA), MaterialRules.bandlands())), MaterialRules.ifTrue(notUnderwater, MaterialRules.sequence(MaterialRules.ifTrue(onCeiling, RED_SANDSTONE), RED_SAND)), MaterialRules.ifTrue(MaterialRules.not(hole), ORANGE_TERRACOTTA), MaterialRules.ifTrue(notUnderDeepWater, WHITE_TERRACOTTA), gravelOrStoneIfCeiling)), MaterialRules.ifTrue(badlandsHeightCondition, MaterialRules.sequence(MaterialRules.ifTrue(aboveOverworldSeaLevel, MaterialRules.ifTrue(MaterialRules.not(badlandsMid), ORANGE_TERRACOTTA)), MaterialRules.bandlands())), MaterialRules.ifTrue(underFloor, MaterialRules.ifTrue(notUnderDeepWater, WHITE_TERRACOTTA)))), MaterialRules.ifTrue(onFloor, MaterialRules.ifTrue(notUnderwater, MaterialRules.sequence(MaterialRules.ifTrue(frozenOcean, MaterialRules.ifTrue(hole, AIR)), biomeSurfaceRule))), MaterialRules.ifTrue(notUnderDeepWater, MaterialRules.sequence(MaterialRules.ifTrue(onFloor, MaterialRules.ifTrue(frozenOcean, MaterialRules.ifTrue(hole, WATER))), MaterialRules.ifTrue(underFloor, underBiomeSurfaceRule), MaterialRules.ifTrue(biomesWithSandAndSandstone, MaterialRules.ifTrue(MaterialRules.getCondition(lookup, VanillaMaterialConditions.DEEP_UNDER_FLOOR), SANDSTONE)), MaterialRules.ifTrue(biomesWithSandAndVeryDeepSandstone, MaterialRules.ifTrue(MaterialRules.getCondition(lookup, VanillaMaterialConditions.VERY_DEEP_UNDER_FLOOR), SANDSTONE)))), MaterialRules.ifTrue(onFloor, MaterialRules.sequence(MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS), STONE), MaterialRules.ifTrue(MaterialRules.isBiome(lookup2, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN), sandOrSandstoneIfCeiling), gravelOrStoneIfCeiling))));
    }

    private static MaterialRule createOverworldLike(final HolderGetter<MaterialRule> rules, final boolean doPreliminarySurfaceCheck, final boolean bedrockRoof, final boolean bedrockFloor, final MaterialRule mainRuleCloseToSurface, final MaterialRule underground, final List<MaterialRule> oreVeins) {
        ImmutableList.Builder<MaterialRule> builder = ImmutableList.builder();
        if (bedrockRoof) {
            builder.add(MaterialRules.getRule(rules, VanillaMaterialRules.BEDROCK_ROOF));
        }
        if (bedrockFloor) {
            builder.add(MaterialRules.getRule(rules, VanillaMaterialRules.BEDROCK_FLOOR));
        }
        builder.addAll(oreVeins);
        MaterialRule ruleAbovePreliminarySurface = MaterialRules.ifTrue(MaterialRules.abovePreliminarySurface(), mainRuleCloseToSurface);
        builder.add(doPreliminarySurfaceCheck ? ruleAbovePreliminarySurface : mainRuleCloseToSurface);
        builder.add(underground);
        builder.add(STONE);
        return MaterialRules.sequence((List<MaterialRule>) builder.build());
    }

    private static MaterialCondition surfaceNoiseAbove(final double threshold) {
        return MaterialRules.noiseCondition2d(Noises.SURFACE, threshold / 8.25d, Double.MAX_VALUE);
    }

    private static List<MaterialRule> registerOreVeins(final BootstrapContext<MaterialRule> context) {
        HolderGetter<S> lookup = context.lookup(Registries.DENSITY_FUNCTION);
        DensityFunction richness = NoiseRouterData.getFunction(lookup, NoiseRouterData.ORE_VEIN_RICHNESS);
        DensityFunction gap = NoiseRouterData.getFunction(lookup, NoiseRouterData.ORE_VEIN_GAP);
        return List.of(MaterialRules.registerAndWrap(context, COPPER_ORE_VEIN, OreVeinRule.VeinType.COPPER.create(NoiseRouterData.getFunction(lookup, NoiseRouterData.ORE_VEIN_COPPER_DENSITY), richness, gap)), MaterialRules.registerAndWrap(context, IRON_ORE_VEIN, OreVeinRule.VeinType.IRON.create(NoiseRouterData.getFunction(lookup, NoiseRouterData.ORE_VEIN_IRON_DENSITY), richness, gap)));
    }
}
