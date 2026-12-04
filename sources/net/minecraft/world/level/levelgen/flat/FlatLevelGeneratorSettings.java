package net.minecraft.world.level.levelgen.flat;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.FillLayerFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/flat/FlatLevelGeneratorSettings.class */
public class FlatLevelGeneratorSettings {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<FlatLevelGeneratorSettings> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(RegistryCodecs.holderSet(Registries.STRUCTURE_SET).lenientOptionalFieldOf("structure_overrides").forGetter(c -> {
            return c.structureOverrides;
        }), FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter((v0) -> {
            return v0.getLayersInfo();
        }), ExtraCodecs.optionalAlwaysPresentFieldOf(Codec.BOOL, "lakes", false).forGetter(s -> {
            return Boolean.valueOf(s.addLakes);
        }), ExtraCodecs.optionalAlwaysPresentFieldOf(Codec.BOOL, "features", false).forGetter(s2 -> {
            return Boolean.valueOf(s2.decoration);
        }), Biome.CODEC.lenientOptionalFieldOf("biome").orElseGet(Optional::empty).forGetter(s3 -> {
            return Optional.of(s3.biome);
        }), RegistryOps.retrieveElement(Biomes.PLAINS), RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND), RegistryOps.retrieveElement(MiscOverworldPlacements.LAKE_LAVA_SURFACE)).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8) -> {
            return new FlatLevelGeneratorSettings(v1, v2, v3, v4, v5, v6, v7, v8);
        });
    }).comapFlatMap(FlatLevelGeneratorSettings::validateHeight, Function.identity()).stable();
    private final Optional<HolderSet<StructureSet>> structureOverrides;
    private final List<FlatLayerInfo> layersInfo;
    private final Holder<Biome> biome;
    private final List<BlockState> layers;
    private boolean voidGen;
    private boolean decoration;
    private boolean addLakes;
    private final List<Holder<PlacedFeature>> lakes;

    private static DataResult<FlatLevelGeneratorSettings> validateHeight(final FlatLevelGeneratorSettings settings) {
        int totalHeight = settings.layersInfo.stream().mapToInt((v0) -> {
            return v0.getHeight();
        }).sum();
        if (totalHeight > DimensionType.Y_SIZE) {
            return DataResult.error(() -> {
                return "Sum of layer heights is > " + DimensionType.Y_SIZE;
            }, settings);
        }
        return DataResult.success(settings);
    }

    private FlatLevelGeneratorSettings(final Optional<HolderSet<StructureSet>> structureOverrides, final List<FlatLayerInfo> layers, final boolean lakes, final boolean features, final Optional<Holder<Biome>> biome, final Holder.Reference<Biome> fallbackBiome, final Holder<PlacedFeature> lavaUnderground, final Holder<PlacedFeature> lavaSurface) {
        this(structureOverrides, getBiome(biome, fallbackBiome), List.of(lavaUnderground, lavaSurface));
        if (lakes) {
            setAddLakes();
        }
        if (features) {
            setDecoration();
        }
        this.layersInfo.addAll(layers);
        updateLayers();
    }

    private static Holder<Biome> getBiome(final Optional<? extends Holder<Biome>> biome, final Holder<Biome> fallbackBiome) {
        if (biome.isEmpty()) {
            LOGGER.error("Unknown biome, defaulting to plains");
            return fallbackBiome;
        }
        return biome.get();
    }

    public FlatLevelGeneratorSettings(final Optional<HolderSet<StructureSet>> structureOverrides, final Holder<Biome> biome, final List<Holder<PlacedFeature>> lakes) {
        this.layersInfo = new ArrayList();
        this.structureOverrides = structureOverrides;
        this.biome = biome;
        this.layers = new ArrayList();
        this.lakes = lakes;
    }

    public FlatLevelGeneratorSettings withBiomeAndLayers(final List<FlatLayerInfo> layers, final Optional<HolderSet<StructureSet>> structureOverrides, final Holder<Biome> biome) {
        FlatLevelGeneratorSettings settings = new FlatLevelGeneratorSettings(structureOverrides, biome, this.lakes);
        for (FlatLayerInfo layerInfo : layers) {
            settings.layersInfo.add(layerInfo);
            settings.updateLayers();
        }
        if (this.decoration) {
            settings.setDecoration();
        }
        if (this.addLakes) {
            settings.setAddLakes();
        }
        return settings;
    }

    public void setDecoration() {
        this.decoration = true;
    }

    public void setAddLakes() {
        this.addLakes = true;
    }

    public BiomeGenerationSettings adjustGenerationSettings(final Holder<Biome> sourceBiome) {
        if (!sourceBiome.equals(this.biome)) {
            return sourceBiome.value().getGenerationSettings();
        }
        BiomeGenerationSettings biomeGenerationSettings = getBiome().value().getGenerationSettings();
        BiomeGenerationSettings.PlainBuilder newGenerationSettings = new BiomeGenerationSettings.PlainBuilder();
        if (this.addLakes) {
            for (Holder<PlacedFeature> lake : this.lakes) {
                newGenerationSettings.addFeature(GenerationStep.Decoration.LAKES, lake);
            }
        }
        boolean biomeDecoration = (!this.voidGen || sourceBiome.is(Biomes.THE_VOID)) && this.decoration;
        if (biomeDecoration) {
            List<HolderSet<PlacedFeature>> features = biomeGenerationSettings.features();
            for (int stepIndex = 0; stepIndex < features.size(); stepIndex++) {
                if (stepIndex != GenerationStep.Decoration.UNDERGROUND_STRUCTURES.ordinal() && stepIndex != GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal() && (!this.addLakes || stepIndex != GenerationStep.Decoration.LAKES.ordinal())) {
                    HolderSet<PlacedFeature> featureList = features.get(stepIndex);
                    Iterator<PlacedFeature> it = featureList.iterator();
                    while (it.hasNext()) {
                        Holder<PlacedFeature> feature = (Holder) it.next();
                        newGenerationSettings.addFeature(stepIndex, feature);
                    }
                }
            }
        }
        List<BlockState> layers = getLayers();
        for (int i = 0; i < layers.size(); i++) {
            BlockState layer = layers.get(i);
            if (layer != null && !Heightmap.Types.MOTION_BLOCKING.isOpaque().test(layer)) {
                layers.set(i, null);
                newGenerationSettings.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PlacementUtils.inlinePlaced(new FillLayerFeature(i, layer), new PlacementModifier[0]));
            }
        }
        return newGenerationSettings.build();
    }

    public Optional<HolderSet<StructureSet>> structureOverrides() {
        return this.structureOverrides;
    }

    public Holder<Biome> getBiome() {
        return this.biome;
    }

    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }

    public List<BlockState> getLayers() {
        return this.layers;
    }

    public void updateLayers() {
        this.layers.clear();
        for (FlatLayerInfo layer : this.layersInfo) {
            for (int y = 0; y < layer.getHeight(); y++) {
                this.layers.add(layer.getBlockState());
            }
        }
        this.voidGen = this.layers.stream().allMatch(s -> {
            return s.is((BlockState) Blocks.AIR);
        });
    }

    public static FlatLevelGeneratorSettings getDefault(final HolderGetter<Biome> biomes, final HolderGetter<StructureSet> structureSets, final HolderGetter<PlacedFeature> placedFeatures) {
        HolderSet<StructureSet> structureSettings = HolderSet.direct(structureSets.getOrThrow(BuiltinStructureSets.STRONGHOLDS), structureSets.getOrThrow(BuiltinStructureSets.VILLAGES));
        FlatLevelGeneratorSettings result = new FlatLevelGeneratorSettings(Optional.of(structureSettings), getDefaultBiome(biomes), createLakesList(placedFeatures));
        result.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        result.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        result.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        result.updateLayers();
        return result;
    }

    public static Holder<Biome> getDefaultBiome(final HolderGetter<Biome> biomes) {
        return biomes.getOrThrow(Biomes.PLAINS);
    }

    public static List<Holder<PlacedFeature>> createLakesList(final HolderGetter<PlacedFeature> placedFeatures) {
        return List.of(placedFeatures.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND), placedFeatures.getOrThrow(MiscOverworldPlacements.LAKE_LAVA_SURFACE));
    }
}
