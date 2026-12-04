package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/WorldGenSettingsHeightAndBiomeFix.class */
public class WorldGenSettingsHeightAndBiomeFix extends DataFix {
    private static final String NAME = "WorldGenSettingsHeightAndBiomeFix";
    public static final String WAS_PREVIOUSLY_INCREASED_KEY = "has_increased_height_already";

    public WorldGenSettingsHeightAndBiomeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> worldGenSettingsType = getInputSchema().getType(References.WORLD_GEN_SETTINGS);
        OpticFinder<?> dimensionsFinder = worldGenSettingsType.findField("dimensions");
        Type<?> worldGenSettingsTypeNew = getOutputSchema().getType(References.WORLD_GEN_SETTINGS);
        Type<?> dimensionsType = worldGenSettingsTypeNew.findFieldType("dimensions");
        return fixTypeEverywhereTyped(NAME, worldGenSettingsType, worldGenSettingsTypeNew, input -> {
            OptionalDynamic<?> wasIncreasedOpt = ((Dynamic) input.get(DSL.remainderFinder())).get(WAS_PREVIOUSLY_INCREASED_KEY);
            boolean wasExpSnap = wasIncreasedOpt.result().isEmpty();
            boolean wasPreviouslyIncreased = wasIncreasedOpt.asBoolean(true);
            return input.update(DSL.remainderFinder(), tag -> {
                return tag.remove(WAS_PREVIOUSLY_INCREASED_KEY);
            }).updateTyped(dimensionsFinder, dimensionsType, dimensions -> {
                return ExtraDataFixUtils.writeAndReadTypedOrThrow(dimensions, dimensionsType, dimensionsTag -> {
                    return dimensionsTag.update("minecraft:overworld", overworldTag -> {
                        return overworldTag.update("generator", generator -> {
                            String generatorType = generator.get(ChunkRegionIoEvent.Fields.TYPE).asString(LocalTime.ROOT_LOCALE);
                            if ("minecraft:noise".equals(generatorType)) {
                                MutableBoolean isLargeBiomes = new MutableBoolean();
                                Dynamic generator = generator.update("biome_source", biomeSource -> {
                                    String type = biomeSource.get(ChunkRegionIoEvent.Fields.TYPE).asString(LocalTime.ROOT_LOCALE);
                                    if ("minecraft:vanilla_layered".equals(type) || (wasExpSnap && "minecraft:multi_noise".equals(type))) {
                                        if (biomeSource.get("large_biomes").asBoolean(false)) {
                                            isLargeBiomes.setTrue();
                                        }
                                        return biomeSource.createMap(ImmutableMap.of(biomeSource.createString("preset"), biomeSource.createString("minecraft:overworld"), biomeSource.createString(ChunkRegionIoEvent.Fields.TYPE), biomeSource.createString("minecraft:multi_noise")));
                                    }
                                    return biomeSource;
                                });
                                if (isLargeBiomes.booleanValue()) {
                                    return generator.update("settings", settings -> {
                                        if ("minecraft:overworld".equals(settings.asString(LocalTime.ROOT_LOCALE))) {
                                            return settings.createString("minecraft:large_biomes");
                                        }
                                        return settings;
                                    });
                                }
                                return generator;
                            } else if ("minecraft:flat".equals(generatorType)) {
                                if (wasPreviouslyIncreased) {
                                    return generator;
                                }
                                return generator.update("settings", settings2 -> {
                                    return settings2.update("layers", WorldGenSettingsHeightAndBiomeFix::updateLayers);
                                });
                            } else {
                                return generator;
                            }
                        });
                    });
                });
            });
        });
    }

    private static Dynamic<?> updateLayers(final Dynamic<?> layers) {
        Dynamic<?> airLayer = layers.createMap(ImmutableMap.of(layers.createString(Display.TAG_HEIGHT), layers.createInt(64), layers.createString("block"), layers.createString(JigsawBlockEntity.DEFAULT_FINAL_STATE)));
        return layers.createList(Stream.concat(Stream.of(airLayer), layers.asStream()));
    }
}
