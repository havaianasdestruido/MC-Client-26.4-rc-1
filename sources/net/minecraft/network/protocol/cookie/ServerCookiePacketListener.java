package net.minecraft.network.protocol.cookie;

import net.minecraft.network.ServerboundPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/cookie/ServerCookiePacketListener.class */
public interface ServerCookiePacketListener extends ServerboundPacketListener {
    void handleCookieResponse(ServerboundCookieResponsePacket packet);
}
