package net.minecraft.data.recipes;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.ItemLike;

/* loaded from: client (1).jar:net/minecraft/data/recipes/SingleItemRecipeBuilder.class */
public class SingleItemRecipeBuilder implements RecipeBuilder {
    private final RecipeCategory category;
    private final ItemStackTemplate result;
    private final Ingredient ingredient;
    private final RecipeUnlockAdvancementBuilder advancementBuilder;
    private final SingleItemRecipe.Factory<?> factory;

    @Override // net.minecraft.data.recipes.RecipeBuilder
    public /* bridge */ /* synthetic */ RecipeBuilder unlockedBy(final String name, final Criterion criterion) {
        return unlockedBy(name, (Criterion<?>) criterion);
    }

    private SingleItemRecipeBuilder(final RecipeCategory category, final SingleItemRecipe.Factory<?> factory, final Ingredient ingredient, final ItemStackTemplate result) {
        this.advancementBuilder = new RecipeUnlockAdvancementBuilder();
        this.category = category;
        this.result = result;
        this.ingredient = ingredient;
        this.factory = factory;
    }

    public SingleItemRecipeBuilder(final RecipeCategory category, final SingleItemRecipe.Factory<?> factory, final Ingredient ingredient, final ItemLike result, final int count) {
        this(category, factory, ingredient, new ItemStackTemplate(result.asItem(), count));
    }

    public static SingleItemRecipeBuilder stonecutting(final Ingredient ingredient, final RecipeCategory category, final ItemLike result, final int count) {
        return new SingleItemRecipeBuilder(category, StonecutterRecipe::new, ingredient, result, count);
    }

    @Override // net.minecraft.data.recipes.RecipeBuilder
    public SingleItemRecipeBuilder unlockedBy(final String name, final Criterion<?> criterion) {
        this.advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override // net.minecraft.data.recipes.RecipeBuilder
    public SingleItemRecipeBuilder group(final String group) {
        return this;
    }

    @Override // net.minecraft.data.recipes.RecipeBuilder
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(this.result);
    }

    @Override // net.minecraft.data.recipes.RecipeBuilder
    public void save(final RecipeOutput output, final ResourceKey<Recipe<?>> id) {
        output.accept(id, this.factory.create(new Recipe.CommonInfo(true), this.ingredient, this.result), this.advancementBuilder.build(output, id, this.category));
    }
}
