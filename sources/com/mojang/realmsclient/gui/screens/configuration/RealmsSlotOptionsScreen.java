package com.mojang.realmsclient.gui.screens.configuration;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsSlotOptionsScreen.class */
public class RealmsSlotOptionsScreen extends RealmsScreen {
    private static final int DEFAULT_DIFFICULTY = 2;
    private static final int DEFAULT_GAME_MODE = 0;
    private static final int SPACING = 8;
    private final HeaderAndFooterLayout layout;
    private final RealmsConfigureWorldScreen parentScreen;
    private final RealmsSlot slot;
    private final RealmsServer.WorldType worldType;
    private final String defaultSlotName;
    private int spawnProtection;
    private boolean forceGameMode;
    private Difficulty difficulty;
    private GameType gameMode;
    private String worldName;
    private StringWidget warningHeader;
    private SettingsSlider spawnProtectionButton;
    public static final List<Difficulty> DIFFICULTIES = ImmutableList.of(Difficulty.PEACEFUL, Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD);
    public static final List<GameType> GAME_MODES = ImmutableList.of(GameType.SURVIVAL, GameType.CREATIVE, GameType.ADVENTURE);
    private static final Component TITLE = Component.translatable("mco.configure.world.buttons.options");
    private static final Component WORLD_NAME_EDIT_LABEL = Component.translatable("mco.configure.world.edit.slot.name");
    private static final Component SPAWN_PROTECTION_TEXT = Component.translatable("mco.configure.world.spawnProtection");
    private static final Component GAME_MODE_BUTTON = Component.translatable("selectWorld.gameMode");
    private static final Component DIFFICULTY_BUTTON = Component.translatable("options.difficulty");
    private static final Component FORCE_GAME_MODE_BUTTON = Component.translatable("mco.configure.world.forceGameMode");

    public RealmsSlotOptionsScreen(final RealmsConfigureWorldScreen configureWorldScreen, final RealmsSlot slot, final RealmsServer.WorldType worldType, final int activeSlot) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.parentScreen = configureWorldScreen;
        this.slot = slot;
        this.worldType = worldType;
        this.difficulty = (Difficulty) findByIndex(DIFFICULTIES, slot.options.difficulty, 2);
        this.gameMode = (GameType) findByIndex(GAME_MODES, slot.options.gameMode, 0);
        this.defaultSlotName = slot.options.getDefaultSlotName(activeSlot);
        setWorldName(slot.options.getSlotName(activeSlot));
        if (worldType == RealmsServer.WorldType.NORMAL) {
            this.spawnProtection = slot.options.spawnProtection;
            this.forceGameMode = slot.options.forceGameMode;
            return;
        }
        this.spawnProtection = 0;
        this.forceGameMode = false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        Component component;
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(TITLE, this.minecraft.font));
        switch (this.worldType) {
            case ADVENTUREMAP:
                component = Component.translatable("mco.configure.world.edit.subscreen.adventuremap").withColor(CommonColors.RED);
                break;
            case INSPIRATION:
                component = Component.translatable("mco.configure.world.edit.subscreen.inspiration").withColor(CommonColors.RED);
                break;
            case EXPERIENCE:
                component = Component.translatable("mco.configure.world.edit.subscreen.experience").withColor(CommonColors.RED);
                break;
            default:
                component = null;
                break;
        }
        Component warning = component;
        if (warning != null) {
            HeaderAndFooterLayout headerAndFooterLayout = this.layout;
            Objects.requireNonNull(this.font);
            headerAndFooterLayout.setHeaderHeight(41 + 9 + 8);
            this.warningHeader = (StringWidget) header.addChild(new StringWidget(warning, this.font));
        }
        GridLayout contentGrid = (GridLayout) this.layout.addToContents(new GridLayout().spacing(8));
        contentGrid.defaultCellSetting().alignHorizontallyCenter();
        GridLayout.RowHelper rowHelper = contentGrid.createRowHelper(2);
        EditBox worldNameEdit = new EditBox(this.minecraft.font, 0, 0, 150, 20, null, WORLD_NAME_EDIT_LABEL);
        worldNameEdit.setValue(this.worldName);
        worldNameEdit.setResponder(this::setWorldName);
        rowHelper.addChild((GridLayout.RowHelper) CommonLayouts.labeledElement(this.font, worldNameEdit, WORLD_NAME_EDIT_LABEL), 2);
        CycleButton<Difficulty> difficultyCycleButton = (CycleButton) rowHelper.addChild(CycleButton.builder((v0) -> {
            return v0.getDisplayName();
        }, this.difficulty).withValues(DIFFICULTIES).create(0, 0, 150, 20, DIFFICULTY_BUTTON, abstractCycleButton, value -> {
            this.difficulty = value;
        }));
        CycleButton<GameType> gameTypeCycleButton = (CycleButton) rowHelper.addChild(CycleButton.builder((v0) -> {
            return v0.getShortDisplayName();
        }, this.gameMode).withValues(GAME_MODES).create(0, 0, 150, 20, GAME_MODE_BUTTON, abstractCycleButton2, value2 -> {
            this.gameMode = value2;
        }));
        CycleButton<Boolean> forceGameModeButton = (CycleButton) rowHelper.addChild(CycleButton.onOffBuilder(this.forceGameMode).create(0, 0, 150, 20, FORCE_GAME_MODE_BUTTON, abstractCycleButton3, value3 -> {
            this.forceGameMode = value3.booleanValue();
        }));
        this.spawnProtectionButton = (SettingsSlider) rowHelper.addChild(new SettingsSlider(this, 0, 0, 150, this.spawnProtection, 0.0f, 16.0f));
        if (this.worldType != RealmsServer.WorldType.NORMAL) {
            this.spawnProtectionButton.active = false;
            forceGameModeButton.active = false;
        }
        if (this.slot.isHardcore()) {
            difficultyCycleButton.active = false;
            gameTypeCycleButton.active = false;
            forceGameModeButton.active = false;
        }
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_CONTINUE, button -> {
            saveSettings();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parentScreen);
    }

    private static <T> T findByIndex(final List<T> values, final int index, final int defaultIndex) {
        if (index < 0 || index >= values.size()) {
            return values.get(defaultIndex);
        }
        return values.get(index);
    }

    private static <T> int findIndex(final List<T> values, final T value, final int defaultIndex) {
        int result = values.indexOf(value);
        return result == -1 ? defaultIndex : result;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return this.warningHeader == null ? super.getNarrationMessage() : CommonComponents.joinForNarration(getTitle(), this.warningHeader.getMessage());
    }

    private void setWorldName(final String value) {
        if (value.equals(this.defaultSlotName)) {
            this.worldName = LocalTime.ROOT_LOCALE;
        } else {
            this.worldName = value;
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsSlotOptionsScreen$SettingsSlider.class */
    private class SettingsSlider extends AbstractSliderButton {
        private final double minValue;
        private final double maxValue;
        final /* synthetic */ RealmsSlotOptionsScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SettingsSlider(final RealmsSlotOptionsScreen this$0, final int x, final int y, final int width, final int currentValue, final float minValue, final float maxValue) {
            super(x, y, width, 20, CommonComponents.EMPTY, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.value = (Math.clamp(currentValue, minValue, maxValue) - minValue) / (maxValue - minValue);
            updateMessage();
        }

        @Override // net.minecraft.client.gui.components.AbstractSliderButton
        public void applyValue() {
            if (!this.this$0.spawnProtectionButton.active) {
                return;
            }
            this.this$0.spawnProtection = (int) Mth.lerp(Math.clamp(this.value, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d), this.minValue, this.maxValue);
        }

        @Override // net.minecraft.client.gui.components.AbstractSliderButton
        protected void updateMessage() {
            setMessage(CommonComponents.optionNameValue(RealmsSlotOptionsScreen.SPAWN_PROTECTION_TEXT, this.this$0.spawnProtection == 0 ? CommonComponents.OPTION_OFF : Component.literal(String.valueOf(this.this$0.spawnProtection))));
        }
    }

    private void saveSettings() {
        int difficultyId = findIndex(DIFFICULTIES, this.difficulty, 2);
        int gameModeId = findIndex(GAME_MODES, this.gameMode, 0);
        if (this.worldType == RealmsServer.WorldType.ADVENTUREMAP || this.worldType == RealmsServer.WorldType.EXPERIENCE || this.worldType == RealmsServer.WorldType.INSPIRATION) {
            this.parentScreen.saveSlotSettings(new RealmsSlot(this.slot.slotId, new RealmsWorldOptions(this.slot.options.spawnProtection, difficultyId, gameModeId, this.slot.options.forceGameMode, this.worldName, this.slot.options.version, this.slot.options.compatibility), this.slot.settings));
        } else {
            this.parentScreen.saveSlotSettings(new RealmsSlot(this.slot.slotId, new RealmsWorldOptions(this.spawnProtection, difficultyId, gameModeId, this.forceGameMode, this.worldName, this.slot.options.version, this.slot.options.compatibility), this.slot.settings));
        }
    }
}
