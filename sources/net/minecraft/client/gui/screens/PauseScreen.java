package net.minecraft.client.gui.screens;

import com.google.common.util.concurrent.Runnables;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.NowPlayingToast;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.friends.FriendsListActions;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DialogTags;
import net.minecraft.util.CommonLinks;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/PauseScreen.class */
public class PauseScreen extends Screen {
    private static final int COLUMNS = 2;
    private static final int MENU_PADDING_TOP = 50;
    private static final int BUTTON_PADDING = 4;
    private static final int BUTTON_WIDTH_FULL = 204;
    private static final int BUTTON_WIDTH_HALF = 98;
    private final FriendsListActions friendsListActions;
    private FriendsButton friends;
    private final boolean showPauseMenu;
    public static final Identifier OTHER_PLAYERS_SPRITE = Identifier.withDefaultNamespace("pause_menu/other_players");
    private static final Identifier SEND_FEEDBACK_SPRITE = Identifier.withDefaultNamespace("pause_menu/feedback");
    private static final Identifier REPORT_BUGS_SPRITE = Identifier.withDefaultNamespace("pause_menu/bug");
    private static final Component RETURN_TO_GAME = Component.translatable("menu.returnToGame");
    private static final Component ADVANCEMENTS = Component.translatable("gui.advancements");
    private static final Component STATS = Component.translatable("gui.stats");
    private static final Component SEND_FEEDBACK = Component.translatable("menu.sendFeedback");
    private static final Component REPORT_BUGS = Component.translatable("menu.reportBugs");
    private static final Component OPTIONS = Component.translatable("menu.options");
    private static final Component WORLD_OPTIONS = Component.translatable("options.worldOptions.button");
    private static final Component OTHER_PLAYERS = Component.translatable("menu.other_players");
    private static final Component GAME = Component.translatable("menu.game");
    private static final Component PAUSED = Component.translatable("menu.paused");
    private static final Tooltip CUSTOM_OPTIONS_TOOLTIP = Tooltip.create(Component.translatable("menu.custom_options.tooltip"));
    private static final Tooltip NO_OTHER_PLAYERS_TOOLTIP = Tooltip.create(Component.translatable("menu.other_players.no_players"));
    public static final Tooltip DRAFT_REPORT_TOOLTIP = Tooltip.create(Component.translatable("menu.disconnect.draft_report.tooltip"));

    public PauseScreen(final boolean showPauseMenu) {
        super(showPauseMenu ? GAME : PAUSED);
        this.showPauseMenu = showPauseMenu;
        this.friendsListActions = new FriendsListActions(this.minecraft);
    }

    public boolean showsPauseMenu() {
        return this.showPauseMenu;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        super.added();
        if (this.showPauseMenu && this.minecraft.getPlayerSocialManager().isFriendListEnabled()) {
            this.friendsListActions.addFriendListUpdateListener(Runnables.doNothing(), this::onFriendListUpdate);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        if (this.showPauseMenu) {
            createPauseMenu();
        }
        int textWidth = this.font.width(this.title);
        int i = (this.width / 2) - (textWidth / 2);
        int i2 = this.showPauseMenu ? 40 : 10;
        Objects.requireNonNull(this.font);
        addRenderableWidget(new StringWidget(i, i2, textWidth, 9, this.title, this.font));
    }

    /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.client.gui.components.Button$Builder] */
    private void createPauseMenu() {
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().padding(4, 4, 4, 0);
        GridLayout.RowHelper helper = gridLayout.createRowHelper(2);
        helper.addChild(Button.builder(RETURN_TO_GAME, button -> {
            this.minecraft.gui.setScreen(null);
            this.minecraft.mouseHandler.grabMouse();
        }).width(BUTTON_WIDTH_FULL).build(), 2, gridLayout.newCellSettings().paddingTop(50));
        helper.addChild(openScreenButton(ADVANCEMENTS, () -> {
            return new AdvancementsScreen(this.minecraft.player.connection.getAdvancements(), this);
        }));
        helper.addChild(openScreenButton(STATS, () -> {
            return new StatsScreen(this, this.minecraft.player.getStats());
        }));
        LinearLayout iconButtonRow = LinearLayout.horizontal().spacing(4);
        this.friends = CommonButtons.friends(20, button2 -> {
            OnlineOptionsScreen.confirmFriendsListEnabled(this.minecraft, () -> {
                this.minecraft.gui.setScreen(new FriendsOverlayScreen(this.minecraft, this, this.friendsListActions));
            }, this);
        }, (this.minecraft.isDemo() || this.minecraft.isOfflineDeveloperMode()) ? false : true);
        iconButtonRow.addChild(this.friends);
        SpriteIconButton playerReportingButton = ((SpriteIconButton.Builder) SpriteIconButton.builder(OTHER_PLAYERS, button3 -> {
            this.minecraft.gui.setScreen(new SocialInteractionsScreen(this));
        }, true).width(20)).sprite(OTHER_PLAYERS_SPRITE, 16, 16).withTootip().build();
        iconButtonRow.addChild(playerReportingButton);
        if (!this.minecraft.isMultiplayerServer()) {
            playerReportingButton.active = false;
            playerReportingButton.setTooltip(NO_OTHER_PLAYERS_TOOLTIP);
        }
        SpriteIconButton reportBugsButton = ((SpriteIconButton.Builder) SpriteIconButton.builder(REPORT_BUGS, ConfirmLinkScreen.confirmLink(this, CommonLinks.SNAPSHOT_BUGS_FEEDBACK), true).width(20)).sprite(REPORT_BUGS_SPRITE, 13, 13).withTootip().build();
        reportBugsButton.active = !SharedConstants.getCurrentVersion().dataVersion().isSideSeries();
        iconButtonRow.addChild(reportBugsButton);
        SpriteIconButton feedbackButton = ((SpriteIconButton.Builder) SpriteIconButton.builder(SEND_FEEDBACK, ConfirmLinkScreen.confirmLink(this, SharedConstants.getCurrentVersion().stable() ? CommonLinks.RELEASE_FEEDBACK : CommonLinks.SNAPSHOT_FEEDBACK), true).width(20)).sprite(SEND_FEEDBACK_SPRITE, 20, 20).withTootip().build();
        iconButtonRow.addChild(feedbackButton);
        helper.addChild(iconButtonRow, 2, gridLayout.newCellSettings().alignHorizontallyCenter());
        Optional<? extends Holder<Dialog>> additions = getCustomAdditions();
        additions.ifPresent(dialogHolder -> {
            addCustomDialogButtons(this.minecraft, dialogHolder, helper);
        });
        if (this.minecraft.level != null) {
            helper.addChild(openScreenButton(OPTIONS, () -> {
                return new OptionsScreen(this, this.minecraft.options);
            }));
            helper.addChild(openScreenButton(WORLD_OPTIONS, () -> {
                return new WorldOptionsScreen(this, this.minecraft.level);
            }));
        }
        helper.addChild((GridLayout.RowHelper) new DraftIconButton(BUTTON_WIDTH_FULL, 20, CommonComponents.disconnectButtonLabel(this.minecraft.isLocalServer()), button4 -> {
            button4.active = false;
            this.minecraft.getReportingContext().draftReportHandled(this.minecraft, this, () -> {
                this.minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
            }, true, (v0) -> {
                return v0.isUnreportableLater();
            });
        }, DRAFT_REPORT_TOOLTIP, (v0) -> {
            return v0.isUnreportableLater();
        }), 2);
        gridLayout.arrangeElements();
        FrameLayout.alignInRectangle(gridLayout, 0, 0, this.width, this.height, 0.5f, 0.25f);
        gridLayout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
    }

    private Optional<? extends Holder<Dialog>> getCustomAdditions() {
        Registry<Dialog> dialogRegistry = this.minecraft.player.connection.registryAccess().lookupOrThrow((ResourceKey) Registries.DIALOG);
        Optional<? extends HolderSet<Dialog>> maybeCustomAdditions = dialogRegistry.get(DialogTags.PAUSE_SCREEN_ADDITIONS);
        if (maybeCustomAdditions.isPresent()) {
            HolderSet<Dialog> customAdditions = maybeCustomAdditions.get();
            if (customAdditions.size() > 0) {
                if (customAdditions.size() == 1) {
                    return Optional.of(customAdditions.get(0));
                }
                return dialogRegistry.get(Dialogs.CUSTOM_OPTIONS);
            }
        }
        ServerLinks serverLinks = this.minecraft.player.connection.serverLinks();
        if (!serverLinks.isEmpty()) {
            return dialogRegistry.get(Dialogs.SERVER_LINKS);
        }
        return Optional.empty();
    }

    /* JADX WARN: Type inference failed for: r1v6, types: [net.minecraft.client.gui.components.Button$Builder] */
    private void addCustomDialogButtons(final Minecraft minecraft, final Holder<Dialog> dialog, final GridLayout.RowHelper helper) {
        helper.addChild((GridLayout.RowHelper) Button.builder(dialog.value().common().computeExternalTitle(), button -> {
            minecraft.player.connection.showDialog(dialog, this);
        }).width(BUTTON_WIDTH_FULL).tooltip(CUSTOM_OPTIONS_TOOLTIP).build(), 2);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (rendersNowPlayingToast()) {
            NowPlayingToast.tickMusicNotes();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (rendersNowPlayingToast()) {
            NowPlayingToast.extractToast(graphics, this.font);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
        if (this.showPauseMenu) {
            if (isTopmostScreen()) {
                extractBlurredBackground(graphics);
            }
            extractMenuBackground(graphics);
            this.minecraft.gui.hud.extractDeferredSubtitles();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.friendsListActions.removeFriendListUpdateListener();
        super.removed();
    }

    public boolean rendersNowPlayingToast() {
        Options options = this.minecraft.options;
        return options.musicToast().get().renderInPauseScreen() && options.getFinalSoundSourceVolume(SoundSource.MUSIC) > 0.0f && this.showPauseMenu;
    }

    private boolean isTopmostScreen() {
        return this.minecraft.gui.screen() == this;
    }

    /* JADX WARN: Type inference failed for: r0v2, types: [net.minecraft.client.gui.components.Button$Builder] */
    private Button openScreenButton(final Component message, final Supplier<Screen> newScreen) {
        return Button.builder(message, button -> {
            this.minecraft.gui.setScreen((Screen) newScreen.get());
        }).width(98).build();
    }

    private void onFriendListUpdate() {
        if (this.friends != null) {
            this.friends.refreshIncomingRequestCount();
        }
    }
}
