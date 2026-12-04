package net.minecraft.server.network;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/network/ServerCommandSuggestionsProvider.class */
public class ServerCommandSuggestionsProvider {
    private static final int MAX_COMMAND_SUGGESTIONS = 1000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MIN_INTERVAL_TICKS = 1;
    private final ServerPlayer player;
    private final AtomicReference<Request> lastRequest = new AtomicReference<>();
    private volatile boolean hasBudget;

    public ServerCommandSuggestionsProvider(final ServerPlayer player) {
        this.player = player;
    }

    public void tick() {
        if (this.player.tickCount % 1 == 0) {
            this.hasBudget = true;
            tryProcessRequest();
        }
    }

    private void tryProcessRequest() {
        Request request;
        if (!this.hasBudget || (request = this.lastRequest.getAndSet(null)) == null) {
            return;
        }
        this.hasBudget = false;
        try {
            StringReader reader = new StringReader(request.command);
            if (reader.canRead() && reader.peek() == '/') {
                reader.skip();
            }
            MinecraftServer server = this.player.level().getServer();
            SuggestionBox suggestionBox = server.getCommands().suggestionBox();
            SuggestionBox.Result result = suggestionBox.parse(reader, new ServerPlayerSuggestionContext(this.player));
            if (this.lastRequest.get() != null) {
                return;
            }
            result.computeSuggestions().thenAccept(suggestions -> {
                request.future.complete(limitSuggestionCount(suggestions));
            });
        } catch (Exception e) {
            LOGGER.error("Failed to resolve command suggestions for {}", this.player.getGameProfile().name(), e);
        }
    }

    private static Suggestions limitSuggestionCount(final Suggestions suggestions) {
        if (suggestions.getList().size() <= 1000) {
            return suggestions;
        }
        return new Suggestions(suggestions.getRange(), suggestions.getList().subList(0, 1000));
    }

    private void trySchedule() {
        if (this.hasBudget) {
            this.player.level().getServer().execute(this::tryProcessRequest);
        }
    }

    public CompletableFuture<Suggestions> request(final String command) {
        Request request = new Request(command);
        Request oldRequest = this.lastRequest.getAndSet(request);
        if (oldRequest == null) {
            trySchedule();
        }
        return request.future;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/network/ServerCommandSuggestionsProvider$Request.class */
    public static class Request {
        private final String command;
        private final CompletableFuture<Suggestions> future = new CompletableFuture<>();

        private Request(final String command) {
            this.command = command;
        }
    }
}
