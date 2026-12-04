package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.friends.FriendsListFilter;
import net.minecraft.client.gui.screens.friends.FriendsListOrder;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatEvent;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/SocialInteractionsPlayerList.class */
public class SocialInteractionsPlayerList {
    private final Minecraft minecraft;
    private final SocialInteractionsScreen interactionsScreen;
    private final List<PlayerEntry> players = new ArrayList();
    private final FriendsListFilter filter;
    private final Comparator<PlayerEntry> comparator;
    private PlayerInteractionsTab interactionsTab;

    public SocialInteractionsPlayerList(final Minecraft minecraft, final SocialInteractionsScreen interactionsScreen, final FriendsListFilter filter, final FriendsListOrder order) {
        this.minecraft = minecraft;
        this.interactionsScreen = interactionsScreen;
        this.filter = filter;
        this.comparator = Comparator.comparingInt((v0) -> {
            return v0.prioritySortOrder();
        }).thenComparing(e -> {
            return Boolean.valueOf(!isValidPlayerName(e.playerName()));
        }).thenComparing(order);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setActiveTab(final PlayerInteractionsTab tab) {
        this.interactionsTab = tab;
    }

    public void updatePlayerList(final Collection<UUID> playersToAdd, final boolean addOfflineEntries) {
        Map<UUID, PlayerEntry> newEntries = new HashMap<>();
        addOnlinePlayers(playersToAdd, newEntries);
        if (addOfflineEntries) {
            addSeenPlayers(newEntries);
        }
        updatePlayersFromChatLog(newEntries, addOfflineEntries);
        updateFiltersAndScroll(newEntries.values());
    }

    private void addOnlinePlayers(final Collection<UUID> playersToAdd, final Map<UUID, PlayerEntry> output) {
        ClientPacketListener connection = this.minecraft.player.connection;
        for (UUID id : playersToAdd) {
            if (SharedConstants.DEBUG_SOCIAL_INTERACTIONS || !this.minecraft.isLocalPlayer(id)) {
                PlayerInfo playerInfo = connection.getPlayerInfo(id);
                if (playerInfo != null) {
                    PlayerEntry player = makePlayerEntry(id, playerInfo);
                    output.put(id, player);
                }
            }
        }
    }

    private void addSeenPlayers(final Map<UUID, PlayerEntry> newEntries) {
        Map<UUID, PlayerInfo> seenPlayers = this.minecraft.player.connection.getSeenPlayers();
        for (Map.Entry<UUID, PlayerInfo> entry : seenPlayers.entrySet()) {
            newEntries.computeIfAbsent(entry.getKey(), uuid -> {
                PlayerEntry player = makePlayerEntry(uuid, (PlayerInfo) entry.getValue());
                player.setRemoved(true);
                return player;
            });
        }
    }

    private PlayerEntry makePlayerEntry(final UUID id, final PlayerInfo playerInfo) {
        PlayerSocialManager.Visibility visibility = this.minecraft.getPlayerSocialManager().getVisibility(id);
        Minecraft minecraft = this.minecraft;
        SocialInteractionsScreen socialInteractionsScreen = this.interactionsScreen;
        String name = playerInfo.getProfile().name();
        Objects.requireNonNull(playerInfo);
        return new PlayerEntry(minecraft, socialInteractionsScreen, id, name, visibility, this::getSkin, playerInfo.hasVerifiableChat());
    }

    private void updatePlayersFromChatLog(final Map<UUID, PlayerEntry> entries, final boolean addOfflineEntries) {
        Map<UUID, GameProfile> gameProfiles = collectProfilesFromChatLog(this.minecraft.getReportingContext().chatLog());
        gameProfiles.forEach(id, gameProfile -> {
            PlayerEntry entry;
            if (!SharedConstants.DEBUG_SOCIAL_INTERACTIONS && this.minecraft.isLocalPlayer(id)) {
                return;
            }
            if (addOfflineEntries) {
                entry = (PlayerEntry) entries.computeIfAbsent(id, uuid -> {
                    PlayerSocialManager.Visibility visibility = this.minecraft.getPlayerSocialManager().getVisibility(id);
                    PlayerEntry player = new PlayerEntry(this.minecraft, this.interactionsScreen, gameProfile.id(), gameProfile.name(), visibility, this.minecraft.getSkinManager().createLookup(gameProfile, true), true);
                    player.setRemoved(true);
                    return player;
                });
            } else {
                entry = (PlayerEntry) entries.get(id);
                if (entry == null) {
                    return;
                }
            }
            entry.setHasRecentMessages(true);
        });
    }

    public static Map<UUID, GameProfile> collectProfilesFromChatLog(final ChatLog chatLog) {
        Object2ObjectLinkedOpenHashMap object2ObjectLinkedOpenHashMap = new Object2ObjectLinkedOpenHashMap();
        for (int id = chatLog.end(); id >= chatLog.start(); id--) {
            LoggedChatEvent event = chatLog.lookup(id);
            if (event instanceof LoggedChatMessage.Player) {
                LoggedChatMessage.Player message = (LoggedChatMessage.Player) event;
                if (message.message().hasSignature()) {
                    object2ObjectLinkedOpenHashMap.put(message.profileId(), message.profile());
                }
            }
        }
        return object2ObjectLinkedOpenHashMap;
    }

    private void updateFiltersAndScroll(final Collection<PlayerEntry> newEntries) {
        this.players.clear();
        if (newEntries.isEmpty()) {
            if (this.interactionsTab != null) {
                this.interactionsTab.showEmpty();
                return;
            }
            return;
        }
        this.players.addAll(newEntries);
        this.filter.filter(this.players);
        this.players.sort(this.comparator);
        if (this.interactionsTab != null) {
            this.interactionsTab.replaceEntries(this.players, this.filter.isEmpty());
        }
    }

    public boolean isEmpty() {
        return this.players.isEmpty();
    }

    public int countAllPlayersExceptMe() {
        ClientPacketListener connection = this.minecraft.player.connection;
        Set<UUID> playerIds = new HashSet<>(connection.getOnlinePlayerIds());
        playerIds.addAll(connection.getSeenPlayers().keySet());
        playerIds.addAll(collectProfilesFromChatLog(this.minecraft.getReportingContext().chatLog()).keySet());
        Minecraft minecraft = this.minecraft;
        Objects.requireNonNull(minecraft);
        playerIds.removeIf(this::isLocalPlayer);
        return playerIds.size();
    }

    public void addPlayer(final PlayerInfo player, final SocialInteractionsScreen.Page page) {
        UUID playerId = player.getProfile().id();
        String playerName = player.getProfile().name();
        for (PlayerEntry playerEntry : this.players) {
            if (playerEntry.playerId().equals(playerId)) {
                playerEntry.setRemoved(false);
                return;
            }
        }
        if ((page != SocialInteractionsScreen.Page.ALL && !this.minecraft.getPlayerSocialManager().shouldHideMessageFrom(playerId)) || !this.filter.matchesFilter(playerName)) {
            return;
        }
        PlayerSocialManager.Visibility visibility = this.minecraft.getPlayerSocialManager().getVisibility(playerId);
        boolean chatReportable = player.hasVerifiableChat();
        Minecraft minecraft = this.minecraft;
        SocialInteractionsScreen socialInteractionsScreen = this.interactionsScreen;
        Objects.requireNonNull(player);
        PlayerEntry playerEntry2 = new PlayerEntry(minecraft, socialInteractionsScreen, playerId, playerName, visibility, this::getSkin, chatReportable);
        this.players.add(playerEntry2);
        if (this.interactionsTab != null) {
            this.interactionsTab.addEntry(playerEntry2, this.filter.isEmpty());
        }
    }

    public void removePlayer(final UUID id) {
        for (PlayerEntry playerEntry : this.players) {
            if (playerEntry.playerId().equals(id)) {
                playerEntry.setRemoved(true);
                return;
            }
        }
    }

    private static boolean isValidPlayerName(final String name) {
        if (name.isBlank()) {
            return false;
        }
        int firstCodepoint = name.codePointAt(0);
        return firstCodepoint == 95 || (firstCodepoint >= 97 && firstCodepoint <= 122) || ((firstCodepoint >= 65 && firstCodepoint <= 90) || (firstCodepoint >= 48 && firstCodepoint <= 57));
    }
}
