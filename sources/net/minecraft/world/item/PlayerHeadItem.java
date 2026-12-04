package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/world/item/PlayerHeadItem.class */
public class PlayerHeadItem extends StandingAndWallBlockItem {
    public PlayerHeadItem(final Block block, final Block wallBlock, final Item.Properties properties) {
        super(block, wallBlock, Direction.DOWN, properties);
    }

    @Override // net.minecraft.world.item.Item
    public Component getName(final ItemStack itemStack) {
        ResolvableProfile profile = (ResolvableProfile) itemStack.get(DataComponents.PROFILE);
        if (profile != null && profile.name().isPresent()) {
            return Component.translatable(this.descriptionId + ".named", profile.name().get());
        }
        return super.getName(itemStack);
    }
}
