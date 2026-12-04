package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractCycleButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.worldselection.SwitchGrid;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.DevUtil;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/CreateWorldScreen.class */
public class CreateWorldScreen extends Screen {
    private static final int GROUP_BOTTOM = 1;
    private static final int TAB_COLUMN_WIDTH = 210;
    private static final String TEMP_WORLD_PREFIX = "mcworld-";
    private static final int HORIZONTAL_BUTTON_SPACING = 10;
    private static final int VERTICAL_BUTTON_SPACING = 8;
    private final HeaderAndFooterLayout layout;
    private final WorldCreationUiState uiState;
    private final TabManager tabManager;
    private boolean recreated;
    private final DirectoryValidator packValidator;
    private final CreateWorldCallback createWorldCallback;
    private final Runnable onClose;
    private Path tempDataPackDir;
    private PackRepository tempDataPackRepository;
    private MenuTabBar tabNavigationBar;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component GAME_MODEL_LABEL = Component.translatable("selectWorld.gameMode");
    private static final Component NAME_LABEL = Component.translatable("selectWorld.enterName");
    private static final Component EXPERIMENTS_LABEL = Component.translatable("selectWorld.experiments");
    private static final Component ALLOW_COMMANDS_INFO = Component.translatable("selectWorld.allowCommands.info");
    private static final Component PREPARING_WORLD_DATA = Component.translatable("createWorld.preparing");
    public static final Identifier TAB_HEADER_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/tab_header_background.png");

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/CreateWorldScreen$GameTab.class */
    private class GameTab extends GridLayoutTab {
        private static final Component TITLE = Component.translatable("createWorld.tab.game.title");
        private static final Component ALLOW_COMMANDS = Component.translatable("selectWorld.allowCommands");
        private final EditBox nameEdit;

        /* JADX WARN: Type inference failed for: r1v43, types: [net.minecraft.client.gui.components.Button$Builder] */
        private GameTab(final CreateWorldScreen this$0) {
            Objects.requireNonNull(this$0);
            GridLayout.RowHelper helper = this.layout.rowSpacing(8).createRowHelper(1);
            LayoutSettings buttonLayoutSettings = helper.newCellSettings();
            this.nameEdit = new EditBox(this$0.font, 208, 20, Component.translatable("selectWorld.enterName"));
            this.nameEdit.setValue(this$0.uiState.getName());
            EditBox editBox = this.nameEdit;
            WorldCreationUiState worldCreationUiState = this$0.uiState;
            Objects.requireNonNull(worldCreationUiState);
            editBox.setResponder(this::setName);
            this$0.uiState.addListener(uiState -> {
                this.nameEdit.setTooltip(Tooltip.create(Component.translatable("selectWorld.targetFolder", Component.literal(uiState.getTargetFolder()).withStyle(ChatFormatting.ITALIC))));
            });
            this$0.setInitialFocus(this.nameEdit);
            helper.addChild((GridLayout.RowHelper) CommonLayouts.labeledElement(this$0.font, this.nameEdit, CreateWorldScreen.NAME_LABEL), helper.newCellSettings().alignHorizontallyCenter());
            CycleButton<WorldCreationUiState.SelectedGameMode> gameModeButton = (CycleButton) helper.addChild((GridLayout.RowHelper) CycleButton.builder(selectedGameMode -> {
                return selectedGameMode.displayName;
            }, this$0.uiState.getGameMode()).withValues(WorldCreationUiState.SelectedGameMode.SURVIVAL, WorldCreationUiState.SelectedGameMode.HARDCORE, WorldCreationUiState.SelectedGameMode.CREATIVE).create(0, 0, CreateWorldScreen.TAB_COLUMN_WIDTH, 20, CreateWorldScreen.GAME_MODEL_LABEL, button, gameMode -> {
                this$0.uiState.setGameMode(gameMode);
            }), buttonLayoutSettings);
            this$0.uiState.addListener(data -> {
                gameModeButton.setValue(data.getGameMode());
                gameModeButton.active = !data.isDebug();
                gameModeButton.setTooltip(Tooltip.create(data.getGameMode().getInfo()));
            });
            CycleButton<Difficulty> difficultyButton = (CycleButton) helper.addChild((GridLayout.RowHelper) CycleButton.builder((v0) -> {
                return v0.getDisplayName();
            }, this$0.uiState.getDifficulty()).withValues(Difficulty.values()).create(0, 0, CreateWorldScreen.TAB_COLUMN_WIDTH, 20, Component.translatable("options.difficulty"), button2, value -> {
                this$0.uiState.setDifficulty(value);
            }), buttonLayoutSettings);
            this$0.uiState.addListener(d -> {
                difficultyButton.setValue(this$0.uiState.getDifficulty());
                difficultyButton.active = !this$0.uiState.isHardcore();
                difficultyButton.setTooltip(Tooltip.create(this$0.uiState.getDifficulty().getInfo()));
            });
            CycleButton<Boolean> allowCommandsButton = (CycleButton) helper.addChild(CycleButton.onOffBuilder(this$0.uiState.isAllowCommands()).withTooltip(state -> {
                return Tooltip.create(CreateWorldScreen.ALLOW_COMMANDS_INFO);
            }).create(0, 0, CreateWorldScreen.TAB_COLUMN_WIDTH, 20, ALLOW_COMMANDS, b, state2 -> {
                this$0.uiState.setAllowCommands(state2.booleanValue());
            }));
            this$0.uiState.addListener(d2 -> {
                allowCommandsButton.setValue(Boolean.valueOf(this$0.uiState.isAllowCommands()));
                allowCommandsButton.active = (this$0.uiState.isDebug() || this$0.uiState.isHardcore()) ? false : true;
            });
            if (!SharedConstants.getCurrentVersion().stable()) {
                helper.addChild(Button.builder(CreateWorldScreen.EXPERIMENTS_LABEL, button3 -> {
                    this$0.openExperimentsScreen(this$0.uiState.getSettings().dataConfiguration());
                }).width(CreateWorldScreen.TAB_COLUMN_WIDTH).build());
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/CreateWorldScreen$WorldTab.class */
    private class WorldTab extends GridLayoutTab {
        private static final Component TITLE = Component.translatable("createWorld.tab.world.title");
        private static final Component AMPLIFIED_HELP_TEXT = Component.translatable("generator.minecraft.amplified.info");
        private static final Component GENERATE_STRUCTURES = Component.translatable("selectWorld.mapFeatures");
        private static final Component GENERATE_STRUCTURES_INFO = Component.translatable("selectWorld.mapFeatures.info");
        private static final Component BONUS_CHEST = Component.translatable("selectWorld.bonusItems");
        private static final Component SEED_LABEL = Component.translatable("selectWorld.enterSeed");
        private static final Component SEED_EMPTY_HINT = Component.translatable("selectWorld.seedInfo");
        private static final int WORLD_TAB_WIDTH = 310;
        private final EditBox seedEdit;
        private final Button customizeTypeButton;
        final /* synthetic */ CreateWorldScreen this$0;

        private WorldTab(final CreateWorldScreen this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            GridLayout.RowHelper helper = this.layout.columnSpacing(10).rowSpacing(8).createRowHelper(2);
            CycleButton<WorldCreationUiState.WorldTypeEntry> typeButton = (CycleButton) helper.addChild(CycleButton.builder((v0) -> {
                return v0.describePreset();
            }, this$0.uiState.getWorldType()).withValues(createWorldTypeValueSupplier()).create(0, 0, 150, 20, Component.translatable("selectWorld.mapType"), button, newPreset -> {
                this$0.uiState.setWorldType(newPreset);
            }));
            typeButton.setValue(this$0.uiState.getWorldType());
            this$0.uiState.addListener(data -> {
                WorldCreationUiState.WorldTypeEntry worldType = data.getWorldType();
                typeButton.setValue(worldType);
                if (worldType.isAmplified()) {
                    typeButton.setTooltip(Tooltip.create(AMPLIFIED_HELP_TEXT));
                } else {
                    typeButton.setTooltip(null);
                }
                typeButton.active = this$0.uiState.getWorldType().preset() != null;
            });
            this.customizeTypeButton = (Button) helper.addChild(Button.builder(Component.translatable("selectWorld.customizeType"), b -> {
                openPresetEditor();
            }).build());
            this$0.uiState.addListener(data2 -> {
                this.customizeTypeButton.active = (data2.isDebug() || data2.getPresetEditor() == null) ? false : true;
            });
            this.seedEdit = new EditBox(this, this$0.font, 308, 20, Component.translatable("selectWorld.enterSeed")) { // from class: net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.WorldTab.1
                {
                    Objects.requireNonNull(this);
                }

                /* JADX INFO: Access modifiers changed from: protected */
                @Override // net.minecraft.client.gui.components.EditBox, net.minecraft.client.gui.components.AbstractWidget
                public MutableComponent createNarrationMessage() {
                    return super.createNarrationMessage().append(CommonComponents.NARRATION_SEPARATOR).append(WorldTab.SEED_EMPTY_HINT);
                }
            };
            this.seedEdit.setHint(SEED_EMPTY_HINT);
            this.seedEdit.setValue(this$0.uiState.getSeed());
            this.seedEdit.setResponder(value -> {
                this$0.uiState.setSeed(this.seedEdit.getValue());
            });
            helper.addChild((GridLayout.RowHelper) CommonLayouts.labeledElement(this$0.font, this.seedEdit, SEED_LABEL), 2);
            SwitchGrid.Builder switchGridBuilder = SwitchGrid.builder(310);
            Component component = GENERATE_STRUCTURES;
            WorldCreationUiState worldCreationUiState = this$0.uiState;
            Objects.requireNonNull(worldCreationUiState);
            BooleanSupplier booleanSupplier = this::isGenerateStructures;
            WorldCreationUiState worldCreationUiState2 = this$0.uiState;
            Objects.requireNonNull(worldCreationUiState2);
            switchGridBuilder.addSwitch(component, booleanSupplier, (v1) -> {
                r3.setGenerateStructures(v1);
            }).withIsActiveCondition(() -> {
                return !this$0.uiState.isDebug();
            }).withInfo(GENERATE_STRUCTURES_INFO);
            Component component2 = BONUS_CHEST;
            WorldCreationUiState worldCreationUiState3 = this$0.uiState;
            Objects.requireNonNull(worldCreationUiState3);
            BooleanSupplier booleanSupplier2 = this::isBonusChest;
            WorldCreationUiState worldCreationUiState4 = this$0.uiState;
            Objects.requireNonNull(worldCreationUiState4);
            switchGridBuilder.addSwitch(component2, booleanSupplier2, (v1) -> {
                r3.setBonusChest(v1);
            }).withIsActiveCondition(() -> {
                return (this$0.uiState.isHardcore() || this$0.uiState.isDebug()) ? false : true;
            });
            SwitchGrid switchGrid = switchGridBuilder.build();
            helper.addChild((GridLayout.RowHelper) switchGrid.layout(), 2);
            this$0.uiState.addListener(d -> {
                switchGrid.refreshStates();
            });
        }

        private void openPresetEditor() {
            PresetEditor editor = this.this$0.uiState.getPresetEditor();
            if (editor != null) {
                this.this$0.minecraft.gui.setScreen(editor.createEditScreen(this.this$0, this.this$0.uiState.getSettings()));
            }
        }

        private AbstractCycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry> createWorldTypeValueSupplier() {
            return new AbstractCycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry>(this) { // from class: net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.WorldTab.2
                final /* synthetic */ WorldTab this$1;

                {
                    Objects.requireNonNull(this);
                    this.this$1 = this;
                }

                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<WorldCreationUiState.WorldTypeEntry> getSelectedList() {
                    return AbstractCycleButton.DEFAULT_ALT_LIST_SELECTOR.getAsBoolean() ? this.this$1.this$0.uiState.getAltPresetList() : this.this$1.this$0.uiState.getNormalPresetList();
                }

                @Override // net.minecraft.client.gui.components.AbstractCycleButton.ValueListSupplier
                public List<WorldCreationUiState.WorldTypeEntry> getDefaultList() {
                    return this.this$1.this$0.uiState.getNormalPresetList();
                }
            };
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/CreateWorldScreen$MoreTab.class */
    private class MoreTab extends GridLayoutTab {
        private static final Component TITLE = Component.translatable("createWorld.tab.more.title");
        private static final Component GAME_RULES_LABEL = Component.translatable("selectWorld.gameRules");
        private static final Component DATA_PACKS_LABEL = Component.translatable("selectWorld.dataPacks");
        final /* synthetic */ CreateWorldScreen this$0;

        /* JADX WARN: Type inference failed for: r1v13, types: [net.minecraft.client.gui.components.Button$Builder] */
        /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.client.gui.components.Button$Builder] */
        /* JADX WARN: Type inference failed for: r1v9, types: [net.minecraft.client.gui.components.Button$Builder] */
        private MoreTab(final CreateWorldScreen this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            GridLayout.RowHelper helper = this.layout.rowSpacing(8).createRowHelper(1);
            helper.addChild(Button.builder(GAME_RULES_LABEL, b -> {
                openGameRulesScreen();
            }).width(CreateWorldScreen.TAB_COLUMN_WIDTH).build());
            helper.addChild(Button.builder(CreateWorldScreen.EXPERIMENTS_LABEL, b2 -> {
                this$0.openExperimentsScreen(this$0.uiState.getSettings().dataConfiguration());
            }).width(CreateWorldScreen.TAB_COLUMN_WIDTH).build());
            helper.addChild(Button.builder(DATA_PACKS_LABEL, b3 -> {
                this$0.openDataPackSelectionScreen(this$0.uiState.getSettings().dataConfiguration());
            }).width(CreateWorldScreen.TAB_COLUMN_WIDTH).build());
        }

        private void openGameRulesScreen() {
            this.this$0.minecraft.gui.setScreen(new WorldCreationGameRulesScreen(this.this$0.uiState.getGameRules().copy(this.this$0.uiState.getSettings().dataConfiguration().enabledFeatures()), gameRules -> {
                this.this$0.minecraft.gui.setScreen(this.this$0);
                WorldCreationUiState worldCreationUiState = this.this$0.uiState;
                Objects.requireNonNull(worldCreationUiState);
                gameRules.ifPresent(this::setGameRules);
            }));
        }
    }

    public static void openFresh(final Minecraft minecraft, final Runnable onClose) {
        openFresh(minecraft, onClose, createWorldScreen, finalLayers, worldDataAndGenSettings, gameRules, tempDataPackDir -> {
            return createWorldScreen.createNewWorld(finalLayers, worldDataAndGenSettings, gameRules);
        });
    }

    public static void openFresh(final Minecraft minecraft, final Runnable onClose, final CreateWorldCallback createWorld) {
        WorldCreationContextMapper worldCreationContext = managers, registries, cookie -> {
            return new WorldCreationContext(cookie.worldGenSettings(), registries, managers, cookie.dataConfiguration());
        };
        Function<WorldLoader.DataLoadContext, WorldGenSettings> worldGenSettings = context -> {
            return new WorldGenSettings(WorldOptions.defaultWithRandomSeed(), WorldPresets.createNormalWorldDimensions(context.datapackWorldRegistries()));
        };
        openCreateWorldScreen(minecraft, onClose, worldGenSettings, worldCreationContext, WorldPresets.NORMAL, createWorld);
    }

    public static void testWorld(final Minecraft minecraft, final Runnable onClose) {
        WorldCreationContextMapper worldCreationContext = managers, registries, cookie -> {
            return new WorldCreationContext(cookie.worldGenSettings().options(), cookie.worldGenSettings().dimensions(), registries, managers, cookie.dataConfiguration(), new InitialWorldCreationOptions(WorldCreationUiState.SelectedGameMode.CREATIVE, new GameRuleMap.Builder().set(GameRules.ADVANCE_TIME, false).set(GameRules.ADVANCE_WEATHER, false).set(GameRules.SPAWN_MOBS, false).build(), null));
        };
        Function<WorldLoader.DataLoadContext, WorldGenSettings> worldGenSettings = context -> {
            return new WorldGenSettings(WorldOptions.testWorldWithRandomSeed(), WorldPresets.createTestWorldDimensions(context.datapackWorldRegistries()));
        };
        openCreateWorldScreen(minecraft, onClose, worldGenSettings, worldCreationContext, WorldPresets.FLAT_ALL_DIMENSIONS, createWorldScreen, finalLayers, worldDataAndGenSettings, gameRules, tempDataPackDir -> {
            return createWorldScreen.createNewWorld(finalLayers, worldDataAndGenSettings, gameRules);
        });
    }

    private static void openCreateWorldScreen(final Minecraft minecraft, final Runnable onClose, final Function<WorldLoader.DataLoadContext, WorldGenSettings> worldGenSettings, final WorldCreationContextMapper worldCreationContext, final ResourceKey<WorldPreset> worldPreset, final CreateWorldCallback createWorld) {
        WorldDataConfiguration worldDataConfiguration;
        queueLoadScreen(minecraft, PREPARING_WORLD_DATA);
        long start = Util.getMillis();
        PackRepository vanillaOnlyPackRepository = new PackRepository(new ServerPacksSource(minecraft.directoryValidator()));
        if (DevUtil.IS_RUNNING_IN_IDE) {
            worldDataConfiguration = new WorldDataConfiguration(new DataPackConfig(List.of("vanilla", BuiltInPackSource.TESTS_ID), List.of()), FeatureFlags.DEFAULT_FLAGS);
        } else {
            worldDataConfiguration = WorldDataConfiguration.DEFAULT;
        }
        WorldDataConfiguration dataConfig = worldDataConfiguration;
        WorldLoader.InitConfig loadConfig = createDefaultLoadConfig(vanillaOnlyPackRepository, dataConfig);
        CompletableFuture<WorldCreationContext> loadResult = WorldLoader.load(loadConfig, context -> {
            return new WorldLoader.DataLoadOutput(new DataPackReloadCookie((WorldGenSettings) worldGenSettings.apply(context), context.dataConfiguration()), context.datapackDimensions());
        }, resources, managers, registries, cookie -> {
            resources.close();
            return worldCreationContext.apply(managers, registries, cookie);
        }, Util.backgroundExecutor(), minecraft);
        Objects.requireNonNull(loadResult);
        minecraft.managedBlock(this::isDone);
        long end = Util.getMillis();
        LOGGER.debug("Resource load for world creation blocked for {} ms", Long.valueOf(end - start));
        minecraft.gui.setScreen(new CreateWorldScreen(minecraft, onClose, loadResult.join(), Optional.of(worldPreset), OptionalLong.empty(), createWorld));
    }

    public static CreateWorldScreen createFromExisting(final Minecraft minecraft, final Runnable onClose, final LevelSettings levelSettings, final WorldCreationContext worldCreationContext, final Path newDataPackDir) {
        CreateWorldScreen result = new CreateWorldScreen(minecraft, onClose, worldCreationContext, WorldPresets.fromSettings(worldCreationContext.selectedDimensions()), OptionalLong.of(worldCreationContext.options().seed()), createWorldScreen, finalLayers, worldDataAndGenSettings, gameRules, tempDataPackDir -> {
            return createWorldScreen.createNewWorld(finalLayers, worldDataAndGenSettings, gameRules);
        });
        result.recreated = true;
        result.uiState.setName(levelSettings.levelName());
        result.uiState.setAllowCommands(levelSettings.allowCommands());
        result.uiState.setDifficulty(levelSettings.difficultySettings().difficulty());
        result.uiState.getGameRules().setAll(worldCreationContext.initialWorldCreationOptions().gameRuleOverwrites(), (MinecraftServer) null);
        if (levelSettings.difficultySettings().hardcore()) {
            result.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE);
        } else if (levelSettings.gameType().isSurvival()) {
            result.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
        } else if (levelSettings.gameType().isCreative()) {
            result.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
        }
        result.tempDataPackDir = newDataPackDir;
        return result;
    }

    private CreateWorldScreen(final Minecraft minecraft, final Runnable onClose, final WorldCreationContext settings, final Optional<ResourceKey<WorldPreset>> preset, final OptionalLong seed, final CreateWorldCallback createWorldCallback) {
        super(Component.translatable("selectWorld.create"));
        this.layout = new HeaderAndFooterLayout(this);
        this.tabManager = new TabManager(x$0 -> {
            this.addRenderableWidget(x$0);
        }, x$02 -> {
            this.removeWidget(x$02);
        });
        this.onClose = onClose;
        this.packValidator = minecraft.directoryValidator();
        this.createWorldCallback = createWorldCallback;
        this.uiState = new WorldCreationUiState(minecraft.getLevelSource().getBaseDir(), settings, preset, seed);
    }

    public WorldCreationUiState getUiState() {
        return this.uiState;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width).addTab(GameTab.TITLE, new GameTab(this)).addTab(WorldTab.TITLE, new WorldTab(this)).addTab(MoreTab.TITLE, new MoreTab(this)).build();
        addRenderableWidget(this.tabNavigationBar);
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("selectWorld.create"), button -> {
            onCreate();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            popScreen();
        }).build());
        this.layout.visitWidgets(button3 -> {
            button3.setTabOrderGroup(1);
            addRenderableWidget(button3);
        });
        this.tabNavigationBar.selectTab(0, false);
        this.uiState.onChanged();
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        if (this.tabNavigationBar == null) {
            return;
        }
        this.tabNavigationBar.arrangeElements(this.width);
        int tabAreaTop = this.tabNavigationBar.getRectangle().bottom();
        ScreenRectangle tabArea = new ScreenRectangle(0, tabAreaTop, this.width, (this.height - this.layout.getFooterHeight()) - tabAreaTop);
        this.tabManager.setTabArea(tabArea);
        this.layout.setHeaderHeight(tabAreaTop);
        this.layout.arrangeElements();
    }

    private static void queueLoadScreen(final Minecraft minecraft, final Component message) {
        minecraft.setScreenAndShow(new GenericMessageScreen(message));
    }

    private void onCreate() {
        GameRules gameRules;
        WorldCreationContext context = this.uiState.getSettings();
        WorldDimensions worldDimensions = context.selectedDimensions();
        WorldDimensions.Complete finalDimensions = worldDimensions.bake(context.datapackDimensions());
        LayeredRegistryAccess<RegistryLayer> finalLayers = context.worldgenRegistries().replaceFrom((LayeredRegistryAccess<RegistryLayer>) RegistryLayer.DIMENSIONS, finalDimensions.dimensionsRegistryAccess());
        FeatureFlagSet enabledFeatures = context.dataConfiguration().enabledFeatures();
        Lifecycle lifecycleFromFeatures = FeatureFlags.isExperimental(enabledFeatures) ? Lifecycle.experimental() : Lifecycle.stable();
        Lifecycle lifecycleFromRegistries = finalLayers.compositeAccess().allRegistriesLifecycle();
        Lifecycle lifecycle = lifecycleFromRegistries.add(lifecycleFromFeatures);
        boolean skipWarning = !this.recreated && lifecycleFromRegistries == Lifecycle.stable();
        boolean isDebug = finalDimensions.specialWorldProperty() == PrimaryLevelData.SpecialWorldProperty.DEBUG;
        LevelSettings levelSettings = createLevelSettings(isDebug);
        if (isDebug) {
            gameRules = MinecraftServer.DEFAULT_GAME_RULES.get();
            gameRules.set(GameRules.ADVANCE_TIME, false, null);
        } else {
            gameRules = this.uiState.getGameRules().copy(enabledFeatures);
        }
        PrimaryLevelData worldData = new PrimaryLevelData(levelSettings, finalDimensions.specialWorldProperty(), lifecycle);
        WorldOptions options = this.uiState.getSettings().options();
        WorldGenSettings worldGenSettings = new WorldGenSettings(options, worldDimensions);
        LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings = new LevelDataAndDimensions.WorldDataAndGenSettings(worldData, worldGenSettings);
        GameRules gameRules2 = gameRules;
        WorldOpenFlows.confirmWorldCreation(this.minecraft, this, lifecycle, () -> {
            createWorldAndCleanup(finalLayers, worldDataAndGenSettings, Optional.of(gameRules2));
        }, skipWarning);
    }

    private void createWorldAndCleanup(final LayeredRegistryAccess<RegistryLayer> finalLayers, final LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings, final Optional<GameRules> gameRules) {
        boolean worldCreationSuccessful = this.createWorldCallback.create(this, finalLayers, worldDataAndGenSettings, gameRules, this.tempDataPackDir);
        removeTempDataPackDir();
        if (!worldCreationSuccessful) {
            popScreen();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean createNewWorld(final LayeredRegistryAccess<RegistryLayer> finalLayers, final LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings, final Optional<GameRules> gameRules) {
        String worldFolder = this.uiState.getTargetFolder();
        WorldCreationContext context = this.uiState.getSettings();
        queueLoadScreen(this.minecraft, PREPARING_WORLD_DATA);
        Optional<LevelStorageSource.LevelStorageAccess> newWorldAccess = createNewWorldDirectory(this.minecraft, worldFolder, this.tempDataPackDir);
        if (newWorldAccess.isEmpty()) {
            SystemToast.onPackCopyFailure(this.minecraft, worldFolder);
            return false;
        }
        this.minecraft.createWorldOpenFlows().createLevelFromExistingSettings(newWorldAccess.get(), context.dataPackResources(), finalLayers, worldDataAndGenSettings, gameRules);
        return true;
    }

    private LevelSettings createLevelSettings(final boolean isDebug) {
        String name = this.uiState.getName().trim();
        if (isDebug) {
            return new LevelSettings(name, GameType.SPECTATOR, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
        }
        return new LevelSettings(name, this.uiState.getGameMode().gameType, new LevelSettings.DifficultySettings(this.uiState.getDifficulty(), this.uiState.isHardcore(), false), this.uiState.isAllowCommands(), this.uiState.getSettings().dataConfiguration());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.tabNavigationBar.keyPressed(event) || super.keyPressed(event)) {
            return true;
        }
        if (event.isConfirmation()) {
            onCreate();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        popScreen();
    }

    public void popScreen() {
        this.onClose.run();
        removeTempDataPackDir();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.blit(GuiPipeline.TEXTURED, Screen.FOOTER_SEPARATOR, 0, (this.height - this.layout.getFooterHeight()) - 2, 0.0f, 0.0f, this.width, 2, 32, 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, TAB_HEADER_BACKGROUND, 0, 0, 0.0f, 0.0f, this.width, this.layout.getHeaderHeight(), 16, 16);
        extractMenuBackground(graphics, 0, this.layout.getHeaderHeight(), this.width, this.height);
    }

    private Path getOrCreateTempDataPackDir() {
        if (this.tempDataPackDir == null) {
            try {
                this.tempDataPackDir = Files.createTempDirectory(TEMP_WORLD_PREFIX, new FileAttribute[0]);
            } catch (IOException e) {
                LOGGER.warn("Failed to create temporary dir", e);
                SystemToast.onPackCopyFailure(this.minecraft, this.uiState.getTargetFolder());
                popScreen();
            }
        }
        return this.tempDataPackDir;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openExperimentsScreen(final WorldDataConfiguration dataConfiguration) {
        Pair<Path, PackRepository> settings = getDataPackSelectionSettings(dataConfiguration);
        if (settings != null) {
            this.minecraft.gui.setScreen(new ExperimentsScreen(this, (PackRepository) settings.getSecond(), packRepository -> {
                tryApplyNewDataPacks(packRepository, false, this::openExperimentsScreen);
            }));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openDataPackSelectionScreen(final WorldDataConfiguration dataConfiguration) {
        Pair<Path, PackRepository> settings = getDataPackSelectionSettings(dataConfiguration);
        if (settings != null) {
            this.minecraft.gui.setScreen(new PackSelectionScreen((PackRepository) settings.getSecond(), packRepository -> {
                tryApplyNewDataPacks(packRepository, true, this::openDataPackSelectionScreen);
            }, (Path) settings.getFirst(), Component.translatable("dataPack.title")));
        }
    }

    private void tryApplyNewDataPacks(final PackRepository packRepository, final boolean isDataPackScreen, final Consumer<WorldDataConfiguration> onAbort) {
        ImmutableList copyOf = ImmutableList.copyOf(packRepository.getSelectedIds());
        List<String> newDisabled = (List) packRepository.getAvailableIds().stream().filter(id -> {
            return !copyOf.contains(id);
        }).collect(ImmutableList.toImmutableList());
        WorldDataConfiguration newConfig = new WorldDataConfiguration(new DataPackConfig(copyOf, newDisabled), this.uiState.getSettings().dataConfiguration().enabledFeatures());
        if (this.uiState.tryUpdateDataConfiguration(newConfig)) {
            this.minecraft.gui.setScreen(this);
            return;
        }
        FeatureFlagSet requestedFeatureFlags = packRepository.getRequestedFeatureFlags();
        if (FeatureFlags.isExperimental(requestedFeatureFlags) && isDataPackScreen) {
            this.minecraft.gui.setScreen(new ConfirmExperimentalFeaturesScreen(packRepository.getSelectedPacks(), accepted -> {
                if (accepted) {
                    applyNewPackConfig(packRepository, newConfig, onAbort);
                } else {
                    onAbort.accept(this.uiState.getSettings().dataConfiguration());
                }
            }));
        } else {
            applyNewPackConfig(packRepository, newConfig, onAbort);
        }
    }

    private void applyNewPackConfig(final PackRepository packRepository, final WorldDataConfiguration newConfig, final Consumer<WorldDataConfiguration> onAbort) {
        this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("dataPack.validation.working")));
        WorldLoader.InitConfig config = createDefaultLoadConfig(packRepository, newConfig);
        CompletableFuture thenApply = WorldLoader.load(config, context -> {
            if (context.datapackWorldRegistries().lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).listElements().findAny().isEmpty()) {
                throw new IllegalStateException("Needs at least one world preset to continue");
            }
            if (context.datapackWorldRegistries().lookupOrThrow((ResourceKey) Registries.BIOME).listElements().findAny().isEmpty()) {
                throw new IllegalStateException("Needs at least one biome continue");
            }
            WorldCreationContext existingContext = this.uiState.getSettings();
            DynamicOps<JsonElement> writeOps = existingContext.worldgenLoadContext().createSerializationContext(JsonOps.INSTANCE);
            DataResult<JsonElement> encoded = WorldGenSettings.CODEC.encodeStart(writeOps, new WorldGenSettings(existingContext.options(), existingContext.selectedDimensions())).setLifecycle(Lifecycle.stable());
            DynamicOps<JsonElement> readOps = context.datapackWorldRegistries().createSerializationContext(JsonOps.INSTANCE);
            WorldGenSettings settings = (WorldGenSettings) encoded.flatMap(r -> {
                return WorldGenSettings.CODEC.parse(readOps, r);
            }).getOrThrow(error -> {
                return new IllegalStateException("Error parsing worldgen settings after loading data packs: " + error);
            });
            return new WorldLoader.DataLoadOutput(new DataPackReloadCookie(settings, context.dataConfiguration()), context.datapackDimensions());
        }, resources, managers, registries, cookie -> {
            resources.close();
            return new WorldCreationContext(cookie.worldGenSettings(), registries, managers, cookie.dataConfiguration());
        }, Util.backgroundExecutor(), this.minecraft).thenApply(settings -> {
            settings.validate();
            return settings;
        });
        WorldCreationUiState worldCreationUiState = this.uiState;
        Objects.requireNonNull(worldCreationUiState);
        thenApply.thenAcceptAsync(this::setSettings, (Executor) this.minecraft).handleAsync(nothing, throwable -> {
            if (throwable != null) {
                LOGGER.warn("Failed to validate datapack", throwable);
                this.minecraft.gui.setScreen(new ConfirmScreen(retry -> {
                    if (retry) {
                        onAbort.accept(this.uiState.getSettings().dataConfiguration());
                    } else {
                        onAbort.accept(WorldDataConfiguration.DEFAULT);
                    }
                }, Component.translatable("dataPack.validation.failed"), CommonComponents.EMPTY, Component.translatable("dataPack.validation.back"), Component.translatable("dataPack.validation.reset")));
                return null;
            }
            this.minecraft.gui.setScreen(this);
            return null;
        }, (Executor) this.minecraft);
    }

    private static WorldLoader.InitConfig createDefaultLoadConfig(final PackRepository packRepository, final WorldDataConfiguration config) {
        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, config, false, true);
        return new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, LevelBasedPermissionSet.GAMEMASTER);
    }

    private void removeTempDataPackDir() {
        if (this.tempDataPackDir != null && Files.exists(this.tempDataPackDir, new LinkOption[0])) {
            try {
                Stream<Path> files = Files.walk(this.tempDataPackDir, new FileVisitOption[0]);
                files.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        LOGGER.warn("Failed to remove temporary file {}", path, e);
                    }
                });
                if (files != null) {
                    files.close();
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to list temporary dir {}", this.tempDataPackDir);
            }
        }
        this.tempDataPackDir = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void copyBetweenDirs(final Path sourceDir, final Path targetDir, final Path sourcePath) {
        try {
            Util.copyBetweenDirs(sourceDir, targetDir, sourcePath);
        } catch (IOException e) {
            LOGGER.warn("Failed to copy datapack file from {} to {}", sourcePath, targetDir);
            throw new UncheckedIOException(e);
        }
    }

    private static Optional<LevelStorageSource.LevelStorageAccess> createNewWorldDirectory(final Minecraft minecraft, final String worldFolder, final Path tempDataPackDir) {
        try {
            LevelStorageSource.LevelStorageAccess access = minecraft.getLevelSource().createAccess(worldFolder);
            if (tempDataPackDir == null) {
                return Optional.of(access);
            }
            try {
                Stream<Path> files = Files.walk(tempDataPackDir, new FileVisitOption[0]);
                try {
                    Path targetDir = access.getLevelPath(LevelResource.DATAPACK_DIR);
                    FileUtil.createDirectoriesSafe(targetDir);
                    files.filter(f -> {
                        return !f.equals(tempDataPackDir);
                    }).forEach(source -> {
                        copyBetweenDirs(tempDataPackDir, targetDir, source);
                    });
                    Optional<LevelStorageSource.LevelStorageAccess> of = Optional.of(access);
                    if (files != null) {
                        files.close();
                    }
                    return of;
                } catch (Throwable th) {
                    if (files != null) {
                        try {
                            files.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (IOException | UncheckedIOException e) {
                LOGGER.warn("Failed to copy datapacks to world {}", worldFolder, e);
                access.close();
                return Optional.empty();
            }
        } catch (IOException | UncheckedIOException e2) {
            LOGGER.warn("Failed to create access for {}", worldFolder, e2);
        }
    }

    public static Path createTempDataPackDirFromExistingWorld(final Path sourcePackDir, final Minecraft minecraft) {
        MutableObject<Path> tempDataPackDir = new MutableObject<>();
        try {
            Stream<Path> dataPackContents = Files.walk(sourcePackDir, new FileVisitOption[0]);
            dataPackContents.filter(p -> {
                return !p.equals(sourcePackDir);
            }).forEach(source -> {
                Path targetDir = (Path) tempDataPackDir.get();
                if (targetDir == null) {
                    try {
                        targetDir = Files.createTempDirectory(TEMP_WORLD_PREFIX, new FileAttribute[0]);
                        tempDataPackDir.setValue(targetDir);
                    } catch (IOException e) {
                        LOGGER.warn("Failed to create temporary dir");
                        throw new UncheckedIOException(e);
                    }
                }
                copyBetweenDirs(sourcePackDir, targetDir, source);
            });
            if (dataPackContents != null) {
                dataPackContents.close();
            }
            return (Path) tempDataPackDir.get();
        } catch (IOException | UncheckedIOException e) {
            LOGGER.warn("Failed to copy datapacks from world {}", sourcePackDir, e);
            SystemToast.onPackCopyFailure(minecraft, sourcePackDir.toString());
            return null;
        }
    }

    private Pair<Path, PackRepository> getDataPackSelectionSettings(final WorldDataConfiguration dataConfiguration) {
        Path dataPackDir = getOrCreateTempDataPackDir();
        if (dataPackDir != null) {
            if (this.tempDataPackRepository == null) {
                this.tempDataPackRepository = ServerPacksSource.createPackRepository(dataPackDir, this.packValidator);
                this.tempDataPackRepository.reload();
            }
            this.tempDataPackRepository.setSelected(dataConfiguration.dataPacks().getEnabled());
            return Pair.of(dataPackDir, this.tempDataPackRepository);
        }
        return null;
    }
}
