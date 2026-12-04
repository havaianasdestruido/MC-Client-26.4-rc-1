package net.minecraft.world.level.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WoolCarpetBlock.class */
public class WoolCarpetBlock extends CarpetBlock {
    private final DyeColor color;

    /* JADX INFO: Access modifiers changed from: protected */
    public WoolCarpetBlock(final DyeColor color, final BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }
}
