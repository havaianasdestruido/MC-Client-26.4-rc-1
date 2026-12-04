package net.minecraft.client.server;

import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/server/LanServer.class */
public class LanServer {
    private final String motd;
    private final String address;
    private long pingTime = Util.getMillis();

    public LanServer(final String motd, final String address) {
        this.motd = motd;
        this.address = address;
    }

    public String getMotd() {
        return this.motd;
    }

    public String getAddress() {
        return this.address;
    }

    public void updatePingTime() {
        this.pingTime = Util.getMillis();
    }
}
