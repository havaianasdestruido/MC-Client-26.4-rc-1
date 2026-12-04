package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.net.SocketAddress;
import java.util.Locale;
import net.minecraft.network.Connection;
import net.minecraft.network.QueryProperties;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.server.ServerInfo;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/LegacyQueryHandler.class */
public class LegacyQueryHandler extends ChannelInboundHandlerAdapter {
    private static final ServerConnectionDetails UNKNOWN_SERVER_DETAILS = new ServerConnectionDetails("unknown.invalid", -1, QueryProperties.EMPTY);
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ServerInfo server;
    private final Connection connection;

    public LegacyQueryHandler(final ServerInfo server, final Connection connection) {
        this.server = server;
        this.connection = connection;
    }

    public void channelRead(final ChannelHandlerContext ctx, final Object msg) {
        ServerConnectionDetails connectionDetails;
        ByteBuf in = (ByteBuf) msg;
        in.markReaderIndex();
        boolean connectNormally = true;
        try {
            if (in.readUnsignedByte() != 254) {
                if (1 != 0) {
                    in.resetReaderIndex();
                    ctx.channel().pipeline().remove(this);
                    ctx.fireChannelRead(msg);
                    return;
                }
                return;
            }
            SocketAddress socket = ctx.channel().remoteAddress();
            int length = in.readableBytes();
            if (length == 0) {
                LOGGER.debug("Ping: (<1.3.x) from {}", socket);
                if (this.server.acceptsConnection(this.connection, UNKNOWN_SERVER_DETAILS)) {
                    String body = createVersion0Response(this.server);
                    sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body));
                } else {
                    ctx.close();
                }
            } else if (in.readUnsignedByte() != 1) {
                if (1 != 0) {
                    in.resetReaderIndex();
                    ctx.channel().pipeline().remove(this);
                    ctx.fireChannelRead(msg);
                    return;
                }
                return;
            } else {
                if (in.isReadable()) {
                    connectionDetails = readCustomPayloadPacket(in);
                    if (connectionDetails == null) {
                        if (1 != 0) {
                            in.resetReaderIndex();
                            ctx.channel().pipeline().remove(this);
                            ctx.fireChannelRead(msg);
                            return;
                        }
                        return;
                    }
                    LOGGER.debug("Ping: (1.6) from {}, host: {}", socket, connectionDetails);
                } else {
                    LOGGER.debug("Ping: (1.4-1.5.x) from {}", socket);
                    connectionDetails = UNKNOWN_SERVER_DETAILS;
                }
                if (this.server.acceptsConnection(this.connection, connectionDetails)) {
                    String body2 = createVersion1Response(this.server);
                    sendFlushAndClose(ctx, createLegacyDisconnectPacket(ctx.alloc(), body2));
                } else {
                    ctx.close();
                }
            }
            in.release();
            connectNormally = false;
            if (0 != 0) {
                in.resetReaderIndex();
                ctx.channel().pipeline().remove(this);
                ctx.fireChannelRead(msg);
            }
        } catch (RuntimeException e) {
            if (connectNormally) {
                in.resetReaderIndex();
                ctx.channel().pipeline().remove(this);
                ctx.fireChannelRead(msg);
            }
        } catch (Throwable th) {
            if (connectNormally) {
                in.resetReaderIndex();
                ctx.channel().pipeline().remove(this);
                ctx.fireChannelRead(msg);
            }
            throw th;
        }
    }

    private static ServerConnectionDetails readCustomPayloadPacket(final ByteBuf in) {
        short packetId = in.readUnsignedByte();
        if (packetId != 250) {
            return null;
        }
        String channelId = LegacyProtocolUtils.readLegacyString(in);
        if (!LegacyProtocolUtils.CUSTOM_PAYLOAD_PACKET_PING_CHANNEL.equals(channelId)) {
            return null;
        }
        int payloadSize = in.readUnsignedShort();
        if (in.readableBytes() != payloadSize) {
            return null;
        }
        short protocolVersion = in.readUnsignedByte();
        if (protocolVersion < 73) {
            return null;
        }
        String host = LegacyProtocolUtils.readLegacyString(in);
        int port = in.readInt();
        if (port > 65535) {
            return null;
        }
        return ServerConnectionDetails.fromIntentPacket(host, port);
    }

    private static String createVersion0Response(final ServerInfo server) {
        return String.format(Locale.ROOT, "%s§%d§%d", server.getMotd(), Integer.valueOf(server.getPlayerCount()), Integer.valueOf(server.getMaxPlayers()));
    }

    private static String createVersion1Response(final ServerInfo server) {
        return String.format(Locale.ROOT, "§1��%d��%s��%s��%d��%d", 127, server.getServerVersion(), server.getMotd(), Integer.valueOf(server.getPlayerCount()), Integer.valueOf(server.getMaxPlayers()));
    }

    private static void sendFlushAndClose(final ChannelHandlerContext ctx, final ByteBuf out) {
        ctx.pipeline().firstContext().writeAndFlush(out).addListener(ChannelFutureListener.CLOSE);
    }

    private static ByteBuf createLegacyDisconnectPacket(final ByteBufAllocator alloc, final String reason) {
        ByteBuf out = alloc.buffer();
        out.writeByte(255);
        LegacyProtocolUtils.writeLegacyString(out, reason);
        return out;
    }
}
