package net.minecraft.server.network;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.block.LevelEvent;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerTextFilter.class */
public abstract class ServerTextFilter implements AutoCloseable {
    protected static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicInteger WORKER_COUNT = new AtomicInteger(1);
    private static final ThreadFactory THREAD_FACTORY = runnable -> {
        return new Thread(runnable, "Chat-Filter-Worker-" + WORKER_COUNT.getAndIncrement());
    };
    private final URL chatEndpoint;
    private final MessageEncoder chatEncoder;
    private final IgnoreStrategy chatIgnoreStrategy;
    private final ExecutorService workerPool;

    /* JADX INFO: Access modifiers changed from: protected */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerTextFilter$MessageEncoder.class */
    public interface MessageEncoder {
        JsonObject encode(GameProfile profile, String message);
    }

    protected abstract FilteredText filterText(final String message, final IgnoreStrategy ignoreStrategy, final JsonObject result);

    protected abstract void setAuthorizationProperty(final HttpURLConnection connection);

    /* JADX INFO: Access modifiers changed from: protected */
    public static ExecutorService createWorkerPool(final int maxConcurrentRequests) {
        return Executors.newFixedThreadPool(maxConcurrentRequests, THREAD_FACTORY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ServerTextFilter(final URL chatEndpoint, final MessageEncoder chatEncoder, final IgnoreStrategy chatIgnoreStrategy, final ExecutorService workerPool) {
        this.chatIgnoreStrategy = chatIgnoreStrategy;
        this.workerPool = workerPool;
        this.chatEndpoint = chatEndpoint;
        this.chatEncoder = chatEncoder;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static URL getEndpoint(final URI host, final JsonObject source, final String id, final String def) throws MalformedURLException {
        String endpointConfig = getEndpointFromConfig(source, id, def);
        return host.resolve("/" + endpointConfig).toURL();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String getEndpointFromConfig(final JsonObject source, final String id, final String def) {
        return source != null ? GsonHelper.getAsString(source, id, def) : def;
    }

    public static ServerTextFilter createFromConfig(final DedicatedServerProperties config) {
        String textFilteringConfig = config.textFilteringConfig;
        if (StringUtil.isBlank(textFilteringConfig)) {
            return null;
        }
        switch (config.textFilteringVersion) {
            case 0:
                return LegacyTextFilter.createTextFilterFromConfig(textFilteringConfig);
            case 1:
                return PlayerSafetyServiceTextFilter.createTextFilterFromConfig(textFilteringConfig);
            default:
                LOGGER.warn("Could not create text filter - unsupported text filtering version used");
                return null;
        }
    }

    protected CompletableFuture<FilteredText> requestMessageProcessing(final GameProfile sender, final String message, final IgnoreStrategy ignoreStrategy, final Executor executor) {
        if (message.isEmpty()) {
            return CompletableFuture.completedFuture(FilteredText.EMPTY);
        }
        return CompletableFuture.supplyAsync(() -> {
            JsonObject object = this.chatEncoder.encode(sender, message);
            try {
                JsonObject result = processRequestResponse(object, this.chatEndpoint);
                return filterText(message, ignoreStrategy, result);
            } catch (Exception e) {
                LOGGER.warn("Failed to validate message '{}'", message, e);
                return FilteredText.fullyFiltered(message);
            }
        }, executor);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public FilterMask parseMask(final String message, final JsonArray removedChars, final IgnoreStrategy ignoreStrategy) {
        if (removedChars.isEmpty()) {
            return FilterMask.PASS_THROUGH;
        }
        if (ignoreStrategy.shouldIgnore(message, removedChars.size())) {
            return FilterMask.FULLY_FILTERED;
        }
        FilterMask mask = new FilterMask(message.length());
        for (int i = 0; i < removedChars.size(); i++) {
            mask.setFiltered(removedChars.get(i).getAsInt());
        }
        return mask;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.workerPool.shutdownNow();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void drainStream(final InputStream input) throws IOException {
        byte[] trashcan = new byte[1024];
        do {
        } while (input.read(trashcan) != -1);
    }

    private JsonObject processRequestResponse(final JsonObject payload, final URL url) throws IOException {
        HttpURLConnection connection = makeRequest(payload, url);
        InputStream is = connection.getInputStream();
        try {
            if (connection.getResponseCode() == 204) {
                JsonObject jsonObject = new JsonObject();
                if (is != null) {
                    is.close();
                }
                return jsonObject;
            }
            JsonObject asJsonObject = LenientJsonParser.parse(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonObject();
            drainStream(is);
            if (is != null) {
                is.close();
            }
            return asJsonObject;
        } catch (Throwable th) {
            if (is != null) {
                try {
                    is.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HttpURLConnection makeRequest(final JsonObject payload, final URL url) throws IOException {
        HttpURLConnection connection = getURLConnection(url);
        setAuthorizationProperty(connection);
        OutputStreamWriter writer = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8);
        try {
            JsonWriter jsonWriter = new JsonWriter(writer);
            Streams.write(payload, jsonWriter);
            jsonWriter.close();
            writer.close();
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new RequestFailedException(responseCode + " " + connection.getResponseMessage());
            }
            return connection;
        } catch (Throwable th) {
            try {
                writer.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    protected int connectionReadTimeout() {
        return LevelEvent.PARTICLES_SHOOT_SMOKE;
    }

    protected HttpURLConnection getURLConnection(final URL url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(ServerCommonPacketListenerImpl.LATENCY_CHECK_INTERVAL);
        connection.setReadTimeout(connectionReadTimeout());
        connection.setUseCaches(false);
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", "Minecraft server" + SharedConstants.getCurrentVersion().name());
        return connection;
    }

    public TextFilter createContext(final GameProfile gameProfile) {
        return new PlayerContext(this, gameProfile);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerTextFilter$RequestFailedException.class */
    public static class RequestFailedException extends RuntimeException {
        protected RequestFailedException(final String message) {
            super(message);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerTextFilter$PlayerContext.class */
    public class PlayerContext implements TextFilter {
        protected final GameProfile profile;
        protected final Executor streamExecutor;
        final /* synthetic */ ServerTextFilter this$0;

        /* JADX INFO: Access modifiers changed from: protected */
        public PlayerContext(final ServerTextFilter this$0, final GameProfile profile) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.profile = profile;
            ConsecutiveExecutor streamProcessor = new ConsecutiveExecutor(this$0.workerPool, "chat stream for " + profile.name());
            Objects.requireNonNull(streamProcessor);
            this.streamExecutor = this::schedule;
        }

        @Override // net.minecraft.server.network.TextFilter
        public CompletableFuture<List<FilteredText>> processMessageBundle(final List<String> messages) {
            List<CompletableFuture<FilteredText>> requests = (List) messages.stream().map(message -> {
                return this.this$0.requestMessageProcessing(this.profile, message, this.this$0.chatIgnoreStrategy, this.streamExecutor);
            }).collect(ImmutableList.toImmutableList());
            return Util.sequenceFailFast(requests).exceptionally(e -> {
                return ImmutableList.of();
            });
        }

        @Override // net.minecraft.server.network.TextFilter
        public CompletableFuture<FilteredText> processStreamMessage(final String message) {
            return this.this$0.requestMessageProcessing(this.profile, message, this.this$0.chatIgnoreStrategy, this.streamExecutor);
        }
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerTextFilter$IgnoreStrategy.class */
    public interface IgnoreStrategy {
        public static final IgnoreStrategy NEVER_IGNORE = message, removedCharCount -> {
            return false;
        };
        public static final IgnoreStrategy IGNORE_FULLY_FILTERED = message, removedCharCount -> {
            return message.length() == removedCharCount;
        };

        boolean shouldIgnore(final String message, final int removedCharCount);

        static IgnoreStrategy ignoreOverThreshold(final int threshold) {
            return message, removedCharCount -> {
                return removedCharCount >= threshold;
            };
        }

        static IgnoreStrategy select(final int hashesToDrop) {
            switch (hashesToDrop) {
                case -1:
                    return NEVER_IGNORE;
                case 0:
                    return IGNORE_FULLY_FILTERED;
                default:
                    return ignoreOverThreshold(hashesToDrop);
            }
        }
    }
}
