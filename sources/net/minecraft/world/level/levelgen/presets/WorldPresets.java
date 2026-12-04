package net.minecraft.world.level.levelgen.presets;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/presets/WorldPresets.class */
public class WorldPresets {
    public static final ResourceKey<WorldPreset> NORMAL = register("normal");
    public static final ResourceKey<WorldPreset> FLAT = register("flat");
    public static final ResourceKey<WorldPreset> FLAT_ALL_DIMENSIONS = register("flat_all_dimensions");
    public static final ResourceKey<WorldPreset> LARGE_BIOMES = register("large_biomes");
    public static final ResourceKey<WorldPreset> AMPLIFIED = register("amplified");
    public static final ResourceKey<WorldPreset> SINGLE_BIOME_SURFACE = register("single_biome_surface");
    public static final ResourceKey<WorldPreset> DEBUG = register("debug_all_block_states");

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/presets/WorldPresets$Bootstrap.class */
    private static class Bootstrap {
        private final BootstrapContext<WorldPreset> context;
        private final HolderGetter<NoiseGeneratorSettings> noiseSettings;
        private final HolderGetter<Biome> biomes;
        private final HolderGetter<PlacedFeature> placedFeatures;
        private final HolderGetter<StructureSet> structureSets;
        private final HolderGetter<MultiNoiseBiomeSourceParameterList> multiNoiseBiomeSourceParameterLists;
        private final Holder<DimensionType> overworldDimensionType;
        private final Holder<DimensionType> netherDimensionType;
        private final Holder<DimensionType> endDimensionType;
        private final LevelStem netherStem;
        private final LevelStem endStem;

        private Bootstrap(final BootstrapContext<WorldPreset> context) {
            this.context = context;
            HolderGetter<S> lookup = context.lookup(Registries.DIMENSION_TYPE);
            this.noiseSettings = context.lookup(Registries.NOISE_SETTINGS);
            this.biomes = context.lookup(Registries.BIOME);
            this.placedFeatures = context.lookup(Registries.PLACED_FEATURE);
            this.structureSets = context.lookup(Registries.STRUCTURE_SET);
            this.multiNoiseBiomeSourceParameterLists = context.lookup(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
            this.overworldDimensionType = lookup.getOrThrow((ResourceKey<S>) BuiltinDimensionTypes.OVERWORLD);
            this.netherDimensionType = lookup.getOrThrow((ResourceKey<S>) BuiltinDimensionTypes.NETHER);
            this.endDimensionType = lookup.getOrThrow((ResourceKey<S>) BuiltinDimensionTypes.END);
            Holder<NoiseGeneratorSettings> netherNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.NETHER);
            Holder.Reference<MultiNoiseBiomeSourceParameterList> netherBiomePreset = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER);
            this.netherStem = new LevelStem(this.netherDimensionType, new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromPreset(netherBiomePreset), netherNoiseSettings));
            Holder<NoiseGeneratorSettings> endNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.END);
            this.endStem = new LevelStem(this.endDimensionType, new NoiseBasedChunkGenerator(TheEndBiomeSource.create(this.biomes), endNoiseSettings));
        }

        private LevelStem makeOverworld(final ChunkGenerator generator) {
            return new LevelStem(this.overworldDimensionType, generator);
        }

        private LevelStem makeNether(final ChunkGenerator generator) {
            return new LevelStem(this.netherDimensionType, generator);
        }

        private LevelStem makeEnd(final ChunkGenerator generator) {
            return new LevelStem(this.endDimensionType, generator);
        }

        private LevelStem makeNoiseBasedOverworld(final BiomeSource overworldBiomeSource, final Holder<NoiseGeneratorSettings> noiseSettings) {
            return makeOverworld(new NoiseBasedChunkGenerator(overworldBiomeSource, noiseSettings));
        }

        private WorldPreset createPresetWithCustomOverworld(final LevelStem overworldStem) {
            return new WorldPreset(Map.of(LevelStem.OVERWORLD, overworldStem, LevelStem.NETHER, this.netherStem, LevelStem.END, this.endStem));
        }

        private void registerCustomOverworldPreset(final ResourceKey<WorldPreset> debug, final LevelStem overworld) {
            this.context.register(debug, createPresetWithCustomOverworld(overworld));
        }

        private void registerOverworlds(final BiomeSource biomeSource) {
            Holder<NoiseGeneratorSettings> overworldNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            registerCustomOverworldPreset(WorldPresets.NORMAL, makeNoiseBasedOverworld(biomeSource, overworldNoiseSettings));
            Holder<NoiseGeneratorSettings> largeBiomesNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.LARGE_BIOMES);
            registerCustomOverworldPreset(WorldPresets.LARGE_BIOMES, makeNoiseBasedOverworld(biomeSource, largeBiomesNoiseSettings));
            Holder<NoiseGeneratorSettings> amplifiedNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.AMPLIFIED);
            registerCustomOverworldPreset(WorldPresets.AMPLIFIED, makeNoiseBasedOverworld(biomeSource, amplifiedNoiseSettings));
        }

        public void bootstrap() {
            Holder.Reference<MultiNoiseBiomeSourceParameterList> overworldPreset = this.multiNoiseBiomeSourceParameterLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
            registerOverworlds(MultiNoiseBiomeSource.createFromPreset(overworldPreset));
            Holder<NoiseGeneratorSettings> overworldNoiseSettings = this.noiseSettings.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
            Holder.Reference<Biome> plains = this.biomes.getOrThrow(Biomes.PLAINS);
            registerCustomOverworldPreset(WorldPresets.SINGLE_BIOME_SURFACE, makeNoiseBasedOverworld(new FixedBiomeSource(plains), overworldNoiseSettings));
            registerCustomOverworldPreset(WorldPresets.FLAT, makeOverworld(new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(this.biomes, this.structureSets, this.placedFeatures))));
            this.context.register(WorldPresets.FLAT_ALL_DIMENSIONS, createFlatAllDimensionsPreset());
            registerCustomOverworldPreset(WorldPresets.DEBUG, makeOverworld(new DebugLevelSource(plains)));
        }

        private FlatLevelGeneratorSettings flatSettingsForBiomeAndLayers(final ResourceKey<Biome> biomeKey, final List<FlatLayerInfo> layers) {
            return FlatLevelGeneratorSettings.getDefault(this.biomes, this.structureSets, this.placedFeatures).withBiomeAndLayers(layers, Optional.empty(), this.biomes.getOrThrow(biomeKey));
        }

        private WorldPreset createFlatAllDimensionsPreset() {
            LevelStem overworldFlat = makeOverworld(new FlatLevelSource(flatSettingsForBiomeAndLayers(Biomes.DESERT, List.of(new FlatLayerInfo(1, Blocks.BEDROCK), new FlatLayerInfo(67, Blocks.SANDSTONE)))));
            LevelStem netherFlat = makeNether(new FlatLevelSource(flatSettingsForBiomeAndLayers(Biomes.BASALT_DELTAS, List.of(new FlatLayerInfo(1, Blocks.BEDROCK), new FlatLayerInfo(3, Blocks.BASALT)))));
            LevelStem endFlat = makeEnd(new FlatLevelSource(flatSettingsForBiomeAndLayers(Biomes.THE_END, List.of(new FlatLayerInfo(1, Blocks.BEDROCK), new FlatLayerInfo(3, Blocks.END_STONE)))));
            return new WorldPreset(Map.of(LevelStem.OVERWORLD, overworldFlat, LevelStem.NETHER, netherFlat, LevelStem.END, endFlat));
        }
    }

    public static void bootstrap(final BootstrapContext<WorldPreset> context) {
        new Bootstrap(context).bootstrap();
    }

    private static ResourceKey<WorldPreset> register(final String name) {
        return ResourceKey.create(Registries.WORLD_PRESET, Identifier.withDefaultNamespace(name));
    }

    public static Optional<ResourceKey<WorldPreset>> fromSettings(final WorldDimensions dimensions) {
        return dimensions.get(LevelStem.OVERWORLD).flatMap(
        /*  JADX ERROR: Method code generation error
            jadx.core.utils.exceptions.CodegenException: Error generate insn: 0x000f: RETURN  
              (wrap: java.util.Optional : 0x000c: INVOKE  (r0v2 java.util.Optional A[REMOVE]) = 
              (wrap: java.util.Optional<net.minecraft.world.level.dimension.LevelStem> : 0x0004: INVOKE  (r0v1 java.util.Optional<net.minecraft.world.level.dimension.LevelStem> A[REMOVE]) = 
              (r3v0 'dimensions' net.minecraft.world.level.levelgen.WorldDimensions A[D('dimensions' net.minecraft.world.level.levelgen.WorldDimensions)])
              (wrap: net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.LevelStem> : 0x0001: SGET  (r1v0 net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.LevelStem> A[REMOVE]) =  net.minecraft.world.level.dimension.LevelStem.OVERWORLD net.minecraft.resources.ResourceKey)
             type: VIRTUAL call: net.minecraft.world.level.levelgen.WorldDimensions.get(net.minecraft.resources.ResourceKey):java.util.Optional)
              (wrap: java.util.function.Function<? super net.minecraft.world.level.dimension.LevelStem, java.util.Optional<U>> : 0x0007: INVOKE_CUSTOM (r1v1 java.util.function.Function<? super net.minecraft.world.level.dimension.LevelStem, java.util.Optional<U>> A[REMOVE]) = 
             handle type: INVOKE_STATIC
             lambda: java.util.function.Function.apply(java.lang.Object):java.lang.Object
             call insn: ?: INVOKE  (v0 net.minecraft.world.level.dimension.LevelStem) type: STATIC call: net.minecraft.world.level.levelgen.presets.WorldPresets.lambda$fromSettings$0(net.minecraft.world.level.dimension.LevelStem):java.util.Optional)
             type: VIRTUAL call: java.util.Optional.flatMap(java.util.function.Function):java.util.Optional)
             in method: net.minecraft.world.level.levelgen.presets.WorldPresets.fromSettings(net.minecraft.world.level.levelgen.WorldDimensions):java.util.Optional<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset>>, file: client (1).jar:net/minecraft/world/level/levelgen/presets/WorldPresets.class
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:309)
            	at jadx.core.codegen.InsnGen.makeInsn(InsnGen.java:272)
            	at jadx.core.codegen.RegionGen.makeSimpleBlock(RegionGen.java:91)
            	at jadx.core.dex.nodes.IBlock.generate(IBlock.java:15)
            	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
            	at jadx.core.dex.regions.Region.generate(Region.java:35)
            	at jadx.core.codegen.RegionGen.makeRegion(RegionGen.java:63)
            	at jadx.core.codegen.MethodGen.addRegionInsns(MethodGen.java:296)
            	at jadx.core.codegen.MethodGen.addInstructions(MethodGen.java:275)
            	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:377)
            	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:306)
            	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$2(ClassGen.java:272)
            	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(Unknown Source)
            	at java.base/java.util.ArrayList.forEach(Unknown Source)
            	at java.base/java.util.stream.SortedOps$RefSortingSink.end(Unknown Source)
            	at java.base/java.util.stream.Sink$ChainedReference.end(Unknown Source)
            Caused by: java.lang.NullPointerException
            */
        /*
            r0 = r3
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.LevelStem> r1 = net.minecraft.world.level.dimension.LevelStem.OVERWORLD
            java.util.Optional r0 = r0.get(r1)
            java.util.Optional<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset>> r1 = (v0) -> { // java.util.function.Function.apply(java.lang.Object):java.lang.Object
                return lambda$fromSettings$0(v0);
            }
            java.util.Optional r0 = r0.flatMap(r1)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.presets.WorldPresets.fromSettings(net.minecraft.world.level.levelgen.WorldDimensions):java.util.Optional");
    }

    public static WorldDimensions createNormalWorldDimensions(final HolderLookup.Provider registries) {
        return ((WorldPreset) registries.lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).getOrThrow(NORMAL).value()).createWorldDimensions();
    }

    public static LevelStem getNormalOverworld(final HolderLookup.Provider registries) {
        return (LevelStem) ((WorldPreset) registries.lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).getOrThrow(NORMAL).value()).overworld().orElseThrow();
    }

    public static WorldDimensions createTestWorldDimensions(final HolderLookup.Provider registries) {
        return ((WorldPreset) registries.lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).getOrThrow(FLAT_ALL_DIMENSIONS).value()).createWorldDimensions();
    }
}
