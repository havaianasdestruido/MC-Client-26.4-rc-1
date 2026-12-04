package net.minecraft.client.multiplayer.resolver;

import com.google.common.net.HostAndPort;
import com.mojang.logging.LogUtils;
import java.net.IDN;
import java.net.InetSocketAddress;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.QueryProperties;
import net.minecraft.network.ServerConnectionDetails;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/resolver/ServerAddress.class */
public final class ServerAddress {
    public static final char USER_SEPARATOR = '@';
    private final HostAndPort hostAndPort;
    private final QueryProperties properties;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ServerAddress INVALID = new ServerAddress(HostAndPort.fromParts("server.invalid", (int) SharedConstants.DEFAULT_MINECRAFT_PORT), QueryProperties.EMPTY);

    public ServerAddress(final String host, final int port, final QueryProperties properties) {
        this(HostAndPort.fromParts(host, port), properties);
    }

    private ServerAddress(final HostAndPort hostAndPort, final QueryProperties properties) {
        this.hostAndPort = hostAndPort;
        this.properties = properties;
    }

    public String getHost() {
        try {
            return IDN.toASCII(this.hostAndPort.getHost());
        } catch (IllegalArgumentException e) {
            return LocalTime.ROOT_LOCALE;
        }
    }

    public int getPort() {
        return this.hostAndPort.getPort();
    }

    public ServerAddress withHostAndPort(final String host, final int port) {
        return new ServerAddress(host, port, this.properties);
    }

    public QueryProperties getProperties() {
        return this.properties;
    }

    public ServerConnectionDetails createConnectionDetails(final InetSocketAddress resolvedAddress) {
        return ServerConnectionDetails.remoteConnection(this.hostAndPort.getHost(), this.hostAndPort.getPort(), resolvedAddress, this.properties);
    }

    public static ServerAddress parseString(String input) {
        if (input == null) {
            return INVALID;
        }
        try {
            QueryProperties queryProperties = QueryProperties.EMPTY;
            int queryStart = input.lastIndexOf(63);
            if (queryStart >= 0) {
                queryProperties = QueryProperties.fromString(input.substring(queryStart + 1));
                input = input.substring(0, queryStart);
            }
            int userEnd = input.indexOf(64);
            if (userEnd >= 0) {
                queryProperties = queryProperties.with(ServerConnectionDetails.KEY_ID, input.substring(0, userEnd));
                input = input.substring(userEnd + 1);
            }
            HostAndPort result = HostAndPort.fromString(input).withDefaultPort((int) SharedConstants.DEFAULT_MINECRAFT_PORT);
            if (result.getHost().isEmpty()) {
                return INVALID;
            }
            return new ServerAddress(result, queryProperties.forceParse());
        } catch (Exception e) {
            LOGGER.info("Failed to parse URL {}", input, e);
            return INVALID;
        }
    }

    public static boolean isValidAddress(final String input) {
        ServerAddress result = parseString(input);
        return (result == INVALID || result.getHost().isEmpty()) ? false : true;
    }

    public static int parsePort(final String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Exception e) {
            return SharedConstants.DEFAULT_MINECRAFT_PORT;
        }
    }

    public String toString() {
        if (this.properties.isEmpty()) {
            return this.hostAndPort.toString();
        }
        return String.valueOf(this.hostAndPort) + "?" + String.valueOf(this.properties);
    }

    public boolean equals(final Object o) {
        if (o instanceof ServerAddress) {
            ServerAddress that = (ServerAddress) o;
            if (Objects.equals(this.hostAndPort, that.hostAndPort) && Objects.equals(this.properties, that.properties)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        int result = (31 * 1) + this.hostAndPort.hashCode();
        return (31 * result) + this.properties.hashCode();
    }
}
