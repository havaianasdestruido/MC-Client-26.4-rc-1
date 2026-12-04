package net.minecraft.data.recipes;

import java.util.Objects;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/data/recipes/RecipeBuilder.class */
public interface RecipeBuilder {
    public static final Identifier ROOT_RECIPE_ADVANCEMENT = Identifier.withDefaultNamespace("recipes/root");

    RecipeBuilder unlockedBy(String name, Criterion<?> criterion);

    RecipeBuilder group(String group);

    ResourceKey<Recipe<?>> defaultId();

    void save(RecipeOutput output, ResourceKey<Recipe<?>> location);

    default void save(final RecipeOutput output) {
        ResourceKey<Recipe<?>> defaultKey = defaultId();
        if (defaultKey == null) {
            throw new IllegalStateException("Recipe has no name to derive an id from - save it with an explicit id");
        }
        save(output, defaultKey);
    }

    default void save(final RecipeOutput output, final String id) {
        ResourceKey<Recipe<?>> defaultKey = defaultId();
        ResourceKey<Recipe<?>> overriddenKey = ResourceKey.create(Registries.RECIPE, Identifier.parse(id));
        if (overriddenKey == defaultKey) {
            throw new IllegalStateException("Recipe " + id + " should remove its 'save' argument as it is equal to default one");
        }
        save(output, overriddenKey);
    }

    static CraftingBookCategory determineCraftingBookCategory(final RecipeCategory category) {
        switch (category) {
            case BUILDING_BLOCKS:
                return CraftingBookCategory.BUILDING;
            case TOOLS:
            case COMBAT:
                return CraftingBookCategory.EQUIPMENT;
            case REDSTONE:
                return CraftingBookCategory.REDSTONE;
            default:
                return CraftingBookCategory.MISC;
        }
    }

    static Recipe.CommonInfo createCraftingCommonInfo(final boolean showNotification) {
        return new Recipe.CommonInfo(showNotification);
    }

    static CraftingRecipe.CraftingBookInfo createCraftingBookInfo(final RecipeCategory category, final String group) {
        return new CraftingRecipe.CraftingBookInfo(determineCraftingBookCategory(category), (String) Objects.requireNonNullElse(group, LocalTime.ROOT_LOCALE));
    }

    static ResourceKey<Recipe<?>> getDefaultRecipeId(final ItemInstance result) {
        return ResourceKey.create(Registries.RECIPE, ((ResourceKey) result.typeHolder().unwrapKey().orElseThrow()).identifier());
    }
}
