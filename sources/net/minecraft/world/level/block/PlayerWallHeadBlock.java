package net.minecraft.world.level.block;

import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/* loaded from: client (1).jar:net/minecraft/world/level/block/PlayerWallHeadBlock.class */
public class PlayerWallHeadBlock extends WallSkullBlock {
    /* JADX INFO: Access modifiers changed from: protected */
    public PlayerWallHeadBlock(final BlockBehaviour.Properties properties) {
        super(SkullBlock.Types.PLAYER, properties);
    }
}
