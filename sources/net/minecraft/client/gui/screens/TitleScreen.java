package net.minecraft.client.gui.screens;

import com.google.common.base.Predicates;
import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.FriendsButton;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.Panorama;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ARGB;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/TitleScreen.class */
public class TitleScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component TITLE = Component.translatable("narrator.screen.title");
    private static final Component COPYRIGHT_TEXT = Component.translatable("title.credits");
    private static final String DEMO_LEVEL_ID = "Demo_World";
    private SplashRenderer splash;
    private RealmsNotificationsScreen realmsNotificationsScreen;
    private FriendsButton friends;
    private boolean fading;
    private long fadeInStart;
    private final LogoRenderer logoRenderer;

    public TitleScreen() {
        this(false);
    }

    public TitleScreen(final boolean fading) {
        this(fading, null);
    }

    public TitleScreen(final boolean fading, final LogoRenderer logoRenderer) {
        super(TITLE);
        this.fading = fading;
        this.logoRenderer = (LogoRenderer) Objects.requireNonNullElseGet(logoRenderer, () -> {
            return new LogoRenderer(false);
        });
        this.minecraft.gameRenderer.panorama().startSpin();
    }

    private boolean realmsNotificationsEnabled() {
        return this.realmsNotificationsScreen != null;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        if (realmsNotificationsEnabled()) {
            this.realmsNotificationsScreen.tick();
        }
        if (this.minecraft.getPlayerSocialManager().isFriendListEnabled() && this.friends != null) {
            this.friends.refreshIncomingRequestCount();
        }
    }

    public static void registerTextures(final TextureManager textureManager) {
        textureManager.registerProvider(LogoRenderer.MINECRAFT_LOGO, TextureProvider2d.INSTANCE);
        textureManager.registerProvider(LogoRenderer.MINECRAFT_EDITION, TextureProvider2d.INSTANCE);
        textureManager.registerProvider(Panorama.PANORAMA_OVERLAY, TextureProvider2d.INSTANCE);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean isPauseScreen() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        int topPos;
        if (this.splash == null) {
            this.splash = this.minecraft.gui.splashManager().getSplash();
        }
        int copyrightWidth = this.font.width(COPYRIGHT_TEXT);
        int copyrightX = (this.width - copyrightWidth) - 2;
        int topPos2 = (this.height / 4) + 48;
        if (this.minecraft.isDemo()) {
            topPos = createDemoMenuOptions(topPos2, 24);
        } else {
            topPos = createNormalMenuOptions(topPos2, 24);
        }
        int topPos3 = topPos + 24;
        this.friends = (FriendsButton) addRenderableWidget(CommonButtons.friends(20, button -> {
            OnlineOptionsScreen.confirmFriendsListEnabled(this.minecraft, () -> {
                this.minecraft.gui.setScreen(new FriendsOverlayScreen(this.minecraft, this));
            }, this);
        }, (this.minecraft.isDemo() || this.minecraft.isOfflineDeveloperMode()) ? false : true));
        int currentButton = 0 + 1;
        this.friends.setPosition(getHorizontalPosition(currentButton, 3, 20), topPos3);
        SpriteIconButton language = (SpriteIconButton) addRenderableWidget(CommonButtons.language(20, button2 -> {
            this.minecraft.gui.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        }, true));
        int currentButton2 = currentButton + 1;
        language.setPosition(getHorizontalPosition(currentButton2, 3, 20), topPos3);
        SpriteIconButton accessibility = (SpriteIconButton) addRenderableWidget(CommonButtons.accessibility(20, button3 -> {
            this.minecraft.gui.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options));
        }, true));
        accessibility.setPosition(getHorizontalPosition(currentButton2 + 1, 3, 20), topPos3);
        int topPos4 = topPos3 + 24;
        addRenderableWidget(Button.builder(Component.translatable("menu.options"), button4 -> {
            this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options));
        }).bounds((this.width / 2) - 100, topPos4, 98, 20).build());
        addRenderableWidget(new DraftIconButton((this.width / 2) + 2, topPos4, 98, 20, Component.translatable("menu.quit"), button5 -> {
            ReportingContext reportingContext = this.minecraft.getReportingContext();
            Minecraft minecraft = this.minecraft;
            Minecraft minecraft2 = this.minecraft;
            Objects.requireNonNull(minecraft2);
            reportingContext.draftReportHandled(minecraft, this, this::stop, true);
        }, PauseScreen.DRAFT_REPORT_TOOLTIP, Predicates.alwaysTrue()));
        addRenderableWidget(new PlainTextButton(copyrightX, this.height - 10, copyrightWidth, 10, COPYRIGHT_TEXT, button6 -> {
            this.minecraft.gui.setScreen(new CreditsAndAttributionScreen(this));
        }, this.font));
        if (this.realmsNotificationsScreen == null) {
            this.realmsNotificationsScreen = new RealmsNotificationsScreen();
        }
        if (realmsNotificationsEnabled()) {
            this.realmsNotificationsScreen.init(this.width, this.height);
        }
    }

    private int getHorizontalPosition(final int currentButton, final int numberOfButtons, final int buttonWidth) {
        int totalWidth = (numberOfButtons * buttonWidth) + ((numberOfButtons - 1) * 4);
        return ((this.width / 2) - (totalWidth / 2)) + ((currentButton - 1) * (buttonWidth + 4));
    }

    /* JADX WARN: Type inference failed for: r1v15, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v22, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    private int createNormalMenuOptions(int topPos, final int spacing) {
        Button singleplayerButton = (Button) addRenderableWidget(Button.builder(Component.translatable("menu.singleplayer"), button -> {
            this.minecraft.gui.setScreen(new SelectWorldScreen(this));
        }).bounds((this.width / 2) - 100, topPos, 200, 20).build());
        if (DevUtil.IS_RUNNING_IN_IDE) {
            addRenderableWidget(Button.builder(Component.literal("TW"), button2 -> {
                CreateWorldScreen.testWorld(this.minecraft, () -> {
                    this.minecraft.gui.setScreen(this);
                });
            }).bounds(singleplayerButton.getX() + singleplayerButton.getWidth() + 2, topPos, 20, 20).build());
        }
        Component multiplayerDisabledReason = getMultiplayerDisabledReason();
        boolean multiplayerAllowed = multiplayerDisabledReason == null;
        Tooltip tooltip = multiplayerDisabledReason != null ? Tooltip.create(multiplayerDisabledReason) : null;
        int topPos2 = topPos + spacing;
        ((Button) addRenderableWidget(Button.builder(Component.translatable("menu.multiplayer"), button3 -> {
            Screen screen = this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
            this.minecraft.gui.setScreen(screen);
        }).bounds((this.width / 2) - 100, topPos2, 200, 20).tooltip(tooltip).build())).active = multiplayerAllowed;
        int topPos3 = topPos2 + spacing;
        ((Button) addRenderableWidget(Button.builder(Component.translatable("menu.online"), button4 -> {
            this.minecraft.gui.setScreen(new RealmsMainScreen(this));
        }).bounds((this.width / 2) - 100, topPos3, 200, 20).tooltip(tooltip).build())).active = multiplayerAllowed;
        return topPos3;
    }

    private Component getMultiplayerDisabledReason() {
        if (this.minecraft.allowsMultiplayer()) {
            return null;
        }
        if (this.minecraft.isNameBanned()) {
            return Component.translatable("title.multiplayer.disabled.banned.name");
        }
        BanDetails multiplayerBan = this.minecraft.multiplayerBan();
        if (multiplayerBan != null) {
            if (multiplayerBan.expires() != null) {
                return Component.translatable("title.multiplayer.disabled.banned.temporary");
            }
            return Component.translatable("title.multiplayer.disabled.banned.permanent");
        }
        return Component.translatable("title.multiplayer.disabled");
    }

    /* JADX WARN: Type inference failed for: r1v3, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v8, types: [net.minecraft.client.gui.components.Button$Builder] */
    private int createDemoMenuOptions(int topPos, final int spacing) {
        boolean demoWorldPresent = checkDemoWorldPresence();
        addRenderableWidget(Button.builder(Component.translatable("menu.playdemo"), button -> {
            if (demoWorldPresent) {
                this.minecraft.createWorldOpenFlows().openWorld(DEMO_LEVEL_ID, () -> {
                    this.minecraft.gui.setScreen(this);
                });
            } else {
                this.minecraft.createWorldOpenFlows().createFreshLevel(DEMO_LEVEL_ID, MinecraftServer.DEMO_SETTINGS, WorldOptions.DEMO_OPTIONS, WorldPresets::createNormalWorldDimensions, this);
            }
        }).bounds((this.width / 2) - 100, topPos, 200, 20).build());
        int topPos2 = topPos + spacing;
        Button resetDemoButton = (Button) addRenderableWidget(Button.builder(Component.translatable("menu.resetdemo"), button2 -> {
            LevelStorageSource levelSource = this.minecraft.getLevelSource();
            try {
                LevelStorageSource.LevelStorageAccess levelAccess = levelSource.createAccess(DEMO_LEVEL_ID);
                if (levelAccess.hasWorldData()) {
                    this.minecraft.gui.setScreen(new ConfirmScreen(this::confirmDemo, Component.translatable("selectWorld.deleteQuestion"), Component.translatable("selectWorld.deleteWarning", MinecraftServer.DEMO_SETTINGS.levelName()), Component.translatable("selectWorld.deleteButton"), CommonComponents.GUI_CANCEL));
                }
                if (levelAccess != null) {
                    levelAccess.close();
                }
            } catch (IOException e) {
                SystemToast.onWorldAccessFailure(this.minecraft, DEMO_LEVEL_ID);
                LOGGER.warn("Failed to access demo world", e);
            }
        }).bounds((this.width / 2) - 100, topPos2, 200, 20).build());
        resetDemoButton.active = demoWorldPresent;
        return topPos2;
    }

    private boolean checkDemoWorldPresence() {
        try {
            LevelStorageSource.LevelStorageAccess levelSource = this.minecraft.getLevelSource().createAccess(DEMO_LEVEL_ID);
            boolean hasWorldData = levelSource.hasWorldData();
            if (levelSource != null) {
                levelSource.close();
            }
            return hasWorldData;
        } catch (IOException e) {
            SystemToast.onWorldAccessFailure(this.minecraft, DEMO_LEVEL_ID);
            LOGGER.warn("Failed to read demo world data", e);
            return false;
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        if (this.fadeInStart == 0 && this.fading) {
            this.fadeInStart = Util.getMillis();
        }
        float widgetFade = 1.0f;
        if (this.fading) {
            float fade = ((float) (Util.getMillis() - this.fadeInStart)) / 2000.0f;
            if (fade > 1.0f) {
                this.fading = false;
            } else {
                widgetFade = Mth.clampedMap(Math.clamp(fade, 0.0f, 1.0f), 0.5f, 1.0f, 0.0f, 1.0f);
            }
            fadeWidgets(widgetFade);
        }
        extractPanorama(graphics);
        super.extractRenderState(graphics);
        this.logoRenderer.extractRenderState(graphics, this.width, this.logoRenderer.keepLogoThroughFade() ? 1.0f : widgetFade);
        if (this.splash != null && !this.minecraft.options.hideSplashTexts().get().booleanValue()) {
            this.splash.extractRenderState(graphics, this.width, this.font, widgetFade);
        }
        String versionString = "Minecraft " + SharedConstants.getCurrentVersion().name();
        if (this.minecraft.isDemo()) {
            versionString = versionString + " Demo";
        }
        if (Minecraft.checkModStatus().shouldReportAsModified()) {
            versionString = versionString + I18n.get("menu.modded", new Object[0]);
        }
        graphics.text(this.font, versionString, 2, this.height - 10, ARGB.white(widgetFade));
        if (realmsNotificationsEnabled() && widgetFade >= 1.0f) {
            this.realmsNotificationsScreen.extractRenderState(graphics);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void extractBackground(final GuiGraphicsExtractor graphics) {
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (realmsNotificationsEnabled() && this.realmsNotificationsScreen.mouseClicked(event, doubleClick)) {
            return true;
        }
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (this.realmsNotificationsScreen != null) {
            this.realmsNotificationsScreen.removed();
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        super.added();
        if (this.realmsNotificationsScreen != null) {
            this.realmsNotificationsScreen.added();
        }
    }

    private void confirmDemo(final boolean result) {
        if (result) {
            try {
                LevelStorageSource.LevelStorageAccess levelSource = this.minecraft.getLevelSource().createAccess(DEMO_LEVEL_ID);
                levelSource.deleteLevel();
                if (levelSource != null) {
                    levelSource.close();
                }
            } catch (IOException e) {
                SystemToast.onWorldDeleteFailure(this.minecraft, DEMO_LEVEL_ID);
                LOGGER.warn("Failed to delete demo world", e);
            }
        }
        this.minecraft.gui.setScreen(this);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean canInterruptWithAnotherScreen() {
        return true;
    }
}
