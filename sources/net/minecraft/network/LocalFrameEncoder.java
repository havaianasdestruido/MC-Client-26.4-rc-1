package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;

/* loaded from: client (1).jar:net/minecraft/network/LocalFrameEncoder.class */
public class LocalFrameEncoder extends ChannelOutboundHandlerAdapter {
    public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise) {
        ctx.write(HiddenByteBuf.pack(msg), promise);
    }
}
