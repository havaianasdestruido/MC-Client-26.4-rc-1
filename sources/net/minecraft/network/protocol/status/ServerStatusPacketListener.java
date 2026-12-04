package net.minecraft.network.protocol.status;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.protocol.ping.ServerPingPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/status/ServerStatusPacketListener.class */
public interface ServerStatusPacketListener extends ServerboundPacketListener, ServerPingPacketListener {
    void handleStatusRequest(ServerboundStatusRequestPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.STATUS;
    }
}
