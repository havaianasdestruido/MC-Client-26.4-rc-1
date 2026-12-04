package net.minecraft.util.datafix.fixes;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkProtoTickListFix.class */
public class ChunkProtoTickListFix extends DataFix {
    private static final int SECTION_WIDTH = 16;
    private static final ImmutableSet<String> ALWAYS_WATERLOGGED = ImmutableSet.of("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");

    public ChunkProtoTickListFix(final Schema outputSchema) {
        super(outputSchema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> levelFinder = chunkType.findField("Level");
        OpticFinder<?> sectionsFinder = levelFinder.type().findField("Sections");
        OpticFinder<?> sectionFinder = sectionsFinder.type().getElement().finder();
        OpticFinder<?> blockStateContainerFinder = sectionFinder.type().findField("block_states");
        OpticFinder<?> biomeContainerFinder = sectionFinder.type().findField("biomes");
        OpticFinder<?> blockStatePaletteFinder = blockStateContainerFinder.type().findField(StructureTemplate.PALETTE_TAG);
        OpticFinder<?> tileTickFinder = levelFinder.type().findField("TileTicks");
        return fixTypeEverywhereTyped("ChunkProtoTickListFix", chunkType, chunk -> {
            return chunk.updateTyped(levelFinder, level -> {
                Typed level = level.update(DSL.remainderFinder(), tag -> {
                    return (Dynamic) DataFixUtils.orElse(tag.get("LiquidTicks").result().map(v -> {
                        return tag.set("fluid_ticks", v).remove("LiquidTicks");
                    }), tag);
                });
                Dynamic<?> chunkTag = (Dynamic) level.get(DSL.remainderFinder());
                MutableInt lowestY = new MutableInt();
                Int2ObjectArrayMap int2ObjectArrayMap = new Int2ObjectArrayMap();
                level.getOptionalTyped(sectionsFinder).ifPresent(sections -> {
                    sections.getAllTyped(sectionFinder).forEach(section -> {
                        Dynamic<?> sectionRemainder = (Dynamic) section.get(DSL.remainderFinder());
                        int sectionY = sectionRemainder.get("Y").asInt(Integer.MAX_VALUE);
                        if (sectionY == Integer.MAX_VALUE) {
                            return;
                        }
                        if (section.getOptionalTyped(biomeContainerFinder).isPresent()) {
                            lowestY.setValue(Math.min(sectionY, lowestY.intValue()));
                        }
                        section.getOptionalTyped(blockStateContainerFinder).ifPresent(blockContainer -> {
                            int2ObjectArrayMap.put(sectionY, Suppliers.memoize(() -> {
                                List<? extends Dynamic<?>> palette = (List) blockContainer.getOptionalTyped(blockStatePaletteFinder).map(x -> {
                                    return (List) x.write().result().map(r -> {
                                        return r.asList(Function.identity());
                                    }).orElse(Collections.emptyList());
                                }).orElse(Collections.emptyList());
                                long[] data = ((Dynamic) blockContainer.get(DSL.remainderFinder())).get("data").asLongStream().toArray();
                                return new PoorMansPalettedContainer(palette, data);
                            }));
                        });
                    });
                });
                byte sectionMinY = lowestY.byteValue();
                Typed level2 = level.update(DSL.remainderFinder(), remainder -> {
                    return remainder.update("yPos", y -> {
                        return y.createByte(sectionMinY);
                    });
                });
                if (level2.getOptionalTyped(tileTickFinder).isPresent() || chunkTag.get("fluid_ticks").result().isPresent()) {
                    return level2;
                }
                int sectionX = chunkTag.get(SerializableChunkData.X_POS_TAG).asInt(0);
                int sectionZ = chunkTag.get(SerializableChunkData.Z_POS_TAG).asInt(0);
                Dynamic<?> fluidTicks = makeTickList(chunkTag, int2ObjectArrayMap, sectionMinY, sectionX, sectionZ, "LiquidsToBeTicked", ChunkProtoTickListFix::getLiquid);
                Dynamic<?> blockTicks = makeTickList(chunkTag, int2ObjectArrayMap, sectionMinY, sectionX, sectionZ, "ToBeTicked", ChunkProtoTickListFix::getBlock);
                Optional<? extends Pair<? extends Typed<?>, ?>> parsedBlockTicks = tileTickFinder.type().readTyped(blockTicks).result();
                if (parsedBlockTicks.isPresent()) {
                    level2 = level2.set(tileTickFinder, (Typed) ((Pair) parsedBlockTicks.get()).getFirst());
                }
                return level2.update(DSL.remainderFinder(), remainder2 -> {
                    return remainder2.remove("ToBeTicked").remove("LiquidsToBeTicked").set("fluid_ticks", fluidTicks);
                });
            });
        });
    }

    private Dynamic<?> makeTickList(final Dynamic<?> tag, final Int2ObjectMap<Supplier<PoorMansPalettedContainer>> palettedContainers, final byte sectionMinY, final int sectionX, final int sectionZ, final String protoTickListTag, final Function<Dynamic<?>, String> typeGetter) {
        Stream<Dynamic<?>> newTickList = Stream.empty();
        List<? extends Dynamic<?>> ticksPerSection = tag.get(protoTickListTag).asList(Function.identity());
        for (int sectionYIndex = 0; sectionYIndex < ticksPerSection.size(); sectionYIndex++) {
            int sectionY = sectionYIndex + sectionMinY;
            Supplier<PoorMansPalettedContainer> container = (Supplier) palettedContainers.get(sectionY);
            Stream<? extends Dynamic<?>> newTickListForSection = ((Dynamic) ticksPerSection.get(sectionYIndex)).asStream().mapToInt(pos -> {
                return pos.asShort((short) -1);
            }).filter(pos2 -> {
                return pos2 > 0;
            }).mapToObj(pos3 -> {
                return createTick(tag, container, sectionX, sectionY, sectionZ, pos3, typeGetter);
            });
            newTickList = Stream.concat(newTickList, newTickListForSection);
        }
        return tag.createList(newTickList);
    }

    private static String getBlock(final Dynamic<?> blockState) {
        return blockState != null ? blockState.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(JigsawBlockEntity.DEFAULT_FINAL_STATE) : JigsawBlockEntity.DEFAULT_FINAL_STATE;
    }

    private static String getLiquid(final Dynamic<?> blockState) {
        if (blockState == null) {
            return "minecraft:empty";
        }
        String block = blockState.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE);
        if (ItemPotionFix.DEFAULT.equals(block)) {
            return blockState.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get("level").asInt(0) == 0 ? ItemPotionFix.DEFAULT : "minecraft:flowing_water";
        } else if ("minecraft:lava".equals(block)) {
            return blockState.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get("level").asInt(0) == 0 ? "minecraft:lava" : "minecraft:flowing_lava";
        } else if (ALWAYS_WATERLOGGED.contains(block) || blockState.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get("waterlogged").asBoolean(false)) {
            return ItemPotionFix.DEFAULT;
        } else {
            return "minecraft:empty";
        }
    }

    private Dynamic<?> createTick(final Dynamic<?> tag, final Supplier<PoorMansPalettedContainer> container, final int sectionX, final int sectionY, final int sectionZ, final int pos, final Function<Dynamic<?>, String> typeGetter) {
        int relativeX = pos & 15;
        int relativeY = (pos >>> 4) & 15;
        int relativeZ = (pos >>> 8) & 15;
        String type = typeGetter.apply(container != null ? container.get().get(relativeX, relativeY, relativeZ) : null);
        return tag.createMap(ImmutableMap.builder().put(tag.createString("i"), tag.createString(type)).put(tag.createString("x"), tag.createInt((sectionX * 16) + relativeX)).put(tag.createString("y"), tag.createInt((sectionY * 16) + relativeY)).put(tag.createString("z"), tag.createInt((sectionZ * 16) + relativeZ)).put(tag.createString("t"), tag.createInt(0)).put(tag.createString("p"), tag.createInt(0)).build());
    }

    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkProtoTickListFix$PoorMansPalettedContainer.class */
    public static final class PoorMansPalettedContainer {
        private static final long SIZE_BITS = 4;
        private final List<? extends Dynamic<?>> palette;
        private final long[] data;
        private final int bits;
        private final long mask;
        private final int valuesPerLong;

        public PoorMansPalettedContainer(final List<? extends Dynamic<?>> palette, final long[] data) {
            this.palette = palette;
            this.data = data;
            this.bits = Math.max(4, ChunkHeightAndBiomeFix.ceillog2(palette.size()));
            this.mask = (1 << this.bits) - 1;
            this.valuesPerLong = (char) (64 / this.bits);
        }

        public Dynamic<?> get(final int x, final int y, final int z) {
            int entryCount = this.palette.size();
            if (entryCount < 1) {
                return null;
            }
            if (entryCount == 1) {
                return (Dynamic) this.palette.getFirst();
            }
            int index = getIndex(x, y, z);
            int cellIndex = index / this.valuesPerLong;
            if (cellIndex < 0 || cellIndex >= this.data.length) {
                return null;
            }
            long cellValue = this.data[cellIndex];
            int bitIndex = (index - (cellIndex * this.valuesPerLong)) * this.bits;
            int paletteIndex = (int) ((cellValue >> bitIndex) & this.mask);
            if (paletteIndex < 0 || paletteIndex >= entryCount) {
                return null;
            }
            return this.palette.get(paletteIndex);
        }

        private int getIndex(final int x, final int y, final int z) {
            return (((y << 4) | z) << 4) | x;
        }

        public List<? extends Dynamic<?>> palette() {
            return this.palette;
        }

        public long[] data() {
            return this.data;
        }
    }
}
