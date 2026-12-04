package net.minecraft.world.entity.player;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/world/entity/player/StackedItemContents.class */
public class StackedItemContents {
    private final StackedContents<Holder<Item>> raw = new StackedContents<>();

    public void accountSimpleStack(final ItemStack itemStack) {
        if (Inventory.isUsableForCrafting(itemStack)) {
            accountStack(itemStack);
        }
    }

    public void accountStack(final ItemStack itemStack) {
        accountStack(itemStack, itemStack.getMaxStackSize());
    }

    public void accountStack(final ItemStack itemStack, final int maxCount) {
        if (!itemStack.isEmpty()) {
            int count = Math.min(maxCount, itemStack.getCount());
            this.raw.account(itemStack.typeHolder(), count);
        }
    }

    public boolean canCraft(final Recipe<?> recipe, final StackedContents.Output<Holder<Item>> output) {
        return canCraft(recipe, 1, output);
    }

    public boolean canCraft(final Recipe<?> recipe, final int amount, final StackedContents.Output<Holder<Item>> output) {
        PlacementInfo placementInfo = recipe.placementInfo();
        if (placementInfo.isImpossibleToPlace()) {
            return false;
        }
        return canCraft(placementInfo.ingredients(), amount, output);
    }

    public boolean canCraft(final List<? extends StackedContents.IngredientInfo<Holder<Item>>> contents, final StackedContents.Output<Holder<Item>> output) {
        return canCraft(contents, 1, output);
    }

    private boolean canCraft(final List<? extends StackedContents.IngredientInfo<Holder<Item>>> contents, final int amount, final StackedContents.Output<Holder<Item>> output) {
        return this.raw.tryPick(contents, amount, output);
    }

    public int getBiggestCraftableStack(final Recipe<?> recipe, final StackedContents.Output<Holder<Item>> output) {
        return getBiggestCraftableStack(recipe, Integer.MAX_VALUE, output);
    }

    public int getBiggestCraftableStack(final Recipe<?> recipe, final int maxSize, final StackedContents.Output<Holder<Item>> output) {
        return this.raw.tryPickAll(recipe.placementInfo().ingredients(), maxSize, output);
    }

    public void clear() {
        this.raw.clear();
    }
}
