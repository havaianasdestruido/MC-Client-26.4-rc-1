package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.util.Date;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/players/UserBanListEntry.class */
public class UserBanListEntry extends BanListEntry<NameAndId> {
    private static final Component MESSAGE_UNKNOWN_USER = Component.translatable("commands.banlist.entry.unknown");

    public UserBanListEntry(final NameAndId user) {
        this(user, null, null, null, null);
    }

    public UserBanListEntry(final NameAndId user, final Date created, final String source, final Date expires, final String reason) {
        super(user, created, source, expires, reason);
    }

    public UserBanListEntry(final JsonObject object) {
        super(NameAndId.fromJson(object), object);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.BanListEntry, net.minecraft.server.players.StoredUserEntry
    public void serialize(final JsonObject object) {
        if (getUser() == null) {
            return;
        }
        getUser().appendTo(object);
        super.serialize(object);
    }

    @Override // net.minecraft.server.players.BanListEntry
    public Component getDisplayName() {
        NameAndId user = getUser();
        return user != null ? Component.literal(user.name()) : MESSAGE_UNKNOWN_USER;
    }
}
