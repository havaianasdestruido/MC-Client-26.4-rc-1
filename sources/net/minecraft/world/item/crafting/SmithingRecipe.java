package net.minecraft.world.item.crafting;

import java.util.Optional;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/SmithingRecipe.class */
public interface SmithingRecipe extends Recipe<SmithingRecipeInput> {
    @Override // net.minecraft.world.item.crafting.Recipe
    RecipeSerializer<? extends Recipe<SmithingRecipeInput>> getSerializer();

    Optional<Ingredient> templateIngredient();

    Ingredient baseIngredient();

    Optional<Ingredient> additionIngredient();

    @Override // net.minecraft.world.item.crafting.Recipe
    default RecipeType<? extends Recipe<SmithingRecipeInput>> getType() {
        return RecipeType.SMITHING;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    default boolean matches(final SmithingRecipeInput input, final Level level) {
        return Ingredient.testOptionalIngredient(templateIngredient(), input.template()) && baseIngredient().test(input.base()) && Ingredient.testOptionalIngredient(additionIngredient(), input.addition());
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    default RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.SMITHING;
    }
}
