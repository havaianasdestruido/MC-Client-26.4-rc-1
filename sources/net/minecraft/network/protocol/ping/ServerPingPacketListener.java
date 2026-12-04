package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/ping/ServerPingPacketListener.class */
public interface ServerPingPacketListener extends PacketListener {
    void handlePingRequest(ServerboundPingRequestPacket packet);
}
