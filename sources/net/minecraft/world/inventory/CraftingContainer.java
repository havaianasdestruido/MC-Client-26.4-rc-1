package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

/* loaded from: client (1).jar:net/minecraft/world/inventory/CraftingContainer.class */
public interface CraftingContainer extends Container, StackedContentsCompatible {
    int getWidth();

    int getHeight();

    /* renamed from: getItems */
    List<ItemStack> mo4007getItems();

    default CraftingInput asCraftInput() {
        return asPositionedCraftInput().input();
    }

    default CraftingInput.Positioned asPositionedCraftInput() {
        return CraftingInput.ofPositioned(getWidth(), getHeight(), mo4007getItems());
    }
}
