package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.response.FriendData;
import com.mojang.authlib.services.response.FriendDto;
import com.mojang.authlib.services.response.FriendUpdateType;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.FriendToast;
import net.minecraft.client.gui.screens.Screen;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/RemoteFriendListUpdateHandler.class */
public final class RemoteFriendListUpdateHandler {
    private static final long BACKGROUND_INTERVAL_MULTIPLIER = 5;
    private final FriendsService friendsService;
    private final Minecraft minecraft;
    private ScheduledFuture<?> scheduledTick;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long POLL_INTERVAL_SECONDS = 1;
    private static final long FOREGROUND_INTERVAL_NANOS = TimeUnit.MINUTES.toNanos(POLL_INTERVAL_SECONDS);
    private final AtomicBoolean updateInProgress = new AtomicBoolean(false);
    private final AtomicBoolean enabled = new AtomicBoolean(false);
    private final Set<Runnable> updateListeners = new CopyOnWriteArraySet();
    private volatile long lastUpdateNanos = 0;
    private volatile FriendData latestFriendData = FriendData.empty();
    private volatile State state = State.LOADING;
    private volatile Set<FriendDto> knownFriends = new HashSet();
    private volatile Set<FriendDto> knownIncoming = new HashSet();
    private volatile Set<FriendDto> knownOutgoing = new HashSet();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Friends List");
        thread.setDaemon(true);
        return thread;
    });

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/RemoteFriendListUpdateHandler$State.class */
    public enum State {
        LOADING,
        UPGRADE_NEEDED,
        CONNECTION_ISSUE,
        USER_MAY_LACK_ACTIVE_PROFILE,
        UNAUTHORIZED,
        TEMPORARY_UNAVAILABLE,
        GENERIC_ERROR,
        SUCCESS
    }

    public RemoteFriendListUpdateHandler(final FriendsService friendsService, final Minecraft minecraft) {
        this.friendsService = friendsService;
        this.minecraft = minecraft;
    }

    private void runBackgroundTick() {
        if (this.updateInProgress.get() || !this.enabled.get()) {
            return;
        }
        long now = System.nanoTime();
        if (this.lastUpdateNanos == 0 || now - this.lastUpdateNanos >= getUpdateIntervalNanos()) {
            runUpdateFriendDataInternal();
        }
    }

    public FriendData getLatestFriendData() {
        return this.latestFriendData;
    }

    public State getState() {
        return this.state;
    }

    public void addUpdateListener(final Runnable listener) {
        this.updateListeners.add(listener);
    }

    public void removeUpdateListener(final Runnable listener) {
        this.updateListeners.remove(listener);
    }

    private long getUpdateIntervalNanos() {
        long foregroundNanos = ((Long) this.friendsService.getFriendsPollInterval().map((v0) -> {
            return v0.toNanos();
        }).orElse(Long.valueOf(FOREGROUND_INTERVAL_NANOS))).longValue();
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof PresenceAwareScreen) {
            return foregroundNanos;
        }
        return foregroundNanos * BACKGROUND_INTERVAL_MULTIPLIER;
    }

    void runUpdateFriendDataInternal() {
        if (!this.updateInProgress.compareAndSet(false, true)) {
            LOGGER.debug("Attempted to run Friends List update but update is already in progress");
            return;
        }
        LOGGER.debug("Performing Friends List update");
        AtomicReference<FriendData> friendData = new AtomicReference<>(FriendData.empty());
        boolean shouldNotifyListeners = false;
        try {
            FriendsService friendsService = this.friendsService;
            Objects.requireNonNull(friendData);
            FriendsService.ResultCode resultCode = friendsService.getFriendData((v1) -> {
                r1.set(v1);
            });
            State newState = mapResultCodeToState(resultCode);
            State previousState = this.state;
            boolean stateTransition = previousState != newState;
            this.state = newState;
            if (resultCode != FriendsService.ResultCode.SUCCESS) {
                LOGGER.warn("Friends List update failed with result code: {}", resultCode);
                shouldNotifyListeners = true;
                if (shouldNotifyListeners) {
                    return;
                }
                return;
            }
            FriendData data = friendData.get();
            this.latestFriendData = data;
            boolean dataChanged = detectChangesAndShowToast(data, previousState);
            boolean shouldNotifyListeners2 = dataChanged || stateTransition;
            this.updateInProgress.set(false);
            this.lastUpdateNanos = System.nanoTime();
            if (shouldNotifyListeners2) {
                notifyListeners();
            }
        } catch (Throwable e) {
            try {
                LOGGER.warn("Failed to update friend data", e);
                this.updateInProgress.set(false);
                this.lastUpdateNanos = System.nanoTime();
                if (shouldNotifyListeners) {
                    notifyListeners();
                }
            } finally {
                this.updateInProgress.set(false);
                this.lastUpdateNanos = System.nanoTime();
                if (shouldNotifyListeners) {
                    notifyListeners();
                }
            }
        }
    }

    private static State mapResultCodeToState(final FriendsService.ResultCode resultCode) {
        switch (AnonymousClass1.$SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[resultCode.ordinal()]) {
            case 1:
            case 2:
            case 3:
            case 4:
                return State.TEMPORARY_UNAVAILABLE;
            case 5:
                return State.CONNECTION_ISSUE;
            case 6:
                return State.UPGRADE_NEEDED;
            case 7:
                return State.USER_MAY_LACK_ACTIVE_PROFILE;
            case 8:
                return State.UNAUTHORIZED;
            case 9:
            case 10:
                return State.GENERIC_ERROR;
            case 11:
                return State.SUCCESS;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private void notifyListeners() {
        if (this.updateListeners.isEmpty()) {
            return;
        }
        LOGGER.debug("Notifying {} Friends List update listeners", Integer.valueOf(this.updateListeners.size()));
        this.minecraft.execute(() -> {
            for (Runnable listener : this.updateListeners) {
                try {
                    listener.run();
                } catch (Throwable e) {
                    LOGGER.warn("Friends List callback failed", e);
                }
            }
        });
    }

    private boolean detectChangesAndShowToast(final FriendData friendData, final State previousState) {
        Set<FriendDto> currentFriends = new HashSet<>(friendData.friends());
        Set<FriendDto> currentIncoming = new HashSet<>(friendData.incomingRequests());
        Set<FriendDto> currentOutgoing = new HashSet<>(friendData.outgoingRequests());
        if (previousState != State.SUCCESS) {
            this.knownFriends = currentFriends;
            this.knownIncoming = currentIncoming;
            this.knownOutgoing = currentOutgoing;
            return true;
        }
        if (!isInGameAndToastsDisabled()) {
            for (FriendDto friendDto : currentFriends) {
                if (!this.knownFriends.contains(friendDto)) {
                    if (this.knownOutgoing.contains(friendDto) || this.knownIncoming.contains(friendDto)) {
                        emitToastWithSkin(friendDto.profileId(), friendDto.name(), FriendToast::showFriendRequestAccepted);
                    } else {
                        emitToastWithSkin(friendDto.profileId(), friendDto.name(), FriendToast::showFriendAdded);
                    }
                }
            }
            for (FriendDto friendDto2 : currentIncoming) {
                if (!this.knownIncoming.contains(friendDto2) && !currentFriends.contains(friendDto2)) {
                    emitToastWithSkin(friendDto2.profileId(), friendDto2.name(), FriendToast::showFriendRequestReceived);
                }
            }
            for (FriendDto friendDto3 : currentOutgoing) {
                if (!this.knownOutgoing.contains(friendDto3) && !currentFriends.contains(friendDto3)) {
                    this.minecraft.execute(() -> {
                        FriendToast.showFriendRequestSent(this.minecraft, friendDto3.name());
                    });
                }
            }
        }
        boolean hasChanges = (this.knownFriends.equals(currentFriends) && this.knownIncoming.equals(currentIncoming) && this.knownOutgoing.equals(currentOutgoing)) ? false : true;
        this.knownFriends = currentFriends;
        this.knownIncoming = currentIncoming;
        this.knownOutgoing = currentOutgoing;
        return hasChanges;
    }

    private boolean isInGameAndToastsDisabled() {
        return (this.minecraft.level == null || this.minecraft.options.inGameNotification().get().booleanValue()) ? false : true;
    }

    private void emitToastWithSkin(final UUID playerId, final String playerName, final FriendToast.SkinToastEmitter emitter) {
        this.minecraft.execute(() -> {
            emitter.emit(this.minecraft, playerName, playerId);
        });
    }

    public void applyFriendUpdate(final FriendUpdateType updateType, final FriendDto friend) {
        if (!this.enabled.get() || this.scheduler.isShutdown()) {
            return;
        }
        this.scheduler.execute(() -> {
            applyFriendUpdateInternal(updateType, friend);
        });
    }

    void applyFriendUpdateInternal(final FriendUpdateType updateType, final FriendDto friend) {
        FriendData friendData;
        if (this.state != State.SUCCESS) {
            return;
        }
        FriendData data = this.latestFriendData;
        UUID id = friend.profileId();
        switch (AnonymousClass1.$SwitchMap$com$mojang$authlib$services$response$FriendUpdateType[updateType.ordinal()]) {
            case 1:
                if (data.friends().stream().anyMatch(f -> {
                    return f.profileId().equals(id);
                })) {
                    friendData = data;
                    break;
                } else {
                    friendData = new FriendData(data.friends(), friendsWith(data.incomingRequests(), friend), data.outgoingRequests());
                    break;
                }
            case 2:
                friendData = new FriendData(friendsWith(data.friends(), friend), friendsWithout(data.incomingRequests(), id), friendsWithout(data.outgoingRequests(), id));
                break;
            case 3:
                friendData = new FriendData(data.friends(), data.incomingRequests(), friendsWithout(data.outgoingRequests(), id));
                break;
            case 4:
                friendData = new FriendData(friendsWithout(data.friends(), id), friendsWithout(data.incomingRequests(), id), friendsWithout(data.outgoingRequests(), id));
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        FriendData updated = friendData;
        if (updated.equals(data)) {
            return;
        }
        this.latestFriendData = updated;
        if (detectChangesAndShowToast(updated, State.SUCCESS)) {
            notifyListeners();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler$1  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/RemoteFriendListUpdateHandler$1.class */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode;
        static final /* synthetic */ int[] $SwitchMap$com$mojang$authlib$services$response$FriendUpdateType = new int[FriendUpdateType.values().length];

        static {
            try {
                $SwitchMap$com$mojang$authlib$services$response$FriendUpdateType[FriendUpdateType.ADD.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$FriendUpdateType[FriendUpdateType.ACCEPT.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$FriendUpdateType[FriendUpdateType.REJECT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$response$FriendUpdateType[FriendUpdateType.REMOVE.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode = new int[FriendsService.ResultCode.values().length];
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.TEMPORARY_UNAVAILABLE.ordinal()] = 1;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.FORBIDDEN.ordinal()] = 2;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.SERVICE_NOT_AVAILABLE.ordinal()] = 3;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.TOO_MANY_REQUESTS.ordinal()] = 4;
            } catch (NoSuchFieldError e8) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.CONNECTION_ISSUE.ordinal()] = 5;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UPGRADE_NEEDED.ordinal()] = 6;
            } catch (NoSuchFieldError e10) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UNKNOWN_PROFILE.ordinal()] = 7;
            } catch (NoSuchFieldError e11) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UNAUTHORIZED.ordinal()] = 8;
            } catch (NoSuchFieldError e12) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.GENERIC_ERROR.ordinal()] = 9;
            } catch (NoSuchFieldError e13) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.ERROR.ordinal()] = 10;
            } catch (NoSuchFieldError e14) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.SUCCESS.ordinal()] = 11;
            } catch (NoSuchFieldError e15) {
            }
        }
    }

    private List<FriendDto> friendsWithout(final List<FriendDto> friends, final UUID exclude) {
        return friends.stream().filter(friend -> {
            return !friend.profileId().equals(exclude);
        }).toList();
    }

    private List<FriendDto> friendsWith(final List<FriendDto> friends, final FriendDto addition) {
        List<FriendDto> updated = new ArrayList<>(friendsWithout(friends, addition.profileId()));
        updated.add(addition);
        return updated;
    }

    public CompletableFuture<Void> forceUpdate() {
        if (!this.enabled.get() || this.scheduler.isShutdown()) {
            return CompletableFuture.completedFuture(null);
        }
        CompletableFuture<Void> future = new CompletableFuture<>();
        try {
            this.scheduler.execute(() -> {
                try {
                    runUpdateFriendDataInternal();
                } finally {
                    future.complete(false);
                }
            });
        } catch (Throwable e) {
            LOGGER.warn("Failed to schedule forced Friends List update", e);
            future.complete(null);
        }
        return future;
    }

    public synchronized void start() {
        if (this.scheduler.isShutdown()) {
            LOGGER.warn("Attempted to start Friends List updater but scheduler is already shut down");
        } else if (!this.enabled.compareAndSet(false, true)) {
        } else {
            if (this.scheduledTick == null || this.scheduledTick.isCancelled() || this.scheduledTick.isDone()) {
                this.scheduledTick = this.scheduler.scheduleWithFixedDelay(this::runBackgroundTick, 0L, POLL_INTERVAL_SECONDS, TimeUnit.SECONDS);
            }
        }
    }

    public synchronized void stop() {
        this.enabled.set(false);
        if (this.scheduledTick != null) {
            this.scheduledTick.cancel(false);
            this.scheduledTick = null;
        }
    }

    public synchronized void close() {
        stop();
        this.scheduler.shutdownNow();
    }
}
