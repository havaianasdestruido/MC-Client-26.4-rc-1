package net.minecraft.client.gui.screens.options;

import java.util.function.Supplier;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.telemetry.TelemetryInfoScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackRepository;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/OptionsScreen.class */
public class OptionsScreen extends Screen {
    private static final Component TITLE = Component.translatable("options.title");
    private static final Component SKIN_CUSTOMIZATION = Component.translatable("options.skinCustomisation");
    private static final Component SOUNDS = Component.translatable("options.sounds");
    private static final Component VIDEO = Component.translatable("options.video");
    public static final Component CONTROLS = Component.translatable("options.controls");
    private static final Component LANGUAGE = Component.translatable("options.language");
    private static final Component CHAT = Component.translatable("options.chat");
    private static final Component RESOURCEPACK = Component.translatable("options.resourcepack");
    private static final Component ACCESSIBILITY = Component.translatable("options.accessibility");
    private static final Component TELEMETRY = Component.translatable("options.telemetry");
    private static final Tooltip TELEMETRY_DISABLED_TOOLTIP = Tooltip.create(Component.translatable("options.telemetry.disabled"));
    private static final Component CREDITS_AND_ATTRIBUTION = Component.translatable("options.credits_and_attribution");
    private static final int COLUMNS = 2;
    private final HeaderAndFooterLayout layout;
    private final Screen lastScreen;
    private final Options options;

    public OptionsScreen(final Screen lastScreen, final Options options) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this, 61, 33);
        this.lastScreen = lastScreen;
        this.options = options;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v38, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        header.addChild((LinearLayout) new StringWidget(TITLE, this.font), (v0) -> {
            v0.alignHorizontallyCenter();
        });
        LinearLayout subHeader = ((LinearLayout) header.addChild(LinearLayout.horizontal())).spacing(8);
        subHeader.addChild(this.options.fov().createButton(this.minecraft.options));
        subHeader.addChild(createOnlineButton());
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper helper = gridLayout.createRowHelper(2);
        helper.addChild(openScreenButton(SKIN_CUSTOMIZATION, () -> {
            return new SkinCustomizationScreen(this, this.options);
        }));
        helper.addChild(openScreenButton(SOUNDS, () -> {
            return new SoundOptionsScreen(this, this.options);
        }));
        helper.addChild(openScreenButton(VIDEO, () -> {
            return new VideoSettingsScreen(this, this.minecraft, this.options);
        }));
        helper.addChild(openScreenButton(CONTROLS, () -> {
            return new ControlsScreen(this, this.options);
        }));
        helper.addChild(openScreenButton(LANGUAGE, () -> {
            return new LanguageSelectScreen(this, this.options, this.minecraft.getLanguageManager());
        }));
        helper.addChild(openScreenButton(CHAT, () -> {
            return new ChatOptionsScreen(this, this.options);
        }));
        helper.addChild(openScreenButton(RESOURCEPACK, () -> {
            return new PackSelectionScreen(this.minecraft.getResourcePackRepository(), this::applyPacks, this.minecraft.getResourcePackDirectory(), Component.translatable("resourcePack.title"));
        }));
        helper.addChild(openScreenButton(ACCESSIBILITY, () -> {
            return new AccessibilityOptionsScreen(this, this.options);
        }));
        Button telemetryButton = (Button) helper.addChild(openScreenButton(TELEMETRY, () -> {
            return new TelemetryInfoScreen(this, this.options);
        }));
        if (!this.minecraft.allowsTelemetry()) {
            telemetryButton.active = false;
            telemetryButton.setTooltip(TELEMETRY_DISABLED_TOOLTIP);
        }
        helper.addChild(openScreenButton(CREDITS_AND_ATTRIBUTION, () -> {
            return new CreditsAndAttributionScreen(this);
        }));
        this.layout.addToContents(gridLayout);
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> {
            onClose();
        }).width(200).build());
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
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    public Screen getLastScreen() {
        return this.lastScreen;
    }

    private void applyPacks(final PackRepository packRepository) {
        this.options.updateResourcePacks(packRepository);
        this.minecraft.gui.setScreen(this);
    }

    /* JADX WARN: Type inference failed for: r0v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    private LayoutElement createOnlineButton() {
        return Button.builder(Component.translatable("options.online"), button -> {
            this.minecraft.gui.setScreen(new OnlineOptionsScreen(this, this.options));
        }).bounds((this.width / 2) + 5, ((this.height / 6) - 12) + 24, 150, 20).build();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        this.options.save();
    }

    private Button openScreenButton(final Component message, final Supplier<Screen> screenToScreen) {
        return Button.builder(message, button -> {
            this.minecraft.gui.setScreen((Screen) screenToScreen.get());
        }).build();
    }
}
