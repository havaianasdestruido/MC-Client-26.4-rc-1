package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/ClientboundAddTransientBlockPacket.class */
public class ClientboundAddTransientBlockPacket implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAddTransientBlockPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundAddTransientBlockPacket::new);
    private final BlockPos pos;
    private final BlockState blockState;

    public ClientboundAddTransientBlockPacket(final BlockPos pos, final BlockState blockState) {
        this.pos = pos;
        this.blockState = blockState;
    }

    public ClientboundAddTransientBlockPacket(final RegistryFriendlyByteBuf input) {
        this.pos = input.readBlockPos();
        this.blockState = Block.BLOCK_STATE_REGISTRY_STREAM_CODEC.decode(input);
    }

    private void write(final RegistryFriendlyByteBuf output) {
        output.writeBlockPos(this.pos);
        Block.BLOCK_STATE_REGISTRY_STREAM_CODEC.encode(output, this.blockState);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientGamePacketListener>> type() {
        return GamePacketTypes.CLIENTBOUND_ADD_TRANSIENT_BLOCK;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientGamePacketListener listener) {
        listener.handleAddTransientBlockPacket(this);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    public BlockPos getPos() {
        return this.pos;
    }
}
