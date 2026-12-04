package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/item/HangingSignItem.class */
public class HangingSignItem extends StandingAndWallBlockItem {
    public HangingSignItem(final Block hangingSign, final Block wallHangingSign, final Item.Properties properties) {
        super(hangingSign, wallHangingSign, Direction.UP, properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.StandingAndWallBlockItem
    public boolean canPlace(final LevelReader level, final BlockState possibleState, final BlockPos pos) {
        Block block = possibleState.getBlock();
        if (block instanceof WallHangingSignBlock) {
            WallHangingSignBlock hangingSign = (WallHangingSignBlock) block;
            if (!hangingSign.canPlace(possibleState, level, pos)) {
                return false;
            }
        }
        return super.canPlace(level, possibleState, pos);
    }
}
