package net.minecraft.server.players;

import com.google.gson.JsonObject;

/* loaded from: client (1).jar:net/minecraft/server/players/StoredUserEntry.class */
public abstract class StoredUserEntry<T> {
    private final T user;

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract void serialize(final JsonObject object);

    public StoredUserEntry(final T user) {
        this.user = user;
    }

    public T getUser() {
        return this.user;
    }

    public boolean hasExpired() {
        return false;
    }
}
