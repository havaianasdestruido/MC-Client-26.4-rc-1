package net.minecraft.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/item/GameMasterBlockItem.class */
public class GameMasterBlockItem extends BlockItem {
    public GameMasterBlockItem(final Block block, final Item.Properties properties) {
        super(block, properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.BlockItem
    public BlockState getPlacementState(final BlockPlaceContext context) {
        Player player = context.getPlayer();
        if (player == null || player.canUseGameMasterBlocks()) {
            return super.getPlacementState(context);
        }
        return null;
    }
}
