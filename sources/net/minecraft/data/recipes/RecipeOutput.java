package net.minecraft.data.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.worldgen.BootstrapContextAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/data/recipes/RecipeOutput.class */
public interface RecipeOutput extends BootstrapContextAccess {
    void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, AdvancementHolder advancement);

    Advancement.Builder advancement();
}
