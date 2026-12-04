package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.util.datafix.PackedBitStorage;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LeavesFix.class */
public class LeavesFix extends DataFix {
    private static final int NORTH_WEST_MASK = 128;
    private static final int WEST_MASK = 64;
    private static final int SOUTH_WEST_MASK = 32;
    private static final int SOUTH_MASK = 16;
    private static final int SOUTH_EAST_MASK = 8;
    private static final int EAST_MASK = 4;
    private static final int NORTH_EAST_MASK = 2;
    private static final int NORTH_MASK = 1;
    private static final int DECAY_DISTANCE = 7;
    private static final int SIZE_BITS = 12;
    private static final int SIZE = 4096;
    private static final int[][] DIRECTIONS = {new int[]{-1, 0, 0}, new int[]{1, 0, 0}, new int[]{0, -1, 0}, new int[]{0, 1, 0}, new int[]{0, 0, -1}, new int[]{0, 0, 1}};
    private static final Object2IntMap<String> LEAVES = (Object2IntMap) DataFixUtils.make(new Object2IntOpenHashMap(), map -> {
        map.put("minecraft:acacia_leaves", 0);
        map.put("minecraft:birch_leaves", 1);
        map.put("minecraft:dark_oak_leaves", 2);
        map.put("minecraft:jungle_leaves", 3);
        map.put("minecraft:oak_leaves", 4);
        map.put("minecraft:spruce_leaves", 5);
    });
    private static final Set<String> LOGS = ImmutableSet.of("minecraft:acacia_bark", "minecraft:birch_bark", "minecraft:dark_oak_bark", "minecraft:jungle_bark", "minecraft:oak_bark", "minecraft:spruce_bark", new String[]{"minecraft:acacia_log", "minecraft:birch_log", "minecraft:dark_oak_log", "minecraft:jungle_log", "minecraft:oak_log", "minecraft:spruce_log", "minecraft:stripped_acacia_log", "minecraft:stripped_birch_log", "minecraft:stripped_dark_oak_log", "minecraft:stripped_jungle_log", "minecraft:stripped_oak_log", "minecraft:stripped_spruce_log"});

    public LeavesFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> chunkType = getInputSchema().getType(References.CHUNK);
        OpticFinder<?> levelFinder = chunkType.findField("Level");
        OpticFinder<?> sectionsFinder = levelFinder.type().findField("Sections");
        List.ListType type = sectionsFinder.type();
        if (!(type instanceof List.ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }
        Type<?> sectionType = type.getElement();
        OpticFinder<?> sectionFinder = DSL.typeFinder(sectionType);
        return fixTypeEverywhereTyped("Leaves fix", chunkType, chunk -> {
            return chunk.updateTyped(levelFinder, level -> {
                int[] sides = {0};
                Typed<?> newLevel = level.updateTyped(sectionsFinder, sections -> {
                    LeavesSection section;
                    Int2ObjectOpenHashMap int2ObjectOpenHashMap = new Int2ObjectOpenHashMap((Map) sections.getAllTyped(sectionFinder).stream().map(section2 -> {
                        return new LeavesSection(section2, getInputSchema());
                    }).collect(Collectors.toMap((v0) -> {
                        return v0.getIndex();
                    }, s -> {
                        return s;
                    })));
                    if (int2ObjectOpenHashMap.values().stream().allMatch((v0) -> {
                        return v0.isSkippable();
                    })) {
                        return sections;
                    }
                    java.util.List<IntSet> queue = new ArrayList<>();
                    for (int i = 0; i < 7; i++) {
                        queue.add(new IntOpenHashSet());
                    }
                    ObjectIterator it = int2ObjectOpenHashMap.values().iterator();
                    while (it.hasNext()) {
                        LeavesSection section3 = (LeavesSection) it.next();
                        if (!section3.isSkippable()) {
                            for (int i2 = 0; i2 < 4096; i2++) {
                                int block = section3.getBlock(i2);
                                if (section3.isLog(block)) {
                                    queue.get(0).add((section3.getIndex() << 12) | i2);
                                } else if (section3.isLeaf(block)) {
                                    int x = getX(i2);
                                    int z = getZ(i2);
                                    sides[0] = sides[0] | getSideMask(x == 0, x == 15, z == 0, z == 15);
                                }
                            }
                        }
                    }
                    for (int i3 = 1; i3 < 7; i3++) {
                        IntSet set = queue.get(i3 - 1);
                        IntSet newSet = queue.get(i3);
                        IntIterator iterator = set.iterator();
                        while (iterator.hasNext()) {
                            int posChunk = iterator.nextInt();
                            int x2 = getX(posChunk);
                            int y = getY(posChunk);
                            int z2 = getZ(posChunk);
                            int[][] arr$ = DIRECTIONS;
                            for (int[] direction : arr$) {
                                int nx = x2 + direction[0];
                                int nyChunk = y + direction[1];
                                int nz = z2 + direction[2];
                                if (nx >= 0 && nx <= 15 && nz >= 0 && nz <= 15 && nyChunk >= 0 && nyChunk <= 255 && (section = (LeavesSection) int2ObjectOpenHashMap.get(nyChunk >> 4)) != null && !section.isSkippable()) {
                                    int posSection = getIndex(nx, nyChunk & 15, nz);
                                    int block2 = section.getBlock(posSection);
                                    if (section.isLeaf(block2)) {
                                        int oldDistance = section.getDistance(block2);
                                        if (oldDistance > i3) {
                                            section.setDistance(posSection, block2, i3);
                                            newSet.add(getIndex(nx, nyChunk, nz));
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return sections.updateTyped(sectionFinder, section4 -> {
                        return ((LeavesSection) int2ObjectOpenHashMap.get(((Dynamic) section4.get(DSL.remainderFinder())).get("Y").asInt(0))).write(section4);
                    });
                });
                if (sides[0] != 0) {
                    newLevel = newLevel.update(DSL.remainderFinder(), tag -> {
                        Dynamic<?> upgradeData = (Dynamic) DataFixUtils.orElse(tag.get("UpgradeData").result(), tag.emptyMap());
                        return tag.set("UpgradeData", upgradeData.set("Sides", tag.createByte((byte) (upgradeData.get("Sides").asByte((byte) 0) | sides[0]))));
                    });
                }
                return newLevel;
            });
        });
    }

    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LeavesFix$Section.class */
    public static abstract class Section {
        protected static final String BLOCK_STATES_TAG = "BlockStates";
        protected static final String NAME_TAG = "Name";
        protected static final String PROPERTIES_TAG = "Properties";
        private final Type<Pair<String, Dynamic<?>>> blockStateType = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
        protected final OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> paletteFinder = DSL.fieldFinder("Palette", DSL.list(this.blockStateType));
        protected final java.util.List<Dynamic<?>> palette;
        protected final int index;
        protected PackedBitStorage storage;

        protected abstract boolean skippable();

        public Section(final Typed<?> section, final Schema inputSchema) {
            if (!Objects.equals(inputSchema.getType(References.BLOCK_STATE), this.blockStateType)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }
            Optional<java.util.List<Pair<String, Dynamic<?>>>> typedPalette = section.getOptional(this.paletteFinder);
            this.palette = (java.util.List) typedPalette.map(p -> {
                return (java.util.List) p.stream().map((v0) -> {
                    return v0.getSecond();
                }).collect(Collectors.toList());
            }).orElse(ImmutableList.of());
            Dynamic<?> tag = (Dynamic) section.get(DSL.remainderFinder());
            this.index = tag.get("Y").asInt(0);
            readStorage(tag);
        }

        protected void readStorage(final Dynamic<?> tag) {
            if (skippable()) {
                this.storage = null;
                return;
            }
            long[] states = tag.get(BLOCK_STATES_TAG).asLongStream().toArray();
            int size = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
            this.storage = new PackedBitStorage(size, 4096, states);
        }

        public Typed<?> write(final Typed<?> section) {
            if (isSkippable()) {
                return section;
            }
            return section.update(DSL.remainderFinder(), tag -> {
                return tag.set(BLOCK_STATES_TAG, tag.createLongList(Arrays.stream(this.storage.getRaw())));
            }).set(this.paletteFinder, (java.util.List) this.palette.stream().map(b -> {
                return Pair.of(References.BLOCK_STATE.typeName(), b);
            }).collect(Collectors.toList()));
        }

        public boolean isSkippable() {
            return this.storage == null;
        }

        public int getBlock(final int pos) {
            return this.storage.get(pos);
        }

        protected static int getStateId(final String blockName, final boolean persistent, final int distance) {
            return (LeavesFix.LEAVES.get(blockName).intValue() << 5) | (persistent ? 16 : 0) | distance;
        }

        public int getIndex() {
            return this.index;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/LeavesFix$LeavesSection.class */
    public static final class LeavesSection extends Section {
        private static final String PERSISTENT = "persistent";
        private static final String DECAYABLE = "decayable";
        private static final String DISTANCE = "distance";
        private IntSet leaveIds;
        private IntSet logIds;
        private Int2IntMap stateToIdMap;

        public LeavesSection(final Typed<?> section, final Schema inputSchema) {
            super(section, inputSchema);
        }

        @Override // net.minecraft.util.datafix.fixes.LeavesFix.Section
        protected boolean skippable() {
            this.leaveIds = new IntOpenHashSet();
            this.logIds = new IntOpenHashSet();
            this.stateToIdMap = new Int2IntOpenHashMap();
            for (int i = 0; i < this.palette.size(); i++) {
                Dynamic<?> paletteTag = this.palette.get(i);
                String blockName = paletteTag.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE);
                if (LeavesFix.LEAVES.containsKey(blockName)) {
                    boolean persistent = Objects.equals(paletteTag.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get(DECAYABLE).asString(LocalTime.ROOT_LOCALE), SnbtOperations.BUILTIN_FALSE);
                    this.leaveIds.add(i);
                    this.stateToIdMap.put(getStateId(blockName, persistent, 7), i);
                    this.palette.set(i, makeLeafTag(paletteTag, blockName, persistent, 7));
                }
                if (LeavesFix.LOGS.contains(blockName)) {
                    this.logIds.add(i);
                }
            }
            return this.leaveIds.isEmpty() && this.logIds.isEmpty();
        }

        private Dynamic<?> makeLeafTag(final Dynamic<?> input, final String blockName, final boolean persistent, final int distance) {
            Dynamic<?> properties = input.emptyMap();
            Dynamic<?> properties2 = properties.set(PERSISTENT, properties.createString(persistent ? SnbtOperations.BUILTIN_TRUE : SnbtOperations.BUILTIN_FALSE));
            Dynamic<?> tag = input.emptyMap().set(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, properties2.set(DISTANCE, properties2.createString(Integer.toString(distance))));
            return tag.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, tag.createString(blockName));
        }

        public boolean isLog(final int block) {
            return this.logIds.contains(block);
        }

        public boolean isLeaf(final int block) {
            return this.leaveIds.contains(block);
        }

        private int getDistance(final int block) {
            if (isLog(block)) {
                return 0;
            }
            return Integer.parseInt(this.palette.get(block).get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get(DISTANCE).asString(LocalTime.ROOT_LOCALE));
        }

        private void setDistance(final int pos, final int block, final int distance) {
            Dynamic<?> baseTag = this.palette.get(block);
            String blockName = baseTag.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE);
            boolean persistent = Objects.equals(baseTag.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get(PERSISTENT).asString(LocalTime.ROOT_LOCALE), SnbtOperations.BUILTIN_TRUE);
            int stateId = getStateId(blockName, persistent, distance);
            if (!this.stateToIdMap.containsKey(stateId)) {
                int id = this.palette.size();
                this.leaveIds.add(id);
                this.stateToIdMap.put(stateId, id);
                this.palette.add(makeLeafTag(baseTag, blockName, persistent, distance));
            }
            int id2 = this.stateToIdMap.get(stateId);
            if ((1 << this.storage.getBits()) <= id2) {
                PackedBitStorage newStorage = new PackedBitStorage(this.storage.getBits() + 1, 4096);
                for (int i = 0; i < 4096; i++) {
                    newStorage.set(i, this.storage.get(i));
                }
                this.storage = newStorage;
            }
            this.storage.set(pos, id2);
        }
    }

    public static int getIndex(final int x, final int y, final int z) {
        return (y << 8) | (z << 4) | x;
    }

    private int getX(final int index) {
        return index & 15;
    }

    private int getY(final int index) {
        return (index >> 8) & 255;
    }

    private int getZ(final int index) {
        return (index >> 4) & 15;
    }

    public static int getSideMask(final boolean west, final boolean east, final boolean north, final boolean south) {
        int s = 0;
        if (north) {
            if (east) {
                s = 0 | 2;
            } else if (west) {
                s = 0 | 128;
            } else {
                s = 0 | 1;
            }
        } else if (south) {
            if (west) {
                s = 0 | 32;
            } else if (east) {
                s = 0 | 8;
            } else {
                s = 0 | 16;
            }
        } else if (east) {
            s = 0 | 4;
        } else if (west) {
            s = 0 | 64;
        }
        return s;
    }
}
