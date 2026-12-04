package net.minecraft.client.server;

import java.net.SocketAddress;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.PlayerDataStorage;

/* loaded from: client (1).jar:net/minecraft/client/server/IntegratedPlayerList.class */
public class IntegratedPlayerList extends PlayerList {
    public IntegratedPlayerList(final IntegratedServer server, final LayeredRegistryAccess<RegistryLayer> registryHolder, final PlayerDataStorage playerDataStorage) {
        super(server, registryHolder, playerDataStorage, server.notificationManager());
        setViewDistance(10);
    }

    @Override // net.minecraft.server.players.PlayerList
    public Component canPlayerLogin(final SocketAddress address, final NameAndId nameAndId) {
        if (getServer().isSingleplayerOwner(nameAndId) && getPlayerByName(nameAndId.name()) != null) {
            return Component.translatable("multiplayer.disconnect.name_taken");
        }
        return super.canPlayerLogin(address, nameAndId);
    }

    @Override // net.minecraft.server.players.PlayerList
    public IntegratedServer getServer() {
        return (IntegratedServer) super.getServer();
    }
}
