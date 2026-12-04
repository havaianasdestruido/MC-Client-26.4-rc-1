package net.minecraft.network.protocol.ping;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/ping/ServerboundPingRequestPacket.class */
public class ServerboundPingRequestPacket implements Packet<ServerPingPacketListener> {
    public static final StreamCodec<ByteBuf, ServerboundPingRequestPacket> STREAM_CODEC = Packet.codec((v0, v1) -> {
        v0.write(v1);
    }, ServerboundPingRequestPacket::new);
    private final long time;

    public ServerboundPingRequestPacket(final long time) {
        this.time = time;
    }

    private ServerboundPingRequestPacket(final ByteBuf input) {
        this.time = input.readLong();
    }

    private void write(final ByteBuf output) {
        output.writeLong(this.time);
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerPingPacketListener>> type() {
        return PingPacketTypes.SERVERBOUND_PING_REQUEST;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerPingPacketListener listener) {
        listener.handlePingRequest(this);
    }

    public long getTime() {
        return this.time;
    }
}
