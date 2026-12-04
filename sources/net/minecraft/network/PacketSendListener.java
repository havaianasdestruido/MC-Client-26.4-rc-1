package net.minecraft.network;

import com.mojang.logging.LogUtils;
import io.netty.channel.ChannelFutureListener;
import java.util.function.Supplier;
import net.minecraft.network.protocol.Packet;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/network/PacketSendListener.class */
public class PacketSendListener {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static ChannelFutureListener thenRun(final Runnable runnable) {
        return future -> {
            runnable.run();
            if (!future.isSuccess()) {
                future.channel().pipeline().fireExceptionCaught(future.cause());
            }
        };
    }

    public static ChannelFutureListener exceptionallySend(final Supplier<Packet<?>> handler) {
        return future -> {
            if (!future.isSuccess()) {
                Packet<?> newPacket = (Packet) handler.get();
                if (newPacket != null) {
                    LOGGER.warn("Failed to deliver packet, sending fallback {}", newPacket.type(), future.cause());
                    future.channel().writeAndFlush(newPacket, future.channel().voidPromise());
                    return;
                }
                future.channel().pipeline().fireExceptionCaught(future.cause());
            }
        };
    }
}
