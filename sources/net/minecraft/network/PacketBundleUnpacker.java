package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;

/* loaded from: client (1).jar:net/minecraft/network/PacketBundleUnpacker.class */
public class PacketBundleUnpacker extends MessageToMessageEncoder<Packet<?>> {
    private final BundlerInfo bundlerInfo;

    protected /* bridge */ /* synthetic */ void encode(final ChannelHandlerContext ctx, final Object msg, final List out) throws Exception {
        encode(ctx, (Packet) msg, (List<Object>) out);
    }

    public PacketBundleUnpacker(final BundlerInfo bundlerInfo) {
        this.bundlerInfo = bundlerInfo;
    }

    protected void encode(final ChannelHandlerContext ctx, final Packet<?> msg, final List<Object> out) throws Exception {
        BundlerInfo bundlerInfo = this.bundlerInfo;
        Objects.requireNonNull(out);
        bundlerInfo.unbundlePacket(msg, (v1) -> {
            r2.add(v1);
        });
        if (msg.isTerminal()) {
            ctx.pipeline().remove(ctx.name());
        }
    }
}
