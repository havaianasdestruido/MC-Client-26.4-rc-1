package net.minecraft.network.protocol.configuration;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/configuration/ClientboundResetChatPacket.class */
public class ClientboundResetChatPacket implements Packet<ClientConfigurationPacketListener> {
    public static final ClientboundResetChatPacket INSTANCE = new ClientboundResetChatPacket();
    public static final StreamCodec<ByteBuf, ClientboundResetChatPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private ClientboundResetChatPacket() {
    }

    @Override // net.minecraft.network.protocol.Packet
    public PacketType<? extends Packet<ClientConfigurationPacketListener>> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_RESET_CHAT;
    }

    @Override // net.minecraft.network.protocol.Packet
    public void handle(final ClientConfigurationPacketListener listener) {
        listener.handleResetChat(this);
    }
}
