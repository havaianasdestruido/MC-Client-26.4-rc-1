package net.minecraft.client.gui.screens.recipebook;

import java.util.List;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/FurnaceRecipeBookComponent.class */
public class FurnaceRecipeBookComponent extends RecipeBookComponent<AbstractFurnaceMenu> {
    private static final WidgetSprites FILTER_SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("recipe_book/furnace_filter_enabled"), Identifier.withDefaultNamespace("recipe_book/furnace_filter_disabled"), Identifier.withDefaultNamespace("recipe_book/furnace_filter_enabled_highlighted"), Identifier.withDefaultNamespace("recipe_book/furnace_filter_disabled_highlighted"));
    private final Component recipeFilterName;

    public FurnaceRecipeBookComponent(final AbstractFurnaceMenu menu, final Component recipeFilterName, final List<RecipeBookComponent.TabInfo> tabInfos) {
        super(menu, tabInfos);
        this.recipeFilterName = recipeFilterName;
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected WidgetSprites getFilterButtonTextures() {
        return FILTER_SPRITES;
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected boolean isCraftingSlot(final Slot slot) {
        switch (slot.index) {
            case 0:
            case 1:
            case 2:
                return true;
            default:
                return false;
        }
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected void fillGhostRecipe(final GhostSlots ghostSlots, final RecipeDisplay recipe, final ContextMap context) {
        ghostSlots.setResult(((AbstractFurnaceMenu) this.menu).getResultSlot(), context, recipe.result());
        if (recipe instanceof FurnaceRecipeDisplay) {
            FurnaceRecipeDisplay furnaceRecipe = (FurnaceRecipeDisplay) recipe;
            ghostSlots.setInput(((AbstractFurnaceMenu) this.menu).slots.get(0), context, furnaceRecipe.ingredient());
            Slot fuelSlot = ((AbstractFurnaceMenu) this.menu).slots.get(1);
            if (fuelSlot.getItem().isEmpty()) {
                ghostSlots.setInput(fuelSlot, context, furnaceRecipe.fuel());
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected Component getRecipeFilterName() {
        return this.recipeFilterName;
    }

    @Override // net.minecraft.client.gui.screens.recipebook.RecipeBookComponent
    protected void selectMatchingRecipes(final RecipeCollection collection, final StackedItemContents stackedContents) {
        collection.selectRecipes(stackedContents, display -> {
            return display instanceof FurnaceRecipeDisplay;
        });
    }
}
