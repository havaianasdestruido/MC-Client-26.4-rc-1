package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/common/ClientboundPingPacket.class */
public class ClientboundPingPacket implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPingPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ClientboundPingPacket::new);
    private final int id;

    public ClientboundPingPacket(final int id) {
        this.id = id;
    }

    private ClientboundPingPacket(final FriendlyByteBuf input) {
        this.id = input.readInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.m1848writeInt(this.id);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientCommonPacketListener>> type() {
        return CommonPacketTypes.CLIENTBOUND_PING;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientCommonPacketListener listener) {
        listener.handlePing(this);
    }

    public int getId() {
        return this.id;
    }
}
