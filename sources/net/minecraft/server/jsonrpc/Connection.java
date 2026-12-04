package net.minecraft.server.jsonrpc;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.ReadTimeoutException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.jsonrpc.IncomingRpcMethod;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.methods.EncodeJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidParameterJsonRpcException;
import net.minecraft.server.jsonrpc.methods.InvalidRequestJsonRpcException;
import net.minecraft.server.jsonrpc.methods.MethodNotFoundJsonRpcException;
import net.minecraft.server.jsonrpc.methods.RemoteRpcErrorException;
import net.minecraft.server.notifications.NotificationManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/jsonrpc/Connection.class */
public class Connection extends SimpleChannelInboundHandler<JsonElement> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger CONNECTION_ID_COUNTER = new AtomicInteger(0);
    private final JsonRpcLogger jsonRpcLogger;
    private final ManagementServer managementServer;
    private final Channel channel;
    private final MinecraftApi minecraftApi;
    private final AtomicInteger transactionId = new AtomicInteger();
    private final Int2ObjectMap<PendingRpcRequest<?>> pendingRequests = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap());
    private final ClientInfo clientInfo = ClientInfo.of(Integer.valueOf(CONNECTION_ID_COUNTER.incrementAndGet()));

    public Connection(final Channel channel, final ManagementServer managementServer, final MinecraftApi minecraftApi, final JsonRpcLogger jsonrpcLogger) {
        this.managementServer = managementServer;
        this.minecraftApi = minecraftApi;
        this.channel = channel;
        this.jsonRpcLogger = jsonrpcLogger;
    }

    public void tick() {
        long time = Util.getMillis();
        this.pendingRequests.int2ObjectEntrySet().removeIf(entry -> {
            boolean timedOut = ((PendingRpcRequest) entry.getValue()).timedOut(time);
            if (timedOut) {
                ((PendingRpcRequest) entry.getValue()).resultFuture().completeExceptionally(new ReadTimeoutException("RPC method " + String.valueOf(((PendingRpcRequest) entry.getValue()).method().key().identifier()) + " timed out waiting for response"));
            }
            return timedOut;
        });
    }

    public void channelActive(final ChannelHandlerContext ctx) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection opened for {}", this.channel.remoteAddress());
        super.channelActive(ctx);
        this.managementServer.onConnected(this);
    }

    public void channelInactive(final ChannelHandlerContext ctx) throws Exception {
        this.jsonRpcLogger.log(this.clientInfo, "Management connection closed for {}", this.channel.remoteAddress());
        super.channelInactive(ctx);
        this.managementServer.onDisconnected(this);
    }

    public void exceptionCaught(final ChannelHandlerContext ctx, final Throwable cause) throws Exception {
        if (cause.getCause() instanceof JsonParseException) {
            this.channel.writeAndFlush(JsonRPCErrors.PARSE_ERROR.createWithUnknownId(cause.getMessage()));
            return;
        }
        super.exceptionCaught(ctx, cause);
        this.channel.close().awaitUninterruptibly();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void channelRead0(final ChannelHandlerContext channelHandlerContext, final JsonElement jsonElement) {
        if (jsonElement.isJsonObject()) {
            JsonObject response = handleJsonObject(jsonElement.getAsJsonObject());
            if (response != null) {
                this.channel.writeAndFlush(response);
            }
        } else if (jsonElement.isJsonArray()) {
            this.channel.writeAndFlush(handleBatchRequest(jsonElement.getAsJsonArray().asList()));
        } else {
            this.channel.writeAndFlush(JsonRPCErrors.INVALID_REQUEST.createWithUnknownId(null));
        }
    }

    private JsonArray handleBatchRequest(final List<JsonElement> batchRequests) {
        JsonArray batchResponses = new JsonArray();
        Stream filter = batchRequests.stream().map(batchEntry -> {
            return handleJsonObject(batchEntry.getAsJsonObject());
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        });
        Objects.requireNonNull(batchResponses);
        filter.forEach((v1) -> {
            r1.add(v1);
        });
        return batchResponses;
    }

    public void sendNotification(final Holder.Reference<? extends OutgoingRpcMethod<Void, ?>> method) {
        sendRequest(method, null, false);
    }

    public <Params> void sendNotification(final Holder.Reference<? extends OutgoingRpcMethod<Params, ?>> method, final Params params) {
        sendRequest(method, params, false);
    }

    public <Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Void, Result>> method) {
        return sendRequest(method, null, true);
    }

    public <Params, Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Params, Result>> method, final Params params) {
        return sendRequest(method, params, true);
    }

    @Contract("_,_,false->null;_,_,true->!null")
    private <Params, Result> CompletableFuture<Result> sendRequest(final Holder.Reference<? extends OutgoingRpcMethod<Params, ? extends Result>> methodHolder, final Params params, final boolean expectReply) {
        OutgoingRpcMethod<Params, ? extends Result> method = methodHolder.value();
        if (this.minecraftApi.notificationManager().server() == null && !method.attributes().allowPreServerInit()) {
            return CompletableFuture.failedFuture(new InvalidRequestJsonRpcException("Method cannot be dispatched pre server initialization: " + String.valueOf(method)));
        }
        List<JsonElement> jsonParams = params != null ? List.of((JsonElement) Objects.requireNonNull(method.encodeParams(params))) : List.of();
        if (expectReply) {
            CompletableFuture<Result> future = new CompletableFuture<>();
            int id = this.transactionId.incrementAndGet();
            long time = Util.getMillis();
            this.pendingRequests.put(id, new PendingRpcRequest(methodHolder, future, time + 5000));
            this.channel.writeAndFlush(JsonRPCUtils.createRequest(Integer.valueOf(id), methodHolder.key().identifier(), jsonParams));
            return future;
        }
        this.channel.writeAndFlush(JsonRPCUtils.createRequest((Integer) null, methodHolder.key().identifier(), jsonParams));
        return null;
    }

    @VisibleForTesting
    JsonObject handleJsonObject(final JsonObject jsonObject) {
        try {
            JsonElement id = JsonRPCUtils.getRequestId(jsonObject);
            String method = JsonRPCUtils.getMethodName(jsonObject);
            JsonElement result = JsonRPCUtils.getResult(jsonObject);
            JsonElement params = JsonRPCUtils.getParams(jsonObject);
            JsonObject error = JsonRPCUtils.getError(jsonObject);
            if (method != null && result == null && error == null) {
                if (id != null && !isValidRequestId(id)) {
                    return JsonRPCErrors.INVALID_REQUEST.createWithUnknownId("Invalid request id - only String, Number and NULL supported");
                }
                return handleIncomingRequest(id, method, params);
            } else if (method == null && result != null && error == null && id != null) {
                if (isValidResponseId(id)) {
                    handleRequestResponse(id.getAsInt(), result);
                    return null;
                }
                LOGGER.warn("Received respose {} with id {} we did not request", result, id);
                return null;
            } else if (method == null && result == null && error != null) {
                return handleError(id, error);
            } else {
                return JsonRPCErrors.INVALID_REQUEST.createWithoutData((JsonElement) Objects.requireNonNullElse(id, JsonNull.INSTANCE));
            }
        } catch (Exception e) {
            LOGGER.error("Error while handling rpc request", e);
            return JsonRPCErrors.INTERNAL_ERROR.createWithUnknownId("Unknown error handling request - check server logs for stack trace");
        }
    }

    private static boolean isValidRequestId(final JsonElement id) {
        return id.isJsonNull() || GsonHelper.isNumberValue(id) || GsonHelper.isStringValue(id);
    }

    private static boolean isValidResponseId(final JsonElement id) {
        return GsonHelper.isNumberValue(id);
    }

    private JsonObject handleIncomingRequest(final JsonElement id, final String method, final JsonElement params) {
        boolean sendResponse = id != null;
        try {
            JsonElement result = dispatchIncomingRequest(method, params);
            if (result == null || !sendResponse) {
                return null;
            }
            return JsonRPCUtils.createSuccessResult(id, result);
        } catch (EncodeJsonRpcException e) {
            LOGGER.error("Failed to encode json rpc response {}", method, e);
            if (sendResponse) {
                return JsonRPCErrors.INTERNAL_ERROR.create(id, e.getMessage());
            }
            return null;
        } catch (InvalidParameterJsonRpcException e2) {
            LOGGER.debug("Invalid parameter invocation {}: {}", new Object[]{method, params, e2});
            if (sendResponse) {
                return JsonRPCErrors.INVALID_PARAMS.create(id, e2.getMessage());
            }
            return null;
        } catch (InvalidRequestJsonRpcException e3) {
            if (sendResponse) {
                return JsonRPCErrors.INVALID_REQUEST.create(id, e3.getMessage());
            }
            return null;
        } catch (MethodNotFoundJsonRpcException e4) {
            if (sendResponse) {
                return JsonRPCErrors.METHOD_NOT_FOUND.create(id, e4.getMessage());
            }
            return null;
        } catch (Exception e5) {
            LOGGER.error("Error while dispatching rpc method {}", method, e5);
            if (sendResponse) {
                return JsonRPCErrors.INTERNAL_ERROR.createWithoutData(id);
            }
            return null;
        }
    }

    public JsonElement dispatchIncomingRequest(final String method, final JsonElement params) {
        Identifier identifier = Identifier.tryParse(method);
        if (identifier == null) {
            throw new InvalidRequestJsonRpcException("Failed to parse method value: " + method);
        }
        Optional<IncomingRpcMethod<?, ?>> incomingRpcMethod = BuiltInRegistries.INCOMING_RPC_METHOD.getOptional(identifier);
        if (incomingRpcMethod.isEmpty()) {
            throw new MethodNotFoundJsonRpcException("Method not found: " + method);
        }
        IncomingRpcMethod.Attributes attributes = incomingRpcMethod.get().attributes();
        NotificationManager notificationManager = this.minecraftApi.notificationManager();
        if (notificationManager != null && notificationManager.server() == null && !attributes.allowPreServerInit()) {
            throw new InvalidRequestJsonRpcException("Method cannot be dispatched pre server initialization: " + method);
        }
        if (attributes.runOnMainThread()) {
            try {
                return (JsonElement) this.minecraftApi.submit(() -> {
                    return ((IncomingRpcMethod) incomingRpcMethod.get()).apply(this.minecraftApi, params, this.clientInfo);
                }).join();
            } catch (CompletionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    RuntimeException re = (RuntimeException) cause;
                    throw re;
                }
                throw e;
            }
        }
        return incomingRpcMethod.get().apply(this.minecraftApi, params, this.clientInfo);
    }

    private void handleRequestResponse(final int id, final JsonElement result) {
        PendingRpcRequest<?> request = (PendingRpcRequest) this.pendingRequests.remove(id);
        if (request == null) {
            LOGGER.warn("Received unknown response (id: {}): {}", Integer.valueOf(id), result);
        } else {
            request.accept(result);
        }
    }

    private JsonObject handleError(final JsonElement id, final JsonObject error) {
        PendingRpcRequest<?> request;
        if (id != null && isValidResponseId(id) && (request = (PendingRpcRequest) this.pendingRequests.remove(id.getAsInt())) != null) {
            request.resultFuture().completeExceptionally(new RemoteRpcErrorException(id, error));
        }
        LOGGER.error("Received error (id: {}): {}", id, error);
        return null;
    }
}
