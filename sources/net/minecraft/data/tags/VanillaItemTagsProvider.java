package net.minecraft.data.tags;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/* loaded from: client (1).jar:net/minecraft/data/tags/VanillaItemTagsProvider.class */
public class VanillaItemTagsProvider extends TagsProvider<Item> {
    public VanillaItemTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ITEM, lookupProvider);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.data.tags.TagsProvider
    /* renamed from: tag */
    public TagAppender<Item> tag2(final TagKey<Item> tag) {
        return new BlockItemTagAppender<Item>(this, super.tag((TagKey) tag)) { // from class: net.minecraft.data.tags.VanillaItemTagsProvider.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.data.tags.BlockItemTagAppender
            protected ResourceKey<Item> convertElement(final BlockItemId element) {
                return element.item();
            }
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v119, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v2, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v257, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v260, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v263, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v37, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v379, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v408, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v414, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v424, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v433, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v439, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v446, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v459, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v466, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v470, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v475, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v482, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v485, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v504, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v507, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v510, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v516, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v525, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v557, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v568, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v580, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v583, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v588, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v59, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v591, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v594, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v597, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v600, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v65, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v68, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v74, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    @Override // net.minecraft.data.tags.TagsProvider
    protected void addTags(final HolderLookup.Provider registries) {
        new VanillaBlockItemTagsProvider(tagId -> {
            return BlockItemTagsProvider.wrapForItems(tag2(tagId.item()));
        }).run();
        tag2(ItemTags.BANNERS).addAllBlockItems(BlockItemIds.BANNER);
        tag2(ItemTags.BOATS).add(ItemIds.OAK_BOAT, ItemIds.SPRUCE_BOAT, ItemIds.BIRCH_BOAT, ItemIds.JUNGLE_BOAT, ItemIds.ACACIA_BOAT, ItemIds.DARK_OAK_BOAT, ItemIds.PALE_OAK_BOAT, ItemIds.MANGROVE_BOAT, ItemIds.BAMBOO_RAFT, ItemIds.CHERRY_BOAT, ItemIds.POPLAR_BOAT).addTag((TagKey) ItemTags.CHEST_BOATS);
        tag2(ItemTags.BUNDLES).add(ItemIds.BUNDLE).addAll(ItemIds.DYED_BUNDLE);
        tag2(ItemTags.CHEST_BOATS).add(ItemIds.OAK_CHEST_BOAT, ItemIds.SPRUCE_CHEST_BOAT, ItemIds.BIRCH_CHEST_BOAT, ItemIds.JUNGLE_CHEST_BOAT, ItemIds.ACACIA_CHEST_BOAT, ItemIds.DARK_OAK_CHEST_BOAT, ItemIds.PALE_OAK_CHEST_BOAT, ItemIds.MANGROVE_CHEST_BOAT, ItemIds.BAMBOO_CHEST_RAFT, ItemIds.CHERRY_CHEST_BOAT, ItemIds.POPLAR_CHEST_BOAT);
        tag2(ItemTags.EGGS).add(ItemIds.EGG, ItemIds.BLUE_EGG, ItemIds.BROWN_EGG);
        tag2(ItemTags.FISHES).add(ItemIds.COD, ItemIds.COOKED_COD, ItemIds.SALMON, ItemIds.COOKED_SALMON, ItemIds.PUFFERFISH, ItemIds.TROPICAL_FISH);
        tag2(ItemTags.CREEPER_DROP_MUSIC_DISCS).add(ItemIds.MUSIC_DISC_13, ItemIds.MUSIC_DISC_CAT, ItemIds.MUSIC_DISC_BLOCKS, ItemIds.MUSIC_DISC_CHIRP, ItemIds.MUSIC_DISC_FAR, ItemIds.MUSIC_DISC_MALL, ItemIds.MUSIC_DISC_MELLOHI, ItemIds.MUSIC_DISC_STAL, ItemIds.MUSIC_DISC_STRAD, ItemIds.MUSIC_DISC_WARD, ItemIds.MUSIC_DISC_11, ItemIds.MUSIC_DISC_WAIT);
        tag2(ItemTags.COALS).add(ItemIds.COAL, ItemIds.CHARCOAL);
        tag2(ItemTags.ARROWS).add(ItemIds.ARROW, ItemIds.TIPPED_ARROW, ItemIds.SPECTRAL_ARROW);
        tag2(ItemTags.LECTERN_BOOKS).add(ItemIds.WRITTEN_BOOK, ItemIds.WRITABLE_BOOK);
        tag2(ItemTags.BEACON_PAYMENT_ITEMS).add(ItemIds.NETHERITE_INGOT, ItemIds.EMERALD, ItemIds.DIAMOND, ItemIds.GOLD_INGOT, ItemIds.IRON_INGOT);
        tag2(ItemTags.PIGLIN_REPELLENTS).add(BlockItemIds.SOUL_TORCH).add(BlockItemIds.SOUL_LANTERN).add(BlockItemIds.SOUL_CAMPFIRE);
        tag2(ItemTags.PIGLIN_LOVED).addTag(ItemTags.GOLD_ORES).add(BlockItemIds.GOLD_BLOCK, BlockItemIds.GILDED_BLACKSTONE, BlockItemIds.LIGHT_WEIGHTED_PRESSURE_PLATE).add((ResourceKey) ItemIds.GOLD_INGOT).add(BlockItemIds.BELL).add(ItemIds.CLOCK, ItemIds.GOLDEN_CARROT, ItemIds.GLISTERING_MELON_SLICE, ItemIds.GOLDEN_APPLE, ItemIds.ENCHANTED_GOLDEN_APPLE, ItemIds.GOLDEN_HELMET, ItemIds.GOLDEN_CHESTPLATE, ItemIds.GOLDEN_LEGGINGS, ItemIds.GOLDEN_BOOTS, ItemIds.GOLDEN_HORSE_ARMOR, ItemIds.GOLDEN_NAUTILUS_ARMOR, ItemIds.GOLDEN_SWORD, ItemIds.GOLDEN_SPEAR, ItemIds.GOLDEN_PICKAXE, ItemIds.GOLDEN_SHOVEL, ItemIds.GOLDEN_AXE, ItemIds.GOLDEN_HOE, ItemIds.RAW_GOLD).add(BlockItemIds.RAW_GOLD_BLOCK, BlockItemIds.GOLDEN_DANDELION);
        tag2(ItemTags.IGNORED_BY_PIGLIN_BABIES).add(ItemIds.LEATHER);
        tag2(ItemTags.PIGLIN_FOOD).add(ItemIds.PORKCHOP, ItemIds.COOKED_PORKCHOP);
        tag2(ItemTags.PIGLIN_SAFE_ARMOR).add(ItemIds.GOLDEN_HELMET, ItemIds.GOLDEN_CHESTPLATE, ItemIds.GOLDEN_LEGGINGS, ItemIds.GOLDEN_BOOTS);
        tag2(ItemTags.FOX_FOOD).add(BlockItemIds.SWEET_BERRY_CROP, BlockItemIds.GLOW_BERRY_CROP);
        tag2(ItemTags.DUPLICATES_ALLAYS).add(ItemIds.AMETHYST_SHARD);
        tag2(ItemTags.CUSHIONS).addAll(ItemIds.CUSHION);
        tag2(ItemTags.NON_FLAMMABLE_WOOD).add(BlockItemIds.WARPED_STEM, BlockItemIds.STRIPPED_WARPED_STEM, BlockItemIds.WARPED_HYPHAE, BlockItemIds.STRIPPED_WARPED_HYPHAE, BlockItemIds.CRIMSON_STEM, BlockItemIds.STRIPPED_CRIMSON_STEM, BlockItemIds.CRIMSON_HYPHAE, BlockItemIds.STRIPPED_CRIMSON_HYPHAE, BlockItemIds.CRIMSON_PLANKS, BlockItemIds.WARPED_PLANKS, BlockItemIds.CRIMSON_SLAB, BlockItemIds.WARPED_SLAB, BlockItemIds.CRIMSON_PRESSURE_PLATE, BlockItemIds.WARPED_PRESSURE_PLATE, BlockItemIds.CRIMSON_FENCE, BlockItemIds.WARPED_FENCE, BlockItemIds.CRIMSON_TRAPDOOR, BlockItemIds.WARPED_TRAPDOOR, BlockItemIds.CRIMSON_FENCE_GATE, BlockItemIds.WARPED_FENCE_GATE, BlockItemIds.CRIMSON_STAIRS, BlockItemIds.WARPED_STAIRS, BlockItemIds.CRIMSON_BUTTON, BlockItemIds.WARPED_BUTTON, BlockItemIds.CRIMSON_DOOR, BlockItemIds.WARPED_DOOR, BlockItemIds.CRIMSON_SIGN, BlockItemIds.WARPED_SIGN, BlockItemIds.WARPED_HANGING_SIGN, BlockItemIds.CRIMSON_HANGING_SIGN, BlockItemIds.WARPED_SHELF, BlockItemIds.CRIMSON_SHELF);
        tag2(ItemTags.WOODEN_TOOL_MATERIALS).addTag(ItemTags.PLANKS);
        tag2(ItemTags.STONE_TOOL_MATERIALS).add(BlockItemIds.COBBLESTONE, BlockItemIds.BLACKSTONE, BlockItemIds.COBBLED_DEEPSLATE);
        tag2(ItemTags.COPPER_TOOL_MATERIALS).add(ItemIds.COPPER_INGOT);
        tag2(ItemTags.IRON_TOOL_MATERIALS).add(ItemIds.IRON_INGOT);
        tag2(ItemTags.GOLD_TOOL_MATERIALS).add(ItemIds.GOLD_INGOT);
        tag2(ItemTags.DIAMOND_TOOL_MATERIALS).add(ItemIds.DIAMOND);
        tag2(ItemTags.NETHERITE_TOOL_MATERIALS).add(ItemIds.NETHERITE_INGOT);
        tag2(ItemTags.REPAIRS_LEATHER_ARMOR).add(ItemIds.LEATHER);
        tag2(ItemTags.REPAIRS_COPPER_ARMOR).add(ItemIds.COPPER_INGOT);
        tag2(ItemTags.REPAIRS_CHAIN_ARMOR).add(ItemIds.IRON_INGOT);
        tag2(ItemTags.REPAIRS_IRON_ARMOR).add(ItemIds.IRON_INGOT);
        tag2(ItemTags.REPAIRS_GOLD_ARMOR).add(ItemIds.GOLD_INGOT);
        tag2(ItemTags.REPAIRS_DIAMOND_ARMOR).add(ItemIds.DIAMOND);
        tag2(ItemTags.REPAIRS_NETHERITE_ARMOR).add(ItemIds.NETHERITE_INGOT);
        tag2(ItemTags.REPAIRS_TURTLE_HELMET).add(ItemIds.TURTLE_SCUTE);
        tag2(ItemTags.REPAIRS_WOLF_ARMOR).add(ItemIds.ARMADILLO_SCUTE);
        tag2(ItemTags.STONE_CRAFTING_MATERIALS).add(BlockItemIds.COBBLESTONE, BlockItemIds.BLACKSTONE, BlockItemIds.COBBLED_DEEPSLATE);
        tag2(ItemTags.FREEZE_IMMUNE_WEARABLES).add(ItemIds.LEATHER_BOOTS, ItemIds.LEATHER_LEGGINGS, ItemIds.LEATHER_CHESTPLATE, ItemIds.LEATHER_HELMET, ItemIds.LEATHER_HORSE_ARMOR);
        tag2(ItemTags.AXOLOTL_FOOD).add(ItemIds.TROPICAL_FISH_BUCKET);
        tag2(ItemTags.CLUSTER_MAX_HARVESTABLES).add(ItemIds.DIAMOND_PICKAXE, ItemIds.GOLDEN_PICKAXE, ItemIds.IRON_PICKAXE, ItemIds.NETHERITE_PICKAXE, ItemIds.STONE_PICKAXE, ItemIds.WOODEN_PICKAXE, ItemIds.COPPER_PICKAXE);
        tag2(ItemTags.COMPASSES).add(ItemIds.COMPASS).add((ResourceKey) ItemIds.RECOVERY_COMPASS);
        tag2(ItemTags.CLONABLE_MAPS).add(ItemIds.FILLED_MAP, ItemIds.OCEAN_MONUMENT_MAP, ItemIds.WOODLAND_MANSION_MAP, ItemIds.BURIED_TRIAL_CHAMBERS_MAP, ItemIds.JUNGLE_PYRAMID_MAP, ItemIds.SWAMP_HUT_MAP, ItemIds.DESERT_VILLAGE_MAP, ItemIds.PLAINS_VILLAGE_MAP, ItemIds.SAVANNA_VILLAGE_MAP, ItemIds.SNOWY_VILLAGE_MAP, ItemIds.TAIGA_VILLAGE_MAP, ItemIds.BURIED_TREASURE_MAP, ItemIds.BURIED_ANCIENT_CITY_MAP, ItemIds.BURIED_MINESHAFT_MAP, ItemIds.DESERT_PYRAMID_MAP, ItemIds.ABANDONED_CAMP_MAP, ItemIds.WARM_OCEAN_RUINS_MAP);
        tag2(ItemTags.EXTENDABLE_MAPS).add(ItemIds.FILLED_MAP);
        tag2(ItemTags.CREEPER_IGNITERS).add(ItemIds.FLINT_AND_STEEL).add((ResourceKey) ItemIds.FIRE_CHARGE);
        tag2(ItemTags.SWORDS).add(ItemIds.DIAMOND_SWORD).add((ResourceKey) ItemIds.STONE_SWORD).add((ResourceKey) ItemIds.GOLDEN_SWORD).add((ResourceKey) ItemIds.NETHERITE_SWORD).add((ResourceKey) ItemIds.WOODEN_SWORD).add((ResourceKey) ItemIds.IRON_SWORD).add((ResourceKey) ItemIds.COPPER_SWORD);
        tag2(ItemTags.AXES).add(ItemIds.DIAMOND_AXE).add((ResourceKey) ItemIds.STONE_AXE).add((ResourceKey) ItemIds.GOLDEN_AXE).add((ResourceKey) ItemIds.NETHERITE_AXE).add((ResourceKey) ItemIds.WOODEN_AXE).add((ResourceKey) ItemIds.IRON_AXE).add((ResourceKey) ItemIds.COPPER_AXE);
        tag2(ItemTags.PICKAXES).add(ItemIds.DIAMOND_PICKAXE).add((ResourceKey) ItemIds.STONE_PICKAXE).add((ResourceKey) ItemIds.GOLDEN_PICKAXE).add((ResourceKey) ItemIds.NETHERITE_PICKAXE).add((ResourceKey) ItemIds.WOODEN_PICKAXE).add((ResourceKey) ItemIds.IRON_PICKAXE).add((ResourceKey) ItemIds.COPPER_PICKAXE);
        tag2(ItemTags.SHOVELS).add(ItemIds.DIAMOND_SHOVEL).add((ResourceKey) ItemIds.STONE_SHOVEL).add((ResourceKey) ItemIds.GOLDEN_SHOVEL).add((ResourceKey) ItemIds.NETHERITE_SHOVEL).add((ResourceKey) ItemIds.WOODEN_SHOVEL).add((ResourceKey) ItemIds.IRON_SHOVEL).add((ResourceKey) ItemIds.COPPER_SHOVEL);
        tag2(ItemTags.HOES).add(ItemIds.DIAMOND_HOE).add((ResourceKey) ItemIds.STONE_HOE).add((ResourceKey) ItemIds.GOLDEN_HOE).add((ResourceKey) ItemIds.NETHERITE_HOE).add((ResourceKey) ItemIds.WOODEN_HOE).add((ResourceKey) ItemIds.IRON_HOE).add((ResourceKey) ItemIds.COPPER_HOE);
        tag2(ItemTags.SPEARS).add(ItemIds.DIAMOND_SPEAR, ItemIds.STONE_SPEAR, ItemIds.GOLDEN_SPEAR, ItemIds.NETHERITE_SPEAR, ItemIds.WOODEN_SPEAR, ItemIds.IRON_SPEAR, ItemIds.COPPER_SPEAR);
        tag2(ItemTags.BREAKS_DECORATED_POTS).addTag(ItemTags.SWORDS).addTag((TagKey) ItemTags.AXES).addTag((TagKey) ItemTags.PICKAXES).addTag((TagKey) ItemTags.SHOVELS).addTag((TagKey) ItemTags.HOES).add((ResourceKey) ItemIds.TRIDENT).add((ResourceKey) ItemIds.MACE);
        tag2(ItemTags.SKELETON_PREFERRED_WEAPONS).add(ItemIds.BOW);
        tag2(ItemTags.DROWNED_PREFERRED_WEAPONS).add(ItemIds.TRIDENT);
        tag2(ItemTags.FROSTBITE_PREFERRED_WEAPONS).add(ItemIds.ICE_BALL);
        tag2(ItemTags.PIGLIN_PREFERRED_WEAPONS).add(ItemIds.CROSSBOW, ItemIds.GOLDEN_SPEAR);
        tag2(ItemTags.PILLAGER_PREFERRED_WEAPONS).add(ItemIds.CROSSBOW);
        tag2(ItemTags.WITHER_SKELETON_DISLIKED_WEAPONS).add(ItemIds.BOW).add((ResourceKey) ItemIds.CROSSBOW);
        tag2(ItemTags.KNOCKS_BACK_PLAYERS_EVEN_WITH_ZERO_DAMAGE).add(ItemIds.SNOWBALL);
        tag2(ItemTags.DECORATED_POT_SHERDS).add(ItemIds.ANGLER_POTTERY_SHERD, ItemIds.ARCHER_POTTERY_SHERD, ItemIds.ARMS_UP_POTTERY_SHERD, ItemIds.BLADE_POTTERY_SHERD, ItemIds.BREWER_POTTERY_SHERD, ItemIds.BURN_POTTERY_SHERD, ItemIds.DANGER_POTTERY_SHERD, ItemIds.EXPLORER_POTTERY_SHERD, ItemIds.FRIEND_POTTERY_SHERD, ItemIds.HEART_POTTERY_SHERD, ItemIds.HEARTBREAK_POTTERY_SHERD, ItemIds.HOWL_POTTERY_SHERD, ItemIds.MINER_POTTERY_SHERD, ItemIds.MOURNER_POTTERY_SHERD, ItemIds.PLENTY_POTTERY_SHERD, ItemIds.PRIZE_POTTERY_SHERD, ItemIds.SHEAF_POTTERY_SHERD, ItemIds.SHELTER_POTTERY_SHERD, ItemIds.SKULL_POTTERY_SHERD, ItemIds.SNORT_POTTERY_SHERD, ItemIds.FLOW_POTTERY_SHERD, ItemIds.GUSTER_POTTERY_SHERD, ItemIds.SCRAPE_POTTERY_SHERD);
        tag2(ItemTags.DECORATED_POT_INGREDIENTS).add(ItemIds.BRICK).addTag((TagKey) ItemTags.DECORATED_POT_SHERDS);
        tag2(ItemTags.FOOT_ARMOR).add(ItemIds.LEATHER_BOOTS, ItemIds.COPPER_BOOTS, ItemIds.CHAINMAIL_BOOTS, ItemIds.GOLDEN_BOOTS, ItemIds.IRON_BOOTS, ItemIds.DIAMOND_BOOTS, ItemIds.NETHERITE_BOOTS);
        tag2(ItemTags.LEG_ARMOR).add(ItemIds.LEATHER_LEGGINGS, ItemIds.COPPER_LEGGINGS, ItemIds.CHAINMAIL_LEGGINGS, ItemIds.GOLDEN_LEGGINGS, ItemIds.IRON_LEGGINGS, ItemIds.DIAMOND_LEGGINGS, ItemIds.NETHERITE_LEGGINGS);
        tag2(ItemTags.CHEST_ARMOR).add(ItemIds.LEATHER_CHESTPLATE, ItemIds.COPPER_CHESTPLATE, ItemIds.CHAINMAIL_CHESTPLATE, ItemIds.GOLDEN_CHESTPLATE, ItemIds.IRON_CHESTPLATE, ItemIds.DIAMOND_CHESTPLATE, ItemIds.NETHERITE_CHESTPLATE);
        tag2(ItemTags.HEAD_ARMOR).add(ItemIds.LEATHER_HELMET, ItemIds.COPPER_HELMET, ItemIds.CHAINMAIL_HELMET, ItemIds.GOLDEN_HELMET, ItemIds.IRON_HELMET, ItemIds.DIAMOND_HELMET, ItemIds.NETHERITE_HELMET, ItemIds.TURTLE_HELMET);
        tag2(ItemTags.TRIMMABLE_ARMOR).addTag(ItemTags.FOOT_ARMOR).addTag((TagKey) ItemTags.LEG_ARMOR).addTag((TagKey) ItemTags.CHEST_ARMOR).addTag((TagKey) ItemTags.HEAD_ARMOR);
        tag2(ItemTags.TRIM_MATERIALS).add(ItemIds.AMETHYST_SHARD, ItemIds.COPPER_INGOT, ItemIds.DIAMOND, ItemIds.EMERALD, ItemIds.GOLD_INGOT, ItemIds.IRON_INGOT, ItemIds.LAPIS_LAZULI, ItemIds.NETHERITE_INGOT, ItemIds.QUARTZ).add(BlockItemIds.REDSTONE_DUST).add((ResourceKey) ItemIds.RESIN_BRICK);
        tag2(ItemTags.BOOKSHELF_BOOKS).add(ItemIds.BOOK, ItemIds.WRITTEN_BOOK, ItemIds.ENCHANTED_BOOK, ItemIds.WRITABLE_BOOK, ItemIds.KNOWLEDGE_BOOK);
        tag2(ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS).add(BlockItemIds.ZOMBIE_HEAD, BlockItemIds.SKELETON_SKULL, BlockItemIds.CREEPER_HEAD, BlockItemIds.DRAGON_HEAD, BlockItemIds.WITHER_SKELETON_SKULL, BlockItemIds.PIGLIN_HEAD, BlockItemIds.PLAYER_HEAD);
        tag2(ItemTags.SNIFFER_FOOD).add(BlockItemIds.TORCHFLOWER_CROP);
        tag2(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(BlockItemIds.WHEAT_CROP, BlockItemIds.POTATO_CROP, BlockItemIds.CARROT_CROP, BlockItemIds.BEETROOT_CROP, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.PITCHER_CROP);
        tag2(ItemTags.VILLAGER_PICKS_UP).addTag(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(ItemIds.BREAD, ItemIds.WHEAT, ItemIds.BEETROOT);
        tag2(ItemTags.BOOK_CLONING_TARGET).add(ItemIds.WRITABLE_BOOK);
        tag2(ItemTags.FOOT_ARMOR_ENCHANTABLE).addTag(ItemTags.FOOT_ARMOR);
        tag2(ItemTags.LEG_ARMOR_ENCHANTABLE).addTag(ItemTags.LEG_ARMOR);
        tag2(ItemTags.CHEST_ARMOR_ENCHANTABLE).addTag(ItemTags.CHEST_ARMOR);
        tag2(ItemTags.HEAD_ARMOR_ENCHANTABLE).addTag(ItemTags.HEAD_ARMOR);
        tag2(ItemTags.ARMOR_ENCHANTABLE).addTag(ItemTags.FOOT_ARMOR_ENCHANTABLE).addTag((TagKey) ItemTags.LEG_ARMOR_ENCHANTABLE).addTag((TagKey) ItemTags.CHEST_ARMOR_ENCHANTABLE).addTag((TagKey) ItemTags.HEAD_ARMOR_ENCHANTABLE);
        tag2(ItemTags.SWEEPING_ENCHANTABLE).addTag(ItemTags.SWORDS);
        tag2(ItemTags.MELEE_WEAPON_ENCHANTABLE).addTag(ItemTags.SWORDS).addTag((TagKey) ItemTags.SPEARS);
        tag2(ItemTags.FIRE_ASPECT_ENCHANTABLE).addTag(ItemTags.MELEE_WEAPON_ENCHANTABLE).add((ResourceKey) ItemIds.MACE);
        tag2(ItemTags.SHARP_WEAPON_ENCHANTABLE).addTag(ItemTags.MELEE_WEAPON_ENCHANTABLE).addTag((TagKey) ItemTags.AXES);
        tag2(ItemTags.WEAPON_ENCHANTABLE).addTag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add((ResourceKey) ItemIds.MACE);
        tag2(ItemTags.MACE_ENCHANTABLE).add(ItemIds.MACE);
        tag2(ItemTags.MINING_ENCHANTABLE).addTag(ItemTags.AXES).addTag((TagKey) ItemTags.PICKAXES).addTag((TagKey) ItemTags.SHOVELS).addTag((TagKey) ItemTags.HOES).add((ResourceKey) ItemIds.SHEARS);
        tag2(ItemTags.MINING_LOOT_ENCHANTABLE).addTag(ItemTags.AXES).addTag((TagKey) ItemTags.PICKAXES).addTag((TagKey) ItemTags.SHOVELS).addTag((TagKey) ItemTags.HOES);
        tag2(ItemTags.FISHING_ENCHANTABLE).add(ItemIds.FISHING_ROD);
        tag2(ItemTags.TRIDENT_ENCHANTABLE).add(ItemIds.TRIDENT);
        tag2(ItemTags.LUNGE_ENCHANTABLE).addTag(ItemTags.SPEARS);
        tag2(ItemTags.DURABILITY_ENCHANTABLE).addTag(ItemTags.FOOT_ARMOR).addTag((TagKey) ItemTags.LEG_ARMOR).addTag((TagKey) ItemTags.CHEST_ARMOR).addTag((TagKey) ItemTags.HEAD_ARMOR).add((ResourceKey) ItemIds.ELYTRA).add((ResourceKey) ItemIds.SHIELD).addTag((TagKey) ItemTags.SWORDS).addTag((TagKey) ItemTags.AXES).addTag((TagKey) ItemTags.PICKAXES).addTag((TagKey) ItemTags.SHOVELS).addTag((TagKey) ItemTags.HOES).add((ResourceKey) ItemIds.BOW).add((ResourceKey) ItemIds.CROSSBOW).add((ResourceKey) ItemIds.TRIDENT).add((ResourceKey) ItemIds.FLINT_AND_STEEL).add((ResourceKey) ItemIds.SHEARS).add((ResourceKey) ItemIds.BRUSH).add((ResourceKey) ItemIds.FISHING_ROD).add(ItemIds.CARROT_ON_A_STICK, ItemIds.WARPED_FUNGUS_ON_A_STICK).add((ResourceKey) ItemIds.MACE).addTag((TagKey) ItemTags.SPEARS);
        tag2(ItemTags.BOW_ENCHANTABLE).add(ItemIds.BOW);
        tag2(ItemTags.EQUIPPABLE_ENCHANTABLE).addTag(ItemTags.FOOT_ARMOR).addTag((TagKey) ItemTags.LEG_ARMOR).addTag((TagKey) ItemTags.CHEST_ARMOR).addTag((TagKey) ItemTags.HEAD_ARMOR).add((ResourceKey) ItemIds.ELYTRA).addTag((TagKey) ItemTags.SKULLS).add(BlockItemIds.CARVED_PUMPKIN);
        tag2(ItemTags.CROSSBOW_ENCHANTABLE).add(ItemIds.CROSSBOW);
        tag2(ItemTags.VANISHING_ENCHANTABLE).addTag(ItemTags.DURABILITY_ENCHANTABLE).add((ResourceKey) ItemIds.COMPASS).add(BlockItemIds.CARVED_PUMPKIN).addTag((TagKey) ItemTags.SKULLS);
        tag2(ItemTags.DYES).addAll(ItemIds.DYE);
        tag2(ItemTags.CAULDRON_CAN_REMOVE_DYE).add(ItemIds.LEATHER_HELMET, ItemIds.LEATHER_CHESTPLATE, ItemIds.LEATHER_LEGGINGS, ItemIds.LEATHER_BOOTS, ItemIds.LEATHER_HORSE_ARMOR, ItemIds.WOLF_ARMOR);
        tag2(ItemTags.FURNACE_MINECART_FUEL).add(ItemIds.COAL, ItemIds.CHARCOAL);
        tag2(ItemTags.MEAT).add(ItemIds.BEEF, ItemIds.CHICKEN, ItemIds.COOKED_BEEF, ItemIds.COOKED_CHICKEN, ItemIds.COOKED_MUTTON, ItemIds.COOKED_PORKCHOP, ItemIds.COOKED_RABBIT, ItemIds.MUTTON, ItemIds.PORKCHOP, ItemIds.RABBIT, ItemIds.ROTTEN_FLESH);
        tag2(ItemTags.WOLF_FOOD).addTag(ItemTags.MEAT).add(ItemIds.COD, ItemIds.COOKED_COD, ItemIds.SALMON, ItemIds.COOKED_SALMON, ItemIds.TROPICAL_FISH, ItemIds.PUFFERFISH, ItemIds.RABBIT_STEW);
        tag2(ItemTags.OCELOT_FOOD).add(ItemIds.COD, ItemIds.SALMON);
        tag2(ItemTags.CAT_FOOD).add(ItemIds.COD, ItemIds.SALMON);
        tag2(ItemTags.HORSE_FOOD).add(ItemIds.WHEAT, ItemIds.SUGAR).add(BlockItemIds.HAY_BLOCK).add((ResourceKey) ItemIds.APPLE).add(BlockItemIds.CARROT_CROP).add(ItemIds.GOLDEN_CARROT, ItemIds.GOLDEN_APPLE, ItemIds.ENCHANTED_GOLDEN_APPLE);
        tag2(ItemTags.ZOMBIE_HORSE_FOOD).add(BlockItemIds.RED_MUSHROOM);
        tag2(ItemTags.HORSE_TEMPT_ITEMS).add(ItemIds.GOLDEN_CARROT, ItemIds.GOLDEN_APPLE, ItemIds.ENCHANTED_GOLDEN_APPLE);
        tag2(ItemTags.HARNESSES).addAll(ItemIds.HARNESS);
        tag2(ItemTags.HAPPY_GHAST_FOOD).add(ItemIds.SNOWBALL);
        tag2(ItemTags.HAPPY_GHAST_TEMPT_ITEMS).addTag(ItemTags.HAPPY_GHAST_FOOD).addTag((TagKey) ItemTags.HARNESSES);
        tag2(ItemTags.CAMEL_FOOD).add(BlockItemIds.CACTUS);
        tag2(ItemTags.CAMEL_HUSK_FOOD).add(ItemIds.RABBIT_FOOT);
        tag2(ItemTags.ARMADILLO_FOOD).add(ItemIds.SPIDER_EYE);
        tag2(ItemTags.CHICKEN_FOOD).add(BlockItemIds.WHEAT_CROP, BlockItemIds.MELON_CROP, BlockItemIds.PUMPKIN_CROP, BlockItemIds.BEETROOT_CROP, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.PITCHER_CROP);
        tag2(ItemTags.FROG_FOOD).add(ItemIds.SLIME_BALL);
        tag2(ItemTags.HOGLIN_FOOD).add(BlockItemIds.CRIMSON_FUNGUS);
        tag2(ItemTags.LLAMA_FOOD).add(ItemIds.WHEAT).add(BlockItemIds.HAY_BLOCK);
        tag2(ItemTags.LLAMA_TEMPT_ITEMS).add(BlockItemIds.HAY_BLOCK);
        tag2(ItemTags.NAUTILUS_TAMING_ITEMS).add(ItemIds.PUFFERFISH_BUCKET, ItemIds.PUFFERFISH);
        tag2(ItemTags.NAUTILUS_BUCKET_FOOD).add(ItemIds.PUFFERFISH_BUCKET, ItemIds.COD_BUCKET, ItemIds.SALMON_BUCKET, ItemIds.TROPICAL_FISH_BUCKET);
        tag2(ItemTags.NAUTILUS_FOOD).addTag(ItemTags.FISHES).addTag((TagKey) ItemTags.NAUTILUS_BUCKET_FOOD);
        tag2(ItemTags.PANDA_FOOD).add(BlockItemIds.BAMBOO);
        tag2(ItemTags.PANDA_EATS_FROM_GROUND).addTag(ItemTags.PANDA_FOOD).add(BlockItemIds.CAKE);
        tag2(ItemTags.PIG_FOOD).add(BlockItemIds.CARROT_CROP, BlockItemIds.POTATO_CROP).add((ResourceKey) ItemIds.BEETROOT);
        tag2(ItemTags.RABBIT_FOOD).add(BlockItemIds.CARROT_CROP).add((ResourceKey) ItemIds.GOLDEN_CARROT).add(BlockItemIds.DANDELION);
        tag2(ItemTags.STRIDER_FOOD).add(BlockItemIds.WARPED_FUNGUS);
        tag2(ItemTags.STRIDER_TEMPT_ITEMS).addTag(ItemTags.STRIDER_FOOD).add((ResourceKey) ItemIds.WARPED_FUNGUS_ON_A_STICK);
        tag2(ItemTags.TURTLE_FOOD).add(BlockItemIds.SEAGRASS);
        tag2(ItemTags.PARROT_FOOD).add(BlockItemIds.WHEAT_CROP).add(BlockItemIds.MELON_CROP, BlockItemIds.PUMPKIN_CROP, BlockItemIds.BEETROOT_CROP, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.PITCHER_CROP);
        tag2(ItemTags.PARROT_POISONOUS_FOOD).add(ItemIds.COOKIE);
        tag2(ItemTags.COW_FOOD).add(ItemIds.WHEAT);
        tag2(ItemTags.SHEEP_FOOD).add(ItemIds.WHEAT);
        tag2(ItemTags.SULFUR_CUBE_FOOD).add(ItemIds.SLIME_BALL);
        tag2(ItemTags.GOAT_FOOD).add(ItemIds.WHEAT);
        tag2(ItemTags.MAP_INVISIBILITY_EQUIPMENT).add(BlockItemIds.CARVED_PUMPKIN);
        tag2(ItemTags.GAZE_DISGUISE_EQUIPMENT).add(BlockItemIds.CARVED_PUMPKIN);
        tag2(ItemTags.SHEARABLE_FROM_COPPER_GOLEM).add(BlockItemIds.POPPY);
        tag2(ItemTags.METAL_NUGGETS).add(ItemIds.COPPER_NUGGET, ItemIds.IRON_NUGGET, ItemIds.GOLD_NUGGET);
        tag2(ItemTags.MUSHROOMS).add(BlockItemIds.BROWN_MUSHROOM, BlockItemIds.RED_MUSHROOM, BlockItemIds.SHELF_MUSHROOM);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_BOUNCY).addTag(ItemTags.PLANKS).add(BlockItemIds.BAMBOO_MOSAIC).addTag((TagKey) ItemTags.LOGS).addTag((TagKey) ItemTags.BAMBOO_BLOCKS);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY).add(BlockItemIds.AMETHYST_BLOCK, BlockItemIds.ANDESITE, BlockItemIds.BASALT, BlockItemIds.BLACKSTONE, BlockItemIds.BRICKS).add(BlockItemIds.CHISELED_CINNABAR, BlockItemIds.CHISELED_DEEPSLATE, BlockItemIds.CHISELED_NETHER_BRICKS, BlockItemIds.CHISELED_POLISHED_BLACKSTONE, BlockItemIds.CHISELED_QUARTZ_BLOCK, BlockItemIds.CHISELED_RED_SANDSTONE, BlockItemIds.CHISELED_SANDSTONE, BlockItemIds.CHISELED_STONE_BRICKS, BlockItemIds.CHISELED_SULFUR, BlockItemIds.CHISELED_TUFF, BlockItemIds.CHISELED_TUFF_BRICKS).add(BlockItemIds.CINNABAR, BlockItemIds.CINNABAR_BRICKS, BlockItemIds.COBBLED_DEEPSLATE, BlockItemIds.COBBLESTONE).add(BlockItemIds.CRACKED_DEEPSLATE_BRICKS, BlockItemIds.CRACKED_DEEPSLATE_TILES, BlockItemIds.CRACKED_NETHER_BRICKS, BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS, BlockItemIds.CRACKED_STONE_BRICKS).add(BlockItemIds.CRIMSON_NYLIUM, BlockItemIds.CRYING_OBSIDIAN, BlockItemIds.CUT_RED_SANDSTONE, BlockItemIds.CUT_SANDSTONE, BlockItemIds.DARK_PRISMARINE).add(BlockItemIds.DEEPSLATE, BlockItemIds.DEEPSLATE_BRICKS, BlockItemIds.DEEPSLATE_TILES).add(BlockItemIds.DIAMOND_BLOCK, BlockItemIds.DIORITE, BlockItemIds.DRIPSTONE_BLOCK, BlockItemIds.EMERALD_BLOCK, BlockItemIds.END_STONE, BlockItemIds.END_STONE_BRICKS, BlockItemIds.GILDED_BLACKSTONE, BlockItemIds.GLOWSTONE, BlockItemIds.GRANITE, BlockItemIds.LAPIS_BLOCK).add(BlockItemIds.MOSSY_COBBLESTONE, BlockItemIds.MOSSY_STONE_BRICKS, BlockItemIds.MUD_BRICKS, BlockItemIds.NETHER_BRICKS, BlockItemIds.NETHERRACK, BlockItemIds.OBSERVER, BlockItemIds.OBSIDIAN).add(BlockItemIds.POLISHED_ANDESITE, BlockItemIds.POLISHED_BASALT, BlockItemIds.POLISHED_BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE_BRICKS, BlockItemIds.POLISHED_CINNABAR, BlockItemIds.POLISHED_DEEPSLATE, BlockItemIds.POLISHED_DIORITE, BlockItemIds.POLISHED_GRANITE, BlockItemIds.POLISHED_SULFUR, BlockItemIds.POLISHED_TUFF).add(BlockItemIds.PRISMARINE, BlockItemIds.PRISMARINE_BRICKS, BlockItemIds.PURPUR_BLOCK, BlockItemIds.PURPUR_PILLAR, BlockItemIds.QUARTZ_BLOCK, BlockItemIds.QUARTZ_BRICKS, BlockItemIds.NETHER_QUARTZ_ORE, BlockItemIds.QUARTZ_PILLAR).add(BlockItemIds.RED_NETHER_BRICKS, BlockItemIds.RED_SANDSTONE, BlockItemIds.REDSTONE_LAMP, BlockItemIds.SANDSTONE, BlockItemIds.SEA_LANTERN).add(BlockItemIds.SMOOTH_BASALT, BlockItemIds.SMOOTH_QUARTZ, BlockItemIds.SMOOTH_RED_SANDSTONE, BlockItemIds.SMOOTH_SANDSTONE, BlockItemIds.SMOOTH_STONE).add(BlockItemIds.STONE, BlockItemIds.STONE_BRICKS, BlockItemIds.SULFUR, BlockItemIds.SULFUR_BRICKS, BlockItemIds.TUFF, BlockItemIds.TUFF_BRICKS, BlockItemIds.WARPED_NYLIUM).addTag((TagKey) ItemTags.CONCRETE).addTag((TagKey) ItemTags.COAL_ORES).addTag((TagKey) ItemTags.LAPIS_ORES).addTag((TagKey) ItemTags.REDSTONE_ORES).addTag((TagKey) ItemTags.DIAMOND_ORES).addTag((TagKey) ItemTags.EMERALD_ORES).addTag((TagKey) ItemTags.TERRACOTTA).addTag((TagKey) ItemTags.GLAZED_TERRACOTTA).add(BlockItemIds.CALCITE, BlockItemIds.CALCITE_PILLAR, BlockItemIds.POLISHED_CALCITE, BlockItemIds.POLISHED_CALCITE_BRICKS).add(BlockItemIds.CHISELED_SOULSHALE);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR).addTag(ItemTags.CONCRETE_POWDERS).add(BlockItemIds.MUD, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.PACKED_MUD).add(BlockItemIds.COAL_BLOCK).add(BlockItemIds.DIRT, BlockItemIds.COARSE_DIRT, BlockItemIds.ROOTED_DIRT, BlockItemIds.PODZOL, BlockItemIds.GRASS_BLOCK, BlockItemIds.CLAY).add(BlockItemIds.BONE_BLOCK);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_FLAT).add(BlockItemIds.IRON_BLOCK, BlockItemIds.GOLD_BLOCK, BlockItemIds.RAW_COPPER_BLOCK, BlockItemIds.RAW_GOLD_BLOCK, BlockItemIds.RAW_IRON_BLOCK).addTag((TagKey) ItemTags.GOLD_ORES).addTag((TagKey) ItemTags.IRON_ORES).addTag((TagKey) ItemTags.COPPER_ORES).add(BlockItemIds.NETHERITE_BLOCK, BlockItemIds.ANCIENT_DEBRIS).addAllBlockItems(BlockItemIds.COPPER_BLOCK).addAllBlockItems(BlockItemIds.COPPER_BULB).addAllBlockItems(BlockItemIds.CUT_COPPER).addAllBlockItems(BlockItemIds.CHISELED_COPPER);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_FLAT).add(BlockItemIds.TUBE_CORAL_BLOCK, BlockItemIds.BRAIN_CORAL_BLOCK, BlockItemIds.BUBBLE_CORAL_BLOCK, BlockItemIds.FIRE_CORAL_BLOCK, BlockItemIds.HORN_CORAL_BLOCK).add(BlockItemIds.DEAD_TUBE_CORAL_BLOCK, BlockItemIds.DEAD_BRAIN_CORAL_BLOCK, BlockItemIds.DEAD_BUBBLE_CORAL_BLOCK, BlockItemIds.DEAD_FIRE_CORAL_BLOCK, BlockItemIds.DEAD_HORN_CORAL_BLOCK).add(BlockItemIds.SPONGE, BlockItemIds.WET_SPONGE, BlockItemIds.DRIED_KELP_BLOCK).addTag((TagKey) ItemTags.MOSS_BLOCKS).add(BlockItemIds.RESIN_BLOCK, BlockItemIds.RESIN_BRICKS, BlockItemIds.CHISELED_RESIN_BRICKS).add(BlockItemIds.MELON, BlockItemIds.HAY_BLOCK, BlockItemIds.PUMPKIN, BlockItemIds.CARVED_PUMPKIN, BlockItemIds.JACK_O_LANTERN).add(BlockItemIds.OCHRE_FROGLIGHT, BlockItemIds.PEARLESCENT_FROGLIGHT, BlockItemIds.VERDANT_FROGLIGHT);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_LIGHT).addTag(ItemTags.WOOL);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_SLIDING).add(BlockItemIds.PACKED_ICE, BlockItemIds.PACKED_ICE_BRICKS, BlockItemIds.CHISELED_PACKED_ICE, BlockItemIds.SNOW_BLOCK, BlockItemIds.SNOW_BRICKS);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_SLIDING).add(BlockItemIds.BROWN_MUSHROOM_BLOCK, BlockItemIds.RED_MUSHROOM_BLOCK, BlockItemIds.MUSHROOM_STEM, BlockItemIds.MYCELIUM).addTag((TagKey) ItemTags.WART_BLOCKS).add(BlockItemIds.SHROOMLIGHT);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_STICKY).add(BlockItemIds.HONEYCOMB_BLOCK);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_HIGH_RESISTANCE).add(BlockItemIds.SOUL_SAND, BlockItemIds.SOUL_SOIL);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE).add(BlockItemIds.TNT);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_HOT).add(BlockItemIds.MAGMA_BLOCK);
        tag2(ItemTags.SULFUR_CUBE_ARCHETYPE_COLD).add(BlockItemIds.BLUE_ICE);
        tag2(ItemTags.SULFUR_CUBE_SWALLOWABLE).addTag(ItemTags.SULFUR_CUBE_ARCHETYPE_BOUNCY).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_REGULAR).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_FLAT).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_FLAT).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_LIGHT).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_FAST_SLIDING).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_SLIDING).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_STICKY).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_HIGH_RESISTANCE).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_EXPLOSIVE).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_HOT).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_SLOW_BOUNCY).addTag((TagKey) ItemTags.SULFUR_CUBE_ARCHETYPE_COLD);
        tag2(ItemTags.LOOM_DYES).addTag(ItemTags.DYES);
        tag2(ItemTags.LOOM_PATTERNS).add(ItemIds.FLOWER_BANNER_PATTERN, ItemIds.CREEPER_BANNER_PATTERN, ItemIds.SKULL_BANNER_PATTERN, ItemIds.MOJANG_BANNER_PATTERN, ItemIds.GLOBE_BANNER_PATTERN, ItemIds.PIGLIN_BANNER_PATTERN, ItemIds.FLOW_BANNER_PATTERN, ItemIds.GUSTER_BANNER_PATTERN, ItemIds.FIELD_MASONED_BANNER_PATTERN, ItemIds.BORDURE_INDENTED_BANNER_PATTERN);
        tag2(ItemTags.CAT_COLLAR_DYES).addTag(ItemTags.DYES);
        tag2(ItemTags.WOLF_COLLAR_DYES).addTag(ItemTags.DYES);
        tag2(ItemTags.SHEEP_WOOL_DYES).addTag(ItemTags.DYES);
        tag2(ItemTags.DOUSES_CAMPFIRES).addTag(ItemTags.SHOVELS);
        tag2(ItemTags.BREWING_POTION_INPUTS).add(ItemIds.POTION).add((ResourceKey) ItemIds.SPLASH_POTION).add((ResourceKey) ItemIds.LINGERING_POTION).add((ResourceKey) ItemIds.GLASS_BOTTLE);
        tag2(ItemTags.FURNACE_FUEL_BOTTOM_TAKEABLE).add(ItemIds.WATER_BUCKET).add((ResourceKey) ItemIds.BUCKET);
    }
}
