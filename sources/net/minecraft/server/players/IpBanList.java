package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.net.SocketAddress;
import net.minecraft.server.notifications.NotificationService;

/* loaded from: client (1).jar:net/minecraft/server/players/IpBanList.class */
public class IpBanList extends StoredUserList<String, IpBanListEntry> {
    public IpBanList(final File file, final NotificationService notificationService) {
        super(file, notificationService);
    }

    @Override // net.minecraft.server.players.StoredUserList
    protected StoredUserEntry<String> createEntry(final JsonObject object) {
        return new IpBanListEntry(object);
    }

    public boolean isBanned(final SocketAddress address) {
        String ip = getIpFromAddress(address);
        return contains(ip);
    }

    public boolean isBanned(final String ip) {
        return contains(ip);
    }

    public IpBanListEntry get(final SocketAddress address) {
        String ip = getIpFromAddress(address);
        return get((IpBanList) ip);
    }

    private String getIpFromAddress(final SocketAddress address) {
        String ip = address.toString();
        if (ip.contains("/")) {
            ip = ip.substring(ip.indexOf(47) + 1);
        }
        if (ip.contains(":")) {
            ip = ip.substring(0, ip.indexOf(58));
        }
        return ip;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean add(final IpBanListEntry infos) {
        if (super.add((IpBanList) infos)) {
            if (infos.getUser() != null) {
                this.notificationService.ipBanned(infos);
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public boolean remove(final String ip) {
        if (super.remove((IpBanList) ip)) {
            this.notificationService.ipUnbanned(ip);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.server.players.StoredUserList
    public void clear() {
        for (IpBanListEntry user : getEntries()) {
            if (user.getUser() != null) {
                this.notificationService.ipUnbanned(user.getUser());
            }
        }
        super.clear();
    }
}
