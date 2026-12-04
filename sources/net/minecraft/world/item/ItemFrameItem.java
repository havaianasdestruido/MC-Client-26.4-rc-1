package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/* loaded from: client (1).jar:net/minecraft/world/item/ItemFrameItem.class */
public class ItemFrameItem extends HangingEntityItem {
    public ItemFrameItem(final EntityType<? extends HangingEntity> entityType, final Item.Properties properties) {
        super(entityType, properties);
    }

    @Override // net.minecraft.world.item.HangingEntityItem
    protected boolean mayPlace(final Player player, final Direction direction, final ItemStack itemStack, final BlockPos blockPos) {
        return player.level().isInsideBuildHeight(blockPos) && player.mayUseItemAt(blockPos, direction, itemStack);
    }
}
