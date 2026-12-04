package net.minecraft.client.gui.screens;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.LockIconButton;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.multiplayer.RestrictionsScreen;
import net.minecraft.client.gui.screens.options.HasDifficultyReaction;
import net.minecraft.client.gui.screens.options.HasGamemasterPermissionReaction;
import net.minecraft.client.gui.screens.options.InWorldGameRulesScreen;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.CommonColors;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/WorldOptionsScreen.class */
public class WorldOptionsScreen extends Screen implements HasGamemasterPermissionReaction, HasDifficultyReaction {
    private static final int PORT_LOWER_BOUND = 1024;
    private final HeaderAndFooterLayout layout;
    private ScrollableLayout scrollArea;
    private final DifficultyButtons difficultyButtons;
    private Button gameRulesButton;
    private CycleButton<GameType> defaultGameModeButton;
    private CycleButton<GameType> personalGameModeButton;
    private Difficulty initialDifficulty;
    private Difficulty wantedDifficulty;
    private Boolean initialDifficultyLocked;
    private Boolean wantedDifficultyLocked;
    private GameType initialDefaultGameMode;
    private GameType wantedDefaultGameMode;
    private GameType initialPersonalGameMode;
    private GameType wantedPersonalGameMode;
    private Boolean initialAllowCommands;
    private Boolean wantedAllowCommands;
    private MinecraftServer.MultiplayerScope initialMultiplayerScope;
    private MinecraftServer.MultiplayerScope wantedMultiplayerScope;
    private int port;
    private boolean portValid;
    private EditBox portEdit;
    private int initialPort;
    private Boolean initialGuestCommandAccess;
    private Boolean wantedGuestCommandAccess;
    private CycleButton<Boolean> guestCommandAccessButton;
    private Boolean initialForceGameMode;
    private Boolean wantedForceGameMode;
    private CycleButton<Boolean> forceGameModeButton;
    private final Screen lastScreen;
    private final Level level;
    private Button applyChanges;
    private static final Component TITLE = Component.translatable("options.worldOptions.title");
    private static final Component GENERAL_TITLE = Component.translatable("options.worldOptions.general.title").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component GAME_RULES = Component.translatable("editGamerule.inGame.button");
    private static final Tooltip GAMERULES_DISABLED_TOOLTIP = Tooltip.create(Component.translatable("editGamerule.inGame.disabled.tooltip"));
    private static final Tooltip GAMERULES_DISABLED_HARDCORE_TOOLTIP = Tooltip.create(Component.translatable("editGamerule.inGame.disabled.hardcore.tooltip"));
    private static final Component DEFAULT_GAME_MODE = Component.translatable("options.worldOptions.game_mode");
    private static final Tooltip DEFAULT_GAME_MODE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.game_mode.tooltip"));
    private static final Component PERSONAL_GAME_MODE = Component.translatable("options.worldOptions.personal_game_mode");
    private static final Tooltip PERSONAL_GAME_MODE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.personal_game_mode.tooltip"));
    private static final Tooltip GAME_MODE_DISABLED_OPERATOR_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.game_mode.disabled.operator.tooltip"));
    private static final Tooltip GAME_MODE_DISABLED_HARDCORE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.game_mode.disabled.tooltip"));
    private static final Component ALLOW_COMMANDS = Component.translatable("selectWorld.allowCommands");
    private static final Tooltip ALLOW_COMMANDS_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.allow_commands.tooltip"));
    private static final Tooltip ALLOW_COMMANDS_DISABLED_HARDCORE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.allow_commands.disabled.tooltip"));
    private static final Tooltip ALLOW_COMMANDS_DISABLED_DEMO_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.allow_commands.disabled.demo.tooltip"));
    private static final Component RESTRICTIONS = Component.translatable("restrictions_screen.button");
    private static final Component MULTIPLAYER_TITLE = Component.translatable("options.worldOptions.multiplayer.title").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component GUEST_COMMAND_ACCESS = Component.translatable("options.worldOptions.guest.command_access");
    private static final Tooltip GUEST_COMMAND_ACCESS_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.command_access.tooltip"));
    private static final Tooltip GUEST_COMMAND_ACCESS_DISABLED_MULTIPLAYER_SCOPE_OFF = Tooltip.create(Component.translatable("options.worldOptions.guest.command_access.disabled.scope.tooltip"));
    private static final Tooltip GUEST_COMMAND_ACCESS_DISABLED_COMMANDS_OFF = Tooltip.create(Component.translatable("options.worldOptions.guest.command_access.disabled.commands.tooltip"));
    private static final Component FORCE_GAME_MODE = Component.translatable("options.worldOptions.guest.force_game_mode");
    private static final Tooltip FORCE_GAME_MODE_ON_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.force_game_mode.on.tooltip"));
    private static final Tooltip FORCE_GAME_MODE_OFF_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.force_game_mode.off.tooltip"));
    private static final Tooltip FORCE_GAME_MODE_OFF_MULTIPLAYER_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.force_game_mode.off.scope.tooltip"));
    private static final Tooltip FORCE_GAME_MODE_OFF_HARDCORE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.force_game_mode.off.hardcore.tooltip"));
    private static final Tooltip FORCE_GAME_MODE_OFF_COMMANDS_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.guest.force_game_mode.off.commands.tooltip"));
    private static final Component PORT_INFO_TEXT = Component.translatable("lanServer.port");
    private static final int PORT_HIGHER_BOUND = 65535;
    private static final Component PORT_UNAVAILABLE = Component.translatable("lanServer.port.unavailable", 1024, Integer.valueOf((int) PORT_HIGHER_BOUND));
    private static final Component INVALID_PORT = Component.translatable("lanServer.port.invalid", 1024, Integer.valueOf((int) PORT_HIGHER_BOUND));
    private static final Component DIFFICULTY_LOCK_TITLE = Component.translatable("difficulty.lock.title");
    private static final Component APPLY_CHANGES = Component.translatable("menu.multiplayerOptions.applyChanges");

    public WorldOptionsScreen(final Screen lastScreen, final Level level) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.port = HttpUtil.getAvailablePort();
        this.portValid = true;
        this.lastScreen = lastScreen;
        this.level = level;
        this.difficultyButtons = DifficultyButtons.create(this.minecraft, level, this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        LinearLayout content = LinearLayout.vertical().spacing(8);
        content.defaultCellSetting().padding(8).alignHorizontallyCenter().alignVerticallyTop();
        this.scrollArea = (ScrollableLayout) this.layout.addToContents(new ScrollableLayout(this.minecraft, content, this.layout.getContentHeight()));
        generalOptions(content, singleplayerServer);
        if (singleplayerServer != null) {
            multiplayerOptions(content, singleplayerServer);
        }
        this.applyChanges = Button.builder(APPLY_CHANGES, button -> {
            if (this.wantedDifficultyLocked != this.initialDifficultyLocked) {
                Component difficultyDisplayName = this.wantedDifficulty != null ? this.wantedDifficulty.getDisplayName() : this.level.getDifficulty().getDisplayName();
                this.minecraft.gui.setScreen(new PopupScreen.Builder(this, DIFFICULTY_LOCK_TITLE).addMessage(Component.translatable("difficulty.lock.question", difficultyDisplayName)).addButton(CommonComponents.GUI_YES, popupScreen -> {
                    applyChanges(singleplayerServer);
                    this.minecraft.gui.setScreen(this.lastScreen);
                }).addButton(CommonComponents.GUI_NO, popupScreen2 -> {
                    this.minecraft.gui.setScreen(this);
                }).build());
                return;
            }
            applyChanges(singleplayerServer);
            this.minecraft.gui.setScreen(this.lastScreen);
        }).build();
        this.applyChanges.active = false;
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(this.applyChanges);
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    private FocusableTextWidget createCategoryHeader(final Component title) {
        return FocusableTextWidget.builder(title, this.font).alwaysShowBorder(false).backgroundFill(FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
    }

    private void generalOptions(final LinearLayout content, final IntegratedServer singleplayerServer) {
        GridLayout grid = (GridLayout) content.addChild(new GridLayout());
        GridLayout.RowHelper rowHelper = grid.columnSpacing(8).rowSpacing(4).createRowHelper(2);
        rowHelper.defaultCellSetting().alignHorizontallyCenter();
        rowHelper.addChild((GridLayout.RowHelper) createCategoryHeader(GENERAL_TITLE), 2);
        boolean host = (singleplayerServer == null || this.minecraft.player == null || !singleplayerServer.isSingleplayerOwner(this.minecraft.player.nameAndId())) ? false : true;
        if (host) {
            this.wantedDefaultGameMode = singleplayerServer.getWorldData().getGameType();
            this.initialDefaultGameMode = this.wantedDefaultGameMode;
            this.defaultGameModeButton = (CycleButton) rowHelper.addChild((GridLayout.RowHelper) createGameModeButton(singleplayerServer, DEFAULT_GAME_MODE, DEFAULT_GAME_MODE_TOOLTIP, this.wantedDefaultGameMode, value -> {
                this.wantedDefaultGameMode = value;
            }), 2);
            this.wantedPersonalGameMode = singleplayerServer.getPersonalGameMode();
            this.initialPersonalGameMode = this.wantedPersonalGameMode;
            if (this.wantedPersonalGameMode != null) {
                this.personalGameModeButton = (CycleButton) rowHelper.addChild((GridLayout.RowHelper) createGameModeButton(singleplayerServer, PERSONAL_GAME_MODE, PERSONAL_GAME_MODE_TOOLTIP, this.wantedPersonalGameMode, value2 -> {
                    this.wantedPersonalGameMode = value2;
                }), 2);
            }
            this.wantedAllowCommands = Boolean.valueOf(singleplayerServer.getWorldData().isAllowCommands());
            this.initialAllowCommands = this.wantedAllowCommands;
            rowHelper.addChild(createAllowCommandsButton(singleplayerServer));
        }
        rowHelper.addChild(this.difficultyButtons.layout());
        this.gameRulesButton = (Button) rowHelper.addChild(createGameRulesButton(singleplayerServer));
        rowHelper.addChild(createRestrictionsButton());
    }

    private Button createGameRulesButton(final IntegratedServer singleplayerServer) {
        Button gameRulesButton = Button.builder(GAME_RULES, button -> {
            if (this.minecraft.player != null) {
                this.minecraft.gui.setScreen(new InWorldGameRulesScreen(this.minecraft.player.connection, optional -> {
                    this.minecraft.gui.setScreen(this);
                }, this));
            }
        }).build();
        updateButton(gameRulesButton, singleplayerServer, null, GAMERULES_DISABLED_TOOLTIP, GAMERULES_DISABLED_HARDCORE_TOOLTIP);
        return gameRulesButton;
    }

    private CycleButton<GameType> createGameModeButton(final IntegratedServer singleplayerServer, final Component buttonName, final Tooltip tooltip, final GameType defaultValue, final Consumer<GameType> gameTypeToChange) {
        CycleButton<GameType> gameModeButton = CycleButton.builder((v0) -> {
            return v0.getShortDisplayName();
        }, defaultValue).withValues(GameType.values()).withTooltip(gameType -> {
            return tooltip;
        }).create(0, 0, 308, 20, buttonName, abstractCycleButton, value -> {
            gameTypeToChange.accept(value);
            updateApplyChangesActiveState();
        });
        updateButton(gameModeButton, singleplayerServer, tooltip, GAME_MODE_DISABLED_OPERATOR_TOOLTIP, GAME_MODE_DISABLED_HARDCORE_TOOLTIP);
        return gameModeButton;
    }

    private CycleButton<Boolean> createAllowCommandsButton(final IntegratedServer singleplayerServer) {
        CycleButton<Boolean> allowCommandsButton = CycleButton.onOffBuilder(singleplayerServer.getWorldData().isAllowCommands()).withTooltip(bool -> {
            return ALLOW_COMMANDS_TOOLTIP;
        }).create(ALLOW_COMMANDS, abstractCycleButton, allowCommands -> {
            this.wantedAllowCommands = allowCommands;
            updateGuestCommandAccessButton(singleplayerServer);
            updatePermissionDependentButtons(singleplayerServer, allowCommands.booleanValue(), false);
            updateApplyChangesActiveState();
        });
        if (singleplayerServer.isDemo()) {
            allowCommandsButton.active = false;
            allowCommandsButton.setTooltip(ALLOW_COMMANDS_DISABLED_DEMO_TOOLTIP);
        } else if (singleplayerServer.isHardcore() && (this.minecraft.player == null || !this.minecraft.player.permissions().hasPermission(Permissions.COMMANDS_OWNER))) {
            allowCommandsButton.active = false;
            allowCommandsButton.setTooltip(ALLOW_COMMANDS_DISABLED_HARDCORE_TOOLTIP);
        } else {
            allowCommandsButton.setTooltip(ALLOW_COMMANDS_TOOLTIP);
        }
        return allowCommandsButton;
    }

    private void updateButton(final AbstractWidget widget, final IntegratedServer singleplayerServer, final Tooltip tooltip, final Tooltip disabledTooltip, final Tooltip hardcoreTooltip) {
        if (widget != null) {
            boolean hardcore = singleplayerServer != null && singleplayerServer.isHardcore();
            boolean shouldButtonsBeActive = this.minecraft.player != null && (this.wantedAllowCommands != null ? this.wantedAllowCommands.booleanValue() : this.minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
            widget.active = !hardcore && shouldButtonsBeActive;
            widget.setTooltip(hardcore ? hardcoreTooltip : shouldButtonsBeActive ? tooltip : disabledTooltip);
        }
    }

    private Button createRestrictionsButton() {
        return Button.builder(RESTRICTIONS, button -> {
            if (this.minecraft.player != null) {
                this.minecraft.gui.setScreen(new RestrictionsScreen(this, this.minecraft.player.chatAbilities()));
            }
        }).build();
    }

    private void multiplayerOptions(final LinearLayout content, final IntegratedServer singleplayerServer) {
        GridLayout grid = (GridLayout) content.addChild(new GridLayout());
        grid.defaultCellSetting().alignHorizontallyCenter();
        GridLayout.RowHelper helper = grid.columnSpacing(8).rowSpacing(4).createRowHelper(2);
        helper.addChild((GridLayout.RowHelper) createCategoryHeader(MULTIPLAYER_TITLE), 2);
        this.wantedMultiplayerScope = singleplayerServer.getMultiplayerScope();
        this.initialMultiplayerScope = this.wantedMultiplayerScope;
        helper.addChild(CycleButton.onOffBuilder(singleplayerServer.getMultiplayerScope() == MinecraftServer.MultiplayerScope.LAN).withTooltip(value -> {
            return Tooltip.create(value.booleanValue() ? MinecraftServer.MultiplayerScope.LAN.getTooltip() : MinecraftServer.MultiplayerScope.OFF.getTooltip());
        }).create(Component.translatable("menu.multiplayerOptions.lan"), abstractCycleButton, value2 -> {
            this.wantedMultiplayerScope = value2.booleanValue() ? MinecraftServer.MultiplayerScope.LAN : MinecraftServer.MultiplayerScope.OFF;
            updateGuestCommandAccessButton(singleplayerServer);
            updatePortControlsState();
            updateApplyChangesActiveState();
        }));
        if (this.initialMultiplayerScope == MinecraftServer.MultiplayerScope.LAN) {
            this.port = singleplayerServer.getPort();
            this.initialPort = this.port;
        }
        this.portEdit = new EditBox(this.font, PORT_INFO_TEXT);
        this.portEdit.setResponder(value3 -> {
            setPortError(this.portEdit, tryParsePort(value3));
            this.portEdit.setHint(Component.literal(String.valueOf(this.port)));
            updateApplyChangesActiveState();
        });
        this.portEdit.setTooltip(Tooltip.create(PORT_INFO_TEXT));
        if (this.initialMultiplayerScope == MinecraftServer.MultiplayerScope.LAN) {
            this.portEdit.setValue(String.valueOf(this.port));
        }
        helper.addChild(this.portEdit);
        updatePortControlsState();
        this.wantedGuestCommandAccess = Boolean.valueOf(singleplayerServer.getGuestCommandAccess());
        this.initialGuestCommandAccess = this.wantedGuestCommandAccess;
        this.guestCommandAccessButton = (CycleButton) helper.addChild(CycleButton.onOffBuilder(this.initialGuestCommandAccess.booleanValue()).withTooltip(bool -> {
            return GUEST_COMMAND_ACCESS_TOOLTIP;
        }).create(GUEST_COMMAND_ACCESS, abstractCycleButton2, value4 -> {
            this.wantedGuestCommandAccess = value4;
            updateForceGameModeButton(singleplayerServer);
            updateApplyChangesActiveState();
        }));
        this.wantedForceGameMode = Boolean.valueOf(singleplayerServer.forceGameMode());
        this.initialForceGameMode = this.wantedForceGameMode;
        this.forceGameModeButton = (CycleButton) helper.addChild(CycleButton.onOffBuilder(this.initialForceGameMode.booleanValue()).withTooltip(value5 -> {
            return value5.booleanValue() ? FORCE_GAME_MODE_ON_TOOLTIP : FORCE_GAME_MODE_OFF_TOOLTIP;
        }).create(FORCE_GAME_MODE, abstractCycleButton3, value6 -> {
            this.wantedForceGameMode = value6;
            updateApplyChangesActiveState();
        }));
        updateGuestCommandAccessButton(singleplayerServer);
    }

    private void updateGuestCommandAccessButton(final IntegratedServer singleplayerServer) {
        Tooltip tooltip;
        if (this.guestCommandAccessButton != null) {
            boolean lanScope = this.wantedMultiplayerScope == MinecraftServer.MultiplayerScope.LAN;
            boolean allowCommands = Boolean.TRUE.equals(this.wantedAllowCommands);
            if (!lanScope) {
                this.wantedGuestCommandAccess = false;
                tooltip = GUEST_COMMAND_ACCESS_DISABLED_MULTIPLAYER_SCOPE_OFF;
            } else if (!allowCommands) {
                this.wantedGuestCommandAccess = false;
                tooltip = GUEST_COMMAND_ACCESS_DISABLED_COMMANDS_OFF;
            } else {
                this.wantedGuestCommandAccess = Boolean.valueOf(singleplayerServer.getGuestCommandAccess());
                tooltip = GUEST_COMMAND_ACCESS_TOOLTIP;
            }
            this.guestCommandAccessButton.setValue(this.wantedGuestCommandAccess);
            this.guestCommandAccessButton.setTooltip(tooltip);
            this.guestCommandAccessButton.active = lanScope && allowCommands;
            updateForceGameModeButton(singleplayerServer);
        }
    }

    private void updateForceGameModeButton(final IntegratedServer singleplayerServer) {
        Tooltip tooltip;
        if (this.forceGameModeButton != null) {
            boolean lanScope = this.wantedMultiplayerScope == MinecraftServer.MultiplayerScope.LAN;
            boolean guestCommandAccess = Boolean.TRUE.equals(this.wantedGuestCommandAccess);
            if (singleplayerServer.isHardcore()) {
                this.wantedForceGameMode = true;
                tooltip = FORCE_GAME_MODE_OFF_HARDCORE_TOOLTIP;
            } else if (!lanScope) {
                this.wantedForceGameMode = true;
                tooltip = FORCE_GAME_MODE_OFF_MULTIPLAYER_TOOLTIP;
            } else if (guestCommandAccess) {
                this.wantedForceGameMode = false;
                tooltip = FORCE_GAME_MODE_OFF_COMMANDS_TOOLTIP;
            } else {
                this.wantedForceGameMode = Boolean.valueOf(singleplayerServer.forceGameMode());
                tooltip = this.wantedForceGameMode.booleanValue() ? FORCE_GAME_MODE_ON_TOOLTIP : FORCE_GAME_MODE_OFF_TOOLTIP;
            }
            this.forceGameModeButton.setValue(this.wantedForceGameMode);
            this.forceGameModeButton.setTooltip(tooltip);
            this.forceGameModeButton.active = (!lanScope || guestCommandAccess || singleplayerServer.isHardcore()) ? false : true;
        }
    }

    protected boolean hasChanges() {
        return hasSettingsChanges() && (!portIsRequired() || this.portValid);
    }

    protected void applyChanges(final IntegratedServer singleplayerServer) {
        if (this.wantedDifficulty != null && this.wantedDifficulty != this.initialDifficulty && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundChangeDifficultyPacket(this.wantedDifficulty));
        }
        if (this.wantedDifficultyLocked != null && this.wantedDifficultyLocked != this.initialDifficultyLocked && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundLockDifficultyPacket(true));
            this.difficultyButtons.lockButton.setLocked(true);
            DifficultyButtons.updateDifficultyButtonsState(this.minecraft, this.level, this.difficultyButtons.difficultyButton, this.difficultyButtons.lockButton);
        }
        if (singleplayerServer == null) {
            return;
        }
        if (this.wantedAllowCommands != null && this.wantedAllowCommands != this.initialAllowCommands) {
            singleplayerServer.setWorldAllowCommands(this.wantedAllowCommands.booleanValue());
        }
        if (this.wantedForceGameMode != null && this.wantedForceGameMode != this.initialForceGameMode) {
            singleplayerServer.setForceGameMode(this.wantedForceGameMode.booleanValue());
        }
        if (this.wantedDefaultGameMode != null && this.wantedDefaultGameMode != this.initialDefaultGameMode) {
            singleplayerServer.setWorldGameType(this.wantedDefaultGameMode);
        }
        if (this.wantedPersonalGameMode != null && this.wantedPersonalGameMode != this.initialPersonalGameMode) {
            singleplayerServer.setPersonalGameType(this.wantedPersonalGameMode);
        }
        if (this.wantedGuestCommandAccess != null && this.wantedGuestCommandAccess != this.initialGuestCommandAccess) {
            singleplayerServer.setGuestCommandAccess(this.wantedGuestCommandAccess.booleanValue());
        }
        if (this.wantedMultiplayerScope != this.initialMultiplayerScope || lanPortChanged()) {
            changeMultiplayerScope(singleplayerServer);
        }
    }

    private void updateApplyChangesActiveState() {
        if (this.applyChanges != null) {
            this.applyChanges.active = hasChanges();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.scrollArea.arrangeElements();
        this.scrollArea.setMaxHeight(this.layout.getContentHeight());
        this.scrollArea.setMinHeight(this.layout.getContentHeight());
        this.layout.arrangeElements();
        this.scrollArea.setPosition((this.width / 2) - (this.scrollArea.getWidth() / 2), this.layout.getHeaderHeight());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        super.extractMenuBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, Screen.INWORLD_MENU_LIST_BACKGROUND, this.layout.getX(), this.layout.getHeaderHeight(), this.width, (this.height - this.layout.getFooterHeight()) + ((int) this.scrollArea.getScrollAmount()), this.width, this.layout.getContentHeight(), 32, 32);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractListSeparators(graphics, this.layout, 2);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.options.HasGamemasterPermissionReaction
    public void onGamemasterPermissionChanged(final boolean hasGamemasterPermission) {
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        updatePermissionDependentButtons(singleplayerServer, hasGamemasterPermission, true);
        if (!hasGamemasterPermission && !this.minecraft.hasSingleplayerServer()) {
            this.minecraft.gui.setScreen(this.lastScreen);
            Screen screen = this.minecraft.gui.screen();
            if (screen instanceof HasGamemasterPermissionReaction) {
                HasGamemasterPermissionReaction screen2 = (HasGamemasterPermissionReaction) screen;
                screen2.onGamemasterPermissionChanged(hasGamemasterPermission);
            }
        }
    }

    private void updatePermissionDependentButtons(final IntegratedServer singleplayerServer, final boolean allowCommands, final boolean affectGameRulesButton) {
        if (!allowCommands) {
            if (this.defaultGameModeButton != null && this.personalGameModeButton != null && this.initialDefaultGameMode != null) {
                this.wantedDefaultGameMode = this.initialDefaultGameMode;
                this.defaultGameModeButton.setValue(this.wantedDefaultGameMode);
                this.wantedPersonalGameMode = this.wantedDefaultGameMode;
                this.personalGameModeButton.setValue(this.wantedDefaultGameMode);
            }
        } else if (this.personalGameModeButton != null && this.wantedPersonalGameMode != null) {
            this.personalGameModeButton.setValue(this.wantedPersonalGameMode);
        }
        if (affectGameRulesButton) {
            updateButton(this.gameRulesButton, singleplayerServer, null, GAMERULES_DISABLED_TOOLTIP, GAMERULES_DISABLED_HARDCORE_TOOLTIP);
        }
        updateButton(this.defaultGameModeButton, singleplayerServer, DEFAULT_GAME_MODE_TOOLTIP, GAME_MODE_DISABLED_OPERATOR_TOOLTIP, GAME_MODE_DISABLED_HARDCORE_TOOLTIP);
        updateButton(this.personalGameModeButton, singleplayerServer, PERSONAL_GAME_MODE_TOOLTIP, GAME_MODE_DISABLED_OPERATOR_TOOLTIP, GAME_MODE_DISABLED_HARDCORE_TOOLTIP);
        this.difficultyButtons.refresh(this.minecraft, this);
    }

    public void updatePersonalGameModeButton(final GameType mode) {
        if (this.personalGameModeButton != null) {
            this.initialPersonalGameMode = mode;
            this.personalGameModeButton.setValue(mode);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        this.difficultyButtons.refresh(this.minecraft, this);
    }

    @Override // net.minecraft.client.gui.screens.options.HasDifficultyReaction
    public void onDifficultyChanged() {
        this.difficultyButtons.refresh(this.minecraft, this, true);
    }

    public void onDefaultGameModeChanged(final GameType mode) {
        if (this.defaultGameModeButton != null) {
            this.initialDefaultGameMode = mode;
            this.defaultGameModeButton.setValue(mode);
        }
    }

    private boolean portIsRequired() {
        return this.wantedMultiplayerScope == MinecraftServer.MultiplayerScope.LAN;
    }

    private boolean hasSettingsChanges() {
        return (this.wantedDifficulty == this.initialDifficulty && this.wantedDifficultyLocked == this.initialDifficultyLocked && this.wantedDefaultGameMode == this.initialDefaultGameMode && this.wantedPersonalGameMode == this.initialPersonalGameMode && this.wantedAllowCommands == this.initialAllowCommands && this.wantedMultiplayerScope == this.initialMultiplayerScope && this.wantedGuestCommandAccess == this.initialGuestCommandAccess && this.wantedForceGameMode == this.initialForceGameMode && !lanPortChanged()) ? false : true;
    }

    private boolean lanPortChanged() {
        return this.wantedMultiplayerScope == MinecraftServer.MultiplayerScope.LAN && this.initialMultiplayerScope == MinecraftServer.MultiplayerScope.LAN && this.port != this.initialPort;
    }

    private void changeMultiplayerScope(final IntegratedServer singleplayerServer) {
        if (this.wantedMultiplayerScope == null) {
            return;
        }
        if (singleplayerServer.unpublishServer()) {
            sendPublishMessage(Component.translatable("menu.multiplayerOptions.publish.stopped"));
        }
        if (this.wantedMultiplayerScope != MinecraftServer.MultiplayerScope.OFF) {
            publish(singleplayerServer, this.wantedMultiplayerScope);
        }
    }

    private void publish(final IntegratedServer singleplayerServer, final MinecraftServer.MultiplayerScope scope) {
        Component translatable;
        if (!singleplayerServer.publishServer(scope, this.port)) {
            sendPublishMessage(Component.translatable("commands.publish.failed"));
            return;
        }
        if (scope == MinecraftServer.MultiplayerScope.LAN) {
            translatable = Component.translatable("menu.multiplayerOptions.publish.started.lan", ComponentUtils.copyOnClickText(String.valueOf(this.port)));
        } else {
            translatable = Component.translatable("menu.multiplayerOptions.publish.started.online");
        }
        Component message = translatable;
        sendPublishMessage(message);
    }

    private void sendPublishMessage(final Component message) {
        this.minecraft.gui.hud.getChat().addClientSystemMessage(message);
        this.minecraft.getNarrator().saySystemQueued(message);
        this.minecraft.updateTitle();
    }

    private void updatePortControlsState() {
        boolean lanWanted = this.wantedMultiplayerScope == MinecraftServer.MultiplayerScope.LAN;
        if (this.portEdit != null) {
            String desired = lanWanted ? this.initialMultiplayerScope == MinecraftServer.MultiplayerScope.LAN ? String.valueOf(this.initialPort) : LocalTime.ROOT_LOCALE : LocalTime.ROOT_LOCALE;
            if (!this.portEdit.getValue().equals(desired)) {
                this.portEdit.setValue(desired);
            }
            this.portEdit.setEditable(lanWanted);
            this.portEdit.active = lanWanted;
            this.portEdit.setHint(lanWanted ? Component.literal(String.valueOf(this.port)) : PORT_INFO_TEXT);
            if (!lanWanted) {
                this.portEdit.setFocused(false);
                setPortError(this.portEdit, null);
            }
        }
    }

    private Component tryParsePort(final String value) {
        if (value.isBlank()) {
            this.port = HttpUtil.getAvailablePort();
            return null;
        }
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1024 || parsed > PORT_HIGHER_BOUND) {
                return INVALID_PORT;
            }
            if (parsed != this.initialPort && !HttpUtil.isPortAvailable(parsed)) {
                return PORT_UNAVAILABLE;
            }
            this.port = parsed;
            return null;
        } catch (NumberFormatException e) {
            this.port = HttpUtil.getAvailablePort();
            return INVALID_PORT;
        }
    }

    private void setPortError(final EditBox portEdit, final Component errorMessage) {
        this.portValid = errorMessage == null;
        if (errorMessage == null) {
            portEdit.setTextColor(-2039584);
            portEdit.setTooltip(Tooltip.create(PORT_INFO_TEXT));
            return;
        }
        portEdit.setTextColor(CommonColors.SOFT_RED);
        portEdit.setTooltip(Tooltip.create(errorMessage));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/WorldOptionsScreen$DifficultyButtons.class */
    public static final class DifficultyButtons extends Record {
        private final LayoutElement layout;
        private final CycleButton<Difficulty> difficultyButton;
        private final LockIconButton lockButton;
        private final Level level;
        private static final Component DIFFICULTY_TITLE = Component.translatable("options.difficulty");
        private static final Tooltip DIFFICULTY_DISABLED_HARDCORE_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.difficulty.disabled.hardcore.tooltip"));
        private static final Tooltip DIFFICULTY_DISABLED_LOCKED_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.difficulty.disabled.locked.tooltip"));
        private static final Tooltip DIFFICULTY_DISABLED_OPERATOR_TOOLTIP = Tooltip.create(Component.translatable("options.worldOptions.difficulty.disabled.operator.tooltip"));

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.WorldOptionsScreen.DifficultyButtons.equals(java.lang.Object):boolean");
        }

        private DifficultyButtons(LayoutElement layout, CycleButton<Difficulty> difficultyButton, LockIconButton lockButton, Level level) {
            this.layout = layout;
            this.difficultyButton = difficultyButton;
            this.lockButton = lockButton;
            this.level = level;
        }

        public LayoutElement layout() {
            return this.layout;
        }

        public CycleButton<Difficulty> difficultyButton() {
            return this.difficultyButton;
        }

        public LockIconButton lockButton() {
            return this.lockButton;
        }

        public Level level() {
            return this.level;
        }

        public static DifficultyButtons create(final Minecraft minecraft, final Level level, final WorldOptionsScreen screen) {
            screen.wantedDifficulty = level.getDifficulty();
            screen.initialDifficulty = screen.wantedDifficulty;
            CycleButton<Difficulty> difficultyButton = CycleButton.builder((v0) -> {
                return v0.getDisplayName();
            }, level.getDifficulty()).withValues(Difficulty.values()).create(0, 0, 150, 20, DIFFICULTY_TITLE, abstractCycleButton, value -> {
                screen.wantedDifficulty = value;
                screen.updateApplyChangesActiveState();
            });
            screen.wantedDifficultyLocked = Boolean.valueOf(isDifficultyLocked(level));
            screen.initialDifficultyLocked = screen.wantedDifficultyLocked;
            LockIconButton lockButton = new LockIconButton(0, 0, button -> {
                if (button instanceof LockIconButton) {
                    LockIconButton lockIconButton = (LockIconButton) button;
                    lockIconButton.setLocked(!screen.wantedDifficultyLocked.booleanValue());
                }
                screen.wantedDifficultyLocked = Boolean.valueOf(!screen.wantedDifficultyLocked.booleanValue());
                screen.updateApplyChangesActiveState();
            });
            difficultyButton.setWidth(difficultyButton.getWidth() - lockButton.getWidth());
            lockButton.setLocked(isDifficultyLocked(level));
            updateDifficultyButtonsState(minecraft, level, difficultyButton, lockButton);
            EqualSpacingLayout linearLayout = new EqualSpacingLayout(150, 0, EqualSpacingLayout.Orientation.HORIZONTAL);
            linearLayout.addChild(difficultyButton);
            linearLayout.addChild(lockButton);
            return new DifficultyButtons(linearLayout, difficultyButton, lockButton, level);
        }

        private void refresh(final Minecraft minecraft, final WorldOptionsScreen worldOptionsScreen) {
            refresh(minecraft, worldOptionsScreen, false);
        }

        private void refresh(final Minecraft minecraft, final WorldOptionsScreen worldOptionsScreen, final boolean forceLevelDifficulty) {
            this.difficultyButton.setValue(forceLevelDifficulty ? this.level.getDifficulty() : worldOptionsScreen.wantedDifficulty != null ? worldOptionsScreen.wantedDifficulty : this.level.getDifficulty());
            this.lockButton.setLocked(worldOptionsScreen.wantedDifficultyLocked != null ? worldOptionsScreen.wantedDifficultyLocked.booleanValue() : isDifficultyLocked(this.level));
            updateDifficultyButtonsState(minecraft, this.level, this.difficultyButton, this.lockButton);
        }

        private static void updateDifficultyButtonsState(final Minecraft minecraft, final Level level, final CycleButton<Difficulty> difficultyButton, final LockIconButton lockButton) {
            if (minecraft.player == null || (!minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && (minecraft.getSingleplayerServer() == null || !minecraft.getSingleplayerServer().isSingleplayerOwner(minecraft.player.nameAndId())))) {
                lockButton.active = false;
                difficultyButton.active = false;
                difficultyButton.setTooltip(DIFFICULTY_DISABLED_OPERATOR_TOOLTIP);
            } else if (level.getLevelData().isDifficultyLocked()) {
                lockButton.active = false;
                difficultyButton.active = false;
                difficultyButton.setTooltip(DIFFICULTY_DISABLED_LOCKED_TOOLTIP);
            } else if (level.getLevelData().isHardcore()) {
                lockButton.active = false;
                difficultyButton.active = false;
                difficultyButton.setTooltip(DIFFICULTY_DISABLED_HARDCORE_TOOLTIP);
            } else {
                lockButton.active = true;
                difficultyButton.active = true;
                difficultyButton.setTooltip(null);
            }
        }

        private static boolean isDifficultyLocked(final Level level) {
            return level.getLevelData().isDifficultyLocked() || level.getLevelData().isHardcore();
        }
    }
}
