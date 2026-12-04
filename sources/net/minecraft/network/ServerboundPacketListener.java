package net.minecraft.network;

import net.minecraft.network.protocol.PacketFlow;

/* loaded from: client (1).jar:net/minecraft/network/ServerboundPacketListener.class */
public interface ServerboundPacketListener extends PacketListener {
    @Override // net.minecraft.network.PacketListener
    default PacketFlow flow() {
        return PacketFlow.SERVERBOUND;
    }
}
