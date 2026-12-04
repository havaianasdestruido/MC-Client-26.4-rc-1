package net.minecraft.data.recipes.packs;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.BrewingProvider;
import net.minecraft.data.recipes.CustomCraftingRecipeBuilder;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.recipes.TransmuteRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.references.ItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.BookCloningRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.DecoratedPotRecipe;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.item.crafting.FireworkStarFadeRecipe;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import net.minecraft.world.item.crafting.ImbueRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.MapExtendingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.item.crafting.TransmuteResult;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/data/recipes/packs/VanillaRecipeProvider.class */
public class VanillaRecipeProvider extends RecipeProvider {
    private static final ImmutableList<ItemLike> COAL_SMELTABLES = ImmutableList.of(Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE);
    private static final ImmutableList<ItemLike> IRON_SMELTABLES = ImmutableList.of(Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE, Items.RAW_IRON);
    private static final ImmutableList<ItemLike> COPPER_SMELTABLES = ImmutableList.of(Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE, Items.RAW_COPPER);
    private static final ImmutableList<ItemLike> GOLD_SMELTABLES = ImmutableList.of(Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE, Items.NETHER_GOLD_ORE, Items.RAW_GOLD);
    private static final ImmutableList<ItemLike> DIAMOND_SMELTABLES = ImmutableList.of(Items.DIAMOND_ORE, Items.DEEPSLATE_DIAMOND_ORE);
    private static final ImmutableList<ItemLike> LAPIS_SMELTABLES = ImmutableList.of(Items.LAPIS_ORE, Items.DEEPSLATE_LAPIS_ORE);
    private static final ImmutableList<ItemLike> REDSTONE_SMELTABLES = ImmutableList.of(Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE);
    private static final ImmutableList<ItemLike> EMERALD_SMELTABLES = ImmutableList.of(Items.EMERALD_ORE, Items.DEEPSLATE_EMERALD_ORE);
    private static final int DEFAULT_COOKING_TIME = 200;
    private final BrewingProvider brewingProvider;

    public VanillaRecipeProvider(final BootstrapContext<Recipe<?>> recipeOutput, final BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
        this.brewingProvider = new VanillaBrewingProvider(this.output);
    }

    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() { // from class: net.minecraft.data.recipes.packs.VanillaRecipeProvider.1
            @Override // net.minecraft.core.registries.MultiRegistryBootstrap
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override // net.minecraft.core.registries.MultiRegistryBootstrap
            public void run(final MultiRegistryBootstrap.BootstrapGetter registries) {
                new VanillaRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }

    @Override // net.minecraft.data.recipes.RecipeProvider
    protected void buildRecipes() {
        Advancement.Builder.recipeAdvancement().addCriterion("impossible", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance())).build(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT).register(this.advancementOutput);
        generateForEnabledBlockFamilies(FeatureFlagSet.of(FeatureFlags.VANILLA));
        planksFromLog(Blocks.ACACIA_PLANKS, ItemTags.ACACIA_LOGS, 4);
        planksFromLogs(Blocks.BIRCH_PLANKS, ItemTags.BIRCH_LOGS, 4);
        planksFromLogs(Blocks.CRIMSON_PLANKS, ItemTags.CRIMSON_STEMS, 4);
        planksFromLog(Blocks.DARK_OAK_PLANKS, ItemTags.DARK_OAK_LOGS, 4);
        planksFromLog(Blocks.PALE_OAK_PLANKS, ItemTags.PALE_OAK_LOGS, 4);
        planksFromLogs(Blocks.JUNGLE_PLANKS, ItemTags.JUNGLE_LOGS, 4);
        planksFromLogs(Blocks.OAK_PLANKS, ItemTags.OAK_LOGS, 4);
        planksFromLogs(Blocks.SPRUCE_PLANKS, ItemTags.SPRUCE_LOGS, 4);
        planksFromLogs(Blocks.WARPED_PLANKS, ItemTags.WARPED_STEMS, 4);
        planksFromLogs(Blocks.MANGROVE_PLANKS, ItemTags.MANGROVE_LOGS, 4);
        planksFromLogs(Blocks.POPLAR_PLANKS, ItemTags.POPLAR_LOGS, 4);
        woodFromLogs(Blocks.ACACIA_WOOD, Blocks.ACACIA_LOG);
        woodFromLogs(Blocks.BIRCH_WOOD, Blocks.BIRCH_LOG);
        woodFromLogs(Blocks.DARK_OAK_WOOD, Blocks.DARK_OAK_LOG);
        woodFromLogs(Blocks.PALE_OAK_WOOD, Blocks.PALE_OAK_LOG);
        woodFromLogs(Blocks.POPLAR_WOOD, Blocks.POPLAR_LOG);
        woodFromLogs(Blocks.JUNGLE_WOOD, Blocks.JUNGLE_LOG);
        woodFromLogs(Blocks.OAK_WOOD, Blocks.OAK_LOG);
        woodFromLogs(Blocks.SPRUCE_WOOD, Blocks.SPRUCE_LOG);
        woodFromLogs(Blocks.CRIMSON_HYPHAE, Blocks.CRIMSON_STEM);
        woodFromLogs(Blocks.WARPED_HYPHAE, Blocks.WARPED_STEM);
        woodFromLogs(Blocks.MANGROVE_WOOD, Blocks.MANGROVE_LOG);
        woodFromLogs(Blocks.STRIPPED_ACACIA_WOOD, Blocks.STRIPPED_ACACIA_LOG);
        woodFromLogs(Blocks.STRIPPED_BIRCH_WOOD, Blocks.STRIPPED_BIRCH_LOG);
        woodFromLogs(Blocks.STRIPPED_DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_LOG);
        woodFromLogs(Blocks.STRIPPED_PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_LOG);
        woodFromLogs(Blocks.STRIPPED_POPLAR_WOOD, Blocks.STRIPPED_POPLAR_LOG);
        woodFromLogs(Blocks.STRIPPED_JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_LOG);
        woodFromLogs(Blocks.STRIPPED_OAK_WOOD, Blocks.STRIPPED_OAK_LOG);
        woodFromLogs(Blocks.STRIPPED_SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_LOG);
        woodFromLogs(Blocks.STRIPPED_CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_STEM);
        woodFromLogs(Blocks.STRIPPED_WARPED_HYPHAE, Blocks.STRIPPED_WARPED_STEM);
        woodFromLogs(Blocks.STRIPPED_MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_LOG);
        woodenBoat(Items.ACACIA_BOAT, Blocks.ACACIA_PLANKS);
        woodenBoat(Items.BIRCH_BOAT, Blocks.BIRCH_PLANKS);
        woodenBoat(Items.DARK_OAK_BOAT, Blocks.DARK_OAK_PLANKS);
        woodenBoat(Items.PALE_OAK_BOAT, Blocks.PALE_OAK_PLANKS);
        woodenBoat(Items.JUNGLE_BOAT, Blocks.JUNGLE_PLANKS);
        woodenBoat(Items.OAK_BOAT, Blocks.OAK_PLANKS);
        woodenBoat(Items.SPRUCE_BOAT, Blocks.SPRUCE_PLANKS);
        woodenBoat(Items.MANGROVE_BOAT, Blocks.MANGROVE_PLANKS);
        woodenBoat(Items.POPLAR_BOAT, Blocks.POPLAR_PLANKS);
        shelf(Blocks.ACACIA_SHELF, Items.STRIPPED_ACACIA_LOG);
        shelf(Blocks.BAMBOO_SHELF, Items.STRIPPED_BAMBOO_BLOCK);
        shelf(Blocks.BIRCH_SHELF, Items.STRIPPED_BIRCH_LOG);
        shelf(Blocks.CHERRY_SHELF, Items.STRIPPED_CHERRY_LOG);
        shelf(Blocks.CRIMSON_SHELF, Items.STRIPPED_CRIMSON_STEM);
        shelf(Blocks.DARK_OAK_SHELF, Items.STRIPPED_DARK_OAK_LOG);
        shelf(Blocks.JUNGLE_SHELF, Items.STRIPPED_JUNGLE_LOG);
        shelf(Blocks.MANGROVE_SHELF, Items.STRIPPED_MANGROVE_LOG);
        shelf(Blocks.POPLAR_SHELF, Items.STRIPPED_POPLAR_LOG);
        shelf(Blocks.OAK_SHELF, Items.STRIPPED_OAK_LOG);
        shelf(Blocks.PALE_OAK_SHELF, Items.STRIPPED_PALE_OAK_LOG);
        shelf(Blocks.SPRUCE_SHELF, Items.STRIPPED_SPRUCE_LOG);
        shelf(Blocks.WARPED_SHELF, Items.STRIPPED_WARPED_STEM);
        List<Item> dyes = Items.DYE.asList();
        colorItemWithDye(dyes, Items.WOOL.asList(), "wool", RecipeCategory.BUILDING_BLOCKS);
        colorItemWithDye(dyes, Items.WOOL_STAIRS.asList(), "wool_stairs", RecipeCategory.BUILDING_BLOCKS);
        colorItemWithDye(dyes, Items.WOOL_SLAB.asList(), "wool_slabs", RecipeCategory.BUILDING_BLOCKS);
        colorItemWithDye(dyes, Items.BED.asList(), "bed_dye", RecipeCategory.DECORATIONS);
        colorItemWithDye(dyes, Items.CARPET.asList(), "carpet_dye", RecipeCategory.DECORATIONS);
        colorItemWithDye(dyes, Items.HARNESS.asList(), "harness_dye", RecipeCategory.COMBAT);
        colorItemWithDye(dyes, Items.CUSHION.asList(), "cushion_dye", RecipeCategory.DECORATIONS);
        ColorCollection.zipApply(Items.BED, Blocks.WOOL, x$0, x$1 -> {
            this.bedFromPlanksAndWool(x$0, x$1);
        });
        ColorCollection.zipApply(Items.BANNER, Blocks.WOOL, x$02, x$12 -> {
            this.banner(x$02, x$12);
        });
        carpet(Blocks.MOSS_CARPET, Blocks.MOSS_BLOCK);
        carpet(Blocks.PALE_MOSS_CARPET, Blocks.PALE_MOSS_BLOCK);
        ColorCollection.zipApply(Items.HARNESS, Blocks.WOOL, x$03, x$13 -> {
            this.harness(x$03, x$13);
        });
        ColorCollection.zipApply(Blocks.STAINED_GLASS, Items.DYE, x$04, x$14 -> {
            this.stainedGlassFromGlassAndDye(x$04, x$14);
        });
        ColorCollection.zipApply(Blocks.STAINED_GLASS_PANE, Blocks.STAINED_GLASS, x$05, x$15 -> {
            this.stainedGlassPaneFromStainedGlass(x$05, x$15);
        });
        ColorCollection.zipApply(Blocks.STAINED_GLASS_PANE, Items.DYE, x$06, x$16 -> {
            this.stainedGlassPaneFromGlassPaneAndDye(x$06, x$16);
        });
        ColorCollection.zipApply(Blocks.DYED_TERRACOTTA, Items.DYE, x$07, x$17 -> {
            this.coloredTerracottaFromTerracottaAndDye(x$07, x$17);
        });
        ColorCollection.zipApply(Blocks.CONCRETE_POWDER, Items.DYE, x$08, x$18 -> {
            this.concretePowder(x$08, x$18);
        });
        dryGhast(Blocks.DRIED_GHAST);
        shaped(RecipeCategory.DECORATIONS, Items.CANDLE).define((Character) 'S', (ItemLike) Items.STRING).define((Character) 'H', (ItemLike) Items.HONEYCOMB).pattern("S").pattern("H").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).unlockedBy("has_honeycomb", (Criterion<?>) has(Items.HONEYCOMB)).save(this.output);
        ColorCollection.zipApply(Blocks.DYED_CANDLE, Items.DYE, x$09, x$19 -> {
            this.candle(x$09, x$19);
        });
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.PACKED_MUD, 1).requires(Blocks.MUD).requires(Items.WHEAT).unlockedBy("has_mud", (Criterion<?>) has(Blocks.MUD)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.MUD_BRICKS, 4).define((Character) '#', (ItemLike) Blocks.PACKED_MUD).pattern("##").pattern("##").unlockedBy("has_packed_mud", (Criterion<?>) has(Blocks.PACKED_MUD)).save(this.output);
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MUDDY_MANGROVE_ROOTS, 1).requires(Blocks.MUD).requires(Items.MANGROVE_ROOTS).unlockedBy("has_mangrove_roots", (Criterion<?>) has(Blocks.MANGROVE_ROOTS)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Blocks.ACTIVATOR_RAIL, 6).define((Character) '#', (ItemLike) Blocks.REDSTONE_TORCH).define((Character) 'S', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("XSX").pattern("X#X").pattern("XSX").unlockedBy("has_rail", (Criterion<?>) has(Blocks.RAIL)).save(this.output);
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.ANDESITE, 2).requires(Blocks.DIORITE).requires(Blocks.COBBLESTONE).unlockedBy("has_stone", (Criterion<?>) has(Blocks.DIORITE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.ANVIL).define((Character) 'I', (ItemLike) Blocks.IRON_BLOCK).define((Character) 'i', (ItemLike) Items.IRON_INGOT).pattern("III").pattern(" i ").pattern("iii").unlockedBy("has_iron_block", (Criterion<?>) has(Blocks.IRON_BLOCK)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Items.ARMOR_STAND).define((Character) '/', (ItemLike) Items.STICK).define((Character) '_', (ItemLike) Blocks.SMOOTH_STONE_SLAB).pattern("///").pattern(" / ").pattern("/_/").unlockedBy("has_stone_slab", (Criterion<?>) has(Blocks.SMOOTH_STONE_SLAB)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.ARROW, 4).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.FLINT).define((Character) 'Y', (ItemLike) Items.FEATHER).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern("Y").unlockedBy("has_feather", (Criterion<?>) has(Items.FEATHER)).unlockedBy("has_flint", (Criterion<?>) has(Items.FLINT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.BARREL, 1).define((Character) 'P', ItemTags.PLANKS).define((Character) 'S', ItemTags.WOODEN_SLABS).pattern("PSP").pattern("P P").pattern("PSP").unlockedBy("has_planks", (Criterion<?>) has(ItemTags.PLANKS)).unlockedBy("has_wood_slab", (Criterion<?>) has(ItemTags.WOODEN_SLABS)).save(this.output);
        shaped(RecipeCategory.MISC, Blocks.BEACON).define((Character) 'S', (ItemLike) Items.NETHER_STAR).define((Character) 'G', (ItemLike) Blocks.GLASS).define((Character) 'O', (ItemLike) Blocks.OBSIDIAN).pattern("GGG").pattern("GSG").pattern("OOO").unlockedBy("has_nether_star", (Criterion<?>) has(Items.NETHER_STAR)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.BEEHIVE).define((Character) 'P', ItemTags.PLANKS).define((Character) 'H', (ItemLike) Items.HONEYCOMB).pattern("PPP").pattern("HHH").pattern("PPP").unlockedBy("has_honeycomb", (Criterion<?>) has(Items.HONEYCOMB)).save(this.output);
        shapeless(RecipeCategory.FOOD, Items.BEETROOT_SOUP).requires(Items.BOWL).requires(Items.BEETROOT, 6).unlockedBy("has_beetroot", (Criterion<?>) has(Items.BEETROOT)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.black()).requires(Items.INK_SAC).group("black_dye").unlockedBy("has_ink_sac", (Criterion<?>) has(Items.INK_SAC)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.black(), Blocks.WITHER_ROSE, "black_dye");
        shapeless(RecipeCategory.BREWING, Items.BLAZE_POWDER, 2).requires(Items.BLAZE_ROD).unlockedBy("has_blaze_rod", (Criterion<?>) has(Items.BLAZE_ROD)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.blue()).requires(Items.LAPIS_LAZULI).group("blue_dye").unlockedBy("has_lapis_lazuli", (Criterion<?>) has(Items.LAPIS_LAZULI)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.blue(), Blocks.CORNFLOWER, "blue_dye");
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.BLUE_ICE, Blocks.PACKED_ICE);
        shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3).requires(Items.BONE).group("bonemeal").unlockedBy("has_bone", (Criterion<?>) has(Items.BONE)).save(this.output);
        nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory.MISC, Items.BONE_MEAL, RecipeCategory.BUILDING_BLOCKS, Items.BONE_BLOCK, "bone_meal_from_bone_block", "bonemeal");
        shapeless(RecipeCategory.MISC, Items.BOOK).requires(Items.PAPER, 3).requires(Items.LEATHER).unlockedBy("has_paper", (Criterion<?>) has(Items.PAPER)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.BOOKSHELF).define((Character) '#', ItemTags.PLANKS).define((Character) 'X', (ItemLike) Items.BOOK).pattern("###").pattern("XXX").pattern("###").unlockedBy("has_book", (Criterion<?>) has(Items.BOOK)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.BOW).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.STRING).pattern(" #X").pattern("# X").pattern(" #X").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        shaped(RecipeCategory.MISC, Items.BOWL, 4).define((Character) '#', ItemTags.PLANKS).pattern("# #").pattern(" # ").unlockedBy("has_mushroom", (Criterion<?>) has(ItemTags.MUSHROOMS)).unlockedBy("has_mushroom_stew", (Criterion<?>) has(Items.MUSHROOM_STEW)).save(this.output);
        shaped(RecipeCategory.FOOD, Items.BREAD).define((Character) '#', (ItemLike) Items.WHEAT).pattern("###").unlockedBy("has_wheat", (Criterion<?>) has(Items.WHEAT)).save(this.output);
        shaped(RecipeCategory.BREWING, Blocks.BREWING_STAND).define((Character) 'B', (ItemLike) Items.BLAZE_ROD).define((Character) '#', ItemTags.STONE_CRAFTING_MATERIALS).pattern(" B ").pattern("###").unlockedBy("has_blaze_rod", (Criterion<?>) has(Items.BLAZE_ROD)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.BRICKS).define((Character) '#', (ItemLike) Items.BRICK).pattern("##").pattern("##").unlockedBy("has_brick", (Criterion<?>) has(Items.BRICK)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.brown()).requires(Items.COCOA_BEANS).group("brown_dye").unlockedBy("has_cocoa_beans", (Criterion<?>) has(Items.COCOA_BEANS)).save(this.output);
        shaped(RecipeCategory.MISC, Items.BUCKET).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern("# #").pattern(" # ").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.FOOD, Blocks.CAKE).define((Character) 'A', (ItemLike) Items.MILK_BUCKET).define((Character) 'B', (ItemLike) Items.SUGAR).define((Character) 'C', (ItemLike) Items.WHEAT).define((Character) 'E', ItemTags.EGGS).pattern("AAA").pattern("BEB").pattern("CCC").unlockedBy("has_egg", (Criterion<?>) has(ItemTags.EGGS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.CAMPFIRE).define((Character) 'L', ItemTags.LOGS).define((Character) 'S', (ItemLike) Items.STICK).define((Character) 'C', ItemTags.COALS).pattern(" S ").pattern("SCS").pattern("LLL").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).unlockedBy("has_coal", (Criterion<?>) has(ItemTags.COALS)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Items.CARROT_ON_A_STICK).define((Character) '#', (ItemLike) Items.FISHING_ROD).define((Character) 'X', (ItemLike) Items.CARROT).pattern("# ").pattern(" X").unlockedBy("has_carrot", (Criterion<?>) has(Items.CARROT)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Items.WARPED_FUNGUS_ON_A_STICK).define((Character) '#', (ItemLike) Items.FISHING_ROD).define((Character) 'X', (ItemLike) Items.WARPED_FUNGUS).pattern("# ").pattern(" X").unlockedBy("has_warped_fungus", (Criterion<?>) has(Items.WARPED_FUNGUS)).save(this.output);
        shaped(RecipeCategory.BREWING, Blocks.CAULDRON).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern("# #").pattern("# #").pattern("###").unlockedBy("has_water_bucket", (Criterion<?>) has(Items.WATER_BUCKET)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COMPOSTER).define((Character) '#', ItemTags.WOODEN_SLABS).pattern("# #").pattern("# #").pattern("###").unlockedBy("has_wood_slab", (Criterion<?>) has(ItemTags.WOODEN_SLABS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.CHEST).define((Character) '#', ItemTags.PLANKS).pattern("###").pattern("# #").pattern("###").unlockedBy("has_lots_of_items", CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(Optional.empty(), new InventoryChangeTrigger.TriggerInstance.Slots(MinMaxBounds.Ints.atLeast(10), MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY), List.of()))).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COPPER_CHEST.weathering().unaffected()).define((Character) '#', (ItemLike) Items.COPPER_INGOT).define((Character) 'X', (ItemLike) Items.CHEST).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_copper_chest", (Criterion<?>) has(Items.COPPER_CHEST.weathering().unaffected())).save(this.output);
        shapeless(RecipeCategory.TRANSPORTATION, Items.CHEST_MINECART).requires(Blocks.CHEST).requires(Items.MINECART).unlockedBy("has_minecart", (Criterion<?>) has(Items.MINECART)).save(this.output);
        chestBoat(Items.ACACIA_CHEST_BOAT, Items.ACACIA_BOAT);
        chestBoat(Items.BIRCH_CHEST_BOAT, Items.BIRCH_BOAT);
        chestBoat(Items.DARK_OAK_CHEST_BOAT, Items.DARK_OAK_BOAT);
        chestBoat(Items.PALE_OAK_CHEST_BOAT, Items.PALE_OAK_BOAT);
        chestBoat(Items.JUNGLE_CHEST_BOAT, Items.JUNGLE_BOAT);
        chestBoat(Items.OAK_CHEST_BOAT, Items.OAK_BOAT);
        chestBoat(Items.SPRUCE_CHEST_BOAT, Items.SPRUCE_BOAT);
        chestBoat(Items.MANGROVE_CHEST_BOAT, Items.MANGROVE_BOAT);
        chestBoat(Items.POPLAR_CHEST_BOAT, Items.POPLAR_BOAT);
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_QUARTZ_BLOCK, Ingredient.of(Blocks.QUARTZ_SLAB)).unlockedBy("has_chiseled_quartz_block", (Criterion<?>) has(Blocks.CHISELED_QUARTZ_BLOCK)).unlockedBy("has_quartz_block", (Criterion<?>) has(Blocks.QUARTZ_BLOCK)).unlockedBy("has_quartz_pillar", (Criterion<?>) has(Blocks.QUARTZ_PILLAR)).save(this.output);
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_STONE_BRICKS, Ingredient.of(Blocks.STONE_BRICK_SLAB)).unlockedBy("has_tag", (Criterion<?>) has(ItemTags.STONE_BRICKS)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.CLAY, Items.CLAY_BALL);
        shaped(RecipeCategory.TOOLS, Items.CLOCK).define((Character) '#', (ItemLike) Items.GOLD_INGOT).define((Character) 'X', (ItemLike) Items.REDSTONE).pattern(" # ").pattern("#X#").pattern(" # ").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.COAL, RecipeCategory.BUILDING_BLOCKS, Items.COAL_BLOCK);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.COARSE_DIRT, 4).define((Character) 'D', (ItemLike) Blocks.DIRT).define((Character) 'G', (ItemLike) Blocks.GRAVEL).pattern("DG").pattern("GD").unlockedBy("has_gravel", (Criterion<?>) has(Blocks.GRAVEL)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.COMPARATOR).define((Character) '#', (ItemLike) Blocks.REDSTONE_TORCH).define((Character) 'X', (ItemLike) Items.QUARTZ).define((Character) 'I', (ItemLike) Blocks.STONE).pattern(" # ").pattern("#X#").pattern("III").unlockedBy("has_quartz", (Criterion<?>) has(Items.QUARTZ)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.COMPASS).define((Character) '#', (ItemLike) Items.IRON_INGOT).define((Character) 'X', (ItemLike) Items.REDSTONE).pattern(" # ").pattern("#X#").pattern(" # ").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        shaped(RecipeCategory.FOOD, Items.COOKIE, 8).define((Character) '#', (ItemLike) Items.WHEAT).define((Character) 'X', (ItemLike) Items.COCOA_BEANS).pattern("#X#").unlockedBy("has_cocoa", (Criterion<?>) has(Items.COCOA_BEANS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.CRAFTING_TABLE).define((Character) '#', ItemTags.PLANKS).pattern("##").pattern("##").unlockedBy("unlock_right_away", (Criterion<?>) PlayerTrigger.TriggerInstance.tick()).showNotification(false).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.CROSSBOW).define((Character) '~', (ItemLike) Items.STRING).define((Character) '#', (ItemLike) Items.STICK).define((Character) '&', (ItemLike) Items.IRON_INGOT).define((Character) '$', (ItemLike) Blocks.TRIPWIRE_HOOK).pattern("#&#").pattern("~$~").pattern(" # ").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).unlockedBy("has_tripwire_hook", (Criterion<?>) has(Blocks.TRIPWIRE_HOOK)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.LOOM).define((Character) '#', ItemTags.PLANKS).define((Character) '@', (ItemLike) Items.STRING).pattern("@@").pattern("##").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_RED_SANDSTONE, Ingredient.of(Blocks.RED_SANDSTONE_SLAB)).unlockedBy("has_red_sandstone", (Criterion<?>) has(Blocks.RED_SANDSTONE)).unlockedBy("has_chiseled_red_sandstone", (Criterion<?>) has(Blocks.CHISELED_RED_SANDSTONE)).unlockedBy("has_cut_red_sandstone", (Criterion<?>) has(Blocks.CUT_RED_SANDSTONE)).save(this.output);
        chiseled(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_SANDSTONE, Blocks.SANDSTONE_SLAB);
        nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory.MISC, Items.COPPER_INGOT, RecipeCategory.BUILDING_BLOCKS, Items.COPPER_BLOCK.weathering().unaffected(), getSimpleRecipeName(Items.COPPER_INGOT), getItemName(Items.COPPER_INGOT));
        shapeless(RecipeCategory.MISC, Items.COPPER_INGOT, 9).requires(Blocks.COPPER_BLOCK.waxed().unaffected()).group(getItemName(Items.COPPER_INGOT)).unlockedBy(getHasName(Blocks.COPPER_BLOCK.waxed().unaffected()), (Criterion<?>) has(Blocks.COPPER_BLOCK.waxed().unaffected())).save(this.output, getConversionRecipeName(Items.COPPER_INGOT, Blocks.COPPER_BLOCK.waxed().unaffected()));
        waxRecipes(FeatureFlagSet.of(FeatureFlags.VANILLA));
        shapeless(RecipeCategory.MISC, Items.DYE.cyan(), 2).requires(Items.DYE.blue()).requires(Items.DYE.green()).group("cyan_dye").unlockedBy("has_green_dye", (Criterion<?>) has(Items.DYE.green())).unlockedBy("has_blue_dye", (Criterion<?>) has(Items.DYE.blue())).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.DARK_PRISMARINE).define((Character) 'S', (ItemLike) Items.PRISMARINE_SHARD).define((Character) 'I', (ItemLike) Items.DYE.black()).pattern("SSS").pattern("SIS").pattern("SSS").unlockedBy("has_prismarine_shard", (Criterion<?>) has(Items.PRISMARINE_SHARD)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.DAYLIGHT_DETECTOR).define((Character) 'Q', (ItemLike) Items.QUARTZ).define((Character) 'G', (ItemLike) Blocks.GLASS).define((Character) 'W', ItemTags.WOODEN_SLABS).pattern("GGG").pattern("QQQ").pattern("WWW").unlockedBy("has_quartz", (Criterion<?>) has(Items.QUARTZ)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Blocks.DETECTOR_RAIL, 6).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Blocks.STONE_PRESSURE_PLATE).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("X X").pattern("X#X").pattern("XRX").unlockedBy("has_rail", (Criterion<?>) has(Blocks.RAIL)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.DIAMOND_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.DIAMOND, RecipeCategory.BUILDING_BLOCKS, Items.DIAMOND_BLOCK);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_BOOTS).define((Character) 'X', (ItemLike) Items.DIAMOND).pattern("X X").pattern("X X").unlockedBy("has_diamond", (Criterion<?>) has(Items.DIAMOND)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_CHESTPLATE).define((Character) 'X', (ItemLike) Items.DIAMOND).pattern("X X").pattern("XXX").pattern("XXX").unlockedBy("has_diamond", (Criterion<?>) has(Items.DIAMOND)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_HELMET).define((Character) 'X', (ItemLike) Items.DIAMOND).pattern("XXX").pattern("X X").unlockedBy("has_diamond", (Criterion<?>) has(Items.DIAMOND)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.DIAMOND_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_LEGGINGS).define((Character) 'X', (ItemLike) Items.DIAMOND).pattern("XXX").pattern("X X").pattern("X X").unlockedBy("has_diamond", (Criterion<?>) has(Items.DIAMOND)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.DIAMOND_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.DIAMOND_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.DIAMOND_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.DIAMOND_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_diamond", (Criterion<?>) has(ItemTags.DIAMOND_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.DIORITE, 2).define((Character) 'Q', (ItemLike) Items.QUARTZ).define((Character) 'C', (ItemLike) Blocks.COBBLESTONE).pattern("CQ").pattern("QC").unlockedBy("has_quartz", (Criterion<?>) has(Items.QUARTZ)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.DISPENSER).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Blocks.COBBLESTONE).define((Character) 'X', (ItemLike) Items.BOW).pattern("###").pattern("#X#").pattern("#R#").unlockedBy("has_bow", (Criterion<?>) has(Items.BOW)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.DRIPSTONE_BLOCK, Items.POINTED_DRIPSTONE);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.SULFUR, 1).define((Character) '#', (ItemLike) Blocks.SULFUR_SPIKE).pattern("##").pattern("##").unlockedBy(getHasName(Blocks.SULFUR_SPIKE), (Criterion<?>) has(Blocks.SULFUR_SPIKE)).save(this.output, "sulfur_from_sulfur_spikes");
        shaped(RecipeCategory.REDSTONE, Blocks.DROPPER).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Blocks.COBBLESTONE).pattern("###").pattern("# #").pattern("#R#").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.EMERALD, RecipeCategory.BUILDING_BLOCKS, Items.EMERALD_BLOCK);
        shaped(RecipeCategory.DECORATIONS, Blocks.ENCHANTING_TABLE).define((Character) 'B', (ItemLike) Items.BOOK).define((Character) '#', (ItemLike) Blocks.OBSIDIAN).define((Character) 'D', (ItemLike) Items.DIAMOND).pattern(" B ").pattern("D#D").pattern("###").unlockedBy("has_obsidian", (Criterion<?>) has(Blocks.OBSIDIAN)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.ENDER_CHEST).define((Character) '#', (ItemLike) Blocks.OBSIDIAN).define((Character) 'E', (ItemLike) Items.ENDER_EYE).pattern("###").pattern("#E#").pattern("###").unlockedBy("has_ender_eye", (Criterion<?>) has(Items.ENDER_EYE)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.ENDER_EYE).requires(Items.ENDER_PEARL).requires(Items.BLAZE_POWDER).unlockedBy("has_blaze_powder", (Criterion<?>) has(Items.BLAZE_POWDER)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Items.END_CRYSTAL).define((Character) 'T', (ItemLike) Items.GHAST_TEAR).define((Character) 'E', (ItemLike) Items.ENDER_EYE).define((Character) 'G', (ItemLike) Blocks.GLASS).pattern("GGG").pattern("GEG").pattern("GTG").unlockedBy("has_ender_eye", (Criterion<?>) has(Items.ENDER_EYE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.END_ROD, 4).define((Character) '#', (ItemLike) Items.POPPED_CHORUS_FRUIT).define((Character) '/', (ItemLike) Items.BLAZE_ROD).pattern("/").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_chorus_fruit_popped", (Criterion<?>) has(Items.POPPED_CHORUS_FRUIT)).save(this.output);
        shapeless(RecipeCategory.BREWING, Items.FERMENTED_SPIDER_EYE).requires(Items.SPIDER_EYE).requires(Blocks.BROWN_MUSHROOM).requires(Items.SUGAR).unlockedBy("has_spider_eye", (Criterion<?>) has(Items.SPIDER_EYE)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.FIRE_CHARGE, 3).requires(Items.GUNPOWDER).requires(Items.BLAZE_POWDER).requires(Ingredient.of(Items.COAL, Items.CHARCOAL)).unlockedBy("has_blaze_powder", (Criterion<?>) has(Items.BLAZE_POWDER)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.FIREWORK_ROCKET, 3).requires(Items.GUNPOWDER).requires(Items.PAPER).unlockedBy("has_gunpowder", (Criterion<?>) has(Items.GUNPOWDER)).save(this.output, "firework_rocket_simple");
        shaped(RecipeCategory.TOOLS, Items.FISHING_ROD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.STRING).pattern("  #").pattern(" #X").pattern("# X").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        shapeless(RecipeCategory.TOOLS, Items.FLINT_AND_STEEL).requires(Items.IRON_INGOT).requires(Items.FLINT).unlockedBy("has_flint", (Criterion<?>) has(Items.FLINT)).unlockedBy("has_obsidian", (Criterion<?>) has(Blocks.OBSIDIAN)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.FLOWER_POT).define((Character) '#', (ItemLike) Items.BRICK).pattern("# #").pattern(" # ").unlockedBy("has_brick", (Criterion<?>) has(Items.BRICK)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.FURNACE).define((Character) '#', ItemTags.STONE_CRAFTING_MATERIALS).pattern("###").pattern("# #").pattern("###").unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_CRAFTING_MATERIALS)).save(this.output);
        shapeless(RecipeCategory.TRANSPORTATION, Items.FURNACE_MINECART).requires(Blocks.FURNACE).requires(Items.MINECART).unlockedBy("has_minecart", (Criterion<?>) has(Items.MINECART)).save(this.output);
        shaped(RecipeCategory.BREWING, Items.GLASS_BOTTLE, 3).define((Character) '#', (ItemLike) Blocks.GLASS).pattern("# #").pattern(" # ").unlockedBy("has_glass", (Criterion<?>) has(Blocks.GLASS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.GLASS_PANE, 16).define((Character) '#', (ItemLike) Blocks.GLASS).pattern("###").pattern("###").unlockedBy("has_glass", (Criterion<?>) has(Blocks.GLASS)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.GLOWSTONE, Items.GLOWSTONE_DUST);
        shapeless(RecipeCategory.DECORATIONS, Items.GLOW_ITEM_FRAME).requires(Items.ITEM_FRAME).requires(Items.GLOW_INK_SAC).unlockedBy("has_item_frame", (Criterion<?>) has(Items.ITEM_FRAME)).unlockedBy("has_glow_ink_sac", (Criterion<?>) has(Items.GLOW_INK_SAC)).save(this.output);
        shaped(RecipeCategory.FOOD, Items.GOLDEN_APPLE).define((Character) '#', (ItemLike) Items.GOLD_INGOT).define((Character) 'X', (ItemLike) Items.APPLE).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_gold_ingot", (Criterion<?>) has(Items.GOLD_INGOT)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.GOLDEN_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_BOOTS).define((Character) 'X', (ItemLike) Items.GOLD_INGOT).pattern("X X").pattern("X X").unlockedBy("has_gold_ingot", (Criterion<?>) has(Items.GOLD_INGOT)).save(this.output);
        shaped(RecipeCategory.BREWING, Items.GOLDEN_CARROT).define((Character) '#', (ItemLike) Items.GOLD_NUGGET).define((Character) 'X', (ItemLike) Items.CARROT).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_gold_nugget", (Criterion<?>) has(Items.GOLD_NUGGET)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_CHESTPLATE).define((Character) 'X', (ItemLike) Items.GOLD_INGOT).pattern("X X").pattern("XXX").pattern("XXX").unlockedBy("has_gold_ingot", (Criterion<?>) has(Items.GOLD_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_HELMET).define((Character) 'X', (ItemLike) Items.GOLD_INGOT).pattern("XXX").pattern("X X").unlockedBy("has_gold_ingot", (Criterion<?>) has(Items.GOLD_INGOT)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.GOLDEN_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_LEGGINGS).define((Character) 'X', (ItemLike) Items.GOLD_INGOT).pattern("XXX").pattern("X X").pattern("X X").unlockedBy("has_gold_ingot", (Criterion<?>) has(Items.GOLD_INGOT)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.GOLDEN_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Blocks.POWERED_RAIL, 6).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.GOLD_INGOT).pattern("X X").pattern("X#X").pattern("XRX").unlockedBy("has_rail", (Criterion<?>) has(Blocks.RAIL)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.GOLDEN_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.GOLDEN_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.GOLD_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_gold_ingot", (Criterion<?>) has(ItemTags.GOLD_TOOL_MATERIALS)).save(this.output);
        nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory.MISC, Items.GOLD_INGOT, RecipeCategory.BUILDING_BLOCKS, Items.GOLD_BLOCK, "gold_ingot_from_gold_block", "gold_ingot");
        nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, Items.GOLD_NUGGET, RecipeCategory.MISC, Items.GOLD_INGOT, "gold_ingot_from_nuggets", "gold_ingot");
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.GRANITE).requires(Blocks.DIORITE).requires(Items.QUARTZ).unlockedBy("has_quartz", (Criterion<?>) has(Items.QUARTZ)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.gray(), 2).requires(Items.DYE.black()).requires(Items.DYE.white()).group("gray_dye").unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).unlockedBy("has_black_dye", (Criterion<?>) has(Items.DYE.black())).save(this.output);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.HAY_BLOCK, Items.WHEAT);
        pressurePlate(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, Items.IRON_INGOT);
        shapeless(RecipeCategory.FOOD, Items.HONEY_BOTTLE, 4).requires(Items.HONEY_BLOCK).requires(Items.GLASS_BOTTLE, 4).unlockedBy("has_honey_block", (Criterion<?>) has(Blocks.HONEY_BLOCK)).save(this.output);
        twoByTwoPacker(RecipeCategory.REDSTONE, Blocks.HONEY_BLOCK, Items.HONEY_BOTTLE);
        twoByTwoPacker(RecipeCategory.DECORATIONS, Blocks.HONEYCOMB_BLOCK, Items.HONEYCOMB);
        shaped(RecipeCategory.REDSTONE, Blocks.HOPPER).define((Character) 'C', (ItemLike) Blocks.CHEST).define((Character) 'I', (ItemLike) Items.IRON_INGOT).pattern("I I").pattern("ICI").pattern(" I ").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shapeless(RecipeCategory.TRANSPORTATION, Items.HOPPER_MINECART).requires(Blocks.HOPPER).requires(Items.MINECART).unlockedBy("has_minecart", (Criterion<?>) has(Items.MINECART)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.IRON_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.IRON_BARS, 16).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern("###").pattern("###").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COPPER_BARS.weathering().unaffected(), 16).define((Character) '#', (ItemLike) Items.COPPER_INGOT).pattern("###").pattern("###").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.IRON_BOOTS).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("X X").pattern("X X").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.IRON_CHESTPLATE).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("X X").pattern("XXX").pattern("XXX").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        doorBuilder(Blocks.IRON_DOOR, Ingredient.of(Items.IRON_INGOT)).unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.IRON_HELMET).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("XXX").pattern("X X").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.IRON_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory.MISC, Items.IRON_INGOT, RecipeCategory.BUILDING_BLOCKS, Items.IRON_BLOCK, "iron_ingot_from_iron_block", "iron_ingot");
        nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, Items.IRON_NUGGET, RecipeCategory.MISC, Items.IRON_INGOT, "iron_ingot_from_nuggets", "iron_ingot");
        shaped(RecipeCategory.COMBAT, Items.IRON_LEGGINGS).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("XXX").pattern("X X").pattern("X X").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.IRON_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.IRON_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.IRON_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.IRON_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.IRON_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_iron_ingot", (Criterion<?>) has(ItemTags.IRON_TOOL_MATERIALS)).save(this.output);
        twoByTwoPacker(RecipeCategory.REDSTONE, Blocks.IRON_TRAPDOOR, Items.IRON_INGOT);
        shaped(RecipeCategory.DECORATIONS, Items.STRAW_BED, 4).define((Character) 'X', (ItemLike) Items.HAY_BLOCK).pattern("XXX").unlockedBy("has_hay_block", (Criterion<?>) has(Items.HAY_BLOCK)).unlockedBy("has_straw_bed", (Criterion<?>) has(Items.STRAW_BED)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Items.ITEM_FRAME).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.JUKEBOX).define((Character) '#', ItemTags.PLANKS).define((Character) 'X', (ItemLike) Items.DIAMOND).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_diamond", (Criterion<?>) has(Items.DIAMOND)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.LADDER, 3).define((Character) '#', (ItemLike) Items.STICK).pattern("# #").pattern("###").pattern("# #").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.LAPIS_LAZULI, RecipeCategory.BUILDING_BLOCKS, Items.LAPIS_BLOCK);
        shaped(RecipeCategory.TOOLS, Items.LEAD, 2).define((Character) '~', (ItemLike) Items.STRING).pattern("~~ ").pattern("~~ ").pattern("  ~").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.NAME_TAG).define((Character) 'X', ItemTags.METAL_NUGGETS).define((Character) '#', (ItemLike) Items.PAPER).pattern(" X").pattern("# ").unlockedBy("has_metal_nugget", (Criterion<?>) has(ItemTags.METAL_NUGGETS)).unlockedBy("has_paper", (Criterion<?>) has(Items.PAPER)).unlockedBy("has_name_tag", (Criterion<?>) has(Items.NAME_TAG)).save(this.output);
        twoByTwoPacker(RecipeCategory.MISC, Items.LEATHER, Items.RABBIT_HIDE);
        shaped(RecipeCategory.COMBAT, Items.LEATHER_BOOTS).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("X X").pattern("X X").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.LEATHER_CHESTPLATE).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("X X").pattern("XXX").pattern("XXX").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.LEATHER_HELMET).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("XXX").pattern("X X").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.LEATHER_LEGGINGS).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("XXX").pattern("X X").pattern("X X").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.MISC, Items.LEATHER_HORSE_ARMOR).define((Character) 'X', (ItemLike) Items.LEATHER).pattern("X X").pattern("XXX").pattern("X X").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.SADDLE).define((Character) 'X', (ItemLike) Items.LEATHER).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern(" X ").pattern("X#X").unlockedBy("has_leather", (Criterion<?>) has(Items.LEATHER)).save(this.output);
        nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, Items.COPPER_NUGGET, RecipeCategory.MISC, Items.COPPER_INGOT, "copper_ingot_from_nuggets", "copper_ingot");
        shaped(RecipeCategory.TOOLS, Items.COPPER_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.COPPER_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.COPPER_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.COPPER_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.COPPER_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_copper_ingot", (Criterion<?>) has(ItemTags.COPPER_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_BOOTS).define((Character) 'X', (ItemLike) Items.COPPER_INGOT).pattern("X X").pattern("X X").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_CHESTPLATE).define((Character) 'X', (ItemLike) Items.COPPER_INGOT).pattern("X X").pattern("XXX").pattern("XXX").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_HELMET).define((Character) 'X', (ItemLike) Items.COPPER_INGOT).pattern("XXX").pattern("X X").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.COPPER_LEGGINGS).define((Character) 'X', (ItemLike) Items.COPPER_INGOT).pattern("XXX").pattern("X X").pattern("X X").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.LECTERN).define((Character) 'S', ItemTags.WOODEN_SLABS).define((Character) 'B', (ItemLike) Blocks.BOOKSHELF).pattern("SSS").pattern(" B ").pattern(" S ").unlockedBy("has_book", (Criterion<?>) has(Items.BOOK)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.LEVER).define((Character) '#', (ItemLike) Blocks.COBBLESTONE).define((Character) 'X', (ItemLike) Items.STICK).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_cobblestone", (Criterion<?>) has(Blocks.COBBLESTONE)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.lightBlue(), Blocks.BLUE_ORCHID, "light_blue_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.lightBlue(), 2).requires(Items.DYE.blue()).requires(Items.DYE.white()).group("light_blue_dye").unlockedBy("has_blue_dye", (Criterion<?>) has(Items.DYE.blue())).unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).save(this.output, "light_blue_dye_from_blue_white_dye");
        oneToOneConversionRecipe(Items.DYE.lightGray(), Blocks.AZURE_BLUET, "light_gray_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.lightGray(), 2).requires(Items.DYE.gray()).requires(Items.DYE.white()).group("light_gray_dye").unlockedBy("has_gray_dye", (Criterion<?>) has(Items.DYE.gray())).unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).save(this.output, "light_gray_dye_from_gray_white_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.lightGray(), 3).requires(Items.DYE.black()).requires(Items.DYE.white(), 2).group("light_gray_dye").unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).unlockedBy("has_black_dye", (Criterion<?>) has(Items.DYE.black())).save(this.output, "light_gray_dye_from_black_white_dye");
        oneToOneConversionRecipe(Items.DYE.lightGray(), Blocks.OXEYE_DAISY, "light_gray_dye");
        oneToOneConversionRecipe(Items.DYE.lightGray(), Blocks.WHITE_TULIP, "light_gray_dye");
        pressurePlate(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, Items.GOLD_INGOT);
        shaped(RecipeCategory.REDSTONE, Blocks.LIGHTNING_ROD.weathering().unaffected()).define((Character) '#', (ItemLike) Items.COPPER_INGOT).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.lime(), 2).requires(Items.DYE.green()).requires(Items.DYE.white()).unlockedBy("has_green_dye", (Criterion<?>) has(Items.DYE.green())).unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.JACK_O_LANTERN).define((Character) 'A', (ItemLike) Blocks.CARVED_PUMPKIN).define((Character) 'B', (ItemLike) Blocks.TORCH).pattern("A").pattern("B").unlockedBy("has_carved_pumpkin", (Criterion<?>) has(Blocks.CARVED_PUMPKIN)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.magenta(), Blocks.ALLIUM, "magenta_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.magenta(), 4).requires(Items.DYE.blue()).requires(Items.DYE.red(), 2).requires(Items.DYE.white()).group("magenta_dye").unlockedBy("has_blue_dye", (Criterion<?>) has(Items.DYE.blue())).unlockedBy("has_rose_red", (Criterion<?>) has(Items.DYE.red())).unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).save(this.output, "magenta_dye_from_blue_red_white_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.magenta(), 3).requires(Items.DYE.blue()).requires(Items.DYE.red()).requires(Items.DYE.pink()).group("magenta_dye").unlockedBy("has_pink_dye", (Criterion<?>) has(Items.DYE.pink())).unlockedBy("has_blue_dye", (Criterion<?>) has(Items.DYE.blue())).unlockedBy("has_red_dye", (Criterion<?>) has(Items.DYE.red())).save(this.output, "magenta_dye_from_blue_red_pink");
        oneToOneConversionRecipe(Items.DYE.magenta(), Blocks.LILAC, "magenta_dye", 2);
        shapeless(RecipeCategory.MISC, Items.DYE.magenta(), 2).requires(Items.DYE.purple()).requires(Items.DYE.pink()).group("magenta_dye").unlockedBy("has_pink_dye", (Criterion<?>) has(Items.DYE.pink())).unlockedBy("has_purple_dye", (Criterion<?>) has(Items.DYE.purple())).save(this.output, "magenta_dye_from_purple_and_pink");
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.MAGMA_BLOCK, Items.MAGMA_CREAM);
        shapeless(RecipeCategory.BREWING, Items.MAGMA_CREAM).requires(Items.BLAZE_POWDER).requires(Items.SLIME_BALL).unlockedBy("has_blaze_powder", (Criterion<?>) has(Items.BLAZE_POWDER)).save(this.output);
        shaped(RecipeCategory.MISC, Items.MAP).define((Character) '#', (ItemLike) Items.PAPER).define((Character) 'X', (ItemLike) Items.COMPASS).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_compass", (Criterion<?>) has(Items.COMPASS)).save(this.output);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.MELON, Items.MELON_SLICE, "has_melon");
        shapeless(RecipeCategory.MISC, Items.MELON_SEEDS).requires(Items.MELON_SLICE).unlockedBy("has_melon", (Criterion<?>) has(Items.MELON_SLICE)).save(this.output);
        shaped(RecipeCategory.TRANSPORTATION, Items.MINECART).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern("# #").pattern("###").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_COBBLESTONE).requires(Blocks.COBBLESTONE).requires(Blocks.VINE).group("mossy_cobblestone").unlockedBy("has_vine", (Criterion<?>) has(Blocks.VINE)).save(this.output, getConversionRecipeName(Blocks.MOSSY_COBBLESTONE, Blocks.VINE));
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_STONE_BRICKS).requires(Blocks.STONE_BRICKS).requires(Blocks.VINE).group("mossy_stone_bricks").unlockedBy("has_vine", (Criterion<?>) has(Blocks.VINE)).save(this.output, getConversionRecipeName(Blocks.MOSSY_STONE_BRICKS, Blocks.VINE));
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_COBBLESTONE).requires(Blocks.COBBLESTONE).requires(Blocks.MOSS_BLOCK).group("mossy_cobblestone").unlockedBy("has_moss_block", (Criterion<?>) has(Blocks.MOSS_BLOCK)).save(this.output, getConversionRecipeName(Blocks.MOSSY_COBBLESTONE, Blocks.MOSS_BLOCK));
        shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_STONE_BRICKS).requires(Blocks.STONE_BRICKS).requires(Blocks.MOSS_BLOCK).group("mossy_stone_bricks").unlockedBy("has_moss_block", (Criterion<?>) has(Blocks.MOSS_BLOCK)).save(this.output, getConversionRecipeName(Blocks.MOSSY_STONE_BRICKS, Blocks.MOSS_BLOCK));
        shapeless(RecipeCategory.FOOD, Items.MUSHROOM_STEW).requires(ItemTags.MUSHROOMS).requires(ItemTags.MUSHROOMS).requires(Items.BOWL).group("mushroom_stew").unlockedBy("has_mushroom_stew", (Criterion<?>) has(Items.MUSHROOM_STEW)).unlockedBy("has_bowl", (Criterion<?>) has(Items.BOWL)).unlockedBy("has_mushroom", (Criterion<?>) has(ItemTags.MUSHROOMS)).save(this.output);
        BuiltInRegistries.ITEM.stream().forEach(item -> {
            SuspiciousEffectHolder effectHolder = SuspiciousEffectHolder.tryGet(item);
            if (effectHolder != null) {
                suspiciousStew(item, effectHolder);
            }
        });
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.NETHER_BRICKS, Items.NETHER_BRICK);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.RESIN_BRICKS, Items.RESIN_BRICK);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.RESIN_CLUMP, RecipeCategory.BUILDING_BLOCKS, Items.RESIN_BLOCK);
        shaped(RecipeCategory.MISC, Blocks.CREAKING_HEART).define((Character) 'R', (ItemLike) Items.RESIN_BLOCK).define((Character) 'L', (ItemLike) Blocks.PALE_OAK_LOG).pattern(" L ").pattern(" R ").pattern(" L ").unlockedBy("has_resin_block", (Criterion<?>) has(Items.RESIN_BLOCK)).save(this.output);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.NETHER_WART_BLOCK, Items.NETHER_WART);
        shaped(RecipeCategory.REDSTONE, Blocks.NOTE_BLOCK).define((Character) '#', ItemTags.PLANKS).define((Character) 'X', (ItemLike) Items.REDSTONE).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.OBSERVER).define((Character) 'Q', (ItemLike) Items.QUARTZ).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Blocks.COBBLESTONE).pattern("###").pattern("RRQ").pattern("###").unlockedBy("has_quartz", (Criterion<?>) has(Items.QUARTZ)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.orange(), Blocks.ORANGE_TULIP, "orange_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.orange(), 2).requires(Items.DYE.red()).requires(Items.DYE.yellow()).group("orange_dye").unlockedBy("has_red_dye", (Criterion<?>) has(Items.DYE.red())).unlockedBy("has_yellow_dye", (Criterion<?>) has(Items.DYE.yellow())).save(this.output, "orange_dye_from_red_yellow");
        shaped(RecipeCategory.DECORATIONS, Items.PAINTING).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOOL).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_wool", (Criterion<?>) has(ItemTags.WOOL)).save(this.output);
        shaped(RecipeCategory.MISC, Items.PAPER, 3).define((Character) '#', (ItemLike) Blocks.SUGAR_CANE).pattern("###").unlockedBy("has_reeds", (Criterion<?>) has(Blocks.SUGAR_CANE)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.QUARTZ_PILLAR, 2).define((Character) '#', (ItemLike) Blocks.QUARTZ_BLOCK).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_chiseled_quartz_block", (Criterion<?>) has(Blocks.CHISELED_QUARTZ_BLOCK)).unlockedBy("has_quartz_block", (Criterion<?>) has(Blocks.QUARTZ_BLOCK)).unlockedBy("has_quartz_pillar", (Criterion<?>) has(Blocks.QUARTZ_PILLAR)).save(this.output);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.PACKED_ICE, Blocks.ICE);
        oneToOneConversionRecipe(Items.DYE.pink(), Blocks.PEONY, "pink_dye", 2);
        oneToOneConversionRecipe(Items.DYE.pink(), Blocks.PINK_TULIP, "pink_dye");
        oneToOneConversionRecipe(Items.DYE.pink(), Blocks.CACTUS_FLOWER, "pink_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.pink(), 2).requires(Items.DYE.red()).requires(Items.DYE.white()).group("pink_dye").unlockedBy("has_white_dye", (Criterion<?>) has(Items.DYE.white())).unlockedBy("has_red_dye", (Criterion<?>) has(Items.DYE.red())).save(this.output, "pink_dye_from_red_white_dye");
        shaped(RecipeCategory.REDSTONE, Blocks.PISTON).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) '#', (ItemLike) Blocks.COBBLESTONE).define((Character) 'T', ItemTags.PLANKS).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("TTT").pattern("#X#").pattern("#R#").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        polished(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_BASALT, Blocks.BASALT);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.PRISMARINE, Items.PRISMARINE_SHARD);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.PRISMARINE_BRICKS, Items.PRISMARINE_SHARD);
        shapeless(RecipeCategory.FOOD, Items.PUMPKIN_PIE).requires(Blocks.PUMPKIN).requires(Items.SUGAR).requires(ItemTags.EGGS).unlockedBy("has_carved_pumpkin", (Criterion<?>) has(Blocks.CARVED_PUMPKIN)).unlockedBy("has_pumpkin", (Criterion<?>) has(Blocks.PUMPKIN)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.PUMPKIN_SEEDS, 4).requires(Blocks.PUMPKIN).unlockedBy("has_pumpkin", (Criterion<?>) has(Blocks.PUMPKIN)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.purple(), 2).requires(Items.DYE.blue()).requires(Items.DYE.red()).unlockedBy("has_blue_dye", (Criterion<?>) has(Items.DYE.blue())).unlockedBy("has_red_dye", (Criterion<?>) has(Items.DYE.red())).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SHULKER_BOX).define((Character) '#', (ItemLike) Blocks.CHEST).define((Character) '-', (ItemLike) Items.SHULKER_SHELL).pattern("-").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern("-").unlockedBy("has_shulker_shell", (Criterion<?>) has(Items.SHULKER_SHELL)).save(this.output);
        ColorCollection.zipApply(Items.DYE, Items.DYED_SHULKER_BOX, x$010, x$110 -> {
            this.dyedShulkerBoxRecipe(x$010, x$110);
        });
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.PURPUR_BLOCK, 4).define((Character) 'F', (ItemLike) Items.POPPED_CHORUS_FRUIT).pattern("FF").pattern("FF").unlockedBy("has_chorus_fruit_popped", (Criterion<?>) has(Items.POPPED_CHORUS_FRUIT)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.PURPUR_PILLAR).define((Character) '#', (ItemLike) Blocks.PURPUR_SLAB).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_purpur_block", (Criterion<?>) has(Blocks.PURPUR_BLOCK)).save(this.output);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.PURPUR_SLAB, Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR)).unlockedBy("has_purpur_block", has(Blocks.PURPUR_BLOCK)).save(this.output);
        stairBuilder(Blocks.PURPUR_STAIRS, Ingredient.of(Blocks.PURPUR_BLOCK, Blocks.PURPUR_PILLAR)).unlockedBy("has_purpur_block", has(Blocks.PURPUR_BLOCK)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.QUARTZ_BLOCK, Items.QUARTZ);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.QUARTZ_BRICKS, 4).define((Character) '#', (ItemLike) Blocks.QUARTZ_BLOCK).pattern("##").pattern("##").unlockedBy("has_quartz_block", (Criterion<?>) has(Blocks.QUARTZ_BLOCK)).save(this.output);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.QUARTZ_SLAB, Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR)).unlockedBy("has_chiseled_quartz_block", has(Blocks.CHISELED_QUARTZ_BLOCK)).unlockedBy("has_quartz_block", has(Blocks.QUARTZ_BLOCK)).unlockedBy("has_quartz_pillar", has(Blocks.QUARTZ_PILLAR)).save(this.output);
        stairBuilder(Blocks.QUARTZ_STAIRS, Ingredient.of(Blocks.CHISELED_QUARTZ_BLOCK, Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_PILLAR)).unlockedBy("has_chiseled_quartz_block", has(Blocks.CHISELED_QUARTZ_BLOCK)).unlockedBy("has_quartz_block", has(Blocks.QUARTZ_BLOCK)).unlockedBy("has_quartz_pillar", has(Blocks.QUARTZ_PILLAR)).save(this.output);
        shapeless(RecipeCategory.FOOD, Items.RABBIT_STEW).requires(Items.BAKED_POTATO).requires(Items.COOKED_RABBIT).requires(Items.BOWL).requires(Items.CARROT).requires(Blocks.BROWN_MUSHROOM).group("rabbit_stew").unlockedBy("has_cooked_rabbit", (Criterion<?>) has(Items.COOKED_RABBIT)).save(this.output, getConversionRecipeName(Items.RABBIT_STEW, Items.BROWN_MUSHROOM));
        shapeless(RecipeCategory.FOOD, Items.RABBIT_STEW).requires(Items.BAKED_POTATO).requires(Items.COOKED_RABBIT).requires(Items.BOWL).requires(Items.CARROT).requires(Blocks.RED_MUSHROOM).group("rabbit_stew").unlockedBy("has_cooked_rabbit", (Criterion<?>) has(Items.COOKED_RABBIT)).save(this.output, getConversionRecipeName(Items.RABBIT_STEW, Items.RED_MUSHROOM));
        shapeless(RecipeCategory.FOOD, Items.RABBIT_STEW).requires(Items.BAKED_POTATO).requires(Items.COOKED_RABBIT).requires(Items.BOWL).requires(Items.CARROT).requires(Blocks.SHELF_MUSHROOM).group("rabbit_stew").unlockedBy("has_cooked_rabbit", (Criterion<?>) has(Items.COOKED_RABBIT)).save(this.output, getConversionRecipeName(Items.RABBIT_STEW, Items.SHELF_MUSHROOM));
        shaped(RecipeCategory.TRANSPORTATION, Blocks.RAIL, 16).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.IRON_INGOT).pattern("X X").pattern("X#X").pattern("X X").unlockedBy("has_minecart", (Criterion<?>) has(Items.MINECART)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.REDSTONE, Items.REDSTONE, RecipeCategory.REDSTONE, Items.REDSTONE_BLOCK);
        shaped(RecipeCategory.REDSTONE, Blocks.REDSTONE_LAMP).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) 'G', (ItemLike) Blocks.GLOWSTONE).pattern(" R ").pattern("RGR").pattern(" R ").unlockedBy("has_glowstone", (Criterion<?>) has(Blocks.GLOWSTONE)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.REDSTONE_TORCH).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', (ItemLike) Items.REDSTONE).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.red(), Items.BEETROOT, "red_dye");
        oneToOneConversionRecipe(Items.DYE.red(), Blocks.POPPY, "red_dye");
        oneToOneConversionRecipe(Items.DYE.red(), Blocks.ROSE_BUSH, "red_dye", 2);
        oneToOneConversionRecipe(Items.DYE.orange(), Blocks.OPEN_EYEBLOSSOM, "orange_dye");
        oneToOneConversionRecipe(Items.DYE.gray(), Blocks.CLOSED_EYEBLOSSOM, "gray_dye");
        shapeless(RecipeCategory.MISC, Items.DYE.red()).requires(Blocks.RED_TULIP).group("red_dye").unlockedBy("has_red_flower", (Criterion<?>) has(Blocks.RED_TULIP)).save(this.output, "red_dye_from_tulip");
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.RED_NETHER_BRICKS).define((Character) 'W', (ItemLike) Items.NETHER_WART).define((Character) 'N', (ItemLike) Items.NETHER_BRICK).pattern("NW").pattern("WN").unlockedBy("has_nether_wart", (Criterion<?>) has(Items.NETHER_WART)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.RED_SANDSTONE).define((Character) '#', (ItemLike) Blocks.RED_SAND).pattern("##").pattern("##").unlockedBy("has_sand", (Criterion<?>) has(Blocks.RED_SAND)).save(this.output);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.RED_SANDSTONE_SLAB, Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE)).unlockedBy("has_red_sandstone", has(Blocks.RED_SANDSTONE)).unlockedBy("has_chiseled_red_sandstone", has(Blocks.CHISELED_RED_SANDSTONE)).save(this.output);
        stairBuilder(Blocks.RED_SANDSTONE_STAIRS, Ingredient.of(Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE)).unlockedBy("has_red_sandstone", has(Blocks.RED_SANDSTONE)).unlockedBy("has_chiseled_red_sandstone", has(Blocks.CHISELED_RED_SANDSTONE)).unlockedBy("has_cut_red_sandstone", has(Blocks.CUT_RED_SANDSTONE)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.REPEATER).define((Character) '#', (ItemLike) Blocks.REDSTONE_TORCH).define((Character) 'X', (ItemLike) Items.REDSTONE).define((Character) 'I', (ItemLike) Blocks.STONE).pattern("#X#").pattern("III").unlockedBy("has_redstone_torch", (Criterion<?>) has(Blocks.REDSTONE_TORCH)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.SANDSTONE, Blocks.SAND);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.SANDSTONE_SLAB, Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE)).unlockedBy("has_sandstone", has(Blocks.SANDSTONE)).unlockedBy("has_chiseled_sandstone", has(Blocks.CHISELED_SANDSTONE)).save(this.output);
        stairBuilder(Blocks.SANDSTONE_STAIRS, Ingredient.of(Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE)).unlockedBy("has_sandstone", has(Blocks.SANDSTONE)).unlockedBy("has_chiseled_sandstone", has(Blocks.CHISELED_SANDSTONE)).unlockedBy("has_cut_sandstone", has(Blocks.CUT_SANDSTONE)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.SEA_LANTERN).define((Character) 'S', (ItemLike) Items.PRISMARINE_SHARD).define((Character) 'C', (ItemLike) Items.PRISMARINE_CRYSTALS).pattern("SCS").pattern("CCC").pattern("SCS").unlockedBy("has_prismarine_crystals", (Criterion<?>) has(Items.PRISMARINE_CRYSTALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.SHEARS).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern(" #").pattern("# ").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.SHIELD).define((Character) 'W', ItemTags.WOODEN_TOOL_MATERIALS).define((Character) 'o', (ItemLike) Items.IRON_INGOT).pattern("WoW").pattern("WWW").pattern(" W ").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.SLIME_BALL, RecipeCategory.REDSTONE, Items.SLIME_BLOCK);
        cut(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_RED_SANDSTONE, Blocks.RED_SANDSTONE);
        cut(RecipeCategory.BUILDING_BLOCKS, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.SNOW_BLOCK, Items.SNOWBALL);
        shaped(RecipeCategory.DECORATIONS, Blocks.SNOW, 6).define((Character) '#', (ItemLike) Blocks.SNOW_BLOCK).pattern("###").unlockedBy("has_snowball", (Criterion<?>) has(Items.SNOWBALL)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SOUL_CAMPFIRE).define((Character) 'L', ItemTags.LOGS).define((Character) 'S', (ItemLike) Items.STICK).define((Character) '#', ItemTags.SOUL_FIRE_BASE_BLOCKS).pattern(" S ").pattern("S#S").pattern("LLL").unlockedBy("has_soul_sand", (Criterion<?>) has(ItemTags.SOUL_FIRE_BASE_BLOCKS)).save(this.output);
        shaped(RecipeCategory.BREWING, Items.GLISTERING_MELON_SLICE).define((Character) '#', (ItemLike) Items.GOLD_NUGGET).define((Character) 'X', (ItemLike) Items.MELON_SLICE).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_melon", (Criterion<?>) has(Items.MELON_SLICE)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.SPECTRAL_ARROW, 2).define((Character) '#', (ItemLike) Items.GLOWSTONE_DUST).define((Character) 'X', (ItemLike) Items.ARROW).pattern(" # ").pattern("#X#").pattern(" # ").unlockedBy("has_glowstone_dust", (Criterion<?>) has(Items.GLOWSTONE_DUST)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.SPYGLASS).define((Character) '#', (ItemLike) Items.AMETHYST_SHARD).define((Character) 'X', (ItemLike) Items.COPPER_INGOT).pattern(" # ").pattern(" X ").pattern(" X ").unlockedBy("has_amethyst_shard", (Criterion<?>) has(Items.AMETHYST_SHARD)).save(this.output);
        shaped(RecipeCategory.MISC, Items.STICK, 4).define((Character) '#', ItemTags.PLANKS).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).group("sticks").unlockedBy("has_planks", (Criterion<?>) has(ItemTags.PLANKS)).save(this.output);
        shaped(RecipeCategory.MISC, Items.STICK, 1).define((Character) '#', (ItemLike) Blocks.BAMBOO).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).group("sticks").unlockedBy("has_bamboo", (Criterion<?>) has(Blocks.BAMBOO)).save(this.output, "stick_from_bamboo_item");
        shaped(RecipeCategory.REDSTONE, Blocks.STICKY_PISTON).define((Character) 'P', (ItemLike) Blocks.PISTON).define((Character) 'S', (ItemLike) Items.SLIME_BALL).pattern("S").pattern("P").unlockedBy("has_slime_ball", (Criterion<?>) has(Items.SLIME_BALL)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.STONE_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, Blocks.STONE_BRICK_SLAB, Ingredient.of(Blocks.STONE_BRICKS)).unlockedBy("has_stone_bricks", has(ItemTags.STONE_BRICKS)).save(this.output);
        stairBuilder(Blocks.STONE_BRICK_STAIRS, Ingredient.of(Blocks.STONE_BRICKS)).unlockedBy("has_stone_bricks", has(ItemTags.STONE_BRICKS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.STONE_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.STONE_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.STONE_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        slab(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_STONE_SLAB, Blocks.SMOOTH_STONE);
        slab(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_CALCITE_SLAB, Blocks.POLISHED_CALCITE);
        shaped(RecipeCategory.COMBAT, Items.STONE_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.STONE_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.STONE_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_cobblestone", (Criterion<?>) has(ItemTags.STONE_TOOL_MATERIALS)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.WOOL.white()).define((Character) '#', (ItemLike) Items.STRING).pattern("##").pattern("##").unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output, getConversionRecipeName(Blocks.WOOL.white(), Items.STRING));
        oneToOneConversionRecipe(Items.SUGAR, Blocks.SUGAR_CANE, "sugar");
        shapeless(RecipeCategory.MISC, Items.SUGAR, 3).requires(Items.HONEY_BOTTLE).group("sugar").unlockedBy("has_honey_bottle", (Criterion<?>) has(Items.HONEY_BOTTLE)).save(this.output, getConversionRecipeName(Items.SUGAR, Items.HONEY_BOTTLE));
        shaped(RecipeCategory.REDSTONE, Blocks.TARGET).define((Character) 'H', (ItemLike) Items.HAY_BLOCK).define((Character) 'R', (ItemLike) Items.REDSTONE).pattern(" R ").pattern("RHR").pattern(" R ").unlockedBy("has_redstone", (Criterion<?>) has(Items.REDSTONE)).unlockedBy("has_hay_block", (Criterion<?>) has(Blocks.HAY_BLOCK)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.TNT).define((Character) '#', Ingredient.of(Blocks.SAND, Blocks.RED_SAND)).define((Character) 'X', (ItemLike) Items.GUNPOWDER).pattern("X#X").pattern("#X#").pattern("X#X").unlockedBy("has_gunpowder", (Criterion<?>) has(Items.GUNPOWDER)).save(this.output);
        shapeless(RecipeCategory.TRANSPORTATION, Items.TNT_MINECART).requires(Blocks.TNT).requires(Items.MINECART).unlockedBy("has_minecart", (Criterion<?>) has(Items.MINECART)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.TORCH, 4).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', Ingredient.of(Items.COAL, Items.CHARCOAL)).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_stone_pickaxe", (Criterion<?>) has(Items.STONE_PICKAXE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SOUL_TORCH, 4).define((Character) 'X', Ingredient.of(Items.COAL, Items.CHARCOAL)).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'S', ItemTags.SOUL_FIRE_BASE_BLOCKS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern("S").unlockedBy("has_soul_sand", (Criterion<?>) has(ItemTags.SOUL_FIRE_BASE_BLOCKS)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COPPER_TORCH, 4).define((Character) 'X', Ingredient.of(Items.COAL, Items.CHARCOAL)).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'C', (ItemLike) Items.COPPER_NUGGET).pattern("C").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_copper_nugget", (Criterion<?>) has(Items.COPPER_NUGGET)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.LANTERN).define((Character) '#', (ItemLike) Items.TORCH).define((Character) 'X', (ItemLike) Items.IRON_NUGGET).pattern("XXX").pattern("X#X").pattern("XXX").unlockedBy("has_iron_nugget", (Criterion<?>) has(Items.IRON_NUGGET)).unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SOUL_LANTERN).define((Character) '#', (ItemLike) Items.SOUL_TORCH).define((Character) 'X', (ItemLike) Items.IRON_NUGGET).pattern("XXX").pattern("X#X").pattern("XXX").unlockedBy("has_soul_torch", (Criterion<?>) has(Items.SOUL_TORCH)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COPPER_LANTERN.weathering().unaffected()).define((Character) '#', (ItemLike) Items.COPPER_TORCH).define((Character) 'X', (ItemLike) Items.COPPER_NUGGET).pattern("XXX").pattern("X#X").pattern("XXX").unlockedBy("has_copper_torch", (Criterion<?>) has(Items.COPPER_TORCH)).save(this.output);
        shapeless(RecipeCategory.REDSTONE, Blocks.TRAPPED_CHEST).requires(Blocks.CHEST).requires(Blocks.TRIPWIRE_HOOK).unlockedBy("has_tripwire_hook", (Criterion<?>) has(Blocks.TRIPWIRE_HOOK)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Blocks.TRIPWIRE_HOOK, 2).define((Character) '#', ItemTags.PLANKS).define((Character) 'S', (ItemLike) Items.STICK).define((Character) 'I', (ItemLike) Items.IRON_INGOT).pattern("I").pattern("S").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.TURTLE_HELMET).define((Character) 'X', (ItemLike) Items.TURTLE_SCUTE).pattern("XXX").pattern("X X").unlockedBy("has_turtle_scute", (Criterion<?>) has(Items.TURTLE_SCUTE)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.WOLF_ARMOR).define((Character) 'X', (ItemLike) Items.ARMADILLO_SCUTE).pattern("X  ").pattern("XXX").pattern("X X").unlockedBy("has_armadillo_scute", (Criterion<?>) has(Items.ARMADILLO_SCUTE)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.WHEAT, 9).requires(Blocks.HAY_BLOCK).unlockedBy("has_hay_block", (Criterion<?>) has(Blocks.HAY_BLOCK)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.DYE.white()).requires(Items.BONE_MEAL).group("white_dye").unlockedBy("has_bone_meal", (Criterion<?>) has(Items.BONE_MEAL)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.white(), Blocks.LILY_OF_THE_VALLEY, "white_dye");
        shaped(RecipeCategory.TOOLS, Items.WOODEN_AXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("XX").pattern("X#").pattern(" #").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.WOODEN_HOE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("XX").pattern(" #").pattern(" #").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.WOODEN_PICKAXE).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("XXX").pattern(" # ").pattern(" # ").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shaped(RecipeCategory.TOOLS, Items.WOODEN_SHOVEL).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.WOODEN_SWORD).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("X").pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.WOODEN_SPEAR).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'X', ItemTags.WOODEN_TOOL_MATERIALS).pattern("  X").pattern(" # ").pattern("#  ").unlockedBy("has_stick", (Criterion<?>) has(Items.STICK)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.WRITABLE_BOOK).requires(Items.BOOK).requires(Items.INK_SAC).requires(Items.FEATHER).unlockedBy("has_book", (Criterion<?>) has(Items.BOOK)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.yellow(), Blocks.DANDELION, "yellow_dye");
        oneToOneConversionRecipe(Items.DYE.yellow(), Blocks.GOLDEN_DANDELION, "yellow_dye");
        oneToOneConversionRecipe(Items.DYE.yellow(), Blocks.SUNFLOWER, "yellow_dye", 2);
        oneToOneConversionRecipe(Items.DYE.yellow(), Blocks.WILDFLOWERS, "yellow_dye");
        nineBlockStorageRecipes(RecipeCategory.FOOD, Items.DRIED_KELP, RecipeCategory.BUILDING_BLOCKS, Items.DRIED_KELP_BLOCK);
        shaped(RecipeCategory.MISC, Blocks.CONDUIT).define((Character) '#', (ItemLike) Items.NAUTILUS_SHELL).define((Character) 'X', (ItemLike) Items.HEART_OF_THE_SEA).pattern("###").pattern("#X#").pattern("###").unlockedBy("has_nautilus_core", (Criterion<?>) has(Items.HEART_OF_THE_SEA)).unlockedBy("has_nautilus_shell", (Criterion<?>) has(Items.NAUTILUS_SHELL)).save(this.output);
        wall(RecipeCategory.DECORATIONS, Blocks.RED_SANDSTONE_WALL, Blocks.RED_SANDSTONE);
        wall(RecipeCategory.DECORATIONS, Blocks.STONE_BRICK_WALL, Blocks.STONE_BRICKS);
        wall(RecipeCategory.DECORATIONS, Blocks.SANDSTONE_WALL, Blocks.SANDSTONE);
        shapeless(RecipeCategory.MISC, Items.FIELD_MASONED_BANNER_PATTERN).requires(Items.PAPER).requires(Blocks.BRICKS).unlockedBy("has_bricks", (Criterion<?>) has(Blocks.BRICKS)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.BORDURE_INDENTED_BANNER_PATTERN).requires(Items.PAPER).requires(Blocks.VINE).unlockedBy("has_vines", (Criterion<?>) has(Blocks.VINE)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.CREEPER_BANNER_PATTERN).requires(Items.PAPER).requires(Items.CREEPER_HEAD).unlockedBy("has_creeper_head", (Criterion<?>) has(Items.CREEPER_HEAD)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.SKULL_BANNER_PATTERN).requires(Items.PAPER).requires(Items.WITHER_SKELETON_SKULL).unlockedBy("has_wither_skeleton_skull", (Criterion<?>) has(Items.WITHER_SKELETON_SKULL)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.FLOWER_BANNER_PATTERN).requires(Items.PAPER).requires(Blocks.OXEYE_DAISY).unlockedBy("has_oxeye_daisy", (Criterion<?>) has(Blocks.OXEYE_DAISY)).save(this.output);
        shapeless(RecipeCategory.MISC, Items.MOJANG_BANNER_PATTERN).requires(Items.PAPER).requires(Items.ENCHANTED_GOLDEN_APPLE).unlockedBy("has_enchanted_golden_apple", (Criterion<?>) has(Items.ENCHANTED_GOLDEN_APPLE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SCAFFOLDING, 6).define((Character) '~', (ItemLike) Items.STRING).define((Character) 'I', (ItemLike) Blocks.BAMBOO).pattern("I~I").pattern("I I").pattern("I I").unlockedBy("has_bamboo", (Criterion<?>) has(Blocks.BAMBOO)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.GRINDSTONE).define((Character) 'I', (ItemLike) Items.STICK).define((Character) '-', (ItemLike) Blocks.STONE_SLAB).define((Character) '#', ItemTags.PLANKS).pattern("I-I").pattern("# #").unlockedBy("has_stone_slab", (Criterion<?>) has(Blocks.STONE_SLAB)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.BLAST_FURNACE).define((Character) '#', (ItemLike) Blocks.SMOOTH_STONE).define((Character) 'X', (ItemLike) Blocks.FURNACE).define((Character) 'I', (ItemLike) Items.IRON_INGOT).pattern("III").pattern("IXI").pattern("###").unlockedBy("has_smooth_stone", (Criterion<?>) has(Blocks.SMOOTH_STONE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SMOKER).define((Character) '#', ItemTags.LOGS).define((Character) 'X', (ItemLike) Blocks.FURNACE).pattern(" # ").pattern("#X#").pattern(" # ").unlockedBy("has_furnace", (Criterion<?>) has(Blocks.FURNACE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.CARTOGRAPHY_TABLE).define((Character) '#', ItemTags.PLANKS).define((Character) '@', (ItemLike) Items.PAPER).pattern("@@").pattern("##").pattern("##").unlockedBy("has_paper", (Criterion<?>) has(Items.PAPER)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.SMITHING_TABLE).define((Character) '#', ItemTags.PLANKS).define((Character) '@', (ItemLike) Items.IRON_INGOT).pattern("@@").pattern("##").pattern("##").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.FLETCHING_TABLE).define((Character) '#', ItemTags.PLANKS).define((Character) '@', (ItemLike) Items.FLINT).pattern("@@").pattern("##").pattern("##").unlockedBy("has_flint", (Criterion<?>) has(Items.FLINT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.STONECUTTER).define((Character) 'I', (ItemLike) Items.IRON_INGOT).define((Character) '#', (ItemLike) Blocks.STONE).pattern(" I ").pattern("###").unlockedBy("has_stone", (Criterion<?>) has(Blocks.STONE)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.LODESTONE).define((Character) 'S', (ItemLike) Items.CHISELED_STONE_BRICKS).define((Character) '#', (ItemLike) Items.IRON_INGOT).pattern("SSS").pattern("S#S").pattern("SSS").unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).unlockedBy("has_lodestone", (Criterion<?>) has(Items.LODESTONE)).save(this.output);
        nineBlockStorageRecipesRecipesWithCustomUnpacking(RecipeCategory.MISC, Items.NETHERITE_INGOT, RecipeCategory.BUILDING_BLOCKS, Items.NETHERITE_BLOCK, "netherite_ingot_from_netherite_block", "netherite_ingot");
        shapeless(RecipeCategory.MISC, Items.NETHERITE_INGOT).requires(Items.NETHERITE_SCRAP, 4).requires(Items.GOLD_INGOT, 4).group("netherite_ingot").unlockedBy("has_netherite_scrap", (Criterion<?>) has(Items.NETHERITE_SCRAP)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.RESPAWN_ANCHOR).define((Character) 'O', (ItemLike) Blocks.CRYING_OBSIDIAN).define((Character) 'G', (ItemLike) Blocks.GLOWSTONE).pattern("OOO").pattern("GGG").pattern("OOO").unlockedBy("has_obsidian", (Criterion<?>) has(Blocks.CRYING_OBSIDIAN)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.IRON_CHAIN).define((Character) 'I', (ItemLike) Items.IRON_INGOT).define((Character) 'N', (ItemLike) Items.IRON_NUGGET).pattern("N").pattern("I").pattern("N").unlockedBy("has_iron_nugget", (Criterion<?>) has(Items.IRON_NUGGET)).unlockedBy("has_iron_ingot", (Criterion<?>) has(Items.IRON_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.COPPER_CHAIN.weathering().unaffected()).define((Character) 'I', (ItemLike) Items.COPPER_INGOT).define((Character) 'N', (ItemLike) Items.COPPER_NUGGET).pattern("N").pattern("I").pattern("N").unlockedBy("has_copper_nugget", (Criterion<?>) has(Items.COPPER_NUGGET)).unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Blocks.GOLDEN_DANDELION).define((Character) 'I', (ItemLike) Items.DANDELION).define((Character) '#', (ItemLike) Items.GOLD_NUGGET).pattern("###").pattern("#I#").pattern("###").unlockedBy("has_gold_nugget", (Criterion<?>) has(Items.GOLD_NUGGET)).unlockedBy("has_dandelion", (Criterion<?>) has(Items.DANDELION)).save(this.output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.TINTED_GLASS, 2).define((Character) 'G', (ItemLike) Blocks.GLASS).define((Character) 'S', (ItemLike) Items.AMETHYST_SHARD).pattern(" S ").pattern("SGS").pattern(" S ").unlockedBy("has_amethyst_shard", (Criterion<?>) has(Items.AMETHYST_SHARD)).save(this.output);
        twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, Blocks.AMETHYST_BLOCK, Items.AMETHYST_SHARD);
        shaped(RecipeCategory.TOOLS, Items.RECOVERY_COMPASS).define((Character) 'C', (ItemLike) Items.COMPASS).define((Character) 'S', (ItemLike) Items.ECHO_SHARD).pattern("SSS").pattern("SCS").pattern("SSS").unlockedBy("has_echo_shard", (Criterion<?>) has(Items.ECHO_SHARD)).save(this.output);
        shaped(RecipeCategory.REDSTONE, Items.CALIBRATED_SCULK_SENSOR).define((Character) '#', (ItemLike) Items.AMETHYST_SHARD).define((Character) 'X', (ItemLike) Items.SCULK_SENSOR).pattern(" # ").pattern("#X#").unlockedBy("has_amethyst_shard", (Criterion<?>) has(Items.AMETHYST_SHARD)).save(this.output);
        threeByThreePacker(RecipeCategory.MISC, Items.MUSIC_DISC_5, Items.DISC_FRAGMENT_5);
        dyedItem(Items.LEATHER_HELMET, "dyed_armor");
        dyedItem(Items.LEATHER_CHESTPLATE, "dyed_armor");
        dyedItem(Items.LEATHER_LEGGINGS, "dyed_armor");
        dyedItem(Items.LEATHER_BOOTS, "dyed_armor");
        dyedItem(Items.LEATHER_HORSE_ARMOR, "dyed_armor");
        dyedItem(Items.WOLF_ARMOR, "dyed_armor");
        CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.MISC, commonInfo, bookInfo -> {
            return new ImbueRecipe(commonInfo, bookInfo, Ingredient.of(Items.LINGERING_POTION), Ingredient.of(Items.ARROW), new ItemStackTemplate(Items.TIPPED_ARROW, 8));
        }).unlockedBy("has_lingering_potion", has(Items.LINGERING_POTION)).save(this.output, "tipped_arrow");
        SpecialRecipeBuilder.special(() -> {
            return new BookCloningRecipe(Ingredient.of(Items.WRITTEN_BOOK), tag(ItemTags.BOOK_CLONING_TARGET), BookCloningRecipe.DEFAULT_BOOK_GENERATION_RANGES, new ItemStackTemplate(Items.WRITTEN_BOOK));
        }).save(this.output, "book_cloning");
        SpecialRecipeBuilder.special(() -> {
            return new FireworkRocketRecipe(Ingredient.of(Items.PAPER), Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.FIREWORK_STAR), new ItemStackTemplate(Items.FIREWORK_ROCKET, 3));
        }).save(this.output, "firework_rocket");
        SpecialRecipeBuilder.special(() -> {
            return new FireworkStarRecipe(Map.of(FireworkExplosion.Shape.LARGE_BALL, Ingredient.of(Items.FIRE_CHARGE), FireworkExplosion.Shape.BURST, Ingredient.of(Items.FEATHER), FireworkExplosion.Shape.STAR, Ingredient.of(Items.GOLD_NUGGET), FireworkExplosion.Shape.CREEPER, tag(ItemTags.SKULLS)), Ingredient.of(Items.DIAMOND), Ingredient.of(Items.GLOWSTONE_DUST), Ingredient.of(Items.GUNPOWDER), tag(ItemTags.DYES), new ItemStackTemplate(Items.FIREWORK_STAR));
        }).save(this.output, "firework_star");
        SpecialRecipeBuilder.special(() -> {
            return new FireworkStarFadeRecipe(Ingredient.of(Items.FIREWORK_STAR), tag(ItemTags.DYES), new ItemStackTemplate(Items.FIREWORK_STAR));
        }).save(this.output, "firework_star_fade");
        TransmuteRecipeBuilder.transmute(RecipeCategory.MISC, tag(ItemTags.CLONABLE_MAPS), Ingredient.of(Items.MAP), TransmuteResult.KEEP_INPUT_ITEM).addMaterialCountToOutput().setMaterialCount(TransmuteRecipe.FULL_RANGE_MATERIAL_COUNT).group("map_cloning").unlockedBy("has_filled_map", (Criterion<?>) has(Items.FILLED_MAP)).save(this.output, "map_cloning");
        SpecialRecipeBuilder.special(() -> {
            return new MapExtendingRecipe(tag(ItemTags.EXTENDABLE_MAPS), Ingredient.of(Items.PAPER), TransmuteResult.KEEP_INPUT_ITEM);
        }).save(this.output, "map_extending");
        SpecialRecipeBuilder.special(RepairItemRecipe::new).save(this.output, "repair_item");
        SpecialRecipeBuilder.special(() -> {
            return new ShieldDecorationRecipe(tag(ItemTags.BANNERS), Ingredient.of(Items.SHIELD), new ItemStackTemplate(Items.SHIELD));
        }).save(this.output, "shield_decoration");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.POTATO), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.BAKED_POTATO, 0.35f, 200).unlockedBy("has_potato", (Criterion<?>) has(Items.POTATO)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.CLAY_BALL), RecipeCategory.MISC, CookingBookCategory.MISC, Items.BRICK, 0.3f, 200).unlockedBy("has_clay_ball", (Criterion<?>) has(Items.CLAY_BALL)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(tag(ItemTags.LOGS_THAT_BURN), RecipeCategory.MISC, CookingBookCategory.MISC, Items.CHARCOAL, 0.15f, 200).unlockedBy("has_log", (Criterion<?>) has(ItemTags.LOGS_THAT_BURN)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.CHORUS_FRUIT), RecipeCategory.MISC, CookingBookCategory.MISC, Items.POPPED_CHORUS_FRUIT, 0.1f, 200).unlockedBy("has_chorus_fruit", (Criterion<?>) has(Items.CHORUS_FRUIT)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.BEEF), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_BEEF, 0.35f, 200).unlockedBy("has_beef", (Criterion<?>) has(Items.BEEF)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.CHICKEN), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_CHICKEN, 0.35f, 200).unlockedBy("has_chicken", (Criterion<?>) has(Items.CHICKEN)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.COD), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_COD, 0.35f, 200).unlockedBy("has_cod", (Criterion<?>) has(Items.COD)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.KELP), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.DRIED_KELP, 0.1f, 200).unlockedBy("has_kelp", (Criterion<?>) has(Blocks.KELP)).save(this.output, getSmeltingRecipeName(Items.DRIED_KELP));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.SALMON), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_SALMON, 0.35f, 200).unlockedBy("has_salmon", (Criterion<?>) has(Items.SALMON)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.MUTTON), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_MUTTON, 0.35f, 200).unlockedBy("has_mutton", (Criterion<?>) has(Items.MUTTON)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.PORKCHOP), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_PORKCHOP, 0.35f, 200).unlockedBy("has_porkchop", (Criterion<?>) has(Items.PORKCHOP)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.RABBIT), RecipeCategory.FOOD, CookingBookCategory.FOOD, Items.COOKED_RABBIT, 0.35f, 200).unlockedBy("has_rabbit", (Criterion<?>) has(Items.RABBIT)).save(this.output);
        oreSmelting(COAL_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COAL, 0.1f, 200, "coal");
        oreSmelting(IRON_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.7f, 200, "iron_ingot");
        oreSmelting(COPPER_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.7f, 200, "copper_ingot");
        oreSmelting(GOLD_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 1.0f, 200, "gold_ingot");
        oreSmelting(DIAMOND_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1.0f, 200, "diamond");
        oreSmelting(LAPIS_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.LAPIS_LAZULI, 0.2f, 200, "lapis_lazuli");
        oreSmelting(REDSTONE_SMELTABLES, RecipeCategory.REDSTONE, CookingBookCategory.BLOCKS, Items.REDSTONE, 0.7f, 200, "redstone");
        oreSmelting(EMERALD_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.EMERALD, 1.0f, 200, "emerald");
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.RAW_IRON, RecipeCategory.BUILDING_BLOCKS, Items.RAW_IRON_BLOCK);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.RAW_COPPER, RecipeCategory.BUILDING_BLOCKS, Items.RAW_COPPER_BLOCK);
        nineBlockStorageRecipes(RecipeCategory.MISC, Items.RAW_GOLD, RecipeCategory.BUILDING_BLOCKS, Items.RAW_GOLD_BLOCK);
        SimpleCookingRecipeBuilder.smelting(tag(ItemTags.SMELTS_TO_GLASS), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.GLASS, 0.1f, 200).unlockedBy("has_smelts_to_glass", (Criterion<?>) has(ItemTags.SMELTS_TO_GLASS)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.SEA_PICKLE), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DYE.lime(), 0.1f, 200).unlockedBy("has_sea_pickle", (Criterion<?>) has(Blocks.SEA_PICKLE)).save(this.output, getSmeltingRecipeName(Items.DYE.lime()));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.CACTUS), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DYE.green(), 1.0f, 200).unlockedBy("has_cactus", (Criterion<?>) has(Blocks.CACTUS)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.GOLDEN_PICKAXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_AXE, Items.GOLDEN_HOE, Items.GOLDEN_SWORD, Items.GOLDEN_SPEAR, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.GOLDEN_HORSE_ARMOR, Items.GOLDEN_NAUTILUS_ARMOR), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_NUGGET, 0.1f, 200).unlockedBy("has_golden_pickaxe", (Criterion<?>) has(Items.GOLDEN_PICKAXE)).unlockedBy("has_golden_shovel", (Criterion<?>) has(Items.GOLDEN_SHOVEL)).unlockedBy("has_golden_axe", (Criterion<?>) has(Items.GOLDEN_AXE)).unlockedBy("has_golden_hoe", (Criterion<?>) has(Items.GOLDEN_HOE)).unlockedBy("has_golden_sword", (Criterion<?>) has(Items.GOLDEN_SWORD)).unlockedBy("has_golden_spear", (Criterion<?>) has(Items.GOLDEN_SPEAR)).unlockedBy("has_golden_helmet", (Criterion<?>) has(Items.GOLDEN_HELMET)).unlockedBy("has_golden_chestplate", (Criterion<?>) has(Items.GOLDEN_CHESTPLATE)).unlockedBy("has_golden_leggings", (Criterion<?>) has(Items.GOLDEN_LEGGINGS)).unlockedBy("has_golden_boots", (Criterion<?>) has(Items.GOLDEN_BOOTS)).unlockedBy("has_golden_horse_armor", (Criterion<?>) has(Items.GOLDEN_HORSE_ARMOR)).unlockedBy("has_golden_nautilus_armor", (Criterion<?>) has(Items.GOLDEN_NAUTILUS_ARMOR)).save(this.output, getSmeltingRecipeName(Items.GOLD_NUGGET));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.COPPER_PICKAXE, Items.COPPER_SHOVEL, Items.COPPER_AXE, Items.COPPER_HOE, Items.COPPER_SWORD, Items.COPPER_SPEAR, Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS, Items.COPPER_HORSE_ARMOR, Items.COPPER_NAUTILUS_ARMOR), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_NUGGET, 0.1f, 200).unlockedBy("has_copper_pickaxe", (Criterion<?>) has(Items.COPPER_PICKAXE)).unlockedBy("has_copper_shovel", (Criterion<?>) has(Items.COPPER_SHOVEL)).unlockedBy("has_copper_axe", (Criterion<?>) has(Items.COPPER_AXE)).unlockedBy("has_copper_hoe", (Criterion<?>) has(Items.COPPER_HOE)).unlockedBy("has_copper_sword", (Criterion<?>) has(Items.COPPER_SWORD)).unlockedBy("has_copper_spear", (Criterion<?>) has(Items.COPPER_SPEAR)).unlockedBy("has_copper_helmet", (Criterion<?>) has(Items.COPPER_HELMET)).unlockedBy("has_copper_chestplate", (Criterion<?>) has(Items.COPPER_CHESTPLATE)).unlockedBy("has_copper_leggings", (Criterion<?>) has(Items.COPPER_LEGGINGS)).unlockedBy("has_copper_boots", (Criterion<?>) has(Items.COPPER_BOOTS)).unlockedBy("has_copper_horse_armor", (Criterion<?>) has(Items.COPPER_HORSE_ARMOR)).unlockedBy("has_copper_nautilus_armor", (Criterion<?>) has(Items.COPPER_NAUTILUS_ARMOR)).save(this.output, getSmeltingRecipeName(Items.COPPER_NUGGET));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_AXE, Items.IRON_HOE, Items.IRON_SWORD, Items.IRON_SPEAR, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_HORSE_ARMOR, Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS, Items.IRON_NAUTILUS_ARMOR), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_NUGGET, 0.1f, 200).unlockedBy("has_iron_pickaxe", (Criterion<?>) has(Items.IRON_PICKAXE)).unlockedBy("has_iron_shovel", (Criterion<?>) has(Items.IRON_SHOVEL)).unlockedBy("has_iron_axe", (Criterion<?>) has(Items.IRON_AXE)).unlockedBy("has_iron_hoe", (Criterion<?>) has(Items.IRON_HOE)).unlockedBy("has_iron_sword", (Criterion<?>) has(Items.IRON_SWORD)).unlockedBy("has_iron_spear", (Criterion<?>) has(Items.IRON_SPEAR)).unlockedBy("has_iron_helmet", (Criterion<?>) has(Items.IRON_HELMET)).unlockedBy("has_iron_chestplate", (Criterion<?>) has(Items.IRON_CHESTPLATE)).unlockedBy("has_iron_leggings", (Criterion<?>) has(Items.IRON_LEGGINGS)).unlockedBy("has_iron_boots", (Criterion<?>) has(Items.IRON_BOOTS)).unlockedBy("has_iron_horse_armor", (Criterion<?>) has(Items.IRON_HORSE_ARMOR)).unlockedBy("has_chainmail_helmet", (Criterion<?>) has(Items.CHAINMAIL_HELMET)).unlockedBy("has_chainmail_chestplate", (Criterion<?>) has(Items.CHAINMAIL_CHESTPLATE)).unlockedBy("has_chainmail_leggings", (Criterion<?>) has(Items.CHAINMAIL_LEGGINGS)).unlockedBy("has_chainmail_boots", (Criterion<?>) has(Items.CHAINMAIL_BOOTS)).unlockedBy("has_iron_nautilus_armor", (Criterion<?>) has(Items.IRON_NAUTILUS_ARMOR)).save(this.output, getSmeltingRecipeName(Items.IRON_NUGGET));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.CLAY), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.TERRACOTTA, 0.35f, 200).unlockedBy("has_clay_block", (Criterion<?>) has(Blocks.CLAY)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.NETHERRACK), RecipeCategory.MISC, CookingBookCategory.MISC, Items.NETHER_BRICK, 0.1f, 200).unlockedBy("has_netherrack", (Criterion<?>) has(Blocks.NETHERRACK)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Items.RESIN_CLUMP), RecipeCategory.MISC, CookingBookCategory.MISC, Items.RESIN_BRICK, 0.1f, 200).unlockedBy("has_resin_clump", (Criterion<?>) has(Blocks.RESIN_CLUMP)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.NETHER_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.2f, 200).unlockedBy("has_nether_quartz_ore", (Criterion<?>) has(Blocks.NETHER_QUARTZ_ORE)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.WET_SPONGE), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SPONGE, 0.15f, 200).unlockedBy("has_wet_sponge", (Criterion<?>) has(Blocks.WET_SPONGE)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.STONE), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SMOOTH_STONE, 0.1f, 200).unlockedBy("has_stone", (Criterion<?>) has(Blocks.STONE)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.SANDSTONE), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SMOOTH_SANDSTONE, 0.1f, 200).unlockedBy("has_sandstone", (Criterion<?>) has(Blocks.SANDSTONE)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.RED_SANDSTONE), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SMOOTH_RED_SANDSTONE, 0.1f, 200).unlockedBy("has_red_sandstone", (Criterion<?>) has(Blocks.RED_SANDSTONE)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.QUARTZ_BLOCK), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SMOOTH_QUARTZ, 0.1f, 200).unlockedBy("has_quartz_block", (Criterion<?>) has(Blocks.QUARTZ_BLOCK)).save(this.output);
        DyeColor.VALUES.forEach(dyeColor -> {
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.DYED_TERRACOTTA.pick(dyeColor)), RecipeCategory.DECORATIONS, CookingBookCategory.BLOCKS, Items.GLAZED_TERRACOTTA.pick(dyeColor), 0.1f, 200).unlockedBy("has_" + dyeColor.getName() + "_terracotta", (Criterion<?>) has(Blocks.DYED_TERRACOTTA.pick(dyeColor))).save(this.output);
        });
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.ANCIENT_DEBRIS), RecipeCategory.MISC, CookingBookCategory.MISC, Items.NETHERITE_SCRAP, 2.0f, 200).unlockedBy("has_ancient_debris", (Criterion<?>) has(Blocks.ANCIENT_DEBRIS)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(Blocks.BASALT), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.SMOOTH_BASALT, 0.1f, 200).unlockedBy("has_basalt", (Criterion<?>) has(Blocks.BASALT)).save(this.output);
        SimpleCookingRecipeBuilder.smelting(tag(ItemTags.LEAVES), RecipeCategory.MISC, CookingBookCategory.BLOCKS, Items.LEAF_LITTER, 0.1f, 200).unlockedBy("has_leaves", (Criterion<?>) has(ItemTags.LEAVES)).save(this.output);
        oreBlasting(COAL_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COAL, 0.1f, 200, "coal");
        oreBlasting(IRON_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.7f, 200, "iron_ingot");
        oreBlasting(COPPER_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.7f, 200, "copper_ingot");
        oreBlasting(GOLD_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 1.0f, 200, "gold_ingot");
        oreBlasting(DIAMOND_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1.0f, 200, "diamond");
        oreBlasting(LAPIS_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.LAPIS_LAZULI, 0.2f, 200, "lapis_lazuli");
        oreBlasting(REDSTONE_SMELTABLES, RecipeCategory.REDSTONE, CookingBookCategory.BLOCKS, Items.REDSTONE, 0.7f, 200, "redstone");
        oreBlasting(EMERALD_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, Items.EMERALD, 1.0f, 200, "emerald");
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Blocks.NETHER_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.2f, 200).unlockedBy("has_nether_quartz_ore", (Criterion<?>) has(Blocks.NETHER_QUARTZ_ORE)).save(this.output, getBlastingRecipeName(Items.QUARTZ));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.GOLDEN_PICKAXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_AXE, Items.GOLDEN_HOE, Items.GOLDEN_SWORD, Items.GOLDEN_SPEAR, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS, Items.GOLDEN_HORSE_ARMOR, Items.GOLDEN_NAUTILUS_ARMOR), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_NUGGET, 0.1f, 200).unlockedBy("has_golden_pickaxe", (Criterion<?>) has(Items.GOLDEN_PICKAXE)).unlockedBy("has_golden_shovel", (Criterion<?>) has(Items.GOLDEN_SHOVEL)).unlockedBy("has_golden_axe", (Criterion<?>) has(Items.GOLDEN_AXE)).unlockedBy("has_golden_hoe", (Criterion<?>) has(Items.GOLDEN_HOE)).unlockedBy("has_golden_sword", (Criterion<?>) has(Items.GOLDEN_SWORD)).unlockedBy("has_golden_spear", (Criterion<?>) has(Items.GOLDEN_SPEAR)).unlockedBy("has_golden_helmet", (Criterion<?>) has(Items.GOLDEN_HELMET)).unlockedBy("has_golden_chestplate", (Criterion<?>) has(Items.GOLDEN_CHESTPLATE)).unlockedBy("has_golden_leggings", (Criterion<?>) has(Items.GOLDEN_LEGGINGS)).unlockedBy("has_golden_boots", (Criterion<?>) has(Items.GOLDEN_BOOTS)).unlockedBy("has_golden_horse_armor", (Criterion<?>) has(Items.GOLDEN_HORSE_ARMOR)).unlockedBy("has_golden_nautilus_armor", (Criterion<?>) has(Items.GOLDEN_NAUTILUS_ARMOR)).save(this.output, getBlastingRecipeName(Items.GOLD_NUGGET));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.COPPER_PICKAXE, Items.COPPER_SHOVEL, Items.COPPER_AXE, Items.COPPER_HOE, Items.COPPER_SWORD, Items.COPPER_SPEAR, Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS, Items.COPPER_HORSE_ARMOR, Items.COPPER_NAUTILUS_ARMOR), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_NUGGET, 0.1f, 200).unlockedBy("has_copper_pickaxe", (Criterion<?>) has(Items.COPPER_PICKAXE)).unlockedBy("has_copper_shovel", (Criterion<?>) has(Items.COPPER_SHOVEL)).unlockedBy("has_copper_axe", (Criterion<?>) has(Items.COPPER_AXE)).unlockedBy("has_copper_hoe", (Criterion<?>) has(Items.COPPER_HOE)).unlockedBy("has_copper_sword", (Criterion<?>) has(Items.COPPER_SWORD)).unlockedBy("has_copper_spear", (Criterion<?>) has(Items.COPPER_SPEAR)).unlockedBy("has_copper_helmet", (Criterion<?>) has(Items.COPPER_HELMET)).unlockedBy("has_copper_chestplate", (Criterion<?>) has(Items.COPPER_CHESTPLATE)).unlockedBy("has_copper_leggings", (Criterion<?>) has(Items.COPPER_LEGGINGS)).unlockedBy("has_copper_boots", (Criterion<?>) has(Items.COPPER_BOOTS)).unlockedBy("has_copper_horse_armor", (Criterion<?>) has(Items.COPPER_HORSE_ARMOR)).unlockedBy("has_copper_nautilus_armor", (Criterion<?>) has(Items.COPPER_NAUTILUS_ARMOR)).save(this.output, getBlastingRecipeName(Items.COPPER_NUGGET));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_AXE, Items.IRON_HOE, Items.IRON_SWORD, Items.IRON_SPEAR, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_HORSE_ARMOR, Items.IRON_NAUTILUS_ARMOR, Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_NUGGET, 0.1f, 200).unlockedBy("has_iron_pickaxe", (Criterion<?>) has(Items.IRON_PICKAXE)).unlockedBy("has_iron_shovel", (Criterion<?>) has(Items.IRON_SHOVEL)).unlockedBy("has_iron_axe", (Criterion<?>) has(Items.IRON_AXE)).unlockedBy("has_iron_hoe", (Criterion<?>) has(Items.IRON_HOE)).unlockedBy("has_iron_sword", (Criterion<?>) has(Items.IRON_SWORD)).unlockedBy("has_iron_spear", (Criterion<?>) has(Items.IRON_SPEAR)).unlockedBy("has_iron_helmet", (Criterion<?>) has(Items.IRON_HELMET)).unlockedBy("has_iron_chestplate", (Criterion<?>) has(Items.IRON_CHESTPLATE)).unlockedBy("has_iron_leggings", (Criterion<?>) has(Items.IRON_LEGGINGS)).unlockedBy("has_iron_boots", (Criterion<?>) has(Items.IRON_BOOTS)).unlockedBy("has_iron_horse_armor", (Criterion<?>) has(Items.IRON_HORSE_ARMOR)).unlockedBy("has_chainmail_helmet", (Criterion<?>) has(Items.CHAINMAIL_HELMET)).unlockedBy("has_chainmail_chestplate", (Criterion<?>) has(Items.CHAINMAIL_CHESTPLATE)).unlockedBy("has_chainmail_leggings", (Criterion<?>) has(Items.CHAINMAIL_LEGGINGS)).unlockedBy("has_chainmail_boots", (Criterion<?>) has(Items.CHAINMAIL_BOOTS)).unlockedBy("has_iron_nautilus_armor", (Criterion<?>) has(Items.IRON_NAUTILUS_ARMOR)).save(this.output, getBlastingRecipeName(Items.IRON_NUGGET));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(Blocks.ANCIENT_DEBRIS), RecipeCategory.MISC, CookingBookCategory.MISC, Items.NETHERITE_SCRAP, 2.0f, 200).unlockedBy("has_ancient_debris", (Criterion<?>) has(Blocks.ANCIENT_DEBRIS)).save(this.output, getBlastingRecipeName(Items.NETHERITE_SCRAP));
        cookRecipes("smoking", SmokingRecipe::new, 200);
        cookRecipes("campfire_cooking", CampfireCookingRecipe::new, 600);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_BASALT, Blocks.BASALT);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.SMOOTH_STONE_SLAB, Blocks.SMOOTH_STONE, 2);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_CALCITE_SLAB, Blocks.CALCITE, 2);
        stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.POLISHED_CALCITE_SLAB, Blocks.POLISHED_CALCITE, 2);
        WeatheringCopperCollection.zipApply(Blocks.CUT_COPPER, Blocks.COPPER_BLOCK, cutBlock, material -> {
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutBlock, material, 4);
        });
        WeatheringCopperCollection.zipApply(Blocks.CUT_COPPER_STAIRS, Blocks.COPPER_BLOCK, cutStairs, material2 -> {
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutStairs, material2, 4);
        });
        WeatheringCopperCollection.zipApply(Blocks.CUT_COPPER_SLAB, Blocks.COPPER_BLOCK, cutSlab, material3 -> {
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, cutSlab, material3, 8);
        });
        smithingTrims().forEach(trim -> {
            trimSmithing(trim.templateItem(), trim.pattern(), trim.recipe());
        });
        netheriteSmithing(Items.DIAMOND_CHESTPLATE, RecipeCategory.COMBAT, Items.NETHERITE_CHESTPLATE);
        netheriteSmithing(Items.DIAMOND_LEGGINGS, RecipeCategory.COMBAT, Items.NETHERITE_LEGGINGS);
        netheriteSmithing(Items.DIAMOND_HELMET, RecipeCategory.COMBAT, Items.NETHERITE_HELMET);
        netheriteSmithing(Items.DIAMOND_BOOTS, RecipeCategory.COMBAT, Items.NETHERITE_BOOTS);
        netheriteSmithing(Items.DIAMOND_NAUTILUS_ARMOR, RecipeCategory.COMBAT, Items.NETHERITE_NAUTILUS_ARMOR);
        netheriteSmithing(Items.DIAMOND_HORSE_ARMOR, RecipeCategory.COMBAT, Items.NETHERITE_HORSE_ARMOR);
        netheriteSmithing(Items.DIAMOND_SWORD, RecipeCategory.COMBAT, Items.NETHERITE_SWORD);
        netheriteSmithing(Items.DIAMOND_SPEAR, RecipeCategory.COMBAT, Items.NETHERITE_SPEAR);
        netheriteSmithing(Items.DIAMOND_AXE, RecipeCategory.TOOLS, Items.NETHERITE_AXE);
        netheriteSmithing(Items.DIAMOND_PICKAXE, RecipeCategory.TOOLS, Items.NETHERITE_PICKAXE);
        netheriteSmithing(Items.DIAMOND_HOE, RecipeCategory.TOOLS, Items.NETHERITE_HOE);
        netheriteSmithing(Items.DIAMOND_SHOVEL, RecipeCategory.TOOLS, Items.NETHERITE_SHOVEL);
        copySmithingTemplate(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, Items.NETHERRACK);
        copySmithingTemplate(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COBBLESTONE);
        copySmithingTemplate(Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.SANDSTONE);
        copySmithingTemplate(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COBBLESTONE);
        copySmithingTemplate(Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE, Items.MOSSY_COBBLESTONE);
        copySmithingTemplate(Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COBBLED_DEEPSLATE);
        copySmithingTemplate(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.END_STONE);
        copySmithingTemplate(Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COBBLESTONE);
        copySmithingTemplate(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.PRISMARINE);
        copySmithingTemplate(Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE, Items.BLACKSTONE);
        copySmithingTemplate(Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE, Items.NETHERRACK);
        copySmithingTemplate(Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.PURPUR_BLOCK);
        copySmithingTemplate(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE, Items.COBBLED_DEEPSLATE);
        copySmithingTemplate(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, Items.TERRACOTTA);
        copySmithingTemplate(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE, Items.TERRACOTTA);
        copySmithingTemplate(Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE, Items.TERRACOTTA);
        copySmithingTemplate(Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE, Items.TERRACOTTA);
        copySmithingTemplate(Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, Items.BREEZE_ROD);
        copySmithingTemplate(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE, Ingredient.of(Items.COPPER_BLOCK.weathering().unaffected(), Items.COPPER_BLOCK.waxed().unaffected()));
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.BAMBOO_BLOCK, Items.BAMBOO);
        planksFromLogs(Blocks.BAMBOO_PLANKS, ItemTags.BAMBOO_BLOCKS, 2);
        mosaicBuilder(RecipeCategory.DECORATIONS, Blocks.BAMBOO_MOSAIC, Blocks.BAMBOO_SLAB);
        woodenBoat(Items.BAMBOO_RAFT, Blocks.BAMBOO_PLANKS);
        chestBoat(Items.BAMBOO_CHEST_RAFT, Items.BAMBOO_RAFT);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_BOOKSHELF).define((Character) '#', ItemTags.PLANKS).define((Character) 'X', ItemTags.WOODEN_SLABS).pattern("###").pattern("XXX").pattern("###").unlockedBy("has_book", (Criterion<?>) has(Items.BOOK)).save(this.output);
        oneToOneConversionRecipe(Items.DYE.orange(), Blocks.TORCHFLOWER, "orange_dye");
        oneToOneConversionRecipe(Items.DYE.cyan(), Blocks.PITCHER_PLANT, "cyan_dye", 2);
        planksFromLog(Blocks.CHERRY_PLANKS, ItemTags.CHERRY_LOGS, 4);
        woodFromLogs(Blocks.CHERRY_WOOD, Blocks.CHERRY_LOG);
        woodFromLogs(Blocks.STRIPPED_CHERRY_WOOD, Blocks.STRIPPED_CHERRY_LOG);
        woodenBoat(Items.CHERRY_BOAT, Blocks.CHERRY_PLANKS);
        chestBoat(Items.CHERRY_CHEST_BOAT, Items.CHERRY_BOAT);
        oneToOneConversionRecipe(Items.DYE.pink(), Items.PINK_PETALS, "pink_dye", 1);
        shaped(RecipeCategory.TOOLS, Items.BRUSH).define((Character) 'X', (ItemLike) Items.FEATHER).define((Character) '#', (ItemLike) Items.COPPER_INGOT).define((Character) 'I', (ItemLike) Items.STICK).pattern("X").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern("I").unlockedBy("has_copper_ingot", (Criterion<?>) has(Items.COPPER_INGOT)).save(this.output);
        shaped(RecipeCategory.DECORATIONS, Items.DECORATED_POT).define((Character) '#', (ItemLike) Items.BRICK).pattern(" # ").pattern("# #").pattern(" # ").unlockedBy("has_brick", (Criterion<?>) has(ItemTags.DECORATED_POT_INGREDIENTS)).save(this.output, "decorated_pot_simple");
        SpecialRecipeBuilder.special(() -> {
            return new DecoratedPotRecipe(tag(ItemTags.DECORATED_POT_INGREDIENTS), new ItemStackTemplate(Items.DECORATED_POT));
        }).save(this.output, "decorated_pot");
        shaped(RecipeCategory.REDSTONE, Blocks.CRAFTER).define((Character) '#', (ItemLike) Items.IRON_INGOT).define((Character) 'C', (ItemLike) Items.CRAFTING_TABLE).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) 'D', (ItemLike) Items.DROPPER).pattern("###").pattern("#C#").pattern("RDR").unlockedBy("has_dropper", (Criterion<?>) has(Items.DROPPER)).save(this.output);
        WeatheringCopper.WeatherState.forEach(state -> {
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_COPPER.weathering().pick(state), Blocks.COPPER_BLOCK.weathering().pick(state), 4);
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_COPPER.waxed().pick(state), Blocks.COPPER_BLOCK.waxed().pick(state), 4);
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, Blocks.CHISELED_COPPER.waxed().pick(state), Blocks.CUT_COPPER.waxed().pick(state), 1);
        });
        WeatheringCopperCollection.zipApply(Blocks.COPPER_GRATE, Blocks.COPPER_BLOCK, x$011, x$111 -> {
            this.grate(x$011, x$111);
        });
        WeatheringCopperCollection.zipApply(Blocks.COPPER_BULB, Blocks.COPPER_BLOCK, x$012, x$112 -> {
            this.copperBulb(x$012, x$112);
        });
        WeatheringCopper.WeatherState.forEach(state2 -> {
            waxedChiseled(Blocks.CHISELED_COPPER.waxed().pick(state2), Blocks.CUT_COPPER_SLAB.waxed().pick(state2));
        });
        WeatheringCopperCollection.zipApply(Blocks.COPPER_GRATE, Blocks.COPPER_BLOCK, grate, block -> {
            stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, grate, block, 4);
        });
        shapeless(RecipeCategory.MISC, Items.WIND_CHARGE, 4).requires(Items.BREEZE_ROD).unlockedBy("has_breeze_rod", (Criterion<?>) has(Items.BREEZE_ROD)).save(this.output);
        shaped(RecipeCategory.COMBAT, Items.MACE, 1).define((Character) 'I', (ItemLike) Items.BREEZE_ROD).define((Character) '#', (ItemLike) Blocks.HEAVY_CORE).pattern(" # ").pattern(" I ").unlockedBy("has_breeze_rod", (Criterion<?>) has(Items.BREEZE_ROD)).unlockedBy("has_heavy_core", (Criterion<?>) has(Blocks.HEAVY_CORE)).save(this.output);
        doorBuilder(Blocks.COPPER_DOOR.weathering().unaffected(), Ingredient.of(Items.COPPER_INGOT)).unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT)).save(this.output);
        twoByTwoPacker(RecipeCategory.REDSTONE, Blocks.COPPER_TRAPDOOR.weathering().unaffected(), Items.COPPER_INGOT);
        shaped(RecipeCategory.TOOLS, Items.BUNDLE).define((Character) '-', (ItemLike) Items.STRING).define((Character) '#', (ItemLike) Items.LEATHER).pattern("-").pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy("has_string", (Criterion<?>) has(Items.STRING)).save(this.output);
        threeByThreePacker(RecipeCategory.BUILDING_BLOCKS, Blocks.POTENT_SULFUR, Items.SULFUR);
        ColorCollection.zipApply(Items.DYE, Items.DYED_BUNDLE, x$013, x$113 -> {
            this.dyedBundleRecipe(x$013, x$113);
        });
        ColorCollection.zipApply(Items.WOOL_SLAB, Items.CUSHION, x$014, x$114 -> {
            this.cushionRecipe(x$014, x$114);
        });
        this.brewingProvider.buildRecipes();
    }

    /* loaded from: client (1).jar:net/minecraft/data/recipes/packs/VanillaRecipeProvider$TrimTemplateIds.class */
    public static final class TrimTemplateIds extends Record {
        private final ResourceKey<Item> templateItem;
        private final ResourceKey<TrimPattern> pattern;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.data.recipes.packs.VanillaRecipeProvider.TrimTemplateIds.equals(java.lang.Object):boolean");
        }

        public TrimTemplateIds(ResourceKey<Item> templateItem, ResourceKey<TrimPattern> pattern) {
            this.templateItem = templateItem;
            this.pattern = pattern;
        }

        public ResourceKey<Item> templateItem() {
            return this.templateItem;
        }

        public ResourceKey<TrimPattern> pattern() {
            return this.pattern;
        }

        public ResourceKey<Recipe<?>> recipe() {
            return ResourceKey.create(Registries.RECIPE, this.templateItem.identifier().withSuffix("_smithing_trim"));
        }
    }

    public static Stream<TrimTemplateIds> smithingTrims() {
        return Stream.of((Object[]) new TrimTemplateIds[]{new TrimTemplateIds(ItemIds.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.BOLT), new TrimTemplateIds(ItemIds.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.COAST), new TrimTemplateIds(ItemIds.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.DUNE), new TrimTemplateIds(ItemIds.EYE_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.EYE), new TrimTemplateIds(ItemIds.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.FLOW), new TrimTemplateIds(ItemIds.HOST_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.HOST), new TrimTemplateIds(ItemIds.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.RAISER), new TrimTemplateIds(ItemIds.RIB_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.RIB), new TrimTemplateIds(ItemIds.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.SENTRY), new TrimTemplateIds(ItemIds.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.SHAPER), new TrimTemplateIds(ItemIds.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.SILENCE), new TrimTemplateIds(ItemIds.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.SNOUT), new TrimTemplateIds(ItemIds.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.SPIRE), new TrimTemplateIds(ItemIds.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.TIDE), new TrimTemplateIds(ItemIds.VEX_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.VEX), new TrimTemplateIds(ItemIds.WARD_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.WARD), new TrimTemplateIds(ItemIds.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.WAYFINDER), new TrimTemplateIds(ItemIds.WILD_ARMOR_TRIM_SMITHING_TEMPLATE, TrimPatterns.WILD)});
    }
}
