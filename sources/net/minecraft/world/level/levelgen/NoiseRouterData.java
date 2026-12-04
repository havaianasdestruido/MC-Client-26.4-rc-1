package net.minecraft.world.level.levelgen;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.DistanceMetric;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;
import net.minecraft.world.level.levelgen.material.rule.OreVeinRule;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/NoiseRouterData.class */
public class NoiseRouterData {
    public static final float GLOBAL_OFFSET = -0.50375f;
    private static final float ORE_THICKNESS = 0.08f;
    private static final float VEININESS_FREQUENCY = 1.5f;
    private static final float NOODLE_SPACING_AND_STRAIGHTNESS = 1.5f;
    private static final float SURFACE_DENSITY_THRESHOLD = 1.5625f;
    private static final float CHEESE_NOISE_TARGET = -0.703125f;
    public static final float NOISE_ZERO = 0.390625f;
    public static final int ISLAND_CHUNK_DISTANCE = 64;
    public static final long ISLAND_CHUNK_DISTANCE_SQR = 4096;
    private static final int DENSITY_Y_ANCHOR_BOTTOM = -64;
    private static final int DENSITY_Y_ANCHOR_TOP = 320;
    private static final float DENSITY_Y_BOTTOM = 1.5f;
    private static final float DENSITY_Y_TOP = -1.5f;
    private static final int OVERWORLD_BOTTOM_SLIDE_HEIGHT = 24;
    private static final float BASE_DENSITY_MULTIPLIER = 4.0f;
    private static final DensityFunction BLENDING_FACTOR = DensityFunctions.constant(10.0f);
    private static final DensityFunction BLENDING_JAGGEDNESS = DensityFunctions.zero();
    private static final ResourceKey<DensityFunction> ZERO = createKey("zero");
    private static final ResourceKey<DensityFunction> Y = createKey("y");
    private static final ResourceKey<DensityFunction> SHIFT_X = createKey("shift_x");
    private static final ResourceKey<DensityFunction> SHIFT_Z = createKey("shift_z");
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_OVERWORLD = createKey("overworld/base_3d_noise");
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_NETHER = createKey("nether/base_3d_noise");
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE_END = createKey("end/base_3d_noise");
    public static final ResourceKey<DensityFunction> RIDGES = createKey("overworld/ridges");
    public static final ResourceKey<DensityFunction> RIDGES_FOLDED = createKey("overworld/ridges_folded");
    public static final OverworldFunctionSet<ResourceKey<DensityFunction>> OVERWORLD_FUNCTIONS = new OverworldFunctionSet<>(createKey("overworld/temperature"), createKey("overworld/vegetation"), createKey("overworld/continents"), createKey("overworld/erosion"), createKey("overworld/offset"), createKey("overworld/factor"), createKey("overworld/jaggedness"), createKey("overworld/depth"), createKey("overworld/sloped_cheese"), createKey("overworld/preliminary_surface_level"), createKey("overworld/chunk_surface_level"), createKey("overworld/final_density"));
    public static final OverworldFunctionSet<ResourceKey<DensityFunction>> AMPLIFIED_OVERWORLD_FUNCTIONS = new OverworldFunctionSet<>(OVERWORLD_FUNCTIONS.temperature(), OVERWORLD_FUNCTIONS.vegetation(), OVERWORLD_FUNCTIONS.continents(), OVERWORLD_FUNCTIONS.erosion(), createKey("overworld_amplified/offset"), createKey("overworld_amplified/factor"), createKey("overworld_amplified/jaggedness"), createKey("overworld_amplified/depth"), createKey("overworld_amplified/sloped_cheese"), createKey("overworld_amplified/preliminary_surface_level"), createKey("overworld_amplified/chunk_surface_level"), createKey("overworld_amplified/final_density"));
    public static final OverworldFunctionSet<ResourceKey<DensityFunction>> LARGE_OVERWORLD_FUNCTIONS = new OverworldFunctionSet<>(createKey("overworld_large_biomes/temperature"), createKey("overworld_large_biomes/vegetation"), createKey("overworld_large_biomes/continents"), createKey("overworld_large_biomes/erosion"), createKey("overworld_large_biomes/offset"), createKey("overworld_large_biomes/factor"), createKey("overworld_large_biomes/jaggedness"), createKey("overworld_large_biomes/depth"), createKey("overworld_large_biomes/sloped_cheese"), createKey("overworld_large_biomes/preliminary_surface_level"), createKey("overworld_large_biomes/chunk_surface_level"), createKey("overworld_large_biomes/final_density"));
    private static final ResourceKey<DensityFunction> END_ISLANDS = createKey("end/islands");
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE_END = createKey("end/sloped_cheese");
    private static final ResourceKey<DensityFunction> SPAGHETTI_ROUGHNESS_FUNCTION = createKey("overworld/caves/spaghetti_roughness_function");
    private static final ResourceKey<DensityFunction> ENTRANCES = createKey("overworld/caves/entrances");
    private static final ResourceKey<DensityFunction> NOODLE = createKey("overworld/caves/noodle");
    private static final ResourceKey<DensityFunction> PILLARS = createKey("overworld/caves/pillars");
    private static final ResourceKey<DensityFunction> SPAGHETTI_2D_THICKNESS_MODULATOR = createKey("overworld/caves/spaghetti_2d_thickness_modulator");
    private static final ResourceKey<DensityFunction> SPAGHETTI_2D = createKey("overworld/caves/spaghetti_2d");
    private static final ResourceKey<DensityFunction> ORE_VEIN_MASK = createKey("overworld/ore_vein/mask");
    private static final ResourceKey<DensityFunction> ORE_VEIN_TOGGLE = createKey("overworld/ore_vein/toggle");
    public static final ResourceKey<DensityFunction> ORE_VEIN_RICHNESS = createKey("overworld/ore_vein/richness");
    public static final ResourceKey<DensityFunction> ORE_VEIN_COPPER_DENSITY = createKey("overworld/ore_vein/copper_density");
    public static final ResourceKey<DensityFunction> ORE_VEIN_IRON_DENSITY = createKey("overworld/ore_vein/iron_density");
    public static final ResourceKey<DensityFunction> ORE_VEIN_GAP = createKey("overworld/ore_vein/gap");

    private static ResourceKey<DensityFunction> createKey(final String name) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace(name));
    }

    public static void bootstrap(final BootstrapContext<DensityFunction> context) {
        HolderGetter<S> lookup = context.lookup(Registries.NOISE);
        HolderGetter<S> lookup2 = context.lookup(Registries.DENSITY_FUNCTION);
        context.register(ZERO, DensityFunctions.zero());
        int belowBottom = DimensionType.MIN_Y * 2;
        int aboveTop = DimensionType.MAX_Y * 2;
        context.register(Y, DensityFunctions.yClampedGradient(belowBottom, aboveTop, belowBottom, aboveTop));
        registerOreVeins(context);
        DensityFunction shiftX = registerAndWrap(context, SHIFT_X, DensityFunctions.cache(DensityFunctions.shiftA(lookup.getOrThrow((ResourceKey<S>) Noises.SHIFT))));
        DensityFunction shiftZ = registerAndWrap(context, SHIFT_Z, DensityFunctions.cache(DensityFunctions.shiftB(lookup.getOrThrow((ResourceKey<S>) Noises.SHIFT))));
        context.register(BASE_3D_NOISE_OVERWORLD, new BlendedNoise(0.25d, 0.125d, 80.0d, 160.0d, 8.0d));
        context.register(BASE_3D_NOISE_NETHER, new BlendedNoise(0.25d, 0.375d, 80.0d, 60.0d, 8.0d));
        context.register(BASE_3D_NOISE_END, new BlendedNoise(0.25d, 0.25d, 80.0d, 160.0d, 4.0d));
        registerAndWrap(context, OVERWORLD_FUNCTIONS.temperature(), DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.TEMPERATURE)));
        registerAndWrap(context, LARGE_OVERWORLD_FUNCTIONS.temperature(), DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.TEMPERATURE_LARGE)));
        registerAndWrap(context, OVERWORLD_FUNCTIONS.vegetation(), DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.VEGETATION)));
        registerAndWrap(context, LARGE_OVERWORLD_FUNCTIONS.vegetation(), DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.VEGETATION_LARGE)));
        DensityFunction continents = registerAndWrap(context, OVERWORLD_FUNCTIONS.continents(), DensityFunctions.cache(DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.CONTINENTALNESS))));
        DensityFunction erosion = registerAndWrap(context, OVERWORLD_FUNCTIONS.erosion(), DensityFunctions.cache(DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.EROSION))));
        DensityFunction ridge = registerAndWrap(context, RIDGES, DensityFunctions.cache(DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.RIDGE))));
        context.register(RIDGES_FOLDED, peaksAndValleys(ridge));
        DensityFunction jaggedNoise = DensityFunctions.noise(lookup.getOrThrow((ResourceKey<S>) Noises.JAGGED), 1500.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        registerTerrainNoises(context, lookup2, lookup, jaggedNoise, continents, erosion, OVERWORLD_FUNCTIONS, false);
        DensityFunction continentsLarge = registerAndWrap(context, LARGE_OVERWORLD_FUNCTIONS.continents(), DensityFunctions.cache(DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.CONTINENTALNESS_LARGE))));
        DensityFunction erosionLarge = registerAndWrap(context, LARGE_OVERWORLD_FUNCTIONS.erosion(), DensityFunctions.cache(DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25d, lookup.getOrThrow((ResourceKey<S>) Noises.EROSION_LARGE))));
        registerTerrainNoises(context, lookup2, lookup, jaggedNoise, continentsLarge, erosionLarge, LARGE_OVERWORLD_FUNCTIONS, false);
        registerTerrainNoises(context, lookup2, lookup, jaggedNoise, continents, erosion, AMPLIFIED_OVERWORLD_FUNCTIONS, true);
        DensityFunction endIslands = registerAndWrap(context, END_ISLANDS, createEndIslands());
        context.register(SLOPED_CHEESE_END, DensityFunctions.add(endIslands, getFunction(lookup2, BASE_3D_NOISE_END)));
        context.register(SPAGHETTI_ROUGHNESS_FUNCTION, spaghettiRoughnessFunction(lookup));
        context.register(SPAGHETTI_2D_THICKNESS_MODULATOR, DensityFunctions.cache(DensityFunctions.mappedNoise(lookup.getOrThrow((ResourceKey<S>) Noises.SPAGHETTI_2D_THICKNESS), 2.0d, 1.0d, -0.6f, -1.3f)));
        context.register(SPAGHETTI_2D, spaghetti2D(lookup2, lookup));
        context.register(ENTRANCES, entrances(lookup2, lookup));
        context.register(NOODLE, noodle(lookup2, lookup));
        context.register(PILLARS, pillars(lookup));
    }

    private static DensityFunction createEndIslands() {
        DensityFunction distanceToMainIsland = DensityFunctions.distanceToPoint(Vec3i.ZERO, DistanceMetric.EUCLIDEAN);
        DensityFunction mainIsland = DensityFunctions.sliceY(DensityFunctions.constant(100.0f).sub(distanceToMainIsland).clamp(-100.0f, 80.0f).sub(8.0f).mul(0.0078125f), 0);
        DensityFunction outerIslands = DensityFunctions.endOuterIslands();
        return DensityFunctions.cache(DensityFunctions.max(mainIsland, outerIslands));
    }

    private static void registerTerrainNoises(final BootstrapContext<DensityFunction> context, final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises, final DensityFunction jaggedNoise, final DensityFunction continentsFunction, final DensityFunction erosionFunction, final OverworldFunctionSet<ResourceKey<DensityFunction>> names, final boolean amplified) {
        SplineFunction.Coordinate continents = new SplineFunction.Coordinate(continentsFunction);
        SplineFunction.Coordinate erosion = new SplineFunction.Coordinate(erosionFunction);
        SplineFunction.Coordinate weirdness = new SplineFunction.Coordinate(getFunction(functions, RIDGES));
        SplineFunction.Coordinate ridges = new SplineFunction.Coordinate(getFunction(functions, RIDGES_FOLDED));
        DensityFunction offset = registerAndWrap(context, names.offset(), splineWithBlending(DensityFunctions.add(DensityFunctions.constant(-0.50375f), DensityFunctions.spline(TerrainProvider.overworldOffset(continents, erosion, ridges, amplified))), DensityFunctions.blendOffset()));
        DensityFunction factor = registerAndWrap(context, names.factor(), splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldFactor(continents, erosion, weirdness, ridges, amplified)), BLENDING_FACTOR));
        DensityFunction depth = registerAndWrap(context, names.depth(), offsetToDepth(offset));
        DensityFunction unscaledJaggedness = registerAndWrap(context, names.jaggedness(), splineWithBlending(DensityFunctions.spline(TerrainProvider.overworldJaggedness(continents, erosion, weirdness, ridges, amplified)), BLENDING_JAGGEDNESS));
        DensityFunction jaggedness = DensityFunctions.cache(DensityFunctions.mul(unscaledJaggedness, jaggedNoise.halfNegative()));
        DensityFunction initialDensity = noiseGradientDensity(factor, DensityFunctions.add(depth, jaggedness));
        DensityFunction slopedCheese = registerAndWrap(context, names.slopedCheese(), DensityFunctions.cache(DensityFunctions.add(initialDensity, getFunction(functions, BASE_3D_NOISE_OVERWORLD))));
        DensityFunction surfaceLevel = registerAndWrap(context, names.preliminarySurfaceLevel(), preliminarySurfaceLevel(offset, factor, amplified));
        context.register(names.chunkSurfaceLevel(), DensityFunctions.linearUpscale(surfaceLevel, 16, 1));
        DensityFunction surfaceWithEntrances = DensityFunctions.min(slopedCheese, getFunction(functions, ENTRANCES).mul(5.0f));
        DensityFunction caves = DensityFunctions.rangeChoice(slopedCheese, -1000000.0f, SURFACE_DENSITY_THRESHOLD, surfaceWithEntrances, underground(functions, noises, slopedCheese));
        context.register(names.finalDensity(), DensityFunctions.add(DensityFunctions.min(postProcess(slideOverworld(amplified, caves), 4, 8), getFunction(functions, NOODLE)), DensityFunctions.beardifier()));
    }

    private static DensityFunction offsetToDepth(final DensityFunction offset) {
        return DensityFunctions.add(DensityFunctions.yClampedGradient(-64, 320, 1.5f, (float) DENSITY_Y_TOP), offset);
    }

    private static DensityFunction registerAndWrap(final BootstrapContext<DensityFunction> context, final ResourceKey<DensityFunction> name, final DensityFunction value) {
        return new DensityFunctions.HolderHolder(context.register(name, value));
    }

    public static DensityFunction getFunction(final HolderGetter<DensityFunction> functions, final ResourceKey<DensityFunction> name) {
        return new DensityFunctions.HolderHolder(functions.getOrThrow(name));
    }

    public static DensityFunction peaksAndValleys(final DensityFunction weirdness) {
        return DensityFunctions.mul(DensityFunctions.add(DensityFunctions.add(weirdness.abs(), DensityFunctions.constant(-0.6666667f)).abs(), DensityFunctions.constant(-0.33333334f)), DensityFunctions.constant(-3.0f));
    }

    public static float peaksAndValleys(final float weirdness) {
        return TerrainProvider.peaksAndValleys(weirdness);
    }

    private static DensityFunction spaghettiRoughnessFunction(final HolderGetter<NormalNoise> noises) {
        DensityFunction spaghettiRoughnessNoise = DensityFunctions.noise(noises.getOrThrow(Noises.SPAGHETTI_ROUGHNESS));
        DensityFunction spaghettiRoughnessModulator = DensityFunctions.mappedNoise(noises.getOrThrow(Noises.SPAGHETTI_ROUGHNESS_MODULATOR), 0.0f, -0.1f);
        return DensityFunctions.cache(DensityFunctions.mul(spaghettiRoughnessModulator, DensityFunctions.add(spaghettiRoughnessNoise.abs(), DensityFunctions.constant(-0.4f))));
    }

    private static DensityFunction entrances(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises) {
        DensityFunction spaghetti3DRarityModulator = DensityFunctions.cache(DensityFunctions.noise(noises.getOrThrow(Noises.SPAGHETTI_3D_RARITY), 2.0d, 1.0d));
        DensityFunction spaghetti3DThicknessModulator = DensityFunctions.mappedNoise(noises.getOrThrow(Noises.SPAGHETTI_3D_THICKNESS), -0.065f, -0.088f);
        DensityFunction spaghetti3DCave1 = QuantizedSpaghettiRarity.wrapRarity3d(spaghetti3DRarityModulator, noises.getOrThrow(Noises.SPAGHETTI_3D_1));
        DensityFunction spaghetti3DCave2 = QuantizedSpaghettiRarity.wrapRarity3d(spaghetti3DRarityModulator, noises.getOrThrow(Noises.SPAGHETTI_3D_2));
        DensityFunction spaghetti3DFunction = DensityFunctions.add(DensityFunctions.max(spaghetti3DCave1, spaghetti3DCave2), spaghetti3DThicknessModulator).clamp(-1.0f, 1.0f);
        DensityFunction spaghettiRoughnessFunction = getFunction(functions, SPAGHETTI_ROUGHNESS_FUNCTION);
        DensityFunction bigEntranceNoiseSource = DensityFunctions.noise(noises.getOrThrow(Noises.CAVE_ENTRANCE), 0.75d, 0.5d);
        DensityFunction bigEntrancesFunction = DensityFunctions.add(bigEntranceNoiseSource.add(0.37f), DensityFunctions.yClampedGradient(-10, 30, 0.3f, 0.0f));
        return DensityFunctions.cache(DensityFunctions.min(bigEntrancesFunction, DensityFunctions.add(spaghettiRoughnessFunction, spaghetti3DFunction)));
    }

    private static DensityFunction noodle(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises) {
        DensityFunction y = getFunction(functions, Y);
        DensityFunction noodleToggle = yLimitedInterpolatable(y, DensityFunctions.noise(noises.getOrThrow(Noises.NOODLE), 1.0d, 1.0d), -60, 320, -1, 4, 8);
        DensityFunction noodleThickness = yLimitedInterpolatable(y, DensityFunctions.mappedNoise(noises.getOrThrow(Noises.NOODLE_THICKNESS), 1.0d, 1.0d, -0.05f, -0.1f), -60, 320, 0, 4, 8);
        DensityFunction noodleRidgeA = yLimitedInterpolatable(y, DensityFunctions.noise(noises.getOrThrow(Noises.NOODLE_RIDGE_A), 2.6666666666666665d, 2.6666666666666665d), -60, 320, 0, 4, 8);
        DensityFunction noodleRidgeB = yLimitedInterpolatable(y, DensityFunctions.noise(noises.getOrThrow(Noises.NOODLE_RIDGE_B), 2.6666666666666665d, 2.6666666666666665d), -60, 320, 0, 4, 8);
        DensityFunction noodleRidged = DensityFunctions.max(noodleRidgeA.abs(), noodleRidgeB.abs()).mul(1.5f);
        return DensityFunctions.rangeChoice(noodleToggle, -1000000.0f, 0.0f, DensityFunctions.constant(64.0f), DensityFunctions.add(noodleThickness, noodleRidged));
    }

    private static DensityFunction pillars(final HolderGetter<NormalNoise> noises) {
        DensityFunction pillarNoiseSource = DensityFunctions.noise(noises.getOrThrow(Noises.PILLAR), 25.0d, 0.3d);
        DensityFunction pillarRarenessModulator = DensityFunctions.mappedNoise(noises.getOrThrow(Noises.PILLAR_RARENESS), 0.0f, -2.0f);
        DensityFunction pillarThicknessModulator = DensityFunctions.mappedNoise(noises.getOrThrow(Noises.PILLAR_THICKNESS), 0.0f, 1.1f);
        DensityFunction pillarsWithRareness = DensityFunctions.add(pillarNoiseSource.mul(2.0f), pillarRarenessModulator);
        return DensityFunctions.cache(DensityFunctions.mul(pillarsWithRareness, pillarThicknessModulator.cube()));
    }

    private static DensityFunction spaghetti2D(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises) {
        DensityFunction spaghetti2DRarityModulator = DensityFunctions.noise(noises.getOrThrow(Noises.SPAGHETTI_2D_MODULATOR), 2.0d, 1.0d);
        DensityFunction spaghetti2DCave = QuantizedSpaghettiRarity.wrapRarity2d(spaghetti2DRarityModulator, noises.getOrThrow(Noises.SPAGHETTI_2D));
        DensityFunction spaghetti2DElevationModulator = DensityFunctions.mappedNoise(noises.getOrThrow(Noises.SPAGHETTI_2D_ELEVATION), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Math.floorDiv(-64, 8), 8.0f);
        DensityFunction spaghetti2DThicknessModulator = getFunction(functions, SPAGHETTI_2D_THICKNESS_MODULATOR);
        DensityFunction slopedSpaghetti = DensityFunctions.add(DensityFunctions.cache(spaghetti2DElevationModulator), DensityFunctions.yClampedGradient(-64, 320, 8.0f, -40.0f)).abs();
        DensityFunction layerRidged = DensityFunctions.add(slopedSpaghetti, spaghetti2DThicknessModulator).cube();
        DensityFunction caveNoise = DensityFunctions.add(spaghetti2DCave, spaghetti2DThicknessModulator.mul(0.083f));
        return DensityFunctions.max(caveNoise, layerRidged).clamp(-1.0f, 1.0f);
    }

    private static DensityFunction underground(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises, final DensityFunction slopedCheese) {
        DensityFunction spaghetti2DFunction = getFunction(functions, SPAGHETTI_2D);
        DensityFunction spaghettiRoughnessFunction = getFunction(functions, SPAGHETTI_ROUGHNESS_FUNCTION);
        DensityFunction layerNoiseSource = DensityFunctions.noise(noises.getOrThrow(Noises.CAVE_LAYER), 8.0d);
        DensityFunction layerizedCavernsFunction = layerNoiseSource.square().mul(4.0f);
        DensityFunction cheese = DensityFunctions.noise(noises.getOrThrow(Noises.CAVE_CHEESE), 0.6666666666666666d);
        DensityFunction solidifedCheeseWithTopSlide = DensityFunctions.add(cheese.add(0.27f).clamp(-1.0f, 1.0f), slopedCheese.mul(-0.64f).add(1.5f).clamp(0.0f, 0.5f));
        DensityFunction baseCaveDensity = DensityFunctions.add(layerizedCavernsFunction, solidifedCheeseWithTopSlide);
        DensityFunction undergroundSubtractions = DensityFunctions.min(DensityFunctions.min(baseCaveDensity, getFunction(functions, ENTRANCES)), DensityFunctions.add(spaghetti2DFunction, spaghettiRoughnessFunction));
        DensityFunction pillarsWithoutCutoff = getFunction(functions, PILLARS);
        DensityFunction pillars = DensityFunctions.rangeChoice(pillarsWithoutCutoff, -1000000.0f, 0.03f, DensityFunctions.constant(-1000000.0f), pillarsWithoutCutoff);
        return DensityFunctions.max(undergroundSubtractions, pillars);
    }

    private static DensityFunction postProcess(final DensityFunction slide, final int cellSizeXz, final int cellSizeY) {
        DensityFunction blended = DensityFunctions.blendDensity(slide);
        return DensityFunctions.linearUpscale(DensityFunctions.mul(blended, DensityFunctions.constant(0.64f)), cellSizeXz, cellSizeY).squeeze();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static NoiseRouter overworld(final HolderGetter<DensityFunction> functions, final OverworldFunctionSet<ResourceKey<DensityFunction>> functionNames) {
        OverworldFunctionSet<U> map = functionNames.map(key -> {
            return getFunction(functions, key);
        });
        return new NoiseRouter((DensityFunction) map.temperature(), (DensityFunction) map.vegetation(), (DensityFunction) map.continents(), (DensityFunction) map.erosion(), (DensityFunction) map.depth(), getFunction(functions, RIDGES), (DensityFunction) map.chunkSurfaceLevel(), (DensityFunction) map.finalDensity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Aquifer.Config overworldAquifers(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises, final OverworldFunctionSet<ResourceKey<DensityFunction>> names) {
        DensityFunction barrierNoise = DensityFunctions.noise(noises.getOrThrow(Noises.AQUIFER_BARRIER), 0.5d);
        DensityFunction fluidLevelFloodednessNoise = DensityFunctions.noise(noises.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_FLOODEDNESS), 0.67d);
        DensityFunction fluidLevelSpreadNoise = DensityFunctions.noise(noises.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_SPREAD), 0.7142857142857143d);
        DensityFunction lavaNoise = DensityFunctions.noise(noises.getOrThrow(Noises.AQUIFER_LAVA));
        DensityFunction exclusion = OverworldBiomeBuilder.deepDarkRegion(getFunction(functions, names.erosion()), getFunction(functions, names.depth()));
        return new Aquifer.Config(barrierNoise, fluidLevelFloodednessNoise, fluidLevelSpreadNoise, lavaNoise, exclusion, getFunction(functions, names.preliminarySurfaceLevel()));
    }

    private static void registerOreVeins(final BootstrapContext<DensityFunction> context) {
        HolderGetter<S> lookup = context.lookup(Registries.DENSITY_FUNCTION);
        HolderGetter<S> lookup2 = context.lookup(Registries.NOISE);
        DensityFunction y = getFunction(lookup, Y);
        int veinMinY = Stream.of((Object[]) OreVeinRule.VeinType.values()).mapToInt(t -> {
            return t.minY;
        }).min().orElseThrow();
        int veinMaxY = Stream.of((Object[]) OreVeinRule.VeinType.values()).mapToInt(t2 -> {
            return t2.maxY;
        }).max().orElseThrow();
        int interpolatedVeinMinY = Mth.floorDiv(veinMinY, 8) * 8;
        int interpolatedVeinMaxY = (Mth.floorDiv(veinMaxY, 8) + 1) * 8;
        DensityFunction veinToggle = registerAndWrap(context, ORE_VEIN_TOGGLE, DensityFunctions.cache(yLimitedInterpolatable(y, DensityFunctions.noise(lookup2.getOrThrow((ResourceKey<S>) Noises.ORE_VEININESS), 1.5d, 1.5d), interpolatedVeinMinY, interpolatedVeinMaxY, 0, 4, 8)));
        context.register(ORE_VEIN_RICHNESS, DensityFunctions.clampedMap(veinToggle.abs(), 0.4f, 0.6f, 0.1f, 0.3f));
        DensityFunction veinMask = registerAndWrap(context, ORE_VEIN_MASK, DensityFunctions.cache(createBaseOreVeinMask(lookup2, y, veinToggle, interpolatedVeinMinY, interpolatedVeinMaxY)));
        context.register(ORE_VEIN_COPPER_DENSITY, createOreVeinDensity(OreVeinRule.VeinType.COPPER, y, veinToggle, veinMask, true));
        context.register(ORE_VEIN_IRON_DENSITY, createOreVeinDensity(OreVeinRule.VeinType.IRON, y, veinToggle, veinMask, false));
        context.register(ORE_VEIN_GAP, DensityFunctions.constant(-0.3f).sub(DensityFunctions.noise(lookup2.getOrThrow((ResourceKey<S>) Noises.ORE_GAP))));
    }

    private static DensityFunction createBaseOreVeinMask(final HolderGetter<NormalNoise> noises, final DensityFunction y, final DensityFunction toggle, final int minY, final int maxY) {
        DensityFunction veinA = yLimitedInterpolatable(y, DensityFunctions.noise(noises.getOrThrow(Noises.ORE_VEIN_A), 4.0d, 4.0d), minY, maxY, 1, 4, 8).abs();
        DensityFunction veinB = yLimitedInterpolatable(y, DensityFunctions.noise(noises.getOrThrow(Noises.ORE_VEIN_B), 4.0d, 4.0d), minY, maxY, 1, 4, 8).abs();
        return DensityFunctions.rangeChoice(toggle, -0.4f, 0.4f, DensityFunctions.constant(-1.0f), DensityFunctions.constant(ORE_THICKNESS).sub(DensityFunctions.max(veinA, veinB)));
    }

    private static DensityFunction createOreVeinDensity(final OreVeinRule.VeinType type, final DensityFunction y, final DensityFunction toggle, final DensityFunction baseVeinMask, final boolean whenTogglePositive) {
        DensityFunction noVein = DensityFunctions.constant(-1.0f);
        DensityFunction distanceFromEdge = DensityFunctions.min(DensityFunctions.constant(type.maxY).sub(y), y.sub(type.minY));
        DensityFunction edgeRoundoff = DensityFunctions.clampedMap(distanceFromEdge, 0.0f, 20.0f, -0.2f, 0.0f);
        DensityFunction veininess = whenTogglePositive ? toggle : toggle.negate();
        return DensityFunctions.rangeChoice(y, type.minY, type.maxY, DensityFunctions.rangeChoice(baseVeinMask, 0.0f, 1000000.0f, DensityFunctions.rangeChoice(veininess.sub(0.4f).add(edgeRoundoff), 0.0f, 1000000.0f, DensityFunctions.constant(0.7f), noVein), noVein), noVein);
    }

    private static DensityFunction slideOverworld(final boolean isAmplified, final DensityFunction caves) {
        return slide(caves, -64, 384, isAmplified ? 16 : 80, isAmplified ? 0 : 64, -0.078125f, 0, 24, isAmplified ? 0.4f : 0.1171875f);
    }

    private static DensityFunction slideNetherLike(final HolderGetter<DensityFunction> functions, final int minY, final int height) {
        return slide(getFunction(functions, BASE_3D_NOISE_NETHER), minY, height, 24, 0, 0.9375f, -8, 24, 2.5f);
    }

    private static DensityFunction slideEndLike(final DensityFunction caves, final int minY, final int height) {
        return slide(caves, minY, height, 72, -184, -23.4375f, 4, 32, -0.234375f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static NoiseRouter nether(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises) {
        DensityFunction temperature = DensityFunctions.shiftedNoise2d(DensityFunctions.zero(), DensityFunctions.zero(), 0.25d, noises.getOrThrow(Noises.TEMPERATURE_NETHER));
        DensityFunction vegetation = DensityFunctions.shiftedNoise2d(DensityFunctions.zero(), DensityFunctions.zero(), 0.25d, noises.getOrThrow(Noises.VEGETATION_NETHER));
        DensityFunction slide = slideNetherLike(functions, 0, 128);
        DensityFunction fullNoise = DensityFunctions.add(postProcess(slide, 4, 8), DensityFunctions.beardifier());
        return new NoiseRouter(temperature, vegetation, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), fullNoise);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static NoiseRouter caves(final HolderGetter<DensityFunction> functions) {
        DensityFunction slide = slideNetherLike(functions, -64, 192);
        return simpleRouter(DensityFunctions.add(postProcess(slide, 4, 8), DensityFunctions.beardifier()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static NoiseRouter floatingIslands(final HolderGetter<DensityFunction> functions, final HolderGetter<NormalNoise> noises) {
        DensityFunction slide = slideEndLike(getFunction(functions, BASE_3D_NOISE_END), 0, 256);
        return simpleRouter(DensityFunctions.add(postProcess(slide, 8, 4), DensityFunctions.beardifier()));
    }

    private static DensityFunction slideEnd(final DensityFunction caves) {
        return slideEndLike(caves, 0, 128);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static NoiseRouter end(final HolderGetter<DensityFunction> functions) {
        DensityFunction islands = getFunction(functions, END_ISLANDS);
        DensityFunction fullNoise = DensityFunctions.add(postProcess(slideEnd(getFunction(functions, SLOPED_CHEESE_END)), 8, 4), DensityFunctions.beardifier());
        return new NoiseRouter(DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), islands, DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), fullNoise);
    }

    private static NoiseRouter simpleRouter(final DensityFunction fullNoise) {
        return new NoiseRouter(DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), DensityFunctions.zero(), fullNoise);
    }

    public static NoiseRouter none() {
        return simpleRouter(DensityFunctions.zero());
    }

    private static DensityFunction splineWithBlending(final DensityFunction spline, final DensityFunction blendingTarget) {
        return DensityFunctions.cache(DensityFunctions.lerp(DensityFunctions.blendAlpha(), blendingTarget, spline));
    }

    private static DensityFunction noiseGradientDensity(final DensityFunction factor, final DensityFunction depthWithJaggedness) {
        DensityFunction gradientUnscaled = DensityFunctions.mul(depthWithJaggedness, factor);
        return gradientUnscaled.quarterNegative().mul(4.0f);
    }

    private static DensityFunction preliminarySurfaceLevel(final DensityFunction offset, final DensityFunction factor, final boolean amplified) {
        DensityFunction upperBound = DensityFunctions.remap(DensityFunctions.sub(DensityFunctions.div(DensityFunctions.constant(0.2734375f), factor), offset), 1.5f, DENSITY_Y_TOP, -64.0f, 320.0f);
        DensityFunction upperBound2 = upperBound.clamp(-40.0f, 320.0f);
        DensityFunction density = DensityFunctions.add(slideOverworld(amplified, DensityFunctions.add(noiseGradientDensity(factor, offsetToDepth(offset)), DensityFunctions.constant(CHEESE_NOISE_TARGET)).clamp(-64.0f, 64.0f)), DensityFunctions.constant(-0.390625f));
        return DensityFunctions.findTopSurface(density, upperBound2, -64, 8);
    }

    private static DensityFunction yLimitedInterpolatable(final DensityFunction y, final DensityFunction whenInRange, final int minYInclusive, final int maxYInclusive, final int whenOutOfRange, final int cellSizeXz, final int cellSizeY) {
        return DensityFunctions.linearUpscale(DensityFunctions.rangeChoice(y, minYInclusive, maxYInclusive + 1, whenInRange, DensityFunctions.constant(whenOutOfRange)), cellSizeXz, cellSizeY);
    }

    private static DensityFunction slide(final DensityFunction caves, final int minY, final int height, final int topStartY, final int topEndY, final float topTarget, final int bottomStartY, final int bottomEndY, final float bottomTarget) {
        DensityFunction topFactor = DensityFunctions.yClampedGradient((minY + height) - topStartY, (minY + height) - topEndY, 1.0f, 0.0f);
        DensityFunction noiseValue = DensityFunctions.lerp(topFactor, topTarget, caves);
        DensityFunction bottomFactor = DensityFunctions.yClampedGradient(minY + bottomStartY, minY + bottomEndY, 0.0f, 1.0f);
        return DensityFunctions.lerp(bottomFactor, bottomTarget, noiseValue);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/NoiseRouterData$QuantizedSpaghettiRarity.class */
    public static final class QuantizedSpaghettiRarity {
        protected QuantizedSpaghettiRarity() {
        }

        public static DensityFunction wrapRarity2d(final DensityFunction input, final Holder<NormalNoise> noise) {
            return DensityFunctions.intervalSelect(input, FloatList.of(new float[]{-0.75f, -0.5f, 0.5f, 0.75f}), List.of(noiseFunctionForRarity(noise, 0.5f), noiseFunctionForRarity(noise, 0.75f), noiseFunctionForRarity(noise, 1.0f), noiseFunctionForRarity(noise, 2.0f), noiseFunctionForRarity(noise, 3.0f))).abs();
        }

        public static DensityFunction wrapRarity3d(final DensityFunction input, final Holder<NormalNoise> noise) {
            return DensityFunctions.intervalSelect(input, FloatList.of(-0.5f, 0.0f, 0.5f), List.of(noiseFunctionForRarity(noise, 0.75f), noiseFunctionForRarity(noise, 1.0f), noiseFunctionForRarity(noise, 1.5f), noiseFunctionForRarity(noise, 2.0f))).abs();
        }

        private static DensityFunction noiseFunctionForRarity(final Holder<NormalNoise> noise, final float rarity) {
            return DensityFunctions.noise(noise, 1.0d / rarity, 1.0d / rarity).mul(rarity);
        }
    }
}
