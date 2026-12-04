package net.minecraft.client.multiplayer.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/chat/ChatLog.class */
public class ChatLog {
    private final LoggedChatEvent[] buffer;
    private int nextId;

    public static Codec<ChatLog> codec(final int capacity) {
        return Codec.list(LoggedChatEvent.CODEC).comapFlatMap(loggedChatEvents -> {
            int parsedSize = loggedChatEvents.size();
            if (parsedSize > capacity) {
                return DataResult.error(() -> {
                    return "Expected: a buffer of size less than or equal to " + capacity + " but: " + parsedSize + " is greater than " + capacity;
                });
            }
            return DataResult.success(new ChatLog(capacity, loggedChatEvents));
        }, (v0) -> {
            return v0.loggedChatEvents();
        });
    }

    public ChatLog(final int capacity) {
        this.buffer = new LoggedChatEvent[capacity];
    }

    private ChatLog(final int capacity, final List<LoggedChatEvent> buffer) {
        this.buffer = (LoggedChatEvent[]) buffer.toArray(size -> {
            return new LoggedChatEvent[capacity];
        });
        this.nextId = buffer.size();
    }

    private List<LoggedChatEvent> loggedChatEvents() {
        List<LoggedChatEvent> loggedChatEvents = new ArrayList<>(size());
        for (int i = start(); i <= end(); i++) {
            loggedChatEvents.add(lookup(i));
        }
        return loggedChatEvents;
    }

    public void push(final LoggedChatEvent event) {
        LoggedChatEvent[] loggedChatEventArr = this.buffer;
        int i = this.nextId;
        this.nextId = i + 1;
        loggedChatEventArr[index(i)] = event;
    }

    public LoggedChatEvent lookup(final int id) {
        if (id < start() || id > end()) {
            return null;
        }
        return this.buffer[index(id)];
    }

    private int index(final int id) {
        return id % this.buffer.length;
    }

    public int start() {
        return Math.max(this.nextId - this.buffer.length, 0);
    }

    public int end() {
        return this.nextId - 1;
    }

    private int size() {
        return (end() - start()) + 1;
    }
}
