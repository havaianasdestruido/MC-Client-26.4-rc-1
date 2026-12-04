package net.minecraft.server;

import net.minecraft.server.dedicated.DedicatedServerProperties;

/* loaded from: client (1).jar:net/minecraft/server/ServerInterface.class */
public interface ServerInterface extends ServerInfo {
    DedicatedServerProperties getProperties();

    String getServerIp();

    int getServerPort();

    String getServerName();

    String[] getPlayerNames();

    String getLevelIdName();

    String getPluginNames();

    String runCommand(String command);
}
