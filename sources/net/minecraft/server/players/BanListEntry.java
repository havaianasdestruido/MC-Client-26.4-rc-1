package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/server/players/BanListEntry.class */
public abstract class BanListEntry<T> extends StoredUserEntry<T> {
    public static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.ROOT);
    public static final String EXPIRES_NEVER = "forever";
    protected final Date created;
    protected final String source;
    protected final Date expires;
    protected final String reason;

    public abstract Component getDisplayName();

    public BanListEntry(final T user, final Date created, final String source, final Date expires, final String reason) {
        super(user);
        this.created = created == null ? new Date() : created;
        this.source = source == null ? "(Unknown)" : source;
        this.expires = expires;
        this.reason = reason;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BanListEntry(final T user, final JsonObject object) {
        super(user);
        Date created;
        Date expires;
        try {
            created = object.has("created") ? DATE_FORMAT.parse(object.get("created").getAsString()) : new Date();
        } catch (ParseException e) {
            created = new Date();
        }
        this.created = created;
        this.source = object.has("source") ? object.get("source").getAsString() : "(Unknown)";
        try {
            expires = object.has("expires") ? DATE_FORMAT.parse(object.get("expires").getAsString()) : null;
        } catch (ParseException e2) {
            expires = null;
        }
        this.expires = expires;
        this.reason = object.has("reason") ? object.get("reason").getAsString() : null;
    }

    public Date getCreated() {
        return this.created;
    }

    public String getSource() {
        return this.source;
    }

    public Date getExpires() {
        return this.expires;
    }

    public String getReason() {
        return this.reason;
    }

    public Component getReasonMessage() {
        String reason = getReason();
        if (reason == null) {
            return Component.translatable("multiplayer.disconnect.banned.reason.default");
        }
        return Component.literal(reason);
    }

    @Override // net.minecraft.server.players.StoredUserEntry
    public boolean hasExpired() {
        if (this.expires == null) {
            return false;
        }
        return this.expires.before(new Date());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.StoredUserEntry
    public void serialize(final JsonObject object) {
        object.addProperty("created", DATE_FORMAT.format(this.created));
        object.addProperty("source", this.source);
        object.addProperty("expires", this.expires == null ? EXPIRES_NEVER : DATE_FORMAT.format(this.expires));
        object.addProperty("reason", this.reason);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BanListEntry<?> that = (BanListEntry) o;
        return Objects.equals(this.source, that.source) && Objects.equals(this.expires, that.expires) && Objects.equals(this.reason, that.reason) && Objects.equals(getUser(), that.getUser());
    }

    public int hashCode() {
        return Objects.hash(this.source, this.expires, this.reason, getUser());
    }
}
