package net.minecraft.server.network;

import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.LoginProtocols;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.StatusProtocols;
import net.minecraft.server.MinecraftServer;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerHandshakePacketListenerImpl.class */
public class ServerHandshakePacketListenerImpl implements ServerHandshakePacketListener {
    private static final Component IGNORE_STATUS_REASON = Component.translatable("disconnect.ignoring_status_request");
    private static final Component CONNECTION_REJECTED_REASON = Component.translatable("multiplayer.disconnect.rejected");
    private final MinecraftServer server;
    private final Connection connection;

    public ServerHandshakePacketListenerImpl(final MinecraftServer server, final Connection connection) {
        this.server = server;
        this.connection = connection;
    }

    @Override // net.minecraft.network.protocol.handshake.ServerHandshakePacketListener
    public void handleIntention(final ClientIntentionPacket packet) {
        ServerConnectionDetails details = ServerConnectionDetails.fromIntentPacket(packet);
        if (!this.server.acceptsConnection(this.connection, details)) {
            this.connection.disconnect(CONNECTION_REJECTED_REASON);
            return;
        }
        switch (packet.intention()) {
            case LOGIN:
                beginLogin(packet, false);
                return;
            case STATUS:
                ServerStatus status = this.server.getStatus();
                this.connection.setupOutboundProtocol(StatusProtocols.CLIENTBOUND);
                if (this.server.repliesToStatus() && status != null) {
                    this.connection.setupInboundProtocol(StatusProtocols.SERVERBOUND, new ServerStatusPacketListenerImpl(status, this.connection));
                    return;
                } else {
                    this.connection.disconnect(IGNORE_STATUS_REASON);
                    return;
                }
            case TRANSFER:
                if (!this.server.acceptsTransfers()) {
                    this.connection.setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
                    Component reason = Component.translatable("multiplayer.disconnect.transfers_disabled");
                    this.connection.send(new ClientboundLoginDisconnectPacket(reason));
                    this.connection.disconnect(reason);
                    return;
                }
                beginLogin(packet, true);
                return;
            default:
                throw new UnsupportedOperationException("Invalid intention " + String.valueOf(packet.intention()));
        }
    }

    private void beginLogin(final ClientIntentionPacket packet, final boolean transfer) {
        Component reason;
        this.connection.setupOutboundProtocol(LoginProtocols.CLIENTBOUND);
        if (packet.protocolVersion() != SharedConstants.getCurrentVersion().protocolVersion()) {
            if (packet.protocolVersion() < 754) {
                reason = Component.translatable("multiplayer.disconnect.outdated_client", SharedConstants.getCurrentVersion().name());
            } else {
                reason = Component.translatable("multiplayer.disconnect.incompatible", SharedConstants.getCurrentVersion().name());
            }
            this.connection.send(new ClientboundLoginDisconnectPacket(reason));
            this.connection.disconnect(reason);
            return;
        }
        this.connection.setupInboundProtocol(LoginProtocols.SERVERBOUND, new ServerLoginPacketListenerImpl(this.server, this.connection, transfer));
    }

    @Override // net.minecraft.network.PacketListener
    public void onDisconnect(final DisconnectionDetails details) {
    }

    @Override // net.minecraft.network.PacketListener
    public boolean isAcceptingMessages() {
        return this.connection.isConnected();
    }
}
