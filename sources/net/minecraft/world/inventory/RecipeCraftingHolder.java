package net.minecraft.world.inventory;

import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/inventory/RecipeCraftingHolder.class */
public interface RecipeCraftingHolder {
    void setRecipeUsed(final RecipeHolder<?> recipeUsed);

    RecipeHolder<?> getRecipeUsed();

    /* JADX WARN: Type inference failed for: r0v5, types: [net.minecraft.world.item.crafting.Recipe] */
    default void awardUsedRecipes(final Player player, final List<ItemStack> itemStacks) {
        RecipeHolder<?> recipeUsed = getRecipeUsed();
        if (recipeUsed != null) {
            player.triggerRecipeCrafted(recipeUsed, itemStacks);
            if (!recipeUsed.value().isSpecial()) {
                player.awardRecipes(Collections.singleton(recipeUsed));
                setRecipeUsed(null);
            }
        }
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [net.minecraft.world.item.crafting.Recipe] */
    default boolean setRecipeUsed(final ServerPlayer player, final RecipeHolder<?> recipe) {
        if (recipe.value().isSpecial() || !((Boolean) player.level().getGameRules().get(GameRules.LIMITED_CRAFTING)).booleanValue() || player.getRecipeBook().contains(recipe.id())) {
            setRecipeUsed(recipe);
            return true;
        }
        return false;
    }
}
