package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.Hook;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/datafix/schemas/V99.class */
public class V99 extends Schema {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, String> ITEM_TO_BLOCKENTITY = (Map) DataFixUtils.make(new HashMap(), map -> {
        map.put("minecraft:furnace", "Furnace");
        map.put("minecraft:lit_furnace", "Furnace");
        map.put("minecraft:chest", "Chest");
        map.put("minecraft:trapped_chest", "Chest");
        map.put("minecraft:ender_chest", "EnderChest");
        map.put("minecraft:jukebox", "RecordPlayer");
        map.put("minecraft:dispenser", "Trap");
        map.put("minecraft:dropper", "Dropper");
        map.put("minecraft:sign", "Sign");
        map.put("minecraft:mob_spawner", "MobSpawner");
        map.put("minecraft:noteblock", "Music");
        map.put("minecraft:brewing_stand", "Cauldron");
        map.put("minecraft:enhanting_table", "EnchantTable");
        map.put("minecraft:command_block", "CommandBlock");
        map.put("minecraft:beacon", "Beacon");
        map.put("minecraft:skull", "Skull");
        map.put("minecraft:daylight_detector", "DLDetector");
        map.put("minecraft:hopper", "Hopper");
        map.put("minecraft:banner", "Banner");
        map.put("minecraft:flower_pot", "FlowerPot");
        map.put("minecraft:repeating_command_block", "CommandBlock");
        map.put("minecraft:chain_command_block", "CommandBlock");
        map.put("minecraft:standing_sign", "Sign");
        map.put("minecraft:wall_sign", "Sign");
        map.put("minecraft:piston_head", "Piston");
        map.put("minecraft:daylight_detector_inverted", "DLDetector");
        map.put("minecraft:unpowered_comparator", "Comparator");
        map.put("minecraft:powered_comparator", "Comparator");
        map.put("minecraft:wall_banner", "Banner");
        map.put("minecraft:standing_banner", "Banner");
        map.put("minecraft:structure_block", "Structure");
        map.put("minecraft:end_portal", "Airportal");
        map.put("minecraft:end_gateway", "EndGateway");
        map.put("minecraft:shield", "Banner");
    });
    public static final Map<String, String> ITEM_TO_ENTITY = Map.of("minecraft:armor_stand", "ArmorStand", "minecraft:painting", "Painting");
    protected static final Hook.HookFunction ADD_NAMES = new Hook.HookFunction() { // from class: net.minecraft.util.datafix.schemas.V99.1
        public <T> T apply(final DynamicOps<T> ops, final T value) {
            return (T) V99.addNames(new Dynamic(ops, value), V99.ITEM_TO_BLOCKENTITY, V99.ITEM_TO_ENTITY);
        }
    };

    public V99(final int versionKey, final Schema parent) {
        super(versionKey, parent);
    }

    protected static void registerThrowableProjectile(final Schema schema, final Map<String, Supplier<TypeTemplate>> map, final String name) {
        schema.register(map, name, () -> {
            return DSL.optionalFields("inTile", References.BLOCK_NAME.in(schema));
        });
    }

    protected static void registerMinecart(final Schema schema, final Map<String, Supplier<TypeTemplate>> map, final String name) {
        schema.register(map, name, () -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema));
        });
    }

    protected static void registerInventory(final Schema schema, final Map<String, Supplier<TypeTemplate>> map, final String name) {
        schema.register(map, name, () -> {
            return DSL.optionalFields(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)));
        });
    }

    public Map<String, Supplier<TypeTemplate>> registerEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = new HashMap<>();
        schema.register(map, "Item", name -> {
            return DSL.optionalFields("Item", References.ITEM_STACK.in(schema));
        });
        schema.registerSimple(map, "XPOrb");
        registerThrowableProjectile(schema, map, "ThrownEgg");
        schema.registerSimple(map, "LeashKnot");
        schema.registerSimple(map, "Painting");
        schema.register(map, "Arrow", name2 -> {
            return DSL.optionalFields("inTile", References.BLOCK_NAME.in(schema));
        });
        schema.register(map, "TippedArrow", name3 -> {
            return DSL.optionalFields("inTile", References.BLOCK_NAME.in(schema));
        });
        schema.register(map, "SpectralArrow", name4 -> {
            return DSL.optionalFields("inTile", References.BLOCK_NAME.in(schema));
        });
        registerThrowableProjectile(schema, map, "Snowball");
        registerThrowableProjectile(schema, map, "Fireball");
        registerThrowableProjectile(schema, map, "SmallFireball");
        registerThrowableProjectile(schema, map, "ThrownEnderpearl");
        schema.registerSimple(map, "EyeOfEnderSignal");
        schema.register(map, "ThrownPotion", name5 -> {
            return DSL.optionalFields("inTile", References.BLOCK_NAME.in(schema), "Potion", References.ITEM_STACK.in(schema));
        });
        registerThrowableProjectile(schema, map, "ThrownExpBottle");
        schema.register(map, "ItemFrame", name6 -> {
            return DSL.optionalFields("Item", References.ITEM_STACK.in(schema));
        });
        registerThrowableProjectile(schema, map, "WitherSkull");
        schema.registerSimple(map, "PrimedTnt");
        schema.register(map, "FallingSand", name7 -> {
            return DSL.optionalFields("Block", References.BLOCK_NAME.in(schema), "TileEntityData", References.BLOCK_ENTITY.in(schema));
        });
        schema.register(map, "FireworksRocketEntity", name8 -> {
            return DSL.optionalFields("FireworksItem", References.ITEM_STACK.in(schema));
        });
        schema.registerSimple(map, "Boat");
        schema.register(map, "Minecart", () -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema), ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)));
        });
        registerMinecart(schema, map, "MinecartRideable");
        schema.register(map, "MinecartChest", name9 -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema), ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)));
        });
        registerMinecart(schema, map, "MinecartFurnace");
        registerMinecart(schema, map, "MinecartTNT");
        schema.register(map, "MinecartSpawner", () -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema), References.UNTAGGED_SPAWNER.in(schema));
        });
        schema.register(map, "MinecartHopper", name10 -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema), ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)));
        });
        schema.register(map, "MinecartCommandBlock", () -> {
            return DSL.optionalFields("DisplayTile", References.BLOCK_NAME.in(schema), "LastOutput", References.TEXT_COMPONENT.in(schema));
        });
        schema.registerSimple(map, "ArmorStand");
        schema.registerSimple(map, "Creeper");
        schema.registerSimple(map, "Skeleton");
        schema.registerSimple(map, "Spider");
        schema.registerSimple(map, "Giant");
        schema.registerSimple(map, "Zombie");
        schema.registerSimple(map, "Slime");
        schema.registerSimple(map, "Ghast");
        schema.registerSimple(map, "PigZombie");
        schema.register(map, "Enderman", name11 -> {
            return DSL.optionalFields("carried", References.BLOCK_NAME.in(schema));
        });
        schema.registerSimple(map, "CaveSpider");
        schema.registerSimple(map, "Silverfish");
        schema.registerSimple(map, "Blaze");
        schema.registerSimple(map, "LavaSlime");
        schema.registerSimple(map, "EnderDragon");
        schema.registerSimple(map, "WitherBoss");
        schema.registerSimple(map, "Bat");
        schema.registerSimple(map, "Witch");
        schema.registerSimple(map, "Endermite");
        schema.registerSimple(map, "Guardian");
        schema.registerSimple(map, "Pig");
        schema.registerSimple(map, "Sheep");
        schema.registerSimple(map, "Cow");
        schema.registerSimple(map, "Chicken");
        schema.registerSimple(map, "Squid");
        schema.registerSimple(map, "Wolf");
        schema.registerSimple(map, "MushroomCow");
        schema.registerSimple(map, "SnowMan");
        schema.registerSimple(map, "Ozelot");
        schema.registerSimple(map, "VillagerGolem");
        schema.register(map, "EntityHorse", name12 -> {
            return DSL.optionalFields(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema)), "ArmorItem", References.ITEM_STACK.in(schema), "SaddleItem", References.ITEM_STACK.in(schema));
        });
        schema.registerSimple(map, "Rabbit");
        schema.register(map, "Villager", name13 -> {
            return DSL.optionalFields(InventoryCarrier.TAG_INVENTORY, DSL.list(References.ITEM_STACK.in(schema)), "Offers", DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(schema))));
        });
        schema.registerSimple(map, "EnderCrystal");
        schema.register(map, "AreaEffectCloud", name14 -> {
            return DSL.optionalFields("Particle", References.PARTICLE.in(schema));
        });
        schema.registerSimple(map, "ShulkerBullet");
        schema.registerSimple(map, "DragonFireball");
        schema.registerSimple(map, "Shulker");
        return map;
    }

    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(final Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = new HashMap<>();
        registerInventory(schema, map, "Furnace");
        registerInventory(schema, map, "Chest");
        schema.registerSimple(map, "EnderChest");
        schema.register(map, "RecordPlayer", name -> {
            return DSL.optionalFields(JukeboxBlockEntity.SONG_ITEM_TAG_ID, References.ITEM_STACK.in(schema));
        });
        registerInventory(schema, map, "Trap");
        registerInventory(schema, map, "Dropper");
        schema.register(map, "Sign", () -> {
            return sign(schema);
        });
        schema.register(map, "MobSpawner", name2 -> {
            return References.UNTAGGED_SPAWNER.in(schema);
        });
        schema.registerSimple(map, "Music");
        schema.registerSimple(map, "Piston");
        registerInventory(schema, map, "Cauldron");
        schema.registerSimple(map, "EnchantTable");
        schema.registerSimple(map, "Airportal");
        schema.register(map, "Control", () -> {
            return DSL.optionalFields("LastOutput", References.TEXT_COMPONENT.in(schema));
        });
        schema.registerSimple(map, "Beacon");
        schema.register(map, "Skull", () -> {
            return DSL.optionalFields("custom_name", References.TEXT_COMPONENT.in(schema));
        });
        schema.registerSimple(map, "DLDetector");
        registerInventory(schema, map, "Hopper");
        schema.registerSimple(map, "Comparator");
        schema.register(map, "FlowerPot", name3 -> {
            return DSL.optionalFields("Item", DSL.or(DSL.constType(DSL.intType()), References.ITEM_NAME.in(schema)));
        });
        schema.register(map, "Banner", () -> {
            return DSL.optionalFields(Entity.TAG_CUSTOM_NAME, References.TEXT_COMPONENT.in(schema));
        });
        schema.registerSimple(map, "Structure");
        schema.registerSimple(map, "EndGateway");
        return map;
    }

    public static TypeTemplate sign(final Schema schema) {
        return DSL.optionalFields(new Pair[]{Pair.of("Text1", References.TEXT_COMPONENT.in(schema)), Pair.of("Text2", References.TEXT_COMPONENT.in(schema)), Pair.of("Text3", References.TEXT_COMPONENT.in(schema)), Pair.of("Text4", References.TEXT_COMPONENT.in(schema)), Pair.of("FilteredText1", References.TEXT_COMPONENT.in(schema)), Pair.of("FilteredText2", References.TEXT_COMPONENT.in(schema)), Pair.of("FilteredText3", References.TEXT_COMPONENT.in(schema)), Pair.of("FilteredText4", References.TEXT_COMPONENT.in(schema))});
    }

    public void registerTypes(final Schema schema, final Map<String, Supplier<TypeTemplate>> entityTypes, final Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        schema.registerType(false, References.LEVEL, () -> {
            return DSL.optionalFields("CustomBossEvents", DSL.compoundList(DSL.optionalFields(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, References.TEXT_COMPONENT.in(schema))), References.LIGHTWEIGHT_LEVEL.in(schema));
        });
        schema.registerType(false, References.LIGHTWEIGHT_LEVEL, DSL::remainder);
        schema.registerType(false, References.PLAYER, () -> {
            return DSL.optionalFields(InventoryCarrier.TAG_INVENTORY, DSL.list(References.ITEM_STACK.in(schema)), "EnderItems", DSL.list(References.ITEM_STACK.in(schema)));
        });
        schema.registerType(false, References.CHUNK, () -> {
            return DSL.fields("Level", DSL.optionalFields("Entities", DSL.list(References.ENTITY_TREE.in(schema)), "TileEntities", DSL.list(DSL.or(References.BLOCK_ENTITY.in(schema), DSL.remainder())), "TileTicks", DSL.list(DSL.fields("i", References.BLOCK_NAME.in(schema)))));
        });
        schema.registerType(true, References.BLOCK_ENTITY, () -> {
            return DSL.optionalFields(ItemInstance.FIELD_COMPONENTS, References.DATA_COMPONENTS.in(schema), DSL.taggedChoiceLazy("id", DSL.string(), blockEntityTypes));
        });
        schema.registerType(true, References.ENTITY_TREE, () -> {
            return DSL.optionalFields("Riding", References.ENTITY_TREE.in(schema), References.ENTITY.in(schema));
        });
        schema.registerType(false, References.ENTITY_NAME, () -> {
            return DSL.constType(NamespacedSchema.namespacedString());
        });
        schema.registerType(true, References.ENTITY, () -> {
            return DSL.and(References.ENTITY_EQUIPMENT.in(schema), DSL.optionalFields(Entity.TAG_CUSTOM_NAME, DSL.constType(DSL.string()), DSL.taggedChoiceLazy("id", DSL.string(), entityTypes)));
        });
        schema.registerType(true, References.ITEM_STACK, () -> {
            return DSL.hook(DSL.optionalFields("id", DSL.or(DSL.constType(DSL.intType()), References.ITEM_NAME.in(schema)), "tag", itemStackTag(schema)), ADD_NAMES, Hook.HookFunction.IDENTITY);
        });
        schema.registerType(false, References.OPTIONS, DSL::remainder);
        schema.registerType(false, References.BLOCK_NAME, () -> {
            return DSL.or(DSL.constType(DSL.intType()), DSL.constType(NamespacedSchema.namespacedString()));
        });
        schema.registerType(false, References.ITEM_NAME, () -> {
            return DSL.constType(NamespacedSchema.namespacedString());
        });
        schema.registerType(false, References.STATS, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_COMMAND_STORAGE, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_CUSTOM_BOSS_EVENTS, () -> {
            return DSL.optionalFields("data", DSL.compoundList(DSL.optionalFields(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, References.TEXT_COMPONENT.in(schema))));
        });
        schema.registerType(false, References.SAVED_DATA_ENDER_DRAGON_FIGHT, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_GAME_RULES, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_TICKETS, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_MAP_DATA, () -> {
            return DSL.optionalFields("data", DSL.optionalFields("banners", DSL.list(DSL.optionalFields(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, References.TEXT_COMPONENT.in(schema)))));
        });
        schema.registerType(false, References.SAVED_DATA_MAP_INDEX, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_RAIDS, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_RANDOM_SEQUENCES, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_SCHEDULED_EVENTS, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_SCOREBOARD, () -> {
            return DSL.optionalFields("data", DSL.optionalFields("Objectives", DSL.list(References.OBJECTIVE.in(schema)), "Teams", DSL.list(References.TEAM.in(schema)), "PlayerScores", DSL.list(DSL.optionalFields("display", References.TEXT_COMPONENT.in(schema)))));
        });
        schema.registerType(false, References.SAVED_DATA_STOPWATCHES, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_STRUCTURE_FEATURE_INDICES, () -> {
            return DSL.optionalFields("data", DSL.optionalFields("Features", DSL.compoundList(References.STRUCTURE_FEATURE.in(schema))));
        });
        schema.registerType(false, References.SAVED_DATA_WANDERING_TRADER, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_WEATHER, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_WORLD_BORDER, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_WORLD_CLOCKS, DSL::remainder);
        schema.registerType(false, References.SAVED_DATA_WORLD_GEN_SETTINGS, () -> {
            return DSL.fields("data", References.WORLD_GEN_SETTINGS.in(schema));
        });
        schema.registerType(false, References.DEBUG_PROFILE, DSL::remainder);
        schema.registerType(false, References.STRUCTURE_FEATURE, DSL::remainder);
        schema.registerType(false, References.OBJECTIVE, DSL::remainder);
        schema.registerType(false, References.TEAM, () -> {
            return DSL.optionalFields("MemberNamePrefix", References.TEXT_COMPONENT.in(schema), "MemberNameSuffix", References.TEXT_COMPONENT.in(schema), "DisplayName", References.TEXT_COMPONENT.in(schema));
        });
        schema.registerType(true, References.UNTAGGED_SPAWNER, DSL::remainder);
        schema.registerType(false, References.POI_CHUNK, DSL::remainder);
        schema.registerType(false, References.WORLD_GEN_SETTINGS, DSL::remainder);
        schema.registerType(false, References.ENTITY_CHUNK, () -> {
            return DSL.optionalFields("Entities", DSL.list(References.ENTITY_TREE.in(schema)));
        });
        schema.registerType(true, References.DATA_COMPONENTS, DSL::remainder);
        schema.registerType(true, References.VILLAGER_TRADE, () -> {
            return DSL.optionalFields("buy", References.ITEM_STACK.in(schema), "buyB", References.ITEM_STACK.in(schema), "sell", References.ITEM_STACK.in(schema));
        });
        schema.registerType(true, References.PARTICLE, () -> {
            return DSL.constType(DSL.string());
        });
        schema.registerType(true, References.TEXT_COMPONENT, () -> {
            return DSL.constType(DSL.string());
        });
        schema.registerType(false, References.STRUCTURE, () -> {
            return DSL.optionalFields(StructureTemplate.ENTITIES_TAG, DSL.list(DSL.optionalFields("nbt", References.ENTITY_TREE.in(schema))), StructureTemplate.BLOCKS_TAG, DSL.list(DSL.optionalFields("nbt", References.BLOCK_ENTITY.in(schema))), StructureTemplate.PALETTE_TAG, DSL.list(References.BLOCK_STATE.in(schema)), StructureTemplate.PALETTE_LIST_TAG, DSL.list(DSL.list(References.BLOCK_STATE.in(schema))));
        });
        schema.registerType(false, References.BLOCK_STATE, DSL::remainder);
        schema.registerType(false, References.FLAT_BLOCK_STATE, DSL::remainder);
        schema.registerType(true, References.ENTITY_EQUIPMENT, () -> {
            return DSL.optional(DSL.field("Equipment", DSL.list(References.ITEM_STACK.in(schema))));
        });
    }

    public static TypeTemplate itemStackTag(final Schema schema) {
        return DSL.optionalFields(new Pair[]{Pair.of("EntityTag", References.ENTITY_TREE.in(schema)), Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(schema)), Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(schema))), Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(schema))), Pair.of(ContainerHelper.TAG_ITEMS, DSL.list(References.ITEM_STACK.in(schema))), Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(schema))), Pair.of("pages", DSL.list(References.TEXT_COMPONENT.in(schema))), Pair.of("filtered_pages", DSL.compoundList(References.TEXT_COMPONENT.in(schema))), Pair.of("display", DSL.optionalFields(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, References.TEXT_COMPONENT.in(schema), "Lore", DSL.list(References.TEXT_COMPONENT.in(schema))))});
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T> T addNames(final Dynamic<T> input, final Map<String, String> itemToBlockEntityMap, final Map<String, String> itemToEntityMap) {
        return (T) input.update("tag", itemStackTag -> {
            return itemStackTag.update("BlockEntityTag", blockEntity -> {
                String itemId = (String) input.get("id").asString().result().map(NamespacedSchema::ensureNamespaced).orElse(JigsawBlockEntity.DEFAULT_FINAL_STATE);
                if (!JigsawBlockEntity.DEFAULT_FINAL_STATE.equals(itemId)) {
                    String expectedId = (String) itemToBlockEntityMap.get(itemId);
                    if (expectedId == null) {
                        LOGGER.warn("Unable to resolve BlockEntity for ItemStack: {}", itemId);
                    } else {
                        return blockEntity.set("id", input.createString(expectedId));
                    }
                }
                return blockEntity;
            }).update("EntityTag", entity -> {
                if (entity.get("id").result().isPresent()) {
                    return entity;
                }
                String itemId = NamespacedSchema.ensureNamespaced(input.get("id").asString(LocalTime.ROOT_LOCALE));
                String expectedId = (String) itemToEntityMap.get(itemId);
                if (expectedId != null) {
                    return entity.set("id", input.createString(expectedId));
                }
                return entity;
            });
        }).getValue();
    }
}
