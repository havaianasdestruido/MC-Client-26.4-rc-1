package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.renderpearl.util.dx.DXConst;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.fixes.ChunkProtoTickListFix;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkHeightAndBiomeFix.class */
public class ChunkHeightAndBiomeFix extends DataFix {
    public static final String DATAFIXER_CONTEXT_TAG = "__context";
    private static final String NAME = "ChunkHeightAndBiomeFix";
    private static final int OLD_SECTION_COUNT = 16;
    private static final int NEW_SECTION_COUNT = 24;
    private static final int NEW_MIN_SECTION_Y = -4;
    public static final int BLOCKS_PER_SECTION = 4096;
    private static final int LONGS_PER_SECTION = 64;
    private static final int HEIGHTMAP_BITS = 9;
    private static final long HEIGHTMAP_MASK = 511;
    private static final int HEIGHTMAP_OFFSET = 64;
    private static final int BIOME_CONTAINER_LAYER_SIZE = 16;
    private static final int BIOME_CONTAINER_SIZE = 64;
    private static final int BIOME_CONTAINER_TOP_LAYER_OFFSET = 1008;
    public static final String DEFAULT_BIOME = "minecraft:plains";
    private static final boolean DEBUG_DISABLE_BELOW_ZERO_RETROGENERATION = false;
    private static final String[] HEIGHTMAP_TYPES = {"WORLD_SURFACE_WG", "WORLD_SURFACE", "WORLD_SURFACE_IGNORE_SNOW", "OCEAN_FLOOR_WG", "OCEAN_FLOOR", "MOTION_BLOCKING", "MOTION_BLOCKING_NO_LEAVES"};
    private static final Set<String> STATUS_IS_OR_AFTER_SURFACE = Set.of("surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full");
    private static final Set<String> STATUS_IS_OR_AFTER_NOISE = Set.of("noise", "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full");
    private static final Set<String> BLOCKS_BEFORE_FEATURE_STATUS = Set.of((Object[]) new String[]{JigsawBlockEntity.DEFAULT_FINAL_STATE, "minecraft:basalt", "minecraft:bedrock", "minecraft:blackstone", "minecraft:calcite", "minecraft:cave_air", "minecraft:coarse_dirt", "minecraft:crimson_nylium", "minecraft:dirt", "minecraft:end_stone", "minecraft:grass_block", "minecraft:gravel", "minecraft:ice", "minecraft:lava", "minecraft:mycelium", "minecraft:nether_wart_block", "minecraft:netherrack", "minecraft:orange_terracotta", "minecraft:packed_ice", "minecraft:podzol", "minecraft:powder_snow", "minecraft:red_sand", "minecraft:red_sandstone", "minecraft:sand", "minecraft:sandstone", "minecraft:snow_block", "minecraft:soul_sand", "minecraft:soul_soil", "minecraft:stone", "minecraft:terracotta", "minecraft:warped_nylium", "minecraft:warped_wart_block", ItemPotionFix.DEFAULT, "minecraft:white_terracotta"});
    private static final Int2ObjectMap<String> BIOMES_BY_ID = new Int2ObjectOpenHashMap();

    static {
        BIOMES_BY_ID.put(0, "minecraft:ocean");
        BIOMES_BY_ID.put(1, DEFAULT_BIOME);
        BIOMES_BY_ID.put(2, "minecraft:desert");
        BIOMES_BY_ID.put(3, "minecraft:mountains");
        BIOMES_BY_ID.put(4, "minecraft:forest");
        BIOMES_BY_ID.put(5, "minecraft:taiga");
        BIOMES_BY_ID.put(6, "minecraft:swamp");
        BIOMES_BY_ID.put(7, "minecraft:river");
        BIOMES_BY_ID.put(8, "minecraft:nether_wastes");
        BIOMES_BY_ID.put(9, "minecraft:the_end");
        BIOMES_BY_ID.put(10, "minecraft:frozen_ocean");
        BIOMES_BY_ID.put(11, "minecraft:frozen_river");
        BIOMES_BY_ID.put(12, "minecraft:snowy_tundra");
        BIOMES_BY_ID.put(13, "minecraft:snowy_mountains");
        BIOMES_BY_ID.put(14, "minecraft:mushroom_fields");
        BIOMES_BY_ID.put(15, "minecraft:mushroom_field_shore");
        BIOMES_BY_ID.put(16, "minecraft:beach");
        BIOMES_BY_ID.put(17, "minecraft:desert_hills");
        BIOMES_BY_ID.put(18, "minecraft:wooded_hills");
        BIOMES_BY_ID.put(19, "minecraft:taiga_hills");
        BIOMES_BY_ID.put(20, "minecraft:mountain_edge");
        BIOMES_BY_ID.put(21, "minecraft:jungle");
        BIOMES_BY_ID.put(22, "minecraft:jungle_hills");
        BIOMES_BY_ID.put(23, "minecraft:jungle_edge");
        BIOMES_BY_ID.put(24, "minecraft:deep_ocean");
        BIOMES_BY_ID.put(25, "minecraft:stone_shore");
        BIOMES_BY_ID.put(26, "minecraft:snowy_beach");
        BIOMES_BY_ID.put(27, "minecraft:birch_forest");
        BIOMES_BY_ID.put(28, "minecraft:birch_forest_hills");
        BIOMES_BY_ID.put(29, "minecraft:dark_forest");
        BIOMES_BY_ID.put(30, "minecraft:snowy_taiga");
        BIOMES_BY_ID.put(31, "minecraft:snowy_taiga_hills");
        BIOMES_BY_ID.put(32, "minecraft:giant_tree_taiga");
        BIOMES_BY_ID.put(33, "minecraft:giant_tree_taiga_hills");
        BIOMES_BY_ID.put(34, "minecraft:wooded_mountains");
        BIOMES_BY_ID.put(35, "minecraft:savanna");
        BIOMES_BY_ID.put(36, "minecraft:savanna_plateau");
        BIOMES_BY_ID.put(37, "minecraft:badlands");
        BIOMES_BY_ID.put(38, "minecraft:wooded_badlands_plateau");
        BIOMES_BY_ID.put(39, "minecraft:badlands_plateau");
        BIOMES_BY_ID.put(40, "minecraft:small_end_islands");
        BIOMES_BY_ID.put(41, "minecraft:end_midlands");
        BIOMES_BY_ID.put(42, "minecraft:end_highlands");
        BIOMES_BY_ID.put(43, "minecraft:end_barrens");
        BIOMES_BY_ID.put(44, "minecraft:warm_ocean");
        BIOMES_BY_ID.put(45, "minecraft:lukewarm_ocean");
        BIOMES_BY_ID.put(46, "minecraft:cold_ocean");
        BIOMES_BY_ID.put(47, "minecraft:deep_warm_ocean");
        BIOMES_BY_ID.put(48, "minecraft:deep_lukewarm_ocean");
        BIOMES_BY_ID.put(49, "minecraft:deep_cold_ocean");
        BIOMES_BY_ID.put(50, "minecraft:deep_frozen_ocean");
        BIOMES_BY_ID.put(127, "minecraft:the_void");
        BIOMES_BY_ID.put((int) SharedConstants.DATA_PACK_FORMAT_MAJOR, "minecraft:sunflower_plains");
        BIOMES_BY_ID.put(130, "minecraft:desert_lakes");
        BIOMES_BY_ID.put(131, "minecraft:gravelly_mountains");
        BIOMES_BY_ID.put((int) DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES, "minecraft:flower_forest");
        BIOMES_BY_ID.put(133, "minecraft:taiga_mountains");
        BIOMES_BY_ID.put(134, "minecraft:swamp_hills");
        BIOMES_BY_ID.put(140, "minecraft:ice_spikes");
        BIOMES_BY_ID.put(149, "minecraft:modified_jungle");
        BIOMES_BY_ID.put(151, "minecraft:modified_jungle_edge");
        BIOMES_BY_ID.put(155, "minecraft:tall_birch_forest");
        BIOMES_BY_ID.put(156, "minecraft:tall_birch_hills");
        BIOMES_BY_ID.put(157, "minecraft:dark_forest_hills");
        BIOMES_BY_ID.put(158, "minecraft:snowy_taiga_mountains");
        BIOMES_BY_ID.put(160, "minecraft:giant_spruce_taiga");
        BIOMES_BY_ID.put(161, "minecraft:giant_spruce_taiga_hills");
        BIOMES_BY_ID.put(162, "minecraft:modified_gravelly_mountains");
        BIOMES_BY_ID.put(163, "minecraft:shattered_savanna");
        BIOMES_BY_ID.put(164, "minecraft:shattered_savanna_plateau");
        BIOMES_BY_ID.put(165, "minecraft:eroded_badlands");
        BIOMES_BY_ID.put((int) RecipeBookComponent.IMAGE_HEIGHT, "minecraft:modified_wooded_badlands_plateau");
        BIOMES_BY_ID.put((int) ChatFormatting.PREFIX_CODE, "minecraft:modified_badlands_plateau");
        BIOMES_BY_ID.put(168, "minecraft:bamboo_jungle");
        BIOMES_BY_ID.put(169, "minecraft:bamboo_jungle_hills");
        BIOMES_BY_ID.put(170, "minecraft:soul_sand_valley");
        BIOMES_BY_ID.put(171, "minecraft:crimson_forest");
        BIOMES_BY_ID.put(172, "minecraft:warped_forest");
        BIOMES_BY_ID.put(173, "minecraft:basalt_deltas");
        BIOMES_BY_ID.put(174, "minecraft:dripstone_caves");
        BIOMES_BY_ID.put(175, "minecraft:lush_caves");
        BIOMES_BY_ID.put(177, "minecraft:meadow");
        BIOMES_BY_ID.put(178, "minecraft:grove");
        BIOMES_BY_ID.put(179, "minecraft:snowy_slopes");
        BIOMES_BY_ID.put(180, "minecraft:snowcapped_peaks");
        BIOMES_BY_ID.put(181, "minecraft:lofty_peaks");
        BIOMES_BY_ID.put((int) ContextualBar.WIDTH, "minecraft:stony_peaks");
    }

    public ChunkHeightAndBiomeFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> oldChunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> levelFinder = oldChunkType.findField("Level");
        OpticFinder<?> sectionsFinder = levelFinder.type().findField("Sections");
        Schema outputSchema = getOutputSchema();
        Type<?> chunkType = outputSchema.getType(References.CHUNK);
        Type<?> levelType = chunkType.findField("Level").type();
        Type<?> sectionsType = levelType.findField("Sections").type();
        return fixTypeEverywhereTyped(NAME, oldChunkType, chunkType, chunk -> {
            return chunk.updateTyped(levelFinder, levelType, level -> {
                Dynamic<?> tag = (Dynamic) level.get(DSL.remainderFinder());
                OptionalDynamic<?> contextTag = ((Dynamic) chunk.get(DSL.remainderFinder())).get(DATAFIXER_CONTEXT_TAG);
                String dimension = (String) contextTag.get(ChunkRegionIoEvent.Fields.DIMENSION).asString().result().orElse(LocalTime.ROOT_LOCALE);
                String generator = (String) contextTag.get("generator").asString().result().orElse(LocalTime.ROOT_LOCALE);
                boolean isOverworld = "minecraft:overworld".equals(dimension);
                MutableBoolean wasIncreasedHeight = new MutableBoolean();
                int minSection = isOverworld ? -4 : 0;
                Dynamic<?>[] biomeContainers = getBiomeContainers(tag, isOverworld, minSection, wasIncreasedHeight);
                Dynamic<?> airContainer = makePalettedContainer(tag.createList(Stream.of(tag.createMap(ImmutableMap.of(tag.createString(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG), tag.createString(JigsawBlockEntity.DEFAULT_FINAL_STATE))))));
                Set<String> blocksInChunk = new HashSet<>();
                MutableObject<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>> bedrockSectionBlocks = new MutableObject<>(() -> {
                    return null;
                });
                return level.updateTyped(sectionsFinder, sectionsType, sections -> {
                    IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
                    Dynamic<?> dynamic = (Dynamic) sections.write().result().orElseThrow(() -> {
                        return new IllegalStateException("Malformed Chunk.Level.Sections");
                    });
                    List<Dynamic<?>> sectionsList = (List) dynamic.asStream().map(section -> {
                        int sectionY = section.get("Y").asInt(0);
                        Dynamic<?> blockStatesContainer = (Dynamic) DataFixUtils.orElse(section.get("Palette").result().flatMap(palette -> {
                            Stream map = palette.asStream().map(blockState -> {
                                return blockState.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(JigsawBlockEntity.DEFAULT_FINAL_STATE);
                            });
                            Objects.requireNonNull(blocksInChunk);
                            map.forEach((v1) -> {
                                r1.add(v1);
                            });
                            return section.get("BlockStates").result().map(blockStates -> {
                                return makeOptimizedPalettedContainer(palette, blockStates);
                            });
                        }), airContainer);
                        Dynamic dynamic2 = section;
                        int sectionYIndex = sectionY - minSection;
                        if (sectionYIndex >= 0 && sectionYIndex < biomeContainers.length) {
                            dynamic2 = dynamic2.set("biomes", biomeContainers[sectionYIndex]);
                        }
                        intOpenHashSet.add(sectionY);
                        if (section.get("Y").asInt(Integer.MAX_VALUE) == 0) {
                            bedrockSectionBlocks.setValue(() -> {
                                List<? extends Dynamic<?>> palette2 = blockStatesContainer.get(StructureTemplate.PALETTE_TAG).asList(Function.identity());
                                long[] data = blockStatesContainer.get("data").asLongStream().toArray();
                                return new ChunkProtoTickListFix.PoorMansPalettedContainer(palette2, data);
                            });
                        }
                        return dynamic2.set("block_states", blockStatesContainer).remove("Palette").remove("BlockStates");
                    }).collect(Collectors.toCollection(ArrayList::new));
                    for (int sectionIndex = 0; sectionIndex < biomeContainers.length; sectionIndex++) {
                        int sectionY = sectionIndex + minSection;
                        if (intOpenHashSet.add(sectionY)) {
                            Dynamic<?> section2 = tag.createMap(Map.of(tag.createString("Y"), tag.createInt(sectionY)));
                            sectionsList.add(section2.set("block_states", airContainer).set("biomes", biomeContainers[sectionIndex]));
                        }
                    }
                    return ExtraDataFixUtils.readTypedOrThrow(sectionsType, tag.createList(sectionsList.stream()));
                }).update(DSL.remainderFinder(), chunkTag -> {
                    if (isOverworld) {
                        chunkTag = predictChunkStatusBeforeSurface(chunkTag, blocksInChunk);
                    }
                    return updateChunkTag(chunkTag, isOverworld, wasIncreasedHeight.booleanValue(), "minecraft:noise".equals(generator), (Supplier) bedrockSectionBlocks.get());
                });
            });
        });
    }

    private Dynamic<?> predictChunkStatusBeforeSurface(final Dynamic<?> chunkTag, final Set<String> blocksInChunk) {
        return chunkTag.update("Status", statusDynamic -> {
            String status = statusDynamic.asString("empty");
            if (STATUS_IS_OR_AFTER_SURFACE.contains(status)) {
                return statusDynamic;
            }
            blocksInChunk.remove(JigsawBlockEntity.DEFAULT_FINAL_STATE);
            boolean hasNonAirBlocks = !blocksInChunk.isEmpty();
            blocksInChunk.removeAll(BLOCKS_BEFORE_FEATURE_STATUS);
            boolean hasFeatureBlocks = !blocksInChunk.isEmpty();
            if (hasFeatureBlocks) {
                return statusDynamic.createString("liquid_carvers");
            }
            if ("noise".equals(status) || hasNonAirBlocks) {
                return statusDynamic.createString("noise");
            }
            if ("biomes".equals(status)) {
                return statusDynamic.createString("structure_references");
            }
            return statusDynamic;
        });
    }

    private static Dynamic<?>[] getBiomeContainers(final Dynamic<?> tag, final boolean increaseHeight, final int minSection, final MutableBoolean wasIncreasedHeight) {
        Dynamic<?>[] biomeContainers = new Dynamic[increaseHeight ? 24 : 16];
        int[] oldBiomes = (int[]) tag.get("Biomes").asIntStreamOpt().result().map((v0) -> {
            return v0.toArray();
        }).orElse(null);
        if (oldBiomes != null && oldBiomes.length == 1536) {
            wasIncreasedHeight.setValue(true);
            for (int sectionYIndex = 0; sectionYIndex < 24; sectionYIndex++) {
                int finalSectionYIndex = sectionYIndex;
                biomeContainers[sectionYIndex] = makeBiomeContainer(tag, i -> {
                    return getOldBiome(oldBiomes, (finalSectionYIndex * 64) + i);
                });
            }
        } else if (oldBiomes != null && oldBiomes.length == 1024) {
            for (int sectionY = 0; sectionY < 16; sectionY++) {
                int sectionYIndex2 = sectionY - minSection;
                int finalSectionY = sectionY;
                biomeContainers[sectionYIndex2] = makeBiomeContainer(tag, i2 -> {
                    return getOldBiome(oldBiomes, (finalSectionY * 64) + i2);
                });
            }
            if (increaseHeight) {
                Dynamic<?> belowWorldBiomes = makeBiomeContainer(tag, i3 -> {
                    return getOldBiome(oldBiomes, i3 % 16);
                });
                Dynamic<?> aboveWorldBiomes = makeBiomeContainer(tag, i4 -> {
                    return getOldBiome(oldBiomes, (i4 % 16) + BIOME_CONTAINER_TOP_LAYER_OFFSET);
                });
                for (int i5 = 0; i5 < 4; i5++) {
                    biomeContainers[i5] = belowWorldBiomes;
                }
                for (int i6 = 20; i6 < 24; i6++) {
                    biomeContainers[i6] = aboveWorldBiomes;
                }
            }
        } else {
            Arrays.fill(biomeContainers, makePalettedContainer(tag.createList(Stream.of(tag.createString(DEFAULT_BIOME)))));
        }
        return biomeContainers;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getOldBiome(final int[] oldBiomes, final int index) {
        return oldBiomes[index] & 255;
    }

    private static Dynamic<?> updateChunkTag(Dynamic<?> chunkTag, final boolean isOverworld, final boolean wasIncreasedHeight, final boolean needsBlendingAndUpgrade, final Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer> bedrockSectionBlocks) {
        Dynamic<?> chunkTag2 = chunkTag.remove("Biomes");
        if (!isOverworld) {
            return updateCarvingMasks(chunkTag2, 16, 0);
        }
        if (wasIncreasedHeight) {
            return updateCarvingMasks(chunkTag2, 24, 0);
        }
        Dynamic<?> chunkTag3 = updateCarvingMasks(addPaddingEntries(addPaddingEntries(addPaddingEntries(updateHeightmaps(chunkTag2), "LiquidsToBeTicked"), "PostProcessing"), "ToBeTicked"), 24, 4).update("UpgradeData", ChunkHeightAndBiomeFix::shiftUpgradeData);
        if (!needsBlendingAndUpgrade) {
            return chunkTag3;
        }
        Optional<? extends Dynamic<?>> statusOpt = chunkTag3.get("Status").result();
        if (statusOpt.isPresent()) {
            Dynamic<?> status = statusOpt.get();
            String lastStatus = status.asString(LocalTime.ROOT_LOCALE);
            if (!"empty".equals(lastStatus)) {
                chunkTag3 = chunkTag3.set("blending_data", chunkTag3.createMap(ImmutableMap.of(chunkTag3.createString("old_noise"), chunkTag3.createBoolean(STATUS_IS_OR_AFTER_NOISE.contains(lastStatus)))));
                ChunkProtoTickListFix.PoorMansPalettedContainer poorMansPalettedContainer = bedrockSectionBlocks.get();
                if (poorMansPalettedContainer != null) {
                    BitSet missingBedrock = new BitSet(256);
                    boolean hasAnyBedrock = lastStatus.equals("noise");
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            Dynamic<?> blockState = poorMansPalettedContainer.get(x, 0, z);
                            boolean isBedrock = blockState != null && "minecraft:bedrock".equals(blockState.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE));
                            boolean isAir = blockState != null && JigsawBlockEntity.DEFAULT_FINAL_STATE.equals(blockState.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE));
                            if (isAir) {
                                missingBedrock.set((z * 16) + x);
                            }
                            hasAnyBedrock |= isBedrock;
                        }
                    }
                    if (hasAnyBedrock && missingBedrock.cardinality() != missingBedrock.size()) {
                        Dynamic<?> targetStatus = "full".equals(lastStatus) ? chunkTag3.createString("heightmaps") : status;
                        Dynamic<?> chunkTag4 = chunkTag3.set("below_zero_retrogen", chunkTag3.createMap(ImmutableMap.of(chunkTag3.createString("target_status"), targetStatus, chunkTag3.createString("missing_bedrock"), chunkTag3.createLongList(LongStream.of(missingBedrock.toLongArray())))));
                        chunkTag3 = chunkTag4.set("Status", chunkTag4.createString("empty"));
                    }
                    chunkTag3 = chunkTag3.set(SerializableChunkData.IS_LIGHT_ON_TAG, chunkTag3.createBoolean(false));
                }
            }
        }
        return chunkTag3;
    }

    private static <T> Dynamic<T> shiftUpgradeData(final Dynamic<T> upgradeData) {
        return upgradeData.update("Indices", indices -> {
            Map<Dynamic<?>, Dynamic<?>> shiftedIndices = new HashMap<>();
            indices.getMapValues().ifSuccess(entries -> {
                entries.forEach(index, data -> {
                    try {
                        index.asString().result().map(Integer::parseInt).ifPresent(i -> {
                            int shiftedIndex = i.intValue() - (-4);
                            shiftedIndices.put(index.createString(Integer.toString(shiftedIndex)), data);
                        });
                    } catch (NumberFormatException e) {
                    }
                });
            });
            return indices.createMap(shiftedIndices);
        });
    }

    private static Dynamic<?> updateCarvingMasks(final Dynamic<?> chunkTag, final int sectionCount, final int addedSectionsBelow) {
        Dynamic<?> carvingMasks = chunkTag.get("CarvingMasks").orElseEmptyMap();
        return chunkTag.set("CarvingMasks", carvingMasks.updateMapValues(pair -> {
            long[] oldValues = BitSet.valueOf(((Dynamic) pair.getSecond()).asByteBuffer().array()).toLongArray();
            long[] newValues = new long[64 * sectionCount];
            System.arraycopy(oldValues, 0, newValues, 64 * addedSectionsBelow, oldValues.length);
            return Pair.of((Dynamic) pair.getFirst(), chunkTag.createLongList(LongStream.of(newValues)));
        }));
    }

    private static Dynamic<?> addPaddingEntries(final Dynamic<?> chunkTag, final String key) {
        List<Dynamic<?>> list = (List) chunkTag.get(key).orElseEmptyList().asStream().collect(Collectors.toCollection(ArrayList::new));
        if (list.size() == 24) {
            return chunkTag;
        }
        Dynamic<?> emptyList = chunkTag.emptyList();
        for (int i = 0; i < 4; i++) {
            list.add(0, emptyList);
            list.add(emptyList);
        }
        return chunkTag.set(key, chunkTag.createList(list.stream()));
    }

    private static Dynamic<?> updateHeightmaps(final Dynamic<?> chunkTag) {
        return chunkTag.update(SerializableChunkData.HEIGHTMAPS_TAG, heightmapTag -> {
            String[] arr$ = HEIGHTMAP_TYPES;
            for (String heightmapType : arr$) {
                heightmapTag = heightmapTag.update(heightmapType, ChunkHeightAndBiomeFix::getFixedHeightmap);
            }
            return heightmapTag;
        });
    }

    private static Dynamic<?> getFixedHeightmap(final Dynamic<?> tag) {
        return tag.createLongList(tag.asLongStream().map(value -> {
            long min;
            long newValue = 0;
            for (int bitIndex = 0; bitIndex + 9 <= 64; bitIndex += 9) {
                long oldHeight = (value >> bitIndex) & HEIGHTMAP_MASK;
                if (oldHeight == 0) {
                    min = 0;
                } else {
                    min = Math.min(oldHeight + 64, (long) HEIGHTMAP_MASK);
                }
                long newHeight = min;
                newValue |= newHeight << bitIndex;
            }
            return newValue;
        }));
    }

    private static Dynamic<?> makeBiomeContainer(final Dynamic<?> tag, final Int2IntFunction sourceStorage) {
        Int2IntLinkedOpenHashMap int2IntLinkedOpenHashMap = new Int2IntLinkedOpenHashMap();
        for (int i = 0; i < 64; i++) {
            int biomeId = sourceStorage.applyAsInt(i);
            if (!int2IntLinkedOpenHashMap.containsKey(biomeId)) {
                int2IntLinkedOpenHashMap.put(biomeId, int2IntLinkedOpenHashMap.size());
            }
        }
        Dynamic<?> palette = tag.createList(int2IntLinkedOpenHashMap.keySet().stream().map(biomeId1 -> {
            return tag.createString((String) BIOMES_BY_ID.getOrDefault(biomeId1.intValue(), DEFAULT_BIOME));
        }));
        int bits = ceillog2(int2IntLinkedOpenHashMap.size());
        if (bits == 0) {
            return makePalettedContainer(palette);
        }
        int valuesPerLong = 64 / bits;
        int requiredLength = ((64 + valuesPerLong) - 1) / valuesPerLong;
        long[] bitStorage = new long[requiredLength];
        int cellIndex = 0;
        int bitIndex = 0;
        for (int i2 = 0; i2 < 64; i2++) {
            int i3 = cellIndex;
            bitStorage[i3] = bitStorage[i3] | (int2IntLinkedOpenHashMap.get(sourceStorage.applyAsInt(i2)) << bitIndex);
            bitIndex += bits;
            if (bitIndex + bits > 64) {
                cellIndex++;
                bitIndex = 0;
            }
        }
        Dynamic<?> storage = tag.createLongList(Arrays.stream(bitStorage));
        return makePalettedContainer(palette, storage);
    }

    private static Dynamic<?> makePalettedContainer(final Dynamic<?> palette) {
        return palette.createMap(ImmutableMap.of(palette.createString(StructureTemplate.PALETTE_TAG), palette));
    }

    private static Dynamic<?> makePalettedContainer(final Dynamic<?> palette, final Dynamic<?> storage) {
        return palette.createMap(ImmutableMap.of(palette.createString(StructureTemplate.PALETTE_TAG), palette, palette.createString("data"), storage));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Dynamic<?> makeOptimizedPalettedContainer(Dynamic<?> palette, final Dynamic<?> data) {
        List<Dynamic<?>> paletteList = (List) palette.asStream().collect(Collectors.toCollection(ArrayList::new));
        if (paletteList.size() == 1) {
            return makePalettedContainer(palette);
        }
        return makePalettedContainer(padPaletteEntries(palette, data, paletteList), data);
    }

    private static Dynamic<?> padPaletteEntries(final Dynamic<?> palette, final Dynamic<?> data, final List<Dynamic<?>> paletteList) {
        long dataSizeInBits = data.asLongStream().count() * 64;
        long estimatedBitsPerBlock = dataSizeInBits / NoiseRouterData.ISLAND_CHUNK_DISTANCE_SQR;
        int paletteSize = paletteList.size();
        int expectedBitsPerBlock = ceillog2(paletteSize);
        if (estimatedBitsPerBlock > expectedBitsPerBlock) {
            Dynamic<?> airPalleteEntry = palette.createMap(ImmutableMap.of(palette.createString(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG), palette.createString(JigsawBlockEntity.DEFAULT_FINAL_STATE)));
            int minimumPaletteSizeToMatchData = (1 << ((int) (estimatedBitsPerBlock - 1))) + 1;
            int additionalPaletteEntries = minimumPaletteSizeToMatchData - paletteSize;
            for (int i = 0; i < additionalPaletteEntries; i++) {
                paletteList.add(airPalleteEntry);
            }
            return palette.createList(paletteList.stream());
        }
        return palette;
    }

    public static int ceillog2(final int input) {
        if (input == 0) {
            return 0;
        }
        return (int) Math.ceil(Math.log(input) / Math.log(2.0d));
    }
}
