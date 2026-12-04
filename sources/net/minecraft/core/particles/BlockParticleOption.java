package net.minecraft.core.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/core/particles/BlockParticleOption.class */
public class BlockParticleOption implements ParticleOptions {
    private static final Codec<BlockState> BLOCK_STATE_CODEC = Codec.withAlternative(BlockState.CODEC, BuiltInRegistries.BLOCK.byNameCodec(), (v0) -> {
        return v0.defaultBlockState();
    });
    private final ParticleType<BlockParticleOption> type;
    private final BlockState state;

    public static MapCodec<BlockParticleOption> codec(final ParticleType<BlockParticleOption> type) {
        return BLOCK_STATE_CODEC.xmap(state -> {
            return new BlockParticleOption(type, state);
        }, o -> {
            return o.state;
        }).fieldOf(Display.BlockDisplay.TAG_BLOCK_STATE);
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, BlockParticleOption> streamCodec(final ParticleType<BlockParticleOption> type) {
        return Block.BLOCK_STATE_REGISTRY_STREAM_CODEC.map(state -> {
            return new BlockParticleOption(type, state);
        }, o -> {
            return o.state;
        });
    }

    public BlockParticleOption(final ParticleType<BlockParticleOption> type, final BlockState state) {
        this.type = type;
        this.state = state;
    }

    @Override // net.minecraft.core.particles.ParticleOptions
    public ParticleType<BlockParticleOption> getType() {
        return this.type;
    }

    public BlockState getState() {
        return this.state;
    }
}
