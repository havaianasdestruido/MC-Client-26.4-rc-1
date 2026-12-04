package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.util.dx.DXConst;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.PackedBitStorage;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix.class */
public class ChunkPalettedStorageFix extends DataFix {
    private static final int NORTH_WEST_MASK = 128;
    private static final int WEST_MASK = 64;
    private static final int SOUTH_WEST_MASK = 32;
    private static final int SOUTH_MASK = 16;
    private static final int SOUTH_EAST_MASK = 8;
    private static final int EAST_MASK = 4;
    private static final int NORTH_EAST_MASK = 2;
    private static final int NORTH_MASK = 1;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SIZE = 4096;

    public ChunkPalettedStorageFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }

    private static Dynamic<?> legacyBlockState(final String id, final Map<String, String> properties) {
        Dynamic<Tag> dynamic = new Dynamic<>(NbtOps.INSTANCE, new CompoundTag());
        Dynamic<Tag> blockState = dynamic.set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, dynamic.createString(id));
        if (!properties.isEmpty()) {
            blockState = blockState.set(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG, dynamic.createMap((Map) properties.entrySet().stream().collect(Collectors.toMap(entry -> {
                return dynamic.createString((String) entry.getKey());
            }, entry2 -> {
                return dynamic.createString((String) entry2.getValue());
            }))));
        }
        return blockState;
    }

    private static Dynamic<?> legacyBlockState(final String id) {
        return legacyBlockState(id, Map.of());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$MappingConstants.class */
    public static class MappingConstants {
        private static final BitSet VIRTUAL = new BitSet(256);
        private static final BitSet FIX = new BitSet(256);
        private static final Dynamic<?> PUMPKIN = ChunkPalettedStorageFix.legacyBlockState("minecraft:pumpkin");
        private static final Dynamic<?> SNOWY_PODZOL = ChunkPalettedStorageFix.legacyBlockState("minecraft:podzol", Map.of("snowy", SnbtOperations.BUILTIN_TRUE));
        private static final Dynamic<?> SNOWY_GRASS = ChunkPalettedStorageFix.legacyBlockState("minecraft:grass_block", Map.of("snowy", SnbtOperations.BUILTIN_TRUE));
        private static final Dynamic<?> SNOWY_MYCELIUM = ChunkPalettedStorageFix.legacyBlockState("minecraft:mycelium", Map.of("snowy", SnbtOperations.BUILTIN_TRUE));
        private static final Dynamic<?> UPPER_SUNFLOWER = ChunkPalettedStorageFix.legacyBlockState("minecraft:sunflower", Map.of("half", "upper"));
        private static final Dynamic<?> UPPER_LILAC = ChunkPalettedStorageFix.legacyBlockState("minecraft:lilac", Map.of("half", "upper"));
        private static final Dynamic<?> UPPER_TALL_GRASS = ChunkPalettedStorageFix.legacyBlockState("minecraft:tall_grass", Map.of("half", "upper"));
        private static final Dynamic<?> UPPER_LARGE_FERN = ChunkPalettedStorageFix.legacyBlockState("minecraft:large_fern", Map.of("half", "upper"));
        private static final Dynamic<?> UPPER_ROSE_BUSH = ChunkPalettedStorageFix.legacyBlockState("minecraft:rose_bush", Map.of("half", "upper"));
        private static final Dynamic<?> UPPER_PEONY = ChunkPalettedStorageFix.legacyBlockState("minecraft:peony", Map.of("half", "upper"));
        private static final Map<String, Dynamic<?>> FLOWER_POT_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            map.put("minecraft:air0", ChunkPalettedStorageFix.legacyBlockState("minecraft:flower_pot"));
            map.put("minecraft:red_flower0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_poppy"));
            map.put("minecraft:red_flower1", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_blue_orchid"));
            map.put("minecraft:red_flower2", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_allium"));
            map.put("minecraft:red_flower3", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_azure_bluet"));
            map.put("minecraft:red_flower4", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_red_tulip"));
            map.put("minecraft:red_flower5", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_orange_tulip"));
            map.put("minecraft:red_flower6", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_white_tulip"));
            map.put("minecraft:red_flower7", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_pink_tulip"));
            map.put("minecraft:red_flower8", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_oxeye_daisy"));
            map.put("minecraft:yellow_flower0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_dandelion"));
            map.put("minecraft:sapling0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_oak_sapling"));
            map.put("minecraft:sapling1", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_spruce_sapling"));
            map.put("minecraft:sapling2", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_birch_sapling"));
            map.put("minecraft:sapling3", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_jungle_sapling"));
            map.put("minecraft:sapling4", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_acacia_sapling"));
            map.put("minecraft:sapling5", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_dark_oak_sapling"));
            map.put("minecraft:red_mushroom0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_red_mushroom"));
            map.put("minecraft:brown_mushroom0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_brown_mushroom"));
            map.put("minecraft:deadbush0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_dead_bush"));
            map.put("minecraft:tallgrass2", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_fern"));
            map.put("minecraft:cactus0", ChunkPalettedStorageFix.legacyBlockState("minecraft:potted_cactus"));
        });
        private static final Map<String, Dynamic<?>> SKULL_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            mapSkull(map, 0, "skeleton", "skull");
            mapSkull(map, 1, "wither_skeleton", "skull");
            mapSkull(map, 2, "zombie", PartNames.HEAD);
            mapSkull(map, 3, "player", PartNames.HEAD);
            mapSkull(map, 4, "creeper", PartNames.HEAD);
            mapSkull(map, 5, "dragon", PartNames.HEAD);
        });
        private static final Map<String, Dynamic<?>> DOOR_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            mapDoor(map, "oak_door");
            mapDoor(map, "iron_door");
            mapDoor(map, "spruce_door");
            mapDoor(map, "birch_door");
            mapDoor(map, "jungle_door");
            mapDoor(map, "acacia_door");
            mapDoor(map, "dark_oak_door");
        });
        private static final Map<String, Dynamic<?>> NOTE_BLOCK_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            for (int i = 0; i < 26; i++) {
                map.put("true" + i, ChunkPalettedStorageFix.legacyBlockState("minecraft:note_block", Map.of("powered", SnbtOperations.BUILTIN_TRUE, "note", String.valueOf(i))));
                map.put("false" + i, ChunkPalettedStorageFix.legacyBlockState("minecraft:note_block", Map.of("powered", SnbtOperations.BUILTIN_FALSE, "note", String.valueOf(i))));
            }
        });
        private static final Int2ObjectMap<String> DYE_COLOR_MAP = (Int2ObjectMap) DataFixUtils.make(new Int2ObjectOpenHashMap(), map -> {
            map.put(0, "white");
            map.put(1, "orange");
            map.put(2, "magenta");
            map.put(3, "light_blue");
            map.put(4, "yellow");
            map.put(5, "lime");
            map.put(6, "pink");
            map.put(7, "gray");
            map.put(8, "light_gray");
            map.put(9, "cyan");
            map.put(10, "purple");
            map.put(11, "blue");
            map.put(12, "brown");
            map.put(13, "green");
            map.put(14, "red");
            map.put(15, "black");
        });
        private static final Map<String, Dynamic<?>> BED_BLOCK_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            ObjectIterator it = DYE_COLOR_MAP.int2ObjectEntrySet().iterator();
            while (it.hasNext()) {
                Int2ObjectMap.Entry<String> entry = (Int2ObjectMap.Entry) it.next();
                if (!Objects.equals(entry.getValue(), "red")) {
                    addBeds(map, entry.getIntKey(), (String) entry.getValue());
                }
            }
        });
        private static final Map<String, Dynamic<?>> BANNER_BLOCK_MAP = (Map) DataFixUtils.make(new HashMap(), map -> {
            ObjectIterator it = DYE_COLOR_MAP.int2ObjectEntrySet().iterator();
            while (it.hasNext()) {
                Int2ObjectMap.Entry<String> entry = (Int2ObjectMap.Entry) it.next();
                if (!Objects.equals(entry.getValue(), "white")) {
                    addBanners(map, 15 - entry.getIntKey(), (String) entry.getValue());
                }
            }
        });
        private static final Dynamic<?> AIR;

        private MappingConstants() {
        }

        static {
            FIX.set(2);
            FIX.set(3);
            FIX.set(110);
            FIX.set(140);
            FIX.set(TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ);
            FIX.set(25);
            FIX.set(86);
            FIX.set(26);
            FIX.set(176);
            FIX.set(177);
            FIX.set(175);
            FIX.set(64);
            FIX.set(71);
            FIX.set(193);
            FIX.set(194);
            FIX.set(195);
            FIX.set(196);
            FIX.set(197);
            VIRTUAL.set(54);
            VIRTUAL.set(146);
            VIRTUAL.set(25);
            VIRTUAL.set(26);
            VIRTUAL.set(51);
            VIRTUAL.set(53);
            VIRTUAL.set(67);
            VIRTUAL.set(108);
            VIRTUAL.set(109);
            VIRTUAL.set(114);
            VIRTUAL.set(128);
            VIRTUAL.set(134);
            VIRTUAL.set(135);
            VIRTUAL.set(136);
            VIRTUAL.set(156);
            VIRTUAL.set(163);
            VIRTUAL.set(164);
            VIRTUAL.set(180);
            VIRTUAL.set(203);
            VIRTUAL.set(55);
            VIRTUAL.set(85);
            VIRTUAL.set(113);
            VIRTUAL.set(188);
            VIRTUAL.set(189);
            VIRTUAL.set(190);
            VIRTUAL.set(191);
            VIRTUAL.set(192);
            VIRTUAL.set(93);
            VIRTUAL.set(94);
            VIRTUAL.set(101);
            VIRTUAL.set(102);
            VIRTUAL.set(160);
            VIRTUAL.set(106);
            VIRTUAL.set(InputConstants.KEY_F16);
            VIRTUAL.set(183);
            VIRTUAL.set(184);
            VIRTUAL.set(185);
            VIRTUAL.set(186);
            VIRTUAL.set(187);
            VIRTUAL.set(DXConst.D3D12_HEAP_FLAG_ALLOW_ONLY_RT_DS_TEXTURES);
            VIRTUAL.set(139);
            VIRTUAL.set(199);
            AIR = ChunkPalettedStorageFix.legacyBlockState(JigsawBlockEntity.DEFAULT_FINAL_STATE);
        }

        private static void mapSkull(final Map<String, Dynamic<?>> map, final int i, final String name, final String type) {
            map.put(i + "north", ChunkPalettedStorageFix.legacyBlockState("minecraft:" + name + "_wall_" + type, Map.of("facing", "north")));
            map.put(i + "east", ChunkPalettedStorageFix.legacyBlockState("minecraft:" + name + "_wall_" + type, Map.of("facing", "east")));
            map.put(i + "south", ChunkPalettedStorageFix.legacyBlockState("minecraft:" + name + "_wall_" + type, Map.of("facing", "south")));
            map.put(i + "west", ChunkPalettedStorageFix.legacyBlockState("minecraft:" + name + "_wall_" + type, Map.of("facing", "west")));
            for (int rot = 0; rot < 16; rot++) {
                map.put(i + rot, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + name + "_" + type, Map.of("rotation", String.valueOf(rot))));
            }
        }

        private static void mapDoor(final Map<String, Dynamic<?>> map, final String type) {
            String id = "minecraft:" + type;
            map.put("minecraft:" + type + "eastlowerleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastlowerleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastlowerlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastlowerlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastlowerrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastlowerrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastlowerrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastlowerrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastupperleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastupperleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastupperlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastupperlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastupperrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastupperrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "eastupperrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "eastupperrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "east", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northlowerleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northlowerleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northlowerlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northlowerlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northlowerrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northlowerrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northlowerrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northlowerrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northupperleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northupperleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northupperlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northupperlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northupperrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northupperrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "northupperrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "northupperrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "north", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southlowerleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southlowerleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southlowerlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southlowerlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southlowerrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southlowerrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southlowerrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southlowerrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southupperleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southupperleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southupperlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southupperlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southupperrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southupperrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "southupperrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "southupperrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "south", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westlowerleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westlowerleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westlowerlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westlowerlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westlowerrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westlowerrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westlowerrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westlowerrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "lower", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westupperleftfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westupperleftfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westupperlefttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westupperlefttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "left", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westupperrightfalsefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westupperrightfalsetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_FALSE, "powered", SnbtOperations.BUILTIN_TRUE)));
            map.put("minecraft:" + type + "westupperrighttruefalse", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_FALSE)));
            map.put("minecraft:" + type + "westupperrighttruetrue", ChunkPalettedStorageFix.legacyBlockState(id, Map.of("facing", "west", "half", "upper", "hinge", "right", "open", SnbtOperations.BUILTIN_TRUE, "powered", SnbtOperations.BUILTIN_TRUE)));
        }

        private static void addBeds(final Map<String, Dynamic<?>> map, final int colorId, final String color) {
            map.put("southfalsefoot" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "south", "occupied", SnbtOperations.BUILTIN_FALSE, "part", "foot")));
            map.put("westfalsefoot" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "west", "occupied", SnbtOperations.BUILTIN_FALSE, "part", "foot")));
            map.put("northfalsefoot" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "north", "occupied", SnbtOperations.BUILTIN_FALSE, "part", "foot")));
            map.put("eastfalsefoot" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "east", "occupied", SnbtOperations.BUILTIN_FALSE, "part", "foot")));
            map.put("southfalsehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "south", "occupied", SnbtOperations.BUILTIN_FALSE, "part", PartNames.HEAD)));
            map.put("westfalsehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "west", "occupied", SnbtOperations.BUILTIN_FALSE, "part", PartNames.HEAD)));
            map.put("northfalsehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "north", "occupied", SnbtOperations.BUILTIN_FALSE, "part", PartNames.HEAD)));
            map.put("eastfalsehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "east", "occupied", SnbtOperations.BUILTIN_FALSE, "part", PartNames.HEAD)));
            map.put("southtruehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "south", "occupied", SnbtOperations.BUILTIN_TRUE, "part", PartNames.HEAD)));
            map.put("westtruehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "west", "occupied", SnbtOperations.BUILTIN_TRUE, "part", PartNames.HEAD)));
            map.put("northtruehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "north", "occupied", SnbtOperations.BUILTIN_TRUE, "part", PartNames.HEAD)));
            map.put("easttruehead" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_bed", Map.of("facing", "east", "occupied", SnbtOperations.BUILTIN_TRUE, "part", PartNames.HEAD)));
        }

        private static void addBanners(final Map<String, Dynamic<?>> map, final int colorId, final String color) {
            for (int i = 0; i < 16; i++) {
                map.put(i + "_" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_banner", Map.of("rotation", String.valueOf(i))));
            }
            map.put("north_" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_wall_banner", Map.of("facing", "north")));
            map.put("south_" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_wall_banner", Map.of("facing", "south")));
            map.put("west_" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_wall_banner", Map.of("facing", "west")));
            map.put("east_" + colorId, ChunkPalettedStorageFix.legacyBlockState("minecraft:" + color + "_wall_banner", Map.of("facing", "east")));
        }
    }

    public static String getName(final Dynamic<?> state) {
        return state.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE);
    }

    public static String getProperty(final Dynamic<?> state, final String property) {
        return state.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG).get(property).asString(LocalTime.ROOT_LOCALE);
    }

    private Dynamic<?> fix(final Dynamic<?> input) {
        Optional<? extends Dynamic<?>> level = input.get("Level").result();
        if (level.isPresent() && ((Dynamic) level.get()).get("Sections").asStreamOpt().result().isPresent()) {
            return input.set("Level", new UpgradeChunk((Dynamic) level.get()).write());
        }
        return input;
    }

    public TypeRewriteRule makeRule() {
        Type<?> oldType = getInputSchema().getType(References.CHUNK);
        Type<?> newType = getOutputSchema().getType(References.CHUNK);
        return writeFixAndRead("ChunkPalettedStorageFix", oldType, newType, this::fix);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$Palette.class */
    public static final class Palette {
        private static final int NOT_FOUND = -1;
        private final List<Dynamic<?>> byId = new ArrayList();
        private final Reference2IntMap<Dynamic<?>> ids = new Reference2IntOpenHashMap(32);

        public Palette() {
            this.ids.defaultReturnValue(-1);
        }

        public int idFor(final Dynamic<?> state) {
            int id = this.ids.getInt(state);
            if (id == -1) {
                id = this.byId.size();
                this.byId.add(state);
                this.ids.put(state, id);
            }
            return id;
        }

        public Dynamic<?> byId(final int id) {
            if (id < 0 || id >= this.byId.size()) {
                return null;
            }
            return this.byId.get(id);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$Section.class */
    public static class Section {
        private final Dynamic<?> section;
        private final boolean hasData;
        public final int y;
        private final Palette palette = new Palette();
        private final Int2ObjectMap<IntList> toFix = new Int2ObjectLinkedOpenHashMap();
        private final IntList update = new IntArrayList();
        private final Set<Dynamic<?>> seen = Sets.newIdentityHashSet();
        private final int[] buffer = new int[4096];
        private final List<Dynamic<?>> listTag = new ArrayList();

        public Section(final Dynamic<?> section) {
            this.section = section;
            this.y = section.get("Y").asInt(0);
            this.hasData = section.get("Blocks").result().isPresent();
        }

        public Dynamic<?> getBlock(final int pos) {
            if (pos < 0 || pos > 4095) {
                return MappingConstants.AIR;
            }
            Dynamic<?> tag = this.palette.byId(this.buffer[pos]);
            return tag == null ? MappingConstants.AIR : tag;
        }

        public void setBlock(final int idx, final Dynamic<?> blockState) {
            if (this.seen.add(blockState)) {
                this.listTag.add("%%FILTER_ME%%".equals(ChunkPalettedStorageFix.getName(blockState)) ? MappingConstants.AIR : blockState);
            }
            this.buffer[idx] = this.palette.idFor(blockState);
        }

        public int upgrade(int sides) {
            if (!this.hasData) {
                return sides;
            }
            ByteBuffer blocks = (ByteBuffer) this.section.get("Blocks").asByteBufferOpt().result().get();
            DataLayer data = (DataLayer) this.section.get(LevelStorageSource.TAG_DATA).asByteBufferOpt().map(buffer -> {
                return new DataLayer(DataFixUtils.toArray(buffer));
            }).result().orElseGet(DataLayer::new);
            DataLayer addBlocks = (DataLayer) this.section.get("Add").asByteBufferOpt().map(buffer2 -> {
                return new DataLayer(DataFixUtils.toArray(buffer2));
            }).result().orElseGet(DataLayer::new);
            this.seen.add(MappingConstants.AIR);
            this.palette.idFor(MappingConstants.AIR);
            this.listTag.add(MappingConstants.AIR);
            for (int idx = 0; idx < 4096; idx++) {
                int xx = idx & 15;
                int yy = (idx >> 8) & 15;
                int zz = (idx >> 4) & 15;
                int id = (addBlocks.get(xx, yy, zz) << 12) | ((blocks.get(idx) & 255) << 4) | data.get(xx, yy, zz);
                if (MappingConstants.FIX.get(id >> 4)) {
                    addFix(id >> 4, idx);
                }
                if (MappingConstants.VIRTUAL.get(id >> 4)) {
                    int s = ChunkPalettedStorageFix.getSideMask(xx == 0, xx == 15, zz == 0, zz == 15);
                    if (s == 0) {
                        this.update.add(idx);
                    } else {
                        sides |= s;
                    }
                }
                setBlock(idx, BlockStateData.getTag(id));
            }
            return sides;
        }

        private void addFix(final int id, final int position) {
            IntList list = (IntList) this.toFix.get(id);
            if (list == null) {
                list = new IntArrayList();
                this.toFix.put(id, list);
            }
            list.add(position);
        }

        public Dynamic<?> write() {
            Dynamic<?> section = this.section;
            if (!this.hasData) {
                return section;
            }
            Dynamic<?> section2 = section.set("Palette", section.createList(this.listTag.stream()));
            int size = Math.max(4, DataFixUtils.ceillog2(this.seen.size()));
            PackedBitStorage storage = new PackedBitStorage(size, 4096);
            for (int j = 0; j < this.buffer.length; j++) {
                storage.set(j, this.buffer[j]);
            }
            return section2.set("BlockStates", section2.createLongList(Arrays.stream(storage.getRaw()))).remove("Blocks").remove(LevelStorageSource.TAG_DATA).remove("Add");
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$UpgradeChunk.class */
    private static final class UpgradeChunk {
        private int sides;
        private final Dynamic<?> level;
        private final int x;
        private final int z;
        private final Section[] sections = new Section[16];
        private final Int2ObjectMap<Dynamic<?>> blockEntities = new Int2ObjectLinkedOpenHashMap(16);

        /* JADX WARN: Multi-variable type inference failed */
        public UpgradeChunk(final Dynamic<?> level) {
            Section[] sectionArr;
            String str;
            String str2;
            int color;
            int color2;
            this.level = level;
            this.x = level.get(SerializableChunkData.X_POS_TAG).asInt(0) << 4;
            this.z = level.get(SerializableChunkData.Z_POS_TAG).asInt(0) << 4;
            level.get("TileEntities").asStreamOpt().ifSuccess(s -> {
                s.forEach(entity -> {
                    int x = (entity.get("x").asInt(0) - this.x) & 15;
                    int y = entity.get("y").asInt(0);
                    int z = (entity.get("z").asInt(0) - this.z) & 15;
                    int key = (y << 8) | (z << 4) | x;
                    if (this.blockEntities.put(key, entity) != null) {
                        ChunkPalettedStorageFix.LOGGER.warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", new Object[]{Integer.valueOf(this.x), Integer.valueOf(this.z), Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z)});
                    }
                });
            });
            boolean convertedFromAlphaFormat = level.get("convertedFromAlphaFormat").asBoolean(false);
            level.get("Sections").asStreamOpt().ifSuccess(s2 -> {
                s2.forEach(sec -> {
                    Section section = new Section(sec);
                    this.sides = section.upgrade(this.sides);
                    this.sections[section.y] = section;
                });
            });
            for (Section section : this.sections) {
                if (section != null) {
                    ObjectIterator it = section.toFix.int2ObjectEntrySet().iterator();
                    while (it.hasNext()) {
                        Int2ObjectMap.Entry<IntList> entry = (Int2ObjectMap.Entry) it.next();
                        int dy = section.y << 12;
                        switch (entry.getIntKey()) {
                            case 2:
                                IntListIterator it2 = ((IntList) entry.getValue()).iterator();
                                while (it2.hasNext()) {
                                    int pos = ((Integer) it2.next()).intValue() | dy;
                                    Dynamic<?> state = getBlock(pos);
                                    if ("minecraft:grass_block".equals(ChunkPalettedStorageFix.getName(state))) {
                                        String name = ChunkPalettedStorageFix.getName(getBlock(relative(pos, Direction.UP)));
                                        if ("minecraft:snow".equals(name) || "minecraft:snow_layer".equals(name)) {
                                            setBlock(pos, MappingConstants.SNOWY_GRASS);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                IntListIterator it3 = ((IntList) entry.getValue()).iterator();
                                while (it3.hasNext()) {
                                    int pos2 = ((Integer) it3.next()).intValue() | dy;
                                    Dynamic<?> state2 = getBlock(pos2);
                                    if ("minecraft:podzol".equals(ChunkPalettedStorageFix.getName(state2))) {
                                        String name2 = ChunkPalettedStorageFix.getName(getBlock(relative(pos2, Direction.UP)));
                                        if ("minecraft:snow".equals(name2) || "minecraft:snow_layer".equals(name2)) {
                                            setBlock(pos2, MappingConstants.SNOWY_PODZOL);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                IntListIterator it4 = ((IntList) entry.getValue()).iterator();
                                while (it4.hasNext()) {
                                    int pos3 = ((Integer) it4.next()).intValue() | dy;
                                    Dynamic<?> entity = removeBlockEntity(pos3);
                                    if (entity != null) {
                                        String key = Boolean.toString(entity.get("powered").asBoolean(false)) + ((byte) Math.min(Math.max(entity.get("note").asInt(0), 0), 24));
                                        setBlock(pos3, MappingConstants.NOTE_BLOCK_MAP.getOrDefault(key, MappingConstants.NOTE_BLOCK_MAP.get("false0")));
                                    }
                                }
                                break;
                            case 26:
                                IntListIterator it5 = ((IntList) entry.getValue()).iterator();
                                while (it5.hasNext()) {
                                    int pos4 = ((Integer) it5.next()).intValue() | dy;
                                    Dynamic<?> entity2 = getBlockEntity(pos4);
                                    Dynamic<?> state3 = getBlock(pos4);
                                    if (entity2 != null && (color2 = entity2.get("color").asInt(0)) != 14 && color2 >= 0 && color2 < 16) {
                                        String key2 = ChunkPalettedStorageFix.getProperty(state3, "facing") + ChunkPalettedStorageFix.getProperty(state3, "occupied") + ChunkPalettedStorageFix.getProperty(state3, "part") + color2;
                                        if (MappingConstants.BED_BLOCK_MAP.containsKey(key2)) {
                                            setBlock(pos4, MappingConstants.BED_BLOCK_MAP.get(key2));
                                        }
                                    }
                                }
                                break;
                            case 64:
                            case 71:
                            case 193:
                            case 194:
                            case 195:
                            case 196:
                            case 197:
                                IntListIterator it6 = ((IntList) entry.getValue()).iterator();
                                while (it6.hasNext()) {
                                    int pos5 = ((Integer) it6.next()).intValue() | dy;
                                    Dynamic<?> state4 = getBlock(pos5);
                                    if (ChunkPalettedStorageFix.getName(state4).endsWith("_door")) {
                                        Dynamic<?> lower = getBlock(pos5);
                                        if ("lower".equals(ChunkPalettedStorageFix.getProperty(lower, "half"))) {
                                            int abovePos = relative(pos5, Direction.UP);
                                            Dynamic<?> upper = getBlock(abovePos);
                                            String name3 = ChunkPalettedStorageFix.getName(lower);
                                            if (name3.equals(ChunkPalettedStorageFix.getName(upper))) {
                                                String facing = ChunkPalettedStorageFix.getProperty(lower, "facing");
                                                String open = ChunkPalettedStorageFix.getProperty(lower, "open");
                                                String hinge = convertedFromAlphaFormat ? "left" : ChunkPalettedStorageFix.getProperty(upper, "hinge");
                                                String powered = convertedFromAlphaFormat ? SnbtOperations.BUILTIN_FALSE : ChunkPalettedStorageFix.getProperty(upper, "powered");
                                                setBlock(pos5, MappingConstants.DOOR_MAP.get(name3 + facing + "lower" + hinge + open + powered));
                                                setBlock(abovePos, MappingConstants.DOOR_MAP.get(name3 + facing + "upper" + hinge + open + powered));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                IntListIterator it7 = ((IntList) entry.getValue()).iterator();
                                while (it7.hasNext()) {
                                    int pos6 = ((Integer) it7.next()).intValue() | dy;
                                    Dynamic<?> state5 = getBlock(pos6);
                                    if ("minecraft:carved_pumpkin".equals(ChunkPalettedStorageFix.getName(state5))) {
                                        String name4 = ChunkPalettedStorageFix.getName(getBlock(relative(pos6, Direction.DOWN)));
                                        if ("minecraft:grass_block".equals(name4) || "minecraft:dirt".equals(name4)) {
                                            setBlock(pos6, MappingConstants.PUMPKIN);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                IntListIterator it8 = ((IntList) entry.getValue()).iterator();
                                while (it8.hasNext()) {
                                    int pos7 = ((Integer) it8.next()).intValue() | dy;
                                    Dynamic<?> state6 = getBlock(pos7);
                                    if ("minecraft:mycelium".equals(ChunkPalettedStorageFix.getName(state6))) {
                                        String name5 = ChunkPalettedStorageFix.getName(getBlock(relative(pos7, Direction.UP)));
                                        if ("minecraft:snow".equals(name5) || "minecraft:snow_layer".equals(name5)) {
                                            setBlock(pos7, MappingConstants.SNOWY_MYCELIUM);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                IntListIterator it9 = ((IntList) entry.getValue()).iterator();
                                while (it9.hasNext()) {
                                    int pos8 = ((Integer) it9.next()).intValue() | dy;
                                    Dynamic<?> entity3 = removeBlockEntity(pos8);
                                    if (entity3 != null) {
                                        String key3 = entity3.get("Item").asString(LocalTime.ROOT_LOCALE) + entity3.get(LevelStorageSource.TAG_DATA).asInt(0);
                                        setBlock(pos8, MappingConstants.FLOWER_POT_MAP.getOrDefault(key3, MappingConstants.FLOWER_POT_MAP.get("minecraft:air0")));
                                    }
                                }
                                break;
                            case TamableAnimal.TELEPORT_WHEN_DISTANCE_IS_SQ /* 144 */:
                                IntListIterator it10 = ((IntList) entry.getValue()).iterator();
                                while (it10.hasNext()) {
                                    int pos9 = ((Integer) it10.next()).intValue() | dy;
                                    Dynamic<?> entity4 = getBlockEntity(pos9);
                                    if (entity4 != null) {
                                        String type = String.valueOf(entity4.get("SkullType").asInt(0));
                                        String facing2 = ChunkPalettedStorageFix.getProperty(getBlock(pos9), "facing");
                                        if ("up".equals(facing2) || "down".equals(facing2)) {
                                            str = type;
                                            str2 = entity4.get("Rot").asInt(0);
                                        } else {
                                            str = type;
                                            str2 = facing2;
                                        }
                                        String key4 = str + str2;
                                        setBlock(pos9, MappingConstants.SKULL_MAP.getOrDefault(key4, MappingConstants.SKULL_MAP.get("0north")));
                                    }
                                }
                                break;
                            case 175:
                                IntListIterator it11 = ((IntList) entry.getValue()).iterator();
                                while (it11.hasNext()) {
                                    int pos10 = ((Integer) it11.next()).intValue() | dy;
                                    Dynamic<?> block = getBlock(pos10);
                                    if ("upper".equals(ChunkPalettedStorageFix.getProperty(block, "half"))) {
                                        Dynamic<?> below = getBlock(relative(pos10, Direction.DOWN));
                                        String variant = ChunkPalettedStorageFix.getName(below);
                                        boolean z = true;
                                        switch (variant.hashCode()) {
                                            case -1140744476:
                                                if (variant.equals("minecraft:lilac")) {
                                                    z = true;
                                                    break;
                                                }
                                                break;
                                            case -1137166248:
                                                if (variant.equals("minecraft:peony")) {
                                                    z = true;
                                                    break;
                                                }
                                                break;
                                            case -759211604:
                                                if (variant.equals("minecraft:large_fern")) {
                                                    z = true;
                                                    break;
                                                }
                                                break;
                                            case -234588646:
                                                if (variant.equals("minecraft:sunflower")) {
                                                    z = false;
                                                    break;
                                                }
                                                break;
                                            case -192534197:
                                                if (variant.equals("minecraft:rose_bush")) {
                                                    z = true;
                                                    break;
                                                }
                                                break;
                                            case 75238289:
                                                if (variant.equals("minecraft:tall_grass")) {
                                                    z = true;
                                                    break;
                                                }
                                                break;
                                        }
                                        switch (z) {
                                            case false:
                                                setBlock(pos10, MappingConstants.UPPER_SUNFLOWER);
                                                break;
                                            case true:
                                                setBlock(pos10, MappingConstants.UPPER_LILAC);
                                                break;
                                            case true:
                                                setBlock(pos10, MappingConstants.UPPER_TALL_GRASS);
                                                break;
                                            case true:
                                                setBlock(pos10, MappingConstants.UPPER_LARGE_FERN);
                                                break;
                                            case true:
                                                setBlock(pos10, MappingConstants.UPPER_ROSE_BUSH);
                                                break;
                                            case true:
                                                setBlock(pos10, MappingConstants.UPPER_PEONY);
                                                break;
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                IntListIterator it12 = ((IntList) entry.getValue()).iterator();
                                while (it12.hasNext()) {
                                    int pos11 = ((Integer) it12.next()).intValue() | dy;
                                    Dynamic<?> entity5 = getBlockEntity(pos11);
                                    Dynamic<?> state7 = getBlock(pos11);
                                    if (entity5 != null && (color = entity5.get("Base").asInt(0)) != 15 && color >= 0 && color < 16) {
                                        String key5 = ChunkPalettedStorageFix.getProperty(state7, entry.getIntKey() == 176 ? "rotation" : "facing") + "_" + color;
                                        if (MappingConstants.BANNER_BLOCK_MAP.containsKey(key5)) {
                                            setBlock(pos11, MappingConstants.BANNER_BLOCK_MAP.get(key5));
                                        }
                                    }
                                }
                                break;
                        }
                    }
                }
            }
        }

        private Dynamic<?> getBlockEntity(final int pos) {
            return (Dynamic) this.blockEntities.get(pos);
        }

        private Dynamic<?> removeBlockEntity(final int pos) {
            return (Dynamic) this.blockEntities.remove(pos);
        }

        public static int relative(final int pos, final Direction direction) {
            switch (direction.getAxis().ordinal()) {
                case 0:
                    int x = (pos & 15) + direction.getAxisDirection().getStep();
                    if (x < 0 || x > 15) {
                        return -1;
                    }
                    return (pos & (-16)) | x;
                case 1:
                    int y = (pos >> 8) + direction.getAxisDirection().getStep();
                    if (y < 0 || y > 255) {
                        return -1;
                    }
                    return (pos & 255) | (y << 8);
                case 2:
                    int z = ((pos >> 4) & 15) + direction.getAxisDirection().getStep();
                    if (z < 0 || z > 15) {
                        return -1;
                    }
                    return (pos & (-241)) | (z << 4);
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        private void setBlock(final int pos, final Dynamic<?> block) {
            Section section;
            if (pos < 0 || pos > 65535 || (section = getSection(pos)) == null) {
                return;
            }
            section.setBlock(pos & 4095, block);
        }

        private Section getSection(final int pos) {
            int sectionY = pos >> 12;
            if (sectionY < this.sections.length) {
                return this.sections[sectionY];
            }
            return null;
        }

        public Dynamic<?> getBlock(final int pos) {
            if (pos < 0 || pos > 65535) {
                return MappingConstants.AIR;
            }
            Section section = getSection(pos);
            if (section == null) {
                return MappingConstants.AIR;
            }
            return section.getBlock(pos & 4095);
        }

        public Dynamic<?> write() {
            Dynamic<?> level;
            Section[] sectionArr;
            Dynamic<?> level2 = this.level;
            if (this.blockEntities.isEmpty()) {
                level = level2.remove("TileEntities");
            } else {
                level = level2.set("TileEntities", level2.createList(this.blockEntities.values().stream()));
            }
            Dynamic<?> indices = level.emptyMap();
            List<Dynamic<?>> sections = new ArrayList<>();
            for (Section section : this.sections) {
                if (section != null) {
                    sections.add(section.write());
                    indices = indices.set(String.valueOf(section.y), indices.createIntList(Arrays.stream(section.update.toIntArray())));
                }
            }
            Dynamic<?> tag = level.emptyMap();
            Dynamic<?> tag2 = tag.set("Sides", tag.createByte((byte) this.sides)).set("Indices", indices);
            return level.set("UpgradeData", tag2).set("Sections", tag2.createList(sections.stream()));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$DataLayer.class */
    public static class DataLayer {
        private static final int SIZE = 2048;
        private static final int NIBBLE_SIZE = 4;
        private final byte[] data;

        public DataLayer() {
            this.data = new byte[2048];
        }

        public DataLayer(final byte[] data) {
            this.data = data;
            if (data.length != 2048) {
                throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + data.length);
            }
        }

        public int get(final int x, final int y, final int z) {
            int position = getPosition((y << 8) | (z << 4) | x);
            if (isFirst((y << 8) | (z << 4) | x)) {
                return this.data[position] & 15;
            }
            return (this.data[position] >> 4) & 15;
        }

        private boolean isFirst(final int position) {
            return (position & 1) == 0;
        }

        private int getPosition(final int position) {
            return position >> 1;
        }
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

    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$Direction.class */
    public enum Direction {
        DOWN(AxisDirection.NEGATIVE, Axis.Y),
        UP(AxisDirection.POSITIVE, Axis.Y),
        NORTH(AxisDirection.NEGATIVE, Axis.Z),
        SOUTH(AxisDirection.POSITIVE, Axis.Z),
        WEST(AxisDirection.NEGATIVE, Axis.X),
        EAST(AxisDirection.POSITIVE, Axis.X);
        
        private final Axis axis;
        private final AxisDirection axisDirection;

        /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$Direction$Axis.class */
        public enum Axis {
            X,
            Y,
            Z
        }

        Direction(final AxisDirection axisDirection, final Axis axis) {
            this.axis = axis;
            this.axisDirection = axisDirection;
        }

        public AxisDirection getAxisDirection() {
            return this.axisDirection;
        }

        public Axis getAxis() {
            return this.axis;
        }

        /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix$Direction$AxisDirection.class */
        public enum AxisDirection {
            POSITIVE(1),
            NEGATIVE(-1);
            
            private final int step;

            AxisDirection(final int step) {
                this.step = step;
            }

            public int getStep() {
                return this.step;
            }
        }
    }
}
