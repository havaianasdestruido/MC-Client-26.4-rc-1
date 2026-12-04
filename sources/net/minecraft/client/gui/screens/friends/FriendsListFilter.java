package net.minecraft.client.gui.screens.friends;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.renderer.item.properties.select.LocalTime;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListFilter.class */
public class FriendsListFilter {
    private final Runnable updateCallback;
    private String filter = LocalTime.ROOT_LOCALE;

    public FriendsListFilter(final Runnable updateCallback) {
        this.updateCallback = updateCallback;
    }

    public boolean isEmpty() {
        return this.filter.isEmpty();
    }

    public void updateSearchFilter(final String newFilter) {
        if (!this.filter.equalsIgnoreCase(newFilter)) {
            this.filter = newFilter.toLowerCase(Locale.ROOT);
            this.updateCallback.run();
        }
    }

    public boolean matchesFilter(final String playerName) {
        return playerName.toLowerCase(Locale.ROOT).contains(this.filter);
    }

    public <T extends AbstractFriendsEntryContainerWidget> void filter(final List<T> entries) {
        if (!this.filter.isEmpty()) {
            entries.removeIf(entry -> {
                return !matchesFilter(entry.playerName());
            });
        }
    }
}
