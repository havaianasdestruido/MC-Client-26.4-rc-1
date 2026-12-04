package net.minecraft.world.item.crafting.display;

import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/display/RecipeDisplays.class */
public class RecipeDisplays {
    public static void bootstrap(final WritableRegistry<RecipeDisplay.Type<?>> registry) {
        Registry.register((WritableRegistry<? super RecipeDisplay.Type<ShapelessCraftingRecipeDisplay>>) registry, "crafting_shapeless", ShapelessCraftingRecipeDisplay.TYPE);
        Registry.register((WritableRegistry<? super RecipeDisplay.Type<ShapedCraftingRecipeDisplay>>) registry, "crafting_shaped", ShapedCraftingRecipeDisplay.TYPE);
        Registry.register((WritableRegistry<? super RecipeDisplay.Type<FurnaceRecipeDisplay>>) registry, "furnace", FurnaceRecipeDisplay.TYPE);
        Registry.register((WritableRegistry<? super RecipeDisplay.Type<StonecutterRecipeDisplay>>) registry, "stonecutter", StonecutterRecipeDisplay.TYPE);
        Registry.register((WritableRegistry<? super RecipeDisplay.Type<SmithingRecipeDisplay>>) registry, "smithing", SmithingRecipeDisplay.TYPE);
    }
}
