package net.minecraft.network.protocol.login;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/login/ServerboundOptionsAppliedPacket.class */
public class ServerboundOptionsAppliedPacket implements Packet<ServerLoginPacketListener> {
    public static final ServerboundOptionsAppliedPacket INSTANCE = new ServerboundOptionsAppliedPacket();
    public static final StreamCodec<ByteBuf, ServerboundOptionsAppliedPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private ServerboundOptionsAppliedPacket() {
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ServerLoginPacketListener>> type() {
        return LoginPacketTypes.SERVERBOUND_OPTIONS_APPLIED;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ServerLoginPacketListener listener) {
        listener.handleOptionsEnabled(this);
    }
}
