package net.minecraft.server.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.server.network.ServerTextFilter;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Display;
import net.minecraft.world.scores.ScoreHolder;

/* loaded from: client (1).jar:net/minecraft/server/network/LegacyTextFilter.class */
public class LegacyTextFilter extends ServerTextFilter {
    private static final String ENDPOINT = "v1/chat";
    private final URL joinEndpoint;
    private final JoinOrLeaveEncoder joinEncoder;
    private final URL leaveEndpoint;
    private final JoinOrLeaveEncoder leaveEncoder;
    private final String authKey;

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/network/LegacyTextFilter$JoinOrLeaveEncoder.class */
    public interface JoinOrLeaveEncoder {
        JsonObject encode(GameProfile profile);
    }

    private LegacyTextFilter(final URL chatEndpoint, final ServerTextFilter.MessageEncoder chatEncoder, final URL joinEndpoint, final JoinOrLeaveEncoder joinEncoder, final URL leaveEndpoint, final JoinOrLeaveEncoder leaveEncoder, final String authKey, final ServerTextFilter.IgnoreStrategy chatIgnoreStrategy, final ExecutorService workerPool) {
        super(chatEndpoint, chatEncoder, chatIgnoreStrategy, workerPool);
        this.joinEndpoint = joinEndpoint;
        this.joinEncoder = joinEncoder;
        this.leaveEndpoint = leaveEndpoint;
        this.leaveEncoder = leaveEncoder;
        this.authKey = authKey;
    }

    public static ServerTextFilter createTextFilterFromConfig(final String config) {
        ServerTextFilter.MessageEncoder chatEncoder;
        try {
            JsonObject parsedConfig = GsonHelper.parse(config);
            URI host = new URI(GsonHelper.getAsString(parsedConfig, "apiServer"));
            String key = GsonHelper.getAsString(parsedConfig, "apiKey");
            if (key.isEmpty()) {
                throw new IllegalArgumentException("Missing API key");
            }
            int ruleId = GsonHelper.getAsInt(parsedConfig, "ruleId", 1);
            String serverId = GsonHelper.getAsString(parsedConfig, "serverId", LocalTime.ROOT_LOCALE);
            String roomId = GsonHelper.getAsString(parsedConfig, "roomId", "Java:Chat");
            int hashesToDrop = GsonHelper.getAsInt(parsedConfig, "hashesToDrop", -1);
            int maxConcurrentRequests = GsonHelper.getAsInt(parsedConfig, "maxConcurrentRequests", 7);
            JsonObject endpoints = GsonHelper.getAsJsonObject(parsedConfig, "endpoints", null);
            String chatEndpointConfig = getEndpointFromConfig(endpoints, "chat", ENDPOINT);
            boolean isLegacyChatEndpoint = chatEndpointConfig.equals(ENDPOINT);
            URL chatEndpoint = host.resolve("/" + chatEndpointConfig).toURL();
            URL joinEndpoint = getEndpoint(host, endpoints, "join", "v1/join");
            URL leaveEndpoint = getEndpoint(host, endpoints, "leave", "v1/leave");
            JoinOrLeaveEncoder commonJoinOrLeaveEncoder = user -> {
                JsonObject object = new JsonObject();
                object.addProperty("server", serverId);
                object.addProperty("room", roomId);
                object.addProperty("user_id", user.id().toString());
                object.addProperty("user_display_name", user.name());
                return object;
            };
            if (isLegacyChatEndpoint) {
                chatEncoder = sender, message -> {
                    JsonObject object = new JsonObject();
                    object.addProperty("rule", Integer.valueOf(ruleId));
                    object.addProperty("server", serverId);
                    object.addProperty("room", roomId);
                    object.addProperty("player", sender.id().toString());
                    object.addProperty("player_display_name", sender.name());
                    object.addProperty(Display.TextDisplay.TAG_TEXT, message);
                    object.addProperty("language", ScoreHolder.WILDCARD_NAME);
                    return object;
                };
            } else {
                String ruleIdStr = String.valueOf(ruleId);
                chatEncoder = sender2, message2 -> {
                    JsonObject object = new JsonObject();
                    object.addProperty("rule_id", ruleIdStr);
                    object.addProperty("category", serverId);
                    object.addProperty("subcategory", roomId);
                    object.addProperty("user_id", sender2.id().toString());
                    object.addProperty("user_display_name", sender2.name());
                    object.addProperty(Display.TextDisplay.TAG_TEXT, message2);
                    object.addProperty("language", ScoreHolder.WILDCARD_NAME);
                    return object;
                };
            }
            ServerTextFilter.IgnoreStrategy ignoreStrategy = ServerTextFilter.IgnoreStrategy.select(hashesToDrop);
            ExecutorService workerPool = createWorkerPool(maxConcurrentRequests);
            String encodedKey = Base64.getEncoder().encodeToString(key.getBytes(StandardCharsets.US_ASCII));
            return new LegacyTextFilter(chatEndpoint, chatEncoder, joinEndpoint, commonJoinOrLeaveEncoder, leaveEndpoint, commonJoinOrLeaveEncoder, encodedKey, ignoreStrategy, workerPool);
        } catch (Exception e) {
            LOGGER.warn("Failed to parse chat filter config {}", config, e);
            return null;
        }
    }

    @Override // net.minecraft.server.network.ServerTextFilter
    public TextFilter createContext(final GameProfile gameProfile) {
        return new ServerTextFilter.PlayerContext(this, gameProfile) { // from class: net.minecraft.server.network.LegacyTextFilter.1
            final /* synthetic */ LegacyTextFilter this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.server.network.TextFilter
            public void join() {
                this.this$0.processJoinOrLeave(this.profile, this.this$0.joinEndpoint, this.this$0.joinEncoder, this.streamExecutor);
            }

            @Override // net.minecraft.server.network.TextFilter
            public void leave() {
                this.this$0.processJoinOrLeave(this.profile, this.this$0.leaveEndpoint, this.this$0.leaveEncoder, this.streamExecutor);
            }
        };
    }

    private void processJoinOrLeave(final GameProfile user, final URL endpoint, final JoinOrLeaveEncoder encoder, final Executor executor) {
        executor.execute(() -> {
            JsonObject object = encoder.encode(user);
            try {
                processRequest(object, endpoint);
            } catch (Exception e) {
                LOGGER.warn("Failed to send join/leave packet to {} for player {}", new Object[]{endpoint, user, e});
            }
        });
    }

    private void processRequest(final JsonObject payload, final URL url) throws IOException {
        HttpURLConnection connection = makeRequest(payload, url);
        InputStream is = connection.getInputStream();
        try {
            drainStream(is);
            if (is != null) {
                is.close();
            }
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

    @Override // net.minecraft.server.network.ServerTextFilter
    protected void setAuthorizationProperty(final HttpURLConnection connection) {
        connection.setRequestProperty("Authorization", "Basic " + this.authKey);
    }

    @Override // net.minecraft.server.network.ServerTextFilter
    protected FilteredText filterText(final String message, final ServerTextFilter.IgnoreStrategy ignoreStrategy, final JsonObject result) {
        boolean response = GsonHelper.getAsBoolean(result, "response", false);
        if (response) {
            return FilteredText.passThrough(message);
        }
        String filteredMessage = GsonHelper.getAsString(result, "hashed", null);
        if (filteredMessage == null) {
            return FilteredText.fullyFiltered(message);
        }
        JsonArray removedChars = GsonHelper.getAsJsonArray(result, "hashes");
        FilterMask mask = parseMask(message, removedChars, ignoreStrategy);
        return new FilteredText(message, mask);
    }
}
