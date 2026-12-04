package net.minecraft.util.datafix.fixes;

import com.google.common.base.Splitter;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.OptionalDynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ItemStackComponentizationFix.class */
public class ItemStackComponentizationFix extends DataFix {
    private static final int HIDE_ENCHANTMENTS = 1;
    private static final int HIDE_MODIFIERS = 2;
    private static final int HIDE_UNBREAKABLE = 4;
    private static final int HIDE_CAN_DESTROY = 8;
    private static final int HIDE_CAN_PLACE = 16;
    private static final int HIDE_ADDITIONAL = 32;
    private static final int HIDE_DYE = 64;
    private static final int HIDE_UPGRADES = 128;
    private static final Set<String> POTION_HOLDER_IDS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");
    private static final Set<String> BUCKETED_MOB_IDS = Set.of("minecraft:pufferfish_bucket", "minecraft:salmon_bucket", "minecraft:cod_bucket", "minecraft:tropical_fish_bucket", "minecraft:axolotl_bucket", "minecraft:tadpole_bucket");
    private static final List<String> BUCKETED_MOB_TAGS = List.of(Mob.TAG_NO_AI, Entity.TAG_SILENT, Entity.TAG_NO_GRAVITY, Entity.TAG_GLOWING, Entity.TAG_INVULNERABLE, LivingEntity.TAG_HEALTH, "Age", Axolotl.VARIANT_TAG, "HuntingCooldown", "BucketVariantTag");
    private static final Set<String> BOOLEAN_BLOCK_STATE_PROPERTIES = Set.of((Object[]) new String[]{"attached", PartNames.BOTTOM, "conditional", "disarmed", "drag", "enabled", "extended", "eye", "falling", "hanging", "has_bottle_0", "has_bottle_1", "has_bottle_2", "has_record", "has_book", "inverted", "in_wall", "lit", "locked", "occupied", "open", "persistent", "powered", "short", "signal_fire", "snowy", "triggered", "unstable", "waterlogged", "berries", "bloom", "shrieking", "can_summon", "up", "down", "north", "east", "south", "west", "slot_0_occupied", "slot_1_occupied", "slot_2_occupied", "slot_3_occupied", "slot_4_occupied", "slot_5_occupied", "cracked", "crafting"});
    private static final Splitter PROPERTY_SPLITTER = Splitter.on(',');

    public ItemStackComponentizationFix(final Schema outputSchema) {
        super(outputSchema, true);
    }

    private static void fixItemStack(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        int hideFlags = itemStack.removeTag("HideFlags").asInt(0);
        itemStack.moveTagToComponent("Damage", "minecraft:damage", dynamic.createInt(0));
        itemStack.moveTagToComponent("RepairCost", "minecraft:repair_cost", dynamic.createInt(0));
        itemStack.moveTagToComponent("CustomModelData", "minecraft:custom_model_data");
        itemStack.removeTag("BlockStateTag").result().ifPresent(blockStateTag -> {
            itemStack.setComponent("minecraft:block_state", fixBlockStateTag(blockStateTag));
        });
        itemStack.moveTagToComponent("EntityTag", "minecraft:entity_data");
        itemStack.fixSubTag("BlockEntityTag", false, blockEntityTag -> {
            String id = NamespacedSchema.ensureNamespaced(blockEntityTag.get("id").asString(LocalTime.ROOT_LOCALE));
            Dynamic blockEntityTag = fixBlockEntityTag(itemStack, blockEntityTag, id);
            Dynamic<?> withoutId = blockEntityTag.remove("id");
            if (withoutId.equals(blockEntityTag.emptyMap())) {
                return withoutId;
            }
            return blockEntityTag;
        });
        itemStack.moveTagToComponent("BlockEntityTag", "minecraft:block_entity_data");
        if (itemStack.removeTag("Unbreakable").asBoolean(false)) {
            Dynamic<?> component = dynamic.emptyMap();
            if ((hideFlags & 4) != 0) {
                component = component.set("show_in_tooltip", dynamic.createBoolean(false));
            }
            itemStack.setComponent("minecraft:unbreakable", component);
        }
        fixEnchantments(itemStack, dynamic, "Enchantments", "minecraft:enchantments", (hideFlags & 1) != 0);
        if (itemStack.is("minecraft:enchanted_book")) {
            fixEnchantments(itemStack, dynamic, "StoredEnchantments", "minecraft:stored_enchantments", (hideFlags & 32) != 0);
        }
        itemStack.fixSubTag("display", false, display -> {
            return fixDisplay(itemStack, display, hideFlags);
        });
        fixAdventureModeChecks(itemStack, dynamic, hideFlags);
        fixAttributeModifiers(itemStack, dynamic, hideFlags);
        Optional<? extends Dynamic<?>> trim = itemStack.removeTag("Trim").result();
        if (trim.isPresent()) {
            Dynamic<?> fixedTrim = (Dynamic) trim.get();
            if ((hideFlags & 128) != 0) {
                fixedTrim = fixedTrim.set("show_in_tooltip", fixedTrim.createBoolean(false));
            }
            itemStack.setComponent("minecraft:trim", fixedTrim);
        }
        if ((hideFlags & 32) != 0) {
            itemStack.setComponent("minecraft:hide_additional_tooltip", dynamic.emptyMap());
        }
        if (itemStack.is("minecraft:crossbow")) {
            itemStack.removeTag("Charged");
            itemStack.moveTagToComponent("ChargedProjectiles", "minecraft:charged_projectiles", dynamic.createList(Stream.empty()));
        }
        if (itemStack.is("minecraft:bundle")) {
            itemStack.moveTagToComponent(ContainerHelper.TAG_ITEMS, "minecraft:bundle_contents", dynamic.createList(Stream.empty()));
        }
        if (itemStack.is("minecraft:filled_map")) {
            itemStack.moveTagToComponent("map", "minecraft:map_id");
            Map<? extends Dynamic<?>, ? extends Dynamic<?>> decorations = (Map) itemStack.removeTag("Decorations").asStream().map(ItemStackComponentizationFix::fixMapDecoration).collect(Collectors.toMap((v0) -> {
                return v0.getFirst();
            }, (v0) -> {
                return v0.getSecond();
            }, first, second -> {
                return first;
            }));
            if (!decorations.isEmpty()) {
                itemStack.setComponent("minecraft:map_decorations", dynamic.createMap(decorations));
            }
        }
        if (itemStack.is(POTION_HOLDER_IDS)) {
            fixPotionContents(itemStack, dynamic);
        }
        if (itemStack.is("minecraft:writable_book")) {
            fixWritableBook(itemStack, dynamic);
        }
        if (itemStack.is("minecraft:written_book")) {
            fixWrittenBook(itemStack, dynamic);
        }
        if (itemStack.is("minecraft:suspicious_stew")) {
            itemStack.moveTagToComponent("effects", "minecraft:suspicious_stew_effects");
        }
        if (itemStack.is("minecraft:debug_stick")) {
            itemStack.moveTagToComponent("DebugProperty", "minecraft:debug_stick_state");
        }
        if (itemStack.is(BUCKETED_MOB_IDS)) {
            fixBucketedMobData(itemStack, dynamic);
        }
        if (itemStack.is("minecraft:goat_horn")) {
            itemStack.moveTagToComponent("instrument", "minecraft:instrument");
        }
        if (itemStack.is("minecraft:knowledge_book")) {
            itemStack.moveTagToComponent("Recipes", "minecraft:recipes");
        }
        if (itemStack.is("minecraft:compass")) {
            fixLodestoneTracker(itemStack, dynamic);
        }
        if (itemStack.is("minecraft:firework_rocket")) {
            fixFireworkRocket(itemStack);
        }
        if (itemStack.is("minecraft:firework_star")) {
            fixFireworkStar(itemStack);
        }
        if (itemStack.is("minecraft:player_head")) {
            itemStack.removeTag("SkullOwner").result().ifPresent(skullOwner -> {
                itemStack.setComponent("minecraft:profile", fixProfile(skullOwner));
            });
        }
    }

    private static Dynamic<?> fixBlockStateTag(final Dynamic<?> blockStateTag) {
        Optional map = blockStateTag.asMapOpt().result().map(entries -> {
            return (Map) entries.collect(Collectors.toMap((v0) -> {
                return v0.getFirst();
            }, entry -> {
                String key = ((Dynamic) entry.getFirst()).asString(LocalTime.ROOT_LOCALE);
                Dynamic<?> value = (Dynamic) entry.getSecond();
                if (BOOLEAN_BLOCK_STATE_PROPERTIES.contains(key)) {
                    Optional<Boolean> bool = value.asBoolean().result();
                    if (bool.isPresent()) {
                        return value.createString(String.valueOf(bool.get()));
                    }
                }
                Optional<Number> number = value.asNumber().result();
                if (number.isPresent()) {
                    return value.createString(number.get().toString());
                }
                return value;
            }));
        });
        Objects.requireNonNull(blockStateTag);
        return (Dynamic) DataFixUtils.orElse(map.map(this::createMap), blockStateTag);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Dynamic<?> fixDisplay(final ItemStackData itemStack, Dynamic<?> display, final int hideFlags) {
        display.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).result().filter(LegacyComponentDataFixUtils::isStrictlyValidJson).ifPresent(name -> {
            itemStack.setComponent("minecraft:custom_name", name);
        });
        OptionalDynamic<?> lore = display.get("Lore");
        if (lore.result().isPresent()) {
            itemStack.setComponent("minecraft:lore", display.createList(display.get("Lore").asStream().filter(LegacyComponentDataFixUtils::isStrictlyValidJson)));
        }
        Optional<Integer> color = display.get("color").asNumber().result().map((v0) -> {
            return v0.intValue();
        });
        boolean hideDye = (hideFlags & 64) != 0;
        if (color.isPresent() || hideDye) {
            Dynamic<?> dyedColor = display.emptyMap().set("rgb", display.createInt(color.orElse(10511680).intValue()));
            if (hideDye) {
                dyedColor = dyedColor.set("show_in_tooltip", display.createBoolean(false));
            }
            itemStack.setComponent("minecraft:dyed_color", dyedColor);
        }
        Optional<String> locName = display.get("LocName").asString().result();
        if (locName.isPresent()) {
            itemStack.setComponent("minecraft:item_name", LegacyComponentDataFixUtils.createTranslatableComponent(display.getOps(), locName.get()));
        }
        if (itemStack.is("minecraft:filled_map")) {
            itemStack.setComponent("minecraft:map_color", display.get("MapColor"));
            display = display.remove("MapColor");
        }
        return display.remove(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).remove("Lore").remove("color").remove("LocName");
    }

    private static <T> Dynamic<T> fixBlockEntityTag(final ItemStackData itemStack, Dynamic<T> blockEntity, final String id) {
        itemStack.setComponent("minecraft:lock", blockEntity.get("Lock"));
        Dynamic<T> blockEntity2 = blockEntity.remove("Lock");
        Optional<Dynamic<T>> lootTable = blockEntity2.get(RandomizableContainer.LOOT_TABLE_TAG).result();
        if (lootTable.isPresent()) {
            Dynamic<?> dynamic = blockEntity2.emptyMap().set("loot_table", lootTable.get());
            long seed = blockEntity2.get(RandomizableContainer.LOOT_TABLE_SEED_TAG).asLong(0L);
            if (seed != 0) {
                dynamic = dynamic.set("seed", blockEntity2.createLong(seed));
            }
            itemStack.setComponent("minecraft:container_loot", dynamic);
            blockEntity2 = blockEntity2.remove(RandomizableContainer.LOOT_TABLE_TAG).remove(RandomizableContainer.LOOT_TABLE_SEED_TAG);
        }
        boolean z = true;
        switch (id.hashCode()) {
            case -1719356277:
                if (id.equals("minecraft:furnace")) {
                    z = true;
                    break;
                }
                break;
            case -1632816003:
                if (id.equals("minecraft:ender_chest")) {
                    z = true;
                    break;
                }
                break;
            case -1444646363:
                if (id.equals("minecraft:beehive")) {
                    z = true;
                    break;
                }
                break;
            case -1296947815:
                if (id.equals("minecraft:banner")) {
                    z = true;
                    break;
                }
                break;
            case -1296824813:
                if (id.equals("minecraft:barrel")) {
                    z = true;
                    break;
                }
                break;
            case -1203734016:
                if (id.equals("minecraft:decorated_pot")) {
                    z = true;
                    break;
                }
                break;
            case -1149092108:
                if (id.equals("minecraft:chest")) {
                    z = true;
                    break;
                }
                break;
            case -1134211248:
                if (id.equals("minecraft:skull")) {
                    z = false;
                    break;
                }
                break;
            case -1112182111:
                if (id.equals("minecraft:hopper")) {
                    z = true;
                    break;
                }
                break;
            case -1023955868:
                if (id.equals("minecraft:chiseled_bookshelf")) {
                    z = true;
                    break;
                }
                break;
            case -799143088:
                if (id.equals("minecraft:smoker")) {
                    z = true;
                    break;
                }
                break;
            case -314099657:
                if (id.equals("minecraft:trapped_chest")) {
                    z = true;
                    break;
                }
                break;
            case -188707328:
                if (id.equals("minecraft:crafter")) {
                    z = true;
                    break;
                }
                break;
            case 712019713:
                if (id.equals("minecraft:dropper")) {
                    z = true;
                    break;
                }
                break;
            case 889718628:
                if (id.equals("minecraft:campfire")) {
                    z = true;
                    break;
                }
                break;
            case 1220215556:
                if (id.equals("minecraft:blast_furnace")) {
                    z = true;
                    break;
                }
                break;
            case 1374330859:
                if (id.equals("minecraft:shulker_box")) {
                    z = true;
                    break;
                }
                break;
            case 1649065834:
                if (id.equals("minecraft:brewing_stand")) {
                    z = true;
                    break;
                }
                break;
            case 2090881320:
                if (id.equals("minecraft:dispenser")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                itemStack.setComponent("minecraft:note_block_sound", blockEntity2.get("note_block_sound"));
                return blockEntity2.remove("note_block_sound");
            case true:
                itemStack.setComponent("minecraft:pot_decorations", blockEntity2.get(DecoratedPotBlockEntity.TAG_SHERDS));
                Optional<Dynamic<T>> item = blockEntity2.get(DecoratedPotBlockEntity.TAG_ITEM).result();
                if (item.isPresent()) {
                    itemStack.setComponent("minecraft:container", blockEntity2.createList(Stream.of(blockEntity2.emptyMap().set("slot", blockEntity2.createInt(0)).set(DecoratedPotBlockEntity.TAG_ITEM, item.get()))));
                }
                return blockEntity2.remove(DecoratedPotBlockEntity.TAG_SHERDS).remove(DecoratedPotBlockEntity.TAG_ITEM);
            case true:
                itemStack.setComponent("minecraft:banner_patterns", blockEntity2.get("patterns"));
                Optional<Number> base = blockEntity2.get("Base").asNumber().result();
                if (base.isPresent()) {
                    itemStack.setComponent("minecraft:base_color", blockEntity2.createString(ExtraDataFixUtils.dyeColorIdToName(base.get().intValue())));
                }
                return blockEntity2.remove("patterns").remove("Base");
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
            case true:
                List<Dynamic<T>> items = blockEntity2.get(ContainerHelper.TAG_ITEMS).asList(dynamic2 -> {
                    return dynamic2.emptyMap().set("slot", dynamic2.createInt(dynamic2.get("Slot").asByte((byte) 0) & 255)).set(DecoratedPotBlockEntity.TAG_ITEM, dynamic2.remove("Slot"));
                });
                if (!items.isEmpty()) {
                    itemStack.setComponent("minecraft:container", blockEntity2.createList(items.stream()));
                }
                return blockEntity2.remove(ContainerHelper.TAG_ITEMS);
            case true:
                itemStack.setComponent("minecraft:bees", blockEntity2.get("bees"));
                return blockEntity2.remove("bees");
            default:
                return blockEntity2;
        }
    }

    private static void fixEnchantments(final ItemStackData itemStack, final Dynamic<?> dynamic, final String key, final String componentType, final boolean hideInTooltip) {
        OptionalDynamic<?> rawEnchantments = itemStack.removeTag(key);
        List<Pair<String, Integer>> enchantments = rawEnchantments.asList(Function.identity()).stream().flatMap(enchantment -> {
            return parseEnchantment(enchantment).stream();
        }).filter(enchantment2 -> {
            return ((Integer) enchantment2.getSecond()).intValue() > 0;
        }).toList();
        if (!enchantments.isEmpty() || hideInTooltip) {
            Dynamic<?> component = dynamic.emptyMap();
            Dynamic<?> levels = dynamic.emptyMap();
            for (Pair<String, Integer> enchantment3 : enchantments) {
                levels = levels.set((String) enchantment3.getFirst(), dynamic.createInt(((Integer) enchantment3.getSecond()).intValue()));
            }
            Dynamic<?> component2 = component.set("levels", levels);
            if (hideInTooltip) {
                component2 = component2.set("show_in_tooltip", dynamic.createBoolean(false));
            }
            itemStack.setComponent(componentType, component2);
        }
        if (rawEnchantments.result().isPresent() && enchantments.isEmpty()) {
            itemStack.setComponent("minecraft:enchantment_glint_override", dynamic.createBoolean(true));
        }
    }

    private static Optional<Pair<String, Integer>> parseEnchantment(final Dynamic<?> entry) {
        return entry.get("id").asString().apply2stable(id, level -> {
            return Pair.of(id, Integer.valueOf(Math.clamp(level.intValue(), 0, 255)));
        }, entry.get("lvl").asNumber()).result();
    }

    private static void fixAdventureModeChecks(final ItemStackData itemStack, final Dynamic<?> dynamic, final int hideFlags) {
        fixBlockStatePredicates(itemStack, dynamic, "CanDestroy", "minecraft:can_break", (hideFlags & 8) != 0);
        fixBlockStatePredicates(itemStack, dynamic, "CanPlaceOn", "minecraft:can_place_on", (hideFlags & 16) != 0);
    }

    private static void fixBlockStatePredicates(final ItemStackData itemStack, final Dynamic<?> dynamic, final String tag, final String componentId, final boolean hideInTooltip) {
        Optional<? extends Dynamic<?>> oldPredicate = itemStack.removeTag(tag).result();
        if (oldPredicate.isEmpty()) {
            return;
        }
        Dynamic<?> component = dynamic.emptyMap().set("predicates", dynamic.createList(((Dynamic) oldPredicate.get()).asStream().map(value -> {
            return (Dynamic) DataFixUtils.orElse(value.asString().map(string -> {
                return fixBlockStatePredicate(value, string);
            }).result(), value);
        })));
        if (hideInTooltip) {
            component = component.set("show_in_tooltip", dynamic.createBoolean(false));
        }
        itemStack.setComponent(componentId, component);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Dynamic<?> fixBlockStatePredicate(final Dynamic<?> dynamic, final String string) {
        int startProperties = string.indexOf(91);
        int startNbt = string.indexOf(123);
        int blockNameEnd = string.length();
        if (startProperties != -1) {
            blockNameEnd = startProperties;
        }
        if (startNbt != -1) {
            blockNameEnd = Math.min(blockNameEnd, startNbt);
        }
        String blockOrTagName = string.substring(0, blockNameEnd);
        Dynamic<?> predicate = dynamic.emptyMap().set(StructureTemplate.BLOCKS_TAG, dynamic.createString(blockOrTagName.trim()));
        int endProperties = string.indexOf(93);
        if (startProperties != -1 && endProperties != -1) {
            Dynamic<?> properties = dynamic.emptyMap();
            Iterable<String> flatProperties = PROPERTY_SPLITTER.split(string.substring(startProperties + 1, endProperties));
            for (String property : flatProperties) {
                int assignment = property.indexOf(61);
                if (assignment != -1) {
                    String key = property.substring(0, assignment).trim();
                    String value = property.substring(assignment + 1).trim();
                    properties = properties.set(key, dynamic.createString(value));
                }
            }
            predicate = predicate.set(StructureTemplate.BLOCK_TAG_STATE, properties);
        }
        int endNbt = string.indexOf(125);
        if (startNbt != -1 && endNbt != -1) {
            predicate = predicate.set("nbt", dynamic.createString(string.substring(startNbt, endNbt + 1)));
        }
        return predicate;
    }

    private static void fixAttributeModifiers(final ItemStackData itemStack, final Dynamic<?> dynamic, final int hideFlags) {
        OptionalDynamic<?> attributeModifiersField = itemStack.removeTag("AttributeModifiers");
        if (attributeModifiersField.result().isEmpty()) {
            return;
        }
        boolean hideInTooltip = (hideFlags & 2) != 0;
        List<? extends Dynamic<?>> attributeModifiers = attributeModifiersField.asList(ItemStackComponentizationFix::fixAttributeModifier);
        Dynamic<?> component = dynamic.emptyMap().set("modifiers", dynamic.createList(attributeModifiers.stream()));
        if (hideInTooltip) {
            component = component.set("show_in_tooltip", dynamic.createBoolean(false));
        }
        itemStack.setComponent("minecraft:attribute_modifiers", component);
    }

    private static Dynamic<?> fixAttributeModifier(final Dynamic<?> input) {
        Dynamic<?> result = input.emptyMap().set(JigsawBlockEntity.NAME, input.createString(LocalTime.ROOT_LOCALE)).set("amount", input.createDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)).set("operation", input.createString("add_value"));
        return Dynamic.copyAndFixField(input, "Operation", Dynamic.copyField(input, "Amount", Dynamic.copyField(input, NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, Dynamic.copyField(input, Entity.TAG_UUID, Dynamic.copyField(input, "Slot", Dynamic.copyField(input, "AttributeName", result, ChunkRegionIoEvent.Fields.TYPE), "slot"), "uuid"), JigsawBlockEntity.NAME), "amount"), "operation", operation -> {
            String str;
            switch (operation.asInt(0)) {
                case 1:
                    str = "add_multiplied_base";
                    break;
                case 2:
                    str = "add_multiplied_total";
                    break;
                default:
                    str = "add_value";
                    break;
            }
            return operation.createString(str);
        });
    }

    private static Pair<Dynamic<?>, Dynamic<?>> fixMapDecoration(final Dynamic<?> decoration) {
        Dynamic<?> id = (Dynamic) DataFixUtils.orElseGet(decoration.get("id").result(), () -> {
            return decoration.createString(LocalTime.ROOT_LOCALE);
        });
        Dynamic<?> value = decoration.emptyMap().set(ChunkRegionIoEvent.Fields.TYPE, decoration.createString(fixMapDecorationType(decoration.get(ChunkRegionIoEvent.Fields.TYPE).asInt(0)))).set("x", decoration.createDouble(decoration.get("x").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).set("z", decoration.createDouble(decoration.get("z").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))).set("rotation", decoration.createFloat((float) decoration.get("rot").asDouble((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)));
        return Pair.of(id, value);
    }

    private static String fixMapDecorationType(final int id) {
        switch (id) {
            case 1:
                return "frame";
            case 2:
                return "red_marker";
            case 3:
                return "blue_marker";
            case 4:
                return "target_x";
            case 5:
                return "target_point";
            case 6:
                return "player_off_map";
            case 7:
                return "player_off_limits";
            case 8:
                return "mansion";
            case 9:
                return "monument";
            case 10:
                return "banner_white";
            case 11:
                return "banner_orange";
            case 12:
                return "banner_magenta";
            case 13:
                return "banner_light_blue";
            case 14:
                return "banner_yellow";
            case 15:
                return "banner_lime";
            case 16:
                return "banner_pink";
            case 17:
                return "banner_gray";
            case 18:
                return "banner_light_gray";
            case 19:
                return "banner_cyan";
            case 20:
                return "banner_purple";
            case 21:
                return "banner_blue";
            case 22:
                return "banner_brown";
            case 23:
                return "banner_green";
            case 24:
                return "banner_red";
            case 25:
                return "banner_black";
            case 26:
                return "red_x";
            case 27:
                return "village_desert";
            case 28:
                return "village_plains";
            case 29:
                return "village_savanna";
            case 30:
                return "village_snowy";
            case 31:
                return "village_taiga";
            case 32:
                return "jungle_temple";
            case 33:
                return "swamp_hut";
            default:
                return "player";
        }
    }

    private static void fixPotionContents(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        Dynamic<?> component = dynamic.emptyMap();
        Optional<String> potion = itemStack.removeTag("Potion").asString().result().filter(id -> {
            return !id.equals("minecraft:empty");
        });
        if (potion.isPresent()) {
            component = component.set("potion", dynamic.createString(potion.get()));
        }
        Dynamic<?> component2 = itemStack.moveTagInto("custom_potion_effects", itemStack.moveTagInto("CustomPotionColor", component, "custom_color"), "custom_effects");
        if (!component2.equals(dynamic.emptyMap())) {
            itemStack.setComponent("minecraft:potion_contents", component2);
        }
    }

    private static void fixWritableBook(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        Dynamic<?> pages = fixBookPages(itemStack, dynamic);
        if (pages != null) {
            itemStack.setComponent("minecraft:writable_book_content", dynamic.emptyMap().set("pages", pages));
        }
    }

    private static void fixWrittenBook(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        Dynamic<?> pages = fixBookPages(itemStack, dynamic);
        String title = itemStack.removeTag("title").asString(LocalTime.ROOT_LOCALE);
        Optional<String> filteredTitle = itemStack.removeTag("filtered_title").asString().result();
        Dynamic<?> component = itemStack.moveTagInto("generation", itemStack.moveTagInto("resolved", itemStack.moveTagInto(StructureBlockEntity.AUTHOR_TAG, dynamic.emptyMap().set("title", createFilteredText(dynamic, title, filteredTitle)), StructureBlockEntity.AUTHOR_TAG), "resolved"), "generation");
        if (pages != null) {
            component = component.set("pages", pages);
        }
        itemStack.setComponent("minecraft:written_book_content", component);
    }

    private static Dynamic<?> fixBookPages(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        List<String> pages = itemStack.removeTag("pages").asList(page -> {
            return page.asString(LocalTime.ROOT_LOCALE);
        });
        Map<String, String> filteredPages = itemStack.removeTag("filtered_pages").asMap(key -> {
            return key.asString("0");
        }, page2 -> {
            return page2.asString(LocalTime.ROOT_LOCALE);
        });
        if (pages.isEmpty()) {
            return null;
        }
        List<Dynamic<?>> fixedPages = new ArrayList<>(pages.size());
        for (int i = 0; i < pages.size(); i++) {
            String page3 = pages.get(i);
            String filteredPage = filteredPages.get(String.valueOf(i));
            fixedPages.add(createFilteredText(dynamic, page3, Optional.ofNullable(filteredPage)));
        }
        return dynamic.createList(fixedPages.stream());
    }

    private static Dynamic<?> createFilteredText(final Dynamic<?> dynamic, final String text, final Optional<String> filtered) {
        Dynamic<?> fixedPage = dynamic.emptyMap().set("raw", dynamic.createString(text));
        if (filtered.isPresent()) {
            fixedPage = fixedPage.set("filtered", dynamic.createString(filtered.get()));
        }
        return fixedPage;
    }

    private static void fixBucketedMobData(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        Dynamic<?> data = dynamic.emptyMap();
        for (String key : BUCKETED_MOB_TAGS) {
            data = itemStack.moveTagInto(key, data, key);
        }
        if (!data.equals(dynamic.emptyMap())) {
            itemStack.setComponent("minecraft:bucket_entity_data", data);
        }
    }

    private static void fixLodestoneTracker(final ItemStackData itemStack, final Dynamic<?> dynamic) {
        Optional<? extends Dynamic<?>> lodestonePos = itemStack.removeTag("LodestonePos").result();
        Optional<? extends Dynamic<?>> lodestoneDimension = itemStack.removeTag("LodestoneDimension").result();
        if (lodestonePos.isEmpty() && lodestoneDimension.isEmpty()) {
            return;
        }
        boolean lodestoneTracked = itemStack.removeTag("LodestoneTracked").asBoolean(true);
        Dynamic<?> component = dynamic.emptyMap();
        if (lodestonePos.isPresent() && lodestoneDimension.isPresent()) {
            component = component.set(JigsawBlockEntity.TARGET, dynamic.emptyMap().set("pos", (Dynamic) lodestonePos.get()).set(ChunkRegionIoEvent.Fields.DIMENSION, (Dynamic) lodestoneDimension.get()));
        }
        if (!lodestoneTracked) {
            component = component.set("tracked", dynamic.createBoolean(false));
        }
        itemStack.setComponent("minecraft:lodestone_tracker", component);
    }

    private static void fixFireworkStar(final ItemStackData itemStack) {
        itemStack.fixSubTag("Explosion", true, explosion -> {
            itemStack.setComponent("minecraft:firework_explosion", fixFireworkExplosion(explosion));
            return explosion.remove("Type").remove("Colors").remove("FadeColors").remove("Trail").remove("Flicker");
        });
    }

    private static void fixFireworkRocket(final ItemStackData itemStack) {
        itemStack.fixSubTag("Fireworks", true, fireworks -> {
            Stream<? extends Dynamic<?>> explosions = fireworks.get("Explosions").asStream().map(ItemStackComponentizationFix::fixFireworkExplosion);
            int flight = fireworks.get("Flight").asInt(0);
            itemStack.setComponent("minecraft:fireworks", fireworks.emptyMap().set("explosions", fireworks.createList(explosions)).set("flight_duration", fireworks.createByte((byte) flight)));
            return fireworks.remove("Explosions").remove("Flight");
        });
    }

    private static Dynamic<?> fixFireworkExplosion(Dynamic<?> explosion) {
        String str;
        switch (explosion.get("Type").asInt(0)) {
            case 1:
                str = "large_ball";
                break;
            case 2:
                str = "star";
                break;
            case 3:
                str = "creeper";
                break;
            case 4:
                str = "burst";
                break;
            default:
                str = "small_ball";
                break;
        }
        return explosion.set("shape", explosion.createString(str)).remove("Type").renameField("Colors", "colors").renameField("FadeColors", "fade_colors").renameField("Trail", "has_trail").renameField("Flicker", "has_twinkle");
    }

    public static Dynamic<?> fixProfile(final Dynamic<?> dynamic) {
        Optional<String> simpleName = dynamic.asString().result();
        if (simpleName.isPresent()) {
            if (isValidPlayerName(simpleName.get())) {
                return dynamic.emptyMap().set(JigsawBlockEntity.NAME, dynamic.createString(simpleName.get()));
            }
            return dynamic.emptyMap();
        }
        String name = dynamic.get(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).asString(LocalTime.ROOT_LOCALE);
        Optional<? extends Dynamic<?>> id = dynamic.get("Id").result();
        Dynamic<?> properties = fixProfileProperties(dynamic.get(NbtUtils.LEGACY_BLOCKSTATE_PROPERTY_TAG));
        Dynamic<?> profile = dynamic.emptyMap();
        if (isValidPlayerName(name)) {
            profile = profile.set(JigsawBlockEntity.NAME, dynamic.createString(name));
        }
        if (id.isPresent()) {
            profile = profile.set("id", (Dynamic) id.get());
        }
        if (properties != null) {
            profile = profile.set(StateHolder.PROPERTIES_TAG, properties);
        }
        return profile;
    }

    private static boolean isValidPlayerName(final String name) {
        if (name.length() > 16) {
            return false;
        }
        return name.chars().filter(c -> {
            return c <= 32 || c >= 127;
        }).findAny().isEmpty();
    }

    private static Dynamic<?> fixProfileProperties(final OptionalDynamic<?> dynamic) {
        Map<String, List<Pair<String, Optional<String>>>> properties = dynamic.asMap(key -> {
            return key.asString(LocalTime.ROOT_LOCALE);
        }, list -> {
            return list.asList(property -> {
                String value = property.get("Value").asString(LocalTime.ROOT_LOCALE);
                Optional<String> signature = property.get("Signature").asString().result();
                return Pair.of(value, signature);
            });
        });
        if (properties.isEmpty()) {
            return null;
        }
        return dynamic.createList(properties.entrySet().stream().flatMap(entry -> {
            return ((List) entry.getValue()).stream().map(pair -> {
                Dynamic<?> property = dynamic.emptyMap().set(JigsawBlockEntity.NAME, dynamic.createString((String) entry.getKey())).set("value", dynamic.createString((String) pair.getFirst()));
                Optional<String> signature = (Optional) pair.getSecond();
                if (signature.isPresent()) {
                    return property.set("signature", dynamic.createString(signature.get()));
                }
                return property;
            });
        }));
    }

    protected TypeRewriteRule makeRule() {
        return writeFixAndRead("ItemStack componentization", getInputSchema().getType(References.ITEM_STACK), getOutputSchema().getType(References.ITEM_STACK), dynamic -> {
            return (Dynamic) DataFixUtils.orElse(ItemStackData.read(dynamic).map(itemStack -> {
                fixItemStack(itemStack, itemStack.tag);
                return itemStack.write();
            }), dynamic);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/datafix/fixes/ItemStackComponentizationFix$ItemStackData.class */
    public static class ItemStackData {
        private final String item;
        private final int count;
        private Dynamic<?> components;
        private final Dynamic<?> remainder;
        private Dynamic<?> tag;

        private ItemStackData(final String item, final int count, final Dynamic<?> remainder) {
            this.item = NamespacedSchema.ensureNamespaced(item);
            this.count = count;
            this.components = remainder.emptyMap();
            this.tag = remainder.get("tag").orElseEmptyMap();
            this.remainder = remainder.remove("tag");
        }

        public static Optional<ItemStackData> read(final Dynamic<?> dynamic) {
            return dynamic.get("id").asString().apply2stable(item, count -> {
                return new ItemStackData(item, count.intValue(), dynamic.remove("id").remove("Count"));
            }, dynamic.get("Count").asNumber()).result();
        }

        public OptionalDynamic<?> removeTag(final String key) {
            OptionalDynamic<?> value = this.tag.get(key);
            this.tag = this.tag.remove(key);
            return value;
        }

        public void setComponent(final String type, final Dynamic<?> value) {
            this.components = this.components.set(type, value);
        }

        public void setComponent(final String type, final OptionalDynamic<?> optionalValue) {
            optionalValue.result().ifPresent(value -> {
                this.components = this.components.set(type, value);
            });
        }

        public Dynamic<?> moveTagInto(final String fromKey, final Dynamic<?> target, final String toKey) {
            Optional<? extends Dynamic<?>> value = removeTag(fromKey).result();
            if (value.isPresent()) {
                return target.set(toKey, (Dynamic) value.get());
            }
            return target;
        }

        public void moveTagToComponent(final String key, final String type, final Dynamic<?> defaultValue) {
            Optional<? extends Dynamic<?>> value = removeTag(key).result();
            if (value.isPresent() && !((Dynamic) value.get()).equals(defaultValue)) {
                setComponent(type, (Dynamic) value.get());
            }
        }

        public void moveTagToComponent(final String key, final String type) {
            removeTag(key).result().ifPresent(value -> {
                setComponent(type, value);
            });
        }

        public void fixSubTag(final String key, final boolean dontFixWhenFieldIsMissing, final UnaryOperator<Dynamic<?>> function) {
            OptionalDynamic<?> value = this.tag.get(key);
            if (dontFixWhenFieldIsMissing && value.result().isEmpty()) {
                return;
            }
            Dynamic<?> map = (Dynamic) function.apply(value.orElseEmptyMap());
            if (map.equals(map.emptyMap())) {
                this.tag = this.tag.remove(key);
            } else {
                this.tag = this.tag.set(key, map);
            }
        }

        public Dynamic<?> write() {
            Dynamic<?> result = this.tag.emptyMap().set("id", this.tag.createString(this.item)).set(ItemInstance.FIELD_COUNT, this.tag.createInt(this.count));
            if (!this.tag.equals(this.tag.emptyMap())) {
                this.components = this.components.set("minecraft:custom_data", this.tag);
            }
            if (!this.components.equals(this.tag.emptyMap())) {
                result = result.set(ItemInstance.FIELD_COMPONENTS, this.components);
            }
            return mergeRemainder(result, this.remainder);
        }

        private static <T> Dynamic<T> mergeRemainder(final Dynamic<T> itemStack, final Dynamic<?> remainder) {
            DynamicOps<T> ops = itemStack.getOps();
            return (Dynamic) ops.getMap(itemStack.getValue()).flatMap(itemStackMap -> {
                return ops.mergeToMap(remainder.convert(ops).getValue(), itemStackMap);
            }).map(merged -> {
                return new Dynamic(ops, merged);
            }).result().orElse(itemStack);
        }

        public boolean is(final String id) {
            return this.item.equals(id);
        }

        public boolean is(final Set<String> ids) {
            return ids.contains(this.item);
        }

        public boolean hasComponent(final String id) {
            return this.components.get(id).result().isPresent();
        }
    }
}
