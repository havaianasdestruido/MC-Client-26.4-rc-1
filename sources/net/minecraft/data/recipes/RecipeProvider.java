package net.minecraft.data.recipes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.triggers.BredAnimalsTrigger;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.EnterBlockTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BannerDuplicateRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.DyeRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/data/recipes/RecipeProvider.class */
public abstract class RecipeProvider {
    private final HolderGetter<Item> items;
    private final HolderGetter<TrimPattern> trimPatterns;
    protected final RecipeOutput output;
    protected final BootstrapContext<Advancement> advancementOutput;
    private static final Map<BlockFamily.Variant, FamilyCraftingRecipeProvider> SHAPE_BUILDERS = ImmutableMap.builder().put(BlockFamily.Variant.BUTTON, context, result, base -> {
        return context.buttonBuilder(result, Ingredient.of(base));
    }).put(BlockFamily.Variant.CHISELED, context2, result2, base2 -> {
        return context2.chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, result2, Ingredient.of(base2));
    }).put(BlockFamily.Variant.CARPET, context3, result3, base3 -> {
        return context3.carpetBuilder(RecipeCategory.DECORATIONS, result3, Ingredient.of(base3));
    }).put(BlockFamily.Variant.CUT, context4, result4, base4 -> {
        return context4.cutBuilder(RecipeCategory.BUILDING_BLOCKS, result4, Ingredient.of(base4));
    }).put(BlockFamily.Variant.DOOR, context5, result5, base5 -> {
        return context5.doorBuilder(result5, Ingredient.of(base5));
    }).put(BlockFamily.Variant.CUSTOM_FENCE, context6, result6, base6 -> {
        return context6.fenceBuilder(result6, Ingredient.of(base6));
    }).put(BlockFamily.Variant.FENCE, context7, result7, base7 -> {
        return context7.fenceBuilder(result7, Ingredient.of(base7));
    }).put(BlockFamily.Variant.CUSTOM_FENCE_GATE, context8, result8, base8 -> {
        return context8.fenceGateBuilder(result8, Ingredient.of(base8));
    }).put(BlockFamily.Variant.FENCE_GATE, context9, result9, base9 -> {
        return context9.fenceGateBuilder(result9, Ingredient.of(base9));
    }).put(BlockFamily.Variant.SIGN, context10, result10, base10 -> {
        return context10.signBuilder(result10, Ingredient.of(base10));
    }).put(BlockFamily.Variant.CUSTOM_HANGING_SIGN, context11, result11, base11 -> {
        return context11.hangingSignBuilder(result11, Ingredient.of(base11));
    }).put(BlockFamily.Variant.HANGING_SIGN, context12, result12, base12 -> {
        return context12.hangingSignBuilder(result12, Ingredient.of(base12));
    }).put(BlockFamily.Variant.SLAB, context13, result13, base13 -> {
        return context13.slabBuilder(RecipeCategory.BUILDING_BLOCKS, result13, Ingredient.of(base13));
    }).put(BlockFamily.Variant.STAIRS, context14, result14, base14 -> {
        return context14.stairBuilder(result14, Ingredient.of(base14));
    }).put(BlockFamily.Variant.PRESSURE_PLATE, context15, result15, base15 -> {
        return context15.pressurePlateBuilder(RecipeCategory.REDSTONE, result15, Ingredient.of(base15));
    }).put(BlockFamily.Variant.POLISHED, context16, result16, base16 -> {
        return context16.polishedBuilder(RecipeCategory.BUILDING_BLOCKS, result16, Ingredient.of(base16));
    }).put(BlockFamily.Variant.TRAPDOOR, context17, result17, base17 -> {
        return context17.trapdoorBuilder(result17, Ingredient.of(base17));
    }).put(BlockFamily.Variant.WALL, context18, result18, base18 -> {
        return context18.wallBuilder(RecipeCategory.DECORATIONS, result18, Ingredient.of(base18));
    }).put(BlockFamily.Variant.BRICKS, context19, result19, base19 -> {
        return context19.bricksBuilder(RecipeCategory.BUILDING_BLOCKS, result19, Ingredient.of(base19));
    }).put(BlockFamily.Variant.TILES, context20, result20, base20 -> {
        return context20.tilesBuilder(RecipeCategory.BUILDING_BLOCKS, result20, Ingredient.of(base20));
    }).put(BlockFamily.Variant.PILLAR, context21, result21, base21 -> {
        return context21.pillarBuilder(RecipeCategory.BUILDING_BLOCKS, result21, Ingredient.of(base21));
    }).build();
    private static final Map<BlockFamily.Variant, FamilyStonecutterRecipeProvider> STONECUTTER_RECIPE_BUILDERS = ImmutableMap.builder().put(BlockFamily.Variant.SLAB, context, result, base -> {
        context.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result, base, 2);
    }).put(BlockFamily.Variant.STAIRS, context2, result2, base2 -> {
        context2.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result2, base2, 1);
    }).put(BlockFamily.Variant.BRICKS, context3, result3, base3 -> {
        context3.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result3, base3, 1);
    }).put(BlockFamily.Variant.WALL, context4, result4, base4 -> {
        context4.stonecutterResultFromBase(RecipeCategory.DECORATIONS, result4, base4, 1);
    }).put(BlockFamily.Variant.CHISELED, context5, result5, base5 -> {
        context5.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result5, base5, 1);
    }).put(BlockFamily.Variant.POLISHED, context6, result6, base6 -> {
        context6.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result6, base6, 1);
    }).put(BlockFamily.Variant.CUT, context7, result7, base7 -> {
        context7.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result7, base7, 1);
    }).put(BlockFamily.Variant.TILES, context8, result8, base8 -> {
        context8.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result8, base8, 1);
    }).put(BlockFamily.Variant.PILLAR, context9, result9, base9 -> {
        context9.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result9, base9, 1);
    }).put(BlockFamily.Variant.COBBLED, context10, result10, base10 -> {
        context10.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, result10, base10, 1);
    }).build();

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/data/recipes/RecipeProvider$FamilyCraftingRecipeProvider.class */
    public interface FamilyCraftingRecipeProvider {
        RecipeBuilder create(RecipeProvider context, ItemLike result, ItemLike base);
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/data/recipes/RecipeProvider$FamilyStonecutterRecipeProvider.class */
    public interface FamilyStonecutterRecipeProvider {
        void create(RecipeProvider context, ItemLike result, ItemLike base);
    }

    protected abstract void buildRecipes();

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeProvider(final BootstrapContext<Recipe<?>> recipeOutput, final BootstrapContext<Advancement> advancementOutput) {
        this.advancementOutput = advancementOutput;
        this.output = new RecipeOutput(this) { // from class: net.minecraft.data.recipes.RecipeProvider.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.data.recipes.RecipeOutput
            public void accept(final ResourceKey<Recipe<?>> id, final Recipe<?> recipe, final AdvancementHolder advancementHolder) {
                recipeOutput.register(id, recipe);
                if (advancementHolder != null) {
                    acceptAdvancement(advancementHolder);
                }
            }

            private void acceptAdvancement(final AdvancementHolder advancementHolder) {
                advancementHolder.register(advancementOutput);
            }

            @Override // net.minecraft.data.recipes.RecipeOutput
            public Advancement.Builder advancement() {
                return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
            }

            @Override // net.minecraft.data.worldgen.BootstrapContextAccess
            public <S> HolderGetter<S> lookup(final ResourceKey<? extends Registry<? extends S>> key) {
                return recipeOutput.lookup(key);
            }

            @Override // net.minecraft.data.worldgen.BootstrapContextAccess
            @Deprecated
            public <S> Stream<Holder.Reference<S>> listContextElements(final ResourceKey<? extends Registry<? extends S>> key) {
                return recipeOutput.listContextElements(key);
            }
        };
        this.items = recipeOutput.lookup(Registries.ITEM);
        this.trimPatterns = recipeOutput.lookup(Registries.TRIM_PATTERN);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateForEnabledBlockFamilies(final FeatureFlagSet flagSet) {
        BlockFamilies.getAllFamilies().forEach(family -> {
            generateRecipes(family, flagSet);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void oneToOneConversionRecipe(final ItemLike product, final ItemLike resource, final String group) {
        oneToOneConversionRecipe(product, resource, group, 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void oneToOneConversionRecipe(final ItemLike product, final ItemLike resource, final String group, final int productCount) {
        shapeless(RecipeCategory.MISC, product, productCount).requires(resource).group(group).unlockedBy(getHasName(resource), (Criterion<?>) has(resource)).save(this.output, getConversionRecipeName(product, resource));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void oreSmelting(final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group) {
        oreCooking(SmeltingRecipe::new, smeltables, craftingCategory, cookingCategory, result, experience, cookingTime, group, "_from_smelting");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void oreBlasting(final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group) {
        oreCooking(BlastingRecipe::new, smeltables, craftingCategory, cookingCategory, result, experience, cookingTime, group, "_from_blasting");
    }

    private <T extends AbstractCookingRecipe> void oreCooking(final AbstractCookingRecipe.Factory<T> factory, final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group, final String fromDesc) {
        for (ItemLike item : smeltables) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(item), craftingCategory, cookingCategory, result, experience, cookingTime, factory).group(group).unlockedBy(getHasName(item), (Criterion<?>) has(item)).save(this.output, getItemName(result) + fromDesc + "_" + getItemName(item));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void netheriteSmithing(final Item base, final RecipeCategory category, final Item result) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(base), tag(ItemTags.NETHERITE_TOOL_MATERIALS), category, result).unlocks("has_netherite_ingot", has(ItemTags.NETHERITE_TOOL_MATERIALS)).save(this.output, getItemName(result) + "_smithing");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void trimSmithing(final ResourceKey<Item> trimTemplateId, final ResourceKey<TrimPattern> patternId, final ResourceKey<Recipe<?>> recipeId) {
        Holder.Reference<TrimPattern> pattern = this.trimPatterns.getOrThrow(patternId);
        Holder.Reference<Item> trimTemplate = this.items.getOrThrow(trimTemplateId);
        SmithingTrimRecipeBuilder.smithingTrim(Ingredient.of(trimTemplate), tag(ItemTags.TRIMMABLE_ARMOR), tag(ItemTags.TRIM_MATERIALS), pattern, RecipeCategory.MISC).unlocks("has_smithing_trim_template", has(trimTemplate)).save(this.output, recipeId);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void twoByTwoPacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient) {
        shaped(category, result, 1).define((Character) '#', ingredient).pattern("##").pattern("##").unlockedBy(getHasName(ingredient), (Criterion<?>) has(ingredient)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void threeByThreePacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient, final String unlockedBy) {
        shapeless(category, result).requires(ingredient, 9).unlockedBy(unlockedBy, (Criterion<?>) has(ingredient)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void threeByThreePacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient) {
        threeByThreePacker(category, result, ingredient, getHasName(ingredient));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void planksFromLog(final ItemLike result, final TagKey<Item> logs, final int count) {
        shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_log", (Criterion<?>) has(logs)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void planksFromLogs(final ItemLike result, final TagKey<Item> logs, final int count) {
        shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_logs", (Criterion<?>) has(logs)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void woodFromLogs(final ItemLike result, final ItemLike log) {
        shaped(RecipeCategory.BUILDING_BLOCKS, result, 3).define((Character) '#', log).pattern("##").pattern("##").group("bark").unlockedBy("has_log", (Criterion<?>) has(log)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void woodenBoat(final ItemLike result, final ItemLike planks) {
        shaped(RecipeCategory.TRANSPORTATION, result).define((Character) '#', planks).pattern("# #").pattern("###").group("boat").unlockedBy("in_water", (Criterion<?>) insideOf(Blocks.WATER)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void chestBoat(final ItemLike chestBoat, final ItemLike boat) {
        shapeless(RecipeCategory.TRANSPORTATION, chestBoat).requires(Blocks.CHEST).requires(boat).group("chest_boat").unlockedBy("has_boat", (Criterion<?>) has(ItemTags.BOATS)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder buttonBuilder(final ItemLike result, final Ingredient base) {
        return shapeless(RecipeCategory.REDSTONE, result).requires(base);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeBuilder doorBuilder(final ItemLike result, final Ingredient base) {
        return shaped(RecipeCategory.REDSTONE, result, 3).define((Character) '#', base).pattern("##").pattern("##").pattern("##");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder fenceBuilder(final ItemLike result, final Ingredient base) {
        int count = result == Blocks.NETHER_BRICK_FENCE ? 6 : 3;
        Item base2 = result == Blocks.NETHER_BRICK_FENCE ? Items.NETHER_BRICK : Items.STICK;
        return shaped(RecipeCategory.DECORATIONS, result, count).define((Character) 'W', base).define((Character) '#', (ItemLike) base2).pattern("W#W").pattern("W#W");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder fenceGateBuilder(final ItemLike result, final Ingredient planks) {
        return shaped(RecipeCategory.REDSTONE, result).define((Character) '#', (ItemLike) Items.STICK).define((Character) 'W', planks).pattern("#W#").pattern("#W#");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void pressurePlate(final ItemLike result, final ItemLike base) {
        pressurePlateBuilder(RecipeCategory.REDSTONE, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder pressurePlateBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result).define((Character) '#', base).pattern("##");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void slab(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        slabBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void shelf(final ItemLike result, final ItemLike strippedLogs) {
        shaped(RecipeCategory.DECORATIONS, result, 6).define((Character) '#', strippedLogs).pattern("###").pattern("   ").pattern("###").group("shelf").unlockedBy(getHasName(strippedLogs), (Criterion<?>) has(strippedLogs)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeBuilder slabBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 6).define((Character) '#', base).pattern("###");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeBuilder stairBuilder(final ItemLike result, final Ingredient base) {
        return shaped(RecipeCategory.BUILDING_BLOCKS, result, 4).define((Character) '#', base).pattern("#  ").pattern("## ").pattern("###");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeBuilder trapdoorBuilder(final ItemLike result, final Ingredient base) {
        return shaped(RecipeCategory.REDSTONE, result, 2).define((Character) '#', base).pattern("###").pattern("###");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder signBuilder(final ItemLike result, final Ingredient planks) {
        return shaped(RecipeCategory.DECORATIONS, result, 3).group("sign").define((Character) '#', planks).define((Character) 'X', (ItemLike) Items.STICK).pattern("###").pattern("###").pattern(" X ");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RecipeBuilder hangingSignBuilder(final ItemLike result, final Ingredient ingredient) {
        return shaped(RecipeCategory.DECORATIONS, result, 6).group("hanging_sign").define((Character) '#', ingredient).define((Character) 'X', (ItemLike) Items.IRON_CHAIN).pattern("X X").pattern("###").pattern("###");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void colorItemWithDye(final List<Item> dyes, final List<Item> items, final String groupName, final RecipeCategory category) {
        colorWithDye(dyes, items, null, groupName, category);
    }

    protected void colorWithDye(final List<Item> dyes, final List<Item> dyedItems, final Item uncoloredItem, final String groupName, final RecipeCategory category) {
        for (int dyeIndex = 0; dyeIndex < dyes.size(); dyeIndex++) {
            Item dye = dyes.get(dyeIndex);
            Item dyedItem = dyedItems.get(dyeIndex);
            Stream<Item> sourceItems = dyedItems.stream().filter(b -> {
                return !b.equals(dyedItem);
            });
            if (uncoloredItem != null) {
                sourceItems = Stream.concat(sourceItems, Stream.of(uncoloredItem));
            }
            shapeless(category, dyedItem).requires(dye).requires(Ingredient.of(sourceItems)).group(groupName).unlockedBy("has_needed_dye", has(dye)).save(this.output, "dye_" + getItemName(dyedItem));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void carpet(final ItemLike result, final ItemLike sourceItem) {
        shaped(RecipeCategory.DECORATIONS, result, 3).define((Character) '#', sourceItem).pattern("##").group("carpet").unlockedBy(getHasName(sourceItem), (Criterion<?>) has(sourceItem)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void bedFromPlanksAndWool(final ItemLike result, final ItemLike wool) {
        shaped(RecipeCategory.DECORATIONS, result).define((Character) '#', wool).define((Character) 'X', ItemTags.PLANKS).pattern("###").pattern("XXX").group("bed").unlockedBy(getHasName(wool), (Criterion<?>) has(wool)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void banner(final ItemLike result, final ItemLike wool) {
        shaped(RecipeCategory.DECORATIONS, result).define((Character) '#', wool).define((Character) '|', (ItemLike) Items.STICK).pattern("###").pattern("###").pattern(" | ").group("banner").unlockedBy(getHasName(wool), (Criterion<?>) has(wool)).save(this.output);
        SpecialRecipeBuilder.special(() -> {
            return new BannerDuplicateRecipe(Ingredient.of(result), new ItemStackTemplate(result.asItem()));
        }).save(this.output, getItemName(result) + "_duplicate");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stainedGlassFromGlassAndDye(final ItemLike result, final ItemLike dye) {
        shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define((Character) '#', (ItemLike) Blocks.GLASS).define((Character) 'X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_glass").unlockedBy("has_glass", (Criterion<?>) has(Blocks.GLASS)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dryGhast(final ItemLike result) {
        shaped(RecipeCategory.BUILDING_BLOCKS, result, 1).define((Character) '#', (ItemLike) Items.GHAST_TEAR).define((Character) 'X', (ItemLike) Items.SOUL_SAND).pattern("###").pattern("#X#").pattern("###").group("dry_ghast").unlockedBy(getHasName(Items.GHAST_TEAR), (Criterion<?>) has(Items.GHAST_TEAR)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void harness(final ItemLike result, final ItemLike wool) {
        shaped(RecipeCategory.COMBAT, result).define((Character) '#', wool).define((Character) 'G', (ItemLike) Items.GLASS).define((Character) 'L', (ItemLike) Items.LEATHER).pattern("LLL").pattern("G#G").group(PartNames.HARNESS).unlockedBy("has_dried_ghast", (Criterion<?>) has(Blocks.DRIED_GHAST)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stainedGlassPaneFromStainedGlass(final ItemLike result, final ItemLike stainedGlass) {
        shaped(RecipeCategory.DECORATIONS, result, 16).define((Character) '#', stainedGlass).pattern("###").pattern("###").group("stained_glass_pane").unlockedBy("has_glass", (Criterion<?>) has(stainedGlass)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stainedGlassPaneFromGlassPaneAndDye(final ItemLike result, final ItemLike dye) {
        shaped(RecipeCategory.DECORATIONS, result, 8).define((Character) '#', (ItemLike) Blocks.GLASS_PANE).define((Character) '$', dye).pattern("###").pattern("#$#").pattern("###").group("stained_glass_pane").unlockedBy("has_glass_pane", (Criterion<?>) has(Blocks.GLASS_PANE)).unlockedBy(getHasName(dye), (Criterion<?>) has(dye)).save(this.output, getConversionRecipeName(result, Blocks.GLASS_PANE));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void coloredTerracottaFromTerracottaAndDye(final ItemLike result, final ItemLike dye) {
        shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define((Character) '#', (ItemLike) Blocks.TERRACOTTA).define((Character) 'X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_terracotta").unlockedBy("has_terracotta", (Criterion<?>) has(Blocks.TERRACOTTA)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void concretePowder(final ItemLike result, final ItemLike dye) {
        shapeless(RecipeCategory.BUILDING_BLOCKS, result, 8).requires(dye).requires(Blocks.SAND, 4).requires(Blocks.GRAVEL, 4).group("concrete_powder").unlockedBy("has_sand", (Criterion<?>) has(Blocks.SAND)).unlockedBy("has_gravel", (Criterion<?>) has(Blocks.GRAVEL)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void candle(final ItemLike result, final ItemLike dye) {
        shapeless(RecipeCategory.DECORATIONS, result).requires(Blocks.CANDLE).requires(dye).group("dyed_candle").unlockedBy(getHasName(dye), (Criterion<?>) has(dye)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void wall(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        wallBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder wallBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 6).define((Character) '#', base).pattern("###").pattern("###");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder bricksBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 4).define((Character) '#', base).pattern("##").pattern("##");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder tilesBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 4).define((Character) '#', base).pattern("##").pattern("##");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder pillarBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 2).define((Character) '#', base).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void polished(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        polishedBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public RecipeBuilder polishedBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 4).define((Character) 'S', base).pattern("SS").pattern("SS");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void cut(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        cutBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ShapedRecipeBuilder cutBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 4).define((Character) '#', base).pattern("##").pattern("##");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void chiseled(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        chiseledBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void mosaicBuilder(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        shaped(category, result).define((Character) '#', base).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapedRecipeBuilder chiseledBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result).define((Character) '#', base).pattern(Scoreboard.HIDDEN_SCORE_PREFIX).pattern(Scoreboard.HIDDEN_SCORE_PREFIX);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapedRecipeBuilder carpetBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
        return shaped(category, result, 3).define((Character) '#', base).pattern("##").group("carpet");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike base) {
        stonecutterResultFromBase(category, result, base, 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike base, final int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output, getConversionRecipeName(result, base) + "_stonecutting");
    }

    private void smeltingResultFromBase(final ItemLike result, final ItemLike base) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, result, 0.1f, 200).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void nineBlockStorageRecipes(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm) {
        nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), null, getSimpleRecipeName(unpackedForm), null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void nineBlockStorageRecipesWithCustomPacking(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String packingRecipeId, final String packingRecipeGroup) {
        nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, packingRecipeId, packingRecipeGroup, getSimpleRecipeName(unpackedForm), null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void nineBlockStorageRecipesRecipesWithCustomUnpacking(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String unpackingRecipeId, final String unpackingRecipeGroup) {
        nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), null, unpackingRecipeId, unpackingRecipeGroup);
    }

    private void nineBlockStorageRecipes(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String packingRecipeId, final String packingRecipeGroup, final String unpackingRecipeId, final String unpackingRecipeGroup) {
        shapeless(unpackedFormCategory, unpackedForm, 9).requires(packedForm).group(unpackingRecipeGroup).unlockedBy(getHasName(packedForm), (Criterion<?>) has(packedForm)).save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.parse(unpackingRecipeId)));
        shaped(packedFormCategory, packedForm).define((Character) '#', unpackedForm).pattern("###").pattern("###").pattern("###").group(packingRecipeGroup).unlockedBy(getHasName(unpackedForm), (Criterion<?>) has(unpackedForm)).save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.parse(packingRecipeId)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void copySmithingTemplate(final ItemLike smithingTemplate, final ItemLike baseMaterial) {
        shaped(RecipeCategory.MISC, smithingTemplate, 2).define((Character) '#', (ItemLike) Items.DIAMOND).define((Character) 'C', baseMaterial).define((Character) 'S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), (Criterion<?>) has(smithingTemplate)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void copySmithingTemplate(final ItemLike smithingTemplate, final Ingredient baseMaterials) {
        shaped(RecipeCategory.MISC, smithingTemplate, 2).define((Character) '#', (ItemLike) Items.DIAMOND).define((Character) 'C', baseMaterials).define((Character) 'S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), (Criterion<?>) has(smithingTemplate)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T extends AbstractCookingRecipe> void cookRecipes(final String source, final AbstractCookingRecipe.Factory<T> factory, final int cookingTime) {
        simpleCookingRecipe(source, factory, cookingTime, Items.BEEF, Items.COOKED_BEEF, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.CHICKEN, Items.COOKED_CHICKEN, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.COD, Items.COOKED_COD, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.KELP, Items.DRIED_KELP, 0.1f);
        simpleCookingRecipe(source, factory, cookingTime, Items.SALMON, Items.COOKED_SALMON, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.MUTTON, Items.COOKED_MUTTON, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.PORKCHOP, Items.COOKED_PORKCHOP, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.POTATO, Items.BAKED_POTATO, 0.35f);
        simpleCookingRecipe(source, factory, cookingTime, Items.RABBIT, Items.COOKED_RABBIT, 0.35f);
    }

    private <T extends AbstractCookingRecipe> void simpleCookingRecipe(final String source, final AbstractCookingRecipe.Factory<T> factory, final int cookingTime, final ItemLike base, final ItemLike result, final float experience) {
        SimpleCookingRecipeBuilder.generic(Ingredient.of(base), RecipeCategory.FOOD, CookingBookCategory.FOOD, result, experience, cookingTime, factory).unlockedBy(getHasName(base), (Criterion<?>) has(base)).save(this.output, getItemName(result) + "_from_" + source);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void waxRecipes(final FeatureFlagSet flagSet) {
        HoneycombItem.WAXABLES.get().forEach(block, waxedBlock -> {
            if (!waxedBlock.requiredFeatures().isSubsetOf(flagSet)) {
                return;
            }
            Pair<RecipeCategory, String> pair = (Pair) HoneycombItem.WAXED_RECIPES.getOrDefault(waxedBlock, Pair.of(RecipeCategory.BUILDING_BLOCKS, getItemName(waxedBlock)));
            RecipeCategory recipeCategory = (RecipeCategory) pair.getFirst();
            String group = (String) pair.getSecond();
            shapeless(recipeCategory, waxedBlock).requires(block).requires(Items.HONEYCOMB).group(group).unlockedBy(getHasName(block), (Criterion<?>) has(block)).save(this.output, getConversionRecipeName(waxedBlock, Items.HONEYCOMB));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void grate(final Block grateBlock, final Block material) {
        shaped(RecipeCategory.BUILDING_BLOCKS, grateBlock, 4).define((Character) 'M', (ItemLike) material).pattern(" M ").pattern("M M").pattern(" M ").group(getItemName(grateBlock)).unlockedBy(getHasName(material), (Criterion<?>) has(material)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void copperBulb(final Block copperBulb, final Block copperMaterial) {
        shaped(RecipeCategory.REDSTONE, copperBulb, 4).define((Character) 'C', (ItemLike) copperMaterial).define((Character) 'R', (ItemLike) Items.REDSTONE).define((Character) 'B', (ItemLike) Items.BLAZE_ROD).pattern(" C ").pattern("CBC").pattern(" R ").unlockedBy(getHasName(copperMaterial), (Criterion<?>) has(copperMaterial)).group(getItemName(copperBulb)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void waxedChiseled(final Block result, final Block material) {
        shaped(RecipeCategory.BUILDING_BLOCKS, result).define((Character) 'M', (ItemLike) material).pattern(" M ").pattern(" M ").group(getItemName(result)).unlockedBy(getHasName(material), (Criterion<?>) has(material)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void suspiciousStew(final Item item, final SuspiciousEffectHolder effectHolder) {
        ItemStackTemplate stew = new ItemStackTemplate(Items.SUSPICIOUS_STEW, DataComponentPatch.builder().set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effectHolder.getSuspiciousEffects()).build());
        shapeless(RecipeCategory.FOOD, stew).requires(Items.BOWL).requires(ItemTags.MUSHROOMS).requires(ItemTags.MUSHROOMS).requires(item).group("suspicious_stew").unlockedBy(getHasName(item), (Criterion<?>) has(item)).save(this.output, getItemName(stew.item().value()) + "_from_" + getItemName(item));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dyedItem(final Item target, final String group) {
        CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.MISC, commonInfo, bookInfo -> {
            return new DyeRecipe(commonInfo, bookInfo, Ingredient.of(target), tag(ItemTags.DYES), new ItemStackTemplate(target));
        }).unlockedBy(getHasName(target), has(target)).group(group).save(this.output, getItemName(target) + "_dyed");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dyedShulkerBoxRecipe(final Item dye, final Item dyedResult) {
        TransmuteRecipeBuilder.transmute(RecipeCategory.DECORATIONS, tag(ItemTags.SHULKER_BOXES), Ingredient.of(dye), dyedResult).group("shulker_box_dye").unlockedBy("has_shulker_box", (Criterion<?>) has(ItemTags.SHULKER_BOXES)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dyedBundleRecipe(final Item dye, final Item dyedResult) {
        TransmuteRecipeBuilder.transmute(RecipeCategory.TOOLS, tag(ItemTags.BUNDLES), Ingredient.of(dye), dyedResult).group("bundle_dye").unlockedBy(getHasName(dye), (Criterion<?>) has(dye)).save(this.output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void cushionRecipe(final Item woolSlab, final Item result) {
        shaped(RecipeCategory.DECORATIONS, result, 1).define((Character) '#', (ItemLike) woolSlab).group("cushion").unlockedBy(getHasName(woolSlab), (Criterion<?>) has(woolSlab)).pattern("###").save(this.output);
    }

    protected void generateRecipes(final BlockFamily family, final FeatureFlagSet flagSet) {
        family.getVariants().forEach(variant, result -> {
            if (!result.requiredFeatures().isSubsetOf(flagSet)) {
                return;
            }
            if (family.shouldGenerateCraftingRecipe()) {
                generateCraftingRecipe(family, variant, result, getBaseBlockForCrafting(family, variant));
            }
            if (family.shouldGenerateSmeltingRecipe()) {
                generateSmeltingRecipe(variant, result, getBaseBlockForCrafting(family, variant));
            }
            if (family.shouldGenerateStonecutterRecipe()) {
                generateStonecutterRecipe(family, variant, family.getBaseBlock());
            }
        });
    }

    private void generateCraftingRecipe(final BlockFamily family, final BlockFamily.Variant variant, final Block result, final ItemLike base) {
        FamilyCraftingRecipeProvider recipeFunction = SHAPE_BUILDERS.get(variant);
        if (recipeFunction != null) {
            RecipeBuilder builder = recipeFunction.create(this, result, base);
            family.getRecipeGroupPrefix().ifPresent(prefix -> {
                builder.group(variant.getPrefixedRecipeGroup(prefix));
            });
            builder.unlockedBy(getCraftingCriterionName(family, variant, base), has(base));
            builder.save(this.output);
        }
    }

    private void generateSmeltingRecipe(final BlockFamily.Variant variant, final Block result, final ItemLike base) {
        if (variant == BlockFamily.Variant.CRACKED) {
            smeltingResultFromBase(result, base);
        }
        if (variant == BlockFamily.Variant.COBBLED) {
            smeltingResultFromBase(base, result);
        }
    }

    private void generateStonecutterRecipe(final BlockFamily family, final BlockFamily.Variant variant, final Block base) {
        BlockFamily childVariantFamily;
        FamilyStonecutterRecipeProvider recipeFunction = STONECUTTER_RECIPE_BUILDERS.get(variant);
        if (recipeFunction != null) {
            recipeFunction.create(this, family.get(variant), base);
        }
        if ((variant == BlockFamily.Variant.POLISHED || variant == BlockFamily.Variant.CUT || variant == BlockFamily.Variant.BRICKS || variant == BlockFamily.Variant.TILES || variant == BlockFamily.Variant.PILLAR || variant == BlockFamily.Variant.COBBLED) && (childVariantFamily = BlockFamilies.getFamily(family.get(variant))) != null) {
            childVariantFamily.getVariants().forEach(childVariant, r -> {
                generateStonecutterRecipe(childVariantFamily, childVariant, base);
            });
        }
    }

    private Block getBaseBlockForCrafting(final BlockFamily family, final BlockFamily.Variant variant) {
        BlockFamily.Variant baseVariant = variant.getBaseVariantForCrafting();
        if (baseVariant != null) {
            if (!family.getVariants().containsKey(baseVariant)) {
                throw new IllegalStateException(baseVariant.name() + " is not defined for the family.");
            }
            return family.get(baseVariant);
        }
        return family.getBaseBlock();
    }

    private String getCraftingCriterionName(final BlockFamily family, final BlockFamily.Variant variant, final ItemLike base) {
        if (base != family.getBaseBlock()) {
            return "has_" + variant.getBaseVariantForCrafting().getRecipeGroup();
        }
        return family.getRecipeUnlockedBy().orElseGet(() -> {
            return getHasName(base);
        });
    }

    private static Criterion<EnterBlockTrigger.TriggerInstance> insideOf(final Block block) {
        return CriteriaTriggers.ENTER_BLOCK.createCriterion(new EnterBlockTrigger.TriggerInstance(Optional.empty(), Optional.of(HolderSet.direct(block.builtInRegistryHolder())), Optional.empty()));
    }

    protected Criterion<BredAnimalsTrigger.TriggerInstance> bredAnimal() {
        return CriteriaTriggers.BRED_ANIMALS.createCriterion(new BredAnimalsTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
    }

    private Criterion<InventoryChangeTrigger.TriggerInstance> has(final MinMaxBounds.Ints count, final ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item).withCount(count));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Criterion<InventoryChangeTrigger.TriggerInstance> has(final ItemLike item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, item));
    }

    protected static Criterion<InventoryChangeTrigger.TriggerInstance> has(final Holder<Item> item) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(HolderSet.direct(item)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Criterion<InventoryChangeTrigger.TriggerInstance> has(final TagKey<Item> tag) {
        return inventoryTrigger(ItemPredicate.Builder.item().of(this.items, tag));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate.Builder... predicates) {
        return inventoryTrigger((ItemPredicate[]) Arrays.stream(predicates).map((v0) -> {
            return v0.build();
        }).toArray(x$0 -> {
            return new ItemPredicate[x$0];
        }));
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate... predicates) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(Optional.empty(), InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of((Object[]) predicates)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getHasName(final ItemLike baseBlock) {
        return "has_" + getItemName(baseBlock);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getItemName(final ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem()).getPath();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getSimpleRecipeName(final ItemLike itemLike) {
        return getItemName(itemLike);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getConversionRecipeName(final ItemLike product, final ItemLike material) {
        return getItemName(product) + "_from_" + getItemName(material);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getSmeltingRecipeName(final ItemLike product) {
        return getItemName(product) + "_from_smelting";
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getBlastingRecipeName(final ItemLike product) {
        return getItemName(product) + "_from_blasting";
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Ingredient tag(final TagKey<Item> id) {
        return Ingredient.of(this.items.getOrThrow(id));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike item) {
        return ShapedRecipeBuilder.shaped(this.items, category, item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike item, final int count) {
        return ShapedRecipeBuilder.shaped(this.items, category, item, count);
    }

    protected ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemStackTemplate result) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, result);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike item) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, item);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike item, final int count) {
        return ShapelessRecipeBuilder.shapeless(this.items, category, item, count);
    }
}
