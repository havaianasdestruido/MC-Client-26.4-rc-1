package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.collect.Comparators;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/nbt/NbtUtils.class */
public final class NbtUtils {
    public static final String SNBT_DATA_TAG = "data";
    private static final char PROPERTIES_START = '{';
    private static final char PROPERTIES_END = '}';
    private static final char KEY_VALUE_SEPARATOR = ':';
    private static final int NOT_FOUND = -1;
    private static final int BLOCK_STATE_ID_PROPERTIES_RENAME_VERSION = 5006;
    public static final String LEGACY_BLOCK_STATE_ID_TAG = "Name";
    public static final String LEGACY_BLOCKSTATE_PROPERTY_TAG = "Properties";
    private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR = Comparator.comparingInt(list -> {
        return list.getIntOr(1, 0);
    }).thenComparingInt(list2 -> {
        return list2.getIntOr(0, 0);
    }).thenComparingInt(list3 -> {
        return list3.getIntOr(2, 0);
    });
    private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.comparingDouble(list -> {
        return list.getDoubleOr(1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }).thenComparingDouble(list2 -> {
        return list2.getDoubleOr(0, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }).thenComparingDouble(list3 -> {
        return list3.getDoubleOr(2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    });
    private static final Codec<ResourceKey<Block>> BLOCK_NAME_CODEC = ResourceKey.codec(Registries.BLOCK);
    private static final String ELEMENT_SEPARATOR = ",";
    private static final Splitter COMMA_SPLITTER = Splitter.on(ELEMENT_SEPARATOR);
    private static final Splitter COLON_SPLITTER = Splitter.on(':').limit(2);
    private static final Logger LOGGER = LogUtils.getLogger();

    private NbtUtils() {
    }

    @VisibleForTesting
    public static boolean compareNbt(final Tag expected, final Tag actual, final boolean partialListMatches) {
        if (expected == actual || expected == null) {
            return true;
        }
        if (actual == null || !expected.getClass().equals(actual.getClass())) {
            return false;
        }
        if (expected instanceof CompoundTag) {
            CompoundTag expectedCompound = (CompoundTag) expected;
            CompoundTag actualCompound = (CompoundTag) actual;
            if (actualCompound.size() < expectedCompound.size()) {
                return false;
            }
            for (Map.Entry<String, Tag> entry : expectedCompound.entrySet()) {
                Tag tag = entry.getValue();
                if (!compareNbt(tag, actualCompound.get(entry.getKey()), partialListMatches)) {
                    return false;
                }
            }
            return true;
        }
        if (expected instanceof ListTag) {
            ListTag expectedList = (ListTag) expected;
            if (partialListMatches) {
                ListTag actualList = (ListTag) actual;
                if (expectedList.isEmpty()) {
                    return actualList.isEmpty();
                }
                if (actualList.size() < expectedList.size()) {
                    return false;
                }
                Iterator<Tag> it = expectedList.iterator();
                while (it.hasNext()) {
                    Tag tag2 = it.next();
                    boolean found = false;
                    Iterator<Tag> it2 = actualList.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Tag value = it2.next();
                        if (compareNbt(tag2, value, partialListMatches)) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        return false;
                    }
                }
                return true;
            }
        }
        return expected.equals(actual);
    }

    public static BlockState readBlockState(final HolderGetter<Block> blocks, final CompoundTag tag) {
        Optional read = tag.read("id", BLOCK_NAME_CODEC);
        Objects.requireNonNull(blocks);
        Optional<? extends Holder<Block>> blockHolder = read.flatMap(this::get);
        if (blockHolder.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }
        Block block = (Block) ((Holder) blockHolder.get()).value();
        BlockState result = block.defaultBlockState();
        Optional<CompoundTag> properties = tag.getCompound(StateHolder.PROPERTIES_TAG);
        if (properties.isPresent()) {
            StateDefinition<Block, BlockState> definition = block.getStateDefinition();
            for (String key : properties.get().keySet()) {
                Property<?> property = definition.getProperty(key);
                if (property != null) {
                    result = (BlockState) setValueHelper(result, property, key, properties.get(), tag);
                }
            }
        }
        return result;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(final S result, final Property<T> property, final String key, final CompoundTag properties, final CompoundTag tag) {
        Optional<String> string = properties.getString(key);
        Objects.requireNonNull(property);
        Optional<U> flatMap = string.flatMap(this::getValue);
        if (flatMap.isPresent()) {
            return (S) result.setValue(property, (Comparable) flatMap.get());
        }
        LOGGER.warn("Unable to read property: {} with value: {} for blockstate: {}", new Object[]{key, properties.get(key), tag});
        return result;
    }

    private static void writeStateProperties(final StateHolder<?, ?> state, final CompoundTag tag) {
        if (!state.isSingletonState()) {
            CompoundTag properties = new CompoundTag();
            state.getValues().forEach(value -> {
                properties.putString(value.property().getName(), value.valueName());
            });
            tag.put(StateHolder.PROPERTIES_TAG, properties);
        }
    }

    public static CompoundTag writeBlockState(final BlockState state) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        writeStateProperties(state, tag);
        return tag;
    }

    public static Component toPrettyComponent(final Tag tag) {
        return new TextComponentTagVisitor(LocalTime.ROOT_LOCALE).visit(tag);
    }

    public static String structureToSnbt(final CompoundTag structure) {
        return new SnbtPrinterTagVisitor().visit(packStructureTemplate(structure));
    }

    public static CompoundTag snbtToStructure(final String snbt) throws CommandSyntaxException {
        return unpackStructureTemplate(TagParser.parseCompoundFully(snbt));
    }

    @VisibleForTesting
    static CompoundTag packStructureTemplate(final CompoundTag snbt) {
        ListTag palette;
        int templateVersion = getDataVersion(snbt);
        Optional<ListTag> palettes = snbt.getList(StructureTemplate.PALETTE_LIST_TAG);
        if (palettes.isPresent()) {
            palette = palettes.get().getListOrEmpty(0);
        } else {
            palette = snbt.getListOrEmpty(StructureTemplate.PALETTE_TAG);
        }
        ListTag deflatedPalette = (ListTag) palette.compoundStream().map(compound -> {
            return packBlockState(compound, templateVersion);
        }).map(StringTag::valueOf).collect(Collectors.toCollection(ListTag::new));
        snbt.put(StructureTemplate.PALETTE_TAG, deflatedPalette);
        if (palettes.isPresent()) {
            ListTag newPalettes = new ListTag();
            palettes.get().stream().flatMap(tag -> {
                return tag.asList().stream();
            }).forEach(oldPalette -> {
                CompoundTag newPalette = new CompoundTag();
                for (int i = 0; i < oldPalette.size(); i++) {
                    newPalette.putString((String) deflatedPalette.getString(i).orElseThrow(), packBlockState((CompoundTag) oldPalette.getCompound(i).orElseThrow(), templateVersion));
                }
                newPalettes.add(newPalette);
            });
            snbt.put(StructureTemplate.PALETTE_LIST_TAG, newPalettes);
        }
        Optional<ListTag> oldEntities = snbt.getList(StructureTemplate.ENTITIES_TAG);
        if (oldEntities.isPresent()) {
            ListTag newEntities = (ListTag) oldEntities.get().compoundStream().sorted(Comparator.comparing(tag2 -> {
                return tag2.getList("pos");
            }, Comparators.emptiesLast(YXZ_LISTTAG_DOUBLE_COMPARATOR))).collect(Collectors.toCollection(ListTag::new));
            snbt.put(StructureTemplate.ENTITIES_TAG, newEntities);
        }
        ListTag blockData = (ListTag) snbt.getList(StructureTemplate.BLOCKS_TAG).stream().flatMap((v0) -> {
            return v0.compoundStream();
        }).sorted(Comparator.comparing(tag3 -> {
            return tag3.getList("pos");
        }, Comparators.emptiesLast(YXZ_LISTTAG_INT_COMPARATOR))).peek(block -> {
            block.putString(StructureTemplate.BLOCK_TAG_STATE, (String) deflatedPalette.getString(block.getIntOr(StructureTemplate.BLOCK_TAG_STATE, 0)).orElseThrow());
        }).collect(Collectors.toCollection(ListTag::new));
        snbt.put("data", blockData);
        snbt.remove(StructureTemplate.BLOCKS_TAG);
        return snbt;
    }

    @VisibleForTesting
    static CompoundTag unpackStructureTemplate(final CompoundTag template) {
        int templateVersion = getDataVersion(template);
        ListTag packedPalette = template.getListOrEmpty(StructureTemplate.PALETTE_TAG);
        Map<String, Tag> palette = (Map) packedPalette.stream().flatMap(tag -> {
            return tag.asString().stream();
        }).collect(ImmutableMap.toImmutableMap(Function.identity(), compound -> {
            return unpackBlockState(compound, templateVersion);
        }));
        Optional<ListTag> oldPalettes = template.getList(StructureTemplate.PALETTE_LIST_TAG);
        if (oldPalettes.isPresent()) {
            template.put(StructureTemplate.PALETTE_LIST_TAG, (Tag) oldPalettes.get().compoundStream().map(oldPalette -> {
                return (ListTag) palette.keySet().stream().map(key -> {
                    return (String) oldPalette.getString(key).orElseThrow();
                }).map(compound2 -> {
                    return unpackBlockState(compound2, templateVersion);
                }).collect(Collectors.toCollection(ListTag::new));
            }).collect(Collectors.toCollection(ListTag::new)));
            template.remove(StructureTemplate.PALETTE_TAG);
        } else {
            template.put(StructureTemplate.PALETTE_TAG, (Tag) palette.values().stream().collect(Collectors.toCollection(ListTag::new)));
        }
        Optional<ListTag> maybeBlocks = template.getList("data");
        if (maybeBlocks.isPresent()) {
            Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
            object2IntOpenHashMap.defaultReturnValue(-1);
            for (int i = 0; i < packedPalette.size(); i++) {
                object2IntOpenHashMap.put((String) packedPalette.getString(i).orElseThrow(), i);
            }
            ListTag blocks = maybeBlocks.get();
            for (int i2 = 0; i2 < blocks.size(); i2++) {
                CompoundTag block = (CompoundTag) blocks.getCompound(i2).orElseThrow();
                String stateName = (String) block.getString(StructureTemplate.BLOCK_TAG_STATE).orElseThrow();
                int stateId = object2IntOpenHashMap.getInt(stateName);
                if (stateId == -1) {
                    throw new IllegalStateException("Entry " + stateName + " missing from palette");
                }
                block.putInt(StructureTemplate.BLOCK_TAG_STATE, stateId);
            }
            template.put(StructureTemplate.BLOCKS_TAG, blocks);
            template.remove("data");
        }
        return template;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @VisibleForTesting
    public static String packBlockState(final CompoundTag compound, final int version) {
        String idTag;
        String propertiesTag;
        if (version >= BLOCK_STATE_ID_PROPERTIES_RENAME_VERSION) {
            idTag = "id";
            propertiesTag = StateHolder.PROPERTIES_TAG;
        } else {
            idTag = LEGACY_BLOCK_STATE_ID_TAG;
            propertiesTag = LEGACY_BLOCKSTATE_PROPERTY_TAG;
        }
        StringBuilder builder = new StringBuilder((String) compound.getString(idTag).orElseThrow());
        compound.getCompound(propertiesTag).ifPresent(properties -> {
            String keyValues = (String) properties.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(entry -> {
                return ((String) entry.getKey()) + ":" + ((String) ((Tag) entry.getValue()).asString().orElseThrow());
            }).collect(Collectors.joining(ELEMENT_SEPARATOR));
            builder.append('{').append(keyValues).append('}');
        });
        return builder.toString();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @VisibleForTesting
    public static CompoundTag unpackBlockState(final String compound, final int version) {
        String name;
        CompoundTag tag = new CompoundTag();
        int openIndex = compound.indexOf(PROPERTIES_START);
        CompoundTag properties = new CompoundTag();
        if (openIndex >= 0) {
            name = compound.substring(0, openIndex);
            if (openIndex + 2 <= compound.length()) {
                String values = compound.substring(openIndex + 1, compound.indexOf(PROPERTIES_END, openIndex));
                COMMA_SPLITTER.split(values).forEach(keyValue -> {
                    List<String> parts = COLON_SPLITTER.splitToList(keyValue);
                    if (parts.size() == 2) {
                        properties.putString(parts.get(0), parts.get(1));
                    } else {
                        LOGGER.error("Something went wrong parsing: '{}' -- incorrect gamedata!", compound);
                    }
                });
            }
        } else {
            name = compound;
        }
        if (version >= BLOCK_STATE_ID_PROPERTIES_RENAME_VERSION) {
            tag.putString("id", name);
            if (!properties.isEmpty()) {
                tag.put(StateHolder.PROPERTIES_TAG, properties);
            }
        } else {
            tag.putString(LEGACY_BLOCK_STATE_ID_TAG, name);
            if (!properties.isEmpty()) {
                tag.put(LEGACY_BLOCKSTATE_PROPERTY_TAG, properties);
            }
        }
        return tag;
    }

    public static CompoundTag addCurrentDataVersion(final CompoundTag tag) {
        int version = SharedConstants.getCurrentVersion().dataVersion().version();
        return addDataVersion(tag, version);
    }

    public static CompoundTag addDataVersion(final CompoundTag tag, final int version) {
        tag.putInt(SharedConstants.DATA_VERSION_TAG, version);
        return tag;
    }

    public static <T> Dynamic<T> addDataVersion(final Dynamic<T> tag, final int version) {
        return tag.set(SharedConstants.DATA_VERSION_TAG, tag.createInt(version));
    }

    public static void addCurrentDataVersion(final ValueOutput output) {
        int version = SharedConstants.getCurrentVersion().dataVersion().version();
        addDataVersion(output, version);
    }

    public static void addDataVersion(final ValueOutput output, final int version) {
        output.putInt(SharedConstants.DATA_VERSION_TAG, version);
    }

    public static int getDataVersion(final CompoundTag tag) {
        return getDataVersion(tag, -1);
    }

    public static int getDataVersion(final CompoundTag tag, final int _default) {
        return tag.getIntOr(SharedConstants.DATA_VERSION_TAG, _default);
    }

    public static int getDataVersion(final Dynamic<?> dynamic) {
        return getDataVersion(dynamic, -1);
    }

    public static int getDataVersion(final Dynamic<?> dynamic, final int _default) {
        return dynamic.get(SharedConstants.DATA_VERSION_TAG).asInt(_default);
    }
}
