package net.minecraft.client.gui.screens.options;

import com.mojang.authlib.services.FriendsService;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PrivacyConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.friends.FriendsListConfirmScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/OnlineOptionsScreen.class */
public class OnlineOptionsScreen extends OptionsSubScreen {
    private static final Component TITLE = Component.translatable("options.online.title");
    private static final Component SERVERS_HEADER = Component.translatable("options.online.servers.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component REALMS_HEADER = Component.translatable("options.online.realms.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component FRIENDS_HEADER = Component.translatable("options.online.friends.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component FRIENDS_CONFIRM_TITLE = Component.translatable("options.friendsList.confirm.title").withStyle(ChatFormatting.UNDERLINE);
    private static final Component MICROSOFT_ACCOUNT_LINK = Component.translatable("options.friendsList.confirm.message.link").withStyle(style -> {
        return style.withUnderlined(true).withColor(ChatFormatting.BLUE).withClickEvent(new ClickEvent.OpenUrl(CommonLinks.PRIVACY_AND_ONLINE_SETTINGS));
    });
    private static final Component FRIENDS_CONFIRM_MESSAGE = Component.translatable("options.friendsList.confirm.message", MICROSOFT_ACCOUNT_LINK);
    private static final Component FRIENDS_CONFIRM_TURN_ON = Component.translatable("options.friendsList.confirm.turnOn");
    private static final Component FRIENDS_CONFIRM_TURN_OFF = Component.translatable("options.friendsList.confirm.turnOff");
    private static final Component FRIENDS_LIST_LABEL = Component.translatable("options.friendsList");
    private static final Component ALLOW_FRIEND_REQUESTS_LABEL = Component.translatable("options.allowFriendRequests");
    private static final Tooltip ALLOW_FRIEND_REQUESTS_TOOLTIP = Tooltip.create(Component.translatable("options.allowFriendRequests.tooltip"));
    private static final Component IN_GAME_NOTIFICATIONS_LABEL = Component.translatable("options.inGameNotification");
    private static final Tooltip IN_GAME_NOTIFICATIONS_TOOLTIP = Tooltip.create(Component.translatable("options.inGameNotification.tooltip"));
    private CycleButton<Boolean> friendsListButton;
    private CycleButton<Boolean> allowFriendRequestsButton;
    private CycleButton<Boolean> inGameNotificationButton;

    public OnlineOptionsScreen(final Screen lastScreen, final Options options) {
        super(lastScreen, options, TITLE);
    }

    public static void confirmFriendsListEnabled(final Minecraft minecraft, final Runnable onEnabled, final Screen lastScreen) {
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        if (playerSocialManager.isFriendListEnabled()) {
            onEnabled.run();
        } else {
            minecraft.gui.setScreen(new FriendsListConfirmScreen(accepted -> {
                if (accepted) {
                    applyFriendSettings(minecraft, true, true, successful -> {
                        if (successful.booleanValue()) {
                            onEnabled.run();
                        }
                    });
                } else {
                    minecraft.gui.setScreen(lastScreen);
                }
            }, FRIENDS_CONFIRM_TITLE, FRIENDS_CONFIRM_MESSAGE, FRIENDS_CONFIRM_TURN_ON, FRIENDS_CONFIRM_TURN_OFF));
        }
    }

    private static void applyFriendSettings(final Minecraft minecraft, final boolean friendsListEnabled, final boolean allowFriendRequests, final Consumer<Boolean> onResult) {
        PlayerSocialManager playerSocialManager = minecraft.getPlayerSocialManager();
        playerSocialManager.updateFriendSettings(friendsListEnabled, allowFriendRequests).whenCompleteAsync(result, th -> {
            boolean success = result == FriendsService.ResultCode.SUCCESS;
            if (success) {
                playerSocialManager.setFriendListEnabled(friendsListEnabled);
                playerSocialManager.setAllowFriendRequests(allowFriendRequests);
            }
            onResult.accept(Boolean.valueOf(success));
        }, (Executor) minecraft);
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addOptions() {
        this.list.addHeader(FRIENDS_HEADER);
        PlayerSocialManager playerSocialManager = this.minecraft.getPlayerSocialManager();
        OptionInstance<Boolean> inGameNotificationOpt = this.options.inGameNotification();
        this.friendsListButton = CycleButton.onOffBuilder(playerSocialManager.isFriendListEnabled()).create(0, 0, 150, 20, FRIENDS_LIST_LABEL, abstractCycleButton, newValue -> {
            onFriendsListToggled(newValue, playerSocialManager, inGameNotificationOpt);
        });
        this.friendsListButton.active = (this.minecraft.isDemo() || this.minecraft.isOfflineDeveloperMode()) ? false : true;
        this.allowFriendRequestsButton = CycleButton.onOffBuilder(playerSocialManager.isAllowFriendRequests()).withTooltip(bool -> {
            return ALLOW_FRIEND_REQUESTS_TOOLTIP;
        }).create(0, 0, 150, 20, ALLOW_FRIEND_REQUESTS_LABEL, abstractCycleButton2, enabled -> {
            applyFriendSettings(this.minecraft, playerSocialManager.isFriendListEnabled(), enabled.booleanValue(), bool2 -> {
                updateFriendListDependentButtons();
            });
        });
        this.list.addSmall(this.friendsListButton, this.allowFriendRequestsButton);
        this.inGameNotificationButton = CycleButton.onOffBuilder(inGameNotificationOpt.get().booleanValue()).withTooltip(bool2 -> {
            return IN_GAME_NOTIFICATIONS_TOOLTIP;
        }).create(0, 0, 150, 20, IN_GAME_NOTIFICATIONS_LABEL, abstractCycleButton3, enabled2 -> {
            inGameNotificationOpt.set(enabled2);
        });
        Button xboxSettingsButton = Button.builder(CommonComponents.XBOX_SETTINGS, button -> {
            PrivacyConfirmLinkScreen.confirmLinkNow(this, CommonLinks.PRIVACY_AND_ONLINE_SETTINGS);
        }).build();
        this.list.addSmall(this.inGameNotificationButton, xboxSettingsButton);
        updateFriendListDependentButtons();
        this.list.addHeader(SERVERS_HEADER);
        this.list.addBig(this.options.allowServerListing());
        this.list.addHeader(REALMS_HEADER);
        this.list.addBig(this.options.realmsNotifications());
    }

    private void onFriendsListToggled(final Boolean newValue, final PlayerSocialManager playerSocialManager, final OptionInstance<Boolean> inGameNotificationOpt) {
        if (newValue.booleanValue()) {
            this.minecraft.gui.setScreen(new FriendsListConfirmScreen(accepted -> {
                this.minecraft.gui.setScreen(this);
                if (accepted && !this.minecraft.isOfflineDeveloperMode()) {
                    playerSocialManager.setFriendListEnabled(true);
                    playerSocialManager.setAllowFriendRequests(true);
                    applyFriendSettings(this.minecraft, true, true, bool -> {
                        updateFriendListDependentButtons();
                    });
                }
                updateFriendListDependentButtons();
            }, FRIENDS_CONFIRM_TITLE, FRIENDS_CONFIRM_MESSAGE, FRIENDS_CONFIRM_TURN_ON, FRIENDS_CONFIRM_TURN_OFF));
            return;
        }
        boolean friendListEnabled = playerSocialManager.isFriendListEnabled();
        boolean allowFriendRequests = playerSocialManager.isAllowFriendRequests();
        playerSocialManager.setFriendListEnabled(false);
        playerSocialManager.setAllowFriendRequests(false);
        inGameNotificationOpt.set(false);
        updateFriendListDependentButtons();
        applyFriendSettings(this.minecraft, false, false, result -> {
            if (!result.booleanValue()) {
                playerSocialManager.setFriendListEnabled(friendListEnabled);
                playerSocialManager.setAllowFriendRequests(allowFriendRequests);
            }
            updateFriendListDependentButtons();
        });
    }

    private void updateFriendListDependentButtons() {
        PlayerSocialManager playerSocialManager = this.minecraft.getPlayerSocialManager();
        boolean enabled = playerSocialManager.isFriendListEnabled();
        if (this.friendsListButton != null) {
            this.friendsListButton.setValue(Boolean.valueOf(enabled));
        }
        if (this.allowFriendRequestsButton != null) {
            this.allowFriendRequestsButton.setValue(Boolean.valueOf(playerSocialManager.isAllowFriendRequests()));
            this.allowFriendRequestsButton.active = enabled;
        }
        if (this.inGameNotificationButton != null) {
            this.inGameNotificationButton.setValue(this.options.inGameNotification().get());
            this.inGameNotificationButton.active = enabled;
        }
    }
}
