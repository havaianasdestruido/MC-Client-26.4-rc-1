package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.BlockBehaviour;

/* loaded from: client (1).jar:net/minecraft/world/level/block/MultifaceSpreadeableBlock.class */
public abstract class MultifaceSpreadeableBlock extends MultifaceBlock {
    public abstract MultifaceSpreader getSpreader();

    public MultifaceSpreadeableBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }
}
