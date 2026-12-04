package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/network/PacketEncoder.class */
public class PacketEncoder<T extends PacketListener> extends MessageToByteEncoder<Packet<T>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ProtocolInfo<T> protocolInfo;

    protected /* bridge */ /* synthetic */ void encode(final ChannelHandlerContext ctx, final Object packet, final ByteBuf output) throws Exception {
        encode(ctx, (Packet) ((Packet) packet), output);
    }

    public PacketEncoder(final ProtocolInfo<T> protocolInfo) {
        this.protocolInfo = protocolInfo;
    }

    protected void encode(final ChannelHandlerContext ctx, final Packet<T> packet, final ByteBuf output) throws Exception {
        PacketType<? extends Packet<? super T>> packetId = packet.type();
        try {
            this.protocolInfo.codec().encode(output, packet);
            int writtenBytes = output.readableBytes();
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug(Connection.PACKET_SENT_MARKER, "OUT: [{}:{}] {} -> {} bytes", new Object[]{this.protocolInfo.id().id(), packetId, packet.getClass().getName(), Integer.valueOf(writtenBytes)});
            }
            JvmProfiler.INSTANCE.onPacketSent(this.protocolInfo.id(), packetId, ctx.channel().remoteAddress(), writtenBytes);
            ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
        } catch (Throwable t) {
            try {
                LOGGER.error("Error sending packet {}", packetId, t);
                if (packet.isSkippable()) {
                    throw new SkipPacketEncoderException(t);
                }
                throw t;
            } catch (Throwable th) {
                ProtocolSwapHandler.handleOutboundTerminalPacket(ctx, packet);
                throw th;
            }
        }
    }
}
