package net.minecraft.server.jsonrpc;

import com.google.common.collect.Sets;
import com.google.common.net.HostAndPort;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketFrameAggregator;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.ssl.SslContext;
import java.net.InetSocketAddress;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.security.AuthenticationHandler;
import net.minecraft.server.jsonrpc.websocket.JsonToWebSocketEncoder;
import net.minecraft.server.jsonrpc.websocket.WebSocketToJsonCodec;
import net.minecraft.server.notifications.NotificationManager;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/ManagementServer.class */
public class ManagementServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final long HANDSHAKE_TIMEOUT_MILLIS = TimeUnit.SECONDS.toMillis(10);
    private final HostAndPort hostAndPort;
    private final AuthenticationHandler authenticationHandler;
    private Channel serverChannel;
    private final EventLoopGroup eventLoopGroup;
    private ScheduledFuture<?> heartbeat;
    private final Set<Connection> connections;

    public ManagementServer(final HostAndPort hostAndPort, final AuthenticationHandler authenticationHandler) {
        this.connections = Sets.newIdentityHashSet();
        this.hostAndPort = hostAndPort;
        this.authenticationHandler = authenticationHandler;
        this.eventLoopGroup = new MultiThreadIoEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Management server IO #%d").setDaemon(true).build(), NioIoHandler.newFactory());
    }

    public ManagementServer(final HostAndPort hostAndPort, final AuthenticationHandler authenticationHandler, final EventLoopGroup eventLoopGroup) {
        this.connections = Sets.newIdentityHashSet();
        this.hostAndPort = hostAndPort;
        this.authenticationHandler = authenticationHandler;
        this.eventLoopGroup = eventLoopGroup;
    }

    public boolean scheduleHeartbeat(final NotificationManager notificationManager, final long period) {
        if (this.heartbeat != null && !this.heartbeat.cancel(true)) {
            LOGGER.warn("The existing heartbeat was not canceled and the new heartbeat of {} seconds has not been applied.", Long.valueOf(period));
            return false;
        } else if (period > 0) {
            EventLoopGroup eventLoopGroup = this.eventLoopGroup;
            Objects.requireNonNull(notificationManager);
            this.heartbeat = eventLoopGroup.scheduleAtFixedRate(this::statusHeartbeat, period, period, TimeUnit.SECONDS);
            return true;
        } else {
            return true;
        }
    }

    public void onConnected(final Connection connection) {
        synchronized (this.connections) {
            this.connections.add(connection);
        }
    }

    public void onDisconnected(final Connection connection) {
        synchronized (this.connections) {
            this.connections.remove(connection);
        }
    }

    public void startWithoutTls(final MinecraftApi minecraftApi) {
        start(minecraftApi, null);
    }

    public void startWithTls(final MinecraftApi minecraftApi, final SslContext sslContext) {
        start(minecraftApi, sslContext);
    }

    private void start(final MinecraftApi minecraftApi, final SslContext sslContext) {
        final JsonRpcLogger jsonrpcLogger = new JsonRpcLogger();
        ChannelFuture channel = new ServerBootstrap().handler(new LoggingHandler(LogLevel.DEBUG)).channel(NioServerSocketChannel.class).childHandler(new ChannelInitializer<Channel>(this) { // from class: net.minecraft.server.jsonrpc.ManagementServer.1
            final /* synthetic */ ManagementServer this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            protected void initChannel(final Channel channel2) {
                try {
                    channel2.config().setOption(ChannelOption.TCP_NODELAY, true);
                } catch (ChannelException e) {
                }
                ChannelPipeline pipeline = channel2.pipeline();
                if (sslContext != null) {
                    pipeline.addLast(new ChannelHandler[]{sslContext.newHandler(channel2.alloc())});
                }
                pipeline.addLast(new ChannelHandler[]{new HttpServerCodec()}).addLast(new ChannelHandler[]{this.this$0.authenticationHandler}).addLast(new ChannelHandler[]{new HttpObjectAggregator(65536)}).addLast(new ChannelHandler[]{new WebSocketServerProtocolHandler("/")}).addLast(new ChannelHandler[]{new HandshakeTimeoutHandler(ManagementServer.HANDSHAKE_TIMEOUT_MILLIS)}).addLast(new ChannelHandler[]{new WebSocketFrameAggregator(65536)}).addLast(new ChannelHandler[]{new WebSocketToJsonCodec()}).addLast(new ChannelHandler[]{new JsonToWebSocketEncoder()}).addLast(new ChannelHandler[]{new Connection(channel2, this.this$0, minecraftApi, jsonrpcLogger)});
            }
        }).group(this.eventLoopGroup).localAddress(this.hostAndPort.getHost(), this.hostAndPort.getPort()).bind();
        this.serverChannel = channel.channel();
        channel.syncUninterruptibly();
        LOGGER.info("Json-RPC Management connection listening on {}:{}", this.hostAndPort.getHost(), Integer.valueOf(getPort()));
    }

    public void stop(final boolean closeNioEventLoopGroup) throws InterruptedException {
        if (this.serverChannel != null) {
            this.serverChannel.close().sync();
            this.serverChannel = null;
        }
        this.connections.clear();
        if (closeNioEventLoopGroup) {
            this.eventLoopGroup.shutdownGracefully().sync();
        }
    }

    public void tick() {
        forEachConnection((v0) -> {
            v0.tick();
        });
    }

    public int getPort() {
        return this.serverChannel != null ? ((InetSocketAddress) this.serverChannel.localAddress()).getPort() : this.hostAndPort.getPort();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void forEachConnection(final Consumer<Connection> action) {
        synchronized (this.connections) {
            this.connections.forEach(action);
        }
    }
}
