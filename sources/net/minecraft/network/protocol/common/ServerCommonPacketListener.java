package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketProcessor;
import net.minecraft.network.protocol.cookie.ServerCookiePacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/common/ServerCommonPacketListener.class */
public interface ServerCommonPacketListener extends ServerCookiePacketListener, PacketProcessor.Handler {
    void handleKeepAlive(ServerboundKeepAlivePacket packet);

    void handlePong(ServerboundPongPacket serverboundPongPacket);

    void handleCustomPayload(ServerboundCustomPayloadPacket packet);

    void handleResourcePackResponse(ServerboundResourcePackPacket packet);

    void handleClientInformation(ServerboundClientInformationPacket packet);

    void handleCustomClickAction(ServerboundCustomClickActionPacket packet);
}
