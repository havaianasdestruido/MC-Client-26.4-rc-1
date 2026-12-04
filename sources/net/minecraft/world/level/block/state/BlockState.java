package net.minecraft.world.level.block.state;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.Property;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockState.class */
public class BlockState extends BlockBehaviour.BlockStateBase {
    public static final Codec<BlockState> FULL_CODEC = codec(BuiltInRegistries.BLOCK.byNameCodec(), (v0) -> {
        return v0.defaultBlockState();
    }, (v0) -> {
        return v0.getStateDefinition();
    }).stable();
    private static final Codec<Either<Block, BlockState>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(BuiltInRegistries.BLOCK.byNameCodec(), FULL_CODEC);
    public static final Codec<BlockState> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(either -> {
        return (BlockState) either.map((v0) -> {
            return v0.defaultBlockState();
        }, f -> {
            return f;
        });
    }, state -> {
        return state == state.getBlock().defaultBlockState() ? Either.left(state.getBlock()) : Either.right(state);
    });

    public BlockState(final Block owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
        super(owner, propertyKeys, propertyValues);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase
    protected BlockState asState() {
        return this;
    }
}
