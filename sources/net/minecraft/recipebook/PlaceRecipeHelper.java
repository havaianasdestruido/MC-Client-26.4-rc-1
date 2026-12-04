package net.minecraft.recipebook;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;

/* loaded from: client (1).jar:net/minecraft/recipebook/PlaceRecipeHelper.class */
public interface PlaceRecipeHelper {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/recipebook/PlaceRecipeHelper$Output.class */
    public interface Output<T> {
        void addItemToSlot(T item, int gridIndex, int gridXPos, int gridYPos);
    }

    static <T> void placeRecipe(final int gridWidth, final int gridHeight, final Recipe<?> recipe, final Iterable<T> entries, final Output<T> output) {
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe) recipe;
            placeRecipe(gridWidth, gridHeight, shapedRecipe.getWidth(), shapedRecipe.getHeight(), entries, output);
            return;
        }
        placeRecipe(gridWidth, gridHeight, gridWidth, gridHeight, entries, output);
    }

    /* JADX WARN: Code restructure failed: missing block: B:44:0x00e6, code lost:
        r14 = r14 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    static <T> void placeRecipe(final int r6, final int r7, final int r8, final int r9, final java.lang.Iterable<T> r10, final net.minecraft.recipebook.PlaceRecipeHelper.Output<T> r11) {
        /*
            Method dump skipped, instructions count: 237
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.recipebook.PlaceRecipeHelper.placeRecipe(int, int, int, int, java.lang.Iterable, net.minecraft.recipebook.PlaceRecipeHelper$Output):void");
    }
}
