package net.minecraft.network.protocol.status;

import net.minecraft.network.ClientboundPacketListener;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.ping.ClientPongPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/status/ClientStatusPacketListener.class */
public interface ClientStatusPacketListener extends ClientboundPacketListener, ClientPongPacketListener {
    void handleStatusResponse(ClientboundStatusResponsePacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.STATUS;
    }
}
