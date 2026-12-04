package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TheEndPortalBlockEntity.class */
public class TheEndPortalBlockEntity extends BlockEntity {
    /* JADX INFO: Access modifiers changed from: protected */
    public TheEndPortalBlockEntity(final BlockEntityType<?> type, final BlockPos worldPosition, final BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    public TheEndPortalBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        this(BlockEntityTypes.END_PORTAL, worldPosition, blockState);
    }

    public boolean shouldRenderFace(final Direction direction) {
        return direction.getAxis() == Direction.Axis.Y;
    }
}
