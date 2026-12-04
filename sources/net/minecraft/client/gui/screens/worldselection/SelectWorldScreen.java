package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/SelectWorldScreen.class */
public class SelectWorldScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final WorldOptions TEST_OPTIONS = new WorldOptions("test1".hashCode(), true, false);
    protected final Screen lastScreen;
    private final HeaderAndFooterLayout layout;
    private Button deleteButton;
    private Button playWorldButton;
    private Button editButton;
    private Button recreateButton;
    protected EditBox searchBox;
    private WorldSelectionList list;

    public SelectWorldScreen(final Screen lastScreen) {
        super(Component.translatable("selectWorld.title"));
        Objects.requireNonNull(Minecraft.getInstance().font);
        this.layout = new HeaderAndFooterLayout(this, 8 + 9 + 8 + 20 + 4, 60);
        this.lastScreen = lastScreen;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        LinearLayout subHeader = (LinearLayout) header.addChild(LinearLayout.horizontal().spacing(4));
        if (SharedConstants.DEBUG_WORLD_RECREATE) {
            subHeader.addChild(createDebugWorldRecreateButton());
        }
        this.searchBox = (EditBox) subHeader.addChild(new EditBox(this.font, (this.width / 2) - 100, 22, 200, 20, this.searchBox, Component.translatable("selectWorld.search")));
        this.searchBox.setResponder(value -> {
            if (this.list != null) {
                this.list.updateFilter(value);
            }
        });
        this.searchBox.setHint(Component.translatable("gui.selectWorld.search").setStyle(EditBox.SEARCH_HINT_STYLE));
        Consumer<WorldSelectionList.WorldListEntry> joinWorld = (v0) -> {
            v0.joinWorld();
        };
        this.list = (WorldSelectionList) this.layout.addToContents(new WorldSelectionList.Builder(this.minecraft, this).width(this.width).height(this.layout.getContentHeight()).filter(this.searchBox.getValue()).oldList(this.list).onEntrySelect(this::updateButtonStatus).onEntryInteract(joinWorld).build());
        createFooterButtons(joinWorld, this.list);
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
        updateButtonStatus(null);
    }

    /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v12, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v17, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    private void createFooterButtons(final Consumer<WorldSelectionList.WorldListEntry> joinWorld, final WorldSelectionList list) {
        GridLayout footer = (GridLayout) this.layout.addToFooter(new GridLayout().columnSpacing(8).rowSpacing(4));
        footer.defaultCellSetting().alignHorizontallyCenter();
        GridLayout.RowHelper rowHelper = footer.createRowHelper(4);
        this.playWorldButton = (Button) rowHelper.addChild((GridLayout.RowHelper) Button.builder(LevelSummary.PLAY_WORLD, button -> {
            list.getSelectedOpt().ifPresent(joinWorld);
        }).build(), 2);
        rowHelper.addChild((GridLayout.RowHelper) Button.builder(Component.translatable("selectWorld.create"), button2 -> {
            Minecraft minecraft = this.minecraft;
            Objects.requireNonNull(list);
            CreateWorldScreen.openFresh(minecraft, this::returnToScreen);
        }).build(), 2);
        this.editButton = (Button) rowHelper.addChild(Button.builder(Component.translatable("selectWorld.edit"), button3 -> {
            list.getSelectedOpt().ifPresent((v0) -> {
                v0.editWorld();
            });
        }).width(71).build());
        this.deleteButton = (Button) rowHelper.addChild(Button.builder(Component.translatable("selectWorld.delete"), button4 -> {
            list.getSelectedOpt().ifPresent((v0) -> {
                v0.deleteWorld();
            });
        }).width(71).build());
        this.recreateButton = (Button) rowHelper.addChild(Button.builder(Component.translatable("selectWorld.recreate"), button5 -> {
            list.getSelectedOpt().ifPresent((v0) -> {
                v0.recreateWorld();
            });
        }).width(71).build());
        rowHelper.addChild(Button.builder(CommonComponents.GUI_BACK, button6 -> {
            this.minecraft.gui.setScreen(this.lastScreen);
        }).width(71).build());
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    private Button createDebugWorldRecreateButton() {
        return Button.builder(Component.literal("DEBUG recreate"), button -> {
            try {
                if (this.list != null && !this.list.children().isEmpty()) {
                    WorldSelectionList.Entry entry = (WorldSelectionList.Entry) this.list.children().getFirst();
                    if (entry instanceof WorldSelectionList.WorldListEntry) {
                        WorldSelectionList.WorldListEntry worldEntry = (WorldSelectionList.WorldListEntry) entry;
                        if (worldEntry.getLevelName().equals("DEBUG world")) {
                            worldEntry.doDeleteWorld();
                        }
                    }
                }
                LevelSettings levelSettings = new LevelSettings("DEBUG world", GameType.SPECTATOR, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
                String resultFolder = FileUtil.findAvailableName(this.minecraft.getLevelSource().getBaseDir(), "DEBUG world", LocalTime.ROOT_LOCALE);
                this.minecraft.createWorldOpenFlows().createFreshLevel(resultFolder, levelSettings, TEST_OPTIONS, WorldPresets::createNormalWorldDimensions, this);
            } catch (IOException e) {
                LOGGER.error("Failed to recreate the debug world", e);
            }
        }).width(72).build();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
        this.layout.arrangeElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.searchBox != null) {
            setInitialFocus(this.searchBox);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    public void updateButtonStatus(final LevelSummary summary) {
        if (this.playWorldButton == null || this.editButton == null || this.recreateButton == null || this.deleteButton == null) {
            return;
        }
        if (summary == null) {
            this.playWorldButton.setMessage(LevelSummary.PLAY_WORLD);
            this.playWorldButton.active = false;
            this.editButton.active = false;
            this.recreateButton.active = false;
            this.deleteButton.active = false;
            return;
        }
        this.playWorldButton.setMessage(summary.primaryActionMessage());
        this.playWorldButton.active = summary.primaryActionActive();
        this.editButton.active = summary.canEdit();
        this.recreateButton.active = summary.canRecreate();
        this.deleteButton.active = summary.canDelete();
        if (summary.requiresFileFixing()) {
            this.editButton.setTooltip(Tooltip.create(Component.translatable("selectWorld.requiresFileFixingTooltip.edit")));
            this.playWorldButton.setTooltip(Tooltip.create(Component.translatable("selectWorld.requiresFileFixingTooltip.play")));
            this.recreateButton.setTooltip(Tooltip.create(Component.translatable("selectWorld.requiresFileFixingTooltip.recreate")));
            return;
        }
        this.editButton.setTooltip(null);
        this.playWorldButton.setTooltip(null);
        this.recreateButton.setTooltip(null);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        if (this.list != null) {
            this.list.children().forEach((v0) -> {
                v0.reopen();
            });
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (this.list != null) {
            this.list.children().forEach((v0) -> {
                v0.close();
            });
        }
    }
}
