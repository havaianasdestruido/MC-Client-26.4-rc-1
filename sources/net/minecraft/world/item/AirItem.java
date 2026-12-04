package net.minecraft.world.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/* loaded from: client (1).jar:net/minecraft/world/item/AirItem.class */
public class AirItem extends Item {
    public AirItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public Component getName(final ItemStack itemStack) {
        return (Component) itemStack.typeHolder().components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
    }
}
