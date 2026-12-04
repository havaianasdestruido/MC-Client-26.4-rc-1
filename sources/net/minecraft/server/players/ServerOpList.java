package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;
import net.minecraft.server.notifications.NotificationService;

/* loaded from: client (1).jar:net/minecraft/server/players/ServerOpList.class */
public class ServerOpList extends StoredUserList<NameAndId, ServerOpListEntry> {
    public ServerOpList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }

    @Override // net.minecraft.server.players.StoredUserList
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject object) {
        return new ServerOpListEntry(object);
    }

    @Override // net.minecraft.server.players.StoredUserList
    public String[] getUserList() {
        return (String[]) getEntries().stream().map((v0) -> {
            return v0.getUser();
        }).filter((v0) -> {
            return Objects.nonNull(v0);
        }).map((v0) -> {
            return v0.name();
        }).toArray(x$0 -> {
            return new String[x$0];
        });
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean add(final ServerOpListEntry infos) {
        if (super.add((ServerOpList) infos)) {
            if (infos.getUser() != null) {
                this.notificationService.playerOped(infos);
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean remove(final NameAndId user) {
        ServerOpListEntry entry = get(user);
        if (super.remove((ServerOpList) user)) {
            if (entry != null) {
                this.notificationService.playerDeoped(entry);
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public void clear() {
        for (ServerOpListEntry user : getEntries()) {
            if (user.getUser() != null) {
                this.notificationService.playerDeoped(user);
            }
        }
        super.clear();
    }

    public boolean canBypassPlayerLimit(final NameAndId user) {
        ServerOpListEntry entry = get(user);
        if (entry != null) {
            return entry.getBypassesPlayerLimit();
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.StoredUserList
    public String getKeyForUser(final NameAndId user) {
        return user.id().toString();
    }
}
