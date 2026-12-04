package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider.class */
public interface BlockStateProvider {
    public static final Codec<BlockStateProvider> TYPED_CODEC = BuiltInRegistries.BLOCK_STATE_PROVIDER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<Either<BlockState, BlockStateProvider>> STATE_OR_PROVIDER_CODEC = Codec.xor(BlockState.FULL_CODEC, TYPED_CODEC);
    public static final Codec<BlockStateProvider> DIRECT_CODEC = STATE_OR_PROVIDER_CODEC.xmap(e -> {
        return (BlockStateProvider) e.map(SimpleStateProvider::new, s -> {
            return s;
        });
    }, provider -> {
        if (provider instanceof SimpleStateProvider) {
            SimpleStateProvider $b$0 = (SimpleStateProvider) provider;
            try {
                BlockState patt1$temp = $b$0.state();
                return Either.left(patt1$temp);
            } catch (Throwable th) {
                throw new MatchException(th.toString(), th);
            }
        }
        return Either.right(provider);
    });
    public static final Codec<Holder<BlockStateProvider>> CODEC = RegistryCodecs.holder(Registries.BLOCK_STATE_PROVIDER, DIRECT_CODEC);

    MapCodec<? extends BlockStateProvider> codec();

    BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos);

    static SimpleStateProvider of(final BlockState state) {
        return new SimpleStateProvider(state);
    }

    static SimpleStateProvider of(final Block block) {
        return new SimpleStateProvider(block.defaultBlockState());
    }

    static Holder<BlockStateProvider> holderOf(final BlockState state) {
        return Holder.direct(of(state));
    }

    static Holder<BlockStateProvider> holderOf(final Block block) {
        return Holder.direct(of(block));
    }

    default BlockState getOptionalState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        return getState(level, random, pos);
    }
}
