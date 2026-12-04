package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.PreferredRegionsDto;
import com.mojang.realmsclient.dto.RealmTierConfigurationDto;
import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.RegionDataDto;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.RegionSelectionPreferenceDto;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.dto.Subscription;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.CloseServerTask;
import com.mojang.realmsclient.util.task.OpenServerTask;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.RealmsButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.LoadingTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsConfigureWorldScreen.class */
public class RealmsConfigureWorldScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
    static final int FOOTER_SEPARATOR_HEIGHT = 2;
    private final RealmsMainScreen lastScreen;
    private RealmsServer serverData;
    private PreferredRegionsDto regions;
    private Subscription subscription;
    private RealmTierConfigurationDto tierConfiguration;
    private boolean tierConfigurationFetched;
    private final Map<RealmsRegion, ServiceQuality> regionServiceQuality;
    private final long serverId;
    private boolean stateChanged;
    private final TabManager tabManager;
    private Button playButton;
    private MenuTabBar tabNavigationBar;
    final HeaderAndFooterLayout layout;

    public RealmsConfigureWorldScreen(final RealmsMainScreen lastScreen, final long serverId, final RealmsServer serverData, final PreferredRegionsDto regions) {
        super(Component.empty());
        this.regionServiceQuality = new LinkedHashMap();
        this.tabManager = new TabManager(x$0 -> {
            this.addRenderableWidget(x$0);
        }, x$02 -> {
            this.removeWidget(x$02);
        }, this::onTabSelected, this::onTabDeselected);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.serverId = serverId;
        this.serverData = serverData;
        this.regions = regions;
    }

    public RealmsConfigureWorldScreen(final RealmsMainScreen lastScreen, final long serverId) {
        this(lastScreen, serverId, null, null);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        if (this.serverData == null) {
            fetchServerData(this.serverId);
        }
        if (this.regions == null) {
            fetchRegionData();
        }
        if (this.subscription == null) {
            fetchSubscription(this.serverId);
        }
        if (!this.tierConfigurationFetched) {
            fetchTierConfiguration(this.serverId);
        }
        Component loadingTitle = Component.translatable("mco.configure.world.loading");
        this.tabNavigationBar = MenuTabBar.builder(this.tabManager, this.width).addTab(RealmsWorldsTab.TITLE, new LoadingTab(getFont(), loadingTitle)).addTab(RealmsPlayersTab.TITLE, new LoadingTab(getFont(), loadingTitle)).addTab(RealmsSubscriptionTab.TITLE, new LoadingTab(getFont(), loadingTitle)).addTab(RealmsSettingsTab.TITLE, new LoadingTab(getFont(), loadingTitle)).build();
        this.tabNavigationBar.setTabActiveState(3, false);
        addRenderableWidget(this.tabNavigationBar);
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.playButton = (Button) footer.addChild(new RealmsButton(0, 0, 150, 20, PLAY_TEXT, button -> {
            onClose();
            RealmsMainScreen.play(this.serverData, this);
        }));
        this.playButton.active = false;
        footer.addChild(Button.builder(CommonComponents.GUI_BACK, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(button3 -> {
            button3.setTabOrderGroup(1);
            addRenderableWidget(button3);
        });
        this.tabNavigationBar.selectTab(0, false);
        repositionElements();
        if (this.serverData != null && this.regions != null && this.subscription != null) {
            onRealmsDataFetched();
        }
    }

    private void onTabSelected(final Tab tab) {
        if (this.serverData != null && (tab instanceof RealmsConfigurationTab)) {
            RealmsConfigurationTab configurationTab = (RealmsConfigurationTab) tab;
            configurationTab.onSelected(this.serverData);
        }
    }

    private void onTabDeselected(final Tab tab) {
        if (this.serverData != null && (tab instanceof RealmsConfigurationTab)) {
            RealmsConfigurationTab configurationTab = (RealmsConfigurationTab) tab;
            configurationTab.onDeselected(this.serverData);
        }
    }

    public int getContentHeight() {
        return this.layout.getContentHeight();
    }

    public int getHeaderHeight() {
        return this.layout.getHeaderHeight();
    }

    public Screen getLastScreen() {
        return this.lastScreen;
    }

    public Screen createErrorScreen(final RealmsServiceException exception) {
        return new RealmsGenericErrorScreen(exception, this.lastScreen);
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

    private void updateButtonStates() {
        if (this.serverData != null && this.playButton != null) {
            this.playButton.active = this.serverData.shouldPlayButtonBeActive();
            if (!this.playButton.active && this.serverData.state == RealmsServer.State.CLOSED) {
                this.playButton.setTooltip(Tooltip.create(RealmsServer.WORLD_CLOSED_COMPONENT));
            }
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.blit(GuiPipeline.TEXTURED, Screen.FOOTER_SEPARATOR, 0, (this.height - this.layout.getFooterHeight()) - 2, 0.0f, 0.0f, this.width, 2, 32, 2);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (this.tabNavigationBar.keyPressed(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void extractMenuBackground(final GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND, 0, 0, 0.0f, 0.0f, this.width, this.layout.getHeaderHeight(), 16, 16);
        extractMenuBackground(graphics, 0, this.layout.getHeaderHeight(), this.width, this.height);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        if (this.serverData != null) {
            Tab currentTab = this.tabManager.getCurrentTab();
            if (currentTab instanceof RealmsConfigurationTab) {
                RealmsConfigurationTab tab = (RealmsConfigurationTab) currentTab;
                tab.onDeselected(this.serverData);
            }
        }
        this.minecraft.gui.setScreen(this.lastScreen);
        if (this.stateChanged) {
            this.lastScreen.resetScreen();
        }
    }

    public void fetchRegionData() {
        RealmsUtil.supplyAsync((v0) -> {
            return v0.getPreferredRegionSelections();
        }, RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't get realms region data")).thenAcceptAsync(regions -> {
            this.regions = regions;
            onRealmsDataFetched();
        }, (Executor) this.minecraft);
    }

    public void fetchServerData(final long realmId) {
        RealmsUtil.supplyAsync(client -> {
            return client.getOwnRealm(realmId);
        }, RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't get own world")).thenAcceptAsync(serverData -> {
            this.serverData = serverData;
            onRealmsDataFetched();
        }, (Executor) this.minecraft);
    }

    public void fetchSubscription(final long realmId) {
        RealmsUtil.supplyAsync(client -> {
            return client.subscriptionFor(realmId);
        }, e -> {
            LOGGER.error("Couldn't get subscription", e);
            this.minecraft.execute(() -> {
                if (this.minecraft.gui.screen() instanceof RealmsConfigureWorldScreen) {
                    this.minecraft.gui.setScreen(createErrorScreen(e));
                }
            });
        }).thenAcceptAsync(subscription -> {
            this.subscription = subscription;
            onRealmsDataFetched();
        }, (Executor) this.minecraft);
    }

    private void fetchTierConfiguration(final long realmId) {
        RealmsUtil.supplyAsync(client -> {
            return client.getRealmTierConfiguration(realmId);
        }, RealmsUtil.openScreenAndLogOnFailure(this::createErrorScreen, "Couldn't get Realm tier configuration")).thenAcceptAsync(tierConfiguration -> {
            this.tierConfiguration = tierConfiguration;
            this.tierConfigurationFetched = true;
            onRealmsDataFetched();
        }, (Executor) this.minecraft);
    }

    private void onRealmsDataFetched() {
        if (this.serverData == null || this.regions == null || this.subscription == null || !this.tierConfigurationFetched) {
            return;
        }
        this.regionServiceQuality.clear();
        for (RegionDataDto region : this.regions.regionData()) {
            if (region.region() != RealmsRegion.INVALID_REGION) {
                this.regionServiceQuality.put(region.region(), region.serviceQuality());
            }
        }
        int focusedTabIndex = -1;
        if (this.tabNavigationBar != null) {
            focusedTabIndex = this.tabNavigationBar.getTabs().indexOf(this.tabManager.getCurrentTab());
        }
        if (this.tabNavigationBar != null) {
            removeWidget(this.tabNavigationBar);
        }
        this.tabNavigationBar = (MenuTabBar) addRenderableWidget(MenuTabBar.builder(this.tabManager, this.width).addTab(RealmsWorldsTab.TITLE, new RealmsWorldsTab(this, (Minecraft) Objects.requireNonNull(this.minecraft), this.serverData)).addTab(RealmsPlayersTab.TITLE, new RealmsPlayersTab(this, this.minecraft, this.serverData)).addTab(RealmsSubscriptionTab.TITLE, new RealmsSubscriptionTab(this, this.minecraft, this.serverData, this.subscription)).addTab(RealmsSettingsTab.TITLE, new RealmsSettingsTab(this, this.minecraft, this.serverData, this.tierConfiguration, this.regionServiceQuality)).build());
        setFocused(this.tabNavigationBar);
        if (focusedTabIndex != -1) {
            this.tabNavigationBar.selectTab(focusedTabIndex, false);
        }
        this.tabNavigationBar.setTabActiveState(3, !this.serverData.expired);
        if (this.serverData.expired) {
            this.tabNavigationBar.setTabTooltip(3, Tooltip.create(Component.translatable("mco.configure.world.settings.expired")));
        } else {
            this.tabNavigationBar.setTabTooltip(3, null);
        }
        updateButtonStates();
        repositionElements();
    }

    public void saveSlotSettings(final RealmsSlot slot) {
        RealmsSlot oldSlot = this.serverData.slots.get(Integer.valueOf(this.serverData.activeSlot));
        slot.options.templateId = oldSlot.options.templateId;
        slot.options.templateImage = oldSlot.options.templateImage;
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            if (this.serverData.activeSlot != slot.slotId) {
                throw new RealmsServiceException(RealmsError.CustomError.configurationError());
            }
            client.updateSlot(this.serverData.id, slot.slotId, slot.options, slot.settings);
            this.serverData.slots.put(Integer.valueOf(this.serverData.activeSlot), slot);
            if (slot.options.gameMode != oldSlot.options.gameMode || slot.isHardcore() != oldSlot.isHardcore()) {
                RealmsMainScreen.refreshServerList();
            }
            stateChanged();
            this.minecraft.gui.setScreen(this);
        } catch (RealmsServiceException e) {
            LOGGER.error("Couldn't save slot settings", e);
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(e, this));
        }
    }

    public boolean saveSettings(final String name, final String desc, final RegionSelectionPreference preference, final RealmsRegion region, final Integer renderDistance, final Integer simulationDistance) {
        String description = StringUtil.isBlank(desc) ? LocalTime.ROOT_LOCALE : desc;
        String finalName = StringUtil.isBlank(name) ? LocalTime.ROOT_LOCALE : name;
        RealmsRegion regionSelection = preference == RegionSelectionPreference.MANUAL ? region : null;
        RegionSelectionPreferenceDto currentRegionSelection = this.serverData.regionSelectionPreference;
        boolean configurationChanged = (Objects.equals(finalName, this.serverData.name) && Objects.equals(description, this.serverData.motd) && currentRegionSelection != null && preference == currentRegionSelection.regionSelectionPreference && regionSelection == currentRegionSelection.preferredRegion) ? false : true;
        if (!configurationChanged && renderDistance == null && simulationDistance == null) {
            return true;
        }
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            RegionSelectionPreferenceDto regionSelectionPreference = new RegionSelectionPreferenceDto(preference, regionSelection);
            if (configurationChanged) {
                RealmsSlot realmsSlot = this.serverData.slots.get(Integer.valueOf(this.serverData.activeSlot));
                client.updateConfiguration(this.serverData.id, finalName, description, regionSelectionPreference, realmsSlot.slotId, realmsSlot.options, realmsSlot.settings);
            }
            if (renderDistance != null) {
                client.updateRenderDistance(this.serverData.id, renderDistance.intValue());
            }
            if (simulationDistance != null) {
                client.updateSimulationDistance(this.serverData.id, simulationDistance.intValue());
            }
            if (configurationChanged) {
                this.serverData.regionSelectionPreference = regionSelectionPreference;
                this.serverData.name = name;
                this.serverData.motd = description;
            }
            stateChanged();
            this.minecraft.gui.setScreen(this);
            return true;
        } catch (RealmsServiceException e) {
            LOGGER.error("Couldn't save settings", e);
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(e, this));
            return false;
        }
    }

    public void openTheWorld(final boolean join) {
        RealmsConfigureWorldScreen screenWithKnownData = getNewScreenWithKnownData(this.serverData);
        this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(getNewScreen(), new OpenServerTask(this.serverData, screenWithKnownData, join, this.minecraft)));
    }

    public void closeTheWorld() {
        RealmsConfigureWorldScreen screenWithKnownData = getNewScreenWithKnownData(this.serverData);
        this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(getNewScreen(), new CloseServerTask(this.serverData, screenWithKnownData)));
    }

    public void stateChanged() {
        this.stateChanged = true;
        if (this.tabNavigationBar != null) {
            for (Tab child : this.tabNavigationBar.getTabs()) {
                if (child instanceof RealmsConfigurationTab) {
                    RealmsConfigurationTab tab = (RealmsConfigurationTab) child;
                    tab.updateData(this.serverData);
                }
            }
        }
    }

    public boolean invitePlayer(final long serverId, final String name) {
        RealmsClient client = RealmsClient.getOrCreate();
        try {
            List<PlayerInfo> players = client.invite(serverId, name);
            if (this.serverData != null) {
                this.serverData.players = players;
            } else {
                this.serverData = client.getOwnRealm(serverId);
            }
            stateChanged();
            return true;
        } catch (RealmsServiceException e) {
            LOGGER.error("Couldn't invite user", e);
            return false;
        }
    }

    public RealmsConfigureWorldScreen getNewScreen() {
        RealmsConfigureWorldScreen realmsConfigureWorldScreen = new RealmsConfigureWorldScreen(this.lastScreen, this.serverId);
        realmsConfigureWorldScreen.stateChanged = this.stateChanged;
        return realmsConfigureWorldScreen;
    }

    public RealmsConfigureWorldScreen getNewScreenWithKnownData(final RealmsServer serverData) {
        RealmsConfigureWorldScreen realmsConfigureWorldScreen = new RealmsConfigureWorldScreen(this.lastScreen, this.serverId, serverData, this.regions);
        realmsConfigureWorldScreen.stateChanged = this.stateChanged;
        return realmsConfigureWorldScreen;
    }
}
