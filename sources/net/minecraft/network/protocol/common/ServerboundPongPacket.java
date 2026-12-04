package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/common/ServerboundPongPacket.class */
public class ServerboundPongPacket implements Packet<ServerCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundPongPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundPongPacket::new);
    private final int id;

    public ServerboundPongPacket(final int id) {
        this.id = id;
    }

    private ServerboundPongPacket(final FriendlyByteBuf input) {
        this.id = input.readInt();
    }

    private void write(final FriendlyByteBuf output) {
        output.m1848writeInt(this.id);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerCommonPacketListener>> type() {
        return CommonPacketTypes.SERVERBOUND_PONG;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerCommonPacketListener listener) {
        listener.handlePong(this);
    }

    public int getId() {
        return this.id;
    }
}
