package net.minecraft.server.jsonrpc.websocket;

import com.google.gson.JsonElement;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/websocket/JsonToWebSocketEncoder.class */
public class JsonToWebSocketEncoder extends MessageToMessageEncoder<JsonElement> {
    protected /* bridge */ /* synthetic */ void encode(final ChannelHandlerContext ctx, final Object msg, final List out) throws Exception {
        encode(ctx, (JsonElement) msg, (List<Object>) out);
    }

    protected void encode(final ChannelHandlerContext ctx, final JsonElement msg, final List<Object> out) {
        out.add(new TextWebSocketFrame(msg.toString()));
    }
}
