package net.minecraft.client.multiplayer.resolver;

import java.net.InetSocketAddress;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/resolver/ResolvedServerAddress.class */
public interface ResolvedServerAddress {
    String getHostName();

    String getHostIp();

    int getPort();

    InetSocketAddress asInetSocketAddress();

    static ResolvedServerAddress from(final InetSocketAddress address) {
        return new ResolvedServerAddress() { // from class: net.minecraft.client.multiplayer.resolver.ResolvedServerAddress.1
            @Override // net.minecraft.client.multiplayer.resolver.ResolvedServerAddress
            public String getHostName() {
                return address.getAddress().getHostName();
            }

            @Override // net.minecraft.client.multiplayer.resolver.ResolvedServerAddress
            public String getHostIp() {
                return address.getAddress().getHostAddress();
            }

            @Override // net.minecraft.client.multiplayer.resolver.ResolvedServerAddress
            public int getPort() {
                return address.getPort();
            }

            @Override // net.minecraft.client.multiplayer.resolver.ResolvedServerAddress
            public InetSocketAddress asInetSocketAddress() {
                return address;
            }
        };
    }
}
