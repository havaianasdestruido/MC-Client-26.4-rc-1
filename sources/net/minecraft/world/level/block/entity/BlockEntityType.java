package net.minecraft.world.level.block.entity;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BlockEntityType.class */
public class BlockEntityType<T extends BlockEntity> {
    private final BlockEntitySupplier<? extends T> factory;
    private final Set<Block> validBlocks;
    private final Holder.Reference<BlockEntityType<?>> builtInRegistryHolder = BuiltInRegistries.BLOCK_ENTITY_TYPE.createIntrusiveHolder(this);

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier.class */
    public interface BlockEntitySupplier<T extends BlockEntity> {
        T create(BlockPos worldPosition, BlockState blockState);
    }

    public BlockEntityType(final BlockEntitySupplier<? extends T> factory, final Set<Block> validBlocks) {
        this.factory = factory;
        this.validBlocks = validBlocks;
    }

    public T create(final BlockPos worldPosition, final BlockState blockState) {
        return this.factory.create(worldPosition, blockState);
    }

    public boolean isValid(final BlockState state) {
        return this.validBlocks.contains(state.getBlock());
    }

    @Deprecated
    public Holder.Reference<BlockEntityType<?>> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    public T getBlockEntity(final BlockGetter level, final BlockPos pos) {
        T t = (T) level.getBlockEntity(pos);
        if (t == null || t.getType() != this) {
            return null;
        }
        return t;
    }

    public boolean onlyOpCanSetNbt() {
        return BlockEntityTypes.OP_ONLY_CUSTOM_DATA.contains(this);
    }
}
