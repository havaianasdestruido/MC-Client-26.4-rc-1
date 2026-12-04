package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.SelectableRecipe;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeAccess.class */
public interface RecipeAccess {
    RecipePropertySet propertySet(ResourceKey<RecipePropertySet> id);

    SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes();
}
