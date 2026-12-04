package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ReferenceCountUtil;
import net.minecraft.network.protocol.Packet;

/* loaded from: client (1).jar:net/minecraft/network/UnconfiguredPipelineHandler.class */
public class UnconfiguredPipelineHandler {

    /* loaded from: client (1).jar:net/minecraft/network/UnconfiguredPipelineHandler$Inbound.class */
    public static class Inbound extends ChannelDuplexHandler {
        public void channelRead(final ChannelHandlerContext ctx, final Object msg) {
            if ((msg instanceof ByteBuf) || (msg instanceof Packet)) {
                ReferenceCountUtil.release(msg);
                throw new DecoderException("Pipeline has no inbound protocol configured, can't process packet " + String.valueOf(msg));
            } else {
                ctx.fireChannelRead(msg);
            }
        }

        public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise) throws Exception {
            if (msg instanceof InboundConfigurationTask) {
                InboundConfigurationTask configurationTask = (InboundConfigurationTask) msg;
                try {
                    configurationTask.run(ctx);
                    ReferenceCountUtil.release(msg);
                    promise.setSuccess();
                    return;
                } catch (Throwable th) {
                    ReferenceCountUtil.release(msg);
                    throw th;
                }
            }
            ctx.write(msg, promise);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/network/UnconfiguredPipelineHandler$Outbound.class */
    public static class Outbound extends ChannelOutboundHandlerAdapter {
        public void write(final ChannelHandlerContext ctx, final Object msg, final ChannelPromise promise) throws Exception {
            if (msg instanceof Packet) {
                ReferenceCountUtil.release(msg);
                throw new EncoderException("Pipeline has no outbound protocol configured, can't process packet " + String.valueOf(msg));
            } else if (msg instanceof OutboundConfigurationTask) {
                OutboundConfigurationTask configurationTask = (OutboundConfigurationTask) msg;
                try {
                    configurationTask.run(ctx);
                    ReferenceCountUtil.release(msg);
                    promise.setSuccess();
                } catch (Throwable th) {
                    ReferenceCountUtil.release(msg);
                    throw th;
                }
            } else {
                ctx.write(msg, promise);
            }
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/network/UnconfiguredPipelineHandler$InboundConfigurationTask.class */
    public interface InboundConfigurationTask {
        void run(ChannelHandlerContext ctx);

        default InboundConfigurationTask andThen(final InboundConfigurationTask otherTask) {
            return ctx -> {
                run(ctx);
                otherTask.run(ctx);
            };
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/network/UnconfiguredPipelineHandler$OutboundConfigurationTask.class */
    public interface OutboundConfigurationTask {
        void run(ChannelHandlerContext ctx);

        default OutboundConfigurationTask andThen(final OutboundConfigurationTask otherTask) {
            return ctx -> {
                run(ctx);
                otherTask.run(ctx);
            };
        }
    }

    public static <T extends PacketListener> InboundConfigurationTask setupInboundProtocol(final ProtocolInfo<T> protocolInfo) {
        return setupInboundHandler(new PacketDecoder(protocolInfo));
    }

    private static InboundConfigurationTask setupInboundHandler(final ChannelInboundHandler newHandler) {
        return ctx -> {
            ctx.pipeline().replace(ctx.name(), HandlerNames.DECODER, newHandler);
            ctx.channel().config().setAutoRead(true);
        };
    }

    public static <T extends PacketListener> OutboundConfigurationTask setupOutboundProtocol(final ProtocolInfo<T> codecData) {
        return setupOutboundHandler(new PacketEncoder(codecData));
    }

    private static OutboundConfigurationTask setupOutboundHandler(final ChannelOutboundHandler newHandler) {
        return ctx -> {
            ctx.pipeline().replace(ctx.name(), HandlerNames.ENCODER, newHandler);
        };
    }
}
