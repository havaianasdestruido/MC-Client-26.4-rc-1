package net.minecraft.world.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/* loaded from: client (1).jar:net/minecraft/world/item/ShieldItem.class */
public class ShieldItem extends Item {
    public ShieldItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public Component getName(final ItemStack itemStack) {
        DyeColor baseColor = (DyeColor) itemStack.get(DataComponents.BASE_COLOR);
        if (baseColor != null) {
            return Component.translatable(this.descriptionId + "." + baseColor.getName());
        }
        return super.getName(itemStack);
    }
}
