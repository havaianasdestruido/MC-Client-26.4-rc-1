package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/HalfTransparentBlock.class */
public class HalfTransparentBlock extends Block {
    /* JADX INFO: Access modifiers changed from: protected */
    public HalfTransparentBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        if (neighborState.is((BlockState) this)) {
            return true;
        }
        return super.skipRendering(state, neighborState, direction);
    }
}
