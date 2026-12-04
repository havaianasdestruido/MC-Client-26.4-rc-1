package net.minecraft.client.gui.screens.friends;

import java.util.Comparator;
import net.minecraft.client.gui.components.ScaledWidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListOrder.class */
public class FriendsListOrder implements Comparator<FriendEntry> {
    public static final SortBy DEFAULT_SORTING = SortBy.PRESENCE;
    private final Runnable updateCallback;
    private SortBy sorting = DEFAULT_SORTING;

    public FriendsListOrder(final Runnable updateCallback) {
        this.updateCallback = updateCallback;
    }

    public void updateSorting(final SortBy newSorting) {
        if (this.sorting != newSorting) {
            this.sorting = newSorting;
            this.updateCallback.run();
        }
    }

    @Override // java.util.Comparator
    public int compare(final FriendEntry o1, final FriendEntry o2) {
        return this.sorting.getComparator().compare(o1, o2);
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListOrder$SortBy.class */
    public enum SortBy {
        PRESENCE("presence", FriendEntry.PRESENCE_COMPARATOR.thenComparing(FriendEntry.ALPHABETICAL_COMPARATOR)),
        ALPHABETICAL("alphabetical", FriendEntry.ALPHABETICAL_COMPARATOR);
        
        private final Component translatable;
        private final ScaledWidgetSprites sprites;
        private final Comparator<FriendEntry> comparator;

        SortBy(final String name, final Comparator comparator) {
            this.comparator = comparator;
            this.translatable = Component.translatable("gui.friends.sort." + name);
            this.sprites = new ScaledWidgetSprites(Identifier.withDefaultNamespace("friends/sort_" + name), 16);
        }

        public Component getTranslation() {
            return this.translatable;
        }

        public ScaledWidgetSprites getSprites() {
            return this.sprites;
        }

        public Comparator<FriendEntry> getComparator() {
            return this.comparator;
        }
    }
}
