package net.minecraft.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.util.List;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;

/* loaded from: client (1).jar:net/minecraft/network/PacketBundlePacker.class */
public class PacketBundlePacker extends MessageToMessageDecoder<Packet<?>> {
    private final BundlerInfo bundlerInfo;
    private BundlerInfo.Bundler currentBundler;

    protected /* bridge */ /* synthetic */ void decode(final ChannelHandlerContext ctx, final Object msg, final List out) throws Exception {
        decode(ctx, (Packet) msg, (List<Object>) out);
    }

    public PacketBundlePacker(final BundlerInfo bundlerInfo) {
        this.bundlerInfo = bundlerInfo;
    }

    protected void decode(final ChannelHandlerContext ctx, final Packet<?> msg, final List<Object> out) throws Exception {
        if (this.currentBundler != null) {
            verifyNonTerminalPacket(msg);
            Packet<?> bundlePacket = this.currentBundler.addPacket(msg);
            if (bundlePacket != null) {
                this.currentBundler = null;
                out.add(bundlePacket);
                return;
            }
            return;
        }
        BundlerInfo.Bundler bundler = this.bundlerInfo.startPacketBundling(msg);
        if (bundler != null) {
            verifyNonTerminalPacket(msg);
            this.currentBundler = bundler;
            return;
        }
        out.add(msg);
        if (msg.isTerminal()) {
            ctx.pipeline().remove(ctx.name());
        }
    }

    private static void verifyNonTerminalPacket(final Packet<?> msg) {
        if (msg.isTerminal()) {
            throw new DecoderException("Terminal message received in bundle");
        }
    }
}
