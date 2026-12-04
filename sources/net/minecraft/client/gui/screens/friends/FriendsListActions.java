package net.minecraft.client.gui.screens.friends;

import com.google.common.util.concurrent.Runnables;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListActions.class */
public class FriendsListActions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component ERROR_TOAST_GENERIC = Component.translatable("gui.friends.toast.generic_error");
    private final Minecraft minecraft;
    private final Map<UUID, Action> pendingFriendActions = new HashMap();
    private Runnable startFriendAction = Runnables.doNothing();
    private Runnable refreshFriendsList = Runnables.doNothing();
    private final Runnable updateListener = () -> {
        this.refreshFriendsList.run();
    };

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/friends/FriendsListActions$Action.class */
    public enum Action {
        NONE,
        ADD_FRIEND,
        REMOVE_FRIEND,
        ACCEPT_INCOMING,
        DECLINE_INCOMING,
        REVOKE_OUTGOING
    }

    public FriendsListActions(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addFriendListUpdateListener(final Runnable startFriendAction, final Runnable refreshFriendsList) {
        this.startFriendAction = startFriendAction;
        this.refreshFriendsList = refreshFriendsList;
        this.minecraft.getPlayerSocialManager().addFriendListUpdateListener(this.updateListener);
    }

    public void removeFriendListUpdateListener() {
        this.startFriendAction = Runnables.doNothing();
        this.refreshFriendsList = Runnables.doNothing();
        this.minecraft.getPlayerSocialManager().removeFriendListUpdateListener(this.updateListener);
    }

    public Action getPendingAction(final UUID friendId) {
        return this.pendingFriendActions.getOrDefault(friendId, Action.NONE);
    }

    public void sendFriendRequest(final UUID friendId) {
        performFriendAction(friendId, Action.ADD_FRIEND, (v0, v1) -> {
            return v0.sendFriendRequest(v1);
        });
    }

    public void removeFriend(final UUID friendId) {
        performFriendAction(friendId, Action.REMOVE_FRIEND, (v0, v1) -> {
            return v0.removeFriend(v1);
        });
    }

    public void acceptIncomingFriendRequest(final UUID profileId) {
        performFriendAction(profileId, Action.ACCEPT_INCOMING, (v0, v1) -> {
            return v0.acceptIncomingFriendRequest(v1);
        });
    }

    public void declineIncomingFriendRequest(final UUID profileId) {
        performFriendAction(profileId, Action.DECLINE_INCOMING, (v0, v1) -> {
            return v0.declineIncomingFriendRequest(v1);
        });
    }

    public void revokeOutgoingFriendRequest(final UUID profileId) {
        performFriendAction(profileId, Action.REVOKE_OUTGOING, (v0, v1) -> {
            return v0.revokeOutgoingFriendRequest(v1);
        });
    }

    private void performFriendAction(final UUID profileId, final Action action, final BiFunction<PlayerSocialManager, UUID, CompletableFuture<?>> operation) {
        this.startFriendAction.run();
        this.pendingFriendActions.put(profileId, action);
        operation.apply(this.minecraft.getPlayerSocialManager(), profileId).whenCompleteAsync(obj, th -> {
            this.pendingFriendActions.remove(profileId);
        }, (Executor) this.minecraft).thenRunAsync(this.updateListener, (Executor) this.minecraft).exceptionally(this::onActionFailed);
    }

    private Void onActionFailed(final Throwable ex) {
        LOGGER.error("Friend action failed", ex);
        this.minecraft.execute(() -> {
            SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), SystemToast.SystemToastId.FRIEND_SYSTEM_NOTIFICATION, ERROR_TOAST_GENERIC, null);
            this.refreshFriendsList.run();
        });
        return null;
    }
}
