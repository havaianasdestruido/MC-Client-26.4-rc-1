package net.minecraft.client.multiplayer;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ServerStatusPinger.class */
public class ServerStatusPinger {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component CANT_CONNECT_MESSAGE = Component.translatable("multiplayer.status.cannot_connect").withColor(CommonColors.RED);
    private static final ResolutionContext DESCRIPTION_SANITIZE_CONTEXT = ResolutionContext.builder().withObjectInfoValidator(description -> {
        return !(description instanceof PlayerSprite);
    }).setDepthLimit(16).setDepthLimitBehavior(ResolutionContext.LimitBehavior.DISCARD_REMAINING).build();
    private final List<Connection> connections = Collections.synchronizedList(new ArrayList());

    public void pingServer(final ServerData data, final Runnable onPersistentDataChange, final Runnable onPongResponse, final EventLoopGroupHolder eventLoopGroupHolder) throws UnknownHostException {
        final ServerAddress rawAddress = ServerAddress.parseString(data.ip);
        Optional<U> map = ServerNameResolver.DEFAULT.resolveAddress(rawAddress).map((v0) -> {
            return v0.asInetSocketAddress();
        });
        if (map.isEmpty()) {
            onPingFailed(ConnectScreen.UNKNOWN_HOST_MESSAGE, data);
            return;
        }
        final InetSocketAddress address = (InetSocketAddress) map.get();
        final Connection connection = Connection.connectToServer(address, eventLoopGroupHolder, null);
        this.connections.add(connection);
        data.motd = Component.translatable("multiplayer.status.pinging");
        data.playerList = Collections.emptyList();
        ClientStatusPacketListener listener = new ClientStatusPacketListener(this) { // from class: net.minecraft.client.multiplayer.ServerStatusPinger.1
            private boolean success;
            private boolean receivedPing;
            private long pingStart;
            final /* synthetic */ ServerStatusPinger this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.network.protocol.status.ClientStatusPacketListener
            public void handleStatusResponse(final ClientboundStatusResponsePacket packet) {
                if (this.receivedPing) {
                    connection.disconnect(Component.translatable("multiplayer.status.unrequested"));
                    return;
                }
                this.receivedPing = true;
                ServerStatus status = packet.status();
                data.motd = sanitizeDescription(status.description());
                Optional<ServerStatus.Version> version = status.version();
                ServerData serverData = data;
                Consumer consumer = version2 -> {
                    serverData.version = Component.literal(version2.name());
                    serverData.protocol = version2.protocol();
                };
                ServerData serverData2 = data;
                version.ifPresentOrElse(consumer, () -> {
                    serverData2.version = Component.translatable("multiplayer.status.old");
                    serverData2.protocol = 0;
                });
                Optional<ServerStatus.Players> players = status.players();
                ServerData serverData3 = data;
                Consumer consumer2 = players2 -> {
                    Component literal;
                    serverData3.status = ServerStatusPinger.formatPlayerCount(players2.online(), players2.max());
                    serverData3.players = players2;
                    if (!players2.sample().isEmpty()) {
                        List<Component> playerNames = new ArrayList<>(players2.sample().size());
                        for (NameAndId profile : players2.sample()) {
                            if (profile.equals(MinecraftServer.ANONYMOUS_PLAYER_PROFILE)) {
                                literal = Component.translatable("multiplayer.status.anonymous_player");
                            } else {
                                literal = Component.literal(profile.name());
                            }
                            Component playerName = literal;
                            playerNames.add(playerName);
                        }
                        if (players2.sample().size() < players2.online()) {
                            playerNames.add(Component.translatable("multiplayer.status.and_more", Integer.valueOf(players2.online() - players2.sample().size())));
                        }
                        serverData3.playerList = playerNames;
                        return;
                    }
                    serverData3.playerList = List.of();
                };
                ServerData serverData4 = data;
                players.ifPresentOrElse(consumer2, () -> {
                    serverData4.status = Component.translatable("multiplayer.status.unknown").withStyle(ChatFormatting.DARK_GRAY);
                });
                Optional<ServerStatus.Favicon> favicon = status.favicon();
                ServerData serverData5 = data;
                Runnable runnable = onPersistentDataChange;
                favicon.ifPresent(newIcon -> {
                    if (!Arrays.equals(newIcon.iconBytes(), serverData5.getIconBytes())) {
                        serverData5.setIconBytes(ServerData.validateIcon(newIcon.iconBytes()));
                        runnable.run();
                    }
                });
                this.pingStart = Util.getMillis();
                connection.send(new ServerboundPingRequestPacket(this.pingStart));
                this.success = true;
            }

            private static Component sanitizeDescription(final Component original) {
                try {
                    return ComponentUtils.resolve(ServerStatusPinger.DESCRIPTION_SANITIZE_CONTEXT, original);
                } catch (CommandSyntaxException e) {
                    ServerStatusPinger.LOGGER.warn("Failed to sanitize status {}", original, e);
                    return Component.empty();
                }
            }

            @Override // net.minecraft.network.protocol.ping.ClientPongPacketListener
            public void handlePongResponse(final ClientboundPongResponsePacket packet) {
                long then = this.pingStart;
                long now = Util.getMillis();
                data.ping = now - then;
                connection.disconnect(Component.translatable("multiplayer.status.finished"));
                onPongResponse.run();
            }

            @Override // net.minecraft.network.PacketListener
            public void onDisconnect(final DisconnectionDetails details) {
                if (!this.success) {
                    this.this$0.onPingFailed(details.reason(), data);
                    this.this$0.pingLegacyServer(address, rawAddress, data, eventLoopGroupHolder);
                }
            }

            @Override // net.minecraft.network.PacketListener
            public boolean isAcceptingMessages() {
                return connection.isConnected();
            }
        };
        try {
            connection.initiateServerboundStatusConnection(rawAddress.createConnectionDetails(address), listener);
            connection.send(ServerboundStatusRequestPacket.INSTANCE);
        } catch (Throwable t) {
            LOGGER.error("Failed to ping server {}", rawAddress, t);
        }
    }

    private void onPingFailed(final Component reason, final ServerData data) {
        LOGGER.error("Can't ping {}: {}", data.ip, reason.getString());
        data.motd = CANT_CONNECT_MESSAGE;
        data.status = CommonComponents.EMPTY;
    }

    private void pingLegacyServer(final InetSocketAddress resolvedAddress, final ServerAddress rawAddress, final ServerData data, final EventLoopGroupHolder eventLoopGroupHolder) {
        new Bootstrap().group(eventLoopGroupHolder.eventLoopGroup()).handler(new ChannelInitializer<Channel>(this) { // from class: net.minecraft.client.multiplayer.ServerStatusPinger.2
            {
                Objects.requireNonNull(this);
            }

            protected void initChannel(final Channel channel) {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                } catch (ChannelException e) {
                }
                ChannelPipeline pipeline = channel.pipeline();
                ServerAddress serverAddress = rawAddress;
                ServerData serverData = data;
                pipeline.addLast(new ChannelHandler[]{new LegacyServerPinger(serverAddress, protocolVersion, gameVersion, motd, players, maxPlayers -> {
                    serverData.setState(ServerData.State.INCOMPATIBLE);
                    serverData.version = Component.literal(gameVersion);
                    serverData.motd = Component.literal(motd);
                    serverData.status = ServerStatusPinger.formatPlayerCount(players, maxPlayers);
                    serverData.players = new ServerStatus.Players(maxPlayers, players, List.of());
                })});
            }
        }).channel(eventLoopGroupHolder.channelCls()).connect(resolvedAddress.getAddress(), resolvedAddress.getPort());
    }

    public static Component formatPlayerCount(final int curPlayers, final int maxPlayers) {
        Component current = Component.literal(Integer.toString(curPlayers)).withStyle(ChatFormatting.GRAY);
        Component max = Component.literal(Integer.toString(maxPlayers)).withStyle(ChatFormatting.GRAY);
        return Component.translatable("multiplayer.status.player_count", current, max).withStyle(ChatFormatting.DARK_GRAY);
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();
            while (iterator.hasNext()) {
                Connection connection = iterator.next();
                if (connection.isConnected()) {
                    connection.tick();
                } else {
                    iterator.remove();
                    connection.handleDisconnection();
                }
            }
        }
    }

    public void removeAll() {
        synchronized (this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();
            while (iterator.hasNext()) {
                Connection connection = iterator.next();
                if (connection.isConnected()) {
                    iterator.remove();
                    connection.disconnect(Component.translatable("multiplayer.status.cancelled"));
                }
            }
        }
    }
}
