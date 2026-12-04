package net.minecraft.server.network;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerPlayerConnection.class */
public interface ServerPlayerConnection {
    ServerPlayer getPlayer();

    void send(final Packet<?> packet);
}
