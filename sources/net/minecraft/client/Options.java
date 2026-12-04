package net.minecraft.client;

import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundPreviewHandler;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.DevUtil;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/Options.class */
public class Options {
    public static final int RENDER_DISTANCE_SHORT = 4;
    public static final int RENDER_DISTANCE_FAR = 12;
    public static final int RENDER_DISTANCE_REALLY_FAR = 16;
    public static final int RENDER_DISTANCE_EXTREME = 32;
    private static final String DEFAULT_SOUND_DEVICE = "";
    private final OptionInstance<Integer> renderDistance;
    private final OptionInstance<Integer> simulationDistance;
    public static final int UNLIMITED_FRAMERATE_CUTOFF = 260;
    private boolean isApplyingGraphicsPreset;
    private static final int BLURRINESS_DEFAULT_VALUE = 5;
    private final OptionInstance<Boolean> narratorHotkey;
    public String fullscreenVideoModeString;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus;
    private final Set<PlayerModelPart> modelParts;
    private final OptionInstance<HumanoidArm> mainHand;
    public int overrideWidth;
    public int overrideHeight;
    private final OptionInstance<Double> chatScale;
    private final OptionInstance<Double> chatWidth;
    private final OptionInstance<Double> chatHeightUnfocused;
    private final OptionInstance<Double> chatHeightFocused;
    private final OptionInstance<Double> chatDelay;
    private final OptionInstance<Double> notificationDisplayTime;
    private final OptionInstance<Integer> mipmapLevels;
    private final OptionInstance<Integer> maxAnisotropyBit;
    private final OptionInstance<TextureFilteringMethod> textureFiltering;
    private boolean useNativeTransport;
    private final OptionInstance<AttackIndicatorStatus> attackIndicator;
    public TutorialSteps tutorialStep;
    public boolean joinedFirstServer;
    private final OptionInstance<Integer> biomeBlendRadius;
    private final OptionInstance<Double> mouseWheelSensitivity;
    private final OptionInstance<Boolean> allowCursorChanges;
    private final OptionInstance<Boolean> quitShortcuts;
    private final OptionInstance<Boolean> ctrlClickEmulatesRightClick;
    public int glDebugVerbosity;
    private final OptionInstance<Boolean> autoJump;
    private final OptionInstance<Boolean> rotateWithMinecart;
    private final OptionInstance<Boolean> operatorItemsTab;
    private final OptionInstance<Boolean> autoSuggestions;
    private final OptionInstance<Boolean> chatColors;
    private final OptionInstance<Boolean> chatLinks;
    private final OptionInstance<Boolean> chatLinksPrompt;
    private final OptionInstance<Boolean> enableVsync;
    private final OptionInstance<Boolean> entityShadows;
    private final OptionInstance<Boolean> forceUnicodeFont;
    private final OptionInstance<Boolean> japaneseGlyphVariants;
    private final OptionInstance<Boolean> invertXMouse;
    private final OptionInstance<Boolean> invertYMouse;
    private final OptionInstance<Boolean> discreteMouseScroll;
    private final OptionInstance<Boolean> realmsNotifications;
    private final OptionInstance<Boolean> allowServerListing;
    private final OptionInstance<Boolean> reducedDebugInfo;
    private final OptionInstance<Boolean> inGameNotification;
    private final OptionInstance<PresenceSharing> sharePresence;
    private final Map<SoundSource, OptionInstance<Double>> soundSourceVolumes;
    private final OptionInstance<Boolean> showSubtitles;
    private final OptionInstance<Boolean> directionalAudio;
    private final OptionInstance<Boolean> backgroundForChatOnly;
    private final OptionInstance<Boolean> fullscreen;
    private final OptionInstance<Boolean> exclusiveFullscreen;
    private final OptionInstance<Boolean> macFullscreenMenuVisibility;
    private final OptionInstance<Boolean> bobView;
    private final OptionInstance<Boolean> toggleCrouch;
    private final OptionInstance<Boolean> toggleSprint;
    private final OptionInstance<Boolean> toggleAttack;
    private final OptionInstance<Boolean> toggleUse;
    private final OptionInstance<Integer> sprintWindow;
    public boolean skipMultiplayerWarning;
    private final OptionInstance<Boolean> hideMatchedNames;
    private final OptionInstance<Boolean> showAutosaveIndicator;
    private final OptionInstance<Boolean> onlyShowSecureChat;
    private final OptionInstance<Boolean> saveChatDrafts;
    public final KeyMapping keyUp;
    public final KeyMapping keyLeft;
    public final KeyMapping keyDown;
    public final KeyMapping keyRight;
    public final KeyMapping keyJump;
    public final KeyMapping keyShift;
    public final KeyMapping keySprint;
    public final KeyMapping keyInventory;
    public final KeyMapping keySwapOffhand;
    public final KeyMapping keyDrop;
    public final KeyMapping keyRepeatRecipeOrTrade;
    public final KeyMapping keyUse;
    public final KeyMapping keyAttack;
    public final KeyMapping keyPickItem;
    public final KeyMapping keyChat;
    public final KeyMapping keyPlayerList;
    public final KeyMapping keyCommand;
    public final KeyMapping keyFriends;
    public final KeyMapping keyOtherPlayers;
    public final KeyMapping keyScreenshot;
    public final KeyMapping keyTogglePerspective;
    public final KeyMapping keySmoothCamera;
    public final KeyMapping keyFullscreen;
    public final KeyMapping keyAdvancements;
    public final KeyMapping keyQuickActions;
    public final KeyMapping keyToggleGui;
    public final KeyMapping keyToggleSpectatorShaderEffects;
    public final KeyMapping[] keyHotbarSlots;
    public final KeyMapping keySaveHotbarActivator;
    public final KeyMapping keyLoadHotbarActivator;
    public final KeyMapping keySpectatorOutlines;
    public final KeyMapping keySpectatorHotbar;
    public final KeyMapping keyDebugOverlay;
    public final KeyMapping keyDebugModifier;
    public final KeyMapping keyDebugCrash;
    public final KeyMapping keyDebugReloadChunk;
    public final KeyMapping keyDebugShowHitboxes;
    public final KeyMapping keyDebugClearChat;
    public final KeyMapping keyDebugShowChunkBorders;
    public final KeyMapping keyDebugShowAdvancedTooltips;
    public final KeyMapping keyDebugCopyRecreateCommand;
    public final KeyMapping keyDebugSpectate;
    public final KeyMapping keyDebugSwitchGameMode;
    public final KeyMapping keyDebugDebugOptions;
    public final KeyMapping keyDebugFocusPause;
    public final KeyMapping keyDebugDumpDynamicTextures;
    public final KeyMapping keyDebugReloadResourcePacks;
    public final KeyMapping keyDebugProfiling;
    public final KeyMapping keyDebugCopyLocation;
    public final KeyMapping keyDebugDumpVersion;
    public final KeyMapping keyDebugPofilingChart;
    public final KeyMapping keyDebugFpsCharts;
    public final KeyMapping keyDebugNetworkCharts;
    public final KeyMapping keyDebugLightmapTexture;
    public final KeyMapping keyDebugSwitchTranslucencyMode;
    public final KeyMapping keyDebugEnvironmentAttributeOptions;
    public final KeyMapping[] debugKeys;
    public final KeyMapping[] keyMappings;
    protected Minecraft minecraft;
    private final File optionsFile;
    private CameraType cameraType;
    public String lastMpIp;
    public boolean smoothCamera;
    private final OptionInstance<Integer> fov;
    private final OptionInstance<Boolean> telemetryOptInExtra;
    private final OptionInstance<Double> screenEffectScale;
    private final OptionInstance<Double> fovEffectScale;
    private final OptionInstance<Double> darknessEffectScale;
    private final OptionInstance<Double> glintSpeed;
    private final OptionInstance<Double> glintStrength;
    private final OptionInstance<Double> damageTiltStrength;
    private final OptionInstance<Double> gamma;
    public static final int AUTO_GUI_SCALE = 0;
    private static final int MAX_GUI_SCALE_INCLUSIVE = 2147483646;
    private final OptionInstance<Integer> guiScale;
    public static final int DEBUG_GUI_SCALE_UNCHANGED = -1;
    private final OptionInstance<Integer> debugGuiScale;
    private final OptionInstance<ParticleStatus> particles;
    private final OptionInstance<NarratorStatus> narrator;
    public String languageCode;
    private final OptionInstance<String> soundDevice;
    public boolean onboardAccessibility;
    private final OptionInstance<MusicManager.MusicFrequency> musicFrequency;
    private final OptionInstance<MusicToastDisplayState> musicToast;
    public boolean syncWrites;
    public boolean startedCleanly;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final TypeToken<List<String>> LIST_OF_STRINGS_TYPE = new TypeToken<List<String>>() { // from class: net.minecraft.client.Options.1
    };
    private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
    private static final Component TOOLTIP_NEEDS_RESTART = Component.translatable("options.needsRestart");
    private static final Component ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND = Component.translatable("options.darkMojangStudiosBackgroundColor.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES = Component.translatable("options.hideLightningFlashes.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS = Component.translatable("options.hideSplashTexts.tooltip");
    private static final Component GRAPHICS_API_TOOLTIP = Component.translatable("options.graphicsApi.tooltip");
    private static final Component PREFER_DXGI_TOOLTIP = Component.translatable("options.preferDXGIPresent.tooltip.experimental");
    private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED = Component.translatable("options.inactivityFpsLimit.minimized.tooltip");
    private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_AFK = Component.translatable("options.inactivityFpsLimit.afk.tooltip");
    private static final Component GRAPHICS_TOOLTIP_WEATHER_RADIUS = Component.translatable("options.weatherRadius.tooltip");
    private static final Component GRAPHICS_TOOLTIP_CUTOUT_LEAVES = Component.translatable("options.cutoutLeaves.tooltip");
    private static final Component GRAPHICS_TOOLTIP_VIGNETTE = Component.translatable("options.vignette.tooltip");
    private static final Component GRAPHICS_TOOLTIP_IMPROVED_FOG = Component.translatable("options.improvedFog.tooltip");
    private static final Component GRAPHICS_TOOLTIP_IMPROVED_TRANSPARENCY = Component.translatable("options.improvedTransparency.oitWithCloudsInFog.tooltip");
    private static final Component GRAPHICS_TOOLTIP_CHUNK_FADE = Component.translatable("options.chunkFade.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE = Component.translatable("options.prioritizeChunkUpdates.none.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = Component.translatable("options.prioritizeChunkUpdates.byPlayer.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY = Component.translatable("options.prioritizeChunkUpdates.nearby.tooltip");
    private static final Component MENU_BACKGROUND_BLURRINESS_TOOLTIP = Component.translatable("options.accessibility.menu_background_blurriness.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_CONTRAST_MODE = Component.translatable("options.accessibility.high_contrast.tooltip");
    private static final Component HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP = Component.translatable("options.accessibility.high_contrast_block_outline.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME = Component.translatable("options.notifications.display_time.tooltip");
    private static final Component GRAPHICS_TOOLTIP_ANISOTROPIC_FILTERING = Component.translatable("options.maxAnisotropy.tooltip");
    private static final Component FILTERING_NONE_TOOLTIP = Component.translatable("options.textureFiltering.none.tooltip");
    private static final Component FILTERING_RGSS_TOOLTIP = Component.translatable("options.textureFiltering.rgss.tooltip");
    private static final Component FILTERING_ANISOTROPIC_TOOLTIP = Component.translatable("options.textureFiltering.anisotropic.tooltip");
    private static final Component ALLOW_CURSOR_CHANGES_TOOLTIP = Component.translatable("options.allowCursorChanges.tooltip");
    private static final Component QUIT_SHORTCUTS_TOOLTIP = Component.translatable("options.quitShortcuts.tooltip");
    private static final Component CTRL_CLICK_EMULATES_RIGHT_CLICK_TOOLTIP = Component.translatable("options.ctrlClickEmulatesRightClick.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART = Component.translatable("options.rotateWithMinecart.tooltip");
    private static final Component REALMS_NOTIFICATIONS_TOOLTIP = Component.translatable("options.realmsNotifications.tooltip");
    private static final Component ALLOW_SERVER_LISTING_TOOLTIP = Component.translatable("options.allowServerListing.tooltip");
    private static final Component IN_GAME_NOTIFICATION_TOOLTIP = Component.translatable("options.inGameNotification.tooltip");
    private static final Component CLOSED_CAPTIONS_TOOLTIP = Component.translatable("options.showSubtitles.tooltip");
    private static final Component DIRECTIONAL_AUDIO_TOOLTIP_ON = Component.translatable("options.directionalAudio.on.tooltip");
    private static final Component DIRECTIONAL_AUDIO_TOOLTIP_OFF = Component.translatable("options.directionalAudio.off.tooltip");
    private static final Component TOOLTIP_EXCLUSIVE_FULLSCREEN_ON = Component.translatable("options.exclusiveFullscreen.on.tooltip");
    private static final Component TOOLTIP_EXCLUSIVE_FULLSCREEN_OFF = Component.translatable("options.exclusiveFullscreen.off.tooltip");
    private static final Component MAC_FULLSCREEN_MENU_VISIBILITY_TOOLTIP = Component.translatable("options.macFullscreenMenuVisibility.tooltip");
    private static final Component KEY_TOGGLE = Component.translatable("options.key.toggle");
    private static final Component KEY_HOLD = Component.translatable("options.key.hold");
    private static final Component SPRINT_WINDOW_TOOLTIP = Component.translatable("options.sprintWindow.tooltip");
    private static final Component CHAT_TOOLTIP_HIDE_MATCHED_NAMES = Component.translatable("options.hideMatchedNames.tooltip");
    private static final Component CHAT_TOOLTIP_ONLY_SHOW_SECURE = Component.translatable("options.onlyShowSecureChat.tooltip");
    private static final Component CHAT_TOOLTIP_SAVE_DRAFTS = Component.translatable("options.chat.drafts.tooltip");
    private static final Component TELEMETRY_TOOLTIP = Component.translatable("options.telemetry.button.tooltip", Component.translatable("options.telemetry.state.minimal"), Component.translatable("options.telemetry.state.all"));
    private static final Component ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT = Component.translatable("options.screenEffectScale.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_FOV_EFFECT = Component.translatable("options.fovEffectScale.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT = Component.translatable("options.darknessEffectScale.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_GLINT_SPEED = Component.translatable("options.glintSpeed.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH = Component.translatable("options.glintStrength.tooltip");
    private static final Component ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH = Component.translatable("options.damageTiltStrength.tooltip");
    private static final Component DEBUG_GUI_SCALE_TOOLTIP = Component.translatable("options.debugGuiScale.tooltip");
    private static final Component MUSIC_FREQUENCY_TOOLTIP = Component.translatable("options.music_frequency.tooltip");
    private final OptionInstance<Boolean> darkMojangStudiosBackground = OptionInstance.createBoolean("options.darkMojangStudiosBackgroundColor", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND), false);
    private final OptionInstance<Boolean> hideLightningFlash = OptionInstance.createBoolean("options.hideLightningFlashes", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES), false);
    private final OptionInstance<Boolean> hideSplashTexts = OptionInstance.createBoolean("options.hideSplashTexts", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS), false);
    private final OptionInstance<Double> sensitivity = new OptionInstance<>("options.sensitivity", OptionInstance.noTooltip(), caption, value -> {
        if (value.doubleValue() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return genericValueLabel(caption, Component.translatable("options.sensitivity.min"));
        }
        if (value.doubleValue() == 1.0d) {
            return genericValueLabel(caption, Component.translatable("options.sensitivity.max"));
        }
        return percentValueLabel(caption, 2.0d * value.doubleValue());
    }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(0.5d), OptionInstance.NO_ACTION);
    private int serverRenderDistance = 0;
    private final OptionInstance<Double> entityDistanceScaling = new OptionInstance<>("options.entityDistanceScaling", OptionInstance.noTooltip(), (v0, v1) -> {
        return percentValueLabel(v0, v1);
    }, new OptionInstance.IntRange(2, 20).xmap(value -> {
        return Double.valueOf(value / 4.0d);
    }, value2 -> {
        return (int) (value2.doubleValue() * 4.0d);
    }, true), Codec.doubleRange(0.5d, 5.0d), Double.valueOf(1.0d), d -> {
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Integer> framerateLimit = new OptionInstance<>("options.framerateLimit", OptionInstance.noTooltip(), caption, value -> {
        if (value.intValue() == 260) {
            return genericValueLabel(caption, Component.translatable("options.framerateLimit.max"));
        }
        return genericValueLabel(caption, Component.translatable("options.framerate", value));
    }, new OptionInstance.IntRange(1, 26).xmap(value2 -> {
        return Integer.valueOf(value2 * 10);
    }, value3 -> {
        return value3.intValue() / 10;
    }, true), Codec.intRange(10, 260), 120, value4 -> {
        Minecraft.getInstance().getFramerateLimitTracker().setFramerateLimit(value4.intValue());
    });
    private PreferredGraphicsApi preferredGraphicsBackendFromStartup = PreferredGraphicsApi.DEFAULT;
    private final OptionInstance<PreferredGraphicsApi> preferredGraphicsBackend = new OptionInstance<>("options.graphicsApi", value -> {
        List<Component> tooltipLines = new ArrayList<>();
        if (value != this.preferredGraphicsBackendFromStartup) {
            tooltipLines.add(TOOLTIP_NEEDS_RESTART);
            tooltipLines.add(CommonComponents.EMPTY);
        }
        tooltipLines.add(GRAPHICS_API_TOOLTIP);
        return Tooltip.create(CommonComponents.joinLines(tooltipLines));
    }, caption, value2 -> {
        return value2.caption();
    }, new OptionInstance.Enum(List.of((Object[]) PreferredGraphicsApi.values()), PreferredGraphicsApi.CODEC), PreferredGraphicsApi.CODEC, PreferredGraphicsApi.DEFAULT, OptionInstance.NO_ACTION);
    private boolean preferDXGIFromStartup = false;
    private final OptionInstance<Boolean> preferDXGIPresent = OptionInstance.createBoolean("options.preferDXGIPresent.experimental", (OptionInstance.TooltipSupplier<Boolean>) value -> {
        List<Component> tooltipLines = new ArrayList<>();
        if (value.booleanValue() != this.preferDXGIFromStartup) {
            tooltipLines.add(TOOLTIP_NEEDS_RESTART);
            tooltipLines.add(CommonComponents.EMPTY);
        }
        tooltipLines.add(PREFER_DXGI_TOOLTIP);
        return Tooltip.create(CommonComponents.joinLines(tooltipLines));
    }, false);
    private final OptionInstance<GraphicsPreset> graphicsPreset = new OptionInstance<>("options.graphics.preset", OptionInstance.cachedConstantTooltip(Component.translatable("options.graphics.preset.tooltip")), caption, value -> {
        return genericValueLabel(caption, Component.translatable(value.getKey()));
    }, new OptionInstance.SliderableEnum(List.of((Object[]) GraphicsPreset.values()), GraphicsPreset.CODEC), GraphicsPreset.CODEC, GraphicsPreset.FANCY, this::applyGraphicsPreset);
    private final OptionInstance<InactivityFpsLimit> inactivityFpsLimit = new OptionInstance<>("options.inactivityFpsLimit", value -> {
        switch (value) {
            case MINIMIZED:
                return Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED);
            case AFK:
                return Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_AFK);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }, caption, value2 -> {
        return value2.caption();
    }, new OptionInstance.Enum(Arrays.asList(InactivityFpsLimit.values()), InactivityFpsLimit.CODEC), InactivityFpsLimit.AFK, OptionInstance.NO_ACTION);
    private final OptionInstance<CloudStatus> cloudStatus = new OptionInstance<>("options.renderClouds", OptionInstance.noTooltip(), caption, value -> {
        return value.caption();
    }, new OptionInstance.Enum(Arrays.asList(CloudStatus.values()), Codec.withAlternative(CloudStatus.CODEC, Codec.BOOL, b -> {
        return b.booleanValue() ? CloudStatus.FANCY : CloudStatus.OFF;
    })), CloudStatus.FANCY, cloudStatus -> {
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Integer> cloudRange = new OptionInstance<>("options.renderCloudsDistance", OptionInstance.noTooltip(), caption, value -> {
        return genericValueLabel(caption, Component.translatable("options.chunks", value));
    }, new OptionInstance.IntRange(2, 128, true), 128, num -> {
        operateOnLevelExtractor((v0) -> {
            v0.allChanged();
        });
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Integer> weatherRadius = new OptionInstance<>("options.weatherRadius", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_WEATHER_RADIUS), caption, value -> {
        return genericValueLabel(caption, Component.translatable("options.blocks", value));
    }, new OptionInstance.IntRange(3, 10, true), 10, num -> {
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Boolean> cutoutLeaves = OptionInstance.createBoolean("options.cutoutLeaves", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_CUTOUT_LEAVES), true, bool -> {
        operateOnLevelExtractor((v0) -> {
            v0.allChanged();
        });
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Boolean> vignette = OptionInstance.createBoolean("options.vignette", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_VIGNETTE), true);
    private final OptionInstance<Boolean> improvedFog = OptionInstance.createBoolean("options.improvedFog", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_IMPROVED_FOG), true, bool -> {
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Boolean> improvedTransparency = OptionInstance.createBoolean("options.improvedTransparency", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_IMPROVED_TRANSPARENCY), false, value -> {
        operateOnLevelExtractor((v0) -> {
            v0.allChanged();
        });
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Boolean> ambientOcclusion = OptionInstance.createBoolean("options.ao", true, (OptionInstance.ValueUpdateListener<? super Boolean>) bool -> {
        operateOnLevelExtractor((v0) -> {
            v0.allChanged();
        });
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Double> chunkSectionFadeInTime = new OptionInstance<>("options.chunkFade", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_CHUNK_FADE), caption, value -> {
        if (value.doubleValue() <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return Component.translatable("options.chunkFade.none");
        }
        return Component.translatable("options.chunkFade.seconds", String.format(Locale.ROOT, "%.2f", value));
    }, new OptionInstance.IntRange(0, 40).xmap(value2 -> {
        return Double.valueOf(value2 / 20.0d);
    }, value3 -> {
        return (int) (value3.doubleValue() * 20.0d);
    }, true), Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d), Double.valueOf(0.75d), OptionInstance.NO_ACTION);
    private final OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates = new OptionInstance<>("options.prioritizeChunkUpdates", value -> {
        switch (value) {
            case NONE:
                return Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NONE);
            case PLAYER_AFFECTED:
                return Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED);
            case NEARBY:
                return Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NEARBY);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }, caption, value2 -> {
        return value2.caption();
    }, new OptionInstance.Enum(Arrays.asList(PrioritizeChunkUpdates.values()), PrioritizeChunkUpdates.LEGACY_CODEC), PrioritizeChunkUpdates.NONE, prioritizeChunkUpdates -> {
        setGraphicsPresetToCustom();
    });
    public List<String> resourcePacks = new ArrayList();
    public List<String> incompatibleResourcePacks = new ArrayList();
    private final OptionInstance<ChatVisiblity> chatVisibility = new OptionInstance<>("options.chat.visibility", OptionInstance.noTooltip(), caption, value -> {
        return value.caption();
    }, new OptionInstance.Enum(Arrays.asList(ChatVisiblity.values()), ChatVisiblity.LEGACY_CODEC), ChatVisiblity.FULL, chatVisiblity -> {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.refreshChatAbilities();
        }
    });
    private final OptionInstance<Double> chatOpacity = new OptionInstance<>("options.chat.opacity", OptionInstance.noTooltip(), caption, value -> {
        return percentValueLabel(caption, (value.doubleValue() * 0.9d) + 0.1d);
    }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), d -> {
        Minecraft.getInstance().gui.hud.getChat().rescaleChat();
    });
    private final OptionInstance<Double> chatLineSpacing = new OptionInstance<>("options.chat.line_spacing", OptionInstance.noTooltip(), (v0, v1) -> {
        return percentValueLabel(v0, v1);
    }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), OptionInstance.NO_ACTION);
    private final OptionInstance<Integer> menuBackgroundBlurriness = new OptionInstance<>("options.accessibility.menu_background_blurriness", OptionInstance.cachedConstantTooltip(MENU_BACKGROUND_BLURRINESS_TOOLTIP), (v0, v1) -> {
        return genericValueOrOffLabel(v0, v1);
    }, new OptionInstance.IntRange(0, 10), 5, num -> {
        setGraphicsPresetToCustom();
    });
    private final OptionInstance<Double> textBackgroundOpacity = new OptionInstance<>("options.accessibility.text_background_opacity", OptionInstance.noTooltip(), (v0, v1) -> {
        return percentValueLabel(v0, v1);
    }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(0.5d), d -> {
        Minecraft.getInstance().gui.hud.getChat().rescaleChat();
    });
    private final OptionInstance<Double> panoramaSpeed = new OptionInstance<>("options.accessibility.panorama_speed", OptionInstance.noTooltip(), (v0, v1) -> {
        return percentValueLabel(v0, v1);
    }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), OptionInstance.NO_ACTION);
    private final OptionInstance<Boolean> highContrast = OptionInstance.createBoolean("options.accessibility.high_contrast", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_CONTRAST_MODE), false, value -> {
        PackRepository packRepo = Minecraft.getInstance().getResourcePackRepository();
        boolean isSelected = packRepo.getSelectedIds().contains(ClientPackSource.HIGH_CONTRAST_PACK);
        if (!isSelected && value.booleanValue()) {
            if (packRepo.addPack(ClientPackSource.HIGH_CONTRAST_PACK)) {
                updateResourcePacks(packRepo);
            }
        } else if (isSelected && !value.booleanValue() && packRepo.removePack(ClientPackSource.HIGH_CONTRAST_PACK)) {
            updateResourcePacks(packRepo);
        }
    });
    private final OptionInstance<Boolean> highContrastBlockOutline = OptionInstance.createBoolean("options.accessibility.high_contrast_block_outline", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP), false);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/Options$FieldAccess.class */
    public interface FieldAccess extends OptionAccess {
        int process(String name, int value);

        boolean process(String name, boolean value);

        String process(String name, String value);

        float process(String name, float value);

        <T> T process(String name, T value, Function<String, T> reader, Function<T, String> writer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/Options$OptionAccess.class */
    public interface OptionAccess {
        <T> void process(String name, OptionInstance<T> option);
    }

    public static boolean isSoundDeviceDefault(final String deviceName) {
        return deviceName.equals("");
    }

    private static void operateOnLevelExtractor(final Consumer<LevelExtractor> consumer) {
        LevelExtractor levelExtractor = Minecraft.getInstance().levelExtractor;
        if (levelExtractor != null) {
            consumer.accept(levelExtractor);
        }
    }

    public OptionInstance<Boolean> darkMojangStudiosBackground() {
        return this.darkMojangStudiosBackground;
    }

    public OptionInstance<Boolean> hideLightningFlash() {
        return this.hideLightningFlash;
    }

    public OptionInstance<Boolean> hideSplashTexts() {
        return this.hideSplashTexts;
    }

    public OptionInstance<Double> sensitivity() {
        return this.sensitivity;
    }

    public OptionInstance<Integer> renderDistance() {
        return this.renderDistance;
    }

    public OptionInstance<Integer> simulationDistance() {
        return this.simulationDistance;
    }

    public OptionInstance<Double> entityDistanceScaling() {
        return this.entityDistanceScaling;
    }

    public OptionInstance<Integer> framerateLimit() {
        return this.framerateLimit;
    }

    public OptionInstance<PreferredGraphicsApi> preferredGraphicsBackend() {
        return this.preferredGraphicsBackend;
    }

    public OptionInstance<Boolean> preferDXGIPresent() {
        return this.preferDXGIPresent;
    }

    public boolean isRestartRequiredToApplyVideoSettings() {
        return (this.preferredGraphicsBackend.get() == this.preferredGraphicsBackendFromStartup && this.preferDXGIPresent.get().booleanValue() == this.preferDXGIFromStartup) ? false : true;
    }

    public void applyGraphicsPreset(final GraphicsPreset value) {
        this.isApplyingGraphicsPreset = true;
        value.apply(this.minecraft);
        this.isApplyingGraphicsPreset = false;
    }

    public OptionInstance<GraphicsPreset> graphicsPreset() {
        return this.graphicsPreset;
    }

    public OptionInstance<InactivityFpsLimit> inactivityFpsLimit() {
        return this.inactivityFpsLimit;
    }

    public OptionInstance<CloudStatus> cloudStatus() {
        return this.cloudStatus;
    }

    public OptionInstance<Integer> cloudRange() {
        return this.cloudRange;
    }

    public OptionInstance<Integer> weatherRadius() {
        return this.weatherRadius;
    }

    public OptionInstance<Boolean> cutoutLeaves() {
        return this.cutoutLeaves;
    }

    public OptionInstance<Boolean> vignette() {
        return this.vignette;
    }

    public OptionInstance<Boolean> improvedFog() {
        return this.improvedFog;
    }

    public OptionInstance<Boolean> improvedTransparency() {
        return this.improvedTransparency;
    }

    public OptionInstance<Boolean> ambientOcclusion() {
        return this.ambientOcclusion;
    }

    public OptionInstance<Double> chunkSectionFadeInTime() {
        return this.chunkSectionFadeInTime;
    }

    public OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates() {
        return this.prioritizeChunkUpdates;
    }

    public void updateResourcePacks(final PackRepository packRepository) {
        ImmutableList copyOf = ImmutableList.copyOf(this.resourcePacks);
        this.resourcePacks.clear();
        this.incompatibleResourcePacks.clear();
        for (Pack entry : packRepository.getSelectedPacks()) {
            if (!entry.isFixedPosition()) {
                this.resourcePacks.add(entry.getId());
                if (!entry.getCompatibility().isCompatible()) {
                    this.incompatibleResourcePacks.add(entry.getId());
                }
            }
        }
        save();
        if (!ImmutableList.copyOf(this.resourcePacks).equals(copyOf)) {
            this.minecraft.reloadResourcePacks();
        }
    }

    public OptionInstance<ChatVisiblity> chatVisibility() {
        return this.chatVisibility;
    }

    public OptionInstance<Double> chatOpacity() {
        return this.chatOpacity;
    }

    public OptionInstance<Double> chatLineSpacing() {
        return this.chatLineSpacing;
    }

    public OptionInstance<Integer> menuBackgroundBlurriness() {
        return this.menuBackgroundBlurriness;
    }

    public int getMenuBackgroundBlurriness() {
        return menuBackgroundBlurriness().get().intValue();
    }

    public OptionInstance<Double> textBackgroundOpacity() {
        return this.textBackgroundOpacity;
    }

    public OptionInstance<Double> panoramaSpeed() {
        return this.panoramaSpeed;
    }

    public OptionInstance<Boolean> highContrast() {
        return this.highContrast;
    }

    public OptionInstance<Boolean> highContrastBlockOutline() {
        return this.highContrastBlockOutline;
    }

    public OptionInstance<Boolean> narratorHotkey() {
        return this.narratorHotkey;
    }

    public OptionInstance<HumanoidArm> mainHand() {
        return this.mainHand;
    }

    public OptionInstance<Double> chatScale() {
        return this.chatScale;
    }

    public OptionInstance<Double> chatWidth() {
        return this.chatWidth;
    }

    public OptionInstance<Double> chatHeightUnfocused() {
        return this.chatHeightUnfocused;
    }

    public OptionInstance<Double> chatHeightFocused() {
        return this.chatHeightFocused;
    }

    public OptionInstance<Double> chatDelay() {
        return this.chatDelay;
    }

    public OptionInstance<Double> notificationDisplayTime() {
        return this.notificationDisplayTime;
    }

    public OptionInstance<Integer> mipmapLevels() {
        return this.mipmapLevels;
    }

    public OptionInstance<Integer> maxAnisotropyBit() {
        return this.maxAnisotropyBit;
    }

    public int maxAnisotropyValue() {
        return Math.min(1 << this.maxAnisotropyBit.get().intValue(), RenderSystem.getDevice().getDeviceInfo().limits().maxAnisotropy());
    }

    public OptionInstance<TextureFilteringMethod> textureFiltering() {
        return this.textureFiltering;
    }

    public OptionInstance<AttackIndicatorStatus> attackIndicator() {
        return this.attackIndicator;
    }

    public OptionInstance<Integer> biomeBlendRadius() {
        return this.biomeBlendRadius;
    }

    private static double logMouse(final int value) {
        return Math.pow(10.0d, value / 100.0d);
    }

    private static int unlogMouse(final double value) {
        return Mth.floor(Math.log10(value) * 100.0d);
    }

    public OptionInstance<Double> mouseWheelSensitivity() {
        return this.mouseWheelSensitivity;
    }

    public OptionInstance<Boolean> allowCursorChanges() {
        return this.allowCursorChanges;
    }

    public OptionInstance<Boolean> quitShortcuts() {
        return this.quitShortcuts;
    }

    public OptionInstance<Boolean> ctrlClickEmulatesRightClick() {
        return this.ctrlClickEmulatesRightClick;
    }

    public OptionInstance<Boolean> autoJump() {
        return this.autoJump;
    }

    public OptionInstance<Boolean> rotateWithMinecart() {
        return this.rotateWithMinecart;
    }

    public OptionInstance<Boolean> operatorItemsTab() {
        return this.operatorItemsTab;
    }

    public OptionInstance<Boolean> autoSuggestions() {
        return this.autoSuggestions;
    }

    public OptionInstance<Boolean> chatColors() {
        return this.chatColors;
    }

    public OptionInstance<Boolean> chatLinks() {
        return this.chatLinks;
    }

    public OptionInstance<Boolean> chatLinksPrompt() {
        return this.chatLinksPrompt;
    }

    public OptionInstance<Boolean> enableVsync() {
        return this.enableVsync;
    }

    public OptionInstance<Boolean> entityShadows() {
        return this.entityShadows;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updateFontOptions() {
        Minecraft instance = Minecraft.getInstance();
        if (instance.getWindow() != null) {
            instance.updateFontOptions();
            instance.resizeGui();
        }
    }

    public OptionInstance<Boolean> forceUnicodeFont() {
        return this.forceUnicodeFont;
    }

    private static boolean japaneseGlyphVariantsDefault() {
        return Locale.getDefault().getLanguage().equalsIgnoreCase("ja");
    }

    public OptionInstance<Boolean> japaneseGlyphVariants() {
        return this.japaneseGlyphVariants;
    }

    public OptionInstance<Boolean> invertMouseX() {
        return this.invertXMouse;
    }

    public OptionInstance<Boolean> invertMouseY() {
        return this.invertYMouse;
    }

    public OptionInstance<Boolean> discreteMouseScroll() {
        return this.discreteMouseScroll;
    }

    public OptionInstance<Boolean> realmsNotifications() {
        return this.realmsNotifications;
    }

    public OptionInstance<Boolean> allowServerListing() {
        return this.allowServerListing;
    }

    public OptionInstance<Boolean> reducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public OptionInstance<Boolean> inGameNotification() {
        return this.inGameNotification;
    }

    public OptionInstance<PresenceSharing> sharePresence() {
        return this.sharePresence;
    }

    public final float getFinalSoundSourceVolume(final SoundSource source) {
        if (source == SoundSource.MASTER) {
            return getSoundSourceVolume(source);
        }
        return getSoundSourceVolume(source) * getSoundSourceVolume(SoundSource.MASTER);
    }

    public final float getSoundSourceVolume(final SoundSource source) {
        return getSoundSourceOptionInstance(source).get().floatValue();
    }

    public final OptionInstance<Double> getSoundSourceOptionInstance(final SoundSource source) {
        return (OptionInstance) Objects.requireNonNull(this.soundSourceVolumes.get(source));
    }

    private OptionInstance<Double> createSoundSliderOptionInstance(final String captionId, final SoundSource category) {
        return new OptionInstance<>(captionId, OptionInstance.noTooltip(), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), value -> {
            Minecraft minecraft = Minecraft.getInstance();
            SoundManager soundManager = minecraft.getSoundManager();
            if ((category == SoundSource.MASTER || category == SoundSource.MUSIC) && getFinalSoundSourceVolume(SoundSource.MUSIC) > 0.0f) {
                minecraft.getMusicManager().showNowPlayingToastIfNeeded();
            }
            soundManager.refreshCategoryVolume(category);
            if (minecraft.level == null) {
                SoundPreviewHandler.preview(soundManager, category, value.floatValue());
            }
        });
    }

    public OptionInstance<Boolean> showSubtitles() {
        return this.showSubtitles;
    }

    public OptionInstance<Boolean> directionalAudio() {
        return this.directionalAudio;
    }

    public OptionInstance<Boolean> backgroundForChatOnly() {
        return this.backgroundForChatOnly;
    }

    public OptionInstance<Boolean> fullscreen() {
        return this.fullscreen;
    }

    public OptionInstance<Boolean> exclusiveFullscreen() {
        return this.exclusiveFullscreen;
    }

    public OptionInstance<Boolean> macFullscreenMenuVisibility() {
        return this.macFullscreenMenuVisibility;
    }

    public OptionInstance<Boolean> bobView() {
        return this.bobView;
    }

    public OptionInstance<Boolean> toggleCrouch() {
        return this.toggleCrouch;
    }

    public OptionInstance<Boolean> toggleSprint() {
        return this.toggleSprint;
    }

    public OptionInstance<Boolean> toggleAttack() {
        return this.toggleAttack;
    }

    public OptionInstance<Boolean> toggleUse() {
        return this.toggleUse;
    }

    public OptionInstance<Integer> sprintWindow() {
        return this.sprintWindow;
    }

    public OptionInstance<Boolean> hideMatchedNames() {
        return this.hideMatchedNames;
    }

    public OptionInstance<Boolean> showAutosaveIndicator() {
        return this.showAutosaveIndicator;
    }

    public OptionInstance<Boolean> onlyShowSecureChat() {
        return this.onlyShowSecureChat;
    }

    public OptionInstance<Boolean> saveChatDrafts() {
        return this.saveChatDrafts;
    }

    private void setGraphicsPresetToCustom() {
        if (this.isApplyingGraphicsPreset) {
            return;
        }
        this.graphicsPreset.set(GraphicsPreset.CUSTOM);
        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof OptionsSubScreen) {
            OptionsSubScreen optionsSubScreen = (OptionsSubScreen) screen;
            optionsSubScreen.resetOption(this.graphicsPreset);
        }
    }

    public OptionInstance<Integer> fov() {
        return this.fov;
    }

    public OptionInstance<Boolean> telemetryOptInExtra() {
        return this.telemetryOptInExtra;
    }

    public OptionInstance<Double> screenEffectScale() {
        return this.screenEffectScale;
    }

    public OptionInstance<Double> fovEffectScale() {
        return this.fovEffectScale;
    }

    public OptionInstance<Double> darknessEffectScale() {
        return this.darknessEffectScale;
    }

    public OptionInstance<Double> glintSpeed() {
        return this.glintSpeed;
    }

    public OptionInstance<Double> glintStrength() {
        return this.glintStrength;
    }

    public OptionInstance<Double> damageTiltStrength() {
        return this.damageTiltStrength;
    }

    public OptionInstance<Double> gamma() {
        return this.gamma;
    }

    public OptionInstance<Integer> guiScale() {
        return this.guiScale;
    }

    public OptionInstance<Integer> debugGuiScale() {
        return this.debugGuiScale;
    }

    public OptionInstance<ParticleStatus> particles() {
        return this.particles;
    }

    public OptionInstance<NarratorStatus> narrator() {
        return this.narrator;
    }

    public OptionInstance<String> soundDevice() {
        return this.soundDevice;
    }

    public void onboardingAccessibilityFinished() {
        this.onboardAccessibility = false;
        save();
    }

    public OptionInstance<MusicManager.MusicFrequency> musicFrequency() {
        return this.musicFrequency;
    }

    public OptionInstance<MusicToastDisplayState> musicToast() {
        return this.musicToast;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public Options(final Minecraft minecraft, final File workingDirectory) {
        MutableComponent translatable;
        if (InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY) {
            translatable = Component.translatable("options.accessibility.narrator_hotkey.mac.tooltip");
        } else {
            translatable = Component.translatable("options.accessibility.narrator_hotkey.tooltip");
        }
        this.narratorHotkey = OptionInstance.createBoolean("options.accessibility.narrator_hotkey", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(translatable), true);
        this.pauseOnLostFocus = true;
        this.modelParts = EnumSet.allOf(PlayerModelPart.class);
        this.mainHand = new OptionInstance<>("options.mainHand", OptionInstance.noTooltip(), caption, value -> {
            return value.caption();
        }, new OptionInstance.Enum(Arrays.asList(HumanoidArm.values()), HumanoidArm.CODEC), HumanoidArm.RIGHT, OptionInstance.NO_ACTION);
        this.chatScale = new OptionInstance<>("options.chat.scale", OptionInstance.noTooltip(), caption2, value2 -> {
            if (value2.doubleValue() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return CommonComponents.optionStatus(caption2, false);
            }
            return percentValueLabel(caption2, value2.doubleValue());
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), d -> {
            Minecraft.getInstance().gui.hud.getChat().rescaleChat();
        });
        this.chatWidth = new OptionInstance<>("options.chat.width", OptionInstance.noTooltip(), caption3, value3 -> {
            return pixelValueLabel(caption3, ChatComponent.getWidth(value3.doubleValue()));
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), d2 -> {
            Minecraft.getInstance().gui.hud.getChat().rescaleChat();
        });
        this.chatHeightUnfocused = new OptionInstance<>("options.chat.height.unfocused", OptionInstance.noTooltip(), caption4, value4 -> {
            return pixelValueLabel(caption4, ChatComponent.getHeight(value4.doubleValue()));
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(ChatComponent.defaultUnfocusedPct()), d3 -> {
            Minecraft.getInstance().gui.hud.getChat().rescaleChat();
        });
        this.chatHeightFocused = new OptionInstance<>("options.chat.height.focused", OptionInstance.noTooltip(), caption5, value5 -> {
            return pixelValueLabel(caption5, ChatComponent.getHeight(value5.doubleValue()));
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), d4 -> {
            Minecraft.getInstance().gui.hud.getChat().rescaleChat();
        });
        this.chatDelay = new OptionInstance<>("options.chat.delay_instant", OptionInstance.noTooltip(), caption6, value6 -> {
            if (value6.doubleValue() <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                return Component.translatable("options.chat.delay_none");
            }
            return Component.translatable("options.chat.delay", String.format(Locale.ROOT, "%.1f", value6));
        }, new OptionInstance.IntRange(0, 60).xmap(value7 -> {
            return Double.valueOf(value7 / 10.0d);
        }, value8 -> {
            return (int) (value8.doubleValue() * 10.0d);
        }, true), Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d), Double.valueOf((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), value9 -> {
            Minecraft.getInstance().gui.chatListener().setMessageDelay(value9.doubleValue());
        });
        this.notificationDisplayTime = new OptionInstance<>("options.notifications.display_time", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME), caption7, value10 -> {
            return genericValueLabel(caption7, Component.translatable("options.multiplier", value10));
        }, new OptionInstance.IntRange(5, 100).xmap(value11 -> {
            return Double.valueOf(value11 / 10.0d);
        }, value12 -> {
            return (int) (value12.doubleValue() * 10.0d);
        }, true), Codec.doubleRange(0.5d, 10.0d), Double.valueOf(1.0d), OptionInstance.NO_ACTION);
        this.mipmapLevels = new OptionInstance<>("options.mipmapLevels", OptionInstance.noTooltip(), caption8, value13 -> {
            if (value13.intValue() == 0) {
                return CommonComponents.optionStatus(caption8, false);
            }
            return genericValueLabel(caption8, value13.intValue());
        }, new OptionInstance.IntRange(0, 4), 4, num -> {
            setGraphicsPresetToCustom();
        });
        this.maxAnisotropyBit = new OptionInstance<>("options.maxAnisotropy", OptionInstance.cachedConstantTooltip(GRAPHICS_TOOLTIP_ANISOTROPIC_FILTERING), caption9, value14 -> {
            if (value14.intValue() == 0) {
                return CommonComponents.optionStatus(caption9, false);
            }
            return genericValueLabel(caption9, Component.translatable("options.multiplier", Integer.toString(1 << value14.intValue())));
        }, new OptionInstance.IntRange(1, 3), 2, num2 -> {
            setGraphicsPresetToCustom();
            operateOnLevelExtractor((v0) -> {
                v0.resetSampler();
            });
        });
        this.textureFiltering = new OptionInstance<>("options.textureFiltering", value15 -> {
            switch (value15) {
                case NONE:
                    return Tooltip.create(FILTERING_NONE_TOOLTIP);
                case RGSS:
                    return Tooltip.create(FILTERING_RGSS_TOOLTIP);
                case ANISOTROPIC:
                    return Tooltip.create(FILTERING_ANISOTROPIC_TOOLTIP);
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }, caption10, value16 -> {
            return value16.caption();
        }, new OptionInstance.Enum(Arrays.asList(TextureFilteringMethod.values()), TextureFilteringMethod.LEGACY_CODEC), TextureFilteringMethod.NONE, textureFilteringMethod -> {
            setGraphicsPresetToCustom();
            operateOnLevelExtractor((v0) -> {
                v0.resetSampler();
            });
        });
        this.useNativeTransport = true;
        this.attackIndicator = new OptionInstance<>("options.attackIndicator", OptionInstance.noTooltip(), caption11, value17 -> {
            return value17.caption();
        }, new OptionInstance.Enum(Arrays.asList(AttackIndicatorStatus.values()), AttackIndicatorStatus.LEGACY_CODEC), AttackIndicatorStatus.CROSSHAIR, OptionInstance.NO_ACTION);
        this.tutorialStep = TutorialSteps.MOVEMENT;
        this.joinedFirstServer = false;
        this.biomeBlendRadius = new OptionInstance<>("options.biomeBlendRadius", OptionInstance.noTooltip(), caption12, value18 -> {
            int dist = (value18.intValue() * 2) + 1;
            return genericValueLabel(caption12, Component.translatable("options.biomeBlendRadius." + dist));
        }, new OptionInstance.IntRange(0, 7, false), 2, num3 -> {
            operateOnLevelExtractor((v0) -> {
                v0.allChanged();
            });
            setGraphicsPresetToCustom();
        });
        this.mouseWheelSensitivity = new OptionInstance<>("options.mouseWheelSensitivity", OptionInstance.noTooltip(), caption13, value19 -> {
            return genericValueLabel(caption13, Component.literal(String.format(Locale.ROOT, "%.2f", value19)));
        }, new OptionInstance.IntRange(-200, 100).xmap(Options::logMouse, (v0) -> {
            return unlogMouse(v0);
        }, false), Codec.doubleRange(logMouse(-200), logMouse(100)), Double.valueOf(logMouse(0)), OptionInstance.NO_ACTION);
        this.allowCursorChanges = OptionInstance.createBoolean("options.allowCursorChanges", OptionInstance.cachedConstantTooltip(ALLOW_CURSOR_CHANGES_TOOLTIP), true, value20 -> {
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.setAllowCursorChanges(value20.booleanValue());
            }
        });
        this.quitShortcuts = OptionInstance.createBoolean("options.quitShortcuts", OptionInstance.cachedConstantTooltip(QUIT_SHORTCUTS_TOOLTIP), true, value21 -> {
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.setQuitShortcuts(value21.booleanValue());
            }
        });
        this.ctrlClickEmulatesRightClick = OptionInstance.createBoolean("options.ctrlClickEmulatesRightClick", OptionInstance.cachedConstantTooltip(CTRL_CLICK_EMULATES_RIGHT_CLICK_TOOLTIP), false, (v0) -> {
            MacosUtil.setCtrlClickEmulatesRightClick(v0);
        });
        this.glDebugVerbosity = 1;
        this.autoJump = OptionInstance.createBoolean("options.autoJump", false);
        this.rotateWithMinecart = OptionInstance.createBoolean("options.rotateWithMinecart", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART), false);
        this.operatorItemsTab = OptionInstance.createBoolean("options.operatorItemsTab", false);
        this.autoSuggestions = OptionInstance.createBoolean("options.autoSuggestCommands", true);
        this.chatColors = OptionInstance.createBoolean("options.chat.color", true);
        this.chatLinks = OptionInstance.createBoolean("options.chat.links", true);
        this.chatLinksPrompt = OptionInstance.createBoolean("options.chat.links.prompt", true);
        this.enableVsync = OptionInstance.createBoolean("options.vsync", true, (OptionInstance.ValueUpdateListener<? super Boolean>) bool -> {
            Minecraft.getInstance().invalidateSurfaceConfiguration();
        });
        this.entityShadows = OptionInstance.createBoolean("options.entityShadows", OptionInstance.noTooltip(), true, bool2 -> {
            setGraphicsPresetToCustom();
        });
        this.forceUnicodeFont = OptionInstance.createBoolean("options.forceUnicodeFont", false, (OptionInstance.ValueUpdateListener<? super Boolean>) bool3 -> {
            updateFontOptions();
        });
        this.japaneseGlyphVariants = OptionInstance.createBoolean("options.japaneseGlyphVariants", OptionInstance.cachedConstantTooltip(Component.translatable("options.japaneseGlyphVariants.tooltip")), japaneseGlyphVariantsDefault(), bool4 -> {
            updateFontOptions();
        });
        this.invertXMouse = OptionInstance.createBoolean("options.invertMouseX", false);
        this.invertYMouse = OptionInstance.createBoolean("options.invertMouseY", false);
        this.discreteMouseScroll = OptionInstance.createBoolean("options.discrete_mouse_scroll", false);
        this.realmsNotifications = OptionInstance.createBoolean("options.realmsNotifications.button", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(REALMS_NOTIFICATIONS_TOOLTIP), true);
        this.allowServerListing = OptionInstance.createBoolean("options.allowServerListing", OptionInstance.cachedConstantTooltip(ALLOW_SERVER_LISTING_TOOLTIP), true, OptionInstance.NO_ACTION);
        this.reducedDebugInfo = OptionInstance.createBoolean("options.reducedDebugInfo", OptionInstance.noTooltip(), false, bool5 -> {
            Minecraft.getInstance().debugEntries.rebuildCurrentList();
        });
        this.inGameNotification = OptionInstance.createBoolean("options.inGameNotification", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(IN_GAME_NOTIFICATION_TOOLTIP), false);
        this.sharePresence = new OptionInstance<>(PresenceSharing.TRANSLATION_KEY_BASE, value22 -> {
            return Tooltip.create(value22.getTooltip());
        }, component, value23 -> {
            return value23.getTranslation();
        }, new OptionInstance.Enum(List.of((Object[]) PresenceSharing.values()), PresenceSharing.CODEC, valueSet -> {
            return OptionInstance.ButtonFactory.iconCycleButton(valueSet, (v0) -> {
                return v0.getSprites();
            });
        }), PresenceSharing.CODEC, PresenceSharing.ALL, presenceSharing -> {
        });
        this.soundSourceVolumes = Util.makeEnumMap(SoundSource.class, source -> {
            return createSoundSliderOptionInstance("soundCategory." + source.getName(), source);
        });
        this.showSubtitles = OptionInstance.createBoolean("options.showSubtitles", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(CLOSED_CAPTIONS_TOOLTIP), false);
        this.directionalAudio = OptionInstance.createBoolean("options.directionalAudio", value24 -> {
            return value24.booleanValue() ? Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_ON) : Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_OFF);
        }, false, bool6 -> {
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.reload();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        });
        this.backgroundForChatOnly = new OptionInstance<>("options.accessibility.text_background", OptionInstance.noTooltip(), caption14, value25 -> {
            return value25.booleanValue() ? Component.translatable("options.accessibility.text_background.chat") : Component.translatable("options.accessibility.text_background.everywhere");
        }, OptionInstance.BOOLEAN_VALUES, true, OptionInstance.NO_ACTION);
        this.fullscreen = OptionInstance.createBoolean("options.fullscreen", false, (OptionInstance.ValueUpdateListener<? super Boolean>) value26 -> {
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.setFullscreen(value26.booleanValue());
            }
        });
        this.exclusiveFullscreen = OptionInstance.createBoolean("options.exclusiveFullscreen", value27 -> {
            return Tooltip.create(value27.booleanValue() ? TOOLTIP_EXCLUSIVE_FULLSCREEN_ON : TOOLTIP_EXCLUSIVE_FULLSCREEN_OFF);
        }, false, value28 -> {
            Minecraft.getInstance().getWindow().setExclusiveFullscreen(value28.booleanValue());
        });
        this.macFullscreenMenuVisibility = OptionInstance.createBoolean("options.macFullscreenMenuVisibility", OptionInstance.cachedConstantTooltip(MAC_FULLSCREEN_MENU_VISIBILITY_TOOLTIP), false, (v0) -> {
            MacosUtil.setFullscreenMenuVisibility(v0);
        });
        this.bobView = OptionInstance.createBoolean("options.viewBobbing", true);
        this.toggleCrouch = new OptionInstance<>("key.sneak", OptionInstance.noTooltip(), caption15, value29 -> {
            return value29.booleanValue() ? KEY_TOGGLE : KEY_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, OptionInstance.NO_ACTION);
        this.toggleSprint = new OptionInstance<>("key.sprint", OptionInstance.noTooltip(), caption16, value30 -> {
            return value30.booleanValue() ? KEY_TOGGLE : KEY_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, OptionInstance.NO_ACTION);
        this.toggleAttack = new OptionInstance<>("key.attack", OptionInstance.noTooltip(), caption17, value31 -> {
            return value31.booleanValue() ? KEY_TOGGLE : KEY_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, OptionInstance.NO_ACTION);
        this.toggleUse = new OptionInstance<>("key.use", OptionInstance.noTooltip(), caption18, value32 -> {
            return value32.booleanValue() ? KEY_TOGGLE : KEY_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, OptionInstance.NO_ACTION);
        this.sprintWindow = new OptionInstance<>("options.sprintWindow", OptionInstance.cachedConstantTooltip(SPRINT_WINDOW_TOOLTIP), caption19, value33 -> {
            if (value33.intValue() == 0) {
                return genericValueLabel(caption19, Component.translatable("options.off"));
            }
            return genericValueLabel(caption19, Component.translatable("options.value", value33));
        }, new OptionInstance.IntRange(0, 10), 7, OptionInstance.NO_ACTION);
        this.hideMatchedNames = OptionInstance.createBoolean("options.hideMatchedNames", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_HIDE_MATCHED_NAMES), true);
        this.showAutosaveIndicator = OptionInstance.createBoolean("options.autosaveIndicator", true);
        this.onlyShowSecureChat = OptionInstance.createBoolean("options.onlyShowSecureChat", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_ONLY_SHOW_SECURE), false);
        this.saveChatDrafts = OptionInstance.createBoolean("options.chat.drafts", (OptionInstance.TooltipSupplier<Boolean>) OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_SAVE_DRAFTS), false);
        this.keyUp = new KeyMapping("key.forward", 26, KeyMapping.Category.MOVEMENT);
        this.keyLeft = new KeyMapping("key.left", 4, KeyMapping.Category.MOVEMENT);
        this.keyDown = new KeyMapping("key.back", 22, KeyMapping.Category.MOVEMENT);
        this.keyRight = new KeyMapping("key.right", 7, KeyMapping.Category.MOVEMENT);
        this.keyJump = new KeyMapping("key.jump", 44, KeyMapping.Category.MOVEMENT);
        KeyMapping.Category category = KeyMapping.Category.MOVEMENT;
        OptionInstance<Boolean> optionInstance = this.toggleCrouch;
        Objects.requireNonNull(optionInstance);
        this.keyShift = new ToggleKeyMapping("key.sneak", InputConstants.KEY_LSHIFT, category, this::get, true);
        KeyMapping.Category category2 = KeyMapping.Category.MOVEMENT;
        OptionInstance<Boolean> optionInstance2 = this.toggleSprint;
        Objects.requireNonNull(optionInstance2);
        this.keySprint = new ToggleKeyMapping("key.sprint", InputConstants.KEY_LCONTROL, category2, this::get, true);
        this.keyInventory = new KeyMapping("key.inventory", 8, KeyMapping.Category.INVENTORY);
        this.keySwapOffhand = new KeyMapping("key.swapOffhand", 9, KeyMapping.Category.INVENTORY);
        this.keyDrop = new KeyMapping("key.drop", 20, KeyMapping.Category.INVENTORY);
        this.keyRepeatRecipeOrTrade = new KeyMapping("key.repeatRecipeOrTrade", 21, KeyMapping.Category.INVENTORY);
        InputConstants.Type type = InputConstants.Type.MOUSE;
        KeyMapping.Category category3 = KeyMapping.Category.GAMEPLAY;
        OptionInstance<Boolean> optionInstance3 = this.toggleUse;
        Objects.requireNonNull(optionInstance3);
        this.keyUse = new ToggleKeyMapping("key.use", type, 3, category3, this::get, false);
        InputConstants.Type type2 = InputConstants.Type.MOUSE;
        KeyMapping.Category category4 = KeyMapping.Category.GAMEPLAY;
        OptionInstance<Boolean> optionInstance4 = this.toggleAttack;
        Objects.requireNonNull(optionInstance4);
        this.keyAttack = new ToggleKeyMapping("key.attack", type2, 1, category4, this::get, true);
        this.keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, KeyMapping.Category.GAMEPLAY);
        this.keyChat = new KeyMapping("key.chat", 23, KeyMapping.Category.MULTIPLAYER);
        this.keyPlayerList = new KeyMapping("key.playerlist", 43, KeyMapping.Category.MULTIPLAYER);
        this.keyCommand = new KeyMapping("key.command", 56, KeyMapping.Category.MULTIPLAYER);
        this.keyFriends = new KeyMapping("key.friends", 18, KeyMapping.Category.MULTIPLAYER);
        this.keyOtherPlayers = new KeyMapping("key.otherPlayers", 19, KeyMapping.Category.MULTIPLAYER);
        this.keyScreenshot = new KeyMapping("key.screenshot", 59, KeyMapping.Category.MISC);
        this.keyTogglePerspective = new KeyMapping("key.togglePerspective", 62, KeyMapping.Category.MISC);
        this.keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
        this.keyFullscreen = new KeyMapping("key.fullscreen", 68, KeyMapping.Category.MISC);
        this.keyAdvancements = new KeyMapping("key.advancements", 15, KeyMapping.Category.MISC);
        this.keyQuickActions = new KeyMapping("key.quickActions", 10, KeyMapping.Category.MISC);
        this.keyToggleGui = new KeyMapping("key.toggleGui", 58, KeyMapping.Category.MISC);
        this.keyToggleSpectatorShaderEffects = new KeyMapping("key.toggleSpectatorShaderEffects", 61, KeyMapping.Category.MISC);
        this.keyHotbarSlots = new KeyMapping[]{new KeyMapping("key.hotbar.1", 30, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.2", 31, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.3", 32, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.4", 33, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.5", 34, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.6", 35, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.7", 36, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.8", 37, KeyMapping.Category.INVENTORY), new KeyMapping("key.hotbar.9", 38, KeyMapping.Category.INVENTORY)};
        this.keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", 6, KeyMapping.Category.CREATIVE);
        this.keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", 27, KeyMapping.Category.CREATIVE);
        this.keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.SPECTATOR);
        this.keySpectatorHotbar = new KeyMapping("key.spectatorHotbar", InputConstants.Type.MOUSE, 2, KeyMapping.Category.SPECTATOR);
        this.keyDebugOverlay = new KeyMapping("key.debug.overlay", InputConstants.Type.KEYBOARD, 60, KeyMapping.Category.DEBUG, -2);
        this.keyDebugModifier = new KeyMapping("key.debug.modifier", InputConstants.Type.KEYBOARD, 60, KeyMapping.Category.DEBUG, -1);
        this.keyDebugCrash = new KeyMapping("key.debug.crash", InputConstants.Type.KEYBOARD, 6, KeyMapping.Category.DEBUG);
        this.keyDebugReloadChunk = new KeyMapping("key.debug.reloadChunk", InputConstants.Type.KEYBOARD, 4, KeyMapping.Category.DEBUG);
        this.keyDebugShowHitboxes = new KeyMapping("key.debug.showHitboxes", InputConstants.Type.KEYBOARD, 5, KeyMapping.Category.DEBUG);
        this.keyDebugClearChat = new KeyMapping("key.debug.clearChat", InputConstants.Type.KEYBOARD, 7, KeyMapping.Category.DEBUG);
        this.keyDebugShowChunkBorders = new KeyMapping("key.debug.showChunkBorders", InputConstants.Type.KEYBOARD, 10, KeyMapping.Category.DEBUG);
        this.keyDebugShowAdvancedTooltips = new KeyMapping("key.debug.showAdvancedTooltips", InputConstants.Type.KEYBOARD, 11, KeyMapping.Category.DEBUG);
        this.keyDebugCopyRecreateCommand = new KeyMapping("key.debug.copyRecreateCommand", InputConstants.Type.KEYBOARD, 12, KeyMapping.Category.DEBUG);
        this.keyDebugSpectate = new KeyMapping("key.debug.spectate", InputConstants.Type.KEYBOARD, 17, KeyMapping.Category.DEBUG);
        this.keyDebugSwitchGameMode = new KeyMapping("key.debug.switchGameMode", InputConstants.Type.KEYBOARD, 61, KeyMapping.Category.DEBUG);
        this.keyDebugDebugOptions = new KeyMapping("key.debug.debugOptions", InputConstants.Type.KEYBOARD, 63, KeyMapping.Category.DEBUG);
        this.keyDebugFocusPause = new KeyMapping("key.debug.focusPause", InputConstants.Type.KEYBOARD, 19, KeyMapping.Category.DEBUG);
        this.keyDebugDumpDynamicTextures = new KeyMapping("key.debug.dumpDynamicTextures", InputConstants.Type.KEYBOARD, 22, KeyMapping.Category.DEBUG);
        this.keyDebugReloadResourcePacks = new KeyMapping("key.debug.reloadResourcePacks", InputConstants.Type.KEYBOARD, 23, KeyMapping.Category.DEBUG);
        this.keyDebugProfiling = new KeyMapping("key.debug.profiling", InputConstants.Type.KEYBOARD, 15, KeyMapping.Category.DEBUG);
        this.keyDebugCopyLocation = new KeyMapping("key.debug.copyLocation", InputConstants.Type.KEYBOARD, 6, KeyMapping.Category.DEBUG);
        this.keyDebugDumpVersion = new KeyMapping("key.debug.dumpVersion", InputConstants.Type.KEYBOARD, 25, KeyMapping.Category.DEBUG);
        this.keyDebugPofilingChart = new KeyMapping("key.debug.profilingChart", InputConstants.Type.KEYBOARD, 30, KeyMapping.Category.DEBUG, 1);
        this.keyDebugFpsCharts = new KeyMapping("key.debug.fpsCharts", InputConstants.Type.KEYBOARD, 31, KeyMapping.Category.DEBUG, 2);
        this.keyDebugNetworkCharts = new KeyMapping("key.debug.networkCharts", InputConstants.Type.KEYBOARD, 32, KeyMapping.Category.DEBUG, 3);
        this.keyDebugLightmapTexture = new KeyMapping("key.debug.lightmapTexture", InputConstants.Type.KEYBOARD, 33, KeyMapping.Category.DEBUG, 4);
        this.keyDebugSwitchTranslucencyMode = new KeyMapping("key.debug.improvedTransparency", InputConstants.Type.KEYBOARD, 27, KeyMapping.Category.DEBUG);
        this.keyDebugEnvironmentAttributeOptions = new KeyMapping("key.debug.environmentAttributeOptions", InputConstants.Type.KEYBOARD, 34, KeyMapping.Category.DEBUG, 5);
        this.debugKeys = (KeyMapping[]) Stream.of((Object[]) new KeyMapping[]{this.keyDebugReloadChunk, this.keyDebugShowHitboxes, this.keyDebugClearChat, this.keyDebugCrash, this.keyDebugShowChunkBorders, this.keyDebugShowAdvancedTooltips, this.keyDebugCopyRecreateCommand, this.keyDebugSpectate, this.keyDebugSwitchGameMode, this.keyDebugDebugOptions, this.keyDebugFocusPause, this.keyDebugDumpDynamicTextures, this.keyDebugReloadResourcePacks, this.keyDebugProfiling, this.keyDebugCopyLocation, this.keyDebugDumpVersion, this.keyDebugPofilingChart, this.keyDebugFpsCharts, this.keyDebugNetworkCharts, this.keyDebugLightmapTexture, this.keyDebugSwitchTranslucencyMode, this.keyDebugEnvironmentAttributeOptions}).filter(key -> {
            return key != this.keyDebugEnvironmentAttributeOptions || SharedConstants.DEBUG_ENABLED || DevUtil.IS_RUNNING_IN_IDE;
        }).toArray(x$0 -> {
            return new KeyMapping[x$0];
        });
        this.keyMappings = (KeyMapping[]) Stream.of((Object[]) new KeyMapping[]{new KeyMapping[]{this.keyAttack, this.keyUse, this.keyUp, this.keyLeft, this.keyDown, this.keyRight, this.keyJump, this.keyShift, this.keySprint, this.keyDrop, this.keyInventory, this.keyChat, this.keyPlayerList, this.keyPickItem, this.keyCommand, this.keyFriends, this.keyOtherPlayers, this.keyToggleGui, this.keyToggleSpectatorShaderEffects, this.keyScreenshot, this.keyTogglePerspective, this.keySmoothCamera, this.keyFullscreen, this.keySpectatorOutlines, this.keySpectatorHotbar, this.keySwapOffhand, this.keyRepeatRecipeOrTrade, this.keySaveHotbarActivator, this.keyLoadHotbarActivator, this.keyAdvancements, this.keyQuickActions, this.keyDebugOverlay, this.keyDebugModifier}, this.keyHotbarSlots, this.debugKeys}).flatMap((v0) -> {
            return Stream.of(v0);
        }).toArray(x$02 -> {
            return new KeyMapping[x$02];
        });
        this.cameraType = CameraType.FIRST_PERSON;
        this.lastMpIp = "";
        this.fov = new OptionInstance<>("options.fov", OptionInstance.noTooltip(), caption20, value34 -> {
            switch (value34.intValue()) {
                case 70:
                    return genericValueLabel(caption20, Component.translatable("options.fov.min"));
                case 110:
                    return genericValueLabel(caption20, Component.translatable("options.fov.max"));
                default:
                    return genericValueLabel(caption20, value34.intValue());
            }
        }, new OptionInstance.IntRange(30, 110), Codec.DOUBLE.xmap(value35 -> {
            return Integer.valueOf((int) ((value35.doubleValue() * 40.0d) + 70.0d));
        }, value36 -> {
            return Double.valueOf((value36.intValue() - 70.0d) / 40.0d);
        }), 70, OptionInstance.NO_ACTION);
        this.telemetryOptInExtra = OptionInstance.createBoolean("options.telemetry.button", OptionInstance.cachedConstantTooltip(TELEMETRY_TOOLTIP), caption21, value37 -> {
            Minecraft minecraft2 = Minecraft.getInstance();
            if (!minecraft2.allowsTelemetry()) {
                return Component.translatable("options.telemetry.state.none");
            }
            if (value37.booleanValue() && minecraft2.extraTelemetryAvailable()) {
                return Component.translatable("options.telemetry.state.all");
            }
            return Component.translatable("options.telemetry.state.minimal");
        }, false, OptionInstance.NO_ACTION);
        this.screenEffectScale = new OptionInstance<>("options.screenEffectScale", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), OptionInstance.NO_ACTION);
        this.fovEffectScale = new OptionInstance<>("options.fovEffectScale", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_FOV_EFFECT), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, (v0) -> {
            return Math.sqrt(v0);
        }), Codec.doubleRange((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d), Double.valueOf(1.0d), OptionInstance.NO_ACTION);
        this.darknessEffectScale = new OptionInstance<>("options.darknessEffectScale", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, (v0) -> {
            return Math.sqrt(v0);
        }), Double.valueOf(1.0d), OptionInstance.NO_ACTION);
        this.glintSpeed = new OptionInstance<>("options.glintSpeed", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_SPEED), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(0.5d), OptionInstance.NO_ACTION);
        this.glintStrength = new OptionInstance<>("options.glintStrength", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(0.75d), OptionInstance.NO_ACTION);
        this.damageTiltStrength = new OptionInstance<>("options.damageTiltStrength", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH), (v0, v1) -> {
            return percentValueOrOffLabel(v0, v1);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(1.0d), OptionInstance.NO_ACTION);
        this.gamma = new OptionInstance<>("options.gamma", OptionInstance.noTooltip(), caption22, value38 -> {
            int progressValueToDisplay = (int) (value38.doubleValue() * 100.0d);
            if (progressValueToDisplay == 0) {
                return genericValueLabel(caption22, Component.translatable("options.gamma.min"));
            }
            if (progressValueToDisplay == 50) {
                return genericValueLabel(caption22, Component.translatable("options.gamma.default"));
            }
            if (progressValueToDisplay == 100) {
                return genericValueLabel(caption22, Component.translatable("options.gamma.max"));
            }
            return genericValueLabel(caption22, progressValueToDisplay);
        }, OptionInstance.UnitDouble.INSTANCE, Double.valueOf(0.5d), OptionInstance.NO_ACTION);
        this.guiScale = new OptionInstance<>("options.guiScale", OptionInstance.noTooltip(), caption23, value39 -> {
            return value39.intValue() == 0 ? Component.translatable("options.guiScale.auto") : Component.literal(Integer.toString(value39.intValue()));
        }, new OptionInstance.ClampingLazyMaxIntRange(0, () -> {
            Minecraft minecraft2 = Minecraft.getInstance();
            if (!minecraft2.isRunning()) {
                return MAX_GUI_SCALE_INCLUSIVE;
            }
            return minecraft2.getWindow().calculateScale(0, minecraft2.isEnforceUnicode());
        }, MAX_GUI_SCALE_INCLUSIVE), 0, num4 -> {
            this.minecraft.resizeGui();
        });
        this.debugGuiScale = new OptionInstance<>("options.guiScale", OptionInstance.cachedConstantTooltip(DEBUG_GUI_SCALE_TOOLTIP), caption24, value40 -> {
            switch (value40.intValue()) {
                case -1:
                    return Component.translatable("options.debugGuiScale.unchanged");
                case 0:
                    return Component.translatable("options.guiScale.auto");
                default:
                    return Component.literal(Integer.toString(value40.intValue()));
            }
        }, new OptionInstance.ClampingLazyMaxIntRange(-1, () -> {
            Minecraft minecraft2 = Minecraft.getInstance();
            if (!minecraft2.isRunning()) {
                return MAX_GUI_SCALE_INCLUSIVE;
            }
            return minecraft2.getWindow().calculateScale(0, minecraft2.isEnforceUnicode());
        }, MAX_GUI_SCALE_INCLUSIVE), 0, num5 -> {
        });
        this.particles = new OptionInstance<>("options.particles", OptionInstance.noTooltip(), caption25, value41 -> {
            return value41.caption();
        }, new OptionInstance.Enum(Arrays.asList(ParticleStatus.values()), ParticleStatus.LEGACY_CODEC), ParticleStatus.ALL, particleStatus -> {
            setGraphicsPresetToCustom();
        });
        this.narrator = new OptionInstance<>("options.narrator", OptionInstance.noTooltip(), caption26, value42 -> {
            if (this.minecraft.getNarrator().isActive()) {
                return value42.getName();
            }
            return Component.translatable("options.narrator.notavailable");
        }, new OptionInstance.Enum(Arrays.asList(NarratorStatus.values()), NarratorStatus.LEGACY_CODEC), NarratorStatus.OFF, value43 -> {
            this.minecraft.getNarrator().updateNarratorStatus(value43);
        });
        this.languageCode = Language.DEFAULT;
        this.soundDevice = new OptionInstance<>("options.audioDevice", OptionInstance.noTooltip(), caption27, value44 -> {
            if ("".equals(value44)) {
                return Component.translatable("options.audioDevice.default");
            }
            if (value44.startsWith(SoundEngine.OPEN_AL_SOFT_PREFIX)) {
                return Component.literal(value44.substring(SoundEngine.OPEN_AL_SOFT_PREFIX_LENGTH));
            }
            return Component.literal(value44);
        }, new OptionInstance.LazyEnum(() -> {
            return Stream.concat(Stream.of(""), Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().stream()).toList();
        }, device -> {
            if (!Minecraft.getInstance().isRunning() || isSoundDeviceDefault(device) || Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().contains(device)) {
                return Optional.of(device);
            }
            return Optional.empty();
        }, Codec.STRING), "", str -> {
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.reload();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
        });
        this.onboardAccessibility = true;
        this.musicFrequency = new OptionInstance<>("options.music_frequency", OptionInstance.cachedConstantTooltip(MUSIC_FREQUENCY_TOOLTIP), caption28, value45 -> {
            return value45.caption();
        }, new OptionInstance.Enum(Arrays.asList(MusicManager.MusicFrequency.values()), MusicManager.MusicFrequency.CODEC), MusicManager.MusicFrequency.DEFAULT, value46 -> {
            Minecraft.getInstance().getMusicManager().setMinutesBetweenSongs(value46);
        });
        this.musicToast = new OptionInstance<>("options.musicToast", value47 -> {
            return Tooltip.create(value47.tooltip());
        }, caption29, value48 -> {
            return value48.text();
        }, new OptionInstance.Enum(Arrays.asList(MusicToastDisplayState.values()), MusicToastDisplayState.CODEC), MusicToastDisplayState.NEVER, value49 -> {
            this.minecraft.gui.toastManager().setMusicToastDisplayState(value49);
        });
        this.startedCleanly = true;
        this.minecraft = minecraft;
        this.optionsFile = new File(workingDirectory, "options.txt");
        boolean largeDistances = Runtime.getRuntime().maxMemory() >= 1000000000;
        this.renderDistance = new OptionInstance<>("options.renderDistance", OptionInstance.noTooltip(), caption30, value50 -> {
            return genericValueLabel(caption30, Component.translatable("options.chunks", value50));
        }, new OptionInstance.IntRange(2, largeDistances ? 32 : 16, false), 12, num6 -> {
            setGraphicsPresetToCustom();
        });
        this.simulationDistance = new OptionInstance<>("options.simulationDistance", OptionInstance.noTooltip(), caption31, value51 -> {
            return genericValueLabel(caption31, Component.translatable("options.chunks", value51));
        }, new OptionInstance.IntRange(SharedConstants.DEBUG_ALLOW_LOW_SIM_DISTANCE ? 2 : 5, largeDistances ? 32 : 16, false), 12, num7 -> {
            setGraphicsPresetToCustom();
        });
        this.syncWrites = Util.getPlatform() == Util.OS.WINDOWS;
        load();
    }

    public float getBackgroundOpacity(final float defaultOpacity) {
        return this.backgroundForChatOnly.get().booleanValue() ? defaultOpacity : textBackgroundOpacity().get().floatValue();
    }

    public int getBackgroundColor(final float defaultOpacity) {
        return ARGB.colorFromFloat(getBackgroundOpacity(defaultOpacity), 0.0f, 0.0f, 0.0f);
    }

    public int getBackgroundColor(final int defaultColor) {
        return this.backgroundForChatOnly.get().booleanValue() ? defaultColor : ARGB.colorFromFloat(this.textBackgroundOpacity.get().floatValue(), 0.0f, 0.0f, 0.0f);
    }

    private void processDumpedOptions(final OptionAccess access) {
        access.process("ao", this.ambientOcclusion);
        access.process("biomeBlendRadius", this.biomeBlendRadius);
        access.process("chunkSectionFadeInTime", this.chunkSectionFadeInTime);
        access.process("cutoutLeaves", this.cutoutLeaves);
        access.process("enableVsync", this.enableVsync);
        access.process("entityDistanceScaling", this.entityDistanceScaling);
        access.process("entityShadows", this.entityShadows);
        access.process("forceUnicodeFont", this.forceUnicodeFont);
        access.process("japaneseGlyphVariants", this.japaneseGlyphVariants);
        access.process("fov", this.fov);
        access.process("fovEffectScale", this.fovEffectScale);
        access.process("darknessEffectScale", this.darknessEffectScale);
        access.process("glintSpeed", this.glintSpeed);
        access.process("glintStrength", this.glintStrength);
        access.process("preferredGraphicsBackend", this.preferredGraphicsBackend);
        access.process("preferDXGIPresent", this.preferDXGIPresent);
        access.process("graphicsPreset", this.graphicsPreset);
        access.process("prioritizeChunkUpdates", this.prioritizeChunkUpdates);
        access.process("fullscreen", this.fullscreen);
        access.process("exclusiveFullscreen", this.exclusiveFullscreen);
        access.process("macFullscreenMenuVisibility", this.macFullscreenMenuVisibility);
        access.process("gamma", this.gamma);
        access.process("guiScale", this.guiScale);
        access.process("debugGuiScale", this.debugGuiScale);
        access.process("maxAnisotropyBit", this.maxAnisotropyBit);
        access.process("textureFiltering", this.textureFiltering);
        access.process("maxFps", this.framerateLimit);
        access.process("improvedFog", this.improvedFog);
        access.process("improvedTransparency", this.improvedTransparency);
        access.process("inactivityFpsLimit", this.inactivityFpsLimit);
        access.process("mipmapLevels", this.mipmapLevels);
        access.process("narrator", this.narrator);
        access.process("particles", this.particles);
        access.process("reducedDebugInfo", this.reducedDebugInfo);
        access.process("renderClouds", this.cloudStatus);
        access.process("cloudRange", this.cloudRange);
        access.process("renderDistance", this.renderDistance);
        access.process("simulationDistance", this.simulationDistance);
        access.process("screenEffectScale", this.screenEffectScale);
        access.process("soundDevice", this.soundDevice);
        access.process("vignette", this.vignette);
        access.process("weatherRadius", this.weatherRadius);
    }

    private void processOptions(final FieldAccess access) {
        KeyMapping[] keyMappingArr;
        SoundSource[] values;
        PlayerModelPart[] values2;
        processDumpedOptions(access);
        access.process("autoJump", this.autoJump);
        access.process("rotateWithMinecart", this.rotateWithMinecart);
        access.process("operatorItemsTab", this.operatorItemsTab);
        access.process("autoSuggestions", this.autoSuggestions);
        access.process("chatColors", this.chatColors);
        access.process("chatLinks", this.chatLinks);
        access.process("chatLinksPrompt", this.chatLinksPrompt);
        access.process("discrete_mouse_scroll", this.discreteMouseScroll);
        access.process("invertXMouse", this.invertXMouse);
        access.process("invertYMouse", this.invertYMouse);
        access.process("realmsNotifications", this.realmsNotifications);
        access.process("showSubtitles", this.showSubtitles);
        access.process("directionalAudio", this.directionalAudio);
        access.process("bobView", this.bobView);
        access.process("toggleCrouch", this.toggleCrouch);
        access.process("toggleSprint", this.toggleSprint);
        access.process("toggleAttack", this.toggleAttack);
        access.process("toggleUse", this.toggleUse);
        access.process("sprintWindow", this.sprintWindow);
        access.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
        access.process("hideLightningFlashes", this.hideLightningFlash);
        access.process("hideSplashTexts", this.hideSplashTexts);
        access.process("mouseSensitivity", this.sensitivity);
        access.process("damageTiltStrength", this.damageTiltStrength);
        access.process("highContrast", this.highContrast);
        access.process("highContrastBlockOutline", this.highContrastBlockOutline);
        access.process("narratorHotkey", this.narratorHotkey);
        List<String> list = this.resourcePacks;
        Function function = Options::readListOfStrings;
        Gson gson = GSON;
        Objects.requireNonNull(gson);
        this.resourcePacks = (List) access.process("resourcePacks", list, function, (v1) -> {
            return r5.toJson(v1);
        });
        List<String> list2 = this.incompatibleResourcePacks;
        Function function2 = Options::readListOfStrings;
        Gson gson2 = GSON;
        Objects.requireNonNull(gson2);
        this.incompatibleResourcePacks = (List) access.process("incompatibleResourcePacks", list2, function2, (v1) -> {
            return r5.toJson(v1);
        });
        this.lastMpIp = access.process("lastServer", this.lastMpIp);
        this.languageCode = access.process("lang", this.languageCode);
        access.process("chatVisibility", this.chatVisibility);
        access.process("chatOpacity", this.chatOpacity);
        access.process("chatLineSpacing", this.chatLineSpacing);
        access.process("textBackgroundOpacity", this.textBackgroundOpacity);
        access.process("backgroundForChatOnly", this.backgroundForChatOnly);
        this.hideServerAddress = access.process("hideServerAddress", this.hideServerAddress);
        this.advancedItemTooltips = access.process("advancedItemTooltips", this.advancedItemTooltips);
        this.pauseOnLostFocus = access.process("pauseOnLostFocus", this.pauseOnLostFocus);
        this.overrideWidth = access.process("overrideWidth", this.overrideWidth);
        this.overrideHeight = access.process("overrideHeight", this.overrideHeight);
        access.process("chatHeightFocused", this.chatHeightFocused);
        access.process("chatDelay", this.chatDelay);
        access.process("chatHeightUnfocused", this.chatHeightUnfocused);
        access.process("chatScale", this.chatScale);
        access.process("chatWidth", this.chatWidth);
        access.process("notificationDisplayTime", this.notificationDisplayTime);
        this.useNativeTransport = access.process("useNativeTransport", this.useNativeTransport);
        access.process("mainHand", this.mainHand);
        access.process("attackIndicator", this.attackIndicator);
        this.tutorialStep = (TutorialSteps) access.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, (v0) -> {
            return v0.getName();
        });
        access.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
        access.process("allowCursorChanges", this.allowCursorChanges);
        access.process("quitShortcuts", this.quitShortcuts);
        access.process("ctrlClickEmulatesRightClick", this.ctrlClickEmulatesRightClick);
        this.glDebugVerbosity = access.process("glDebugVerbosity", this.glDebugVerbosity);
        this.skipMultiplayerWarning = access.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
        access.process("hideMatchedNames", this.hideMatchedNames);
        this.joinedFirstServer = access.process("joinedFirstServer", this.joinedFirstServer);
        this.syncWrites = access.process("syncChunkWrites", this.syncWrites);
        access.process("showAutosaveIndicator", this.showAutosaveIndicator);
        access.process("allowServerListing", this.allowServerListing);
        access.process("inGameNotification", this.inGameNotification);
        access.process("sharePresence", this.sharePresence);
        access.process("onlyShowSecureChat", this.onlyShowSecureChat);
        access.process("saveChatDrafts", this.saveChatDrafts);
        access.process("panoramaScrollSpeed", this.panoramaSpeed);
        access.process("telemetryOptInExtra", this.telemetryOptInExtra);
        this.onboardAccessibility = access.process("onboardAccessibility", this.onboardAccessibility);
        access.process("menuBackgroundBlurriness", this.menuBackgroundBlurriness);
        this.startedCleanly = access.process("startedCleanly", this.startedCleanly);
        access.process("musicToast", this.musicToast);
        access.process("musicFrequency", this.musicFrequency);
        for (KeyMapping keyMapping : this.keyMappings) {
            String currentValue = keyMapping.saveString();
            String newValue = access.process("key_" + keyMapping.getName(), currentValue);
            if (!currentValue.equals(newValue)) {
                try {
                    keyMapping.setKey(InputConstants.getKey(newValue));
                } catch (IllegalArgumentException e) {
                    LOGGER.warn("Invalid keyMapping {} = {}, unbinding", new Object[]{keyMapping.getName(), newValue, e});
                    keyMapping.setKey(InputConstants.UNKNOWN);
                }
            }
        }
        for (SoundSource source : SoundSource.values()) {
            access.process("soundCategory_" + source.getName(), this.soundSourceVolumes.get(source));
        }
        for (PlayerModelPart part : PlayerModelPart.values()) {
            boolean wasEnabled = this.modelParts.contains(part);
            boolean isEnabled = access.process("modelPart_" + part.getId(), wasEnabled);
            if (isEnabled != wasEnabled) {
                setModelPart(part, isEnabled);
            }
        }
    }

    public void load() {
        try {
        } catch (Exception e) {
            LOGGER.error("Failed to load options", e);
        }
        if (!this.optionsFile.exists()) {
            return;
        }
        CompoundTag rawOptions = new CompoundTag();
        BufferedReader reader = Files.newReader(this.optionsFile, StandardCharsets.UTF_8);
        reader.lines().forEach(line -> {
            try {
                Iterator<String> iterator = OPTION_SPLITTER.split(line).iterator();
                rawOptions.putString(iterator.next(), iterator.next());
            } catch (Exception e2) {
                LOGGER.warn("Skipping bad option: {}", line);
            }
        });
        if (reader != null) {
            reader.close();
        }
        final CompoundTag options = dataFix(rawOptions);
        processOptions(new FieldAccess(this) { // from class: net.minecraft.client.Options.2
            {
                Objects.requireNonNull(this);
            }

            private String getValue(final String name) {
                Tag tag = options.get(name);
                if (tag == null) {
                    return null;
                }
                if (tag instanceof StringTag) {
                    try {
                        String value = ((StringTag) tag).value();
                        return value;
                    } catch (Throwable th) {
                        throw new MatchException(th.toString(), th);
                    }
                }
                throw new IllegalStateException("Cannot read field of wrong type, expected string: " + String.valueOf(tag));
            }

            @Override // net.minecraft.client.Options.OptionAccess
            public <T> void process(final String name, final OptionInstance<T> option) {
                String result = getValue(name);
                if (result != null) {
                    JsonElement element = LenientJsonParser.parse(result.isEmpty() ? "\"\"" : result);
                    DataResult ifError = option.codec().parse(JsonOps.INSTANCE, element).ifError(error -> {
                        Options.LOGGER.error("Error parsing option value {} for option {}: {}", new Object[]{result, option, error.message()});
                    });
                    Objects.requireNonNull(option);
                    ifError.ifSuccess(this::set);
                }
            }

            @Override // net.minecraft.client.Options.FieldAccess
            public int process(final String name, final int current) {
                String result = getValue(name);
                if (result != null) {
                    try {
                        return Integer.parseInt(result);
                    } catch (NumberFormatException e2) {
                        Options.LOGGER.warn("Invalid integer value for option {} = {}", new Object[]{name, result, e2});
                    }
                }
                return current;
            }

            @Override // net.minecraft.client.Options.FieldAccess
            public boolean process(final String name, final boolean current) {
                String result = getValue(name);
                return result != null ? Options.isTrue(result) : current;
            }

            @Override // net.minecraft.client.Options.FieldAccess
            public String process(final String name, final String current) {
                return (String) MoreObjects.firstNonNull(getValue(name), current);
            }

            @Override // net.minecraft.client.Options.FieldAccess
            public float process(final String name, final float current) {
                String result = getValue(name);
                if (result != null) {
                    if (Options.isTrue(result)) {
                        return 1.0f;
                    }
                    if (Options.isFalse(result)) {
                        return 0.0f;
                    }
                    try {
                        return Float.parseFloat(result);
                    } catch (NumberFormatException e2) {
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", new Object[]{name, result, e2});
                    }
                }
                return current;
            }

            @Override // net.minecraft.client.Options.FieldAccess
            public <T> T process(final String name, final T current, final Function<String, T> reader2, final Function<T, String> writer) {
                String rawResult = getValue(name);
                return rawResult == null ? current : reader2.apply(rawResult);
            }
        });
        options.getString("fullscreenResolution").ifPresent(fullscreenResolution -> {
            this.fullscreenVideoModeString = fullscreenResolution;
        });
        KeyMapping.resetMapping();
        this.preferredGraphicsBackendFromStartup = this.preferredGraphicsBackend.get();
        this.preferDXGIFromStartup = this.preferDXGIPresent.get().booleanValue();
    }

    private static boolean isTrue(final String value) {
        return SnbtOperations.BUILTIN_TRUE.equals(value);
    }

    private static boolean isFalse(final String value) {
        return SnbtOperations.BUILTIN_FALSE.equals(value);
    }

    private CompoundTag dataFix(final CompoundTag tag) {
        int version = 0;
        try {
            version = ((Integer) tag.getString("version").map(Integer::parseInt).orElse(0)).intValue();
        } catch (RuntimeException e) {
        }
        return DataFixTypes.OPTIONS.updateToCurrentVersion(this.minecraft.getFixerUpper(), tag, version);
    }

    public void save() {
        try {
            final PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8));
            writer.println("version:" + SharedConstants.getCurrentVersion().dataVersion().version());
            processOptions(new FieldAccess(this) { // from class: net.minecraft.client.Options.3
                {
                    Objects.requireNonNull(this);
                }

                public void writePrefix(final String name) {
                    writer.print(name);
                    writer.print(':');
                }

                @Override // net.minecraft.client.Options.OptionAccess
                public <T> void process(final String name, final OptionInstance<T> option) {
                    DataResult ifError = option.codec().encodeStart(JsonOps.INSTANCE, option.get()).ifError(error -> {
                        Options.LOGGER.error("Error saving option {}: {}", option, error.message());
                    });
                    PrintWriter printWriter = writer;
                    ifError.ifSuccess(element -> {
                        writePrefix(name);
                        printWriter.println(Options.GSON.toJson(element));
                    });
                }

                @Override // net.minecraft.client.Options.FieldAccess
                public int process(final String name, final int value) {
                    writePrefix(name);
                    writer.println(value);
                    return value;
                }

                @Override // net.minecraft.client.Options.FieldAccess
                public boolean process(final String name, final boolean value) {
                    writePrefix(name);
                    writer.println(value);
                    return value;
                }

                @Override // net.minecraft.client.Options.FieldAccess
                public String process(final String name, final String value) {
                    writePrefix(name);
                    writer.println(value);
                    return value;
                }

                @Override // net.minecraft.client.Options.FieldAccess
                public float process(final String name, final float value) {
                    writePrefix(name);
                    writer.println(value);
                    return value;
                }

                @Override // net.minecraft.client.Options.FieldAccess
                public <T> T process(final String name, final T value, final Function<String, T> reader, final Function<T, String> converter) {
                    writePrefix(name);
                    writer.println(converter.apply(value));
                    return value;
                }
            });
            String fullscreenVideoModeString = getFullscreenVideoModeString();
            if (fullscreenVideoModeString != null) {
                writer.println("fullscreenResolution:" + fullscreenVideoModeString);
            }
            writer.close();
        } catch (Exception e) {
            LOGGER.error("Failed to save options", e);
        }
        broadcastOptions();
    }

    private String getFullscreenVideoModeString() {
        Window window = this.minecraft.getWindow();
        if (window == null) {
            return this.fullscreenVideoModeString;
        }
        if (window.getPreferredFullscreenVideoMode().isPresent()) {
            return window.getPreferredFullscreenVideoMode().get().write();
        }
        return null;
    }

    public ClientInformation buildPlayerInformation() {
        int parts = 0;
        for (PlayerModelPart part : this.modelParts) {
            parts |= part.getMask();
        }
        return new ClientInformation(this.languageCode, this.renderDistance.get().intValue(), this.chatVisibility.get(), this.chatColors.get().booleanValue(), parts, this.mainHand.get(), this.minecraft.isTextFilteringEnabled(), this.allowServerListing.get().booleanValue(), this.particles.get());
    }

    public void broadcastOptions() {
        if (this.minecraft.player != null) {
            this.minecraft.player.connection.broadcastClientInformation(buildPlayerInformation());
        }
    }

    public void setModelPart(final PlayerModelPart part, final boolean visible) {
        if (visible) {
            this.modelParts.add(part);
        } else {
            this.modelParts.remove(part);
        }
    }

    public boolean isModelPartEnabled(final PlayerModelPart part) {
        return this.modelParts.contains(part);
    }

    public CloudStatus getCloudStatus() {
        return this.cloudStatus.get();
    }

    public boolean useNativeTransport() {
        return this.useNativeTransport;
    }

    public void loadSelectedResourcePacks(final PackRepository repository) {
        Set<String> selected = new LinkedHashSet<>();
        Iterator<String> iterator = this.resourcePacks.iterator();
        while (iterator.hasNext()) {
            String id = iterator.next();
            Pack pack = repository.getPack(id);
            if (pack == null && !id.startsWith("file/")) {
                pack = repository.getPack("file/" + id);
            }
            if (pack == null) {
                LOGGER.warn("Removed resource pack {} from options because it doesn't seem to exist anymore", id);
                iterator.remove();
            } else if (!pack.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(id)) {
                LOGGER.warn("Removed resource pack {} from options because it is no longer compatible", id);
                iterator.remove();
            } else if (pack.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains(id)) {
                LOGGER.info("Removed resource pack {} from incompatibility list because it's now compatible", id);
                this.incompatibleResourcePacks.remove(id);
            } else {
                selected.add(pack.getId());
            }
        }
        repository.setSelected(selected);
    }

    public CameraType getCameraType() {
        return this.cameraType;
    }

    public void setCameraType(final CameraType cameraType) {
        this.cameraType = cameraType;
    }

    private static List<String> readListOfStrings(final String value) {
        List<String> result = (List) GsonHelper.fromNullableJson(GSON, value, LIST_OF_STRINGS_TYPE);
        return result != null ? result : new ArrayList();
    }

    public File getFile() {
        return this.optionsFile;
    }

    public String dumpOptionsForReport() {
        final List<Pair<String, Object>> optionsForReport = new ArrayList<>();
        processDumpedOptions(new OptionAccess(this) { // from class: net.minecraft.client.Options.4
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.client.Options.OptionAccess
            public <T> void process(final String name, final OptionInstance<T> option) {
                optionsForReport.add(Pair.of(name, option.get()));
            }
        });
        optionsForReport.add(Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString)));
        optionsForReport.add(Pair.of("glDebugVerbosity", Integer.valueOf(this.glDebugVerbosity)));
        optionsForReport.add(Pair.of("overrideHeight", Integer.valueOf(this.overrideHeight)));
        optionsForReport.add(Pair.of("overrideWidth", Integer.valueOf(this.overrideWidth)));
        optionsForReport.add(Pair.of("syncChunkWrites", Boolean.valueOf(this.syncWrites)));
        optionsForReport.add(Pair.of("useNativeTransport", Boolean.valueOf(this.useNativeTransport)));
        optionsForReport.add(Pair.of("resourcePacks", this.resourcePacks));
        return (String) optionsForReport.stream().sorted(Comparator.comparing((v0) -> {
            return v0.getFirst();
        })).map(e -> {
            return ((String) e.getFirst()) + ": " + String.valueOf(e.getSecond());
        }).collect(Collectors.joining(System.lineSeparator()));
    }

    public void setServerRenderDistance(final int serverRenderDistance) {
        this.serverRenderDistance = serverRenderDistance;
    }

    public int getEffectiveRenderDistance() {
        return this.serverRenderDistance > 0 ? Math.min(this.renderDistance.get().intValue(), this.serverRenderDistance) : this.renderDistance.get().intValue();
    }

    public void extractRenderState(final OptionsRenderState optionsState) {
        optionsState.cloudRange = cloudRange().get().intValue();
        optionsState.cutoutLeaves = cutoutLeaves().get().booleanValue();
        optionsState.improvedFog = improvedFog().get().booleanValue();
        optionsState.improvedTransparency = improvedTransparency().get().booleanValue();
        optionsState.ambientOcclusion = ambientOcclusion().get().booleanValue();
        optionsState.menuBackgroundBlurriness = getMenuBackgroundBlurriness();
        optionsState.panoramaSpeed = panoramaSpeed().get().doubleValue();
        optionsState.maxAnisotropyValue = maxAnisotropyValue();
        optionsState.textureFiltering = textureFiltering().get();
        optionsState.bobView = bobView().get().booleanValue();
        optionsState.screenEffectScale = screenEffectScale().get().floatValue();
        optionsState.glintSpeed = glintSpeed().get().doubleValue();
        optionsState.glintStrength = glintStrength().get().doubleValue();
        optionsState.damageTiltStrength = damageTiltStrength().get().doubleValue();
        optionsState.backgroundForChatOnly = backgroundForChatOnly().get().booleanValue();
        optionsState.textBackgroundOpacity = textBackgroundOpacity().get().floatValue();
        optionsState.cloudStatus = getCloudStatus();
        optionsState.cameraType = getCameraType();
        optionsState.renderDistance = getEffectiveRenderDistance();
        optionsState.chunkSectionFadeInTime = chunkSectionFadeInTime().get().doubleValue();
        optionsState.prioritizeChunkUpdates = prioritizeChunkUpdates().get();
        optionsState.fov = fov().get().intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Component pixelValueLabel(final Component caption, final int value) {
        return Component.translatable("options.pixel_value", caption, Integer.valueOf(value));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Component percentValueLabel(final Component caption, final double value) {
        return Component.translatable("options.percent_value", caption, Integer.valueOf((int) (value * 100.0d)));
    }

    public static Component genericValueLabel(final Component caption, final Component value) {
        return Component.translatable("options.generic_value", caption, value);
    }

    public static Component genericValueLabel(final Component caption, final int value) {
        return genericValueLabel(caption, Component.literal(Integer.toString(value)));
    }

    public static Component genericValueOrOffLabel(final Component caption, final int value) {
        if (value == 0) {
            return genericValueLabel(caption, CommonComponents.OPTION_OFF);
        }
        return genericValueLabel(caption, value);
    }

    private static Component percentValueOrOffLabel(final Component caption, final double value) {
        if (value == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return genericValueLabel(caption, CommonComponents.OPTION_OFF);
        }
        return percentValueLabel(caption, value);
    }
}
