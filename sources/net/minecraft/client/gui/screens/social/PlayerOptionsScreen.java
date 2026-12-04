package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.services.response.PresenceStatus;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.friends.FriendsListActions;
import net.minecraft.client.gui.screens.friends.IncomingEntry;
import net.minecraft.client.gui.screens.friends.OutgoingEntry;
import net.minecraft.client.gui.screens.friends.PlayerProfileWidget;
import net.minecraft.client.gui.screens.reporting.ReportPlayerScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.PlayerSkin;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/social/PlayerOptionsScreen.class */
public class PlayerOptionsScreen extends Screen {
    private static final Identifier DRAFT_REPORT_SPRITE = Identifier.withDefaultNamespace("icon/draft_report");
    private static final Component TITLE = Component.translatable("gui.player_options.title");
    private static final Component UNFRIEND = Component.translatable("gui.player_options.unfriend");
    private static final Component CONFIRM_UNFRIEND = Component.translatable("gui.player_options.unfriend.confirm");
    private static final Component SEND_REQUEST = Component.translatable("gui.player_options.send_request");
    private static final Component CANCEL_REQUEST = Component.translatable("gui.player_options.cancel_request");
    private static final Component MUTE = Component.translatable("gui.player_options.mute");
    private static final Component UNMUTE = Component.translatable("gui.player_options.unmute");
    private static final Component REPORT = Component.translatable("gui.player_options.report");
    private static final Component EDIT_REPORT = Component.translatable("gui.player_options.edit_report");
    private static final Tooltip MUTE_TOOLTIP = Tooltip.create(Component.translatable("gui.player_options.mute.tooltip"));
    private static final Tooltip UNMUTE_TOOLTIP = Tooltip.create(Component.translatable("gui.player_options.unmute.tooltip"));
    private static final Tooltip REPORT_TOOLTIP = Tooltip.create(Component.translatable("gui.player_options.report.tooltip"));
    private static final Tooltip REPORT_DISABLED_TOOLTIP = Tooltip.create(Component.translatable("gui.player_options.report.tooltip.disabled"));
    private static final Tooltip EDIT_REPORT_TOOLTIP = Tooltip.create(Component.translatable("gui.player_options.edit_report.tooltip"));
    private static final int HEADER_HEIGHT = 21;
    private static final int HEADER_CONTENT_MARGIN = -2;
    private static final int FOOTER_HEIGHT = 33;
    private static final int SEPARATOR_HEIGHT = 2;
    private static final int HORIZONTAL_SPACING = 10;
    private static final int VERTICAL_SPACING = 6;
    private static final int PROFILE_BOTTOM_PADDING = 14;
    private static final int BIG_BUTTON_WIDTH = 200;
    private static final int SMALL_BUTTON_SPACING = 4;
    private static final int SMALL_BUTTON_WIDTH = 98;
    private static final int PLAYER_WIDTH = 110;
    private static final int PLAYER_HEIGHT = 160;
    private static final float PLAYER_ROTATION_SCALE = 0.0025f;
    private final Screen lastScreen;
    protected final UUID playerId;
    private final String playerName;
    private final FriendsListActions friendsListActions;
    private final Supplier<PlayerSkin> skinGetter;
    private final AvatarRenderState playerRenderState;
    private final HeaderAndFooterLayout layout;
    private LinearLayout contents;
    protected final PlayerProfileWidget profileWidget;
    private final SpriteIconButton friendButton;
    private final SpriteIconButton acceptFriendButton;
    private final SpriteIconButton declineFriendButton;
    private final Button muteButton;
    private final SpriteIconButton reportButton;
    private PlayerSocialManager.FriendState friendState;
    private boolean hasDraftReport;

    /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
    /* JADX WARN: Type inference failed for: r1v32, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
    /* JADX WARN: Type inference failed for: r1v42, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v46, types: [net.minecraft.client.gui.components.SpriteIconButton$Builder] */
    public PlayerOptionsScreen(final Screen lastScreen, final UUID playerId, final String playerName, final FriendsListActions friendsListActions, final Supplier<PlayerSkin> skinGetter, final boolean skinReportable, final boolean chatReportable, final boolean hasRecentMessages) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this, 21, 33);
        this.friendState = PlayerSocialManager.FriendState.NOT_FRIENDS;
        this.lastScreen = lastScreen;
        this.playerId = playerId;
        this.playerName = playerName;
        this.friendsListActions = friendsListActions;
        this.skinGetter = skinGetter;
        this.playerRenderState = createAvatarRenderState();
        ReportingContext reportingContext = this.minecraft.getReportingContext();
        boolean reportingEnabled = reportingContext.sender().isEnabled();
        refreshHasDraftReport(reportingContext);
        this.profileWidget = new PlayerProfileWidget(this.minecraft, playerId, playerName);
        this.friendButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(SEND_REQUEST, button -> {
            switch (this.friendState) {
                case FRIENDS:
                    confirmRemoveFriend();
                    return;
                case NOT_FRIENDS:
                    sendFriendRequest();
                    return;
                case REQUEST_SENT:
                    cancelFriendRequest();
                    return;
                default:
                    return;
            }
        }, SpriteIconButton.DisplayState.TEXT_ONLY).createNarration(supplier -> {
            switch (this.friendState) {
                case FRIENDS:
                    return Component.translatable("gui.friends.narration.button.unfriend", playerName);
                case NOT_FRIENDS:
                    return Component.translatable("gui.friends.narration.button.send_request", playerName);
                case REQUEST_SENT:
                    return Component.translatable("gui.friends.narration.button.cancel_request", playerName);
                case REQUEST_RECEIVED:
                    return Component.empty();
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        })).sprite(OutgoingEntry.REVOKE_SPRITE, 12, 12).width(200)).build();
        this.acceptFriendButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(IncomingEntry.ACCEPT, button2 -> {
            friendsListActions.acceptIncomingFriendRequest(playerId);
        }, SpriteIconButton.DisplayState.TEXT_AND_ICON).sprite(IncomingEntry.ACCEPT_SPRITE, 18, 18).tooltip(IncomingEntry.ACCEPT_TOOLTIP)).switchToLoadingAfterPress()).width(98)).build();
        this.declineFriendButton = ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) ((SpriteIconButton.Builder) SpriteIconButton.builder(IncomingEntry.REJECT, button3 -> {
            friendsListActions.declineIncomingFriendRequest(playerId);
        }, SpriteIconButton.DisplayState.TEXT_AND_ICON).sprite(IncomingEntry.REJECT_SPRITE, 18, 18).tooltip(IncomingEntry.REJECT_TOOLTIP)).switchToLoadingAfterPress()).width(98)).build();
        this.muteButton = Button.builder(MUTE, button4 -> {
            muteOrUnmute();
        }).width(200).build();
        this.reportButton = ((SpriteIconButton.Builder) SpriteIconButton.builder(REPORT, button5 -> {
            report(reportingContext, skinReportable, chatReportable, hasRecentMessages);
        }, SpriteIconButton.DisplayState.TEXT_ONLY).sprite(DRAFT_REPORT_SPRITE, 15, 15).width(200)).build();
        this.friendButton.setLoading(true);
        if (!reportingEnabled) {
            this.reportButton.active = false;
            this.reportButton.setTooltip(REPORT_DISABLED_TOOLTIP);
        }
    }

    private AvatarRenderState createAvatarRenderState() {
        AvatarRenderState state = new AvatarRenderState();
        EntityDimensions dimensions = EntityTypes.PLAYER.getDimensions();
        state.boundingBoxWidth = dimensions.width();
        state.boundingBoxHeight = dimensions.height();
        state.eyeHeight = dimensions.eyeHeight();
        return state;
    }

    public void refreshHasDraftReport(final ReportingContext reportingContext) {
        boolean newHasDraftReport = reportingContext.hasDraftReportFor(this.playerId);
        if (this.hasDraftReport != newHasDraftReport) {
            this.hasDraftReport = newHasDraftReport;
            if (isInitialized()) {
                refreshState();
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        super.added();
        refreshHasDraftReport(Minecraft.getInstance().getReportingContext());
        this.friendsListActions.addFriendListUpdateListener(this::startFriendAction, this::refreshState);
        if (isInitialized()) {
            refreshState();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.friendsListActions.removeFriendListUpdateListener();
        super.removed();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v27, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.setContentMarginTop(-2);
        this.layout.addTitleHeader(TITLE, this.font);
        this.contents = (LinearLayout) this.layout.addToContents(LinearLayout.horizontal().spacing(10));
        this.contents.defaultCellSetting().alignVerticallyMiddle();
        this.contents.addChild(new EntityPortraitWidget(110, 160, PLAYER_ROTATION_SCALE, this.playerRenderState));
        FrameLayout friendButtonGroup = new FrameLayout(200, 20);
        LinearLayout acceptDeclineButtons = (LinearLayout) friendButtonGroup.addChild(LinearLayout.horizontal().spacing(4));
        acceptDeclineButtons.addChild(this.acceptFriendButton);
        acceptDeclineButtons.addChild(this.declineFriendButton);
        friendButtonGroup.addChild(this.friendButton);
        LinearLayout widgets = (LinearLayout) this.contents.addChild(LinearLayout.vertical().spacing(6));
        widgets.addChild((LinearLayout) this.profileWidget, settings -> {
            settings.paddingBottom(14);
        });
        widgets.addChild(friendButtonGroup);
        widgets.addChild(this.muteButton);
        widgets.addChild(this.reportButton);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(200).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        refreshState();
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.contents != null) {
            FrameLayout.centerInRectangle(this.contents, this.layout.getX(), this.layout.getY() + this.layout.getHeaderHeight(), this.layout.getWidth(), this.layout.getContentHeight());
        }
    }

    private void refreshState() {
        PlayerSocialManager playerSocialManager = this.minecraft.getPlayerSocialManager();
        RemoteFriendListUpdateHandler.State state = playerSocialManager.getFriendListState();
        if (state == RemoteFriendListUpdateHandler.State.SUCCESS) {
            updateFriendButtons(playerSocialManager);
        } else {
            setFriendButtonStates(false, FriendsListActions.Action.NONE);
            this.friendButton.active = false;
        }
        if (playerSocialManager.isHidden(this.playerId)) {
            this.muteButton.setMessage(UNMUTE);
            this.muteButton.setTooltip(UNMUTE_TOOLTIP);
        } else {
            this.muteButton.setMessage(MUTE);
            this.muteButton.setTooltip(MUTE_TOOLTIP);
        }
        if (this.reportButton.active) {
            if (this.hasDraftReport) {
                this.reportButton.setMessage(EDIT_REPORT);
                this.reportButton.setTooltip(EDIT_REPORT_TOOLTIP);
                this.reportButton.setDisplayState(SpriteIconButton.DisplayState.TEXT_AND_ICON);
            } else {
                this.reportButton.setMessage(REPORT);
                this.reportButton.setTooltip(REPORT_TOOLTIP);
                this.reportButton.setDisplayState(SpriteIconButton.DisplayState.TEXT_ONLY);
            }
        }
        refreshDisplayedStatus(playerSocialManager);
    }

    protected void refreshDisplayedStatus(final PlayerSocialManager playerSocialManager) {
        ClientPacketListener connection = this.minecraft.getConnection();
        PresenceStatus presence = (connection == null || !connection.getOnlinePlayerIds().contains(this.playerId)) ? PresenceStatus.OFFLINE : PresenceStatus.ONLINE;
        this.profileWidget.statusWidget().applyPlayerStatus(new PlayerStatus(presence, playerSocialManager.getVisibility(this.playerId)));
    }

    private void updateFriendButtons(final PlayerSocialManager playerSocialManager) {
        FriendsListActions.Action pendingAction = this.friendsListActions.getPendingAction(this.playerId);
        this.friendState = playerSocialManager.getFriendState(this.playerId);
        if (this.friendState == PlayerSocialManager.FriendState.REQUEST_RECEIVED) {
            setFriendButtonStates(true, pendingAction);
            return;
        }
        switch (this.friendState) {
            case FRIENDS:
                this.friendButton.setMessage(UNFRIEND);
                this.friendButton.setDisplayState(SpriteIconButton.DisplayState.TEXT_ONLY);
                break;
            case NOT_FRIENDS:
                this.friendButton.setMessage(SEND_REQUEST);
                this.friendButton.setDisplayState(SpriteIconButton.DisplayState.TEXT_ONLY);
                break;
            case REQUEST_SENT:
                this.friendButton.setMessage(CANCEL_REQUEST);
                this.friendButton.setDisplayState(SpriteIconButton.DisplayState.TEXT_AND_ICON);
                break;
        }
        setFriendButtonStates(false, pendingAction);
    }

    private void setFriendButtonStates(final boolean incomingRequest, final FriendsListActions.Action pendingAction) {
        boolean nonePending = pendingAction == FriendsListActions.Action.NONE;
        if (incomingRequest) {
            this.acceptFriendButton.active = nonePending;
            this.declineFriendButton.active = nonePending;
            this.acceptFriendButton.setLoading(pendingAction == FriendsListActions.Action.ACCEPT_INCOMING);
            this.declineFriendButton.setLoading(pendingAction == FriendsListActions.Action.DECLINE_INCOMING);
        } else {
            this.friendButton.active = nonePending;
            switch (pendingAction) {
                case ADD_FRIEND:
                case REMOVE_FRIEND:
                case REVOKE_OUTGOING:
                    this.friendButton.setLoading(true);
                    break;
                default:
                    this.friendButton.setLoading(false);
                    break;
            }
        }
        this.friendButton.setVisible(!incomingRequest);
        this.acceptFriendButton.setVisible(incomingRequest);
        this.declineFriendButton.setVisible(incomingRequest);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        this.playerRenderState.ageInTicks += 1.0f;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        super.extractMenuBackground(graphics);
        boolean inWorld = this.minecraft.level != null;
        Identifier menuListBackground = inWorld ? Screen.INWORLD_MENU_LIST_BACKGROUND : Screen.MENU_LIST_BACKGROUND;
        graphics.blit(GuiPipeline.TEXTURED, menuListBackground, this.layout.getX(), this.layout.getHeaderHeight(), this.width, this.height - this.layout.getFooterHeight(), this.width, this.layout.getContentHeight(), 32, 32);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        this.playerRenderState.skin = this.skinGetter.get();
        super.extractRenderState(graphics);
        extractListSeparators(graphics, this.layout, 2);
    }

    private void startFriendAction() {
        this.friendButton.active = false;
        this.acceptFriendButton.active = false;
        this.declineFriendButton.active = false;
    }

    private void confirmRemoveFriend() {
        this.minecraft.gui.setScreen(new PopupScreen.Builder(this, UNFRIEND).addMessage(CONFIRM_UNFRIEND).addButton(CommonComponents.GUI_REMOVE, popupScreen -> {
            this.friendButton.setLoading(true);
            this.friendsListActions.removeFriend(this.playerId);
            this.minecraft.gui.setScreen(this);
        }).addButton(CommonComponents.GUI_CANCEL, popupScreen2 -> {
            this.minecraft.gui.setScreen(this);
        }).build());
    }

    private void sendFriendRequest() {
        this.friendButton.setLoading(true);
        this.friendsListActions.sendFriendRequest(this.playerId);
    }

    private void cancelFriendRequest() {
        this.friendButton.setLoading(true);
        this.friendsListActions.revokeOutgoingFriendRequest(this.playerId);
    }

    private void muteOrUnmute() {
        Component message;
        PlayerSocialManager socialManager = this.minecraft.getPlayerSocialManager();
        if (socialManager.isHidden(this.playerId)) {
            socialManager.showPlayer(this.playerId);
            message = Component.translatable("gui.player_options.unmute.feedback", this.playerName);
        } else {
            socialManager.hidePlayer(this.playerId);
            message = Component.translatable("gui.player_options.mute.feedback", this.playerName);
        }
        this.minecraft.gui.hud.getChat().addClientSystemMessage(message);
        this.minecraft.getNarrator().saySystemNow(message);
        refreshState();
    }

    private void report(final ReportingContext reportingContext, final boolean skinReportable, final boolean chatReportable, final boolean hasRecentMessages) {
        PlayerSocialManager socialManager = this.minecraft.getPlayerSocialManager();
        boolean chatDisabledOrBlocked = !(this.minecraft.player == null || this.minecraft.player.chatAbilities().canReceivePlayerMessages()) || socialManager.isBlocked(this.playerId);
        reportingContext.draftReportHandled(this.minecraft, this, () -> {
            this.minecraft.gui.setScreen(new ReportPlayerScreen(this, reportingContext, this.playerId, this.playerName, this.skinGetter, skinReportable, chatDisabledOrBlocked, chatReportable, hasRecentMessages));
        }, false, report -> {
            return report.isReportedPlayer(this.playerId);
        });
    }
}
