package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;

/* loaded from: client (1).jar:net/minecraft/network/protocol/configuration/ClientConfigurationPacketListener.class */
public interface ClientConfigurationPacketListener extends ClientCommonPacketListener {
    void handleCodeOfConduct(ClientboundCodeOfConductPacket packet);

    void handleConfigurationFinished(ClientboundFinishConfigurationPacket packet);

    void handleRegistryData(ClientboundRegistryDataPacket packet);

    void handleEnabledFeatures(ClientboundUpdateEnabledFeaturesPacket packet);

    void handleSelectKnownPacks(ClientboundSelectKnownPacks packet);

    void handleResetChat(ClientboundResetChatPacket packet);

    @Override // net.minecraft.network.PacketListener
    default ConnectionProtocol protocol() {
        return ConnectionProtocol.CONFIGURATION;
    }
}
