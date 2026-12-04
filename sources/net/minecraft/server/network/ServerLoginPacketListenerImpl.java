package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.logging.LogUtils;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.security.MessageDigest;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientboundApplyOptionsPacket;
import net.minecraft.network.protocol.login.ClientboundKeyPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ClientboundSetupCompressionPacket;
import net.minecraft.network.protocol.login.ConnectionOptionsPacket;
import net.minecraft.network.protocol.login.ServerLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.login.ServerboundOptionsAppliedPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.notifications.ServerActivityMonitor;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.StringUtil;
import net.minecraft.util.crypto.CryptException;
import net.minecraft.util.crypto.PublicPeerInfo;
import net.minecraft.util.crypto.SessionCommonInfo;
import net.minecraft.util.crypto.SessionKeyExchange;
import net.minecraft.util.crypto.SessionKeys;
import net.minecraft.util.crypto.StreamCryptoUtils;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerLoginPacketListenerImpl.class */
public class ServerLoginPacketListenerImpl implements ServerLoginPacketListener, TickablePacketListener {
    private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_TICKS_BEFORE_LOGIN = 600;
    private static final String PROTOCOL_ERROR_MESSAGE = "Protocol error";
    public static final boolean SHOULD_AUTHENTICATE = true;
    private static final String SERVER_NAME = "server";
    private final MinecraftServer server;
    private final Connection connection;
    private final ServerActivityMonitor serverActivityMonitor;
    private volatile State state = State.HELLO;
    private int tick;
    private String requestedUsername;
    private GameProfile resolvedUserProfile;
    private final boolean transferred;
    private final OptionalInt requestedCompressionThreshold;
    private SessionKeyExchange sessionKeyExchange;
    private SessionKeys pendingSessionKeys;
    private StreamCryptoUtils.IVPair pendingIvSeeds;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerLoginPacketListenerImpl$State.class */
    public enum State {
        HELLO,
        KEY,
        AUTHENTICATING,
        APPLYING_ENCRYPTION,
        NEGOTIATING,
        VERIFYING,
        WAITING_FOR_DUPE_DISCONNECT,
        PROTOCOL_SWITCHING,
        ACCEPTED
    }

    public ServerLoginPacketListenerImpl(final MinecraftServer server, final Connection connection, final boolean transferred) {
        this.server = server;
        this.connection = connection;
        this.serverActivityMonitor = this.server.getServerActivityMonitor();
        this.transferred = transferred;
        int compressionThreshold = this.server.getCompressionThreshold();
        this.requestedCompressionThreshold = (connection.isMemoryConnection() || compressionThreshold < 0) ? OptionalInt.empty() : OptionalInt.of(compressionThreshold);
    }

    @Override // net.minecraft.network.TickablePacketListener
    public void tick() {
        if (this.state == State.VERIFYING) {
            verifyLoginAndFinishConnectionSetup((GameProfile) Objects.requireNonNull(this.resolvedUserProfile));
        }
        if (this.state == State.WAITING_FOR_DUPE_DISCONNECT && !isPlayerAlreadyInWorld((GameProfile) Objects.requireNonNull(this.resolvedUserProfile))) {
            finishLoginAndWaitForClient(this.resolvedUserProfile);
        }
        int i = this.tick;
        this.tick = i + 1;
        if (i == 600) {
            disconnect(Component.translatable("multiplayer.disconnect.slow_login"));
        }
    }

    @Override // net.minecraft.network.PacketListener
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }

    public void disconnect(final Component component) {
        try {
            LOGGER.info("Disconnecting {}: {}", getUserName(), component.getString());
            this.connection.send(new ClientboundLoginDisconnectPacket(component));
            this.connection.disconnect(component);
        } catch (Exception e) {
            LOGGER.error("Error whilst disconnecting player", e);
        }
    }

    private boolean isPlayerAlreadyInWorld(final GameProfile gameProfile) {
        return this.server.getPlayerList().getPlayer(gameProfile.id()) != null;
    }

    @Override // net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
        LOGGER.info("{} lost connection: {}", getUserName(), details.reason().getString());
    }

    public String getUserName() {
        String loggableAddress = this.connection.getLoggableAddress(this.server.logIPs());
        if (this.requestedUsername != null) {
            return this.requestedUsername + " (" + loggableAddress + ")";
        }
        return loggableAddress;
    }

    @Override // net.minecraft.network.protocol.login.ServerLoginPacketListener
    public void handleHello(final ServerboundHelloPacket packet) {
        Validate.validState(this.state == State.HELLO, "Unexpected hello packet", new Object[0]);
        Validate.validState(StringUtil.isValidPlayerName(packet.name()), "Invalid characters in username", new Object[0]);
        this.requestedUsername = packet.name();
        GameProfile singleplayerProfile = this.server.getSingleplayerProfile();
        if (singleplayerProfile != null && this.requestedUsername.equalsIgnoreCase(singleplayerProfile.name())) {
            startOfflineClientVerification(singleplayerProfile);
        } else if (this.server.usesAuthentication() && !this.connection.isMemoryConnection()) {
            int protocolVersion = SharedConstants.getCurrentVersion().protocolVersion();
            SessionKeyExchange.ServerSideFactory infoFactory = this.server.connectionPeerFactory();
            this.sessionKeyExchange = infoFactory.createServerSide(this.connection.channelId(), SERVER_NAME, protocolVersion, true);
            this.state = State.KEY;
            SessionCommonInfo commonInfo = this.sessionKeyExchange.commonInfo();
            this.connection.send(new ClientboundKeyPacket(commonInfo.salt(), SERVER_NAME, this.sessionKeyExchange.publicKey(), commonInfo.authenticationRequested()));
        } else {
            startOfflineClientVerification(UUIDUtil.createOfflineProfile(this.requestedUsername));
        }
    }

    private void startOfflineClientVerification(final GameProfile profile) {
        this.resolvedUserProfile = profile;
        this.state = State.VERIFYING;
    }

    private void verifyLoginAndFinishConnectionSetup(final GameProfile profile) {
        PlayerList playerList = this.server.getPlayerList();
        Component error = playerList.canPlayerLogin(this.connection.getRemoteAddress(), new NameAndId(profile));
        if (error != null) {
            disconnect(error);
            return;
        }
        if (this.requestedCompressionThreshold.isPresent()) {
            this.connection.send(new ClientboundSetupCompressionPacket(this.requestedCompressionThreshold.getAsInt()));
        }
        boolean waitForDisconnection = playerList.disconnectAllPlayersWithProfile(profile.id());
        if (waitForDisconnection) {
            this.state = State.WAITING_FOR_DUPE_DISCONNECT;
        } else {
            finishLoginAndWaitForClient(profile);
        }
    }

    private void finishLoginAndWaitForClient(final GameProfile gameProfile) {
        byte optionsToEnable = loginFinishedPacketEnableOptions();
        this.state = State.PROTOCOL_SWITCHING;
        this.connection.send(new ClientboundLoginFinishedPacket(gameProfile, this.server.getConnection().getSessionId(), optionsToEnable));
    }

    private byte loginFinishedPacketEnableOptions() {
        return this.requestedCompressionThreshold.isPresent() ? (byte) 2 : (byte) 0;
    }

    @Override // net.minecraft.network.protocol.login.ServerLoginPacketListener
    public void handleKey(final ServerboundKeyPacket packet) {
        Validate.validState(this.state == State.KEY, "Unexpected key packet", new Object[0]);
        final String clientName = (String) Objects.requireNonNull(this.requestedUsername, "Player name not initialized");
        try {
            try {
                PublicPeerInfo clientInfo = new PublicPeerInfo(packet.clientKey(), clientName);
                final SessionKeys sessionKeys = ((SessionKeyExchange) Objects.requireNonNull(this.sessionKeyExchange, "Not in key negotiation")).createSessionKeys(clientInfo);
                byte[] computedSignature = sessionKeys.computeIntegrityDigest();
                if (!MessageDigest.isEqual(computedSignature, packet.signature())) {
                    LOGGER.warn("Signature mismatch, potential tampering detected!");
                    throw new IllegalStateException();
                }
                this.pendingIvSeeds = new StreamCryptoUtils.IVGenerator(computedSignature).generatePair();
                this.state = State.AUTHENTICATING;
                this.sessionKeyExchange = null;
                Thread thread = new Thread(this, "User Authenticator #" + UNIQUE_THREAD_ID.incrementAndGet()) { // from class: net.minecraft.server.network.ServerLoginPacketListenerImpl.1
                    final /* synthetic */ ServerLoginPacketListenerImpl this$0;

                    {
                        Objects.requireNonNull(this);
                        this.this$0 = this;
                    }

                    @Override // java.lang.Thread, java.lang.Runnable
                    public void run() {
                        try {
                            ProfileResult result = this.this$0.server.services().sessionService().hasJoinedServer(clientName, sessionKeys.computeKeysAuthenticationDigest(), getAddress());
                            if (result != null) {
                                GameProfile profile = result.profile();
                                ServerLoginPacketListenerImpl.LOGGER.info("UUID of player {} is {}", profile.name(), profile.id());
                                this.this$0.serverActivityMonitor.reportLoginActivity();
                                this.this$0.applyConnectionEncryption(profile, sessionKeys);
                            } else if (this.this$0.server.isSingleplayer()) {
                                ServerLoginPacketListenerImpl.LOGGER.warn("Failed to verify username but will let them in anyway!");
                                this.this$0.applyConnectionEncryption(UUIDUtil.createOfflineProfile(clientName), sessionKeys);
                            } else {
                                this.this$0.disconnect(Component.translatable("multiplayer.disconnect.unverified_username"));
                                ServerLoginPacketListenerImpl.LOGGER.error("Username '{}' tried to join with an invalid session", clientName);
                            }
                        } catch (AuthenticationUnavailableException e) {
                            if (this.this$0.server.isSingleplayer()) {
                                ServerLoginPacketListenerImpl.LOGGER.warn("Authentication servers are down but will let them in anyway!");
                                this.this$0.applyConnectionEncryption(UUIDUtil.createOfflineProfile(clientName), sessionKeys);
                                return;
                            }
                            this.this$0.disconnect(Component.translatable("multiplayer.disconnect.authservers_down"));
                            ServerLoginPacketListenerImpl.LOGGER.error("Couldn't verify username because servers are unavailable");
                        }
                    }

                    private InetAddress getAddress() {
                        SocketAddress remoteAddress = this.this$0.connection.getRemoteAddress();
                        if (this.this$0.server.getPreventProxyConnections() && (remoteAddress instanceof InetSocketAddress)) {
                            InetSocketAddress inetSocketAddress = (InetSocketAddress) remoteAddress;
                            return inetSocketAddress.getAddress();
                        }
                        return null;
                    }
                };
                thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
                thread.start();
            } catch (Exception e) {
                throw new IllegalStateException(PROTOCOL_ERROR_MESSAGE, e);
            }
        } catch (Throwable th) {
            this.sessionKeyExchange = null;
            throw th;
        }
    }

    private void applyConnectionEncryption(final GameProfile authenticatedGameProfile, final SessionKeys secretKey) {
        this.resolvedUserProfile = authenticatedGameProfile;
        this.pendingSessionKeys = secretKey;
        this.state = State.APPLYING_ENCRYPTION;
        this.connection.send(new ClientboundApplyOptionsPacket((byte) 1));
    }

    @Override // net.minecraft.network.protocol.login.ServerLoginPacketListener
    public void handleOptionsEnabled(final ServerboundOptionsAppliedPacket packet) {
        Validate.validState(this.state == State.APPLYING_ENCRYPTION, "Unexpected acknowledgement packet", new Object[0]);
        applyConnectionOptions((byte) 1);
        this.state = State.VERIFYING;
    }

    private void applyConnectionOptions(final byte options) {
        if (ConnectionOptionsPacket.isEncryption(options)) {
            SessionKeys sessionKeys = (SessionKeys) Objects.requireNonNull(this.pendingSessionKeys, "Key not initialized");
            this.pendingSessionKeys = null;
            SecretKey inboundKey = sessionKeys.inboundStreamKey(SessionKeyExchange.DEFAULT_SERVER_SIDE);
            SecretKey outboundKey = sessionKeys.outboundStreamKey(SessionKeyExchange.DEFAULT_SERVER_SIDE);
            StreamCryptoUtils.IVPair ivs = (StreamCryptoUtils.IVPair) Objects.requireNonNull(this.pendingIvSeeds);
            try {
                Cipher decryptCipher = StreamCryptoUtils.getCipher(2, inboundKey, ivs.clientToServer());
                Cipher encryptCipher = StreamCryptoUtils.getCipher(1, outboundKey, ivs.serverToClient());
                this.connection.setEncryptionKey(decryptCipher, encryptCipher);
            } catch (CryptException e) {
                throw new IllegalStateException(PROTOCOL_ERROR_MESSAGE, e);
            }
        }
        if (ConnectionOptionsPacket.isCompression(options)) {
            if (this.requestedCompressionThreshold.isEmpty()) {
                throw new IllegalStateException("Compression options not initialized");
            }
            this.connection.setupCompression(this.requestedCompressionThreshold.getAsInt(), true);
        }
    }

    @Override // net.minecraft.network.protocol.login.ServerLoginPacketListener
    public void handleCustomQueryPacket(final ServerboundCustomQueryAnswerPacket packet) {
        disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
    }

    @Override // net.minecraft.network.protocol.login.ServerLoginPacketListener
    public void handleLoginAcknowledgement(final ServerboundLoginAcknowledgedPacket packet) {
        applyConnectionOptions(loginFinishedPacketEnableOptions());
        Validate.validState(this.state == State.PROTOCOL_SWITCHING, "Unexpected login acknowledgement packet", new Object[0]);
        this.connection.setupOutboundProtocol(ConfigurationProtocols.CLIENTBOUND);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial((GameProfile) Objects.requireNonNull(this.resolvedUserProfile), this.transferred);
        ServerConfigurationPacketListenerImpl configPacketListener = new ServerConfigurationPacketListenerImpl(this.server, this.connection, cookie);
        this.connection.setupInboundProtocol(ConfigurationProtocols.SERVERBOUND, configPacketListener);
        configPacketListener.startConfiguration();
        this.state = State.ACCEPTED;
    }

    @Override // net.minecraft.network.PacketListener
    public void fillListenerSpecificCrashDetails(final CrashReport report, final CrashReportCategory connectionDetails) {
        connectionDetails.setDetail("Login phase", () -> {
            return this.state.toString();
        });
    }

    @Override // net.minecraft.network.protocol.cookie.ServerCookiePacketListener
    public void handleCookieResponse(final ServerboundCookieResponsePacket packet) {
        disconnect(ServerCommonPacketListenerImpl.DISCONNECT_UNEXPECTED_QUERY);
    }
}
