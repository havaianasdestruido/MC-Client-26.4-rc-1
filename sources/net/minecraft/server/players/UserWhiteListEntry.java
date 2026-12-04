package net.minecraft.server.players;

import com.google.gson.JsonObject;

/* loaded from: client (1).jar:net/minecraft/server/players/UserWhiteListEntry.class */
public class UserWhiteListEntry extends StoredUserEntry<NameAndId> {
    public UserWhiteListEntry(final NameAndId user) {
        super(user);
    }

    public UserWhiteListEntry(final JsonObject object) {
        super(NameAndId.fromJson(object));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.StoredUserEntry
    public void serialize(final JsonObject object) {
        if (getUser() == null) {
            return;
        }
        getUser().appendTo(object);
    }
}
