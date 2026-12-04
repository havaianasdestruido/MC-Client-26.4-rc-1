package net.minecraft.data.loot.packs;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.PotatoBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.ShelfMushroomBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.IntLimit;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.DynamicLoot;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/data/loot/packs/VanillaBlockLoot.class */
public class VanillaBlockLoot extends BlockLootSubProvider {
    private static final float[] JUNGLE_LEAVES_SAPLING_CHANGES = {0.025f, 0.027777778f, 0.03125f, 0.041666668f, 0.1f};
    private static final Set<Item> EXPLOSION_RESISTANT = (Set) ImmutableList.builder().add(new Block[]{Blocks.DRAGON_EGG, Blocks.BEACON, Blocks.CONDUIT, Blocks.SKELETON_SKULL, Blocks.WITHER_SKELETON_SKULL, Blocks.PLAYER_HEAD, Blocks.ZOMBIE_HEAD, Blocks.CREEPER_HEAD, Blocks.DRAGON_HEAD, Blocks.PIGLIN_HEAD, Blocks.SHULKER_BOX}).addAll(Blocks.DYED_SHULKER_BOX.asList()).build().stream().map((v0) -> {
        return v0.asItem();
    }).collect(Collectors.toSet());

    public VanillaBlockLoot(final LootTableSubProvider.Context context) {
        super(EXPLOSION_RESISTANT, FeatureFlags.REGISTRY.allFlags(), context);
    }

    @Override // net.minecraft.data.loot.BlockLootSubProvider
    protected void generate() {
        dropSelf(Blocks.GRANITE);
        dropSelf(Blocks.POLISHED_GRANITE);
        dropSelf(Blocks.DIORITE);
        dropSelf(Blocks.POLISHED_DIORITE);
        dropSelf(Blocks.ANDESITE);
        dropSelf(Blocks.POLISHED_ANDESITE);
        dropSelf(Blocks.DIRT);
        dropSelf(Blocks.COARSE_DIRT);
        dropSelf(Blocks.COBBLESTONE);
        dropSelf(Blocks.OAK_PLANKS);
        dropSelf(Blocks.SPRUCE_PLANKS);
        dropSelf(Blocks.BIRCH_PLANKS);
        dropSelf(Blocks.JUNGLE_PLANKS);
        dropSelf(Blocks.ACACIA_PLANKS);
        dropSelf(Blocks.DARK_OAK_PLANKS);
        dropSelf(Blocks.PALE_OAK_PLANKS);
        dropSelf(Blocks.MANGROVE_PLANKS);
        dropSelf(Blocks.POPLAR_PLANKS);
        dropSelf(Blocks.CHERRY_PLANKS);
        dropSelf(Blocks.BAMBOO_PLANKS);
        dropSelf(Blocks.BAMBOO_MOSAIC);
        add(Blocks.DECORATED_POT, this::createDecoratedPotTable);
        dropSelf(Blocks.OAK_SAPLING);
        dropSelf(Blocks.SPRUCE_SAPLING);
        dropSelf(Blocks.BIRCH_SAPLING);
        dropSelf(Blocks.JUNGLE_SAPLING);
        dropSelf(Blocks.ACACIA_SAPLING);
        dropSelf(Blocks.DARK_OAK_SAPLING);
        dropSelf(Blocks.PALE_OAK_SAPLING);
        dropSelf(Blocks.POPLAR_SAPLING);
        dropSelf(Blocks.CHERRY_SAPLING);
        dropSelf(Blocks.SAND);
        add(Blocks.SUSPICIOUS_SAND, noDrop());
        add(Blocks.SUSPICIOUS_GRAVEL, noDrop());
        dropSelf(Blocks.RED_SAND);
        dropSelf(Blocks.OAK_LOG);
        dropSelf(Blocks.SPRUCE_LOG);
        dropSelf(Blocks.BIRCH_LOG);
        dropSelf(Blocks.JUNGLE_LOG);
        dropSelf(Blocks.ACACIA_LOG);
        dropSelf(Blocks.DARK_OAK_LOG);
        dropSelf(Blocks.PALE_OAK_LOG);
        dropSelf(Blocks.POPLAR_LOG);
        dropSelf(Blocks.CHERRY_LOG);
        dropSelf(Blocks.BAMBOO_BLOCK);
        dropSelf(Blocks.STRIPPED_OAK_LOG);
        dropSelf(Blocks.STRIPPED_SPRUCE_LOG);
        dropSelf(Blocks.STRIPPED_BIRCH_LOG);
        dropSelf(Blocks.STRIPPED_JUNGLE_LOG);
        dropSelf(Blocks.STRIPPED_ACACIA_LOG);
        dropSelf(Blocks.STRIPPED_DARK_OAK_LOG);
        dropSelf(Blocks.STRIPPED_PALE_OAK_LOG);
        dropSelf(Blocks.STRIPPED_MANGROVE_LOG);
        dropSelf(Blocks.STRIPPED_POPLAR_LOG);
        dropSelf(Blocks.STRIPPED_CHERRY_LOG);
        dropSelf(Blocks.STRIPPED_BAMBOO_BLOCK);
        dropSelf(Blocks.STRIPPED_WARPED_STEM);
        dropSelf(Blocks.STRIPPED_CRIMSON_STEM);
        dropSelf(Blocks.OAK_WOOD);
        dropSelf(Blocks.SPRUCE_WOOD);
        dropSelf(Blocks.BIRCH_WOOD);
        dropSelf(Blocks.JUNGLE_WOOD);
        dropSelf(Blocks.ACACIA_WOOD);
        dropSelf(Blocks.DARK_OAK_WOOD);
        dropSelf(Blocks.PALE_OAK_WOOD);
        dropSelf(Blocks.MANGROVE_WOOD);
        dropSelf(Blocks.POPLAR_WOOD);
        dropSelf(Blocks.CHERRY_WOOD);
        dropSelf(Blocks.STRIPPED_OAK_WOOD);
        dropSelf(Blocks.STRIPPED_SPRUCE_WOOD);
        dropSelf(Blocks.STRIPPED_BIRCH_WOOD);
        dropSelf(Blocks.STRIPPED_JUNGLE_WOOD);
        dropSelf(Blocks.STRIPPED_ACACIA_WOOD);
        dropSelf(Blocks.STRIPPED_DARK_OAK_WOOD);
        dropSelf(Blocks.STRIPPED_PALE_OAK_WOOD);
        dropSelf(Blocks.STRIPPED_MANGROVE_WOOD);
        dropSelf(Blocks.STRIPPED_POPLAR_WOOD);
        dropSelf(Blocks.STRIPPED_CHERRY_WOOD);
        dropSelf(Blocks.STRIPPED_CRIMSON_HYPHAE);
        dropSelf(Blocks.STRIPPED_WARPED_HYPHAE);
        dropSelf(Blocks.SPONGE);
        dropSelf(Blocks.WET_SPONGE);
        dropSelf(Blocks.LAPIS_BLOCK);
        dropSelf(Blocks.RESIN_BLOCK);
        dropSelf(Blocks.SANDSTONE);
        dropSelf(Blocks.CHISELED_SANDSTONE);
        dropSelf(Blocks.CUT_SANDSTONE);
        dropSelf(Blocks.NOTE_BLOCK);
        dropSelf(Blocks.POWERED_RAIL);
        dropSelf(Blocks.DETECTOR_RAIL);
        dropSelf(Blocks.STICKY_PISTON);
        dropSelf(Blocks.PISTON);
        Blocks.WOOL.forEach(x$0 -> {
            this.dropSelf(x$0);
        });
        Blocks.WOOL_STAIRS.forEach(x$02 -> {
            this.dropSelf(x$02);
        });
        Blocks.WOOL_SLAB.forEach(block -> {
            add(block, x$03 -> {
                return this.createSlabItemTable(x$03);
            });
        });
        dropSelf(Blocks.DANDELION);
        dropSelf(Blocks.GOLDEN_DANDELION);
        dropSelf(Blocks.OPEN_EYEBLOSSOM);
        dropSelf(Blocks.CLOSED_EYEBLOSSOM);
        dropSelf(Blocks.POPPY);
        dropSelf(Blocks.TORCHFLOWER);
        dropSelf(Blocks.BLUE_ORCHID);
        dropSelf(Blocks.ALLIUM);
        dropSelf(Blocks.AZURE_BLUET);
        dropSelf(Blocks.RED_TULIP);
        dropSelf(Blocks.ORANGE_TULIP);
        dropSelf(Blocks.WHITE_TULIP);
        dropSelf(Blocks.PINK_TULIP);
        dropSelf(Blocks.OXEYE_DAISY);
        dropSelf(Blocks.CORNFLOWER);
        dropSelf(Blocks.WITHER_ROSE);
        dropSelf(Blocks.LILY_OF_THE_VALLEY);
        dropSelf(Blocks.BROWN_MUSHROOM);
        dropSelf(Blocks.RED_MUSHROOM);
        dropSelf(Blocks.GOLD_BLOCK);
        dropSelf(Blocks.IRON_BLOCK);
        dropSelf(Blocks.BRICKS);
        dropSelf(Blocks.MOSSY_COBBLESTONE);
        dropSelf(Blocks.OBSIDIAN);
        dropSelf(Blocks.CRYING_OBSIDIAN);
        dropSelf(Blocks.TORCH);
        dropSelf(Blocks.OAK_STAIRS);
        dropSelf(Blocks.MANGROVE_STAIRS);
        dropSelf(Blocks.BAMBOO_STAIRS);
        dropSelf(Blocks.BAMBOO_MOSAIC_STAIRS);
        dropSelf(Blocks.REDSTONE_WIRE);
        dropSelf(Blocks.DIAMOND_BLOCK);
        dropSelf(Blocks.CRAFTING_TABLE);
        dropSelf(Blocks.OAK_SIGN);
        dropSelf(Blocks.SPRUCE_SIGN);
        dropSelf(Blocks.BIRCH_SIGN);
        dropSelf(Blocks.ACACIA_SIGN);
        dropSelf(Blocks.JUNGLE_SIGN);
        dropSelf(Blocks.DARK_OAK_SIGN);
        dropSelf(Blocks.PALE_OAK_SIGN);
        dropSelf(Blocks.MANGROVE_SIGN);
        dropSelf(Blocks.POPLAR_SIGN);
        dropSelf(Blocks.CHERRY_SIGN);
        dropSelf(Blocks.BAMBOO_SIGN);
        dropSelf(Blocks.OAK_HANGING_SIGN);
        dropSelf(Blocks.SPRUCE_HANGING_SIGN);
        dropSelf(Blocks.BIRCH_HANGING_SIGN);
        dropSelf(Blocks.ACACIA_HANGING_SIGN);
        dropSelf(Blocks.CHERRY_HANGING_SIGN);
        dropSelf(Blocks.JUNGLE_HANGING_SIGN);
        dropSelf(Blocks.DARK_OAK_HANGING_SIGN);
        dropSelf(Blocks.PALE_OAK_HANGING_SIGN);
        dropSelf(Blocks.MANGROVE_HANGING_SIGN);
        dropSelf(Blocks.POPLAR_HANGING_SIGN);
        dropSelf(Blocks.CRIMSON_HANGING_SIGN);
        dropSelf(Blocks.WARPED_HANGING_SIGN);
        dropSelf(Blocks.BAMBOO_HANGING_SIGN);
        dropSelf(Blocks.LADDER);
        dropSelf(Blocks.RAIL);
        dropSelf(Blocks.COBBLESTONE_STAIRS);
        dropSelf(Blocks.LEVER);
        dropSelf(Blocks.STONE_PRESSURE_PLATE);
        dropSelf(Blocks.OAK_PRESSURE_PLATE);
        dropSelf(Blocks.SPRUCE_PRESSURE_PLATE);
        dropSelf(Blocks.BIRCH_PRESSURE_PLATE);
        dropSelf(Blocks.JUNGLE_PRESSURE_PLATE);
        dropSelf(Blocks.ACACIA_PRESSURE_PLATE);
        dropSelf(Blocks.DARK_OAK_PRESSURE_PLATE);
        dropSelf(Blocks.PALE_OAK_PRESSURE_PLATE);
        dropSelf(Blocks.MANGROVE_PRESSURE_PLATE);
        dropSelf(Blocks.POPLAR_PRESSURE_PLATE);
        dropSelf(Blocks.CHERRY_PRESSURE_PLATE);
        dropSelf(Blocks.BAMBOO_PRESSURE_PLATE);
        dropSelf(Blocks.REDSTONE_TORCH);
        dropSelf(Blocks.STONE_BUTTON);
        dropSelf(Blocks.CACTUS);
        dropSelf(Blocks.SUGAR_CANE);
        dropSelf(Blocks.JUKEBOX);
        dropSelf(Blocks.OAK_FENCE);
        dropSelf(Blocks.MANGROVE_FENCE);
        dropSelf(Blocks.BAMBOO_FENCE);
        dropSelf(Blocks.PUMPKIN);
        dropSelf(Blocks.NETHERRACK);
        dropSelf(Blocks.SOUL_SAND);
        dropSelf(Blocks.SOUL_SOIL);
        dropSelf(Blocks.BASALT);
        dropSelf(Blocks.POLISHED_BASALT);
        dropSelf(Blocks.SMOOTH_BASALT);
        dropSelf(Blocks.SOUL_TORCH);
        dropSelf(Blocks.COPPER_TORCH);
        dropSelf(Blocks.CARVED_PUMPKIN);
        dropSelf(Blocks.JACK_O_LANTERN);
        dropSelf(Blocks.REPEATER);
        dropSelf(Blocks.OAK_TRAPDOOR);
        dropSelf(Blocks.SPRUCE_TRAPDOOR);
        dropSelf(Blocks.BIRCH_TRAPDOOR);
        dropSelf(Blocks.JUNGLE_TRAPDOOR);
        dropSelf(Blocks.ACACIA_TRAPDOOR);
        dropSelf(Blocks.DARK_OAK_TRAPDOOR);
        dropSelf(Blocks.PALE_OAK_TRAPDOOR);
        dropSelf(Blocks.MANGROVE_TRAPDOOR);
        dropSelf(Blocks.POPLAR_TRAPDOOR);
        dropSelf(Blocks.CHERRY_TRAPDOOR);
        dropSelf(Blocks.BAMBOO_TRAPDOOR);
        Blocks.COPPER_TRAPDOOR.forEach(x$03 -> {
            this.dropSelf(x$03);
        });
        dropSelf(Blocks.STONE_BRICKS);
        dropSelf(Blocks.MOSSY_STONE_BRICKS);
        dropSelf(Blocks.CRACKED_STONE_BRICKS);
        dropSelf(Blocks.CHISELED_STONE_BRICKS);
        dropSelf(Blocks.IRON_BARS);
        Blocks.COPPER_BARS.forEach(x$04 -> {
            this.dropSelf(x$04);
        });
        dropSelf(Blocks.OAK_FENCE_GATE);
        dropSelf(Blocks.MANGROVE_FENCE_GATE);
        dropSelf(Blocks.BAMBOO_FENCE_GATE);
        dropSelf(Blocks.BRICK_STAIRS);
        dropSelf(Blocks.STONE_BRICK_STAIRS);
        dropSelf(Blocks.LILY_PAD);
        dropSelf(Blocks.RESIN_BRICKS);
        dropSelf(Blocks.RESIN_BRICK_WALL);
        dropSelf(Blocks.RESIN_BRICK_STAIRS);
        dropSelf(Blocks.CHISELED_RESIN_BRICKS);
        dropSelf(Blocks.NETHER_BRICKS);
        dropSelf(Blocks.NETHER_BRICK_FENCE);
        dropSelf(Blocks.NETHER_BRICK_STAIRS);
        dropSelf(Blocks.CAULDRON);
        dropSelf(Blocks.END_STONE);
        dropSelf(Blocks.REDSTONE_LAMP);
        dropSelf(Blocks.SANDSTONE_STAIRS);
        dropSelf(Blocks.TRIPWIRE_HOOK);
        dropSelf(Blocks.EMERALD_BLOCK);
        dropSelf(Blocks.SPRUCE_STAIRS);
        dropSelf(Blocks.BIRCH_STAIRS);
        dropSelf(Blocks.JUNGLE_STAIRS);
        dropSelf(Blocks.COBBLESTONE_WALL);
        dropSelf(Blocks.MOSSY_COBBLESTONE_WALL);
        dropSelf(Blocks.FLOWER_POT);
        dropSelf(Blocks.OAK_BUTTON);
        dropSelf(Blocks.SPRUCE_BUTTON);
        dropSelf(Blocks.BIRCH_BUTTON);
        dropSelf(Blocks.JUNGLE_BUTTON);
        dropSelf(Blocks.ACACIA_BUTTON);
        dropSelf(Blocks.DARK_OAK_BUTTON);
        dropSelf(Blocks.PALE_OAK_BUTTON);
        dropSelf(Blocks.MANGROVE_BUTTON);
        dropSelf(Blocks.POPLAR_BUTTON);
        dropSelf(Blocks.CHERRY_BUTTON);
        dropSelf(Blocks.BAMBOO_BUTTON);
        dropSelf(Blocks.ANVIL);
        dropSelf(Blocks.CHIPPED_ANVIL);
        dropSelf(Blocks.DAMAGED_ANVIL);
        dropSelf(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
        dropSelf(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        dropSelf(Blocks.COMPARATOR);
        dropSelf(Blocks.DAYLIGHT_DETECTOR);
        dropSelf(Blocks.REDSTONE_BLOCK);
        dropSelf(Blocks.QUARTZ_BLOCK);
        dropSelf(Blocks.CHISELED_QUARTZ_BLOCK);
        dropSelf(Blocks.QUARTZ_PILLAR);
        dropSelf(Blocks.QUARTZ_STAIRS);
        dropSelf(Blocks.ACTIVATOR_RAIL);
        Blocks.DYED_TERRACOTTA.forEach(x$05 -> {
            this.dropSelf(x$05);
        });
        dropSelf(Blocks.ACACIA_STAIRS);
        dropSelf(Blocks.DARK_OAK_STAIRS);
        dropSelf(Blocks.PALE_OAK_STAIRS);
        dropSelf(Blocks.POPLAR_STAIRS);
        dropSelf(Blocks.CHERRY_STAIRS);
        dropSelf(Blocks.SLIME_BLOCK);
        dropSelf(Blocks.IRON_TRAPDOOR);
        dropSelf(Blocks.PRISMARINE);
        dropSelf(Blocks.PRISMARINE_BRICKS);
        dropSelf(Blocks.DARK_PRISMARINE);
        dropSelf(Blocks.PRISMARINE_STAIRS);
        dropSelf(Blocks.PRISMARINE_BRICK_STAIRS);
        dropSelf(Blocks.DARK_PRISMARINE_STAIRS);
        dropSelf(Blocks.HAY_BLOCK);
        Blocks.CARPET.forEach(x$06 -> {
            this.dropSelf(x$06);
        });
        dropSelf(Blocks.TERRACOTTA);
        dropSelf(Blocks.COAL_BLOCK);
        dropSelf(Blocks.RED_SANDSTONE);
        dropSelf(Blocks.CHISELED_RED_SANDSTONE);
        dropSelf(Blocks.CUT_RED_SANDSTONE);
        dropSelf(Blocks.RED_SANDSTONE_STAIRS);
        dropSelf(Blocks.SMOOTH_STONE);
        dropSelf(Blocks.SMOOTH_SANDSTONE);
        dropSelf(Blocks.SMOOTH_QUARTZ);
        dropSelf(Blocks.SMOOTH_RED_SANDSTONE);
        dropSelf(Blocks.SPRUCE_FENCE_GATE);
        dropSelf(Blocks.BIRCH_FENCE_GATE);
        dropSelf(Blocks.JUNGLE_FENCE_GATE);
        dropSelf(Blocks.ACACIA_FENCE_GATE);
        dropSelf(Blocks.DARK_OAK_FENCE_GATE);
        dropSelf(Blocks.PALE_OAK_FENCE_GATE);
        dropSelf(Blocks.POPLAR_FENCE_GATE);
        dropSelf(Blocks.CHERRY_FENCE_GATE);
        dropSelf(Blocks.SPRUCE_FENCE);
        dropSelf(Blocks.BIRCH_FENCE);
        dropSelf(Blocks.JUNGLE_FENCE);
        dropSelf(Blocks.ACACIA_FENCE);
        dropSelf(Blocks.DARK_OAK_FENCE);
        dropSelf(Blocks.PALE_OAK_FENCE);
        dropSelf(Blocks.POPLAR_FENCE);
        dropSelf(Blocks.CHERRY_FENCE);
        dropSelf(Blocks.END_ROD);
        dropSelf(Blocks.PURPUR_BLOCK);
        dropSelf(Blocks.PURPUR_PILLAR);
        dropSelf(Blocks.PURPUR_STAIRS);
        dropSelf(Blocks.END_STONE_BRICKS);
        dropSelf(Blocks.MAGMA_BLOCK);
        dropSelf(Blocks.NETHER_WART_BLOCK);
        dropSelf(Blocks.RED_NETHER_BRICKS);
        dropSelf(Blocks.BONE_BLOCK);
        dropSelf(Blocks.OBSERVER);
        dropSelf(Blocks.TARGET);
        Blocks.GLAZED_TERRACOTTA.forEach(x$07 -> {
            this.dropSelf(x$07);
        });
        Blocks.CONCRETE.forEach(x$08 -> {
            this.dropSelf(x$08);
        });
        Blocks.CONCRETE_STAIRS.forEach(x$09 -> {
            this.dropSelf(x$09);
        });
        Blocks.CONCRETE_SLAB.forEach(block2 -> {
            add(block2, x$010 -> {
                return this.createSlabItemTable(x$010);
            });
        });
        Blocks.CONCRETE_POWDER.forEach(x$010 -> {
            this.dropSelf(x$010);
        });
        dropSelf(Blocks.KELP);
        dropSelf(Blocks.DRIED_KELP_BLOCK);
        dropSelf(Blocks.DEAD_TUBE_CORAL_BLOCK);
        dropSelf(Blocks.DEAD_BRAIN_CORAL_BLOCK);
        dropSelf(Blocks.DEAD_BUBBLE_CORAL_BLOCK);
        dropSelf(Blocks.DEAD_FIRE_CORAL_BLOCK);
        dropSelf(Blocks.DEAD_HORN_CORAL_BLOCK);
        dropSelf(Blocks.CONDUIT);
        dropSelf(Blocks.DRAGON_EGG);
        dropSelf(Blocks.BAMBOO);
        dropSelf(Blocks.POLISHED_GRANITE_STAIRS);
        dropSelf(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
        dropSelf(Blocks.MOSSY_STONE_BRICK_STAIRS);
        dropSelf(Blocks.POLISHED_DIORITE_STAIRS);
        dropSelf(Blocks.MOSSY_COBBLESTONE_STAIRS);
        dropSelf(Blocks.END_STONE_BRICK_STAIRS);
        dropSelf(Blocks.STONE_STAIRS);
        dropSelf(Blocks.SMOOTH_SANDSTONE_STAIRS);
        dropSelf(Blocks.SMOOTH_QUARTZ_STAIRS);
        dropSelf(Blocks.GRANITE_STAIRS);
        dropSelf(Blocks.ANDESITE_STAIRS);
        dropSelf(Blocks.RED_NETHER_BRICK_STAIRS);
        dropSelf(Blocks.POLISHED_ANDESITE_STAIRS);
        dropSelf(Blocks.DIORITE_STAIRS);
        dropSelf(Blocks.BRICK_WALL);
        dropSelf(Blocks.PRISMARINE_WALL);
        dropSelf(Blocks.RED_SANDSTONE_WALL);
        dropSelf(Blocks.MOSSY_STONE_BRICK_WALL);
        dropSelf(Blocks.GRANITE_WALL);
        dropSelf(Blocks.STONE_BRICK_WALL);
        dropSelf(Blocks.NETHER_BRICK_WALL);
        dropSelf(Blocks.ANDESITE_WALL);
        dropSelf(Blocks.RED_NETHER_BRICK_WALL);
        dropSelf(Blocks.SANDSTONE_WALL);
        dropSelf(Blocks.END_STONE_BRICK_WALL);
        dropSelf(Blocks.DIORITE_WALL);
        dropSelf(Blocks.MUD_BRICK_WALL);
        dropSelf(Blocks.LOOM);
        dropSelf(Blocks.SCAFFOLDING);
        dropSelf(Blocks.HONEY_BLOCK);
        dropSelf(Blocks.HONEYCOMB_BLOCK);
        dropSelf(Blocks.RESPAWN_ANCHOR);
        dropSelf(Blocks.LODESTONE);
        dropSelf(Blocks.WARPED_STEM);
        dropSelf(Blocks.WARPED_HYPHAE);
        dropSelf(Blocks.WARPED_FUNGUS);
        dropSelf(Blocks.WARPED_WART_BLOCK);
        dropSelf(Blocks.CRIMSON_STEM);
        dropSelf(Blocks.CRIMSON_HYPHAE);
        dropSelf(Blocks.CRIMSON_FUNGUS);
        dropSelf(Blocks.SHROOMLIGHT);
        dropSelf(Blocks.CRIMSON_PLANKS);
        dropSelf(Blocks.WARPED_PLANKS);
        dropSelf(Blocks.WARPED_PRESSURE_PLATE);
        dropSelf(Blocks.WARPED_FENCE);
        dropSelf(Blocks.WARPED_TRAPDOOR);
        dropSelf(Blocks.WARPED_FENCE_GATE);
        dropSelf(Blocks.WARPED_STAIRS);
        dropSelf(Blocks.WARPED_BUTTON);
        dropSelf(Blocks.WARPED_SIGN);
        dropSelf(Blocks.CRIMSON_PRESSURE_PLATE);
        dropSelf(Blocks.CRIMSON_FENCE);
        dropSelf(Blocks.CRIMSON_TRAPDOOR);
        dropSelf(Blocks.CRIMSON_FENCE_GATE);
        dropSelf(Blocks.CRIMSON_STAIRS);
        dropSelf(Blocks.CRIMSON_BUTTON);
        dropSelf(Blocks.CRIMSON_SIGN);
        dropSelf(Blocks.NETHERITE_BLOCK);
        dropSelf(Blocks.ANCIENT_DEBRIS);
        dropSelf(Blocks.BLACKSTONE);
        dropSelf(Blocks.POLISHED_BLACKSTONE_BRICKS);
        dropSelf(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
        dropSelf(Blocks.BLACKSTONE_STAIRS);
        dropSelf(Blocks.BLACKSTONE_WALL);
        dropSelf(Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
        dropSelf(Blocks.CHISELED_POLISHED_BLACKSTONE);
        dropSelf(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
        dropSelf(Blocks.POLISHED_BLACKSTONE);
        dropSelf(Blocks.POLISHED_BLACKSTONE_STAIRS);
        dropSelf(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE);
        dropSelf(Blocks.POLISHED_BLACKSTONE_BUTTON);
        dropSelf(Blocks.POLISHED_BLACKSTONE_WALL);
        dropSelf(Blocks.CHISELED_NETHER_BRICKS);
        dropSelf(Blocks.CRACKED_NETHER_BRICKS);
        dropSelf(Blocks.QUARTZ_BRICKS);
        dropSelf(Blocks.IRON_CHAIN);
        Blocks.COPPER_CHAIN.forEach(x$011 -> {
            this.dropSelf(x$011);
        });
        dropSelf(Blocks.WARPED_ROOTS);
        dropSelf(Blocks.CRIMSON_ROOTS);
        dropSelf(Blocks.MUD_BRICKS);
        dropSelf(Blocks.MUDDY_MANGROVE_ROOTS);
        dropSelf(Blocks.MUD_BRICK_STAIRS);
        dropSelf(Blocks.AMETHYST_BLOCK);
        dropSelf(Blocks.CALCITE);
        dropSelf(Blocks.CALCITE_PILLAR);
        add(Blocks.CALCITE_SLAB, x$012 -> {
            return this.createSlabItemTable(x$012);
        });
        dropSelf(Blocks.CALCITE_STAIRS);
        dropSelf(Blocks.CALCITE_WALL);
        dropSelf(Blocks.POLISHED_CALCITE);
        add(Blocks.POLISHED_CALCITE_SLAB, x$013 -> {
            return this.createSlabItemTable(x$013);
        });
        dropSelf(Blocks.POLISHED_CALCITE_STAIRS);
        dropSelf(Blocks.POLISHED_CALCITE_WALL);
        dropSelf(Blocks.POLISHED_CALCITE_BRICKS);
        add(Blocks.POLISHED_CALCITE_BRICK_SLAB, x$014 -> {
            return this.createSlabItemTable(x$014);
        });
        dropSelf(Blocks.POLISHED_CALCITE_BRICK_STAIRS);
        dropSelf(Blocks.POLISHED_CALCITE_BRICK_WALL);
        dropSelf(Blocks.TUFF);
        dropSelf(Blocks.TINTED_GLASS);
        dropWhenSilkTouch(Blocks.SCULK_SENSOR);
        dropWhenSilkTouch(Blocks.CALIBRATED_SCULK_SENSOR);
        dropWhenSilkTouch(Blocks.SCULK);
        dropWhenSilkTouch(Blocks.SCULK_CATALYST);
        add(Blocks.SCULK_VEIN, block3 -> {
            return createMultifaceBlockDrops(block3, hasSilkTouch());
        });
        dropWhenSilkTouch(Blocks.SCULK_SHRIEKER);
        dropSelf(Blocks.CHISELED_SOULSHALE);
        dropWhenSilkTouch(Blocks.CHISELED_BOOKSHELF);
        Blocks.COPPER_BLOCK.forEach(x$015 -> {
            this.dropSelf(x$015);
        });
        Blocks.CUT_COPPER.forEach(x$016 -> {
            this.dropSelf(x$016);
        });
        Blocks.CUT_COPPER_STAIRS.forEach(x$017 -> {
            this.dropSelf(x$017);
        });
        Blocks.LIGHTNING_ROD.forEach(x$018 -> {
            this.dropSelf(x$018);
        });
        dropSelf(Blocks.ICICLE);
        dropSelf(Blocks.ICE_CRYSTAL);
        dropSelf(Blocks.POINTED_DRIPSTONE);
        dropSelf(Blocks.SULFUR_SPIKE);
        dropSelf(Blocks.DRIPSTONE_BLOCK);
        dropSelf(Blocks.SPORE_BLOSSOM);
        dropSelf(Blocks.FLOWERING_AZALEA);
        dropSelf(Blocks.AZALEA);
        dropSelf(Blocks.MOSS_CARPET);
        add(Blocks.PINK_PETALS, createSegmentedBlockDrops(Blocks.PINK_PETALS));
        add(Blocks.WILDFLOWERS, createSegmentedBlockDrops(Blocks.WILDFLOWERS));
        add(Blocks.LEAF_LITTER, createSegmentedBlockDrops(Blocks.LEAF_LITTER));
        dropSelf(Blocks.BIG_DRIPLEAF);
        dropSelf(Blocks.MOSS_BLOCK);
        add(Blocks.PALE_MOSS_CARPET, x$019 -> {
            return this.createMossyCarpetBlockDrops(x$019);
        });
        add(Blocks.PALE_HANGING_MOSS, x$020 -> {
            return this.createShearsOrSilkTouchOnlyDrop(x$020);
        });
        dropSelf(Blocks.PALE_MOSS_BLOCK);
        dropSelf(Blocks.ROOTED_DIRT);
        dropSelf(Blocks.COBBLED_DEEPSLATE);
        dropSelf(Blocks.COBBLED_DEEPSLATE_STAIRS);
        dropSelf(Blocks.COBBLED_DEEPSLATE_WALL);
        dropSelf(Blocks.POLISHED_DEEPSLATE);
        dropSelf(Blocks.POLISHED_DEEPSLATE_STAIRS);
        dropSelf(Blocks.POLISHED_DEEPSLATE_WALL);
        dropSelf(Blocks.DEEPSLATE_TILES);
        dropSelf(Blocks.DEEPSLATE_TILE_STAIRS);
        dropSelf(Blocks.DEEPSLATE_TILE_WALL);
        dropSelf(Blocks.DEEPSLATE_BRICKS);
        dropSelf(Blocks.DEEPSLATE_BRICK_STAIRS);
        dropSelf(Blocks.DEEPSLATE_BRICK_WALL);
        dropSelf(Blocks.CHISELED_DEEPSLATE);
        dropSelf(Blocks.CRACKED_DEEPSLATE_BRICKS);
        dropSelf(Blocks.CRACKED_DEEPSLATE_TILES);
        dropSelf(Blocks.RAW_IRON_BLOCK);
        dropSelf(Blocks.RAW_COPPER_BLOCK);
        dropSelf(Blocks.RAW_GOLD_BLOCK);
        dropSelf(Blocks.OCHRE_FROGLIGHT);
        dropSelf(Blocks.VERDANT_FROGLIGHT);
        dropSelf(Blocks.PEARLESCENT_FROGLIGHT);
        dropSelf(Blocks.MANGROVE_ROOTS);
        dropSelf(Blocks.MANGROVE_LOG);
        dropSelf(Blocks.MUD);
        dropSelf(Blocks.PACKED_MUD);
        dropSelf(Blocks.CRAFTER);
        dropSelf(Blocks.CHISELED_TUFF);
        dropSelf(Blocks.TUFF_STAIRS);
        dropSelf(Blocks.TUFF_WALL);
        dropSelf(Blocks.POLISHED_TUFF);
        dropSelf(Blocks.POLISHED_TUFF_STAIRS);
        dropSelf(Blocks.POLISHED_TUFF_WALL);
        dropSelf(Blocks.TUFF_BRICKS);
        dropSelf(Blocks.TUFF_BRICK_STAIRS);
        dropSelf(Blocks.TUFF_BRICK_WALL);
        dropSelf(Blocks.CHISELED_TUFF_BRICKS);
        add(Blocks.TUFF_SLAB, x$021 -> {
            return this.createSlabItemTable(x$021);
        });
        add(Blocks.TUFF_BRICK_SLAB, x$022 -> {
            return this.createSlabItemTable(x$022);
        });
        add(Blocks.POLISHED_TUFF_SLAB, x$023 -> {
            return this.createSlabItemTable(x$023);
        });
        dropSelf(Blocks.SULFUR);
        dropSelf(Blocks.POTENT_SULFUR);
        dropSelf(Blocks.SULFUR_STAIRS);
        add(Blocks.SULFUR_SLAB, x$024 -> {
            return this.createSlabItemTable(x$024);
        });
        dropSelf(Blocks.SULFUR_WALL);
        dropSelf(Blocks.CHISELED_SULFUR);
        dropSelf(Blocks.POLISHED_SULFUR);
        dropSelf(Blocks.POLISHED_SULFUR_STAIRS);
        add(Blocks.POLISHED_SULFUR_SLAB, x$025 -> {
            return this.createSlabItemTable(x$025);
        });
        dropSelf(Blocks.POLISHED_SULFUR_WALL);
        dropSelf(Blocks.SULFUR_BRICKS);
        dropSelf(Blocks.SULFUR_BRICK_STAIRS);
        add(Blocks.SULFUR_BRICK_SLAB, x$026 -> {
            return this.createSlabItemTable(x$026);
        });
        dropSelf(Blocks.SULFUR_BRICK_WALL);
        dropSelf(Blocks.CINNABAR);
        dropSelf(Blocks.CINNABAR_STAIRS);
        add(Blocks.CINNABAR_SLAB, x$027 -> {
            return this.createSlabItemTable(x$027);
        });
        dropSelf(Blocks.CINNABAR_WALL);
        dropSelf(Blocks.CHISELED_CINNABAR);
        dropSelf(Blocks.POLISHED_CINNABAR);
        dropSelf(Blocks.POLISHED_CINNABAR_STAIRS);
        add(Blocks.POLISHED_CINNABAR_SLAB, x$028 -> {
            return this.createSlabItemTable(x$028);
        });
        dropSelf(Blocks.POLISHED_CINNABAR_WALL);
        dropSelf(Blocks.CINNABAR_BRICKS);
        dropSelf(Blocks.CINNABAR_BRICK_STAIRS);
        add(Blocks.CINNABAR_BRICK_SLAB, x$029 -> {
            return this.createSlabItemTable(x$029);
        });
        dropSelf(Blocks.CINNABAR_BRICK_WALL);
        Blocks.CHISELED_COPPER.forEach(x$030 -> {
            this.dropSelf(x$030);
        });
        Blocks.COPPER_GRATE.forEach(x$031 -> {
            this.dropSelf(x$031);
        });
        Blocks.COPPER_BULB.forEach(x$032 -> {
            this.dropSelf(x$032);
        });
        Blocks.COPPER_GOLEM_STATUE.forEach(block4 -> {
            add(block4, createCopperGolemStatueBlock(block4));
        });
        dropSelf(Blocks.HEAVY_CORE);
        dropSelf(Blocks.FIREFLY_BUSH);
        dropSelf(Blocks.RED_SHRUB);
        dropSelf(Blocks.CACTUS_FLOWER);
        dropSelf(Blocks.PACKED_ICE_BRICKS);
        add(Blocks.PACKED_ICE_BRICK_SLAB, x$033 -> {
            return this.createSlabItemTable(x$033);
        });
        dropSelf(Blocks.PACKED_ICE_BRICK_STAIRS);
        dropSelf(Blocks.PACKED_ICE_BRICK_WALL);
        dropSelf(Blocks.CHISELED_PACKED_ICE);
        dropSelf(Blocks.SNOW_BRICKS);
        add(Blocks.SNOW_BRICK_SLAB, x$034 -> {
            return this.createSlabItemTable(x$034);
        });
        dropSelf(Blocks.SNOW_BRICK_STAIRS);
        dropSelf(Blocks.SNOW_BRICK_WALL);
        dropOther(Blocks.FARMLAND, Blocks.DIRT);
        dropOther(Blocks.TRIPWIRE, Items.STRING);
        dropOther(Blocks.DIRT_PATH, Blocks.DIRT);
        dropOther(Blocks.KELP_PLANT, Blocks.KELP);
        dropOther(Blocks.BAMBOO_SAPLING, Blocks.BAMBOO);
        dropOther(Blocks.WATER_CAULDRON, Blocks.CAULDRON);
        dropOther(Blocks.LAVA_CAULDRON, Blocks.CAULDRON);
        dropOther(Blocks.POWDER_SNOW_CAULDRON, Blocks.CAULDRON);
        dropOther(Blocks.BIG_DRIPLEAF_STEM, Blocks.BIG_DRIPLEAF);
        add(Blocks.STONE, block5 -> {
            return createSingleItemTableWithSilkTouch(block5, Blocks.COBBLESTONE);
        });
        add(Blocks.DEEPSLATE, block6 -> {
            return createSingleItemTableWithSilkTouch(block6, Blocks.COBBLED_DEEPSLATE);
        });
        add(Blocks.GRASS_BLOCK, block7 -> {
            return createSingleItemTableWithSilkTouch(block7, Blocks.DIRT);
        });
        add(Blocks.PODZOL, block8 -> {
            return createSingleItemTableWithSilkTouch(block8, Blocks.DIRT);
        });
        add(Blocks.MYCELIUM, block9 -> {
            return createSingleItemTableWithSilkTouch(block9, Blocks.DIRT);
        });
        add(Blocks.TUBE_CORAL_BLOCK, block10 -> {
            return createSingleItemTableWithSilkTouch(block10, Blocks.DEAD_TUBE_CORAL_BLOCK);
        });
        add(Blocks.BRAIN_CORAL_BLOCK, block11 -> {
            return createSingleItemTableWithSilkTouch(block11, Blocks.DEAD_BRAIN_CORAL_BLOCK);
        });
        add(Blocks.BUBBLE_CORAL_BLOCK, block12 -> {
            return createSingleItemTableWithSilkTouch(block12, Blocks.DEAD_BUBBLE_CORAL_BLOCK);
        });
        add(Blocks.FIRE_CORAL_BLOCK, block13 -> {
            return createSingleItemTableWithSilkTouch(block13, Blocks.DEAD_FIRE_CORAL_BLOCK);
        });
        add(Blocks.HORN_CORAL_BLOCK, block14 -> {
            return createSingleItemTableWithSilkTouch(block14, Blocks.DEAD_HORN_CORAL_BLOCK);
        });
        add(Blocks.CRIMSON_NYLIUM, block15 -> {
            return createSingleItemTableWithSilkTouch(block15, Blocks.NETHERRACK);
        });
        add(Blocks.WARPED_NYLIUM, block16 -> {
            return createSingleItemTableWithSilkTouch(block16, Blocks.NETHERRACK);
        });
        add(Blocks.BOOKSHELF, block17 -> {
            return createSingleItemTableWithSilkTouch(block17, Items.BOOK, ContextIntProviders.exactly(3));
        });
        add(Blocks.CLAY, block18 -> {
            return createSingleItemTableWithSilkTouch(block18, Items.CLAY_BALL, ContextIntProviders.exactly(4));
        });
        add(Blocks.ENDER_CHEST, block19 -> {
            return createSingleItemTableWithSilkTouch(block19, Blocks.OBSIDIAN, ContextIntProviders.exactly(8));
        });
        add(Blocks.SNOW_BLOCK, block20 -> {
            return createSingleItemTableWithSilkTouch(block20, Items.SNOWBALL, ContextIntProviders.exactly(4));
        });
        add(Blocks.CHORUS_PLANT, createSingleItemTable(Items.CHORUS_FRUIT, ContextIntProviders.between(0, 1)));
        dropPottedContents(Blocks.POTTED_OAK_SAPLING);
        dropPottedContents(Blocks.POTTED_SPRUCE_SAPLING);
        dropPottedContents(Blocks.POTTED_BIRCH_SAPLING);
        dropPottedContents(Blocks.POTTED_JUNGLE_SAPLING);
        dropPottedContents(Blocks.POTTED_ACACIA_SAPLING);
        dropPottedContents(Blocks.POTTED_DARK_OAK_SAPLING);
        dropPottedContents(Blocks.POTTED_PALE_OAK_SAPLING);
        dropPottedContents(Blocks.POTTED_POPLAR_SAPLING);
        dropPottedContents(Blocks.POTTED_MANGROVE_PROPAGULE);
        dropPottedContents(Blocks.POTTED_CHERRY_SAPLING);
        dropPottedContents(Blocks.POTTED_FERN);
        dropPottedContents(Blocks.POTTED_DANDELION);
        dropPottedContents(Blocks.POTTED_GOLDEN_DANDELION);
        dropPottedContents(Blocks.POTTED_POPPY);
        dropPottedContents(Blocks.POTTED_OPEN_EYEBLOSSOM);
        dropPottedContents(Blocks.POTTED_CLOSED_EYEBLOSSOM);
        dropPottedContents(Blocks.POTTED_BLUE_ORCHID);
        dropPottedContents(Blocks.POTTED_ALLIUM);
        dropPottedContents(Blocks.POTTED_AZURE_BLUET);
        dropPottedContents(Blocks.POTTED_RED_TULIP);
        dropPottedContents(Blocks.POTTED_ORANGE_TULIP);
        dropPottedContents(Blocks.POTTED_WHITE_TULIP);
        dropPottedContents(Blocks.POTTED_PINK_TULIP);
        dropPottedContents(Blocks.POTTED_OXEYE_DAISY);
        dropPottedContents(Blocks.POTTED_CORNFLOWER);
        dropPottedContents(Blocks.POTTED_LILY_OF_THE_VALLEY);
        dropPottedContents(Blocks.POTTED_WITHER_ROSE);
        dropPottedContents(Blocks.POTTED_RED_MUSHROOM);
        dropPottedContents(Blocks.POTTED_BROWN_MUSHROOM);
        dropPottedContents(Blocks.POTTED_DEAD_BUSH);
        dropPottedContents(Blocks.POTTED_CACTUS);
        dropPottedContents(Blocks.POTTED_BAMBOO);
        dropPottedContents(Blocks.POTTED_CRIMSON_FUNGUS);
        dropPottedContents(Blocks.POTTED_WARPED_FUNGUS);
        dropPottedContents(Blocks.POTTED_CRIMSON_ROOTS);
        dropPottedContents(Blocks.POTTED_WARPED_ROOTS);
        dropPottedContents(Blocks.POTTED_AZALEA);
        dropPottedContents(Blocks.POTTED_FLOWERING_AZALEA);
        dropPottedContents(Blocks.POTTED_TORCHFLOWER);
        add(Blocks.OAK_SLAB, x$035 -> {
            return this.createSlabItemTable(x$035);
        });
        add(Blocks.PETRIFIED_OAK_SLAB, x$036 -> {
            return this.createSlabItemTable(x$036);
        });
        add(Blocks.SPRUCE_SLAB, x$037 -> {
            return this.createSlabItemTable(x$037);
        });
        add(Blocks.BIRCH_SLAB, x$038 -> {
            return this.createSlabItemTable(x$038);
        });
        add(Blocks.JUNGLE_SLAB, x$039 -> {
            return this.createSlabItemTable(x$039);
        });
        add(Blocks.ACACIA_SLAB, x$040 -> {
            return this.createSlabItemTable(x$040);
        });
        add(Blocks.DARK_OAK_SLAB, x$041 -> {
            return this.createSlabItemTable(x$041);
        });
        add(Blocks.PALE_OAK_SLAB, x$042 -> {
            return this.createSlabItemTable(x$042);
        });
        add(Blocks.MANGROVE_SLAB, x$043 -> {
            return this.createSlabItemTable(x$043);
        });
        add(Blocks.POPLAR_SLAB, x$044 -> {
            return this.createSlabItemTable(x$044);
        });
        add(Blocks.CHERRY_SLAB, x$045 -> {
            return this.createSlabItemTable(x$045);
        });
        add(Blocks.BAMBOO_SLAB, x$046 -> {
            return this.createSlabItemTable(x$046);
        });
        add(Blocks.BAMBOO_MOSAIC_SLAB, x$047 -> {
            return this.createSlabItemTable(x$047);
        });
        add(Blocks.BRICK_SLAB, x$048 -> {
            return this.createSlabItemTable(x$048);
        });
        add(Blocks.COBBLESTONE_SLAB, x$049 -> {
            return this.createSlabItemTable(x$049);
        });
        add(Blocks.DARK_PRISMARINE_SLAB, x$050 -> {
            return this.createSlabItemTable(x$050);
        });
        add(Blocks.NETHER_BRICK_SLAB, x$051 -> {
            return this.createSlabItemTable(x$051);
        });
        add(Blocks.PRISMARINE_BRICK_SLAB, x$052 -> {
            return this.createSlabItemTable(x$052);
        });
        add(Blocks.PRISMARINE_SLAB, x$053 -> {
            return this.createSlabItemTable(x$053);
        });
        add(Blocks.PURPUR_SLAB, x$054 -> {
            return this.createSlabItemTable(x$054);
        });
        add(Blocks.QUARTZ_SLAB, x$055 -> {
            return this.createSlabItemTable(x$055);
        });
        add(Blocks.RED_SANDSTONE_SLAB, x$056 -> {
            return this.createSlabItemTable(x$056);
        });
        add(Blocks.SANDSTONE_SLAB, x$057 -> {
            return this.createSlabItemTable(x$057);
        });
        add(Blocks.CUT_RED_SANDSTONE_SLAB, x$058 -> {
            return this.createSlabItemTable(x$058);
        });
        add(Blocks.CUT_SANDSTONE_SLAB, x$059 -> {
            return this.createSlabItemTable(x$059);
        });
        add(Blocks.STONE_BRICK_SLAB, x$060 -> {
            return this.createSlabItemTable(x$060);
        });
        add(Blocks.STONE_SLAB, x$061 -> {
            return this.createSlabItemTable(x$061);
        });
        add(Blocks.SMOOTH_STONE_SLAB, x$062 -> {
            return this.createSlabItemTable(x$062);
        });
        add(Blocks.POLISHED_GRANITE_SLAB, x$063 -> {
            return this.createSlabItemTable(x$063);
        });
        add(Blocks.SMOOTH_RED_SANDSTONE_SLAB, x$064 -> {
            return this.createSlabItemTable(x$064);
        });
        add(Blocks.MOSSY_STONE_BRICK_SLAB, x$065 -> {
            return this.createSlabItemTable(x$065);
        });
        add(Blocks.POLISHED_DIORITE_SLAB, x$066 -> {
            return this.createSlabItemTable(x$066);
        });
        add(Blocks.MOSSY_COBBLESTONE_SLAB, x$067 -> {
            return this.createSlabItemTable(x$067);
        });
        add(Blocks.END_STONE_BRICK_SLAB, x$068 -> {
            return this.createSlabItemTable(x$068);
        });
        add(Blocks.SMOOTH_SANDSTONE_SLAB, x$069 -> {
            return this.createSlabItemTable(x$069);
        });
        add(Blocks.SMOOTH_QUARTZ_SLAB, x$070 -> {
            return this.createSlabItemTable(x$070);
        });
        add(Blocks.GRANITE_SLAB, x$071 -> {
            return this.createSlabItemTable(x$071);
        });
        add(Blocks.ANDESITE_SLAB, x$072 -> {
            return this.createSlabItemTable(x$072);
        });
        add(Blocks.RED_NETHER_BRICK_SLAB, x$073 -> {
            return this.createSlabItemTable(x$073);
        });
        add(Blocks.POLISHED_ANDESITE_SLAB, x$074 -> {
            return this.createSlabItemTable(x$074);
        });
        add(Blocks.DIORITE_SLAB, x$075 -> {
            return this.createSlabItemTable(x$075);
        });
        add(Blocks.CRIMSON_SLAB, x$076 -> {
            return this.createSlabItemTable(x$076);
        });
        add(Blocks.WARPED_SLAB, x$077 -> {
            return this.createSlabItemTable(x$077);
        });
        add(Blocks.BLACKSTONE_SLAB, x$078 -> {
            return this.createSlabItemTable(x$078);
        });
        add(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, x$079 -> {
            return this.createSlabItemTable(x$079);
        });
        add(Blocks.POLISHED_BLACKSTONE_SLAB, x$080 -> {
            return this.createSlabItemTable(x$080);
        });
        Blocks.CUT_COPPER_SLAB.forEach(block21 -> {
            add(block21, x$081 -> {
                return this.createSlabItemTable(x$081);
            });
        });
        add(Blocks.COBBLED_DEEPSLATE_SLAB, x$081 -> {
            return this.createSlabItemTable(x$081);
        });
        add(Blocks.POLISHED_DEEPSLATE_SLAB, x$082 -> {
            return this.createSlabItemTable(x$082);
        });
        add(Blocks.DEEPSLATE_TILE_SLAB, x$083 -> {
            return this.createSlabItemTable(x$083);
        });
        add(Blocks.DEEPSLATE_BRICK_SLAB, x$084 -> {
            return this.createSlabItemTable(x$084);
        });
        add(Blocks.MUD_BRICK_SLAB, x$085 -> {
            return this.createSlabItemTable(x$085);
        });
        add(Blocks.RESIN_BRICK_SLAB, x$086 -> {
            return this.createSlabItemTable(x$086);
        });
        add(Blocks.OAK_DOOR, x$087 -> {
            return this.createDoorTable(x$087);
        });
        add(Blocks.SPRUCE_DOOR, x$088 -> {
            return this.createDoorTable(x$088);
        });
        add(Blocks.BIRCH_DOOR, x$089 -> {
            return this.createDoorTable(x$089);
        });
        add(Blocks.JUNGLE_DOOR, x$090 -> {
            return this.createDoorTable(x$090);
        });
        add(Blocks.ACACIA_DOOR, x$091 -> {
            return this.createDoorTable(x$091);
        });
        add(Blocks.DARK_OAK_DOOR, x$092 -> {
            return this.createDoorTable(x$092);
        });
        add(Blocks.PALE_OAK_DOOR, x$093 -> {
            return this.createDoorTable(x$093);
        });
        add(Blocks.MANGROVE_DOOR, x$094 -> {
            return this.createDoorTable(x$094);
        });
        add(Blocks.POPLAR_DOOR, x$095 -> {
            return this.createDoorTable(x$095);
        });
        add(Blocks.CHERRY_DOOR, x$096 -> {
            return this.createDoorTable(x$096);
        });
        add(Blocks.BAMBOO_DOOR, x$097 -> {
            return this.createDoorTable(x$097);
        });
        add(Blocks.WARPED_DOOR, x$098 -> {
            return this.createDoorTable(x$098);
        });
        add(Blocks.CRIMSON_DOOR, x$099 -> {
            return this.createDoorTable(x$099);
        });
        add(Blocks.IRON_DOOR, x$0100 -> {
            return this.createDoorTable(x$0100);
        });
        Blocks.COPPER_DOOR.forEach(block22 -> {
            add(block22, x$0101 -> {
                return this.createDoorTable(x$0101);
            });
        });
        Blocks.BED.forEach(block23 -> {
            add(block23, block23 -> {
                return createSinglePropConditionTable(block23, BedBlock.PART, BedPart.HEAD);
            });
        });
        add(Blocks.STRAW_BED, block24 -> {
            return createSinglePropConditionTable(block24, BedBlock.PART, BedPart.HEAD);
        });
        add(Blocks.LILAC, block25 -> {
            return createSinglePropConditionTable(block25, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        });
        add(Blocks.SUNFLOWER, block26 -> {
            return createSinglePropConditionTable(block26, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        });
        add(Blocks.PEONY, block27 -> {
            return createSinglePropConditionTable(block27, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        });
        add(Blocks.ROSE_BUSH, block28 -> {
            return createSinglePropConditionTable(block28, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        });
        add(Blocks.TNT, LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(Blocks.TNT, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Blocks.TNT).when(MatchBlock.blockMatches(this.blocks, Blocks.TNT, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) TntBlock.UNSTABLE, false)))))));
        add(Blocks.COCOA, block29 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(block29, LootItem.lootTableItem(Items.COCOA_BEANS).apply((LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(3)).when(MatchBlock.blockMatches(this.blocks, block29, StatePropertiesPredicate.Builder.properties().hasProperty(CocoaBlock.AGE, 2)))))));
        });
        add(Blocks.SHELF_MUSHROOM, block30 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(block30, LootItem.lootTableItem(Items.SHELF_MUSHROOM).apply((LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(2)).when(MatchBlock.blockMatches(this.blocks, block30, StatePropertiesPredicate.Builder.properties().hasProperty(ShelfMushroomBlock.AGE, 1)))))));
        });
        add(Blocks.SEA_PICKLE, block31 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(Blocks.SEA_PICKLE, LootItem.lootTableItem(block31).apply(List.of(2, 3, 4), count -> {
                return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(count.intValue())).when(MatchBlock.blockMatches(this.blocks, block31, StatePropertiesPredicate.Builder.properties().hasProperty(SeaPickleBlock.PICKLES, count.intValue())));
            }))));
        });
        add(Blocks.COMPOSTER, block32 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().add((LootPoolEntryContainer.Builder) applyExplosionDecay(block32, LootItem.lootTableItem(Items.COMPOSTER)))).withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.BONE_MEAL)).when(MatchBlock.blockMatches(this.blocks, block32, StatePropertiesPredicate.Builder.properties().hasProperty(ComposterBlock.LEVEL, 8))));
        });
        add(Blocks.CAVE_VINES, x$0101 -> {
            return this.createCaveVinesDrop(x$0101);
        });
        add(Blocks.CAVE_VINES_PLANT, x$0102 -> {
            return this.createCaveVinesDrop(x$0102);
        });
        add(Blocks.CANDLE, x$0103 -> {
            return this.createCandleDrops(x$0103);
        });
        Blocks.DYED_CANDLE.forEach(block33 -> {
            add(block33, x$0104 -> {
                return this.createCandleDrops(x$0104);
            });
        });
        add(Blocks.BEACON, x$0104 -> {
            return this.createNameableBlockEntityTable(x$0104);
        });
        add(Blocks.BREWING_STAND, x$0105 -> {
            return this.createNameableBlockEntityTable(x$0105);
        });
        add(Blocks.CHEST, x$0106 -> {
            return this.createNameableBlockEntityTable(x$0106);
        });
        Blocks.COPPER_CHEST.forEach(block34 -> {
            add(block34, x$0107 -> {
                return this.createNameableBlockEntityTable(x$0107);
            });
        });
        add(Blocks.DISPENSER, x$0107 -> {
            return this.createNameableBlockEntityTable(x$0107);
        });
        add(Blocks.DROPPER, x$0108 -> {
            return this.createNameableBlockEntityTable(x$0108);
        });
        add(Blocks.ENCHANTING_TABLE, x$0109 -> {
            return this.createNameableBlockEntityTable(x$0109);
        });
        add(Blocks.FURNACE, x$0110 -> {
            return this.createNameableBlockEntityTable(x$0110);
        });
        add(Blocks.HOPPER, x$0111 -> {
            return this.createNameableBlockEntityTable(x$0111);
        });
        add(Blocks.TRAPPED_CHEST, x$0112 -> {
            return this.createNameableBlockEntityTable(x$0112);
        });
        add(Blocks.SMOKER, x$0113 -> {
            return this.createNameableBlockEntityTable(x$0113);
        });
        add(Blocks.BLAST_FURNACE, x$0114 -> {
            return this.createNameableBlockEntityTable(x$0114);
        });
        add(Blocks.BARREL, x$0115 -> {
            return this.createNameableBlockEntityTable(x$0115);
        });
        dropSelf(Blocks.CARTOGRAPHY_TABLE);
        dropSelf(Blocks.FLETCHING_TABLE);
        dropSelf(Blocks.GRINDSTONE);
        dropSelf(Blocks.LECTERN);
        dropSelf(Blocks.SMITHING_TABLE);
        dropSelf(Blocks.STONECUTTER);
        dropSelf(Blocks.ACACIA_SHELF);
        dropSelf(Blocks.BAMBOO_SHELF);
        dropSelf(Blocks.BIRCH_SHELF);
        dropSelf(Blocks.CHERRY_SHELF);
        dropSelf(Blocks.CRIMSON_SHELF);
        dropSelf(Blocks.DARK_OAK_SHELF);
        dropSelf(Blocks.JUNGLE_SHELF);
        dropSelf(Blocks.MANGROVE_SHELF);
        dropSelf(Blocks.POPLAR_SHELF);
        dropSelf(Blocks.OAK_SHELF);
        dropSelf(Blocks.PALE_OAK_SHELF);
        dropSelf(Blocks.SPRUCE_SHELF);
        dropSelf(Blocks.WARPED_SHELF);
        add(Blocks.BELL, (v1) -> {
            return createSingleItemTable(v1);
        });
        add(Blocks.LANTERN, (v1) -> {
            return createSingleItemTable(v1);
        });
        add(Blocks.SOUL_LANTERN, (v1) -> {
            return createSingleItemTable(v1);
        });
        Blocks.COPPER_LANTERN.forEach(block35 -> {
            add(block35, (v1) -> {
                return createSingleItemTable(v1);
            });
        });
        add(Blocks.SHULKER_BOX, x$0116 -> {
            return this.createShulkerBoxDrop(x$0116);
        });
        Blocks.DYED_SHULKER_BOX.forEach(block36 -> {
            add(block36, x$0117 -> {
                return this.createShulkerBoxDrop(x$0117);
            });
        });
        Blocks.BANNER.forEach(block37 -> {
            add(block37, x$0117 -> {
                return this.createBannerDrop(x$0117);
            });
        });
        add(Blocks.PLAYER_HEAD, block38 -> {
            return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(block38, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(block38).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.PROFILE).include(DataComponents.NOTE_BLOCK_SOUND).include(DataComponents.CUSTOM_NAME)))));
        });
        add(Blocks.SKELETON_SKULL, this::createMobSkullDrop);
        add(Blocks.WITHER_SKELETON_SKULL, this::createMobSkullDrop);
        add(Blocks.ZOMBIE_HEAD, this::createMobSkullDrop);
        add(Blocks.CREEPER_HEAD, this::createMobSkullDrop);
        add(Blocks.PIGLIN_HEAD, this::createMobSkullDrop);
        add(Blocks.DRAGON_HEAD, this::createMobSkullDrop);
        add(Blocks.BEE_NEST, x$0117 -> {
            return this.createBeeNestDrop(x$0117);
        });
        add(Blocks.BEEHIVE, x$0118 -> {
            return this.createBeeHiveDrop(x$0118);
        });
        add(Blocks.OAK_LEAVES, block39 -> {
            return createOakLeavesDrops(block39, Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.SPRUCE_LEAVES, block40 -> {
            return createLeavesDrops(block40, Blocks.SPRUCE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.BIRCH_LEAVES, block41 -> {
            return createLeavesDrops(block41, Blocks.BIRCH_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.JUNGLE_LEAVES, block42 -> {
            return createLeavesDrops(block42, Blocks.JUNGLE_SAPLING, JUNGLE_LEAVES_SAPLING_CHANGES);
        });
        add(Blocks.ACACIA_LEAVES, block43 -> {
            return createLeavesDrops(block43, Blocks.ACACIA_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.DARK_OAK_LEAVES, block44 -> {
            return createOakLeavesDrops(block44, Blocks.DARK_OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.PALE_OAK_LEAVES, block45 -> {
            return createLeavesDrops(block45, Blocks.PALE_OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.CHERRY_LEAVES, block46 -> {
            return createLeavesDrops(block46, Blocks.CHERRY_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.RED_POPLAR_LEAVES, block47 -> {
            return createLeavesDrops(block47, Blocks.POPLAR_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.ORANGE_POPLAR_LEAVES, block48 -> {
            return createLeavesDrops(block48, Blocks.POPLAR_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.YELLOW_POPLAR_LEAVES, block49 -> {
            return createLeavesDrops(block49, Blocks.POPLAR_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.AZALEA_LEAVES, block50 -> {
            return createLeavesDrops(block50, Blocks.AZALEA, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        add(Blocks.FLOWERING_AZALEA_LEAVES, block51 -> {
            return createLeavesDrops(block51, Blocks.FLOWERING_AZALEA, NORMAL_LEAVES_SAPLING_CHANCES);
        });
        LootItemCondition.Builder isBeetrootMaxAge = MatchBlock.blockMatches(this.blocks, Blocks.BEETROOTS, StatePropertiesPredicate.Builder.properties().hasProperty(BeetrootBlock.AGE, 3));
        add(Blocks.BEETROOTS, createCropDrops(Blocks.BEETROOTS, Items.BEETROOT, Items.BEETROOT_SEEDS, isBeetrootMaxAge));
        LootItemCondition.Builder isWheatMaxAge = MatchBlock.blockMatches(this.blocks, Blocks.WHEAT, StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, 7));
        add(Blocks.WHEAT, createCropDrops(Blocks.WHEAT, Items.WHEAT, Items.WHEAT_SEEDS, isWheatMaxAge));
        LootItemCondition.Builder isCarrotMaxAge = MatchBlock.blockMatches(this.blocks, Blocks.CARROTS, StatePropertiesPredicate.Builder.properties().hasProperty(CarrotBlock.AGE, 7));
        LootItemCondition.Builder isMangrovePropaguleMaxAge = MatchBlock.blockMatches(this.blocks, Blocks.MANGROVE_PROPAGULE, StatePropertiesPredicate.Builder.properties().hasProperty(MangrovePropaguleBlock.AGE, 4));
        add(Blocks.MANGROVE_PROPAGULE, (LootTable.Builder) applyExplosionDecay(Blocks.MANGROVE_PROPAGULE, LootTable.lootTable().withPool(LootPool.lootPool().when(isMangrovePropaguleMaxAge).add(LootItem.lootTableItem(Items.MANGROVE_PROPAGULE)))));
        add(Blocks.TORCHFLOWER_CROP, (LootTable.Builder) applyExplosionDecay(Blocks.TORCHFLOWER_CROP, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.TORCHFLOWER_SEEDS)))));
        dropSelf(Blocks.SNIFFER_EGG);
        dropSelf(Blocks.DRIED_GHAST);
        add(Blocks.PITCHER_CROP, block52 -> {
            return createPitcherCropLoot();
        });
        dropSelf(Blocks.PITCHER_PLANT);
        add(Blocks.PITCHER_PLANT, (LootTable.Builder) applyExplosionDecay(Blocks.PITCHER_PLANT, LootTable.lootTable().withPool(LootPool.lootPool().add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.PITCHER_PLANT).when(MatchBlock.blockMatches(this.blocks, Blocks.PITCHER_PLANT, StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER)))))));
        add(Blocks.CARROTS, (LootTable.Builder) applyExplosionDecay(Blocks.CARROTS, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.CARROT))).withPool(LootPool.lootPool().when(isCarrotMaxAge).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.CARROT).apply(ApplyBonusCount.addBonusBinomialDistributionCount(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.5714286f, 3))))));
        LootItemCondition.Builder isPotatoMaxAge = MatchBlock.blockMatches(this.blocks, Blocks.POTATOES, StatePropertiesPredicate.Builder.properties().hasProperty(PotatoBlock.AGE, 7));
        add(Blocks.POTATOES, (LootTable.Builder) applyExplosionDecay(Blocks.POTATOES, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.POTATO))).withPool(LootPool.lootPool().when(isPotatoMaxAge).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.POTATO).apply(ApplyBonusCount.addBonusBinomialDistributionCount(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.5714286f, 3)))).withPool(LootPool.lootPool().when(isPotatoMaxAge).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(Items.POISONOUS_POTATO).when(LootItemRandomChanceCondition.randomChance(0.02f))))));
        add(Blocks.SWEET_BERRY_BUSH, block53 -> {
            return (LootTable.Builder) applyExplosionDecay(block53, LootTable.lootTable().withPool(LootPool.lootPool().when(MatchBlock.blockMatches(this.blocks, Blocks.SWEET_BERRY_BUSH, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 3))).add(LootItem.lootTableItem(Items.SWEET_BERRIES)).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).withPool(LootPool.lootPool().when(MatchBlock.blockMatches(this.blocks, Blocks.SWEET_BERRY_BUSH, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 2))).add(LootItem.lootTableItem(Items.SWEET_BERRIES)).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
        });
        add(Blocks.BROWN_MUSHROOM_BLOCK, block54 -> {
            return createMushroomBlockDrop(block54, Blocks.BROWN_MUSHROOM);
        });
        add(Blocks.RED_MUSHROOM_BLOCK, block55 -> {
            return createMushroomBlockDrop(block55, Blocks.RED_MUSHROOM);
        });
        add(Blocks.COAL_ORE, block56 -> {
            return createOreDrop(block56, Items.COAL);
        });
        add(Blocks.DEEPSLATE_COAL_ORE, block57 -> {
            return createOreDrop(block57, Items.COAL);
        });
        add(Blocks.EMERALD_ORE, block58 -> {
            return createOreDrop(block58, Items.EMERALD);
        });
        add(Blocks.DEEPSLATE_EMERALD_ORE, block59 -> {
            return createOreDrop(block59, Items.EMERALD);
        });
        add(Blocks.NETHER_QUARTZ_ORE, block60 -> {
            return createOreDrop(block60, Items.QUARTZ);
        });
        add(Blocks.DIAMOND_ORE, block61 -> {
            return createOreDrop(block61, Items.DIAMOND);
        });
        add(Blocks.DEEPSLATE_DIAMOND_ORE, block62 -> {
            return createOreDrop(block62, Items.DIAMOND);
        });
        add(Blocks.COPPER_ORE, x$0119 -> {
            return this.createCopperOreDrops(x$0119);
        });
        add(Blocks.DEEPSLATE_COPPER_ORE, x$0120 -> {
            return this.createCopperOreDrops(x$0120);
        });
        add(Blocks.IRON_ORE, block63 -> {
            return createOreDrop(block63, Items.RAW_IRON);
        });
        add(Blocks.DEEPSLATE_IRON_ORE, block64 -> {
            return createOreDrop(block64, Items.RAW_IRON);
        });
        add(Blocks.GOLD_ORE, block65 -> {
            return createOreDrop(block65, Items.RAW_GOLD);
        });
        add(Blocks.DEEPSLATE_GOLD_ORE, block66 -> {
            return createOreDrop(block66, Items.RAW_GOLD);
        });
        add(Blocks.NETHER_GOLD_ORE, block67 -> {
            return createSilkTouchDispatchTable(block67, (LootPoolEntryContainer.Builder) applyExplosionDecay(block67, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.GOLD_NUGGET).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 6)))).apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
        });
        add(Blocks.LAPIS_ORE, x$0121 -> {
            return this.createLapisOreDrops(x$0121);
        });
        add(Blocks.DEEPSLATE_LAPIS_ORE, x$0122 -> {
            return this.createLapisOreDrops(x$0122);
        });
        add(Blocks.COBWEB, block68 -> {
            return createSilkTouchOrShearsDispatchTable(block68, (LootPoolEntryContainer.Builder) applyExplosionCondition(block68, LootItem.lootTableItem(Items.STRING)));
        });
        add(Blocks.DEAD_BUSH, block69 -> {
            return createShearsDispatchTable(block69, (LootPoolEntryContainer.Builder) applyExplosionDecay(block69, LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2)))));
        });
        add(Blocks.SHORT_DRY_GRASS, x$0123 -> {
            return this.createShearsOrSilkTouchOnlyDrop(x$0123);
        });
        add(Blocks.TALL_DRY_GRASS, x$0124 -> {
            return this.createShearsOrSilkTouchOnlyDrop(x$0124);
        });
        add(Blocks.BUSH, x$0125 -> {
            return this.createShearsOrSilkTouchOnlyDrop(x$0125);
        });
        add(Blocks.NETHER_SPROUTS, x$0126 -> {
            return this.createShearsOnlyDrop(x$0126);
        });
        add(Blocks.SEAGRASS, x$0127 -> {
            return this.createShearsOnlyDrop(x$0127);
        });
        add(Blocks.VINE, x$0128 -> {
            return this.createShearsOnlyDrop(x$0128);
        });
        add(Blocks.GLOW_LICHEN, block70 -> {
            return createMultifaceBlockDrops(block70, hasShears());
        });
        add(Blocks.RESIN_CLUMP, x$0129 -> {
            return this.createMultifaceBlockDrops(x$0129);
        });
        add(Blocks.HANGING_ROOTS, x$0130 -> {
            return this.createShearsOnlyDrop(x$0130);
        });
        add(Blocks.SMALL_DRIPLEAF, x$0131 -> {
            return this.createShearsOnlyDrop(x$0131);
        });
        add(Blocks.MANGROVE_LEAVES, x$0132 -> {
            return this.createMangroveLeavesDrops(x$0132);
        });
        add(Blocks.TALL_SEAGRASS, createDoublePlantShearsDrop(Blocks.SEAGRASS));
        add(Blocks.LARGE_FERN, block71 -> {
            return createDoublePlantWithSeedDrops(block71, Blocks.FERN);
        });
        add(Blocks.TALL_GRASS, block72 -> {
            return createDoublePlantWithSeedDrops(block72, Blocks.SHORT_GRASS);
        });
        add(Blocks.MELON_STEM, block73 -> {
            return createStemDrops(block73, Items.MELON_SEEDS);
        });
        add(Blocks.ATTACHED_MELON_STEM, block74 -> {
            return createAttachedStemDrops(block74, Items.MELON_SEEDS);
        });
        add(Blocks.PUMPKIN_STEM, block75 -> {
            return createStemDrops(block75, Items.PUMPKIN_SEEDS);
        });
        add(Blocks.ATTACHED_PUMPKIN_STEM, block76 -> {
            return createAttachedStemDrops(block76, Items.PUMPKIN_SEEDS);
        });
        add(Blocks.CHORUS_FLOWER, block77 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionCondition(block77, LootItem.lootTableItem(block77))).when(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS))));
        });
        add(Blocks.FERN, x$0133 -> {
            return this.createGrassDrops(x$0133);
        });
        add(Blocks.SHORT_GRASS, x$0134 -> {
            return this.createGrassDrops(x$0134);
        });
        add(Blocks.GLOWSTONE, block78 -> {
            return createSilkTouchDispatchTable(block78, (LootPoolEntryContainer.Builder) applyExplosionDecay(block78, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.GLOWSTONE_DUST).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4)))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).apply(LimitCount.limitCount(IntLimit.range(1, 4)))));
        });
        add(Blocks.MELON, block79 -> {
            return createSilkTouchDispatchTable(block79, (LootPoolEntryContainer.Builder) applyExplosionDecay(block79, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.MELON_SLICE).apply(SetItemCountFunction.setCount(ContextIntProviders.between(3, 7)))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).apply(LimitCount.limitCount(IntLimit.upperBound(9)))));
        });
        add(Blocks.REDSTONE_ORE, x$0135 -> {
            return this.createRedstoneOreDrops(x$0135);
        });
        add(Blocks.DEEPSLATE_REDSTONE_ORE, x$0136 -> {
            return this.createRedstoneOreDrops(x$0136);
        });
        add(Blocks.SEA_LANTERN, block80 -> {
            return createSilkTouchDispatchTable(block80, (LootPoolEntryContainer.Builder) applyExplosionDecay(block80, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.PRISMARINE_CRYSTALS).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3)))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).apply(LimitCount.limitCount(IntLimit.range(1, 5)))));
        });
        add(Blocks.CREAKING_HEART, block81 -> {
            return createSilkTouchDispatchTable(block81, (LootPoolEntryContainer.Builder) applyExplosionDecay(block81, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.RESIN_CLUMP).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).apply(LimitCount.limitCount(IntLimit.upperBound(9)))));
        });
        add(Blocks.NETHER_WART, block82 -> {
            return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionDecay(block82, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.NETHER_WART).apply((LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.between(2, 4)).when(MatchBlock.blockMatches(this.blocks, block82, StatePropertiesPredicate.Builder.properties().hasProperty(NetherWartBlock.AGE, 3))))).apply((LootItemFunction.Builder) ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)).when(MatchBlock.blockMatches(this.blocks, block82, StatePropertiesPredicate.Builder.properties().hasProperty(NetherWartBlock.AGE, 3)))))));
        });
        add(Blocks.SNOW, block83 -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().when(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS)).add(AlternativesEntry.alternatives((LootPoolEntryContainer.Builder) AlternativesEntry.alternatives(SnowLayerBlock.LAYERS.getPossibleValues(), layers -> {
                return (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.SNOWBALL).when(MatchBlock.blockMatches(this.blocks, block83, StatePropertiesPredicate.Builder.properties().hasProperty(SnowLayerBlock.LAYERS, layers.intValue())))).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(layers.intValue())));
            }).when(doesNotHaveSilkTouch()), AlternativesEntry.alternatives(SnowLayerBlock.LAYERS.getPossibleValues(), layers2 -> {
                if (layers2.intValue() == 8) {
                    return LootItem.lootTableItem(Blocks.SNOW_BLOCK);
                }
                return (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Blocks.SNOW).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(layers2.intValue())))).when(MatchBlock.blockMatches(this.blocks, block83, StatePropertiesPredicate.Builder.properties().hasProperty(SnowLayerBlock.LAYERS, layers2.intValue())));
            }))));
        });
        add(Blocks.GRAVEL, block84 -> {
            return createSilkTouchDispatchTable(block84, (LootPoolEntryContainer.Builder) applyExplosionCondition(block84, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.FLINT).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.1f, 0.14285715f, 0.25f, 1.0f))).otherwise(LootItem.lootTableItem(block84))));
        });
        add(Blocks.CAMPFIRE, block85 -> {
            return createSilkTouchDispatchTable(block85, (LootPoolEntryContainer.Builder) applyExplosionCondition(block85, (ConditionUserBuilder) LootItem.lootTableItem(Items.CHARCOAL).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2)))));
        });
        add(Blocks.GILDED_BLACKSTONE, block86 -> {
            return createSilkTouchDispatchTable(block86, (LootPoolEntryContainer.Builder) applyExplosionCondition(block86, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.GOLD_NUGGET).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 5)))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.1f, 0.14285715f, 0.25f, 1.0f))).otherwise(LootItem.lootTableItem(block86))));
        });
        add(Blocks.SOUL_CAMPFIRE, block87 -> {
            return createSilkTouchDispatchTable(block87, (LootPoolEntryContainer.Builder) applyExplosionCondition(block87, (ConditionUserBuilder) LootItem.lootTableItem(Items.SOUL_SOIL).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))));
        });
        add(Blocks.AMETHYST_CLUSTER, block88 -> {
            return createSilkTouchDispatchTable(block88, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(4)))).apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.items, ItemTags.CLUSTER_MAX_HARVESTABLES)))).otherwise((LootPoolEntryContainer.Builder) applyExplosionDecay(block88, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2))))));
        });
        dropWhenSilkTouch(Blocks.SMALL_AMETHYST_BUD);
        dropWhenSilkTouch(Blocks.MEDIUM_AMETHYST_BUD);
        dropWhenSilkTouch(Blocks.LARGE_AMETHYST_BUD);
        dropWhenSilkTouch(Blocks.GLASS);
        Blocks.STAINED_GLASS.forEach(x$0137 -> {
            this.dropWhenSilkTouch(x$0137);
        });
        dropWhenSilkTouch(Blocks.GLASS_PANE);
        Blocks.STAINED_GLASS_PANE.forEach(x$0138 -> {
            this.dropWhenSilkTouch(x$0138);
        });
        dropWhenSilkTouch(Blocks.ICE);
        dropWhenSilkTouch(Blocks.PACKED_ICE);
        dropWhenSilkTouch(Blocks.BLUE_ICE);
        dropWhenSilkTouch(Blocks.BRITTLE_ICE);
        dropWhenSilkTouch(Blocks.TURTLE_EGG);
        dropWhenSilkTouch(Blocks.MUSHROOM_STEM);
        dropWhenSilkTouch(Blocks.DEAD_TUBE_CORAL);
        dropWhenSilkTouch(Blocks.DEAD_BRAIN_CORAL);
        dropWhenSilkTouch(Blocks.DEAD_BUBBLE_CORAL);
        dropWhenSilkTouch(Blocks.DEAD_FIRE_CORAL);
        dropWhenSilkTouch(Blocks.DEAD_HORN_CORAL);
        dropWhenSilkTouch(Blocks.TUBE_CORAL);
        dropWhenSilkTouch(Blocks.BRAIN_CORAL);
        dropWhenSilkTouch(Blocks.BUBBLE_CORAL);
        dropWhenSilkTouch(Blocks.FIRE_CORAL);
        dropWhenSilkTouch(Blocks.HORN_CORAL);
        dropWhenSilkTouch(Blocks.DEAD_TUBE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.DEAD_BRAIN_CORAL_FAN);
        dropWhenSilkTouch(Blocks.DEAD_BUBBLE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.DEAD_FIRE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.DEAD_HORN_CORAL_FAN);
        dropWhenSilkTouch(Blocks.TUBE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.BRAIN_CORAL_FAN);
        dropWhenSilkTouch(Blocks.BUBBLE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.FIRE_CORAL_FAN);
        dropWhenSilkTouch(Blocks.HORN_CORAL_FAN);
        otherWhenSilkTouch(Blocks.INFESTED_STONE, Blocks.STONE);
        otherWhenSilkTouch(Blocks.INFESTED_COBBLESTONE, Blocks.COBBLESTONE);
        otherWhenSilkTouch(Blocks.INFESTED_STONE_BRICKS, Blocks.STONE_BRICKS);
        otherWhenSilkTouch(Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
        otherWhenSilkTouch(Blocks.INFESTED_CRACKED_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        otherWhenSilkTouch(Blocks.INFESTED_CHISELED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
        otherWhenSilkTouch(Blocks.INFESTED_DEEPSLATE, Blocks.DEEPSLATE);
        addNetherVinesDropTable(Blocks.WEEPING_VINES, Blocks.WEEPING_VINES_PLANT);
        addNetherVinesDropTable(Blocks.TWISTING_VINES, Blocks.TWISTING_VINES_PLANT);
        add(Blocks.CAKE, noDrop());
        add(Blocks.CANDLE_CAKE, createCandleCakeDrops(Blocks.CANDLE));
        ColorCollection.zipApply(Blocks.DYED_CANDLE_CAKE, Blocks.DYED_CANDLE, cake, candle -> {
            add(cake, createCandleCakeDrops(candle));
        });
        add(Blocks.FROSTED_ICE, noDrop());
        add(Blocks.SPAWNER, noDrop());
        add(Blocks.TRIAL_SPAWNER, noDrop());
        add(Blocks.VAULT, noDrop());
        add(Blocks.FIRE, noDrop());
        add(Blocks.SOUL_FIRE, noDrop());
        add(Blocks.NETHER_PORTAL, noDrop());
        add(Blocks.BUDDING_AMETHYST, noDrop());
        add(Blocks.POWDER_SNOW, noDrop());
        add(Blocks.FROGSPAWN, noDrop());
        add(Blocks.REINFORCED_DEEPSLATE, noDrop());
        add(Blocks.SUSPICIOUS_SAND, noDrop());
        add(Blocks.SUSPICIOUS_GRAVEL, noDrop());
    }

    private LootTable.Builder createDecoratedPotTable(final Block original) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(((UniformContainerBase.Builder) DynamicLoot.dynamicEntry(DecoratedPotBlock.SHERDS_DYNAMIC_DROP_ID).when(MatchBlock.blockMatches(this.blocks, original, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) DecoratedPotBlock.CRACKED, true)))).otherwise((LootPoolEntryContainer.Builder) LootItem.lootTableItem(original).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.POT_DECORATIONS)))));
    }

    private LootTable.Builder createPitcherCropLoot() {
        return (LootTable.Builder) applyExplosionDecay(Blocks.PITCHER_CROP, LootTable.lootTable().withPool(LootPool.lootPool().add(AlternativesEntry.alternatives(PitcherCropBlock.AGE.getPossibleValues(), age -> {
            LootItemCondition.Builder isLowerPart = MatchBlock.blockMatches(this.blocks, Blocks.PITCHER_CROP, StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
            LootItemCondition.Builder isAge = MatchBlock.blockMatches(this.blocks, Blocks.PITCHER_CROP, StatePropertiesPredicate.Builder.properties().hasProperty(PitcherCropBlock.AGE, age.intValue()));
            if (age.intValue() == 4) {
                return (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.PITCHER_PLANT).when(isAge)).when(isLowerPart)).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)));
            }
            return (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.PITCHER_POD).when(isAge)).when(isLowerPart)).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)));
        }))));
    }

    private LootTable.Builder createMobSkullDrop(final Block block) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(block, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME)))));
    }
}
