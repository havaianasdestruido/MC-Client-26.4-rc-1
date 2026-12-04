package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelPromise;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.handler.flow.FlowControlHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import javax.crypto.Cipher;
import net.minecraft.SharedConstants;
import net.minecraft.network.UnconfiguredPipelineHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.handshake.ClientIntent;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.HandshakeProtocols;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.debugchart.LocalSampleLogger;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

/* loaded from: client (1).jar:net/minecraft/network/Connection.class */
public class Connection extends SimpleChannelInboundHandler<Packet<?>> {
    private static final float AVERAGE_PACKETS_SMOOTHING = 0.75f;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Marker ROOT_MARKER = MarkerFactory.getMarker("NETWORK");
    public static final Marker PACKET_MARKER = (Marker) Util.make(MarkerFactory.getMarker("NETWORK_PACKETS"), m -> {
        m.add(ROOT_MARKER);
    });
    public static final Marker PACKET_RECEIVED_MARKER = (Marker) Util.make(MarkerFactory.getMarker("PACKET_RECEIVED"), m -> {
        m.add(PACKET_MARKER);
    });
    public static final Marker PACKET_SENT_MARKER = (Marker) Util.make(MarkerFactory.getMarker("PACKET_SENT"), m -> {
        m.add(PACKET_MARKER);
    });
    private static final ProtocolInfo<ServerHandshakePacketListener> INITIAL_PROTOCOL = HandshakeProtocols.SERVERBOUND;
    public static final Component PACKET_HANDLER_ERROR_DISCONNECT_REASON = Component.translatable("disconnect.packetError");
    private final PacketFlow receiving;
    private volatile ClientboundDisconnectPacketType disconnectPacketType = ClientboundDisconnectPacketType.NONE;
    private final Queue<Consumer<Connection>> pendingActions = new ConcurrentLinkedQueue();
    private Channel channel;
    private SocketAddress address;
    private volatile PacketListener disconnectListener;
    private volatile PacketListener packetListener;
    private DisconnectionDetails disconnectionDetails;
    private boolean disconnectionHandled;
    private int receivedPackets;
    private int sentPackets;
    private float averageReceivedPackets;
    private float averageSentPackets;
    private int tickCount;
    private boolean handlingFault;
    private volatile DisconnectionDetails delayedDisconnect;
    private BandwidthDebugMonitor bandwidthDebugMonitor;

    /* loaded from: client (1).jar:net/minecraft/network/Connection$ClientboundDisconnectPacketType.class */
    public enum ClientboundDisconnectPacketType {
        NONE,
        LOGIN,
        STRICT
    }

    public Connection(final PacketFlow receiving) {
        this.receiving = receiving;
    }

    public ChannelId channelId() {
        return this.channel.id();
    }

    public void channelActive(final ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.channel = ctx.channel();
        this.address = this.channel.remoteAddress();
        if (this.delayedDisconnect != null) {
            disconnect(this.delayedDisconnect);
        }
    }

    public void channelInactive(final ChannelHandlerContext ctx) {
        disconnect(Component.translatable("disconnect.endOfStream"));
    }

    public void exceptionCaught(final ChannelHandlerContext ctx, final Throwable cause) {
        DisconnectionDetails details;
        Packet<?> clientboundDisconnectPacket;
        if (cause instanceof SkipPacketException) {
            LOGGER.debug("Skipping packet due to errors", cause.getCause());
            return;
        }
        boolean isFirstFault = !this.handlingFault;
        this.handlingFault = true;
        if (!this.channel.isOpen()) {
            return;
        }
        if (cause instanceof TimeoutException) {
            LOGGER.debug("Timeout", cause);
            disconnect(Component.translatable("disconnect.timeout"));
            return;
        }
        Component reason = Component.translatable("disconnect.genericReason", "Internal Exception: " + String.valueOf(cause));
        PacketListener listener = this.packetListener;
        if (listener != null) {
            details = listener.createDisconnectionInfo(reason, cause);
        } else {
            details = new DisconnectionDetails(reason);
        }
        if (isFirstFault) {
            LOGGER.debug("Failed to sent packet", cause);
            Packet<?> disconnectPacket = null;
            if (getSending() == PacketFlow.CLIENTBOUND) {
                switch (this.disconnectPacketType.ordinal()) {
                    case 0:
                        clientboundDisconnectPacket = null;
                        break;
                    case 1:
                        clientboundDisconnectPacket = new ClientboundLoginDisconnectPacket(reason);
                        break;
                    case 2:
                        clientboundDisconnectPacket = new ClientboundDisconnectPacket(reason);
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                disconnectPacket = clientboundDisconnectPacket;
            }
            if (disconnectPacket != null) {
                DisconnectionDetails disconnectionDetails = details;
                send(disconnectPacket, PacketSendListener.thenRun(() -> {
                    disconnect(disconnectionDetails);
                }));
            } else {
                disconnect(details);
            }
            setReadOnly();
            return;
        }
        LOGGER.debug("Double fault", cause);
        disconnect(details);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void channelRead0(final ChannelHandlerContext ctx, final Packet<?> packet) {
        if (!this.channel.isOpen()) {
            return;
        }
        PacketListener packetListener = this.packetListener;
        if (packetListener == null) {
            throw new IllegalStateException("Received a packet before the packet listener was initialized");
        }
        if (packetListener.shouldHandleMessage(packet)) {
            try {
                genericsFtw(packet, packetListener);
            } catch (ClassCastException exception) {
                LOGGER.error("Received {} that couldn't be processed", packet.getClass(), exception);
                disconnect(PACKET_HANDLER_ERROR_DISCONNECT_REASON);
            } catch (RejectedExecutionException e) {
                disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
            } catch (RunningOnDifferentThreadException e2) {
            }
            this.receivedPackets++;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <T extends PacketListener> void genericsFtw(final Packet<T> packet, final PacketListener listener) {
        packet.handle(listener);
    }

    private void validateListener(final ProtocolInfo<?> protocol, final PacketListener packetListener) {
        Objects.requireNonNull(packetListener, "packetListener");
        PacketFlow listenerFlow = packetListener.flow();
        if (listenerFlow != this.receiving) {
            throw new IllegalStateException("Trying to set listener for wrong side: connection is " + String.valueOf(this.receiving) + ", but listener is " + String.valueOf(listenerFlow));
        }
        ConnectionProtocol listenerProtocol = packetListener.protocol();
        if (protocol.id() != listenerProtocol) {
            throw new IllegalStateException("Listener protocol (" + String.valueOf(listenerProtocol) + ") does not match requested one " + String.valueOf(protocol));
        }
    }

    public <T extends PacketListener> void setupInboundProtocol(final ProtocolInfo<T> protocol, final T packetListener) {
        validateListener(protocol, packetListener);
        if (protocol.flow() != getReceiving()) {
            throw new IllegalStateException("Invalid inbound protocol: " + String.valueOf(protocol.id()));
        }
        this.packetListener = packetListener;
        this.disconnectListener = null;
        UnconfiguredPipelineHandler.InboundConfigurationTask configMessage = UnconfiguredPipelineHandler.setupInboundProtocol(protocol);
        BundlerInfo bundlerInfo = protocol.bundlerInfo();
        if (bundlerInfo != null) {
            PacketBundlePacker newBundler = new PacketBundlePacker(bundlerInfo);
            configMessage = configMessage.andThen(ctx -> {
                ctx.pipeline().addAfter(HandlerNames.DECODER, HandlerNames.BUNDLER, newBundler);
            });
        }
        this.channel.writeAndFlush(configMessage);
    }

    public void setupOutboundProtocol(final ProtocolInfo<?> protocol) {
        ClientboundDisconnectPacketType clientboundDisconnectPacketType;
        if (protocol.flow() != getSending()) {
            throw new IllegalStateException("Invalid outbound protocol: " + String.valueOf(protocol.id()));
        }
        UnconfiguredPipelineHandler.OutboundConfigurationTask configMessage = UnconfiguredPipelineHandler.setupOutboundProtocol(protocol);
        BundlerInfo bundlerInfo = protocol.bundlerInfo();
        if (bundlerInfo != null) {
            PacketBundleUnpacker newUnbundler = new PacketBundleUnpacker(bundlerInfo);
            configMessage = configMessage.andThen(ctx -> {
                ctx.pipeline().addAfter(HandlerNames.ENCODER, HandlerNames.UNBUNDLER, newUnbundler);
            });
        }
        switch (protocol.id()) {
            case HANDSHAKING:
            case STATUS:
                clientboundDisconnectPacketType = ClientboundDisconnectPacketType.NONE;
                break;
            case LOGIN:
                clientboundDisconnectPacketType = ClientboundDisconnectPacketType.LOGIN;
                break;
            case PLAY:
            case CONFIGURATION:
                clientboundDisconnectPacketType = ClientboundDisconnectPacketType.STRICT;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        ClientboundDisconnectPacketType pendingDisconnectPacketType = clientboundDisconnectPacketType;
        this.channel.writeAndFlush(configMessage.andThen(ctx2 -> {
            this.disconnectPacketType = pendingDisconnectPacketType;
        }));
    }

    public void setListenerForServerboundHandshake(final PacketListener packetListener) {
        if (this.packetListener != null) {
            throw new IllegalStateException("Listener already set");
        }
        if (this.receiving != PacketFlow.SERVERBOUND || packetListener.flow() != PacketFlow.SERVERBOUND || packetListener.protocol() != INITIAL_PROTOCOL.id()) {
            throw new IllegalStateException("Invalid initial listener");
        }
        this.packetListener = packetListener;
    }

    public void initiateServerboundStatusConnection(final ServerConnectionDetails hostInfo, final ClientStatusPacketListener listener) {
        initiateServerboundConnection(hostInfo, StatusProtocols.SERVERBOUND, StatusProtocols.CLIENTBOUND, listener, ClientIntent.STATUS);
    }

    public void initiateServerboundPlayConnection(final ServerConnectionDetails hostInfo, final ClientLoginPacketListener listener) {
        initiateServerboundConnection(hostInfo, LoginProtocols.SERVERBOUND, LoginProtocols.CLIENTBOUND, listener, ClientIntent.LOGIN);
    }

    public <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundPlayConnection(final ServerConnectionDetails hostInfo, final ProtocolInfo<S> outbound, final ProtocolInfo<C> inbound, final C listener, final boolean transfer) {
        initiateServerboundConnection(hostInfo, outbound, inbound, listener, transfer ? ClientIntent.TRANSFER : ClientIntent.LOGIN);
    }

    private <S extends ServerboundPacketListener, C extends ClientboundPacketListener> void initiateServerboundConnection(final ServerConnectionDetails hostInfo, final ProtocolInfo<S> outbound, final ProtocolInfo<C> inbound, final C listener, final ClientIntent intent) {
        if (outbound.id() != inbound.id()) {
            throw new IllegalStateException("Mismatched initial protocols");
        }
        this.disconnectListener = listener;
        runOnceConnected(connection -> {
            setupInboundProtocol(inbound, listener);
            connection.sendPacket(new ClientIntentionPacket(SharedConstants.getCurrentVersion().protocolVersion(), hostInfo.hostForIntentPacket(), hostInfo.port(), intent), null, true);
            setupOutboundProtocol(outbound);
        });
    }

    public void send(final Packet<?> packet) {
        send(packet, null);
    }

    public void send(final Packet<?> packet, final ChannelFutureListener listener) {
        send(packet, listener, true);
    }

    public void send(final Packet<?> packet, final ChannelFutureListener listener, final boolean flush) {
        if (isConnected()) {
            flushQueue();
            sendPacket(packet, listener, flush);
            return;
        }
        this.pendingActions.add(connection -> {
            connection.sendPacket(packet, listener, flush);
        });
    }

    public void runOnceConnected(final Consumer<Connection> action) {
        if (isConnected()) {
            flushQueue();
            action.accept(this);
            return;
        }
        this.pendingActions.add(action);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendPacket(final Packet<?> packet, final ChannelFutureListener listener, final boolean flush) {
        this.sentPackets++;
        if (this.channel.eventLoop().inEventLoop()) {
            doSendPacket(packet, listener, flush);
        } else {
            this.channel.eventLoop().execute(() -> {
                doSendPacket(packet, listener, flush);
            });
        }
    }

    private void doSendPacket(final Packet<?> packet, final ChannelFutureListener listener, final boolean flush) {
        if (listener != null) {
            ChannelFuture future = flush ? this.channel.writeAndFlush(packet) : this.channel.write(packet);
            future.addListener(listener);
        } else if (flush) {
            this.channel.writeAndFlush(packet, this.channel.voidPromise());
        } else {
            this.channel.write(packet, this.channel.voidPromise());
        }
    }

    public void flushChannel() {
        if (isConnected()) {
            flush();
        } else {
            this.pendingActions.add((v0) -> {
                v0.flush();
            });
        }
    }

    private void flush() {
        if (this.channel.eventLoop().inEventLoop()) {
            this.channel.flush();
        } else {
            this.channel.eventLoop().execute(() -> {
                this.channel.flush();
            });
        }
    }

    private void flushQueue() {
        if (this.channel == null || !this.channel.isOpen()) {
            return;
        }
        synchronized (this.pendingActions) {
            while (true) {
                Consumer<Connection> pendingAction = this.pendingActions.poll();
                if (pendingAction != null) {
                    pendingAction.accept(this);
                }
            }
        }
    }

    public void tick() {
        flushQueue();
        PacketListener packetListener = this.packetListener;
        if (packetListener instanceof TickablePacketListener) {
            TickablePacketListener tickable = (TickablePacketListener) packetListener;
            tickable.tick();
        }
        if (!isConnected() && !this.disconnectionHandled) {
            handleDisconnection();
        }
        if (this.channel != null) {
            this.channel.flush();
        }
        int i = this.tickCount;
        this.tickCount = i + 1;
        if (i % 20 == 0) {
            tickSecond();
        }
        if (this.bandwidthDebugMonitor != null) {
            this.bandwidthDebugMonitor.tick();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tickSecond() {
        this.averageSentPackets = Mth.lerp((float) AVERAGE_PACKETS_SMOOTHING, this.sentPackets, this.averageSentPackets);
        this.averageReceivedPackets = Mth.lerp((float) AVERAGE_PACKETS_SMOOTHING, this.receivedPackets, this.averageReceivedPackets);
        this.sentPackets = 0;
        this.receivedPackets = 0;
    }

    public SocketAddress getRemoteAddress() {
        return this.address;
    }

    public String getLoggableAddress(final boolean logIPs) {
        if (this.address == null) {
            return "local";
        }
        if (logIPs) {
            return this.address.toString();
        }
        return "IP hidden";
    }

    public void disconnect(final Component reason) {
        disconnect(new DisconnectionDetails(reason));
    }

    public void disconnect(final DisconnectionDetails details) {
        if (this.channel == null) {
            this.delayedDisconnect = details;
        }
        if (isConnected()) {
            this.channel.close().awaitUninterruptibly();
            this.disconnectionDetails = details;
        }
    }

    public void disconnectNonBlocking(final DisconnectionDetails details) {
        if (this.channel == null) {
            this.delayedDisconnect = details;
        }
        if (isConnected()) {
            this.channel.close();
            this.disconnectionDetails = details;
        }
    }

    public boolean isMemoryConnection() {
        return (this.channel instanceof LocalChannel) || (this.channel instanceof LocalServerChannel);
    }

    public PacketFlow getReceiving() {
        return this.receiving;
    }

    public PacketFlow getSending() {
        return this.receiving.getOpposite();
    }

    public static Connection connectToServer(final InetSocketAddress address, final EventLoopGroupHolder eventLoopGroupHolder, final LocalSampleLogger bandwidthLogger) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        if (bandwidthLogger != null) {
            connection.setBandwidthLogger(bandwidthLogger);
        }
        ChannelFuture connect = connect(address, eventLoopGroupHolder, connection);
        connect.syncUninterruptibly();
        return connection;
    }

    public static ChannelFuture connect(final InetSocketAddress address, final EventLoopGroupHolder eventLoopGroupHolder, final Connection connection) {
        return new Bootstrap().group(eventLoopGroupHolder.eventLoopGroup()).handler(new ChannelInitializer<Channel>() { // from class: net.minecraft.network.Connection.1
            protected void initChannel(final Channel channel) {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                } catch (ChannelException e) {
                }
                ChannelPipeline pipeline = channel.pipeline().addLast(HandlerNames.TIMEOUT, new ReadTimeoutHandler(30));
                Connection.configureSerialization(pipeline, PacketFlow.CLIENTBOUND, false, Connection.this.bandwidthDebugMonitor);
                Connection.this.configurePacketHandler(pipeline);
            }
        }).channel(eventLoopGroupHolder.channelCls()).connect(address.getAddress(), address.getPort());
    }

    private static String outboundHandlerName(final boolean configureOutbound) {
        return configureOutbound ? HandlerNames.ENCODER : HandlerNames.OUTBOUND_CONFIG;
    }

    private static String inboundHandlerName(final boolean configureInbound) {
        return configureInbound ? HandlerNames.DECODER : HandlerNames.INBOUND_CONFIG;
    }

    public void configurePacketHandler(final ChannelPipeline pipeline) {
        pipeline.addLast("hackfix", new ChannelOutboundHandlerAdapter(this) { // from class: net.minecraft.network.Connection.2
            {
                Objects.requireNonNull(this);
            }

            public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise) throws Exception {
                super.write(ctx, msg, promise);
            }
        }).addLast(HandlerNames.PACKET_HANDLER, this);
    }

    public static void configureSerialization(final ChannelPipeline pipeline, final PacketFlow inboundDirection, final boolean local, final BandwidthDebugMonitor monitor) {
        PacketFlow outboundDirection = inboundDirection.getOpposite();
        boolean configureInbound = inboundDirection == PacketFlow.SERVERBOUND;
        boolean configureOutbound = outboundDirection == PacketFlow.SERVERBOUND;
        pipeline.addLast(HandlerNames.SPLITTER, createFrameDecoder(monitor, local)).addLast(new ChannelHandler[]{new FlowControlHandler()}).addLast(inboundHandlerName(configureInbound), configureInbound ? new PacketDecoder(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Inbound()).addLast(HandlerNames.PREPENDER, createFrameEncoder(local)).addLast(outboundHandlerName(configureOutbound), configureOutbound ? new PacketEncoder(INITIAL_PROTOCOL) : new UnconfiguredPipelineHandler.Outbound());
    }

    private static ChannelOutboundHandler createFrameEncoder(final boolean local) {
        return local ? new LocalFrameEncoder() : new Varint21LengthFieldPrepender();
    }

    private static ChannelInboundHandler createFrameDecoder(final BandwidthDebugMonitor monitor, final boolean local) {
        if (!local) {
            return new Varint21FrameDecoder(monitor);
        }
        if (monitor != null) {
            return new MonitoredLocalFrameDecoder(monitor);
        }
        return new LocalFrameDecoder();
    }

    public static void configureInMemoryPipeline(final ChannelPipeline pipeline, final PacketFlow packetFlow) {
        configureSerialization(pipeline, packetFlow, true, null);
    }

    public static Connection connectToLocalServer(final SocketAddress address) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        new Bootstrap().group(EventLoopGroupHolder.local().eventLoopGroup()).handler(new ChannelInitializer<Channel>() { // from class: net.minecraft.network.Connection.3
            protected void initChannel(final Channel channel) {
                ChannelPipeline pipeline = channel.pipeline();
                Connection.configureInMemoryPipeline(pipeline, PacketFlow.CLIENTBOUND);
                Connection.this.configurePacketHandler(pipeline);
            }
        }).channel(EventLoopGroupHolder.local().channelCls()).connect(address).syncUninterruptibly();
        return connection;
    }

    public static Connection fromChannel(final Channel channel, final PacketFlow flow, final LocalSampleLogger bandwidthLogger) {
        Connection connection = new Connection(flow);
        if (bandwidthLogger != null) {
            connection.setBandwidthLogger(bandwidthLogger);
        }
        ChannelPipeline pipeline = channel.pipeline().addLast(HandlerNames.TIMEOUT, new ReadTimeoutHandler(30));
        configureSerialization(pipeline, flow, false, connection.bandwidthDebugMonitor);
        connection.configurePacketHandler(pipeline);
        EventLoopGroupHolder.local().eventLoopGroup().register(channel).syncUninterruptibly();
        return connection;
    }

    public void setEncryptionKey(final Cipher decryptCipher, final Cipher encryptCipher) {
        setInboundEncryptionKey(decryptCipher);
        setOutboundEncryptionKey(encryptCipher);
    }

    public void setInboundEncryptionKey(final Cipher decryptCipher) {
        this.channel.pipeline().addBefore(HandlerNames.SPLITTER, HandlerNames.DECRYPT, new CipherDecoder(decryptCipher));
    }

    public void setOutboundEncryptionKey(final Cipher encryptCipher) {
        this.channel.pipeline().addBefore(HandlerNames.PREPENDER, HandlerNames.ENCRYPT, new CipherEncoder(encryptCipher));
    }

    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
    }

    public boolean isConnecting() {
        return this.channel == null;
    }

    public PacketListener getPacketListener() {
        return this.packetListener;
    }

    public DisconnectionDetails getDisconnectionDetails() {
        return this.disconnectionDetails;
    }

    public void setReadOnly() {
        if (this.channel != null) {
            this.channel.config().setAutoRead(false);
        }
    }

    public void setupCompression(final int threshold, final boolean validateDecompressed) {
        if (threshold >= 0) {
            setupInboundCompression(threshold, validateDecompressed);
            setupOutboundCompression(threshold);
            return;
        }
        if (this.channel.pipeline().get(HandlerNames.DECOMPRESS) instanceof CompressionDecoder) {
            this.channel.pipeline().remove(HandlerNames.DECOMPRESS);
        }
        if (this.channel.pipeline().get(HandlerNames.COMPRESS) instanceof CompressionEncoder) {
            this.channel.pipeline().remove(HandlerNames.COMPRESS);
        }
    }

    public void setupInboundCompression(final int threshold, final boolean validateDecompressed) {
        CompressionDecoder compressionDecoder = this.channel.pipeline().get(HandlerNames.DECOMPRESS);
        if (compressionDecoder instanceof CompressionDecoder) {
            CompressionDecoder compressionDecoder2 = compressionDecoder;
            compressionDecoder2.setThreshold(threshold, validateDecompressed);
            return;
        }
        this.channel.pipeline().addAfter(HandlerNames.SPLITTER, HandlerNames.DECOMPRESS, new CompressionDecoder(threshold, validateDecompressed));
    }

    public void setupOutboundCompression(final int threshold) {
        CompressionEncoder compressionEncoder = this.channel.pipeline().get(HandlerNames.COMPRESS);
        if (compressionEncoder instanceof CompressionEncoder) {
            CompressionEncoder compressionEncoder2 = compressionEncoder;
            compressionEncoder2.setThreshold(threshold);
            return;
        }
        this.channel.pipeline().addAfter(HandlerNames.PREPENDER, HandlerNames.COMPRESS, new CompressionEncoder(threshold));
    }

    public void handleDisconnection() {
        handleDisconnection(true);
    }

    public void handleDisconnectionOnShutdown() {
        handleDisconnection(false);
    }

    private void handleDisconnection(final boolean returnIfChannelIsOpen) {
        if (this.channel != null) {
            if (returnIfChannelIsOpen && this.channel.isOpen()) {
                return;
            }
            if (this.disconnectionHandled) {
                LOGGER.warn("handleDisconnection() called twice");
                return;
            }
            this.disconnectionHandled = true;
            PacketListener packetListener = getPacketListener();
            PacketListener disconnectListener = packetListener != null ? packetListener : this.disconnectListener;
            if (disconnectListener != null) {
                DisconnectionDetails details = (DisconnectionDetails) Objects.requireNonNullElseGet(getDisconnectionDetails(), () -> {
                    return new DisconnectionDetails(Component.translatable("multiplayer.disconnect.generic"));
                });
                disconnectListener.onDisconnect(details);
            }
        }
    }

    public float getAverageReceivedPackets() {
        return this.averageReceivedPackets;
    }

    public float getAverageSentPackets() {
        return this.averageSentPackets;
    }

    public void setBandwidthLogger(final LocalSampleLogger bandwidthLogger) {
        this.bandwidthDebugMonitor = new BandwidthDebugMonitor(bandwidthLogger);
    }
}
