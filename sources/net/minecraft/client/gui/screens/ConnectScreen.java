package net.minecraft.client.gui.screens;

import com.mojang.logging.LogUtils;
import io.netty.channel.ChannelFuture;
import java.net.InetSocketAddress;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.client.quickplay.QuickPlay;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/ConnectScreen.class */
public class ConnectScreen extends Screen {
    private static final long NARRATION_DELAY_MS = 2000;
    private volatile Connection connection;
    private ChannelFuture channelFuture;
    private volatile boolean aborted;
    private final Screen parent;
    private Component status;
    private long lastNarration;
    private final Component connectFailedTitle;
    private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component ABORT_CONNECTION = Component.translatable("connect.aborted");
    public static final Component UNKNOWN_HOST_MESSAGE = Component.translatable("disconnect.genericReason", Component.translatable("disconnect.unknownHost"));

    private ConnectScreen(final Screen parent, final Component connectFailedTitle) {
        super(GameNarrator.NO_TITLE);
        this.status = Component.translatable("connect.connecting");
        this.lastNarration = -1L;
        this.parent = parent;
        this.connectFailedTitle = connectFailedTitle;
    }

    public static void startConnecting(final Screen parent, final Minecraft minecraft, final ServerAddress hostAndPort, final ServerData data, final boolean isQuickPlay, final TransferState transferState) {
        Component connectFailedTitle;
        if (minecraft.gui.screen() instanceof ConnectScreen) {
            LOGGER.error("Attempt to connect while already connecting");
            return;
        }
        if (transferState != null) {
            connectFailedTitle = CommonComponents.TRANSFER_CONNECT_FAILED;
        } else if (isQuickPlay) {
            connectFailedTitle = QuickPlay.ERROR_TITLE;
        } else {
            connectFailedTitle = CommonComponents.CONNECT_FAILED;
        }
        ConnectScreen screen = new ConnectScreen(parent, connectFailedTitle);
        if (transferState != null) {
            screen.updateStatus(Component.translatable("connect.transferring"));
        }
        minecraft.disconnectWithProgressScreen(false);
        minecraft.prepareForMultiplayer();
        minecraft.updateReportEnvironment(ReportEnvironment.thirdParty(data.ip));
        minecraft.quickPlayLog().setWorldData(QuickPlayLog.Type.MULTIPLAYER, data.ip, data.name);
        minecraft.gui.setScreen(screen);
        screen.connect(minecraft, hostAndPort, data, transferState);
    }

    private void connect(final Minecraft minecraft, final ServerAddress hostAndPort, final ServerData server, final TransferState transferState) {
        LOGGER.info("Connecting to {}, {}", hostAndPort.getHost(), Integer.valueOf(hostAndPort.getPort()));
        Thread thread = new Thread(this, "Server Connector #" + UNIQUE_THREAD_ID.incrementAndGet()) { // from class: net.minecraft.client.gui.screens.ConnectScreen.1
            final /* synthetic */ ConnectScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                Exception cause;
                InetSocketAddress address = null;
                try {
                    if (this.this$0.aborted) {
                        return;
                    }
                    Optional<U> map = ServerNameResolver.DEFAULT.resolveAddress(hostAndPort).map((v0) -> {
                        return v0.asInetSocketAddress();
                    });
                    if (this.this$0.aborted) {
                        return;
                    }
                    if (map.isEmpty()) {
                        Minecraft minecraft2 = minecraft;
                        Minecraft minecraft3 = minecraft;
                        minecraft2.execute(() -> {
                            minecraft3.gui.setScreen(new DisconnectedScreen(this.this$0.parent, this.this$0.connectFailedTitle, ConnectScreen.UNKNOWN_HOST_MESSAGE));
                        });
                        return;
                    }
                    InetSocketAddress address2 = (InetSocketAddress) map.get();
                    synchronized (this.this$0) {
                        if (this.this$0.aborted) {
                            return;
                        }
                        Connection pendingConnection = new Connection(PacketFlow.CLIENTBOUND);
                        pendingConnection.setBandwidthLogger(minecraft.getDebugOverlay().getBandwidthLogger());
                        this.this$0.channelFuture = Connection.connect(address2, EventLoopGroupHolder.remote(minecraft.options.useNativeTransport()), pendingConnection);
                        this.this$0.channelFuture.syncUninterruptibly();
                        synchronized (this.this$0) {
                            if (this.this$0.aborted) {
                                pendingConnection.disconnect(ConnectScreen.ABORT_CONNECTION);
                                return;
                            }
                            this.this$0.connection = pendingConnection;
                            minecraft.getDownloadedPackSource().configureForServerControl(pendingConnection, convertPackStatus(server.getResourcePackStatus()));
                            Connection connection = this.this$0.connection;
                            ServerConnectionDetails createConnectionDetails = hostAndPort.createConnectionDetails(address2);
                            ProtocolInfo<ServerLoginPacketListener> protocolInfo = LoginProtocols.SERVERBOUND;
                            ProtocolInfo<ClientLoginPacketListener> protocolInfo2 = LoginProtocols.CLIENTBOUND;
                            Connection connection2 = this.this$0.connection;
                            Minecraft minecraft4 = minecraft;
                            ServerData serverData = server;
                            Screen screen = this.this$0.parent;
                            ConnectScreen connectScreen = this.this$0;
                            Objects.requireNonNull(connectScreen);
                            connection.initiateServerboundPlayConnection(createConnectionDetails, protocolInfo, protocolInfo2, new ClientHandshakePacketListenerImpl(connection2, minecraft4, serverData, screen, false, null, this::updateStatus, new LevelLoadTracker(), transferState), transferState != null);
                            this.this$0.connection.send(new ServerboundHelloPacket(minecraft.getUser().getName(), minecraft.getUser().getProfileId()));
                        }
                    }
                } catch (Exception exception) {
                    if (this.this$0.aborted) {
                        return;
                    }
                    Throwable cause2 = exception.getCause();
                    if (cause2 instanceof Exception) {
                        Exception originalCause = (Exception) cause2;
                        cause = originalCause;
                    } else {
                        cause = exception;
                    }
                    ConnectScreen.LOGGER.error("Couldn't connect to server", exception);
                    String message = 0 == 0 ? cause.getMessage() : cause.getMessage().replaceAll(address.getHostName() + ":" + address.getPort(), LocalTime.ROOT_LOCALE).replaceAll(address.toString(), LocalTime.ROOT_LOCALE);
                    Minecraft minecraft5 = minecraft;
                    Minecraft minecraft6 = minecraft;
                    minecraft5.execute(() -> {
                        minecraft6.gui.setScreen(new DisconnectedScreen(this.this$0.parent, this.this$0.connectFailedTitle, Component.translatable("disconnect.genericReason", message)));
                    });
                }
            }

            private static ServerPackManager.PackPromptStatus convertPackStatus(final ServerData.ServerPackStatus resourcePackStatus) {
                switch (AnonymousClass2.$SwitchMap$net$minecraft$client$multiplayer$ServerData$ServerPackStatus[resourcePackStatus.ordinal()]) {
                    case 1:
                        return ServerPackManager.PackPromptStatus.ALLOWED;
                    case 2:
                        return ServerPackManager.PackPromptStatus.DECLINED;
                    case 3:
                        return ServerPackManager.PackPromptStatus.PENDING;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            }
        };
        thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
        thread.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.gui.screens.ConnectScreen$2  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/ConnectScreen$2.class */
    public static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$net$minecraft$client$multiplayer$ServerData$ServerPackStatus = new int[ServerData.ServerPackStatus.values().length];

        static {
            try {
                $SwitchMap$net$minecraft$client$multiplayer$ServerData$ServerPackStatus[ServerData.ServerPackStatus.ENABLED.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$net$minecraft$client$multiplayer$ServerData$ServerPackStatus[ServerData.ServerPackStatus.DISABLED.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$net$minecraft$client$multiplayer$ServerData$ServerPackStatus[ServerData.ServerPackStatus.PROMPT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    private void updateStatus(final Component status) {
        this.status = status;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else {
                this.connection.handleDisconnection();
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> {
            synchronized (this) {
                this.aborted = true;
                if (this.channelFuture != null) {
                    this.channelFuture.cancel(true);
                    this.channelFuture = null;
                }
                if (this.connection != null) {
                    this.connection.disconnect(ABORT_CONNECTION);
                }
            }
            this.minecraft.gui.setScreen(this.parent);
        }).bounds((this.width / 2) - 100, (this.height / 4) + 120 + 12, 200, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        long current = Util.getMillis();
        if (current - this.lastNarration > NARRATION_DELAY_MS) {
            this.lastNarration = current;
            this.minecraft.getNarrator().saySystemNow(Component.translatable("narrator.joining"));
        }
        graphics.centeredText(this.font, this.status, this.width / 2, (this.height / 2) - 50, -1);
    }
}
