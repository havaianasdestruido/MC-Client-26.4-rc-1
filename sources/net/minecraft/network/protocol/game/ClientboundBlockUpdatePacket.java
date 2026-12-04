package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundBlockUpdatePacket.class */
public class ClientboundBlockUpdatePacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBlockUpdatePacket> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, (v0) -> {
        return v0.getPos();
    }, Block.BLOCK_STATE_REGISTRY_STREAM_CODEC, (v0) -> {
        return v0.getBlockState();
    }, ClientboundBlockUpdatePacket::new);
    private final BlockPos pos;
    private final BlockState blockState;

    public ClientboundBlockUpdatePacket(final BlockPos pos, final BlockState state) {
        this.pos = pos;
        this.blockState = state;
    }

    public ClientboundBlockUpdatePacket(final BlockGetter level, final BlockPos pos) {
        this(pos, level.getBlockState(pos));
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_BLOCK_UPDATE;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleBlockUpdate(this);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public BlockPos getPos() {
        return this.pos;
    }
}
