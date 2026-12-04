package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.OverworldFunctionSet;
import net.minecraft.world.level.levelgen.SpawnTargetPoint;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;

/* loaded from: client (1).jar:net/minecraft/world/level/biome/OverworldBiomeBuilder.class */
public final class OverworldBiomeBuilder {
    private static final float VALLEY_SIZE = 0.05f;
    private static final float LOW_START = 0.26666668f;
    public static final float HIGH_START = 0.4f;
    private static final float HIGH_END = 0.93333334f;
    private static final float PEAK_SIZE = 0.1f;
    public static final float PEAK_START = 0.56666666f;
    private static final float PEAK_END = 0.7666667f;
    public static final float NEAR_INLAND_START = -0.11f;
    public static final float MID_INLAND_START = 0.03f;
    public static final float FAR_INLAND_START = 0.3f;
    public static final float EROSION_INDEX_1_START = -0.78f;
    public static final float EROSION_INDEX_2_START = -0.375f;
    private static final float EROSION_DEEP_DARK_DRYNESS_THRESHOLD = -0.225f;
    private static final float DEPTH_DEEP_DARK_DRYNESS_THRESHOLD = 0.9f;
    private final Climate.Parameter FULL_RANGE = Climate.Parameter.span(-1.0f, 1.0f);
    private final Climate.Parameter[] temperatures = {Climate.Parameter.span(-1.0f, -0.45f), Climate.Parameter.span(-0.45f, -0.15f), Climate.Parameter.span(-0.15f, 0.2f), Climate.Parameter.span(0.2f, 0.55f), Climate.Parameter.span(0.55f, 1.0f)};
    private final Climate.Parameter[] humidities = {Climate.Parameter.span(-1.0f, -0.35f), Climate.Parameter.span(-0.35f, -0.1f), Climate.Parameter.span(-0.1f, 0.1f), Climate.Parameter.span(0.1f, 0.3f), Climate.Parameter.span(0.3f, 1.0f)};
    private final Climate.Parameter[] erosions = {Climate.Parameter.span(-1.0f, -0.78f), Climate.Parameter.span(-0.78f, -0.375f), Climate.Parameter.span(-0.375f, -0.2225f), Climate.Parameter.span(-0.2225f, 0.05f), Climate.Parameter.span(0.05f, 0.45f), Climate.Parameter.span(0.45f, 0.55f), Climate.Parameter.span(0.55f, 1.0f)};
    private final Climate.Parameter FROZEN_RANGE = this.temperatures[0];
    private final Climate.Parameter UNFROZEN_RANGE = Climate.Parameter.span(this.temperatures[1], this.temperatures[4]);
    private final Climate.Parameter mushroomFieldsContinentalness = Climate.Parameter.span(-1.2f, -1.05f);
    private final Climate.Parameter deepOceanContinentalness = Climate.Parameter.span(-1.05f, -0.455f);
    private final Climate.Parameter oceanContinentalness = Climate.Parameter.span(-0.455f, -0.19f);
    private final Climate.Parameter coastContinentalness = Climate.Parameter.span(-0.19f, -0.11f);
    private final Climate.Parameter inlandContinentalness = Climate.Parameter.span(-0.11f, 0.55f);
    private final Climate.Parameter nearInlandContinentalness = Climate.Parameter.span(-0.11f, 0.03f);
    private final Climate.Parameter midInlandContinentalness = Climate.Parameter.span(0.03f, 0.3f);
    private final Climate.Parameter farInlandContinentalness = Climate.Parameter.span(0.3f, 1.0f);
    private final ResourceKey<Biome>[][] OCEANS = {new ResourceKey[]{Biomes.DEEP_FROZEN_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN}, new ResourceKey[]{Biomes.FROZEN_OCEAN, Biomes.COLD_OCEAN, Biomes.OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.WARM_OCEAN}};
    private final ResourceKey<Biome>[][] MIDDLE_BIOMES = {new ResourceKey[]{Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA}, new ResourceKey[]{Biomes.PLAINS, Biomes.PLAINS, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA}, new ResourceKey[]{Biomes.FLOWER_FOREST, Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST}, new ResourceKey[]{Biomes.SAVANNA, Biomes.SAVANNA, Biomes.FOREST, Biomes.JUNGLE, Biomes.JUNGLE}, new ResourceKey[]{Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT, Biomes.DESERT}};
    private final ResourceKey<Biome>[][] MIDDLE_BIOMES_VARIANT = {new ResourceKey[]{Biomes.ICE_SPIKES, null, Biomes.SNOWY_TAIGA, null, null}, new ResourceKey[]{Biomes.DAPPLED_FOREST, null, null, null, Biomes.OLD_GROWTH_PINE_TAIGA}, new ResourceKey[]{Biomes.SUNFLOWER_PLAINS, null, null, Biomes.OLD_GROWTH_BIRCH_FOREST, null}, new ResourceKey[]{null, null, Biomes.PLAINS, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE}, new ResourceKey[]{null, null, null, null, null}};
    private final ResourceKey<Biome>[][] PLATEAU_BIOMES = {new ResourceKey[]{Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.SNOWY_TAIGA}, new ResourceKey[]{Biomes.MEADOW, Biomes.MEADOW, Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA}, new ResourceKey[]{Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.MEADOW, Biomes.PALE_GARDEN}, new ResourceKey[]{Biomes.SAVANNA_PLATEAU, Biomes.SAVANNA_PLATEAU, Biomes.FOREST, Biomes.FOREST, Biomes.JUNGLE}, new ResourceKey[]{Biomes.BADLANDS, Biomes.BADLANDS, Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.WOODED_BADLANDS}};
    private final ResourceKey<Biome>[][] PLATEAU_BIOMES_VARIANT = {new ResourceKey[]{Biomes.ICE_SPIKES, null, null, null, null}, new ResourceKey[]{Biomes.CHERRY_GROVE, null, Biomes.MEADOW, Biomes.MEADOW, Biomes.OLD_GROWTH_PINE_TAIGA}, new ResourceKey[]{Biomes.CHERRY_GROVE, Biomes.CHERRY_GROVE, Biomes.FOREST, Biomes.BIRCH_FOREST, null}, new ResourceKey[]{null, null, null, null, null}, new ResourceKey[]{Biomes.ERODED_BADLANDS, Biomes.ERODED_BADLANDS, null, null, null}};
    private final ResourceKey<Biome>[][] SHATTERED_BIOMES = {new ResourceKey[]{Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST}, new ResourceKey[]{Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST}, new ResourceKey[]{Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_FOREST}, new ResourceKey[]{null, null, null, null, null}, new ResourceKey[]{null, null, null, null, null}};

    public List<SpawnTargetPoint> spawnTarget(final OverworldFunctionSet<Holder<DensityFunction>> functions, final Holder<DensityFunction> weirdness) {
        Climate.Parameter inland = Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE);
        return List.of(new SpawnTargetPoint(Map.of(functions.temperature(), this.FULL_RANGE, functions.vegetation(), this.FULL_RANGE, functions.continents(), inland, functions.erosion(), this.FULL_RANGE, weirdness, Climate.Parameter.span(-1.0f, -0.16f))), new SpawnTargetPoint(Map.of(functions.temperature(), this.FULL_RANGE, functions.vegetation(), this.FULL_RANGE, functions.continents(), inland, functions.erosion(), this.FULL_RANGE, weirdness, Climate.Parameter.span(0.16f, 1.0f))));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void addBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        if (SharedConstants.debugGenerateSquareTerrainWithoutNoise) {
            addDebugBiomes(biomes);
            return;
        }
        addOffCoastBiomes(biomes);
        addInlandBiomes(biomes);
        addUndergroundBiomes(biomes);
    }

    private void addDebugBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        float[] locations;
        float[] locations2;
        HolderLookup.Provider builtIns = new RegistrySetBuilder().add(Registries.DENSITY_FUNCTION, NoiseRouterData::bootstrap).add(Registries.NOISE, NoiseData::bootstrap).build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        HolderGetter<DensityFunction> densityFunctions = builtIns.lookupOrThrow((ResourceKey) Registries.DENSITY_FUNCTION);
        SplineFunction.Coordinate continents = new SplineFunction.Coordinate(new DensityFunctions.HolderHolder(densityFunctions.getOrThrow(NoiseRouterData.OVERWORLD_FUNCTIONS.continents())));
        SplineFunction.Coordinate erosion = new SplineFunction.Coordinate(new DensityFunctions.HolderHolder(densityFunctions.getOrThrow(NoiseRouterData.OVERWORLD_FUNCTIONS.erosion())));
        SplineFunction.Coordinate ridges = new SplineFunction.Coordinate(new DensityFunctions.HolderHolder(densityFunctions.getOrThrow(NoiseRouterData.RIDGES_FOLDED)));
        biomes.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.01f), Biomes.PLAINS));
        CubicSpline<?> erosionOffsetSpline = TerrainProvider.buildErosionOffsetSpline(erosion, ridges, -0.15f, 0.0f, 0.0f, 0.1f, 0.0f, -0.03f, false, false, Float2FloatFunction.identity());
        if (erosionOffsetSpline instanceof CubicSpline.Multipoint) {
            CubicSpline.Multipoint<?> multipoint = (CubicSpline.Multipoint) erosionOffsetSpline;
            ResourceKey<Biome> biome = Biomes.DESERT;
            for (float location : multipoint.locations()) {
                biomes.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(location), Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.0f), biome));
                biome = biome == Biomes.DESERT ? Biomes.BADLANDS : Biomes.DESERT;
            }
        }
        CubicSpline<?> overworldOffset = TerrainProvider.overworldOffset(continents, erosion, ridges, false);
        if (overworldOffset instanceof CubicSpline.Multipoint) {
            CubicSpline.Multipoint<?> multipoint2 = (CubicSpline.Multipoint) overworldOffset;
            for (float location2 : multipoint2.locations()) {
                biomes.accept(Pair.of(Climate.parameters(this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.point(location2), this.FULL_RANGE, Climate.Parameter.point(0.0f), this.FULL_RANGE, 0.0f), Biomes.SNOWY_TAIGA));
            }
        }
    }

    private void addOffCoastBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        addSurfaceBiome(biomes, this.FULL_RANGE, this.FULL_RANGE, this.mushroomFieldsContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.MUSHROOM_FIELDS);
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            addSurfaceBiome(biomes, temperature, this.FULL_RANGE, this.deepOceanContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, this.OCEANS[0][temperatureIndex]);
            addSurfaceBiome(biomes, temperature, this.FULL_RANGE, this.oceanContinentalness, this.FULL_RANGE, this.FULL_RANGE, 0.0f, this.OCEANS[1][temperatureIndex]);
        }
    }

    private void addInlandBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        addMidSlice(biomes, Climate.Parameter.span(-1.0f, -0.93333334f));
        addHighSlice(biomes, Climate.Parameter.span(-0.93333334f, -0.7666667f));
        addPeaks(biomes, Climate.Parameter.span(-0.7666667f, -0.56666666f));
        addHighSlice(biomes, Climate.Parameter.span(-0.56666666f, -0.4f));
        addMidSlice(biomes, Climate.Parameter.span(-0.4f, -0.26666668f));
        addLowSlice(biomes, Climate.Parameter.span(-0.26666668f, -0.05f));
        addValleys(biomes, Climate.Parameter.span(-0.05f, 0.05f));
        addLowSlice(biomes, Climate.Parameter.span(0.05f, (float) LOW_START));
        addMidSlice(biomes, Climate.Parameter.span((float) LOW_START, 0.4f));
        addHighSlice(biomes, Climate.Parameter.span(0.4f, 0.56666666f));
        addPeaks(biomes, Climate.Parameter.span(0.56666666f, (float) PEAK_END));
        addHighSlice(biomes, Climate.Parameter.span((float) PEAK_END, (float) HIGH_END));
        addMidSlice(biomes, Climate.Parameter.span((float) HIGH_END, 1.0f));
    }

    private void addPeaks(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> middleBiome = pickMiddleBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHot = pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHotOrSlopeIfCold = pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> plateauBiome = pickPlateauBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> shatteredBiome = pickShatteredBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> shatteredBiomeOrWindsweptSavanna = maybePickWindsweptSavannaBiome(temperatureIndex, humidityIndex, weirdness, shatteredBiome);
                ResourceKey<Biome> peakBiome = pickPeakBiome(temperatureIndex, humidityIndex, weirdness);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0f, peakBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[1], weirdness, 0.0f, middleBiomeOrBadlandsIfHotOrSlopeIfCold);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], weirdness, 0.0f, peakBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], weirdness, 0.0f, plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[3], weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[3], weirdness, 0.0f, plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[5], weirdness, 0.0f, shatteredBiomeOrWindsweptSavanna);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0f, shatteredBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, middleBiome);
            }
        }
    }

    private void addHighSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> middleBiome = pickMiddleBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHot = pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHotOrSlopeIfCold = pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> plateauBiome = pickPlateauBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> shatteredBiome = pickShatteredBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrWindsweptSavanna = maybePickWindsweptSavannaBiome(temperatureIndex, humidityIndex, weirdness, middleBiome);
                ResourceKey<Biome> slopeBiome = pickSlopeBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> peakBiome = pickPeakBiome(temperatureIndex, humidityIndex, weirdness);
                addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[0], weirdness, 0.0f, slopeBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0f, peakBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[1], weirdness, 0.0f, middleBiomeOrBadlandsIfHotOrSlopeIfCold);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], weirdness, 0.0f, slopeBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], weirdness, 0.0f, plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[3], weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[3], weirdness, 0.0f, plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[5], weirdness, 0.0f, middleBiomeOrWindsweptSavanna);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0f, shatteredBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, middleBiome);
            }
        }
    }

    private void addMidSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness) {
        addSurfaceBiome(biomes, this.FULL_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[2]), weirdness, 0.0f, Biomes.STONY_SHORE);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.SWAMP);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.MANGROVE_SWAMP);
        int temperatureIndex = 0;
        while (temperatureIndex < this.temperatures.length) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> middleBiome = pickMiddleBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHot = pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHotOrSlopeIfCold = pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> shatteredBiome = pickShatteredBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> plateauBiome = pickPlateauBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> beachBiome = pickBeachBiome(temperatureIndex, humidityIndex);
                ResourceKey<Biome> middleBiomeOrWindsweptSavanna = maybePickWindsweptSavannaBiome(temperatureIndex, humidityIndex, weirdness, middleBiome);
                ResourceKey<Biome> shatteredCoastBiome = pickShatteredCoastBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> slopeBiome = pickSlopeBiome(temperatureIndex, humidityIndex, weirdness);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0f, slopeBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.midInlandContinentalness), this.erosions[1], weirdness, 0.0f, middleBiomeOrBadlandsIfHotOrSlopeIfCold);
                addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[1], weirdness, 0.0f, temperatureIndex == 0 ? slopeBiome : plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[2], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[2], weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[2], weirdness, 0.0f, plateauBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.nearInlandContinentalness), this.erosions[3], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[3], weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                if (weirdness.max() < 0) {
                    addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[4], weirdness, 0.0f, beachBiome);
                    addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0f, middleBiome);
                } else {
                    addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0f, middleBiome);
                }
                addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[5], weirdness, 0.0f, shatteredCoastBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[5], weirdness, 0.0f, middleBiomeOrWindsweptSavanna);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0f, shatteredBiome);
                if (weirdness.max() < 0) {
                    addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[6], weirdness, 0.0f, beachBiome);
                } else {
                    addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[6], weirdness, 0.0f, middleBiome);
                }
                if (temperatureIndex == 0) {
                    addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, middleBiome);
                }
            }
            temperatureIndex++;
        }
    }

    private void addLowSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness) {
        addSurfaceBiome(biomes, this.FULL_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[2]), weirdness, 0.0f, Biomes.STONY_SHORE);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.SWAMP);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.MANGROVE_SWAMP);
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> middleBiome = pickMiddleBiome(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHot = pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> middleBiomeOrBadlandsIfHotOrSlopeIfCold = pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(temperatureIndex, humidityIndex, weirdness);
                ResourceKey<Biome> beachBiome = pickBeachBiome(temperatureIndex, humidityIndex);
                ResourceKey<Biome> middleBiomeOrWindsweptSavanna = maybePickWindsweptSavannaBiome(temperatureIndex, humidityIndex, weirdness, middleBiome);
                ResourceKey<Biome> shatteredCoastBiome = pickShatteredCoastBiome(temperatureIndex, humidityIndex, weirdness);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, middleBiomeOrBadlandsIfHotOrSlopeIfCold);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
                addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, Climate.Parameter.span(this.erosions[3], this.erosions[4]), weirdness, 0.0f, beachBiome);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[5], weirdness, 0.0f, shatteredCoastBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[5], weirdness, 0.0f, middleBiomeOrWindsweptSavanna);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0f, middleBiome);
                addSurfaceBiome(biomes, temperature, humidity, this.coastContinentalness, this.erosions[6], weirdness, 0.0f, beachBiome);
                if (temperatureIndex == 0) {
                    addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, middleBiome);
                }
            }
        }
    }

    private void addValleys(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness) {
        addSurfaceBiome(biomes, this.FROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, weirdness.max() < 0 ? Biomes.STONY_SHORE : Biomes.FROZEN_RIVER);
        addSurfaceBiome(biomes, this.UNFROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, weirdness.max() < 0 ? Biomes.STONY_SHORE : Biomes.RIVER);
        addSurfaceBiome(biomes, this.FROZEN_RANGE, this.FULL_RANGE, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, Biomes.FROZEN_RIVER);
        addSurfaceBiome(biomes, this.UNFROZEN_RANGE, this.FULL_RANGE, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, Biomes.RIVER);
        addSurfaceBiome(biomes, this.FROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[5]), weirdness, 0.0f, Biomes.FROZEN_RIVER);
        addSurfaceBiome(biomes, this.UNFROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.coastContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[5]), weirdness, 0.0f, Biomes.RIVER);
        addSurfaceBiome(biomes, this.FROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, this.erosions[6], weirdness, 0.0f, Biomes.FROZEN_RIVER);
        addSurfaceBiome(biomes, this.UNFROZEN_RANGE, this.FULL_RANGE, this.coastContinentalness, this.erosions[6], weirdness, 0.0f, Biomes.RIVER);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[1], this.temperatures[2]), this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.SWAMP);
        addSurfaceBiome(biomes, Climate.Parameter.span(this.temperatures[3], this.temperatures[4]), this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.MANGROVE_SWAMP);
        addSurfaceBiome(biomes, this.FROZEN_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0f, Biomes.FROZEN_RIVER);
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> middleBiomeOrBadlandsIfHot = pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
                addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0f, middleBiomeOrBadlandsIfHot);
            }
        }
    }

    private void addUndergroundBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(-1.0f, 0.7f), Climate.Parameter.span(0.8f, 1.0f), this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.DRIPSTONE_CAVES);
        addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(0.7f, 1.0f), this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, 0.0f, Biomes.LUSH_CAVES);
        addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(-1.0f, 0.7f), Climate.Parameter.span(this.coastContinentalness, this.inlandContinentalness), Climate.Parameter.span(this.erosions[5], this.erosions[6]), Climate.Parameter.span(-1.1f, -0.85f), 0.0f, Biomes.SULFUR_CAVES);
        addBottomBiome(biomes, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.erosions[0], this.erosions[1]), this.FULL_RANGE, 0.0f, Biomes.DEEP_DARK);
        addUndergroundBiome(biomes, Climate.Parameter.span(-1.0f, -0.8f), Climate.Parameter.span(-1.0f, 0.7f), Climate.Parameter.span(this.deepOceanContinentalness, this.oceanContinentalness), this.FULL_RANGE, Climate.Parameter.span(0.5f, 1.1f), 0.0f, Biomes.ICE_CAVES);
    }

    private ResourceKey<Biome> pickMiddleBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        if (weirdness.max() < 0) {
            return this.MIDDLE_BIOMES[temperatureIndex][humidityIndex];
        }
        ResourceKey<Biome> variant = this.MIDDLE_BIOMES_VARIANT[temperatureIndex][humidityIndex];
        return variant == null ? this.MIDDLE_BIOMES[temperatureIndex][humidityIndex] : variant;
    }

    private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHot(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        return temperatureIndex == 4 ? pickBadlandsBiome(humidityIndex, weirdness) : pickMiddleBiome(temperatureIndex, humidityIndex, weirdness);
    }

    private ResourceKey<Biome> pickMiddleBiomeOrBadlandsIfHotOrSlopeIfCold(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        return temperatureIndex == 0 ? pickSlopeBiome(temperatureIndex, humidityIndex, weirdness) : pickMiddleBiomeOrBadlandsIfHot(temperatureIndex, humidityIndex, weirdness);
    }

    private ResourceKey<Biome> maybePickWindsweptSavannaBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness, final ResourceKey<Biome> underlyingBiome) {
        if (temperatureIndex > 1 && humidityIndex < 4 && weirdness.max() >= 0) {
            return Biomes.WINDSWEPT_SAVANNA;
        }
        return underlyingBiome;
    }

    private ResourceKey<Biome> pickShatteredCoastBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        ResourceKey<Biome> beachOrMiddleBiome = weirdness.max() >= 0 ? pickMiddleBiome(temperatureIndex, humidityIndex, weirdness) : pickBeachBiome(temperatureIndex, humidityIndex);
        return maybePickWindsweptSavannaBiome(temperatureIndex, humidityIndex, weirdness, beachOrMiddleBiome);
    }

    private ResourceKey<Biome> pickBeachBiome(final int temperatureIndex, final int humidityIndex) {
        if (temperatureIndex == 0) {
            return Biomes.SNOWY_BEACH;
        }
        if (temperatureIndex == 4) {
            return Biomes.DESERT;
        }
        return Biomes.BEACH;
    }

    private ResourceKey<Biome> pickBadlandsBiome(final int humidityIndex, final Climate.Parameter weirdness) {
        if (humidityIndex < 2) {
            return weirdness.max() < 0 ? Biomes.BADLANDS : Biomes.ERODED_BADLANDS;
        } else if (humidityIndex < 3) {
            return Biomes.BADLANDS;
        } else {
            return Biomes.WOODED_BADLANDS;
        }
    }

    private ResourceKey<Biome> pickPlateauBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        ResourceKey<Biome> variant;
        if (weirdness.max() >= 0 && (variant = this.PLATEAU_BIOMES_VARIANT[temperatureIndex][humidityIndex]) != null) {
            return variant;
        }
        return this.PLATEAU_BIOMES[temperatureIndex][humidityIndex];
    }

    private ResourceKey<Biome> pickPeakBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        if (temperatureIndex <= 2) {
            return weirdness.max() < 0 ? Biomes.JAGGED_PEAKS : Biomes.FROZEN_PEAKS;
        } else if (temperatureIndex == 3) {
            return Biomes.STONY_PEAKS;
        } else {
            return pickBadlandsBiome(humidityIndex, weirdness);
        }
    }

    private ResourceKey<Biome> pickSlopeBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        if (temperatureIndex >= 3) {
            return pickPlateauBiome(temperatureIndex, humidityIndex, weirdness);
        }
        if (humidityIndex <= 1) {
            return Biomes.SNOWY_SLOPES;
        }
        return Biomes.GROVE;
    }

    private ResourceKey<Biome> pickShatteredBiome(final int temperatureIndex, final int humidityIndex, final Climate.Parameter weirdness) {
        ResourceKey<Biome> biome = this.SHATTERED_BIOMES[temperatureIndex][humidityIndex];
        return biome == null ? pickMiddleBiome(temperatureIndex, humidityIndex, weirdness) : biome;
    }

    private void addSurfaceBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter weirdness, final float offset, final ResourceKey<Biome> second) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0f), weirdness, offset), second));
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0f), weirdness, offset), second));
    }

    private void addUndergroundBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter weirdness, final float offset, final ResourceKey<Biome> biome) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.span(0.2f, 0.9f), weirdness, offset), biome));
    }

    private void addBottomBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter temperature, final Climate.Parameter humidity, final Climate.Parameter continentalness, final Climate.Parameter erosion, final Climate.Parameter weirdness, final float offset, final ResourceKey<Biome> biome) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.1f), weirdness, offset), biome));
    }

    public static DensityFunction deepDarkRegion(final DensityFunction erosion, final DensityFunction depth) {
        return DensityFunctions.min(DensityFunctions.sub(DensityFunctions.constant(EROSION_DEEP_DARK_DRYNESS_THRESHOLD), erosion), DensityFunctions.max(depth.sub(0.9f), DensityFunctions.constant(0.0f)));
    }

    public static String getDebugStringForPeaksAndValleys(final double peaksAndValleys) {
        if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.05f)) {
            return "Valley";
        }
        if (peaksAndValleys < NoiseRouterData.peaksAndValleys((float) LOW_START)) {
            return "Low";
        }
        if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.4f)) {
            return "Mid";
        }
        if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.56666666f)) {
            return "High";
        }
        return "Peak";
    }

    public String getDebugStringForContinentalness(final double continentalness) {
        double continentalnessQuantized = Climate.quantizeCoord((float) continentalness);
        if (continentalnessQuantized < this.mushroomFieldsContinentalness.max()) {
            return "Mushroom fields";
        }
        if (continentalnessQuantized < this.deepOceanContinentalness.max()) {
            return "Deep ocean";
        }
        if (continentalnessQuantized < this.oceanContinentalness.max()) {
            return "Ocean";
        }
        if (continentalnessQuantized < this.coastContinentalness.max()) {
            return "Coast";
        }
        if (continentalnessQuantized < this.nearInlandContinentalness.max()) {
            return "Near inland";
        }
        if (continentalnessQuantized < this.midInlandContinentalness.max()) {
            return "Mid inland";
        }
        return "Far inland";
    }

    public String getDebugStringForErosion(final double erosion) {
        return getDebugStringForNoiseValue(erosion, this.erosions);
    }

    public String getDebugStringForTemperature(final double temperature) {
        return getDebugStringForNoiseValue(temperature, this.temperatures);
    }

    public String getDebugStringForHumidity(final double humidity) {
        return getDebugStringForNoiseValue(humidity, this.humidities);
    }

    private static String getDebugStringForNoiseValue(final double noiseValue, final Climate.Parameter[] array) {
        double noiseValueQuantized = Climate.quantizeCoord((float) noiseValue);
        for (int i = 0; i < array.length; i++) {
            if (noiseValueQuantized < array[i].max()) {
                return i;
            }
        }
        return "?";
    }

    @VisibleForDebug
    public Climate.Parameter[] getTemperatureThresholds() {
        return this.temperatures;
    }

    @VisibleForDebug
    public Climate.Parameter[] getHumidityThresholds() {
        return this.humidities;
    }

    @VisibleForDebug
    public Climate.Parameter[] getErosionThresholds() {
        return this.erosions;
    }

    @VisibleForDebug
    public Climate.Parameter[] getContinentalnessThresholds() {
        return new Climate.Parameter[]{this.mushroomFieldsContinentalness, this.deepOceanContinentalness, this.oceanContinentalness, this.coastContinentalness, this.nearInlandContinentalness, this.midInlandContinentalness, this.farInlandContinentalness};
    }

    @VisibleForDebug
    public Climate.Parameter[] getPeaksAndValleysThresholds() {
        return new Climate.Parameter[]{Climate.Parameter.span(-2.0f, NoiseRouterData.peaksAndValleys(0.05f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.05f), NoiseRouterData.peaksAndValleys((float) LOW_START)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys((float) LOW_START), NoiseRouterData.peaksAndValleys(0.4f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.4f), NoiseRouterData.peaksAndValleys(0.56666666f)), Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.56666666f), 2.0f)};
    }

    @VisibleForDebug
    public Climate.Parameter[] getWeirdnessThresholds() {
        return new Climate.Parameter[]{Climate.Parameter.span(-2.0f, 0.0f), Climate.Parameter.span(0.0f, 2.0f)};
    }
}
