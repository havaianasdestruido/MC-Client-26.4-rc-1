package net.minecraft.realms;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.RealmsServer;
import java.net.InetSocketAddress;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.EventLoopGroupHolder;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/realms/RealmsConnect.class */
public class RealmsConnect {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Screen onlineScreen;
    private volatile boolean aborted;
    private Connection connection;

    public RealmsConnect(final Screen onlineScreen) {
        this.onlineScreen = onlineScreen;
    }

    /* JADX WARN: Type inference failed for: r0v8, types: [net.minecraft.realms.RealmsConnect$1] */
    public void connect(final RealmsServer server, final ServerAddress hostAndPort) {
        final Minecraft minecraft = Minecraft.getInstance();
        minecraft.prepareForMultiplayer();
        minecraft.getNarrator().saySystemNow(Component.translatable("mco.connect.success"));
        final String hostname = hostAndPort.getHost();
        final int port = hostAndPort.getPort();
        new Thread(this, "Realms-connect-task") { // from class: net.minecraft.realms.RealmsConnect.1
            final /* synthetic */ RealmsConnect this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                InetSocketAddress address = null;
                try {
                    address = new InetSocketAddress(hostname, port);
                    if (this.this$0.aborted) {
                        return;
                    }
                    this.this$0.connection = Connection.connectToServer(address, EventLoopGroupHolder.remote(minecraft.options.useNativeTransport()), minecraft.getDebugOverlay().getBandwidthLogger());
                    if (this.this$0.aborted) {
                        return;
                    }
                    ClientHandshakePacketListenerImpl clientHandshakePacketListener = new ClientHandshakePacketListenerImpl(this.this$0.connection, minecraft, server.toServerData(hostname), this.this$0.onlineScreen, false, null, status -> {
                    }, new LevelLoadTracker(), null);
                    if (server.isMinigameActive()) {
                        clientHandshakePacketListener.setMinigameName(server.minigameName);
                    }
                    if (this.this$0.aborted) {
                        return;
                    }
                    this.this$0.connection.initiateServerboundPlayConnection(ServerConnectionDetails.plain(address), clientHandshakePacketListener);
                    if (this.this$0.aborted) {
                        return;
                    }
                    this.this$0.connection.send(new ServerboundHelloPacket(minecraft.getUser().getName(), minecraft.getUser().getProfileId()));
                    minecraft.updateReportEnvironment(ReportEnvironment.realm(server));
                    minecraft.quickPlayLog().setWorldData(QuickPlayLog.Type.REALMS, String.valueOf(server.id), (String) Objects.requireNonNullElse(server.name, "unknown"));
                    minecraft.getDownloadedPackSource().configureForServerControl(this.this$0.connection, ServerPackManager.PackPromptStatus.ALLOWED);
                } catch (Exception e) {
                    minecraft.getDownloadedPackSource().cleanupAfterDisconnect();
                    if (this.this$0.aborted) {
                        return;
                    }
                    RealmsConnect.LOGGER.error("Couldn't connect to world", e);
                    String message = e.toString();
                    if (address != null) {
                        String filter = String.valueOf(address) + ":" + port;
                        message = message.replaceAll(filter, LocalTime.ROOT_LOCALE);
                    }
                    DisconnectedScreen screen = new DisconnectedScreen(this.this$0.onlineScreen, Component.translatable("mco.connect.failed"), Component.translatable("disconnect.genericReason", message), CommonComponents.GUI_BACK);
                    Minecraft minecraft2 = minecraft;
                    Minecraft minecraft3 = minecraft;
                    minecraft2.execute(() -> {
                        minecraft3.gui.setScreen(screen);
                    });
                }
            }
        }.start();
    }

    public void abort() {
        this.aborted = true;
        if (this.connection != null && this.connection.isConnected()) {
            this.connection.disconnect(Component.translatable("disconnect.genericReason"));
            this.connection.handleDisconnection();
        }
    }

    public void tick() {
        if (this.connection != null) {
            if (this.connection.isConnected()) {
                this.connection.tick();
            } else {
                this.connection.handleDisconnection();
            }
        }
    }
}
