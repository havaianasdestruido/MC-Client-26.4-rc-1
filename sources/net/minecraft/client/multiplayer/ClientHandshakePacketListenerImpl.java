package net.minecraft.client.multiplayer;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.ForcedUsernameChangeException;
import com.mojang.authlib.exceptions.InsufficientPrivilegesException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.exceptions.UserBannedException;
import com.mojang.logging.LogUtils;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.ModListPayload;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundApplyOptionsPacket;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundKeyPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ClientboundSetupCompressionPacket;
import net.minecraft.network.protocol.login.ConnectionOptionsPacket;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.login.ServerboundOptionsAppliedPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.CryptException;
import net.minecraft.util.crypto.PublicPeerInfo;
import net.minecraft.util.crypto.SessionKeyExchange;
import net.minecraft.util.crypto.SessionKeys;
import net.minecraft.util.crypto.StreamCryptoUtils;
import net.minecraft.world.flag.FeatureFlags;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientHandshakePacketListenerImpl.class */
public class ClientHandshakePacketListenerImpl implements ClientLoginPacketListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final ServerData serverData;
    private final Screen parent;
    private final Consumer<Component> updateStatus;
    private final Connection connection;
    private final boolean newWorld;
    private final Duration worldLoadDuration;
    private String minigameName;
    private final LevelLoadTracker levelLoadTracker;
    private final Map<Identifier, byte[]> cookies;
    private final boolean wasTransferredTo;
    private final Map<UUID, PlayerInfo> seenPlayers;
    private final boolean seenInsecureChatWarning;
    private SessionKeys pendingSessionKeys;
    private StreamCryptoUtils.IVPair pendingIvSeeds;
    private int pendingCompressionThreshold;
    private final AtomicReference<State> state = new AtomicReference<>(State.CONNECTING);

    public ClientHandshakePacketListenerImpl(final Connection connection, final Minecraft minecraft, final ServerData serverData, final Screen parent, final boolean newWorld, final Duration worldLoadDuration, final Consumer<Component> updateStatus, final LevelLoadTracker levelLoadTracker, final TransferState transferState) {
        this.connection = connection;
        this.minecraft = minecraft;
        this.serverData = serverData;
        this.parent = parent;
        this.updateStatus = updateStatus;
        this.newWorld = newWorld;
        this.worldLoadDuration = worldLoadDuration;
        this.levelLoadTracker = levelLoadTracker;
        this.cookies = transferState != null ? new HashMap(transferState.cookies()) : new HashMap();
        this.seenPlayers = transferState != null ? transferState.seenPlayers() : Map.of();
        this.seenInsecureChatWarning = transferState != null ? transferState.seenInsecureChatWarning() : false;
        this.wasTransferredTo = transferState != null;
    }

    private void switchState(final State toState) {
        State newState = this.state.updateAndGet(lastState -> {
            if (!toState.fromStates.contains(lastState)) {
                throw new IllegalStateException("Tried to switch to " + String.valueOf(toState) + " from " + String.valueOf(lastState) + ", but expected one of " + String.valueOf(toState.fromStates));
            }
            return toState;
        });
        this.updateStatus.accept(newState.message);
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleKey(final ClientboundKeyPacket packet) {
        switchState(State.AUTHORIZING);
        try {
            String clientName = this.minecraft.getUser().getName();
            int protocolVersion = SharedConstants.getCurrentVersion().protocolVersion();
            SessionKeyExchange sessionKeyExchange = SessionKeyExchange.createClientSide(clientName, protocolVersion, packet.salt(), packet.shouldAuthenticate());
            PublicPeerInfo serverInfo = new PublicPeerInfo(packet.serverKey(), packet.serverId());
            SessionKeys sessionKeys = sessionKeyExchange.createSessionKeys(serverInfo);
            byte[] signature = sessionKeys.computeIntegrityDigest();
            this.pendingIvSeeds = new StreamCryptoUtils.IVGenerator(signature).generatePair();
            if (packet.shouldAuthenticate()) {
                Util.ioPool().execute(() -> {
                    Component error = authenticateServer(sessionKeys.computeKeysAuthenticationDigest());
                    if (error != null) {
                        if (this.serverData != null && this.serverData.isLan()) {
                            LOGGER.warn("Authentication failed: {}", error.getString());
                        } else {
                            this.connection.disconnect(error);
                            return;
                        }
                    }
                    sendKeys(sessionKeys, signature);
                });
            } else {
                sendKeys(sessionKeys, signature);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Protocol error", e);
        }
    }

    private void sendKeys(final SessionKeys sessionKeys, final byte[] signature) {
        this.pendingSessionKeys = sessionKeys;
        switchState(State.ENCRYPTING);
        PublicPeerInfo clientPeerInfo = sessionKeys.peerInfo(SessionKeyExchange.DEFAULT_CLIENT_SIDE);
        this.connection.send(new ServerboundKeyPacket(clientPeerInfo.publicKey(), signature));
    }

    private Component authenticateServer(final String digest) {
        try {
            this.minecraft.services().sessionService().joinServer(this.minecraft.getUser().getProfileId(), this.minecraft.getUser().getAccessToken(), digest);
            return null;
        } catch (AuthenticationException e) {
            return Component.translatable("disconnect.loginFailedInfo", e.getMessage());
        } catch (UserBannedException | ForcedUsernameChangeException e2) {
            return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.userBanned"));
        } catch (InvalidCredentialsException e3) {
            return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.invalidSession"));
        } catch (InsufficientPrivilegesException e4) {
            return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.insufficientPrivileges"));
        } catch (AuthenticationUnavailableException e5) {
            return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.serversUnavailable"));
        }
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleLoginFinished(final ClientboundLoginFinishedPacket packet) {
        switchState(State.JOINING);
        GameProfile localGameProfile = packet.gameProfile();
        this.connection.setupInboundProtocol(ConfigurationProtocols.CLIENTBOUND, new ClientConfigurationPacketListenerImpl(this.minecraft, this.connection, new CommonListenerCookie(this.levelLoadTracker, localGameProfile, this.minecraft.getTelemetryManager().createWorldSessionManager(this.newWorld, this.worldLoadDuration, this.minigameName, packet.sessionId()), ClientRegistryLayer.createRegistryAccess().compositeAccess(), FeatureFlags.DEFAULT_FLAGS, null, this.serverData, this.parent, this.cookies, null, Map.of(), ServerLinks.EMPTY, this.seenPlayers, false, SuggestionBox.EMPTY)));
        applyConnectionOptions(packet.options(), ServerboundLoginAcknowledgedPacket.INSTANCE);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.SERVERBOUND);
        this.connection.send(new ServerboundCustomPayloadPacket(new BrandPayload(ClientBrandRetriever.getClientModName())));
        this.connection.send(new ServerboundCustomPayloadPacket(ModListPayload.createClient()));
        this.connection.send(new ServerboundClientInformationPacket(this.minecraft.options.buildPlayerInformation()));
    }

    @Override // net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
        Component title = this.wasTransferredTo ? CommonComponents.TRANSFER_CONNECT_FAILED : CommonComponents.CONNECT_FAILED;
        if (this.serverData != null && this.serverData.isRealm()) {
            this.minecraft.gui.setScreen(new DisconnectedScreen(this.parent, title, details.reason(), CommonComponents.GUI_BACK));
        } else {
            this.minecraft.gui.setScreen(new DisconnectedScreen(this.parent, title, details));
        }
    }

    @Override // net.minecraft.network.PacketListener
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleDisconnect(final ClientboundLoginDisconnectPacket packet) {
        this.connection.disconnect(packet.reason());
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleCompression(final ClientboundSetupCompressionPacket packet) {
        this.pendingCompressionThreshold = packet.compressionThreshold();
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleCustomQuery(final ClientboundCustomQueryPacket packet) {
        this.updateStatus.accept(Component.translatable("connect.negotiating"));
        this.connection.send(new ServerboundCustomQueryAnswerPacket(packet.transactionId(), null));
    }

    public void setMinigameName(final String minigameName) {
        this.minigameName = minigameName;
    }

    @Override // net.minecraft.network.protocol.cookie.ClientCookiePacketListener
    public void handleRequestCookie(final ClientboundCookieRequestPacket packet) {
        this.connection.send(new ServerboundCookieResponsePacket(packet.key(), this.cookies.get(packet.key())));
    }

    @Override // net.minecraft.network.protocol.login.ClientLoginPacketListener
    public void handleEnableOptions(final ClientboundApplyOptionsPacket packet) {
        applyConnectionOptions(packet.options(), ServerboundOptionsAppliedPacket.INSTANCE);
    }

    private void applyConnectionOptions(final byte options, final Packet<? extends ServerLoginPacketListener> response) {
        applyInboundConnectionOptions(options);
        this.connection.send(response);
        applyOutboundConnectionOptions(options);
        if (ConnectionOptionsPacket.isEncryption(options)) {
            this.pendingSessionKeys = null;
        }
    }

    private void applyInboundConnectionOptions(final byte options) {
        if (ConnectionOptionsPacket.isEncryption(options)) {
            SessionKeys sessionKeys = (SessionKeys) Objects.requireNonNull(this.pendingSessionKeys, "Key not initialized");
            SecretKey secretKey = sessionKeys.inboundStreamKey(SessionKeyExchange.DEFAULT_CLIENT_SIDE);
            IvParameterSpec ivs = ((StreamCryptoUtils.IVPair) Objects.requireNonNull(this.pendingIvSeeds)).serverToClient();
            try {
                this.connection.setInboundEncryptionKey(StreamCryptoUtils.getCipher(2, secretKey, ivs));
            } catch (CryptException e) {
                throw new IllegalStateException("Failed to setup inbound key", e);
            }
        }
        if (ConnectionOptionsPacket.isCompression(options)) {
            this.connection.setupInboundCompression(this.pendingCompressionThreshold, false);
        }
    }

    private void applyOutboundConnectionOptions(final byte options) {
        if (ConnectionOptionsPacket.isEncryption(options)) {
            SessionKeys sessionKeys = (SessionKeys) Objects.requireNonNull(this.pendingSessionKeys, "Key not initialized");
            SecretKey secretKey = sessionKeys.outboundStreamKey(SessionKeyExchange.DEFAULT_CLIENT_SIDE);
            IvParameterSpec ivs = ((StreamCryptoUtils.IVPair) Objects.requireNonNull(this.pendingIvSeeds)).clientToServer();
            try {
                this.connection.setOutboundEncryptionKey(StreamCryptoUtils.getCipher(1, secretKey, ivs));
            } catch (CryptException e) {
                throw new IllegalStateException("Failed to setup outbound key", e);
            }
        }
        if (ConnectionOptionsPacket.isCompression(options)) {
            this.connection.setupOutboundCompression(this.pendingCompressionThreshold);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientHandshakePacketListenerImpl$State.class */
    public enum State {
        CONNECTING(Component.translatable("connect.connecting"), Set.of()),
        AUTHORIZING(Component.translatable("connect.authorizing"), Set.of(CONNECTING)),
        ENCRYPTING(Component.translatable("connect.encrypting"), Set.of(AUTHORIZING)),
        JOINING(Component.translatable("connect.joining"), Set.of(ENCRYPTING, CONNECTING));
        
        private final Component message;
        private final Set<State> fromStates;

        State(final Component message, final Set fromStates) {
            this.message = message;
            this.fromStates = fromStates;
        }
    }

    @Override // net.minecraft.network.PacketListener
    public void fillListenerSpecificCrashDetails(final CrashReport report, final CrashReportCategory connectionDetails) {
        connectionDetails.setDetail("Server type", () -> {
            return this.serverData != null ? this.serverData.type().toString() : "<unknown>";
        });
        connectionDetails.setDetail("Login phase", () -> {
            return this.state.get().toString();
        });
        connectionDetails.setDetail("Is Local", () -> {
            return String.valueOf(this.connection.isMemoryConnection());
        });
    }
}
