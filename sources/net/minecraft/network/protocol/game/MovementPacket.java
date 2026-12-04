package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

/* loaded from: client (1).jar:net/minecraft/network/protocol/game/MovementPacket.class */
public interface MovementPacket<T extends PacketListener> extends Packet<T> {
    @Override // net.minecraft.network.protocol.Packet
    PacketType<? extends MovementPacket<T>> type();

    boolean hasPosition();

    boolean hasRotation();
}
