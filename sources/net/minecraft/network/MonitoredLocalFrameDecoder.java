package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

/* loaded from: client (1).jar:net/minecraft/network/MonitoredLocalFrameDecoder.class */
public class MonitoredLocalFrameDecoder extends ChannelInboundHandlerAdapter {
    private final BandwidthDebugMonitor monitor;

    public MonitoredLocalFrameDecoder(final BandwidthDebugMonitor monitor) {
        this.monitor = monitor;
    }

    public void channelRead(final ChannelHandlerContext ctx, Object msg) {
        Object msg2 = HiddenByteBuf.unpack(msg);
        if (msg2 instanceof ByteBuf) {
            ByteBuf in = (ByteBuf) msg2;
            this.monitor.onReceive(in.readableBytes());
        }
        ctx.fireChannelRead(msg2);
    }
}
