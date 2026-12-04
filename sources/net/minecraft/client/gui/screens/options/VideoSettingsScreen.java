package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.UnsupportedGraphicsWarningScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/VideoSettingsScreen.class */
public class VideoSettingsScreen extends OptionsSubScreen {
    private static final Component TITLE = Component.translatable("options.videoTitle");
    private static final Component IMPROVED_TRANSPARENCY = Component.translatable("options.improvedTransparency").withStyle(ChatFormatting.ITALIC);
    private static final Component WARNING_MESSAGE = Component.translatable("options.graphics.warning.message", IMPROVED_TRANSPARENCY, IMPROVED_TRANSPARENCY);
    private static final Component WARNING_TITLE = Component.translatable("options.graphics.warning.title").withStyle(ChatFormatting.RED);
    private static final Component BUTTON_ACCEPT = Component.translatable("options.graphics.warning.accept");
    private static final Component BUTTON_CANCEL = Component.translatable("options.graphics.warning.cancel");
    private static final Component DISPLAY_HEADER = Component.translatable("options.video.display.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component QUALITY_HEADER = Component.translatable("options.video.quality.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component PREFERENCES_HEADER = Component.translatable("options.video.preferences.header").withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
    private static final Component RESTART_REQUIRED = Component.translatable("options.restartRequired").withColor(CommonColors.SOFT_RED);
    private static final Component EXCLUSIVE_FULLSCREEN_MODE_TOOLTIP = Component.translatable("options.fullscreen.exclusive.mode.tooltip");
    private final GpuWarnlistManager gpuWarnlistManager;
    private final int oldMipmaps;
    private final int oldAnisotropyBit;
    private final TextureFilteringMethod oldTextureFiltering;
    private final LinearLayout header;
    private StringWidget restartWarning;
    private Monitor fullscreenModeMonitor;

    private static OptionInstance<?>[] qualityOptions(final Options options) {
        return new OptionInstance[]{options.biomeBlendRadius(), options.renderDistance(), options.prioritizeChunkUpdates(), options.simulationDistance(), options.ambientOcclusion(), options.cloudStatus(), options.particles(), options.mipmapLevels(), options.entityShadows(), options.entityDistanceScaling(), options.menuBackgroundBlurriness(), options.cloudRange(), options.cutoutLeaves(), options.weatherRadius(), options.textureFiltering(), options.maxAnisotropyBit(), options.improvedFog(), options.improvedTransparency()};
    }

    private static OptionInstance<?>[] displayOptions(final Options options) {
        List<OptionInstance<?>> result = new ArrayList<>(List.of(options.framerateLimit(), options.enableVsync(), options.inactivityFpsLimit(), options.guiScale(), options.fullscreen(), options.exclusiveFullscreen(), options.gamma(), options.preferredGraphicsBackend()));
        if (Util.getPlatform() == Util.OS.WINDOWS) {
            result.add(options.preferDXGIPresent());
        }
        if (MacosUtil.IS_MACOS) {
            result.add(options.macFullscreenMenuVisibility());
        }
        return (OptionInstance[]) result.toArray(x$0 -> {
            return new OptionInstance[x$0];
        });
    }

    private static OptionInstance<?>[] preferenceOptions(final Options options) {
        return new OptionInstance[]{options.showAutosaveIndicator(), options.vignette(), options.attackIndicator(), options.chunkSectionFadeInTime()};
    }

    public VideoSettingsScreen(final Screen lastScreen, final Minecraft minecraft, final Options options) {
        super(lastScreen, options, TITLE);
        this.header = LinearLayout.vertical().spacing(2);
        this.gpuWarnlistManager = minecraft.getGpuWarnlistManager();
        this.gpuWarnlistManager.resetWarnings();
        this.oldMipmaps = options.mipmapLevels().get().intValue();
        this.oldAnisotropyBit = options.maxAnisotropyBit().get().intValue();
        this.oldTextureFiltering = options.textureFiltering().get();
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addOptions() {
        int initialValue;
        Window window = this.minecraft.getWindow();
        this.list.addHeader(DISPLAY_HEADER);
        this.fullscreenModeMonitor = window.findBestMonitor();
        if (this.fullscreenModeMonitor == null) {
            initialValue = -1;
        } else {
            Optional<VideoMode> preferredFullscreenVideoMode = window.getPreferredFullscreenVideoMode();
            Monitor monitor = this.fullscreenModeMonitor;
            Objects.requireNonNull(monitor);
            initialValue = ((Integer) preferredFullscreenVideoMode.map(this::indexOfMode).orElse(-1)).intValue();
        }
        OptionInstance<Integer> exclusiveFullscreenModeOption = new OptionInstance<>("options.fullscreen.exclusive.mode", OptionInstance.cachedConstantTooltip(EXCLUSIVE_FULLSCREEN_MODE_TOOLTIP), caption, value -> {
            if (this.fullscreenModeMonitor == null) {
                return Component.translatable("options.fullscreen.unavailable");
            }
            if (value.intValue() == -1) {
                return Options.genericValueLabel(caption, Component.translatable("options.fullscreen.current"));
            }
            VideoMode mode = this.fullscreenModeMonitor.mode(value.intValue());
            return Options.genericValueLabel(caption, Component.translatable("options.fullscreen.entry", Integer.valueOf(mode.getWidth()), Integer.valueOf(mode.getHeight()), mode.refreshRateLabel(), Integer.valueOf(mode.getRedBits() + mode.getGreenBits() + mode.getBlueBits())));
        }, new OptionInstance.IntRange(-1, this.fullscreenModeMonitor != null ? this.fullscreenModeMonitor.modeCount() - 1 : -1), Integer.valueOf(initialValue), value2 -> {
            if (this.fullscreenModeMonitor == null) {
                return;
            }
            window.setPreferredFullscreenVideoMode(value2.intValue() == -1 ? Optional.empty() : Optional.of(this.fullscreenModeMonitor.mode(value2.intValue())));
        });
        this.list.addBig(exclusiveFullscreenModeOption);
        this.list.addSmall(displayOptions(this.options));
        this.list.addHeader(QUALITY_HEADER);
        this.list.addBig(this.options.graphicsPreset());
        this.list.addSmall(qualityOptions(this.options));
        this.list.addHeader(PREFERENCES_HEADER);
        this.list.addSmall(preferenceOptions(this.options));
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addTitle() {
        this.header.defaultCellSetting().alignHorizontallyCenter().alignVerticallyMiddle();
        this.header.addChild(new StringWidget(this.title, this.font));
        if (this.options.isRestartRequiredToApplyVideoSettings()) {
            this.restartWarning = new StringWidget(RESTART_REQUIRED, this.font);
            this.header.addChild(this.restartWarning);
        }
        this.layout.addToHeader(this.header);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (this.list != null) {
            AbstractWidget findOption = this.list.findOption(this.options.maxAnisotropyBit());
            if (findOption instanceof AbstractSliderButton) {
                AbstractSliderButton maxAnisotropy = (AbstractSliderButton) findOption;
                maxAnisotropy.active = this.options.textureFiltering().get() == TextureFilteringMethod.ANISOTROPIC;
            }
        }
        boolean restartRequired = this.options.isRestartRequiredToApplyVideoSettings();
        if (restartRequired && (this.restartWarning == null || !this.restartWarning.isVisible())) {
            if (this.restartWarning == null) {
                this.restartWarning = new StringWidget(RESTART_REQUIRED, this.font);
                this.header.addChild(this.restartWarning);
                addRenderableWidget(this.restartWarning);
            }
            this.restartWarning.setVisible(true);
            repositionElements();
        } else if (!restartRequired && this.restartWarning != null && this.restartWarning.isVisible()) {
            this.restartWarning.setVisible(false);
            repositionElements();
        }
        super.tick();
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen, net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.getWindow().changeFullscreenVideoMode();
        super.onClose();
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen, net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (this.options.mipmapLevels().get().intValue() != this.oldMipmaps || this.options.maxAnisotropyBit().get().intValue() != this.oldAnisotropyBit || this.options.textureFiltering().get() != this.oldTextureFiltering) {
            this.minecraft.updateMaxMipLevel(this.options.mipmapLevels().get().intValue());
            this.minecraft.delayTextureReload();
        }
        super.removed();
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            if (this.gpuWarnlistManager.isShowingWarning()) {
                List<Component> warningMessage = new ArrayList<>();
                warningMessage.add(WARNING_MESSAGE);
                warningMessage.add(CommonComponents.NEW_LINE);
                String rendererWarnings = this.gpuWarnlistManager.getRendererWarnings();
                if (rendererWarnings != null) {
                    warningMessage.add(CommonComponents.NEW_LINE);
                    warningMessage.add(Component.translatable("options.graphics.warning.renderer", rendererWarnings).withStyle(ChatFormatting.GRAY));
                }
                String vendorWarnings = this.gpuWarnlistManager.getVendorWarnings();
                if (vendorWarnings != null) {
                    warningMessage.add(CommonComponents.NEW_LINE);
                    warningMessage.add(Component.translatable("options.graphics.warning.vendor", vendorWarnings).withStyle(ChatFormatting.GRAY));
                }
                String versionWarnings = this.gpuWarnlistManager.getVersionWarnings();
                if (versionWarnings != null) {
                    warningMessage.add(CommonComponents.NEW_LINE);
                    warningMessage.add(Component.translatable("options.graphics.warning.version", versionWarnings).withStyle(ChatFormatting.GRAY));
                }
                this.minecraft.gui.setScreen(new UnsupportedGraphicsWarningScreen(WARNING_TITLE, warningMessage, ImmutableList.of(new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_ACCEPT, btn -> {
                    this.options.improvedTransparency().set(true);
                    Minecraft.getInstance().levelExtractor.allChanged();
                    this.gpuWarnlistManager.dismissWarning();
                    this.minecraft.gui.setScreen(this);
                }), new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_CANCEL, btn2 -> {
                    this.gpuWarnlistManager.dismissWarning();
                    this.options.improvedTransparency().set(false);
                    updateTransparencyButton();
                    this.minecraft.gui.setScreen(this);
                }))));
                return true;
            }
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        CycleButton<Integer> cycleButton;
        if (this.minecraft.hasControlDown()) {
            OptionInstance<Integer> guiScale = this.options.guiScale();
            OptionInstance.ValueSet<Integer> values = guiScale.values();
            if (values instanceof OptionInstance.ClampingLazyMaxIntRange) {
                OptionInstance.ClampingLazyMaxIntRange clampingLazyMaxIntRange = (OptionInstance.ClampingLazyMaxIntRange) values;
                int oldValue = guiScale.get().intValue();
                int adjustedOldValue = oldValue == 0 ? clampingLazyMaxIntRange.maxInclusive() + 1 : oldValue;
                int newValue = adjustedOldValue + ((int) Math.signum(scrollY));
                if (newValue != 0 && newValue <= clampingLazyMaxIntRange.maxInclusive() && newValue >= clampingLazyMaxIntRange.minInclusive() && (cycleButton = (CycleButton) this.list.findOption(guiScale)) != null) {
                    guiScale.set(Integer.valueOf(newValue));
                    cycleButton.setValue(Integer.valueOf(newValue));
                    this.list.setScrollAmount(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    return true;
                }
                return false;
            }
            return false;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    public void updateFullscreenButton(final boolean fullscreen) {
        if (this.list != null) {
            AbstractWidget fullscreenWidget = this.list.findOption(this.options.fullscreen());
            if (fullscreenWidget != null) {
                CycleButton<Boolean> fullscreenButton = (CycleButton) fullscreenWidget;
                fullscreenButton.setValue(Boolean.valueOf(fullscreen));
            }
            AbstractWidget exclusiveFullscreenWidget = this.list.findOption(this.options.exclusiveFullscreen());
            if (exclusiveFullscreenWidget != null) {
                CycleButton<Boolean> exclusiveFullscreenButton = (CycleButton) exclusiveFullscreenWidget;
                exclusiveFullscreenButton.setValue(this.options.exclusiveFullscreen().get());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen, net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        super.repositionElements();
        Monitor monitor = this.minecraft.getWindow().findBestMonitor();
        if (monitor != this.fullscreenModeMonitor) {
            if (this.list != null) {
                this.list.applyUnsavedChanges();
            }
            this.layout.removeChildren();
            this.header.removeChildren();
            this.restartWarning = null;
            rebuildWidgets();
        }
    }

    public void updateTransparencyButton() {
        OptionInstance<Boolean> option;
        AbstractWidget widget;
        if (this.list != null && (widget = this.list.findOption((option = this.options.improvedTransparency()))) != null) {
            CycleButton<Boolean> button = (CycleButton) widget;
            button.setValue(option.get());
        }
    }
}
