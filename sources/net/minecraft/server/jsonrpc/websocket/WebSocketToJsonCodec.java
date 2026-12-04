package net.minecraft.server.jsonrpc.websocket;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/websocket/WebSocketToJsonCodec.class */
public class WebSocketToJsonCodec extends MessageToMessageDecoder<TextWebSocketFrame> {
    protected /* bridge */ /* synthetic */ void decode(final ChannelHandlerContext ctx, final Object msg, final List out) throws Exception {
        decode(ctx, (TextWebSocketFrame) msg, (List<Object>) out);
    }

    protected void decode(final ChannelHandlerContext ctx, final TextWebSocketFrame msg, final List<Object> out) {
        String message = msg.text();
        JsonElement parsedMessage = JsonParser.parseString(message);
        out.add(parsedMessage);
    }
}
