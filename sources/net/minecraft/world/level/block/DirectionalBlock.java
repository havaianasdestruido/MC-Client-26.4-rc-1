package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DirectionalBlock.class */
public abstract class DirectionalBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    /* JADX INFO: Access modifiers changed from: protected */
    public DirectionalBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }
}
