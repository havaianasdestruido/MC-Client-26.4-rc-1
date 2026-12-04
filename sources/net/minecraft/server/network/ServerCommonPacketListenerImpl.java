package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.Util;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.profiling.Profiler;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerCommonPacketListenerImpl.class */
public abstract class ServerCommonPacketListenerImpl implements ServerCommonPacketListener {
    public static final int LATENCY_CHECK_INTERVAL = 15000;
    private static final int CLOSED_LISTENER_TIMEOUT = 15000;
    protected final MinecraftServer server;
    protected final Connection connection;
    private final boolean transferred;
    private boolean keepAlivePending;
    private long keepAliveChallenge;
    private long closedListenerTime;
    private int latency;
    private final ClientDebugInfo debugInfo;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TIMEOUT_DISCONNECTION_MESSAGE = Component.translatable("disconnect.timeout");
    private static final DisconnectionDetails SHUTDOWN_DISCONNECTION_DETAILS = new DisconnectionDetails(Component.translatable("multiplayer.disconnect.server_shutdown"));
    static final Component DISCONNECT_UNEXPECTED_QUERY = Component.translatable("multiplayer.disconnect.unexpected_query_response");
    private boolean closed = false;
    private volatile boolean suspendFlushingOnServerThread = false;
    private long keepAliveTime = Util.getMillis();

    /*  JADX ERROR: Dependency scan failed at insn: 0x001A: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x001A: INVOKE_CUSTOM, method: net.minecraft.server.network.ServerCommonPacketListenerImpl.handleCustomPayload(net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket):void
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleCustomPayload(net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket r6) {
        /*
            r5 = this;
            r0 = r6
            r1 = r5
            r2 = r5
            net.minecraft.server.MinecraftServer r2 = r2.server
            net.minecraft.network.PacketProcessor r2 = r2.packetProcessor()
            net.minecraft.network.protocol.PacketUtils.ensureRunningOnSameThread(r0, r1, r2)
            r0 = r6
            net.minecraft.network.protocol.common.custom.CustomPacketPayload r0 = r0.payload()
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r7 = r0
            r0 = 0
            r8 = r0
            r0 = r7
            r1 = r8
            // decode failed: Can't encode constant CLASS as encoded value
            r-1[r0] = r1
            r-1 = -1
            r0 = r5
            r1 = 0
            r49 = r1
            net.minecraft.network.protocol.common.custom.BrandPayload r0 = (net.minecraft.network.protocol.common.custom.BrandPayload) r0
            r9 = r0
            r0 = r9
            java.lang.String r0 = r0.brand()
            r11 = r0
            r0 = r11
            r10 = r0
            r0 = r5
            net.minecraft.server.network.ClientDebugInfo r0 = r0.debugInfo
            r1 = r10
            r0.setBrand(r1)
            goto L6e
            r0 = r7
            net.minecraft.network.protocol.common.custom.ModListPayload r0 = (net.minecraft.network.protocol.common.custom.ModListPayload) r0
            r11 = r0
            r0 = r11
            java.util.Map r0 = r0.entries()
            r13 = r0
            r0 = r13
            r12 = r0
            r0 = r5
            net.minecraft.server.network.ClientDebugInfo r0 = r0.debugInfo
            r1 = r12
            r0.appendModInfo(r1)
            goto L6e
            goto L7f
            r7 = r-1
            java.lang.MatchException r-1 = new java.lang.MatchException
            r1 = move-exception
            r2 = r7
            java.lang.String r2 = r2.toString()
            r3 = r7
            r1.<init>(r2, r3)
            throw r0
            return
            r0 = -1
            r6 = r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.network.ServerCommonPacketListenerImpl.handleCustomPayload(net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket):void");
    }

    protected abstract GameProfile playerProfile();

    public ServerCommonPacketListenerImpl(final MinecraftServer server, final Connection connection, final CommonListenerCookie cookie) {
        this.server = server;
        this.connection = connection;
        this.latency = cookie.latency();
        this.transferred = cookie.transferred();
        this.debugInfo = cookie.debugInfo();
    }

    private void close() {
        if (!this.closed) {
            this.closedListenerTime = Util.getMillis();
            this.closed = true;
        }
    }

    @Override // net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
        if (isSingleplayerOwner()) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.halt(false);
        }
    }

    @Override // net.minecraft.network.PacketProcessor.Handler
    public void onPacketError(final Packet<?> packet, final Exception e) throws ReportedException {
        LOGGER.error("Failed to handle packet {}, suppressing error", packet, e);
        this.server.reportPacketHandlingException(e, packet.type());
        disconnect(Connection.PACKET_HANDLER_ERROR_DISCONNECT_REASON);
    }

    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleKeepAlive(final ServerboundKeepAlivePacket packet) {
        if (this.keepAlivePending && packet.getId() == this.keepAliveChallenge) {
            int time = (int) (Util.getMillis() - this.keepAliveTime);
            this.latency = ((this.latency * 3) + time) / 4;
            this.keepAlivePending = false;
        } else if (!isSingleplayerOwner()) {
            disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
        }
    }

    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handlePong(final ServerboundPongPacket serverboundPongPacket) {
    }

    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleCustomClickAction(final ServerboundCustomClickActionPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor());
        this.server.handleCustomClickAction(packet.id(), packet.payload());
    }

    @Override // net.minecraft.network.protocol.common.ServerCommonPacketListener
    public void handleResourcePackResponse(final ServerboundResourcePackPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor());
        if (packet.action() == ServerboundResourcePackPacket.Action.DECLINED && this.server.isResourcePackRequired()) {
            LOGGER.info("Disconnecting {} due to resource pack {} rejection", playerProfile().name(), packet.id());
            disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
        }
    }

    @Override // net.minecraft.network.protocol.cookie.ServerCookiePacketListener
    public void handleCookieResponse(final ServerboundCookieResponsePacket packet) {
        disconnect(DISCONNECT_UNEXPECTED_QUERY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void keepConnectionAlive() {
        Profiler.get().push("keepAlive");
        long now = Util.getMillis();
        if (!isSingleplayerOwner() && now - this.keepAliveTime >= 15000) {
            if (this.keepAlivePending) {
                disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
            } else if (checkIfClosed(now)) {
                this.keepAlivePending = true;
                this.keepAliveTime = now;
                this.keepAliveChallenge = now;
                send(new ClientboundKeepAlivePacket(this.keepAliveChallenge));
            }
        }
        Profiler.get().pop();
    }

    private boolean checkIfClosed(final long now) {
        if (this.closed) {
            if (now - this.closedListenerTime >= 15000) {
                disconnect(TIMEOUT_DISCONNECTION_MESSAGE);
                return false;
            }
            return false;
        }
        return true;
    }

    public void suspendFlushing() {
        this.suspendFlushingOnServerThread = true;
    }

    public void resumeFlushing() {
        this.suspendFlushingOnServerThread = false;
        this.connection.flushChannel();
    }

    public void send(final Packet<?> packet) {
        send(packet, null);
    }

    public void send(final Packet<?> packet, final ChannelFutureListener listener) {
        if (packet.isTerminal()) {
            close();
        }
        boolean flush = (this.suspendFlushingOnServerThread && this.server.isSameThread()) ? false : true;
        try {
            this.connection.send(packet, listener, flush);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Sending packet");
            CrashReportCategory category = report.addCategory("Packet being sent");
            category.setDetail("Packet class", () -> {
                return packet.getClass().getCanonicalName();
            });
            throw new ReportedException(report);
        }
    }

    public void disconnect(final Component reason) {
        disconnect(new DisconnectionDetails(reason));
    }

    public void disconnect(final DisconnectionDetails details) {
        this.connection.send(new ClientboundDisconnectPacket(details.reason()), PacketSendListener.thenRun(() -> {
            this.connection.disconnect(details);
        }));
        this.connection.setReadOnly();
    }

    public void disconnectForShutdown() {
        this.connection.send(new ClientboundDisconnectPacket(SHUTDOWN_DISCONNECTION_DETAILS.reason()));
        this.connection.disconnectNonBlocking(SHUTDOWN_DISCONNECTION_DETAILS);
        this.connection.handleDisconnectionOnShutdown();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isSingleplayerOwner() {
        return this.server.isSingleplayerOwner(new NameAndId(playerProfile()));
    }

    @VisibleForDebug
    public GameProfile getOwner() {
        return playerProfile();
    }

    public int latency() {
        return this.latency;
    }

    public ClientDebugInfo debugInfo() {
        return this.debugInfo;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public CommonListenerCookie createCookie(final ClientInformation clientInformation) {
        return new CommonListenerCookie(playerProfile(), this.latency, clientInformation, this.transferred, this.debugInfo);
    }
}
