package net.minecraft.network.protocol.login;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.cookie.ClientCookiePacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/login/ClientLoginPacketListener.class */
public interface ClientLoginPacketListener extends ClientCookiePacketListener {
    void handleKey(ClientboundKeyPacket packet);

    void handleLoginFinished(ClientboundLoginFinishedPacket packet);

    void handleDisconnect(ClientboundLoginDisconnectPacket packet);

    void handleCompression(ClientboundSetupCompressionPacket packet);

    void handleEnableOptions(ClientboundApplyOptionsPacket packet);

    void handleCustomQuery(ClientboundCustomQueryPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.LOGIN;
    }
}
