package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/configuration/ServerConfigurationPacketListener.class */
public interface ServerConfigurationPacketListener extends ServerCommonPacketListener {
    void handleConfigurationFinished(ServerboundFinishConfigurationPacket packet);

    void handleSelectKnownPacks(ServerboundSelectKnownPacks packet);

    void handleAcceptCodeOfConduct(ServerboundAcceptCodeOfConductPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.CONFIGURATION;
    }
}
