package net.minecraft.client.multiplayer;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreens;
import net.minecraft.client.gui.screens.dialog.WaitingForResponseScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.core.Holder;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.QueryProperties;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundCustomReportDetailsPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundPostEffectsPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundServerLinksPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl.class */
public abstract class ClientCommonPacketListenerImpl implements ClientCommonPacketListener {
    private static final Component GENERIC_DISCONNECT_MESSAGE = Component.translatable("disconnect.lost");
    private static final Logger LOGGER = LogUtils.getLogger();
    protected final Minecraft minecraft;
    protected final Connection connection;
    protected final ServerData serverData;
    protected String serverBrand;
    protected final WorldSessionTelemetryManager telemetryManager;
    protected final Screen postDisconnectScreen;
    protected boolean isTransferring;
    private final List<DeferredPacket> deferredPackets = new ArrayList();
    protected final Map<Identifier, byte[]> serverCookies;
    protected Map<String, String> customReportDetails;
    private ServerLinks serverLinks;
    protected final Map<UUID, PlayerInfo> seenPlayers;
    protected boolean seenInsecureChatWarning;
    protected SuggestionBox commandSuggestions;

    protected abstract void handleCustomPayload(CustomPacketPayload payload);

    protected abstract DialogConnectionAccess createDialogAccess();

    /* JADX INFO: Access modifiers changed from: protected */
    public ClientCommonPacketListenerImpl(final Minecraft minecraft, final Connection connection, final CommonListenerCookie cookie) {
        this.minecraft = minecraft;
        this.connection = connection;
        this.serverData = cookie.serverData();
        this.serverBrand = cookie.serverBrand();
        this.telemetryManager = cookie.telemetryManager();
        this.postDisconnectScreen = cookie.postDisconnectScreen();
        this.serverCookies = cookie.serverCookies();
        this.customReportDetails = cookie.customReportDetails();
        this.serverLinks = cookie.serverLinks();
        this.seenPlayers = new HashMap(cookie.seenPlayers());
        this.seenInsecureChatWarning = cookie.seenInsecureChatWarning();
        this.commandSuggestions = cookie.commandSuggestions();
    }

    public ServerLinks serverLinks() {
        return this.serverLinks;
    }

    public SuggestionBox commandSuggestions() {
        return this.commandSuggestions;
    }

    @Override // net.minecraft.network.PacketProcessor.Handler
    public void onPacketError(final Packet<?> packet, final Exception cause) {
        LOGGER.error("Failed to handle packet {}, disconnecting", packet, cause);
        Optional<Path> report = storeDisconnectionReport(packet, cause);
        this.connection.disconnect(new DisconnectionDetails(Connection.PACKET_HANDLER_ERROR_DISCONNECT_REASON, report, this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map((v0) -> {
            return v0.link();
        })));
    }

    @Override // net.minecraft.network.PacketListener
    public DisconnectionDetails createDisconnectionInfo(final Component reason, final Throwable cause) {
        Optional<Path> report = storeDisconnectionReport(null, cause);
        return new DisconnectionDetails(reason, report, this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT).map((v0) -> {
            return v0.link();
        }));
    }

    private Optional<Path> storeDisconnectionReport(final Packet<?> packet, final Throwable cause) {
        CrashReport report = CrashReport.forThrowable(cause, "Packet handling error");
        PacketUtils.fillCrashReport(report, this, packet);
        Path debugDir = this.minecraft.gameDirectory.toPath().resolve("debug");
        Path reportFile = debugDir.resolve("disconnect-" + Util.getFilenameFormattedDateTime() + "-client.txt");
        Optional<ServerLinks.Entry> bugReportLink = this.serverLinks.findKnownType(ServerLinks.KnownLinkType.BUG_REPORT);
        List<String> extraComments = (List) bugReportLink.map(link -> {
            return List.of("Server bug reporting link: " + String.valueOf(link.link()));
        }).orElse(List.of());
        if (report.saveToFile(reportFile, ReportType.NETWORK_PROTOCOL_ERROR, extraComments)) {
            return Optional.of(reportFile);
        }
        return Optional.empty();
    }

    @Override // net.minecraft.network.PacketListener
    public boolean shouldHandleMessage(final Packet<?> packet) {
        if (super.shouldHandleMessage(packet)) {
            return true;
        }
        return this.isTransferring && ((packet instanceof ClientboundStoreCookiePacket) || (packet instanceof ClientboundTransferPacket));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleKeepAlive(final ClientboundKeepAlivePacket packet) {
        sendWhen(new ServerboundKeepAlivePacket(packet.getId()), () -> {
            return !RenderSystem.isFrozenAtPollEvents();
        }, Duration.ofMinutes(1L));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handlePing(final ClientboundPingPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        send(new ServerboundPongPacket(packet.getId()));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleCustomPayload(final ClientboundCustomPayloadPacket packet) {
        CustomPacketPayload payload = packet.payload();
        if (payload instanceof DiscardedPayload) {
            return;
        }
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (payload instanceof BrandPayload) {
            BrandPayload brand = (BrandPayload) payload;
            this.serverBrand = brand.brand();
            this.telemetryManager.onServerBrandReceived(brand.brand());
            return;
        }
        handleCustomPayload(payload);
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleResourcePackPush(final ClientboundResourcePackPushPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        UUID packId = packet.id();
        URL url = parseResourcePackUrl(packet.url());
        if (url == null) {
            this.connection.send(new ServerboundResourcePackPacket(packId, ServerboundResourcePackPacket.Action.INVALID_URL));
            return;
        }
        String hash = packet.hash();
        boolean required = packet.required();
        ServerData.ServerPackStatus serverPackStatus = this.serverData != null ? this.serverData.getResourcePackStatus() : ServerData.ServerPackStatus.PROMPT;
        if (serverPackStatus == ServerData.ServerPackStatus.PROMPT || (required && serverPackStatus == ServerData.ServerPackStatus.DISABLED)) {
            this.minecraft.gui.setScreen(addOrUpdatePackPrompt(packId, url, hash, required, packet.prompt().orElse(null)));
        } else {
            this.minecraft.getDownloadedPackSource().pushPack(packId, url, hash);
        }
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleResourcePackPop(final ClientboundResourcePackPopPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        packet.id().ifPresentOrElse(id -> {
            this.minecraft.getDownloadedPackSource().popPack(id);
        }, () -> {
            this.minecraft.getDownloadedPackSource().popAll();
        });
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handlePostEffects(final ClientboundPostEffectsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.minecraft.player == null) {
            throw new IllegalStateException("Cannot set player post effects before the player is created.");
        }
        this.minecraft.player.setActivePostEffects(packet.postEffects());
    }

    private static Component preparePackPrompt(final Component header, final Component prompt) {
        if (prompt == null) {
            return header;
        }
        return Component.translatable("multiplayer.texturePrompt.serverPrompt", header, prompt);
    }

    private static URL parseResourcePackUrl(final String urlString) {
        try {
            URL url = new URL(urlString);
            String protocol = url.getProtocol();
            if (!"http".equals(protocol)) {
                if (!"https".equals(protocol)) {
                    return null;
                }
            }
            return url;
        } catch (MalformedURLException e) {
            return null;
        }
    }

    @Override // net.minecraft.network.protocol.cookie.ClientCookiePacketListener
    public void handleRequestCookie(final ClientboundCookieRequestPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.connection.send(new ServerboundCookieResponsePacket(packet.key(), this.serverCookies.get(packet.key())));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleStoreCookie(final ClientboundStoreCookiePacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.serverCookies.put(packet.key(), packet.payload());
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleCustomReportDetails(final ClientboundCustomReportDetailsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.customReportDetails = packet.details();
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleServerLinks(final ClientboundServerLinksPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        List<ServerLinks.UntrustedEntry> untrustedEntries = packet.links();
        ImmutableList.Builder<ServerLinks.Entry> trustedEntries = ImmutableList.builderWithExpectedSize(untrustedEntries.size());
        for (ServerLinks.UntrustedEntry entry : untrustedEntries) {
            try {
                URI parsedLink = Util.parseAndValidateUntrustedUri(entry.link());
                trustedEntries.add(new ServerLinks.Entry(entry.type(), parsedLink));
            } catch (Exception e) {
                LOGGER.warn("Received invalid link for type {}:{}", new Object[]{entry.type(), entry.link(), e});
            }
        }
        this.serverLinks = new ServerLinks(trustedEntries.build());
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleShowDialog(final ClientboundShowDialogPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        showDialog(packet.dialog(), this.minecraft.gui.screen());
    }

    public void showDialog(final Holder<Dialog> dialog, final Screen activeScreen) {
        showDialog(dialog, createDialogAccess(), activeScreen);
    }

    protected void showDialog(final Holder<Dialog> dialog, final DialogConnectionAccess connectionAccess, final Screen activeScreen) {
        Screen previousScreen;
        Screen screen;
        if (activeScreen instanceof DialogScreen.WarningScreen) {
            DialogScreen.WarningScreen existingWarningScreen = (DialogScreen.WarningScreen) activeScreen;
            Screen hiddenScreen = existingWarningScreen.returnScreen();
            if (hiddenScreen instanceof DialogScreen) {
                DialogScreen<?> hiddenDialog = (DialogScreen) hiddenScreen;
                screen = hiddenDialog.previousScreen();
            } else {
                screen = hiddenScreen;
            }
            Screen previousScreen2 = screen;
            DialogScreen<?> newDialogScreen = DialogScreens.createFromData(dialog.value(), previousScreen2, connectionAccess);
            if (newDialogScreen != null) {
                existingWarningScreen.updateReturnScreen(newDialogScreen);
                return;
            } else {
                LOGGER.warn("Failed to show dialog for data {}", dialog);
                return;
            }
        }
        if (activeScreen instanceof DialogScreen) {
            DialogScreen<?> existingDialog = (DialogScreen) activeScreen;
            previousScreen = existingDialog.previousScreen();
        } else if (activeScreen instanceof WaitingForResponseScreen) {
            WaitingForResponseScreen waitScreen = (WaitingForResponseScreen) activeScreen;
            previousScreen = waitScreen.previousScreen();
        } else {
            previousScreen = activeScreen;
        }
        Screen screen2 = DialogScreens.createFromData(dialog.value(), previousScreen, connectionAccess);
        if (screen2 != null) {
            this.minecraft.gui.setScreen(screen2);
        } else {
            LOGGER.warn("Failed to show dialog for data {}", dialog);
        }
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleClearDialog(final ClientboundClearDialogPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        clearDialog();
    }

    public void clearDialog() {
        Screen screen = this.minecraft.gui.screen();
        if (!(screen instanceof DialogScreen.WarningScreen)) {
            Screen screen2 = this.minecraft.gui.screen();
            if (screen2 instanceof DialogScreen) {
                DialogScreen<?> dialog = (DialogScreen) screen2;
                this.minecraft.gui.setScreen(dialog.previousScreen());
                return;
            }
            return;
        }
        DialogScreen.WarningScreen existingWarningScreen = (DialogScreen.WarningScreen) screen;
        Screen currentReturnScreen = existingWarningScreen.returnScreen();
        if (currentReturnScreen instanceof DialogScreen) {
            DialogScreen<?> dialogScreen = (DialogScreen) currentReturnScreen;
            existingWarningScreen.updateReturnScreen(dialogScreen.previousScreen());
        }
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleTransfer(final ClientboundTransferPacket packet) {
        this.isTransferring = true;
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        if (this.serverData == null) {
            throw new IllegalStateException("Cannot transfer to server from singleplayer");
        }
        this.connection.disconnect(Component.translatable("disconnect.transfer"));
        this.connection.setReadOnly();
        this.connection.handleDisconnection();
        ServerAddress address = new ServerAddress(packet.host(), packet.port(), QueryProperties.fromMap(packet.properties()));
        ConnectScreen.startConnecting((Screen) Objects.requireNonNullElseGet(this.postDisconnectScreen, TitleScreen::new), this.minecraft, address, this.serverData, false, new TransferState(this.serverCookies, this.seenPlayers, this.seenInsecureChatWarning));
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleCommands(final ClientboundCommandsPacket packet) {
        PacketUtils.ensureRunningOnSameThread(packet, this, this.minecraft.packetProcessor());
        this.commandSuggestions = SuggestionBox.fromPacket(packet);
    }

    @Override // net.minecraft.network.protocol.common.ClientCommonPacketListener
    public void handleDisconnect(final ClientboundDisconnectPacket packet) {
        this.connection.disconnect(packet.reason());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void sendDeferredPackets() {
        Iterator<DeferredPacket> iterator = this.deferredPackets.iterator();
        while (iterator.hasNext()) {
            DeferredPacket deferredPacket = iterator.next();
            if (deferredPacket.sendCondition().getAsBoolean()) {
                send(deferredPacket.packet);
                iterator.remove();
            } else if (deferredPacket.expirationTime() <= Util.getMillis()) {
                iterator.remove();
            }
        }
    }

    public void send(final Packet<?> packet) {
        this.connection.send(packet);
    }

    @Override // net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
        this.telemetryManager.onDisconnect();
        this.minecraft.disconnect(createDisconnectScreen(details), this.isTransferring);
        LOGGER.warn("Client disconnected with reason: {}", details.reason().getString());
    }

    @Override // net.minecraft.network.PacketListener
    public void fillListenerSpecificCrashDetails(final CrashReport report, final CrashReportCategory connectionDetails) {
        connectionDetails.setDetail("Is Local", () -> {
            return String.valueOf(this.connection.isMemoryConnection());
        });
        connectionDetails.setDetail("Server type", () -> {
            return this.serverData != null ? this.serverData.type().toString() : "<none>";
        });
        connectionDetails.setDetail("Server brand", () -> {
            return this.serverBrand;
        });
        if (!this.customReportDetails.isEmpty()) {
            CrashReportCategory serverDetailsCategory = report.addCategory("Custom Server Details");
            Map<String, String> map = this.customReportDetails;
            Objects.requireNonNull(serverDetailsCategory);
            map.forEach((v1, v2) -> {
                r1.setDetail(v1, v2);
            });
        }
    }

    protected Screen createDisconnectScreen(final DisconnectionDetails details) {
        Screen callbackScreen = (Screen) Objects.requireNonNullElseGet(this.postDisconnectScreen, () -> {
            return this.serverData != null ? new JoinMultiplayerScreen(new TitleScreen()) : new TitleScreen();
        });
        if (this.serverData != null && this.serverData.isRealm()) {
            return new DisconnectedScreen(callbackScreen, GENERIC_DISCONNECT_MESSAGE, details, CommonComponents.GUI_BACK);
        }
        return new DisconnectedScreen(callbackScreen, GENERIC_DISCONNECT_MESSAGE, details);
    }

    public String serverBrand() {
        return this.serverBrand;
    }

    private void sendWhen(final Packet<? extends ServerboundPacketListener> packet, final BooleanSupplier condition, final Duration expireAfterDuration) {
        if (condition.getAsBoolean()) {
            send(packet);
        } else {
            this.deferredPackets.add(new DeferredPacket(packet, condition, Util.getMillis() + expireAfterDuration.toMillis()));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl$DeferredPacket.class */
    public static final class DeferredPacket extends Record {
        private final Packet<? extends ServerboundPacketListener> packet;
        private final BooleanSupplier sendCondition;
        private final long expirationTime;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.DeferredPacket.equals(java.lang.Object):boolean");
        }

        private DeferredPacket(Packet<? extends ServerboundPacketListener> packet, BooleanSupplier sendCondition, long expirationTime) {
            this.packet = packet;
            this.sendCondition = sendCondition;
            this.expirationTime = expirationTime;
        }

        public Packet<? extends ServerboundPacketListener> packet() {
            return this.packet;
        }

        public BooleanSupplier sendCondition() {
            return this.sendCondition;
        }

        public long expirationTime() {
            return this.expirationTime;
        }
    }

    private Screen addOrUpdatePackPrompt(final UUID packId, final URL url, final String hash, final boolean required, final Component prompt) {
        Screen currentScreen = this.minecraft.gui.screen();
        if (currentScreen instanceof PackConfirmScreen) {
            PackConfirmScreen promptScreen = (PackConfirmScreen) currentScreen;
            return promptScreen.update(this.minecraft, packId, url, hash, required, prompt);
        }
        return new PackConfirmScreen(this, this.minecraft, currentScreen, List.of(new PackConfirmScreen.PendingRequest(packId, url, hash)), required, prompt);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl$PackConfirmScreen.class */
    public class PackConfirmScreen extends ConfirmScreen {
        private final List<PendingRequest> requests;
        private final Screen parentScreen;
        final /* synthetic */ ClientCommonPacketListenerImpl this$0;

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl$PackConfirmScreen$PendingRequest.class */
        public static final class PendingRequest extends Record {
            private final UUID id;
            private final URL url;
            private final String hash;

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.toString():java.lang.String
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.toString():java.lang.String");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.hashCode():int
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.hashCode():int");
            }

            /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.equals(java.lang.Object):boolean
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
                	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl.PackConfirmScreen.PendingRequest.equals(java.lang.Object):boolean");
            }

            private PendingRequest(UUID id, URL url, String hash) {
                this.id = id;
                this.url = url;
                this.hash = hash;
            }

            public UUID id() {
                return this.id;
            }

            public URL url() {
                return this.url;
            }

            public String hash() {
                return this.hash;
            }
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private PackConfirmScreen(final ClientCommonPacketListenerImpl this$0, final Minecraft minecraft, final Screen parentScreen, final List<PendingRequest> requests, final boolean required, final Component prompt) {
            super(result -> {
                minecraft.gui.setScreen(parentScreen);
                DownloadedPackSource packSource = minecraft.getDownloadedPackSource();
                if (result) {
                    if (this$0.serverData != null) {
                        this$0.serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
                    }
                    packSource.allowServerPacks();
                } else {
                    packSource.rejectServerPacks();
                    if (required) {
                        this$0.connection.disconnect(Component.translatable("multiplayer.requiredTexturePrompt.disconnect"));
                    } else if (this$0.serverData != null) {
                        this$0.serverData.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
                    }
                }
                Iterator i$ = requests.iterator();
                while (i$.hasNext()) {
                    PendingRequest request = (PendingRequest) i$.next();
                    packSource.pushPack(request.id, request.url, request.hash);
                }
                if (this$0.serverData != null) {
                    ServerList.saveSingleServer(this$0.serverData);
                }
            }, required ? Component.translatable("multiplayer.requiredTexturePrompt.line1") : Component.translatable("multiplayer.texturePrompt.line1"), ClientCommonPacketListenerImpl.preparePackPrompt(required ? Component.translatable("multiplayer.requiredTexturePrompt.line2").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD) : Component.translatable("multiplayer.texturePrompt.line2"), prompt), required ? CommonComponents.GUI_PROCEED : CommonComponents.GUI_YES, required ? CommonComponents.GUI_DISCONNECT : CommonComponents.GUI_NO);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.requests = requests;
            this.parentScreen = parentScreen;
        }

        public PackConfirmScreen update(final Minecraft minecraft, final UUID id, final URL url, final String hash, final boolean required, final Component prompt) {
            return new PackConfirmScreen(this.this$0, minecraft, this.parentScreen, ImmutableList.builderWithExpectedSize(this.requests.size() + 1).addAll(this.requests).add(new PendingRequest(id, url, hash)).build(), required, prompt);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientCommonPacketListenerImpl$CommonDialogAccess.class */
    public abstract class CommonDialogAccess implements DialogConnectionAccess {
        final /* synthetic */ ClientCommonPacketListenerImpl this$0;

        /* JADX INFO: Access modifiers changed from: protected */
        public CommonDialogAccess(final ClientCommonPacketListenerImpl this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.screens.dialog.DialogConnectionAccess
        public void disconnect(final Component message) {
            this.this$0.connection.disconnect(message);
            this.this$0.connection.handleDisconnection();
        }

        @Override // net.minecraft.client.gui.screens.dialog.DialogConnectionAccess
        public void openDialog(final Holder<Dialog> dialog, final Screen activeScreen) {
            this.this$0.showDialog(dialog, this, activeScreen);
        }

        @Override // net.minecraft.client.gui.screens.dialog.DialogConnectionAccess
        public void sendCustomAction(final Identifier id, final Optional<Tag> payload) {
            this.this$0.send(new ServerboundCustomClickActionPacket(id, payload));
        }

        @Override // net.minecraft.client.gui.screens.dialog.DialogConnectionAccess
        public ServerLinks serverLinks() {
            return this.this$0.serverLinks();
        }
    }
}
