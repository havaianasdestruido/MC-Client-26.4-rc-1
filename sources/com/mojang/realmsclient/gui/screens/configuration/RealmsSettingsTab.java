package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.RealmTierConfigurationDto;
import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.RegionSelectionPreferenceDto;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.EqualSpacingLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsSettingsTab.class */
public class RealmsSettingsTab extends GridLayoutTab implements RealmsConfigurationTab {
    private static final int COMPONENT_WIDTH = 212;
    public static final Component TITLE = Component.translatable("mco.configure.world.settings.title");
    private static final Component NAME_LABEL = Component.translatable("mco.configure.world.name");
    private static final Component DESCRIPTION_LABEL = Component.translatable("mco.configure.world.description");
    private static final Component RENDER_DISTANCE_LABEL = Component.translatable("mco.configure.world.renderDistance");
    private static final Component RENDER_DISTANCE_TOOLTIP = Component.translatable("mco.configure.world.renderDistance.tooltip");
    private static final Component SIMULATION_DISTANCE_LABEL = Component.translatable("mco.configure.world.simulationDistance");
    private static final Component SIMULATION_DISTANCE_TOOLTIP = Component.translatable("mco.configure.world.simulationDistance.tooltip");
    private static final Component REGION_PREFERENCE_LABEL = Component.translatable("mco.configure.world.region_preference");
    private static final Tooltip REALM_NAME_VALIDATION_ERROR_TOOLTIP = Tooltip.create(Component.translatable("mco.configure.world.name.validation.whitespace"));
    private final RealmsConfigureWorldScreen configurationScreen;
    private final Minecraft minecraft;
    private RealmsServer serverData;
    private final Map<RealmsRegion, ServiceQuality> regionServiceQuality;
    private final ScrollableLayout scrollableLayout;
    private final Button closeOpenButton;
    private final EditBox descEdit;
    private final EditBox nameEdit;
    private final OptionInstance<Integer> renderDistanceOption;
    private final OptionInstance<Integer> simulationDistanceOption;
    private int initialRenderDistance;
    private int initialSimulationDistance;
    private final StringWidget selectedRegionStringWidget;
    private final ImageWidget selectedRegionImageWidget;
    private RegionSelection preferredRegionSelection;

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsSettingsTab$RegionSelection.class */
    public static final class RegionSelection extends Record {
        private final RegionSelectionPreference preference;
        private final RealmsRegion region;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab.RegionSelection.equals(java.lang.Object):boolean");
        }

        public RegionSelection(RegionSelectionPreference preference, RealmsRegion region) {
            this.preference = preference;
            this.region = region;
        }

        public RegionSelectionPreference preference() {
            return this.preference;
        }

        public RealmsRegion region() {
            return this.region;
        }
    }

    /* JADX WARN: Type inference failed for: r1v31, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v17, types: [net.minecraft.client.gui.components.Button$Builder] */
    public RealmsSettingsTab(final RealmsConfigureWorldScreen configurationScreen, final Minecraft minecraft, final RealmsServer serverData, final RealmTierConfigurationDto tierConfiguration, final Map<RealmsRegion, ServiceQuality> regionServiceQuality) {
        this.configurationScreen = configurationScreen;
        this.minecraft = minecraft;
        this.serverData = serverData;
        this.regionServiceQuality = regionServiceQuality;
        if (tierConfiguration != null) {
            RealmTierConfigurationDto.RealmTierRangeDto renderDistanceRange = tierConfiguration.renderDistance();
            this.initialRenderDistance = currentOrDefault(renderDistanceRange);
            this.renderDistanceOption = createDistanceOption("mco.configure.world.renderDistance", RENDER_DISTANCE_TOOLTIP, renderDistanceRange, this.initialRenderDistance);
            RealmTierConfigurationDto.RealmTierRangeDto simulationDistanceRange = tierConfiguration.simDistance();
            this.initialSimulationDistance = currentOrDefault(simulationDistanceRange);
            this.simulationDistanceOption = createDistanceOption("mco.configure.world.simulationDistance", SIMULATION_DISTANCE_TOOLTIP, simulationDistanceRange, this.initialSimulationDistance);
        } else {
            this.renderDistanceOption = null;
            this.simulationDistanceOption = null;
        }
        LinearLayout content = LinearLayout.vertical();
        content.defaultCellSetting().padding(8);
        this.scrollableLayout = (ScrollableLayout) this.layout.addChild(new ScrollableLayout(minecraft, content, configurationScreen.getContentHeight()), 0, 0);
        Font font = configurationScreen.getFont();
        this.nameEdit = new EditBox(minecraft.font, 0, 0, COMPONENT_WIDTH, 20, Component.translatable("mco.configure.world.name"));
        this.nameEdit.setMaxLength(32);
        this.nameEdit.setResponder(value -> {
            if (!isRealmNameValid()) {
                this.nameEdit.setTextColor(CommonColors.SOFT_RED);
                this.nameEdit.setTooltip(REALM_NAME_VALIDATION_ERROR_TOOLTIP);
                return;
            }
            this.nameEdit.setTooltip(null);
            this.nameEdit.setTextColor(-2039584);
        });
        content.addChild(CommonLayouts.labeledElement(font, this.nameEdit, NAME_LABEL));
        this.descEdit = new EditBox(minecraft.font, 0, 0, COMPONENT_WIDTH, 20, Component.translatable("mco.configure.world.description"));
        this.descEdit.setMaxLength(32);
        content.addChild(CommonLayouts.labeledElement(font, this.descEdit, DESCRIPTION_LABEL));
        if (this.renderDistanceOption != null && this.simulationDistanceOption != null) {
            content.addChild(CommonLayouts.labeledElement(font, this.renderDistanceOption.createButton(minecraft.options, 0, 0, COMPONENT_WIDTH), RENDER_DISTANCE_LABEL));
            content.addChild(CommonLayouts.labeledElement(font, this.simulationDistanceOption.createButton(minecraft.options, 0, 0, COMPONENT_WIDTH), SIMULATION_DISTANCE_LABEL));
        }
        LinearLayout selectedRegionAndButton = LinearLayout.vertical();
        Objects.requireNonNull(font);
        EqualSpacingLayout selectedRegion = (EqualSpacingLayout) selectedRegionAndButton.addChild(new EqualSpacingLayout(0, 0, COMPONENT_WIDTH, 9, EqualSpacingLayout.Orientation.HORIZONTAL));
        Objects.requireNonNull(font);
        this.selectedRegionStringWidget = (StringWidget) selectedRegion.addChild(new StringWidget(192, 9, Component.empty(), font));
        this.selectedRegionImageWidget = (ImageWidget) selectedRegion.addChild(ImageWidget.sprite(10, 8, ServiceQuality.UNKNOWN.getIcon()));
        selectedRegionAndButton.addChild(Button.builder(Component.translatable("mco.configure.world.buttons.region_preference"), button -> {
            openPreferenceSelector();
        }).bounds(0, 0, COMPONENT_WIDTH, 20).build());
        content.addChild(CommonLayouts.labeledElement(font, selectedRegionAndButton, REGION_PREFERENCE_LABEL));
        this.closeOpenButton = (Button) content.addChild((LinearLayout) Button.builder(Component.empty(), button2 -> {
            if (serverData.state == RealmsServer.State.OPEN) {
                minecraft.gui.setScreen(RealmsPopups.customPopupScreen(configurationScreen, Component.translatable("mco.configure.world.close.question.title"), Component.translatable("mco.configure.world.close.question.line1"), popup -> {
                    if (save()) {
                        configurationScreen.closeTheWorld();
                    }
                }));
            } else if (save()) {
                configurationScreen.openTheWorld(false);
            }
        }).bounds(0, 0, COMPONENT_WIDTH, 20).build(), content.newCellSettings().paddingBottom(8));
        this.closeOpenButton.active = false;
        updateData(serverData);
    }

    private static int currentOrDefault(final RealmTierConfigurationDto.RealmTierRangeDto range) {
        return ((Integer) Objects.requireNonNullElse(range.current(), Integer.valueOf(range.defaultValue()))).intValue();
    }

    private static OptionInstance<Integer> createDistanceOption(final String captionId, final Component tooltip, final RealmTierConfigurationDto.RealmTierRangeDto range, final int initialValue) {
        return new OptionInstance<>(captionId, OptionInstance.cachedConstantTooltip(tooltip), component, value -> {
            return Component.translatable("options.chunks", value);
        }, new OptionInstance.IntRange(range.min(), range.max()), Integer.valueOf(initialValue), num -> {
        });
    }

    private static MutableComponent getTranslatableFromPreference(final RegionSelection regionSelection) {
        MutableComponent translatable;
        if (regionSelection.preference().equals(RegionSelectionPreference.MANUAL) && regionSelection.region() != null) {
            translatable = Component.translatable(regionSelection.region().translationKey);
        } else {
            translatable = Component.translatable(regionSelection.preference().translationKey);
        }
        return translatable.withStyle(ChatFormatting.GRAY);
    }

    private static Identifier getServiceQualityIcon(final RegionSelection regionSelection, final Map<RealmsRegion, ServiceQuality> regionServiceQuality) {
        if (regionSelection.region() != null && regionServiceQuality.containsKey(regionSelection.region())) {
            ServiceQuality serviceQuality = regionServiceQuality.getOrDefault(regionSelection.region(), ServiceQuality.UNKNOWN);
            return serviceQuality.getIcon();
        }
        return ServiceQuality.UNKNOWN.getIcon();
    }

    private boolean isRealmNameValid() {
        String name = this.nameEdit.getValue();
        String trimmedName = name.trim();
        return !trimmedName.isEmpty() && name.length() == trimmedName.length();
    }

    private void openPreferenceSelector() {
        this.minecraft.gui.setScreen(new RealmsPreferredRegionSelectionScreen(this.configurationScreen, this::applyRegionPreferenceSelection, this.regionServiceQuality, this.preferredRegionSelection));
    }

    private void applyRegionPreferenceSelection(final RegionSelectionPreference preference, final RealmsRegion region) {
        this.preferredRegionSelection = new RegionSelection(preference, region);
        updateRegionPreferenceValues();
    }

    private void updateRegionPreferenceValues() {
        this.selectedRegionStringWidget.setMessage(getTranslatableFromPreference(this.preferredRegionSelection));
        this.selectedRegionImageWidget.updateResource(getServiceQualityIcon(this.preferredRegionSelection, this.regionServiceQuality));
        this.selectedRegionImageWidget.setVisible(this.preferredRegionSelection.preference == RegionSelectionPreference.MANUAL);
    }

    @Override // net.minecraft.client.gui.components.tabs.GridLayoutTab, net.minecraft.client.gui.components.tabs.Tab
    public void doLayout(final ScreenRectangle screenRectangle) {
        this.scrollableLayout.arrangeElements();
        this.scrollableLayout.setMaxHeight(screenRectangle.height() - 2);
        super.doLayout(screenRectangle);
    }

    @Override // com.mojang.realmsclient.gui.screens.configuration.RealmsConfigurationTab
    public void onSelected(final RealmsServer serverData) {
        updateData(serverData);
    }

    @Override // com.mojang.realmsclient.gui.screens.configuration.RealmsConfigurationTab
    public void updateData(final RealmsServer serverData) {
        this.serverData = serverData;
        if (serverData.regionSelectionPreference == null) {
            serverData.regionSelectionPreference = RegionSelectionPreferenceDto.DEFAULT;
        }
        if (serverData.regionSelectionPreference.regionSelectionPreference == RegionSelectionPreference.MANUAL && serverData.regionSelectionPreference.preferredRegion == null) {
            Optional<RealmsRegion> first = this.regionServiceQuality.keySet().stream().findFirst();
            first.ifPresent(region -> {
                serverData.regionSelectionPreference.preferredRegion = region;
            });
        }
        String key = serverData.state == RealmsServer.State.OPEN ? "mco.configure.world.buttons.close" : "mco.configure.world.buttons.open";
        this.closeOpenButton.setMessage(Component.translatable(key));
        this.closeOpenButton.active = true;
        this.preferredRegionSelection = new RegionSelection(serverData.regionSelectionPreference.regionSelectionPreference, serverData.regionSelectionPreference.preferredRegion);
        this.nameEdit.setValue((String) Objects.requireNonNullElse(serverData.getName(), LocalTime.ROOT_LOCALE));
        this.descEdit.setValue(serverData.getDescription());
        updateRegionPreferenceValues();
    }

    @Override // com.mojang.realmsclient.gui.screens.configuration.RealmsConfigurationTab
    public void onDeselected(final RealmsServer serverData) {
        save();
    }

    public boolean save() {
        String realmName = this.nameEdit.getValue().trim();
        int renderDistance = this.renderDistanceOption == null ? this.initialRenderDistance : this.renderDistanceOption.get().intValue();
        int simulationDistance = this.simulationDistanceOption == null ? this.initialSimulationDistance : this.simulationDistanceOption.get().intValue();
        int previousRenderDistance = this.initialRenderDistance;
        int previousSimulationDistance = this.initialSimulationDistance;
        Integer updatedRenderDistance = renderDistance == this.initialRenderDistance ? null : Integer.valueOf(renderDistance);
        Integer updatedSimulationDistance = simulationDistance == this.initialSimulationDistance ? null : Integer.valueOf(simulationDistance);
        if (this.serverData.regionSelectionPreference != null && Objects.equals(realmName, this.serverData.name) && Objects.equals(this.descEdit.getValue(), this.serverData.motd) && this.preferredRegionSelection.preference() == this.serverData.regionSelectionPreference.regionSelectionPreference && this.preferredRegionSelection.region() == this.serverData.regionSelectionPreference.preferredRegion && updatedRenderDistance == null && updatedSimulationDistance == null) {
            return true;
        }
        this.initialRenderDistance = renderDistance;
        this.initialSimulationDistance = simulationDistance;
        boolean saved = this.configurationScreen.saveSettings(realmName, this.descEdit.getValue(), this.preferredRegionSelection.preference(), this.preferredRegionSelection.region(), updatedRenderDistance, updatedSimulationDistance);
        if (!saved) {
            this.initialRenderDistance = previousRenderDistance;
            this.initialSimulationDistance = previousSimulationDistance;
        }
        return saved;
    }
}
