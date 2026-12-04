package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.response.FriendData;
import com.mojang.authlib.services.response.FriendDto;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerSocialManager.class */
public class PlayerSocialManager {
    private static final Component FRIEND_ACTION_FAILED_MESSAGE = Component.translatable("gui.friends.error.failed.message");
    private static final Component FRIEND_ACTION_RATE_LIMITED_MESSAGE = Component.translatable("gui.friends.error.rateLimited.message");
    private static final Component FRIEND_ACTION_UNKNOWN_PROFILE = Component.translatable("gui.friends.error.user_may_lack_active_profile");
    private static final Component FRIEND_ACTION_UNAUTHORIZED = Component.translatable("gui.friends.error.unauthorized");
    private static final Component FRIEND_ACTION_UNAVAILABLE_MESSAGE = Component.translatable("gui.friends.error.unavailable.message");
    private final Minecraft minecraft;
    private final UserApiService service;
    private final FriendsService friendsService;
    private final PresenceHandler presenceHandler;
    private boolean onlineMode;
    private final RemoteFriendListUpdateHandler remoteFriendListUpdateHandler;
    private boolean friendListEnabled;
    private boolean allowFriendRequests;
    private final Set<UUID> hiddenPlayers = new HashSet();
    private final Map<String, UUID> discoveredNamesToUUID = new HashMap();
    private CompletableFuture<?> pendingBlockListRefresh = CompletableFuture.completedFuture(null);

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerSocialManager$FriendState.class */
    public enum FriendState {
        FRIENDS,
        NOT_FRIENDS,
        REQUEST_SENT,
        REQUEST_RECEIVED
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerSocialManager$Visibility.class */
    public enum Visibility {
        NORMAL,
        MUTED,
        BLOCKED
    }

    public PlayerSocialManager(final Minecraft minecraft, final UserApiService service, final FriendsService friendsService, final RemoteFriendListUpdateHandler remoteFriendListUpdateHandler) {
        this.minecraft = minecraft;
        this.service = service;
        this.friendsService = friendsService;
        this.remoteFriendListUpdateHandler = remoteFriendListUpdateHandler;
        this.friendListEnabled = minecraft.friendsEnabled();
        this.allowFriendRequests = minecraft.allowFriendRequests();
        this.presenceHandler = new PresenceHandler(minecraft, friendsService);
    }

    public void addFriendListUpdateListener(final Runnable listener) {
        this.remoteFriendListUpdateHandler.addUpdateListener(listener);
    }

    public void removeFriendListUpdateListener(final Runnable listener) {
        this.remoteFriendListUpdateHandler.removeUpdateListener(listener);
    }

    public List<PlayerData> getFriends() {
        return remap(this.remoteFriendListUpdateHandler.getLatestFriendData().friends());
    }

    public List<PlayerData> getIncomingRequests() {
        return remap(this.remoteFriendListUpdateHandler.getLatestFriendData().incomingRequests());
    }

    public List<PlayerData> getOutgoingRequests() {
        return remap(this.remoteFriendListUpdateHandler.getLatestFriendData().outgoingRequests());
    }

    public RemoteFriendListUpdateHandler.State getFriendListState() {
        return this.remoteFriendListUpdateHandler.getState();
    }

    public void hidePlayer(final UUID id) {
        this.hiddenPlayers.add(id);
    }

    public void showPlayer(final UUID id) {
        this.hiddenPlayers.remove(id);
    }

    public boolean shouldHideMessageFrom(final UUID id) {
        return isHidden(id) || isBlocked(id);
    }

    public boolean isHidden(final UUID id) {
        return this.hiddenPlayers.contains(id);
    }

    public void startOnlineMode() {
        this.onlineMode = true;
        CompletableFuture<?> completableFuture = this.pendingBlockListRefresh;
        UserApiService userApiService = this.service;
        Objects.requireNonNull(userApiService);
        this.pendingBlockListRefresh = completableFuture.thenRunAsync(this::refreshBlockList, (Executor) Util.nonCriticalIoPool());
    }

    public void stopOnlineMode() {
        this.onlineMode = false;
    }

    public boolean isBlocked(final UUID id) {
        if (!this.onlineMode) {
            return false;
        }
        this.pendingBlockListRefresh.join();
        return this.service.isBlockedPlayer(id);
    }

    public Visibility getVisibility(final UUID id) {
        if (isBlocked(id)) {
            return Visibility.BLOCKED;
        }
        if (isHidden(id)) {
            return Visibility.MUTED;
        }
        return Visibility.NORMAL;
    }

    public Set<UUID> getHiddenPlayers() {
        return this.hiddenPlayers;
    }

    public UUID getDiscoveredUUID(final String name) {
        return this.discoveredNamesToUUID.getOrDefault(name, Util.NIL_UUID);
    }

    public void addPlayer(final PlayerInfo info) {
        GameProfile gameProfile = info.getProfile();
        this.discoveredNamesToUUID.put(gameProfile.name(), gameProfile.id());
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof SocialInteractionsScreen) {
            SocialInteractionsScreen screen2 = (SocialInteractionsScreen) screen;
            screen2.onAddPlayer(info);
        }
    }

    public CompletableFuture<FriendsService.ResultCode> sendFriendRequest(final String name) {
        return runAction(() -> {
            return this.friendsService.sendFriendRequest(name);
        });
    }

    public CompletableFuture<FriendsService.ResultCode> sendFriendRequest(final UUID playerID) {
        return runAction(() -> {
            return this.friendsService.sendFriendRequest(playerID);
        });
    }

    public void removePlayer(final UUID id) {
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof SocialInteractionsScreen) {
            SocialInteractionsScreen screen2 = (SocialInteractionsScreen) screen;
            screen2.onRemovePlayer(id);
        }
    }

    public CompletableFuture<FriendsService.ResultCode> removeFriend(final UUID id) {
        return runAction(() -> {
            return this.friendsService.removeFriend(id);
        });
    }

    public CompletableFuture<FriendsService.ResultCode> acceptIncomingFriendRequest(final UUID id) {
        return runAction(() -> {
            return this.friendsService.acceptIncomingFriendRequest(id);
        });
    }

    public CompletableFuture<FriendsService.ResultCode> declineIncomingFriendRequest(final UUID id) {
        return runAction(() -> {
            return this.friendsService.declineIncomingFriendRequest(id);
        });
    }

    public CompletableFuture<FriendsService.ResultCode> revokeOutgoingFriendRequest(final UUID id) {
        return runAction(() -> {
            return this.friendsService.revokeOutgoingFriendRequest(id);
        });
    }

    public CompletableFuture<FriendsService.ResultCode> updateFriendSettings(final boolean friendsListEnabled, final boolean allowInvites) {
        return runAction(() -> {
            return this.friendsService.updateFriendSettings(friendsListEnabled, allowInvites);
        });
    }

    private CompletableFuture<FriendsService.ResultCode> runAction(final Supplier<FriendsService.ResultCode> action) {
        return CompletableFuture.supplyAsync(() -> {
            FriendsService.ResultCode result = (FriendsService.ResultCode) action.get();
            handleResult(result);
            return result;
        }, Util.ioPool()).thenComposeAsync(result -> {
            if (result == FriendsService.ResultCode.SUCCESS) {
                return this.remoteFriendListUpdateHandler.forceUpdate().thenApply(r3 -> {
                    return result;
                });
            }
            return CompletableFuture.completedFuture(result);
        }, (Executor) Util.ioPool());
    }

    private void handleResult(final FriendsService.ResultCode result) {
        if (result != FriendsService.ResultCode.SUCCESS) {
            showFailureToast(result);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.gui.screens.social.PlayerSocialManager$1  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerSocialManager$1.class */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode = new int[FriendsService.ResultCode.values().length];

        static {
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.TOO_MANY_REQUESTS.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UNKNOWN_PROFILE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UNAUTHORIZED.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.SERVICE_NOT_AVAILABLE.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.ERROR.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.FORBIDDEN.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.SUCCESS.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.UPGRADE_NEEDED.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.CONNECTION_ISSUE.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.TEMPORARY_UNAVAILABLE.ordinal()] = 10;
            } catch (NoSuchFieldError e10) {
            }
            try {
                $SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[FriendsService.ResultCode.GENERIC_ERROR.ordinal()] = 11;
            } catch (NoSuchFieldError e11) {
            }
        }
    }

    private void showFailureToast(final FriendsService.ResultCode resultCode) {
        Component component;
        switch (AnonymousClass1.$SwitchMap$com$mojang$authlib$services$FriendsService$ResultCode[resultCode.ordinal()]) {
            case 1:
                component = FRIEND_ACTION_RATE_LIMITED_MESSAGE;
                break;
            case 2:
                component = FRIEND_ACTION_UNKNOWN_PROFILE;
                break;
            case 3:
                component = FRIEND_ACTION_UNAUTHORIZED;
                break;
            case 4:
                component = FRIEND_ACTION_UNAVAILABLE_MESSAGE;
                break;
            case 5:
            case 6:
                component = FRIEND_ACTION_FAILED_MESSAGE;
                break;
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                component = null;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        Component title = component;
        if (title == null) {
            return;
        }
        this.minecraft.execute(() -> {
            SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), SystemToast.SystemToastId.FRIEND_SYSTEM_NOTIFICATION, title, null);
        });
    }

    public boolean isFriendListEnabled() {
        return this.friendListEnabled;
    }

    public void setFriendListEnabled(final boolean friendListEnabled) {
        this.friendListEnabled = friendListEnabled;
        if (friendListEnabled) {
            this.remoteFriendListUpdateHandler.start();
        } else {
            this.remoteFriendListUpdateHandler.stop();
        }
    }

    public boolean isAllowFriendRequests() {
        return this.allowFriendRequests;
    }

    public void setAllowFriendRequests(final boolean allowFriendRequests) {
        this.allowFriendRequests = allowFriendRequests;
    }

    public PresenceHandler getPresenceHandler() {
        return this.presenceHandler;
    }

    private boolean containsFriendDto(final List<FriendDto> friendDtoList, final UUID uuid) {
        for (FriendDto friendDto : friendDtoList) {
            if (friendDto.profileId().equals(uuid)) {
                return true;
            }
        }
        return false;
    }

    public boolean isFriend(final UUID uuid) {
        return containsFriendDto(this.remoteFriendListUpdateHandler.getLatestFriendData().friends(), uuid);
    }

    public FriendState getFriendState(final UUID uuid) {
        if (isFriend(uuid)) {
            return FriendState.FRIENDS;
        }
        FriendData friendData = this.remoteFriendListUpdateHandler.getLatestFriendData();
        if (containsFriendDto(friendData.outgoingRequests(), uuid)) {
            return FriendState.REQUEST_SENT;
        }
        if (containsFriendDto(friendData.incomingRequests(), uuid)) {
            return FriendState.REQUEST_RECEIVED;
        }
        return FriendState.NOT_FRIENDS;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerSocialManager$PlayerData.class */
    public static final class PlayerData extends Record {
        private final UUID id;
        private final String name;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.social.PlayerSocialManager.PlayerData.equals(java.lang.Object):boolean");
        }

        public PlayerData(UUID id, String name) {
            this.id = id;
            this.name = name;
        }

        public UUID id() {
            return this.id;
        }

        public String name() {
            return this.name;
        }
    }

    private static List<PlayerData> remap(final List<FriendDto> friends) {
        return friends.stream().map(friend -> {
            return new PlayerData(friend.profileId(), friend.name());
        }).toList();
    }
}
