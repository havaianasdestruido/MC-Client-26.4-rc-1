package net.minecraft.network.protocol.ping;

import net.minecraft.network.PacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/ping/ClientPongPacketListener.class */
public interface ClientPongPacketListener extends PacketListener {
    void handlePongResponse(ClientboundPongResponsePacket packet);
}
