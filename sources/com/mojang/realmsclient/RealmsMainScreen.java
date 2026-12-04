package com.mojang.realmsclient;

import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsAvailability;
import com.mojang.realmsclient.client.Ping;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RegionPingResult;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RealmsHeader;
import com.mojang.realmsclient.gui.RealmsServerList;
import com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsJoinRealmWithCodeScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPdpScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.RealmsButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.GameType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen.class */
public class RealmsMainScreen extends RealmsScreen {
    private static final Identifier INFO_SPRITE = Identifier.withDefaultNamespace("icon/info");
    private static final Identifier NEW_REALM_SPRITE = Identifier.withDefaultNamespace("icon/new_realm");
    private static final Identifier EXPIRED_SPRITE = Identifier.withDefaultNamespace("realm_status/expired");
    private static final Identifier EXPIRES_SOON_SPRITE = Identifier.withDefaultNamespace("realm_status/expires_soon");
    private static final Identifier OPEN_SPRITE = Identifier.withDefaultNamespace("realm_status/open");
    private static final Identifier CLOSED_SPRITE = Identifier.withDefaultNamespace("realm_status/closed");
    public static final Identifier HARDCORE_MODE_SPRITE = Identifier.withDefaultNamespace("hud/heart/hardcore_full");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier NO_REALMS_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/no_realms.png");
    private static final Component TITLE = Component.translatable("menu.online");
    private static final Component LOADING_TEXT = Component.translatable("mco.selectServer.loading");
    private static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized");
    private static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
    private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
    private static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
    private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
    private static final Component LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
    private static final Component CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
    private static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
    private static final Component SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
    private static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
    private static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
    private static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
    private static final Component UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
    private static final Component NO_REALMS_TEXT = Component.translatable("mco.selectServer.noRealms");
    private static final Component ADD_REALM_TEXT = Component.translatable("mco.selectServer.purchase");
    private static final Component FREE_TRIAL = Component.translatable("mco.selectServer.freeTrial");
    private static final Component INCOMPATIBLE_POPUP_TITLE = Component.translatable("mco.compatibility.incompatible.popup.title");
    private static final Component INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE = Component.translatable("mco.compatibility.incompatible.releaseType.popup.message");
    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_COLUMNS = 3;
    private static final int BUTTON_SPACING = 4;
    private static final int CONTENT_WIDTH = 308;
    private static final int LOGO_PADDING = 5;
    private static final int HEADER_HEIGHT = 44;
    private static final int FOOTER_PADDING = 11;
    private static final int NEW_REALM_SPRITE_WIDTH = 40;
    private static final int NEW_REALM_SPRITE_HEIGHT = 20;
    private static final boolean SNAPSHOT;
    private static boolean snapshotToggle;
    private final CompletableFuture<RealmsAvailability.Result> availability;
    private DataFetcher.Subscription dataSubscription;
    private final Set<UUID> handledSeenNotifications;
    private static boolean regionsPinged;
    private final RateLimiter inviteNarrationLimiter;
    private final Screen lastScreen;
    private Button playButton;
    private Button backButton;
    private Button renewButton;
    private Button configureButton;
    private Button leaveButton;
    private RealmSelectionList realmSelectionList;
    private RealmsServerList serverList;
    private List<RealmsServer> availableSnapshotServers;
    private RealmsServerPlayerLists onlinePlayersPerRealm;
    private boolean redirectToPdpIfNoRealms;
    private boolean trialAvailable;
    private final List<RealmsNotification> notifications;
    private final RealmsHeader header;
    private Button addRealmButton;
    private LayoutState activeLayoutState;
    private HeaderAndFooterLayout layout;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$LayoutState.class */
    public enum LayoutState {
        LOADING,
        NO_REALMS,
        LIST
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$RealmsCall.class */
    public interface RealmsCall<T> {
        T request(RealmsClient realmsClient) throws RealmsServiceException;
    }

    static {
        SNAPSHOT = !SharedConstants.getCurrentVersion().stable();
        snapshotToggle = SNAPSHOT;
    }

    public RealmsMainScreen(final Screen lastScreen) {
        super(TITLE);
        this.availability = RealmsAvailability.get();
        this.handledSeenNotifications = new HashSet();
        this.availableSnapshotServers = List.of();
        this.onlinePlayersPerRealm = new RealmsServerPlayerLists(Map.of());
        this.notifications = new ArrayList();
        this.lastScreen = lastScreen;
        this.redirectToPdpIfNoRealms = (lastScreen instanceof TitleScreen) && Minecraft.getInstance().gui.screen() == lastScreen;
        this.header = new RealmsHeader(this, this::openJoinRealmScreen);
        this.inviteNarrationLimiter = RateLimiter.create(0.01666666753590107d);
    }

    /* JADX WARN: Type inference failed for: r1v10, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v14, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v20, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.serverList = new RealmsServerList(this.minecraft);
        this.realmSelectionList = new RealmSelectionList(this);
        this.playButton = createPlayButton();
        this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, button -> {
            configureClicked(getSelectedServer());
        }).width(100).build();
        this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, button2 -> {
            onRenew(getSelectedServer());
        }).width(100).build();
        this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, button3 -> {
            leaveClicked(getSelectedServer());
        }).width(100).build();
        this.addRealmButton = createAddRealmButton();
        this.backButton = Button.builder(CommonComponents.GUI_BACK, button4 -> {
            onClose();
        }).width(100).build();
        updateLayout(LayoutState.LOADING);
        updateButtonStates();
        this.availability.thenAcceptAsync(result -> {
            Screen errorScreen = result.createErrorScreen(this.lastScreen);
            if (errorScreen == null) {
                this.dataSubscription = initDataFetcher(this.minecraft.realmsDataFetcher());
            } else {
                this.minecraft.gui.setScreen(errorScreen);
            }
        }, this.screenExecutor);
    }

    public static boolean isSnapshot() {
        return SNAPSHOT && snapshotToggle;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.layout != null) {
            this.realmSelectionList.updateSize(this.width, this.layout);
            this.layout.arrangeElements();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    private void updateLayout() {
        if (this.serverList.isEmpty() && this.availableSnapshotServers.isEmpty() && this.notifications.isEmpty()) {
            updateLayout(LayoutState.NO_REALMS);
        } else {
            updateLayout(LayoutState.LIST);
        }
    }

    private void updateLayout(final LayoutState state) {
        updateLayout(state, false);
    }

    private void updateLayout(final LayoutState state, final boolean force) {
        if (!force && this.activeLayoutState == state) {
            return;
        }
        if (this.layout != null) {
            this.layout.visitWidgets(x$0 -> {
                this.removeWidget(x$0);
            });
        }
        this.layout = createLayout(state);
        this.activeLayoutState = state;
        this.layout.visitWidgets(x$02 -> {
            this.addRenderableWidget(x$02);
        });
        repositionElements();
    }

    private HeaderAndFooterLayout createLayout(final LayoutState state) {
        HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
        layout.setHeaderHeight(44);
        layout.addToHeader(createHeader());
        Layout footer = createFooter(state);
        footer.arrangeElements();
        layout.setFooterHeight(footer.getHeight() + 22);
        layout.addToFooter(footer);
        switch (state.ordinal()) {
            case 0:
                layout.addToContents(new LoadingDotsWidget(this.font, LOADING_TEXT));
                break;
            case 1:
                layout.addToContents(createNoRealmsContent());
                break;
            case 2:
                layout.addToContents(this.realmSelectionList);
                break;
        }
        return layout;
    }

    private Layout createHeader() {
        return this.header.createLayout(realmsLogo(), 44, 4);
    }

    /* JADX WARN: Type inference failed for: r0v4, types: [net.minecraft.client.gui.components.Button$Builder] */
    private Button createAddRealmButton() {
        if (this.trialAvailable) {
            return new RealmsButton(0, 0, 100, 20, FREE_TRIAL, button -> {
                openRealmsPdp();
            });
        }
        return Button.builder(ADD_REALM_TEXT, button2 -> {
            openRealmsPdp();
        }).size(100, 20).build();
    }

    /* JADX WARN: Type inference failed for: r0v7, types: [net.minecraft.client.gui.components.Button$Builder] */
    private Button createPlayButton() {
        Button.OnPress onPress = button -> {
            play(getSelectedServer(), this);
        };
        if (this.trialAvailable) {
            return Button.builder(PLAY_TEXT, onPress).width(100).build();
        }
        return new RealmsButton(0, 0, 100, 20, PLAY_TEXT, onPress);
    }

    private Layout createFooter(final LayoutState state) {
        GridLayout footer = new GridLayout().spacing(4);
        GridLayout.RowHelper helper = footer.createRowHelper(3);
        if (RealmsClient.ENVIRONMENT == RealmsClient.Environment.STAGE) {
            helper.addChild(CycleButton.booleanBuilder(Component.literal("Snapshot"), Component.literal("Release"), snapshotToggle).create(0, 0, 100, 20, Component.literal("Realm"), button, value -> {
                snapshotToggle = value.booleanValue();
                this.availableSnapshotServers = List.of();
                debugRefreshDataFetchers();
            }), 3, helper.newCellSettings().alignHorizontallyCenter());
        }
        if (state == LayoutState.LIST) {
            helper.addChild(this.playButton);
            helper.addChild(this.configureButton);
            helper.addChild(this.renewButton);
            helper.addChild(this.leaveButton);
        }
        helper.addChild(this.addRealmButton);
        helper.addChild(this.backButton);
        return footer;
    }

    private LinearLayout createNoRealmsContent() {
        LinearLayout content = LinearLayout.vertical().spacing(8);
        content.defaultCellSetting().alignHorizontallyCenter();
        content.addChild(ImageWidget.texture(130, 64, NO_REALMS_LOCATION, 130, 64));
        content.addChild(FocusableTextWidget.builder(NO_REALMS_TEXT, this.font).maxWidth(CONTENT_WIDTH).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build());
        return content;
    }

    private void updateButtonStates() {
        RealmsServer server = getSelectedServer();
        boolean serverSelected = server != null;
        this.addRealmButton.active = this.activeLayoutState != LayoutState.LOADING;
        this.header.setJoinRealmButtonActive(this.activeLayoutState != LayoutState.LOADING);
        this.playButton.active = serverSelected && server.shouldPlayButtonBeActive();
        if (!this.playButton.active && serverSelected && server.state == RealmsServer.State.CLOSED) {
            this.playButton.setTooltip(Tooltip.create(RealmsServer.WORLD_CLOSED_COMPONENT));
        }
        this.renewButton.active = serverSelected && shouldRenewButtonBeActive(server);
        this.leaveButton.active = serverSelected && shouldLeaveButtonBeActive(server);
        this.configureButton.active = serverSelected && shouldConfigureButtonBeActive(server);
    }

    private boolean shouldRenewButtonBeActive(final RealmsServer server) {
        return server.expired && isSelfOwnedServer(server);
    }

    private boolean shouldConfigureButtonBeActive(final RealmsServer server) {
        return isSelfOwnedServer(server) && server.state != RealmsServer.State.UNINITIALIZED;
    }

    private boolean shouldLeaveButtonBeActive(final RealmsServer server) {
        return !isSelfOwnedServer(server);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        if (this.dataSubscription != null) {
            this.dataSubscription.tick();
        }
    }

    public static void refreshPendingInvites() {
        Minecraft.getInstance().realmsDataFetcher().pendingInvitesTask.reset();
    }

    public static void refreshServerList() {
        Minecraft.getInstance().realmsDataFetcher().serverListUpdateTask.reset();
    }

    private void debugRefreshDataFetchers() {
        for (DataFetcher.Task<?> task : this.minecraft.realmsDataFetcher().getTasks()) {
            task.reset();
        }
    }

    private DataFetcher.Subscription initDataFetcher(final RealmsDataFetcher dataSource) {
        DataFetcher.Subscription result = dataSource.dataFetcher.createSubscription();
        result.subscribe(dataSource.serverListUpdateTask, updatedServers -> {
            this.serverList.updateServersList(updatedServers.serverList());
            this.availableSnapshotServers = updatedServers.availableSnapshotServers();
            refreshListAndLayout();
            openPdpIfNoRealms();
            boolean ownsNonExpiredRealmServer = false;
            Iterator i$ = this.serverList.iterator();
            while (i$.hasNext()) {
                RealmsServer retrievedServer = i$.next();
                if (isSelfOwnedNonExpiredServer(retrievedServer)) {
                    ownsNonExpiredRealmServer = true;
                }
            }
            if (!regionsPinged && ownsNonExpiredRealmServer) {
                regionsPinged = true;
                pingRegions();
            }
        });
        callRealmsClient((v0) -> {
            return v0.getNotifications();
        }, retrievedNotifications -> {
            this.notifications.clear();
            this.notifications.addAll(retrievedNotifications);
            Iterator i$ = retrievedNotifications.iterator();
            while (true) {
                if (!i$.hasNext()) {
                    break;
                }
                RealmsNotification notification = (RealmsNotification) i$.next();
                if (notification instanceof RealmsNotification.InfoPopup) {
                    RealmsNotification.InfoPopup popup = (RealmsNotification.InfoPopup) notification;
                    PopupScreen popupScreen = popup.buildScreen(this, this::dismissNotification);
                    if (popupScreen != null) {
                        this.minecraft.gui.setScreen(popupScreen);
                        markNotificationsAsSeen(List.of(notification));
                        break;
                    }
                }
            }
            if (!this.notifications.isEmpty() && this.activeLayoutState != LayoutState.LOADING) {
                refreshListAndLayout();
            }
        });
        result.subscribe(dataSource.pendingInvitesTask, numberOfPendingInvites -> {
            this.header.setPendingInvites(numberOfPendingInvites.intValue());
            if (numberOfPendingInvites.intValue() > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
                this.minecraft.getNarrator().saySystemNow(Component.translatable("mco.configure.world.invite.narration", numberOfPendingInvites));
            }
        });
        result.subscribe(dataSource.trialAvailabilityTask, (v1) -> {
            setTrialAvailable(v1);
        });
        result.subscribe(dataSource.onlinePlayersTask, playerList -> {
            this.onlinePlayersPerRealm = playerList;
        });
        result.subscribe(dataSource.newsTask, news -> {
            dataSource.newsManager.updateUnreadNews(news);
            this.header.setNews(dataSource.newsManager.newsLink(), dataSource.newsManager.hasUnreadNews());
        });
        return result;
    }

    private void markNotificationsAsSeen(final Collection<RealmsNotification> notifications) {
        List<UUID> seenNotifications = new ArrayList<>(notifications.size());
        for (RealmsNotification notification : notifications) {
            if (!notification.seen() && !this.handledSeenNotifications.contains(notification.uuid())) {
                seenNotifications.add(notification.uuid());
            }
        }
        if (!seenNotifications.isEmpty()) {
            callRealmsClient(realmsClient -> {
                realmsClient.notificationsSeen(seenNotifications);
                return null;
            }, ignored -> {
                this.handledSeenNotifications.addAll(seenNotifications);
            });
        }
    }

    private static <T> void callRealmsClient(final RealmsCall<T> supplier, final Consumer<T> callback) {
        Minecraft minecraft = Minecraft.getInstance();
        CompletableFuture.supplyAsync(() -> {
            try {
                return supplier.request(RealmsClient.getOrCreate(minecraft));
            } catch (RealmsServiceException e) {
                throw new RuntimeException(e);
            }
        }, Util.nonCriticalIoPool()).thenAcceptAsync((Consumer) callback, (Executor) minecraft).exceptionally(e -> {
            LOGGER.error("Failed to execute call to Realms Service", e);
            return null;
        });
    }

    private void refreshListAndLayout() {
        this.realmSelectionList.refreshEntries(this);
        updateLayout();
        updateButtonStates();
    }

    private void openPdpIfNoRealms() {
        if (!this.redirectToPdpIfNoRealms) {
            return;
        }
        this.redirectToPdpIfNoRealms = false;
        if (this.serverList.isEmpty() && this.availableSnapshotServers.isEmpty() && this.minecraft.gui.screen() == this) {
            this.minecraft.gui.setScreen(new RealmsPdpScreen(this.lastScreen, this.trialAvailable, this::openJoinRealmScreen, () -> {
                this.minecraft.gui.setScreen(this);
            }));
        }
    }

    private void setTrialAvailable(final boolean trialAvailable) {
        if (this.trialAvailable == trialAvailable) {
            return;
        }
        this.trialAvailable = trialAvailable;
        this.addRealmButton = createAddRealmButton();
        this.playButton = createPlayButton();
        updateLayout(this.activeLayoutState, true);
        updateButtonStates();
    }

    private void pingRegions() {
        Util.nonCriticalIoPool().execute(() -> {
            List<RegionPingResult> regionPingResultList = Ping.pingAllRegions();
            RealmsClient client = RealmsClient.getOrCreate();
            PingResult pingResult = new PingResult(regionPingResultList, getOwnedNonExpiredRealmIds());
            try {
                client.sendPingResults(pingResult);
            } catch (Throwable t) {
                LOGGER.warn("Could not send ping result to Realms: ", t);
            }
        });
    }

    private List<Long> getOwnedNonExpiredRealmIds() {
        List<Long> ids = new ArrayList<>();
        Iterator<RealmsServer> it = this.serverList.iterator();
        while (it.hasNext()) {
            RealmsServer server = it.next();
            if (isSelfOwnedNonExpiredServer(server)) {
                ids.add(Long.valueOf(server.id));
            }
        }
        return ids;
    }

    private void onRenew(final RealmsServer server) {
        if (server != null) {
            CommonLinks.ExtensionReference reference = server.expiredTrial ? CommonLinks.ExtensionReference.EXPIRED_TRIAL : CommonLinks.ExtensionReference.EXPIRED_REALM;
            URI extensionUrl = CommonLinks.extendRealms(server.remoteSubscriptionId, this.minecraft.getUser().getProfileId(), reference);
            this.minecraft.gui.setScreen(new ConfirmLinkScreen(result -> {
                if (result) {
                    Blaze3D.openUri(extensionUrl);
                } else {
                    this.minecraft.gui.setScreen(this);
                }
            }, extensionUrl, true));
        }
    }

    private void configureClicked(final RealmsServer selectedServer) {
        if (selectedServer != null && this.minecraft.isLocalPlayer(selectedServer.ownerUUID)) {
            this.minecraft.gui.setScreen(new RealmsConfigureWorldScreen(this, selectedServer.id));
        }
    }

    private void leaveClicked(final RealmsServer selectedServer) {
        if (selectedServer != null && !this.minecraft.isLocalPlayer(selectedServer.ownerUUID)) {
            Component popupMessage = Component.translatable("mco.configure.world.leave.question.line1");
            this.minecraft.gui.setScreen(RealmsPopups.infoPopupScreen(this, popupMessage, popupScreen -> {
                leaveServer(selectedServer);
            }));
        }
    }

    private RealmsServer getSelectedServer() {
        E selected = this.realmSelectionList.getSelected();
        if (selected instanceof ServerEntry) {
            ServerEntry entry = (ServerEntry) selected;
            return entry.getServer();
        }
        return null;
    }

    /* JADX WARN: Type inference failed for: r0v0, types: [com.mojang.realmsclient.RealmsMainScreen$1] */
    private void leaveServer(final RealmsServer server) {
        new Thread(this, "Realms-leave-server") { // from class: com.mojang.realmsclient.RealmsMainScreen.1
            final /* synthetic */ RealmsMainScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                try {
                    RealmsClient client = RealmsClient.getOrCreate();
                    client.uninviteMyselfFrom(server.id);
                    this.this$0.minecraft.execute(RealmsMainScreen::refreshServerList);
                } catch (RealmsServiceException e) {
                    RealmsMainScreen.LOGGER.error("Couldn't configure world", e);
                    this.this$0.minecraft.execute(() -> {
                        this.this$0.minecraft.gui.setScreen(new RealmsGenericErrorScreen(e, this.this$0));
                    });
                }
            }
        }.start();
        this.minecraft.gui.setScreen(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissNotification(final UUID uuid) {
        callRealmsClient(realmsClient -> {
            realmsClient.notificationsDismiss(List.of(uuid));
            return null;
        }, ignored -> {
            this.notifications.removeIf(notification -> {
                return notification.dismissable() && uuid.equals(notification.uuid());
            });
            refreshListAndLayout();
        });
    }

    public void resetScreen() {
        this.realmSelectionList.setSelected((Entry) null);
        refreshServerList();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        switch (this.activeLayoutState.ordinal()) {
            case 0:
                return CommonComponents.joinForNarration(super.getNarrationMessage(), LOADING_TEXT);
            case 1:
                return CommonComponents.joinForNarration(super.getNarrationMessage(), NO_REALMS_TEXT);
            case 2:
                return super.getNarrationMessage();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (isSnapshot()) {
            graphics.text(this.font, "Minecraft " + SharedConstants.getCurrentVersion().name(), 2, this.height - 10, -1);
        }
        switch (RealmsClient.ENVIRONMENT) {
            case STAGE:
                extractEnvironment(graphics, "STAGE!", CommonColors.YELLOW);
                return;
            case LOCAL:
                extractEnvironment(graphics, "LOCAL!", -8388737);
                return;
            default:
                return;
        }
    }

    private void openRealmsPdp() {
        this.minecraft.gui.setScreen(new RealmsPdpScreen(this, this.trialAvailable, this::openJoinRealmScreen));
    }

    private void openJoinRealmScreen() {
        Screen lastScreen = this.minecraft.gui.screen();
        if (lastScreen != null) {
            this.minecraft.gui.setScreen(new RealmsJoinRealmWithCodeScreen(lastScreen, () -> {
                this.minecraft.gui.setScreen(this);
                resetScreen();
            }));
        }
    }

    public static void play(final RealmsServer server, final Screen cancelScreen) {
        play(server, cancelScreen, false);
    }

    public static void play(final RealmsServer server, final Screen cancelScreen, final boolean skipCompatibility) {
        if (server != null) {
            if (!isSnapshot() || skipCompatibility || server.isMinigameActive()) {
                Minecraft.getInstance().gui.setScreen(new RealmsLongRunningMcoTaskScreen(cancelScreen, new GetServerDetailsTask(cancelScreen, server)));
                return;
            }
            switch (server.compatibility) {
                case COMPATIBLE:
                    Minecraft.getInstance().gui.setScreen(new RealmsLongRunningMcoTaskScreen(cancelScreen, new GetServerDetailsTask(cancelScreen, server)));
                    return;
                case UNVERIFIABLE:
                    confirmToPlay(server, cancelScreen, Component.translatable("mco.compatibility.unverifiable.title").withColor(CommonColors.SOFT_YELLOW), Component.translatable("mco.compatibility.unverifiable.message"), CommonComponents.GUI_CONTINUE);
                    return;
                case NEEDS_DOWNGRADE:
                    confirmToPlay(server, cancelScreen, Component.translatable("selectWorld.backupQuestion.downgrade").withColor(CommonColors.SOFT_RED), Component.translatable("mco.compatibility.downgrade.description", Component.literal(server.activeVersion).withColor(CommonColors.SOFT_YELLOW), Component.literal(SharedConstants.getCurrentVersion().name()).withColor(CommonColors.SOFT_YELLOW)), Component.translatable("mco.compatibility.downgrade"));
                    return;
                case NEEDS_UPGRADE:
                    upgradeRealmAndPlay(server, cancelScreen);
                    return;
                case INCOMPATIBLE:
                    Minecraft.getInstance().gui.setScreen(new PopupScreen.Builder(cancelScreen, INCOMPATIBLE_POPUP_TITLE).addMessage(Component.translatable("mco.compatibility.incompatible.series.popup.message", Component.literal(server.activeVersion).withColor(CommonColors.SOFT_YELLOW), Component.literal(SharedConstants.getCurrentVersion().name()).withColor(CommonColors.SOFT_YELLOW))).addButton(CommonComponents.GUI_BACK, (v0) -> {
                        v0.onClose();
                    }).build());
                    return;
                case RELEASE_TYPE_INCOMPATIBLE:
                    Minecraft.getInstance().gui.setScreen(new PopupScreen.Builder(cancelScreen, INCOMPATIBLE_POPUP_TITLE).addMessage(INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE).addButton(CommonComponents.GUI_BACK, (v0) -> {
                        v0.onClose();
                    }).build());
                    return;
                default:
                    return;
            }
        }
    }

    private static void confirmToPlay(final RealmsServer server, final Screen lastScreen, final Component title, final Component message, final Component confirmButton) {
        Minecraft.getInstance().gui.setScreen(new PopupScreen.Builder(lastScreen, title).addMessage(message).addButton(confirmButton, popupScreen -> {
            Minecraft.getInstance().gui.setScreen(new RealmsLongRunningMcoTaskScreen(lastScreen, new GetServerDetailsTask(lastScreen, server)));
            refreshServerList();
        }).addButton(CommonComponents.GUI_CANCEL, (v0) -> {
            v0.onClose();
        }).build());
    }

    private static void upgradeRealmAndPlay(final RealmsServer server, final Screen cancelScreen) {
        Component translatable;
        Component title = Component.translatable("mco.compatibility.upgrade.title").withColor(CommonColors.SOFT_YELLOW);
        Component confirmButton = Component.translatable("mco.compatibility.upgrade");
        Component serverVersion = Component.literal(server.activeVersion).withColor(CommonColors.SOFT_YELLOW);
        Component clientVersion = Component.literal(SharedConstants.getCurrentVersion().name()).withColor(CommonColors.SOFT_YELLOW);
        if (isSelfOwnedServer(server)) {
            translatable = Component.translatable("mco.compatibility.upgrade.description", serverVersion, clientVersion);
        } else {
            translatable = Component.translatable("mco.compatibility.upgrade.friend.description", serverVersion, clientVersion);
        }
        Component message = translatable;
        confirmToPlay(server, cancelScreen, title, message, confirmButton);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$RealmSelectionList.class */
    public class RealmSelectionList extends ObjectSelectionList<Entry> {
        final /* synthetic */ RealmsMainScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public RealmSelectionList(final RealmsMainScreen this$0) {
            super(Minecraft.getInstance(), this$0.width, this$0.height, 0, 36);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((RealmSelectionList) selected);
            this.this$0.updateButtonStates();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public int getRowWidth() {
            return 300;
        }

        private void refreshEntries(final RealmsMainScreen realmsMainScreen) {
            Entry previouslySelected = (Entry) getSelected();
            clearEntries();
            Iterator<RealmsNotification> it = this.this$0.notifications.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                RealmsNotification notification = it.next();
                if (notification instanceof RealmsNotification.VisitUrl) {
                    RealmsNotification.VisitUrl visitUrl = (RealmsNotification.VisitUrl) notification;
                    addEntriesForNotification(visitUrl, realmsMainScreen, previouslySelected);
                    this.this$0.markNotificationsAsSeen(List.of(notification));
                    break;
                }
            }
            refreshServerEntries(previouslySelected);
        }

        private void addEntriesForNotification(final RealmsNotification.VisitUrl visitUrl, final RealmsMainScreen realmsMainScreen, final Entry previouslySelected) {
            Component message = visitUrl.getMessage();
            int messageHeight = this.this$0.font.wordWrapHeight(message, NotificationMessageEntry.textWidth(getRowWidth()));
            NotificationMessageEntry entry = new NotificationMessageEntry(this.this$0, realmsMainScreen, messageHeight, message, visitUrl);
            addEntry(entry, 38 + messageHeight);
            if (previouslySelected instanceof NotificationMessageEntry) {
                NotificationMessageEntry notificationMessageEntry = (NotificationMessageEntry) previouslySelected;
                if (notificationMessageEntry.getText().equals(message)) {
                    setSelected((Entry) entry);
                }
            }
        }

        private void refreshServerEntries(final Entry previouslySelected) {
            Entry entry;
            for (RealmsServer eligibleForSnapshotServer : this.this$0.availableSnapshotServers) {
                addEntry(new AvailableSnapshotEntry(this.this$0, eligibleForSnapshotServer));
            }
            Iterator<RealmsServer> it = this.this$0.serverList.iterator();
            while (it.hasNext()) {
                RealmsServer server = it.next();
                if (RealmsMainScreen.isSnapshot() && !server.isSnapshotRealm()) {
                    if (server.state != RealmsServer.State.UNINITIALIZED) {
                        entry = new ParentEntry(this.this$0, server);
                    }
                } else {
                    entry = new ServerEntry(this.this$0, server);
                }
                addEntry(entry);
                if (previouslySelected instanceof ServerEntry) {
                    ServerEntry serverEntry = (ServerEntry) previouslySelected;
                    if (serverEntry.serverData.id == server.id) {
                        setSelected(entry);
                    }
                }
            }
        }
    }

    public static Component getVersionComponent(final String version, final boolean isCompatible) {
        return getVersionComponent(version, isCompatible ? CommonColors.GRAY : CommonColors.SOFT_RED);
    }

    public static Component getVersionComponent(final String version, final int color) {
        if (StringUtils.isBlank(version)) {
            return CommonComponents.EMPTY;
        }
        return Component.literal(version).withColor(color);
    }

    public static Component getGameModeComponent(final int gameMode, final boolean hardcore) {
        if (hardcore) {
            return Component.translatable("gameMode.hardcore").withColor(CommonColors.RED);
        }
        return GameType.byId(gameMode).getLongDisplayName();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$Entry.class */
    public abstract class Entry extends ObjectSelectionList.Entry<Entry> {
        protected static final int STATUS_LIGHT_WIDTH = 10;
        private static final int STATUS_LIGHT_HEIGHT = 28;
        protected static final int PADDING_X = 7;
        protected static final int PADDING_Y = 2;
        final /* synthetic */ RealmsMainScreen this$0;

        private Entry(final RealmsMainScreen this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        protected void extractStatusLights(final RealmsServer serverData, final GuiGraphicsExtractor graphics, final int rowRight, final int rowTop) {
            int x = (rowRight - 10) - 7;
            int y = rowTop + 2;
            if (serverData.expired) {
                extractRealmStatus(graphics, x, y, RealmsMainScreen.EXPIRED_SPRITE, () -> {
                    return RealmsMainScreen.SERVER_EXPIRED_TOOLTIP;
                });
            } else if (serverData.state == RealmsServer.State.CLOSED) {
                extractRealmStatus(graphics, x, y, RealmsMainScreen.CLOSED_SPRITE, () -> {
                    return RealmsMainScreen.SERVER_CLOSED_TOOLTIP;
                });
            } else if (RealmsMainScreen.isSelfOwnedServer(serverData) && serverData.daysLeft < 7) {
                extractRealmStatus(graphics, x, y, RealmsMainScreen.EXPIRES_SOON_SPRITE, () -> {
                    if (serverData.daysLeft <= 0) {
                        return RealmsMainScreen.SERVER_EXPIRES_SOON_TOOLTIP;
                    }
                    if (serverData.daysLeft == 1) {
                        return RealmsMainScreen.SERVER_EXPIRES_IN_DAY_TOOLTIP;
                    }
                    return Component.translatable("mco.selectServer.expires.days", Integer.valueOf(serverData.daysLeft));
                });
            } else if (serverData.state == RealmsServer.State.OPEN) {
                extractRealmStatus(graphics, x, y, RealmsMainScreen.OPEN_SPRITE, () -> {
                    return RealmsMainScreen.SERVER_OPEN_TOOLTIP;
                });
            }
        }

        private void extractRealmStatus(final GuiGraphicsExtractor graphics, final int x, final int y, final Identifier sprite, final Supplier<Component> tooltip) {
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 10, 28);
            if (this.this$0.realmSelectionList.isMouseOver(graphics.mouseX(), graphics.mouseY()) && graphics.mouseX() >= x && graphics.mouseX() <= x + 10 && graphics.mouseY() >= y && graphics.mouseY() <= y + 28) {
                graphics.setTooltipForNextFrame(tooltip.get(), graphics.mouseX(), graphics.mouseY());
            }
        }

        protected void extractFirstLine(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft, final int rowWidth, final int serverNameColor, final RealmsServer serverData) {
            int textX = textX(rowLeft);
            int firstLineY = firstLineY(rowTop);
            Component versionComponent = RealmsMainScreen.getVersionComponent(serverData.activeVersion, serverData.isCompatible());
            int versionTextX = versionTextX(rowLeft, rowWidth, versionComponent);
            extractClampedString(graphics, serverData.getName(), textX, firstLineY, versionTextX, serverNameColor);
            if (versionComponent != CommonComponents.EMPTY && !serverData.isMinigameActive()) {
                graphics.text(this.this$0.font, versionComponent, versionTextX, firstLineY, CommonColors.GRAY);
            }
        }

        protected void extractSecondLine(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft, final int rowWidth, final RealmsServer serverData) {
            int textX = textX(rowLeft);
            int firstLineY = firstLineY(rowTop);
            int secondLineY = secondLineY(firstLineY);
            String minigameName = serverData.getMinigameName();
            boolean minigameActive = serverData.isMinigameActive();
            if (minigameActive && minigameName != null) {
                Component minigameNameComponent = Component.literal(minigameName).withStyle(ChatFormatting.GRAY);
                graphics.text(this.this$0.font, Component.translatable("mco.selectServer.minigameName", minigameNameComponent).withColor(CommonColors.SOFT_YELLOW), textX, secondLineY, -1);
                return;
            }
            int maxX = extractGameMode(serverData, graphics, rowLeft, rowWidth, firstLineY);
            extractClampedString(graphics, serverData.getDescription(), textX, secondLineY(firstLineY), maxX, CommonColors.GRAY);
        }

        protected void extractThirdLine(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft, final RealmsServer server) {
            int textX = textX(rowLeft);
            int firstLineY = firstLineY(rowTop);
            int thirdLineY = thirdLineY(firstLineY);
            if (!RealmsMainScreen.isSelfOwnedServer(server)) {
                graphics.text(this.this$0.font, server.owner, textX, thirdLineY(firstLineY), CommonColors.GRAY);
            } else if (server.expired) {
                Component expirationText = server.expiredTrial ? RealmsMainScreen.TRIAL_EXPIRED_TEXT : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
                graphics.text(this.this$0.font, expirationText, textX, thirdLineY, CommonColors.SOFT_RED);
            }
        }

        protected void extractClampedString(final GuiGraphicsExtractor graphics, final String string, final int x, final int y, final int maxX, final int color) {
            if (string == null) {
                return;
            }
            int availableSpace = maxX - x;
            if (this.this$0.font.width(string) > availableSpace) {
                String clampedName = this.this$0.font.plainSubstrByWidth(string, availableSpace - this.this$0.font.width("... "));
                graphics.text(this.this$0.font, clampedName + "...", x, y, color);
                return;
            }
            graphics.text(this.this$0.font, string, x, y, color);
        }

        protected int versionTextX(final int rowLeft, final int rowWidth, final Component versionComponent) {
            return ((rowLeft + rowWidth) - this.this$0.font.width(versionComponent)) - 20;
        }

        protected int gameModeTextX(final int rowLeft, final int rowWidth, final Component versionComponent) {
            return ((rowLeft + rowWidth) - this.this$0.font.width(versionComponent)) - 20;
        }

        protected int extractGameMode(final RealmsServer server, final GuiGraphicsExtractor graphics, final int rowLeft, final int rowWidth, final int firstLineY) {
            boolean hardcore = server.isHardcore;
            int gameMode = server.gameMode;
            int x = rowLeft;
            if (GameType.isValidId(gameMode)) {
                Component gameModeComponent = RealmsMainScreen.getGameModeComponent(gameMode, hardcore);
                x = gameModeTextX(rowLeft, rowWidth, gameModeComponent);
                graphics.text(this.this$0.font, gameModeComponent, x, secondLineY(firstLineY), CommonColors.GRAY);
            }
            if (hardcore) {
                x -= 10;
                graphics.blitSprite(GuiPipeline.TEXTURED, RealmsMainScreen.HARDCORE_MODE_SPRITE, x, secondLineY(firstLineY), 8, 8);
            }
            return x;
        }

        protected int firstLineY(final int rowTop) {
            return rowTop + 1;
        }

        protected int lineHeight() {
            Objects.requireNonNull(this.this$0.font);
            return 2 + 9;
        }

        protected int textX(final int rowLeft) {
            return rowLeft + 36 + 2;
        }

        protected int secondLineY(final int firstLineY) {
            return firstLineY + lineHeight();
        }

        protected int thirdLineY(final int firstLineY) {
            return firstLineY + (lineHeight() * 2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$NotificationMessageEntry.class */
    public class NotificationMessageEntry extends Entry {
        private static final int SIDE_MARGINS = 40;
        public static final int PADDING = 7;
        public static final int HEIGHT_WITHOUT_TEXT = 38;
        private final Component text;
        private final List<AbstractWidget> children;
        private final CrossButton dismissButton;
        private final MultiLineTextWidget textWidget;
        private final GridLayout gridLayout;
        private final FrameLayout textFrame;
        private final Button button;
        private int lastEntryWidth;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NotificationMessageEntry(final RealmsMainScreen this$0, final RealmsMainScreen realmsMainScreen, final int messageHeight, final Component text, final RealmsNotification.VisitUrl notification) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.children = new ArrayList();
            this.lastEntryWidth = -1;
            this.text = text;
            this.gridLayout = new GridLayout();
            this.gridLayout.addChild((GridLayout) ImageWidget.sprite(20, 20, RealmsMainScreen.INFO_SPRITE), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
            this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
            this.textFrame = (FrameLayout) this.gridLayout.addChild((GridLayout) new FrameLayout(0, messageHeight), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
            this.textWidget = (MultiLineTextWidget) this.textFrame.addChild((FrameLayout) new MultiLineTextWidget(text, this$0.font).setCentered(true), this.textFrame.newChildLayoutSettings().alignHorizontallyCenter().alignVerticallyTop());
            this.gridLayout.addChild(SpacerElement.width(40), 0, 2);
            if (notification.dismissable()) {
                this.dismissButton = (CrossButton) this.gridLayout.addChild((GridLayout) new CrossButton(b -> {
                    this$0.dismissNotification(notification.uuid());
                }, Component.translatable("mco.notification.dismiss")), 0, 2, this.gridLayout.newCellSettings().alignHorizontallyRight().padding(0, 7, 7, 0));
            } else {
                this.dismissButton = null;
            }
            this.button = (Button) this.gridLayout.addChild((GridLayout) notification.buildOpenLinkButton(realmsMainScreen), 1, 1, this.gridLayout.newCellSettings().alignHorizontallyCenter().padding(4));
            this.button.setOverrideRenderHighlightedSprite(() -> {
                return Boolean.valueOf(this.button.isHighlighted() || (isFocused() && this$0.minecraft.getLastInputType().isKeyboard()));
            });
            GridLayout gridLayout = this.gridLayout;
            List<AbstractWidget> list = this.children;
            Objects.requireNonNull(list);
            gridLayout.visitWidgets((v1) -> {
                r1.add(v1);
            });
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (this.button.keyPressed(event)) {
                return true;
            }
            if (this.dismissButton != null && this.dismissButton.keyPressed(event)) {
                return true;
            }
            return super.keyPressed(event);
        }

        private void updateEntryWidth() {
            int entryWidth = getWidth();
            if (this.lastEntryWidth != entryWidth) {
                refreshLayout(entryWidth);
                this.lastEntryWidth = entryWidth;
            }
        }

        private void refreshLayout(final int entryWidth) {
            int width = textWidth(entryWidth);
            this.textFrame.setMinWidth(width);
            this.textWidget.setMaxWidth(width);
            this.gridLayout.arrangeElements();
        }

        public static int textWidth(final int rowWidth) {
            return rowWidth - 80;
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            this.gridLayout.setPosition(getContentX(), getContentY());
            updateEntryWidth();
            this.children.forEach(child -> {
                child.extractRenderState(graphics);
            });
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if ((this.dismissButton != null && this.dismissButton.mouseClicked(event, doubleClick)) || this.button.mouseClicked(event, doubleClick)) {
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        public Component getText() {
            return this.text;
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return getText();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$AvailableSnapshotEntry.class */
    public class AvailableSnapshotEntry extends Entry {
        private static final Component START_SNAPSHOT_REALM = Component.translatable("mco.snapshot.start");
        private static final int TEXT_PADDING = 5;
        private final WidgetTooltipHolder tooltip;
        private final RealmsServer parent;
        final /* synthetic */ RealmsMainScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AvailableSnapshotEntry(final RealmsMainScreen this$0, final RealmsServer parent) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.tooltip = new WidgetTooltipHolder();
            this.parent = parent;
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.tooltip")));
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            graphics.blitSprite(GuiPipeline.TEXTURED, RealmsMainScreen.NEW_REALM_SPRITE, getContentX() - 5, getContentYMiddle() - 10, 40, 20);
            int contentYMiddle = getContentYMiddle();
            Objects.requireNonNull(this.this$0.font);
            int textYPos = contentYMiddle - (9 / 2);
            graphics.text(this.this$0.font, START_SNAPSHOT_REALM, (getContentX() + 40) - 2, textYPos - 5, -8388737);
            graphics.text(this.this$0.font, Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server")), (getContentX() + 40) - 2, textYPos + 5, CommonColors.GRAY);
            this.tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), hovered, isFocused() && this.this$0.minecraft.gui.screen() == this.this$0, new ScreenRectangle(getContentX(), getContentY(), getContentWidth(), getContentHeight()));
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                addSnapshotRealm();
                return true;
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isSelection()) {
                addSnapshotRealm();
                return false;
            }
            return super.keyPressed(event);
        }

        private void addSnapshotRealm() {
            this.this$0.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            this.this$0.minecraft.gui.setScreen(new PopupScreen.Builder(this.this$0, Component.translatable("mco.snapshot.createSnapshotPopup.title")).addMessage(Component.translatable("mco.snapshot.createSnapshotPopup.text")).addButton(Component.translatable("mco.selectServer.create"), popupScreen -> {
                this.this$0.minecraft.gui.setScreen(new RealmsCreateRealmScreen(this.this$0, this.parent, true));
            }).addButton(CommonComponents.GUI_CANCEL, (v0) -> {
                v0.onClose();
            }).build());
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return Component.translatable("gui.narrate.button", CommonComponents.joinForNarration(START_SNAPSHOT_REALM, Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server"))));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$ParentEntry.class */
    public class ParentEntry extends Entry {
        private final RealmsServer server;
        private final WidgetTooltipHolder tooltip;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ParentEntry(final RealmsMainScreen this$0, final RealmsServer server) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.tooltip = new WidgetTooltipHolder();
            this.server = server;
            if (!server.expired) {
                this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.parent.tooltip")));
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            extractStatusLights(this.server, graphics, getContentRight(), getContentY());
            RealmsUtil.extractPlayerFace(graphics, getContentX(), getContentY(), 32, this.server.ownerUUID);
            extractFirstLine(graphics, getContentY(), getContentX(), getContentWidth(), CommonColors.GRAY, this.server);
            extractSecondLine(graphics, getContentY(), getContentX(), getContentWidth(), this.server);
            extractThirdLine(graphics, getContentY(), getContentX(), this.server);
            this.tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), hovered, isFocused(), new ScreenRectangle(getContentX(), getContentY(), getContentWidth(), getContentHeight()));
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return Component.literal((String) Objects.requireNonNullElse(this.server.name, "unknown server"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$ServerEntry.class */
    public class ServerEntry extends Entry {
        private static final Component ONLINE_PLAYERS_TOOLTIP_HEADER = Component.translatable("mco.onlinePlayers");
        private static final int PLAYERS_ONLINE_SPRITE_SIZE = 9;
        private static final int PLAYERS_ONLINE_SPRITE_SEPARATION = 3;
        private static final int SKIN_HEAD_LARGE_WIDTH = 36;
        private final RealmsServer serverData;
        private final WidgetTooltipHolder tooltip;
        final /* synthetic */ RealmsMainScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ServerEntry(final RealmsMainScreen this$0, final RealmsServer serverData) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.tooltip = new WidgetTooltipHolder();
            this.serverData = serverData;
            boolean selfOwnedServer = RealmsMainScreen.isSelfOwnedServer(serverData);
            if (RealmsMainScreen.isSnapshot() && selfOwnedServer && serverData.isSnapshotRealm()) {
                this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.paired", serverData.parentWorldName)));
            } else if (!selfOwnedServer && serverData.needsDowngrade()) {
                this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.friendsRealm.downgrade", serverData.activeVersion)));
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                graphics.blitSprite(GuiPipeline.TEXTURED, RealmsMainScreen.NEW_REALM_SPRITE, getContentX() - 5, getContentYMiddle() - 10, 40, 20);
                int contentYMiddle = getContentYMiddle();
                Objects.requireNonNull(this.this$0.font);
                int textYPos = contentYMiddle - (9 / 2);
                graphics.text(this.this$0.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, (getContentX() + 40) - 2, textYPos, -8388737);
                return;
            }
            RealmsUtil.extractPlayerFace(graphics, getContentX(), getContentY(), 32, this.serverData.ownerUUID);
            extractFirstLine(graphics, getContentY(), getContentX(), getContentWidth(), -1, this.serverData);
            extractSecondLine(graphics, getContentY(), getContentX(), getContentWidth(), this.serverData);
            extractThirdLine(graphics, getContentY(), getContentX(), this.serverData);
            extractStatusLights(this.serverData, graphics, getContentRight(), getContentY());
            boolean hasTooltip = extractOnlinePlayers(graphics, getContentY(), getContentX(), getContentWidth(), getContentHeight());
            if (!hasTooltip) {
                this.tooltip.refreshTooltipForNextRenderPass(graphics, graphics.mouseX(), graphics.mouseY(), hovered, isFocused(), new ScreenRectangle(getContentX(), getContentY(), getContentWidth(), getContentHeight()));
            }
        }

        private boolean extractOnlinePlayers(final GuiGraphicsExtractor graphics, final int rowTop, final int rowLeft, final int rowWidth, final int rowHeight) {
            List<PlayerSkinRenderCache.RenderInfo> tooltipEntries;
            List<ResolvableProfile> profileResults = this.this$0.onlinePlayersPerRealm.getProfileResultsFor(this.serverData.id);
            int playerCount = profileResults.size();
            if (playerCount > 0) {
                int playersOnlineXEnd = (rowLeft + rowWidth) - 21;
                int playersOnlineY = ((rowTop + rowHeight) - 9) - 2;
                int playerOnlineWidth = (9 * playerCount) + (3 * (playerCount - 1));
                int playersOnlineXStart = playersOnlineXEnd - playerOnlineWidth;
                if (graphics.mouseX() >= playersOnlineXStart && graphics.mouseX() <= playersOnlineXEnd && graphics.mouseY() >= playersOnlineY && graphics.mouseY() <= playersOnlineY + 9) {
                    tooltipEntries = new ArrayList<>(playerCount);
                } else {
                    tooltipEntries = null;
                }
                PlayerSkinRenderCache skinCache = this.this$0.minecraft.playerSkinRenderCache();
                for (int i = 0; i < profileResults.size(); i++) {
                    ResolvableProfile profile = profileResults.get(i);
                    PlayerSkinRenderCache.RenderInfo profileRenderInfo = skinCache.getOrDefault(profile);
                    int xPos = playersOnlineXStart + (12 * i);
                    PlayerFaceExtractor.extractRenderState(graphics, profileRenderInfo.playerSkin(), xPos, playersOnlineY, 9);
                    if (tooltipEntries != null) {
                        tooltipEntries.add(profileRenderInfo);
                    }
                }
                if (tooltipEntries != null) {
                    graphics.setTooltipForNextFrame(this.this$0.font, List.of(ONLINE_PLAYERS_TOOLTIP_HEADER), Optional.of(new ClientActivePlayersTooltip.ActivePlayersTooltip(tooltipEntries)), graphics.mouseX(), graphics.mouseY());
                    return true;
                }
                return false;
            }
            return false;
        }

        private void playRealm() {
            this.this$0.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            RealmsMainScreen.play(this.serverData, this.this$0);
        }

        private void createUninitializedRealm() {
            this.this$0.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            RealmsCreateRealmScreen createScreen = new RealmsCreateRealmScreen(this.this$0, this.serverData, this.serverData.isSnapshotRealm());
            this.this$0.minecraft.gui.setScreen(createScreen);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
        public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
            if (event.isLeftMouse()) {
                if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                    createUninitializedRealm();
                    return true;
                } else if (this.serverData.shouldPlayButtonBeActive() && doubleClick && isFocused()) {
                    playRealm();
                    return true;
                } else {
                    return true;
                }
            }
            return false;
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (event.isSelection()) {
                if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                    createUninitializedRealm();
                    return true;
                } else if (this.serverData.shouldPlayButtonBeActive()) {
                    playRealm();
                    return true;
                }
            }
            return super.keyPressed(event);
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
                return RealmsMainScreen.UNITIALIZED_WORLD_NARRATION;
            }
            return Component.translatable("narrator.select", Objects.requireNonNullElse(this.serverData.name, "unknown server"));
        }

        public RealmsServer getServer() {
            return this.serverData;
        }
    }

    private static boolean isSelfOwnedServer(final RealmsServer serverData) {
        return Minecraft.getInstance().isLocalPlayer(serverData.ownerUUID);
    }

    private boolean isSelfOwnedNonExpiredServer(final RealmsServer serverData) {
        return isSelfOwnedServer(serverData) && !serverData.expired;
    }

    private void extractEnvironment(final GuiGraphicsExtractor graphics, final String text, final int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate((this.width / 2) - 25, 20.0f);
        graphics.pose().rotate(-0.34906584f);
        graphics.pose().scale(1.5f, 1.5f);
        graphics.text(this.font, text, 0, 0, color);
        graphics.pose().popMatrix();
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/RealmsMainScreen$CrossButton.class */
    private static class CrossButton extends ImageButton {
        private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/cross_button"), Identifier.withDefaultNamespace("widget/cross_button_highlighted"));

        protected CrossButton(final Button.OnPress onPress, final Component tooltip) {
            super(0, 0, 14, 14, SPRITES, onPress);
            setTooltip(Tooltip.create(tooltip));
        }
    }
}
