package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TintedGlassBlock.class */
public class TintedGlassBlock extends TransparentBlock {
    public TintedGlassBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.TransparentBlock, net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getLightDampening(final BlockState state) {
        return 15;
    }
}
