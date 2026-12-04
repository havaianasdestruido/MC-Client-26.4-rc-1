package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemInstance;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WorldGenSettingsFix.class */
public class WorldGenSettingsFix extends DataFix {
    private static final String VILLAGE = "minecraft:village";
    private static final String DESERT_PYRAMID = "minecraft:desert_pyramid";
    private static final String IGLOO = "minecraft:igloo";
    private static final String JUNGLE_TEMPLE = "minecraft:jungle_pyramid";
    private static final String SWAMP_HUT = "minecraft:swamp_hut";
    private static final String PILLAGER_OUTPOST = "minecraft:pillager_outpost";
    private static final String OCEAN_MONUMENT = "minecraft:monument";
    private static final String END_CITY = "minecraft:endcity";
    private static final String WOODLAND_MANSION = "minecraft:mansion";
    private static final ImmutableMap<String, StructureFeatureConfiguration> DEFAULTS = ImmutableMap.builder().put(VILLAGE, new StructureFeatureConfiguration(32, 8, 10387312)).put(DESERT_PYRAMID, new StructureFeatureConfiguration(32, 8, 14357617)).put(IGLOO, new StructureFeatureConfiguration(32, 8, 14357618)).put(JUNGLE_TEMPLE, new StructureFeatureConfiguration(32, 8, 14357619)).put(SWAMP_HUT, new StructureFeatureConfiguration(32, 8, 14357620)).put(PILLAGER_OUTPOST, new StructureFeatureConfiguration(32, 8, 165745296)).put(OCEAN_MONUMENT, new StructureFeatureConfiguration(32, 5, 10387313)).put(END_CITY, new StructureFeatureConfiguration(20, 11, 10387313)).put(WOODLAND_MANSION, new StructureFeatureConfiguration(80, 20, 10387319)).build();

    public WorldGenSettingsFix(final Schema parent) {
        super(parent, true);
    }

    protected TypeRewriteRule makeRule() {
        return fixTypeEverywhereTyped("WorldGenSettings building", getInputSchema().getType(References.WORLD_GEN_SETTINGS), settings -> {
            return settings.update(DSL.remainderFinder(), WorldGenSettingsFix::fix);
        });
    }

    private static <T> Dynamic<T> noise(final long seed, final DynamicLike<T> input, final Dynamic<T> noiseGeneratorSettings, final Dynamic<T> biomeSource) {
        return input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:noise"), input.createString("biome_source"), biomeSource, input.createString("seed"), input.createLong(seed), input.createString("settings"), noiseGeneratorSettings));
    }

    private static <T> Dynamic<T> vanillaBiomeSource(final Dynamic<T> input, final long seed, final boolean legacyBiomeInitLayer, final boolean largeBiomes) {
        ImmutableMap.Builder<Dynamic<T>, Dynamic<T>> builder = ImmutableMap.builder().put(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:vanilla_layered")).put(input.createString("seed"), input.createLong(seed)).put(input.createString("large_biomes"), input.createBoolean(largeBiomes));
        if (legacyBiomeInitLayer) {
            builder.put(input.createString("legacy_biome_init_layer"), input.createBoolean(legacyBiomeInitLayer));
        }
        return input.createMap(builder.build());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WorldGenSettingsFix$StructureFeatureConfiguration.class */
    public static final class StructureFeatureConfiguration {
        public static final Codec<StructureFeatureConfiguration> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Codec.INT.fieldOf("spacing").forGetter(c -> {
                return Integer.valueOf(c.spacing);
            }), Codec.INT.fieldOf("separation").forGetter(c2 -> {
                return Integer.valueOf(c2.separation);
            }), Codec.INT.fieldOf("salt").forGetter(c3 -> {
                return Integer.valueOf(c3.salt);
            })).apply(i, (v1, v2, v3) -> {
                return new StructureFeatureConfiguration(v1, v2, v3);
            });
        });
        private final int spacing;
        private final int separation;
        private final int salt;

        public StructureFeatureConfiguration(final int spacing, final int separation, final int salt) {
            this.spacing = spacing;
            this.separation = separation;
            this.salt = salt;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public <T> Dynamic<T> serialize(final DynamicOps<T> ops) {
            return new Dynamic<>(ops, CODEC.encodeStart(ops, this).result().orElse(ops.emptyMap()));
        }
    }

    private static <T> Dynamic<T> fix(final Dynamic<T> input) {
        Dynamic<T> generator;
        Dynamic<T> noiseGeneratorSettings;
        Dynamic<T> fixedSource;
        DynamicOps<T> ops = input.getOps();
        long seed = input.get("RandomSeed").asLong(0L);
        Optional<String> name = input.get("generatorName").asString().map(n -> {
            return n.toLowerCase(Locale.ROOT);
        }).result();
        Optional<String> legacyCustomOptions = (Optional) input.get("legacy_custom_options").asString().result().map((v0) -> {
            return Optional.of(v0);
        }).orElseGet(() -> {
            if (name.equals(Optional.of("customized"))) {
                return input.get(LevelDataGeneratorOptionsFix.GENERATOR_OPTIONS).asString().result();
            }
            return Optional.empty();
        });
        boolean caves = false;
        if (name.equals(Optional.of("customized"))) {
            generator = defaultOverworld(input, seed);
        } else if (name.isEmpty()) {
            generator = defaultOverworld(input, seed);
        } else {
            String str = name.get();
            boolean z = true;
            switch (str.hashCode()) {
                case -1378118590:
                    if (str.equals("buffet")) {
                        z = true;
                        break;
                    }
                    break;
                case 3145593:
                    if (str.equals("flat")) {
                        z = false;
                        break;
                    }
                    break;
                case 1045526590:
                    if (str.equals("debug_all_block_states")) {
                        z = true;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                    OptionalDynamic<T> flatSettings = input.get(LevelDataGeneratorOptionsFix.GENERATOR_OPTIONS);
                    Map<Dynamic<T>, Dynamic<T>> structureBuilder = fixFlatStructures(ops, flatSettings);
                    generator = input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:flat"), input.createString("settings"), input.createMap(ImmutableMap.of(input.createString("structures"), input.createMap(structureBuilder), input.createString("layers"), (Dynamic) flatSettings.get("layers").result().orElseGet(() -> {
                        return input.createList(Stream.of((Object[]) new Dynamic[]{input.createMap(ImmutableMap.of(input.createString(Display.TAG_HEIGHT), input.createInt(1), input.createString("block"), input.createString("minecraft:bedrock"))), input.createMap(ImmutableMap.of(input.createString(Display.TAG_HEIGHT), input.createInt(2), input.createString("block"), input.createString("minecraft:dirt"))), input.createMap(ImmutableMap.of(input.createString(Display.TAG_HEIGHT), input.createInt(1), input.createString("block"), input.createString("minecraft:grass_block")))}));
                    }), input.createString("biome"), input.createString(flatSettings.get("biome").asString(ChunkHeightAndBiomeFix.DEFAULT_BIOME))))));
                    break;
                case true:
                    generator = input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:debug")));
                    break;
                case true:
                    OptionalDynamic<T> settings = input.get(LevelDataGeneratorOptionsFix.GENERATOR_OPTIONS);
                    OptionalDynamic<?> chunkGeneratorObject = settings.get("chunk_generator");
                    Optional<String> type = chunkGeneratorObject.get(ChunkRegionIoEvent.Fields.TYPE).asString().result();
                    if (Objects.equals(type, Optional.of("minecraft:caves"))) {
                        noiseGeneratorSettings = input.createString("minecraft:caves");
                        caves = true;
                    } else if (Objects.equals(type, Optional.of("minecraft:floating_islands"))) {
                        noiseGeneratorSettings = input.createString("minecraft:floating_islands");
                    } else {
                        noiseGeneratorSettings = input.createString("minecraft:overworld");
                    }
                    Dynamic<T> biomeSource = (Dynamic) settings.get("biome_source").result().orElseGet(() -> {
                        return input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:fixed")));
                    });
                    if (biomeSource.get(ChunkRegionIoEvent.Fields.TYPE).asString().result().equals(Optional.of("minecraft:fixed"))) {
                        String biome = (String) biomeSource.get("options").get("biomes").asStream().findFirst().flatMap(b -> {
                            return b.asString().result();
                        }).orElse("minecraft:ocean");
                        fixedSource = biomeSource.remove("options").set("biome", input.createString(biome));
                    } else {
                        fixedSource = biomeSource;
                    }
                    generator = noise(seed, input, noiseGeneratorSettings, fixedSource);
                    break;
                default:
                    boolean normal = name.get().equals("default");
                    boolean legacyBiomeInitLayer = name.get().equals("default_1_1") || (normal && input.get("generatorVersion").asInt(0) == 0);
                    boolean isAmplified = name.get().equals("amplified");
                    boolean largeBiomes = name.get().equals("largebiomes");
                    generator = noise(seed, input, input.createString(isAmplified ? "minecraft:amplified" : "minecraft:overworld"), vanillaBiomeSource(input, seed, legacyBiomeInitLayer, largeBiomes));
                    break;
            }
        }
        boolean generateMapFeatures = input.get("MapFeatures").asBoolean(true);
        boolean generateBonusChest = input.get("BonusChest").asBoolean(false);
        ImmutableMap.Builder<T, T> builder = ImmutableMap.builder();
        builder.put(ops.createString("seed"), ops.createLong(seed));
        builder.put(ops.createString("generate_features"), ops.createBoolean(generateMapFeatures));
        builder.put(ops.createString("bonus_chest"), ops.createBoolean(generateBonusChest));
        builder.put(ops.createString("dimensions"), vanillaLevels(input, seed, generator, caves));
        legacyCustomOptions.ifPresent(o -> {
            builder.put(ops.createString("legacy_custom_options"), ops.createString(o));
        });
        return new Dynamic<>(ops, ops.createMap(builder.build()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T> Dynamic<T> defaultOverworld(final Dynamic<T> input, final long seed) {
        return noise(seed, input, input.createString("minecraft:overworld"), vanillaBiomeSource(input, seed, false, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T> T vanillaLevels(final Dynamic<T> input, final long seed, final Dynamic<T> overworldGenerator, final boolean caves) {
        DynamicOps<T> ops = input.getOps();
        return (T) ops.createMap(ImmutableMap.of(ops.createString("minecraft:overworld"), ops.createMap(ImmutableMap.of(ops.createString(ChunkRegionIoEvent.Fields.TYPE), ops.createString("minecraft:overworld" + (caves ? "_caves" : LocalTime.ROOT_LOCALE)), ops.createString("generator"), overworldGenerator.getValue())), ops.createString("minecraft:the_nether"), ops.createMap(ImmutableMap.of(ops.createString(ChunkRegionIoEvent.Fields.TYPE), ops.createString("minecraft:the_nether"), ops.createString("generator"), noise(seed, input, input.createString("minecraft:nether"), input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:multi_noise"), input.createString("seed"), input.createLong(seed), input.createString("preset"), input.createString("minecraft:nether")))).getValue())), ops.createString("minecraft:the_end"), ops.createMap(ImmutableMap.of(ops.createString(ChunkRegionIoEvent.Fields.TYPE), ops.createString("minecraft:the_end"), ops.createString("generator"), noise(seed, input, input.createString("minecraft:end"), input.createMap(ImmutableMap.of(input.createString(ChunkRegionIoEvent.Fields.TYPE), input.createString("minecraft:the_end"), input.createString("seed"), input.createLong(seed)))).getValue()))));
    }

    private static <T> Map<Dynamic<T>, Dynamic<T>> fixFlatStructures(final DynamicOps<T> ops, final OptionalDynamic<T> settings) {
        MutableInt strongholdDistance = new MutableInt(32);
        MutableInt strongholdSpread = new MutableInt(3);
        MutableInt strongholdCount = new MutableInt(128);
        MutableBoolean hasStronghold = new MutableBoolean(false);
        Map<String, StructureFeatureConfiguration> structureConfig = new HashMap<>();
        if (settings.result().isEmpty()) {
            hasStronghold.setTrue();
            structureConfig.put(VILLAGE, (StructureFeatureConfiguration) DEFAULTS.get(VILLAGE));
        }
        settings.get("structures").flatMap((v0) -> {
            return v0.getMapValues();
        }).ifSuccess(map -> {
            map.forEach(structureKey, value1 -> {
                value1.getMapValues().result().ifPresent(m -> {
                    m.forEach(optionKey, optionValue -> {
                        String structureName = structureKey.asString(LocalTime.ROOT_LOCALE);
                        String optionName = optionKey.asString(LocalTime.ROOT_LOCALE);
                        String value = optionValue.asString(LocalTime.ROOT_LOCALE);
                        if ("stronghold".equals(structureName)) {
                            hasStronghold.setTrue();
                            int tmp1$ = -1;
                            switch (optionName.hashCode()) {
                                case -895684237:
                                    if (optionName.equals("spread")) {
                                        tmp1$ = 1;
                                        break;
                                    }
                                    break;
                                case 94851343:
                                    if (optionName.equals(ItemInstance.FIELD_COUNT)) {
                                        tmp1$ = 2;
                                        break;
                                    }
                                    break;
                                case 288459765:
                                    if (optionName.equals("distance")) {
                                        tmp1$ = 0;
                                        break;
                                    }
                                    break;
                            }
                            switch (tmp1$) {
                                case 0:
                                    strongholdDistance.setValue(getInt(value, strongholdDistance.intValue(), 1));
                                    return;
                                case 1:
                                    strongholdSpread.setValue(getInt(value, strongholdSpread.intValue(), 1));
                                    return;
                                case 2:
                                    strongholdCount.setValue(getInt(value, strongholdCount.intValue(), 1));
                                    return;
                                default:
                                    return;
                            }
                        }
                        int tmp1$2 = -1;
                        switch (optionName.hashCode()) {
                            case -2116852922:
                                if (optionName.equals("separation")) {
                                    tmp1$2 = 1;
                                    break;
                                }
                                break;
                            case -2012158909:
                                if (optionName.equals("spacing")) {
                                    tmp1$2 = 2;
                                    break;
                                }
                                break;
                            case 288459765:
                                if (optionName.equals("distance")) {
                                    tmp1$2 = 0;
                                    break;
                                }
                                break;
                        }
                        switch (tmp1$2) {
                            case 0:
                                int tmp1$3 = -1;
                                switch (structureName.hashCode()) {
                                    case -1606796090:
                                        if (structureName.equals("endcity")) {
                                            tmp1$3 = 2;
                                            break;
                                        }
                                        break;
                                    case -107033518:
                                        if (structureName.equals("biome_1")) {
                                            tmp1$3 = 1;
                                            break;
                                        }
                                        break;
                                    case 460367020:
                                        if (structureName.equals("village")) {
                                            tmp1$3 = 0;
                                            break;
                                        }
                                        break;
                                    case 835798799:
                                        if (structureName.equals("mansion")) {
                                            tmp1$3 = 3;
                                            break;
                                        }
                                        break;
                                }
                                switch (tmp1$3) {
                                    case 0:
                                        setSpacing(structureConfig, VILLAGE, value, 9);
                                        return;
                                    case 1:
                                        setSpacing(structureConfig, DESERT_PYRAMID, value, 9);
                                        setSpacing(structureConfig, IGLOO, value, 9);
                                        setSpacing(structureConfig, JUNGLE_TEMPLE, value, 9);
                                        setSpacing(structureConfig, SWAMP_HUT, value, 9);
                                        setSpacing(structureConfig, PILLAGER_OUTPOST, value, 9);
                                        return;
                                    case 2:
                                        setSpacing(structureConfig, END_CITY, value, 1);
                                        return;
                                    case 3:
                                        setSpacing(structureConfig, WOODLAND_MANSION, value, 1);
                                        return;
                                    default:
                                        return;
                                }
                            case 1:
                                if ("oceanmonument".equals(structureName)) {
                                    StructureFeatureConfiguration config = (StructureFeatureConfiguration) structureConfig.getOrDefault(OCEAN_MONUMENT, (StructureFeatureConfiguration) DEFAULTS.get(OCEAN_MONUMENT));
                                    int spacing = getInt(value, config.separation, 1);
                                    structureConfig.put(OCEAN_MONUMENT, new StructureFeatureConfiguration(spacing, config.separation, config.salt));
                                    return;
                                }
                                return;
                            case 2:
                                if ("oceanmonument".equals(structureName)) {
                                    setSpacing(structureConfig, OCEAN_MONUMENT, value, 1);
                                    return;
                                }
                                return;
                            default:
                                return;
                        }
                    });
                });
            });
        });
        ImmutableMap.Builder<Dynamic<T>, Dynamic<T>> structureBuilder = ImmutableMap.builder();
        structureBuilder.put(settings.createString("structures"), settings.createMap((Map) structureConfig.entrySet().stream().collect(Collectors.toMap(e -> {
            return settings.createString((String) e.getKey());
        }, e2 -> {
            return ((StructureFeatureConfiguration) e2.getValue()).serialize(ops);
        }))));
        if (hasStronghold.isTrue()) {
            structureBuilder.put(settings.createString("stronghold"), settings.createMap(ImmutableMap.of(settings.createString("distance"), settings.createInt(strongholdDistance.intValue()), settings.createString("spread"), settings.createInt(strongholdSpread.intValue()), settings.createString(ItemInstance.FIELD_COUNT), settings.createInt(strongholdCount.intValue()))));
        }
        return structureBuilder.build();
    }

    private static int getInt(final String input, final int def) {
        return NumberUtils.toInt(input, def);
    }

    private static int getInt(final String input, final int def, final int min) {
        return Math.max(min, getInt(input, def));
    }

    private static void setSpacing(final Map<String, StructureFeatureConfiguration> structureConfig, final String structure, final String optionValue, final int min) {
        StructureFeatureConfiguration config = structureConfig.getOrDefault(structure, (StructureFeatureConfiguration) DEFAULTS.get(structure));
        int spacing = getInt(optionValue, config.spacing, min);
        structureConfig.put(structure, new StructureFeatureConfiguration(spacing, config.separation, config.salt));
    }
}
