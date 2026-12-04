package net.minecraft.world.item.crafting;

import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/CustomRecipe.class */
public abstract class CustomRecipe implements CraftingRecipe {
    @Override // net.minecraft.world.item.crafting.CraftingRecipe, net.minecraft.world.item.crafting.Recipe
    public abstract RecipeSerializer<? extends Recipe<CraftingInput>> getSerializer();

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean isSpecial() {
        return true;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public boolean showNotification() {
        return false;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public String group() {
        return LocalTime.ROOT_LOCALE;
    }

    @Override // net.minecraft.world.item.crafting.CraftingRecipe
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override // net.minecraft.world.item.crafting.Recipe
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }
}
