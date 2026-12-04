package net.minecraft.server.network;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/* loaded from: client (1).jar:net/minecraft/server/network/TextFilter.class */
public interface TextFilter {
    public static final TextFilter DUMMY = new TextFilter() { // from class: net.minecraft.server.network.TextFilter.1
        @Override // net.minecraft.server.network.TextFilter
        public CompletableFuture<FilteredText> processStreamMessage(final String message) {
            return CompletableFuture.completedFuture(FilteredText.passThrough(message));
        }

        @Override // net.minecraft.server.network.TextFilter
        public CompletableFuture<List<FilteredText>> processMessageBundle(final List<String> messages) {
            return CompletableFuture.completedFuture((List) messages.stream().map(FilteredText::passThrough).collect(ImmutableList.toImmutableList()));
        }
    };

    CompletableFuture<FilteredText> processStreamMessage(String message);

    CompletableFuture<List<FilteredText>> processMessageBundle(List<String> messages);

    default void join() {
    }

    default void leave() {
    }
}
