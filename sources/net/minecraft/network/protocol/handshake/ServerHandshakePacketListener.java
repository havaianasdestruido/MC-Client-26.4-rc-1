package net.minecraft.network.protocol.handshake;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.ServerboundPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/handshake/ServerHandshakePacketListener.class */
public interface ServerHandshakePacketListener extends ServerboundPacketListener {
    void handleIntention(ClientIntentionPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.HANDSHAKING;
    }
}
