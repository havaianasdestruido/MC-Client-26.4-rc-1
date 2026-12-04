package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/login/ServerLoginPacketListener.class */
public interface ServerLoginPacketListener extends ServerCookiePacketListener {
    void handleHello(ServerboundHelloPacket packet);

    void handleKey(ServerboundKeyPacket packet);

    void handleCustomQueryPacket(ServerboundCustomQueryAnswerPacket packet);

    void handleOptionsEnabled(ServerboundOptionsAppliedPacket packet);

    void handleLoginAcknowledgement(ServerboundLoginAcknowledgedPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.LOGIN;
    }
}
