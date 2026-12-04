package net.minecraft.client.gui.screens.recipebook;

import net.minecraft.world.item.crafting.display.RecipeDisplay;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/recipebook/RecipeUpdateListener.class */
public interface RecipeUpdateListener {
    void recipesUpdated();

    void fillGhostRecipe(RecipeDisplay display);
}
