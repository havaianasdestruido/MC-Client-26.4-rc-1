package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.util.Date;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/players/IpBanListEntry.class */
public class IpBanListEntry extends BanListEntry<String> {
    public IpBanListEntry(final String address) {
        this(address, null, null, null, null);
    }

    public IpBanListEntry(final String address, final Date created, final String source, final Date expires, final String reason) {
        super(address, created, source, expires, reason);
    }

    @Override // net.minecraft.server.players.BanListEntry
    public Component getDisplayName() {
        return Component.literal(String.valueOf(getUser()));
    }

    public IpBanListEntry(final JsonObject object) {
        super(createIpInfo(object), object);
    }

    private static String createIpInfo(final JsonObject object) {
        if (object.has("ip")) {
            return object.get("ip").getAsString();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.BanListEntry, net.minecraft.server.players.StoredUserEntry
    public void serialize(final JsonObject object) {
        if (getUser() == null) {
            return;
        }
        object.addProperty("ip", getUser());
        super.serialize(object);
    }
}
