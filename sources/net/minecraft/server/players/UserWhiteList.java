package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;
import net.minecraft.server.notifications.NotificationService;

/* loaded from: client (1).jar:net/minecraft/server/players/UserWhiteList.class */
public class UserWhiteList extends StoredUserList<NameAndId, UserWhiteListEntry> {
    public UserWhiteList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }

    @Override // net.minecraft.server.players.StoredUserList
    protected StoredUserEntry<NameAndId> createEntry(final JsonObject object) {
        return new UserWhiteListEntry(object);
    }

    public boolean isWhiteListed(final NameAndId user) {
        return contains(user);
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean add(final UserWhiteListEntry infos) {
        if (super.add((UserWhiteList) infos)) {
            if (infos.getUser() != null) {
                this.notificationService.playerAddedToAllowlist(infos.getUser());
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean remove(final NameAndId user) {
        if (super.remove((UserWhiteList) user)) {
            this.notificationService.playerRemovedFromAllowlist(user);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public void clear() {
        for (UserWhiteListEntry user : getEntries()) {
            if (user.getUser() != null) {
                this.notificationService.playerRemovedFromAllowlist(user.getUser());
            }
        }
        super.clear();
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
}
