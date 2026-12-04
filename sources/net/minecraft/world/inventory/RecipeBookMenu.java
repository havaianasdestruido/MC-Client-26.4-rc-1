package net.minecraft.world.inventory;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.RecipeHolder;

/* loaded from: client (1).jar:net/minecraft/world/inventory/RecipeBookMenu.class */
public abstract class RecipeBookMenu extends AbstractContainerMenu {

    /* loaded from: client (1).jar:net/minecraft/world/inventory/RecipeBookMenu$PostPlaceAction.class */
    public enum PostPlaceAction {
        NOTHING,
        PLACE_GHOST_RECIPE
    }

    public abstract PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory inventory);

    public abstract void fillCraftSlotsStackedContents(StackedItemContents stackedContents);

    public abstract RecipeBookType getRecipeBookType();

    public RecipeBookMenu(final MenuType<?> menuType, final int containerId) {
        super(menuType, containerId);
    }
}
