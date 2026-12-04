package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;
import net.minecraft.server.notifications.NotificationService;

/* loaded from: client (1).jar:net/minecraft/server/players/UserBanList.class */
public class UserBanList extends StoredUserList<NameAndId, UserBanListEntry> {
    public UserBanList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }

    @Override // net.minecraft.server.players.StoredUserList
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject object) {
        return new UserBanListEntry(object);
    }

    public boolean isBanned(final NameAndId user) {
        return contains(user);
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

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.players.StoredUserList
    public String getKeyForUser(final NameAndId user) {
        return user.id().toString();
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean add(final UserBanListEntry infos) {
        if (super.add((UserBanList) infos)) {
            if (infos.getUser() != null) {
                this.notificationService.playerBanned(infos);
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean remove(final NameAndId user) {
        if (super.remove((UserBanList) user)) {
            this.notificationService.playerUnbanned(user);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public void clear() {
        for (UserBanListEntry user : getEntries()) {
            if (user.getUser() != null) {
                this.notificationService.playerUnbanned(user.getUser());
            }
        }
        super.clear();
    }
}
