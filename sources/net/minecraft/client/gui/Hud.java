package net.minecraft.client.gui;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Ordering;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.gui.contextualbar.JumpableVehicleBar;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.WaypointStyleManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;

/* loaded from: client (1).jar:net/minecraft/client/gui/Hud.class */
public class Hud implements Renderable, Updatable {
    private static final Identifier CROSSHAIR_SPRITE = Identifier.withDefaultNamespace("hud/crosshair");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_full");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_background");
    private static final Identifier CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_progress");
    private static final Identifier EFFECT_BACKGROUND_AMBIENT_SPRITE = Identifier.withDefaultNamespace("hud/effect_background_ambient");
    private static final Identifier EFFECT_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("hud/effect_background");
    private static final Identifier HOTBAR_SPRITE = Identifier.withDefaultNamespace("hud/hotbar");
    private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_selection");
    private static final Identifier HOTBAR_OFFHAND_LEFT_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final Identifier HOTBAR_OFFHAND_RIGHT_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_offhand_right");
    private static final Identifier HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_attack_indicator_background");
    private static final Identifier HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_attack_indicator_progress");
    private static final Identifier ARMOR_EMPTY_SPRITE = Identifier.withDefaultNamespace("hud/armor_empty");
    private static final Identifier ARMOR_HALF_SPRITE = Identifier.withDefaultNamespace("hud/armor_half");
    private static final Identifier ARMOR_FULL_SPRITE = Identifier.withDefaultNamespace("hud/armor_full");
    private static final Identifier FOOD_EMPTY_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_empty_hunger");
    private static final Identifier FOOD_HALF_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_full_hunger");
    private static final Identifier FOOD_EMPTY_SPRITE = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier FOOD_HALF_SPRITE = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL_SPRITE = Identifier.withDefaultNamespace("hud/food_full");
    private static final Identifier AIR_SPRITE = Identifier.withDefaultNamespace("hud/air");
    private static final Identifier AIR_POPPING_SPRITE = Identifier.withDefaultNamespace("hud/air_bursting");
    private static final Identifier AIR_EMPTY_SPRITE = Identifier.withDefaultNamespace("hud/air_empty");
    private static final Identifier HEART_VEHICLE_CONTAINER_SPRITE = Identifier.withDefaultNamespace("hud/heart/vehicle_container");
    private static final Identifier HEART_VEHICLE_FULL_SPRITE = Identifier.withDefaultNamespace("hud/heart/vehicle_full");
    private static final Identifier HEART_VEHICLE_HALF_SPRITE = Identifier.withDefaultNamespace("hud/heart/vehicle_half");
    private static final Identifier VIGNETTE_LOCATION = Identifier.withDefaultNamespace("textures/misc/vignette.png");
    public static final Identifier NAUSEA_LOCATION = Identifier.withDefaultNamespace("textures/misc/nausea.png");
    private static final Identifier SPYGLASS_SCOPE_LOCATION = Identifier.withDefaultNamespace("textures/misc/spyglass_scope.png");
    private static final Identifier POWDER_SNOW_OUTLINE_LOCATION = Identifier.withDefaultNamespace("textures/misc/powder_snow_outline.png");
    private static final Comparator<PlayerScoreEntry> SCORE_DISPLAY_ORDER = Comparator.comparing((v0) -> {
        return v0.value();
    }).reversed().thenComparing((v0) -> {
        return v0.owner();
    }, String.CASE_INSENSITIVE_ORDER);
    private static final Component DEMO_EXPIRED_TEXT = Component.translatable("demo.demoExpired");
    private static final Component SAVING_TEXT = Component.translatable("menu.savingLevel");
    private static final float MIN_CROSSHAIR_ATTACK_SPEED = 5.0f;
    private static final int EXPERIENCE_BAR_DISPLAY_TICKS = 100;
    private static final int NUM_HEARTS_PER_ROW = 10;
    private static final int LINE_HEIGHT = 10;
    private static final String SPACER = ": ";
    private static final float PORTAL_OVERLAY_ALPHA_MIN = 0.2f;
    private static final int HEART_SIZE = 9;
    private static final int HEART_SEPARATION = 8;
    private static final int NUM_AIR_BUBBLES = 10;
    private static final int AIR_BUBBLE_SIZE = 9;
    private static final int AIR_BUBBLE_SEPARATION = 8;
    private static final int AIR_BUBBLE_POPPING_DURATION = 2;
    private static final int EMPTY_AIR_BUBBLE_DELAY_DURATION = 1;
    private static final float AIR_BUBBLE_POP_SOUND_VOLUME_BASE = 0.5f;
    private static final float AIR_BUBBLE_POP_SOUND_VOLUME_INCREMENT = 0.1f;
    private static final float AIR_BUBBLE_POP_SOUND_PITCH_BASE = 1.0f;
    private static final float AIR_BUBBLE_POP_SOUND_PITCH_INCREMENT = 0.1f;
    private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_VOLUME_INCREASE = 3;
    private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_PITCH_INCREASE = 5;
    private static final float AUTOSAVE_FADE_SPEED_FACTOR = 0.2f;
    private static final int SAVING_INDICATOR_WIDTH_PADDING_RIGHT = 5;
    private static final int SAVING_INDICATOR_HEIGHT_PADDING_BOTTOM = 5;
    private final Minecraft minecraft;
    private final ChatComponent chat;
    private boolean isHidden;
    private int tickCount;
    private Component overlayMessageString;
    private int overlayMessageTime;
    private boolean animateOverlayMessageColor;
    private int toolHighlightTimer;
    private final DebugScreenOverlay debugOverlay;
    private final SubtitleOverlay subtitleOverlay;
    private final SpectatorGui spectatorGui;
    private final PlayerTabOverlay tabList;
    private final BossHealthOverlay bossOverlay;
    private int titleTime;
    private Component title;
    private Component subtitle;
    private int titleFadeInTime;
    private int titleStayTime;
    private int titleFadeOutTime;
    private int lastHealth;
    private int displayHealth;
    private long lastHealthTime;
    private long healthBlinkTime;
    private int lastBubblePopSoundPlayed;
    private Runnable deferredSubtitles;
    private float autosaveIndicatorValue;
    private float lastAutosaveIndicatorValue;
    private final Map<ContextualInfo, Supplier<ContextualBar>> contextualInfoBars;
    private float scopeScale;
    private final RandomSource healthExtractionRandom = RandomSource.create();
    private final WaypointStyleManager waypointStyles = new WaypointStyleManager();
    public float vignetteBrightness = 1.0f;
    private ItemStack lastToolHighlight = ItemStack.EMPTY;
    private Pair<ContextualInfo, ContextualBar> contextualInfoBar = Pair.of(ContextualInfo.EMPTY, ContextualBar.EMPTY);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/Hud$ContextualInfo.class */
    public enum ContextualInfo {
        EMPTY,
        EXPERIENCE,
        LOCATOR,
        JUMPABLE_VEHICLE
    }

    public Hud(final Minecraft minecraft) {
        this.minecraft = minecraft;
        this.debugOverlay = new DebugScreenOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatComponent(minecraft);
        this.tabList = new PlayerTabOverlay(minecraft, this);
        this.bossOverlay = new BossHealthOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);
        this.contextualInfoBars = ImmutableMap.of(ContextualInfo.EMPTY, () -> {
            return ContextualBar.EMPTY;
        }, ContextualInfo.EXPERIENCE, () -> {
            return new ExperienceBar(minecraft);
        }, ContextualInfo.LOCATOR, () -> {
            return new LocatorBar(minecraft);
        }, ContextualInfo.JUMPABLE_VEHICLE, () -> {
            return new JumpableVehicleBar(minecraft);
        });
        resetTitleTimes();
    }

    public void registerReloadListeners(final ReloadableResourceManager resourceManager) {
        resourceManager.registerReloadListener(this.waypointStyles);
    }

    public void toggle() {
        this.isHidden = !this.isHidden;
    }

    public boolean isHidden() {
        return this.isHidden;
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleStayTime = 70;
        this.titleFadeOutTime = 20;
    }

    @Override // net.minecraft.client.gui.components.Updatable
    public void update(final DeltaTracker deltaTracker) {
        LocalPlayer player = this.minecraft.player;
        if (player != null && this.minecraft.options.getCameraType().isFirstPerson() && player.isScoping()) {
            this.scopeScale = Mth.lerp(0.5f * deltaTracker.getGameTimeDeltaTicks(), this.scopeScale, 1.125f);
        } else {
            this.scopeScale = 0.5f;
        }
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = this.isHidden;
        if (this.minecraft.gui.screen() instanceof LevelLoadingScreen) {
            return;
        }
        if (!this.isHidden) {
            extractCameraOverlays(graphics);
            extractCrosshair(graphics);
            graphics.nextStratum();
            extractHotbarAndDecorations(graphics);
            extractEffects(graphics);
            extractBossOverlay(graphics);
        }
        extractSleepOverlay(graphics);
        if (!this.isHidden) {
            extractDemoOverlay(graphics);
            extractScoreboardSidebar(graphics);
            extractOverlayMessage(graphics);
            extractTitle(graphics);
            extractChat(graphics);
            this.tabList.extractRenderState(graphics);
            extractSubtitleOverlay(graphics, this.minecraft.gui.screen() == null || this.minecraft.gui.screen().isInGameUi());
        } else if (this.minecraft.gui.screen() != null && this.minecraft.gui.screen().isInGameUi()) {
            extractSubtitleOverlay(graphics, true);
        }
    }

    private void extractBossOverlay(final GuiGraphicsExtractor graphics) {
        this.bossOverlay.extractRenderState(graphics);
    }

    public void extractDebugOverlay(final GuiGraphicsExtractor graphics) {
        this.debugOverlay.extractRenderState(graphics);
    }

    private void extractSubtitleOverlay(final GuiGraphicsExtractor graphics, final boolean deferRendering) {
        if (deferRendering) {
            this.deferredSubtitles = () -> {
                this.subtitleOverlay.extractRenderState(graphics);
            };
            return;
        }
        this.deferredSubtitles = null;
        this.subtitleOverlay.extractRenderState(graphics);
    }

    public void extractDeferredSubtitles() {
        if (this.deferredSubtitles != null) {
            this.deferredSubtitles.run();
            this.deferredSubtitles = null;
        }
    }

    private void extractCameraOverlays(final GuiGraphicsExtractor graphics) {
        EquipmentSlot[] values;
        if (this.minecraft.options.vignette().get().booleanValue()) {
            extractVignette(graphics, this.minecraft.getCameraEntity());
        }
        LocalPlayer player = this.minecraft.player;
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            if (player.isScoping()) {
                extractSpyglassOverlay(graphics, this.scopeScale);
            } else {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack item = player.getItemBySlot(slot);
                    Equippable equippable = (Equippable) item.get(DataComponents.EQUIPPABLE);
                    if (equippable != null && equippable.slot() == slot && equippable.cameraOverlay().isPresent()) {
                        extractTextureOverlay(graphics, equippable.cameraOverlay().get().withPath(p -> {
                            return "textures/" + p + ".png";
                        }), 1.0f);
                    }
                }
            }
        }
        if (player.getTicksFrozen() > 0) {
            extractTextureOverlay(graphics, POWDER_SNOW_OUTLINE_LOCATION, player.getPercentFrozen());
        }
        float partialTicks = graphics.deltaTracker().getGameTimeDeltaPartialTick(false);
        float portalIntensity = Mth.lerp(partialTicks, player.oPortalEffectIntensity, player.portalEffectIntensity);
        float nauseaIntensity = player.getEffectBlendFactor(MobEffects.NAUSEA, partialTicks);
        if (portalIntensity > 0.0f) {
            extractPortalOverlay(graphics, portalIntensity);
        } else if (nauseaIntensity > 0.0f) {
            float screenEffectScale = this.minecraft.options.screenEffectScale().get().floatValue();
            if (screenEffectScale < 1.0f) {
                float overlayStrength = nauseaIntensity * (1.0f - screenEffectScale);
                extractConfusionOverlay(graphics, overlayStrength);
            }
        }
    }

    private void extractSleepOverlay(final GuiGraphicsExtractor graphics) {
        if (this.minecraft.player.getSleepTimer() <= 0) {
            return;
        }
        Profiler.get().push("sleep");
        graphics.nextStratum();
        float sleepTimer = this.minecraft.player.getSleepTimer();
        float amount = sleepTimer / 100.0f;
        if (amount > 1.0f) {
            amount = 1.0f - ((sleepTimer - 100.0f) / 10.0f);
        }
        int color = (((int) (220.0f * amount)) << 24) | 1052704;
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), color);
        Profiler.get().pop();
    }

    private void extractOverlayMessage(final GuiGraphicsExtractor graphics) {
        int color;
        Font font = getFont();
        if (this.overlayMessageString == null || this.overlayMessageTime <= 0) {
            return;
        }
        Profiler.get().push("overlayMessage");
        float t = this.overlayMessageTime - graphics.deltaTracker().getGameTimeDeltaPartialTick(false);
        int alpha = (int) ((t * 255.0f) / 20.0f);
        if (alpha > 255) {
            alpha = 255;
        }
        if (alpha > 0) {
            graphics.nextStratum();
            graphics.pose().pushMatrix();
            graphics.pose().translate(graphics.guiWidth() / 2, graphics.guiHeight() - 68);
            if (this.animateOverlayMessageColor) {
                color = Mth.hsvToArgb(t / 50.0f, 0.7f, 0.6f, alpha);
            } else {
                color = ARGB.white(alpha);
            }
            int width = font.width(this.overlayMessageString);
            graphics.textWithBackdrop(font, this.overlayMessageString, (-width) / 2, -4, width, color);
            graphics.pose().popMatrix();
        }
        Profiler.get().pop();
    }

    private void extractTitle(final GuiGraphicsExtractor graphics) {
        if (this.title == null || this.titleTime <= 0) {
            return;
        }
        Font font = getFont();
        Profiler.get().push("titleAndSubtitle");
        float t = this.titleTime - graphics.deltaTracker().getGameTimeDeltaPartialTick(false);
        int alpha = 255;
        if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
            float time = ((this.titleFadeInTime + this.titleStayTime) + this.titleFadeOutTime) - t;
            alpha = (int) ((time * 255.0f) / this.titleFadeInTime);
        }
        if (this.titleTime <= this.titleFadeOutTime) {
            alpha = (int) ((t * 255.0f) / this.titleFadeOutTime);
        }
        int alpha2 = Math.clamp(alpha, 0, 255);
        if (alpha2 > 0) {
            graphics.nextStratum();
            graphics.pose().pushMatrix();
            graphics.pose().translate(graphics.guiWidth() / 2, graphics.guiHeight() / 2);
            graphics.pose().pushMatrix();
            graphics.pose().scale(4.0f, 4.0f);
            int titleWidth = font.width(this.title);
            int textColor = ARGB.white(alpha2);
            graphics.textWithBackdrop(font, this.title, (-titleWidth) / 2, -10, titleWidth, textColor);
            graphics.pose().popMatrix();
            if (this.subtitle != null) {
                graphics.pose().pushMatrix();
                graphics.pose().scale(2.0f, 2.0f);
                int subtitleWidth = font.width(this.subtitle);
                graphics.textWithBackdrop(font, this.subtitle, (-subtitleWidth) / 2, 5, subtitleWidth, textColor);
                graphics.pose().popMatrix();
            }
            graphics.pose().popMatrix();
        }
        Profiler.get().pop();
    }

    private void extractChat(final GuiGraphicsExtractor graphics) {
        if (this.minecraft.player != null && !this.chat.isChatFocused()) {
            graphics.nextStratum();
            this.chat.extractRenderState(graphics, getFont(), this.tickCount, ChatComponent.DisplayMode.BACKGROUND, false);
        }
    }

    private void extractScoreboardSidebar(final GuiGraphicsExtractor graphics) {
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective teamObjective = null;
        PlayerTeam playerTeam = scoreboard.getPlayersTeam(this.minecraft.player.getScoreboardName());
        if (playerTeam != null) {
            Optional<TeamColor> teamColor = playerTeam.getColor();
            if (teamColor.isPresent()) {
                teamObjective = scoreboard.getDisplayObjective(teamColor.get().displaySlot());
            }
        }
        Objective displayObjective = teamObjective != null ? teamObjective : scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (displayObjective != null) {
            graphics.nextStratum();
            displayScoreboardSidebar(graphics, displayObjective);
        }
    }

    private void extractCrosshair(final GuiGraphicsExtractor graphics) {
        Options options = this.minecraft.options;
        if (!options.getCameraType().isFirstPerson()) {
            return;
        }
        if ((this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR || canRenderCrosshairForSpectator(this.minecraft.hitResult)) && !this.minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) {
            graphics.nextStratum();
            graphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_SPRITE, (graphics.guiWidth() - 15) / 2, (graphics.guiHeight() - 15) / 2, 15, 15);
            if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                float attackStrengthScale = this.minecraft.player.getAttackStrengthScale(0.0f);
                boolean renderMaxAttackIndicator = false;
                if (this.minecraft.crosshairPickEntity != null && (this.minecraft.crosshairPickEntity instanceof LivingEntity) && attackStrengthScale >= 1.0f) {
                    boolean renderMaxAttackIndicator2 = (this.minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0f) & this.minecraft.crosshairPickEntity.isAlive();
                    AttackRange attackRange = (AttackRange) this.minecraft.player.getActiveItem().get(DataComponents.ATTACK_RANGE);
                    renderMaxAttackIndicator = renderMaxAttackIndicator2 & (attackRange == null || attackRange.isInRange(this.minecraft.player, this.minecraft.hitResult.getLocation()));
                }
                int y = ((graphics.guiHeight() / 2) - 7) + 16;
                int x = (graphics.guiWidth() / 2) - 8;
                if (renderMaxAttackIndicator) {
                    graphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE, x, y, 16, 16);
                } else if (attackStrengthScale < 1.0f) {
                    int progress = (int) (attackStrengthScale * 17.0f);
                    graphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, x, y, 16, 4);
                    graphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, x, y, progress, 4);
                }
            }
        }
    }

    private boolean canRenderCrosshairForSpectator(final HitResult hitResult) {
        if (hitResult == null) {
            return false;
        }
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult) hitResult).getEntity() instanceof MenuProvider;
        }
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult) hitResult;
            BlockPos pos = blockHitResult.getBlockPos();
            Level level = this.minecraft.level;
            BlockState state = level.getBlockState(pos);
            return state.showAsInteractableInSpectatorMode(level, pos, blockHitResult);
        }
        return false;
    }

    private void extractEffects(final GuiGraphicsExtractor graphics) {
        int x;
        Collection<MobEffectInstance> activeEffects = this.minecraft.player.getActiveEffects();
        if (activeEffects.isEmpty()) {
            return;
        }
        if (this.minecraft.gui.screen() != null && this.minecraft.gui.screen().showsActiveEffects()) {
            return;
        }
        int beneficialCount = 0;
        int harmfulCount = 0;
        for (MobEffectInstance instance : Ordering.natural().reverse().sortedCopy(activeEffects)) {
            Holder<MobEffect> effect = instance.getEffect();
            if (instance.showIcon()) {
                int x2 = graphics.guiWidth();
                int y = 1;
                if (this.minecraft.isDemo()) {
                    y = 1 + 15;
                }
                if (effect.value().isBeneficial()) {
                    beneficialCount++;
                    x = x2 - (25 * beneficialCount);
                } else {
                    harmfulCount++;
                    x = x2 - (25 * harmfulCount);
                    y += 26;
                }
                float alpha = 1.0f;
                if (instance.isAmbient()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, EFFECT_BACKGROUND_AMBIENT_SPRITE, x, y, 24, 24);
                } else {
                    graphics.blitSprite(GuiPipeline.TEXTURED, EFFECT_BACKGROUND_SPRITE, x, y, 24, 24);
                    if (instance.endsWithin(200)) {
                        int remainingDuration = instance.getDuration();
                        int usedSeconds = 10 - (remainingDuration / 20);
                        alpha = Math.clamp(Math.clamp(((remainingDuration / 10.0f) / 5.0f) * 0.5f, 0.0f, 0.5f) + (Mth.cos((remainingDuration * 3.1415927f) / 5.0f) * Math.clamp((usedSeconds / 10.0f) * 0.25f, 0.0f, 0.25f)), 0.0f, 1.0f);
                    }
                }
                graphics.blitSprite(GuiPipeline.TEXTURED, getMobEffectSprite(effect), x + 3, y + 3, 18, 18, ARGB.white(alpha));
            }
        }
    }

    public static Identifier getMobEffectSprite(final Holder<MobEffect> effect) {
        return (Identifier) effect.unwrapKey().map((v0) -> {
            return v0.identifier();
        }).map(id -> {
            return id.withPrefix("mob_effect/");
        }).orElseGet(MissingTextureAtlasSprite::getLocation);
    }

    private void extractHotbarAndDecorations(final GuiGraphicsExtractor graphics) {
        if (this.minecraft.gameMode.canHurtPlayer()) {
            extractPlayerHealth(graphics);
        }
        extractVehicleHealth(graphics);
        ContextualInfo nextContextualInfo = nextContextualInfoState();
        if (nextContextualInfo != this.contextualInfoBar.getFirst()) {
            this.contextualInfoBar = Pair.of(nextContextualInfo, this.contextualInfoBars.get(nextContextualInfo).get());
        }
        ((ContextualBar) this.contextualInfoBar.getSecond()).extractBackground(graphics);
        if (this.minecraft.gameMode.hasExperience() && this.minecraft.player.experienceLevel > 0) {
            ContextualBar.extractExperienceLevel(graphics, this.minecraft.font, this.minecraft.player.experienceLevel);
        }
        ((ContextualBar) this.contextualInfoBar.getSecond()).extractRenderState(graphics);
        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.extractRenderState(graphics);
            return;
        }
        extractItemHotbar(graphics);
        extractSelectedItemName(graphics);
    }

    private void extractItemHotbar(final GuiGraphicsExtractor graphics) {
        Player player = getCameraPlayer();
        if (player == null) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        HumanoidArm offhandArm = player.getMainArm().getOpposite();
        int screenCenter = graphics.guiWidth() / 2;
        graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_SPRITE, screenCenter - 91, graphics.guiHeight() - 22, ContextualBar.WIDTH, 22);
        graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_SELECTION_SPRITE, ((screenCenter - 91) - 1) + (player.getInventory().getSelectedSlot() * 20), (graphics.guiHeight() - 22) - 1, 24, 23);
        if (!offhand.isEmpty()) {
            if (offhandArm == HumanoidArm.LEFT) {
                graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, (screenCenter - 91) - 29, graphics.guiHeight() - 23, 29, 24);
            } else {
                graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, screenCenter + 91, graphics.guiHeight() - 23, 29, 24);
            }
        }
        int seed = 1;
        for (int i = 0; i < 9; i++) {
            int x = (screenCenter - 90) + (i * 20) + 2;
            int i2 = seed;
            seed++;
            extractSlot(graphics, x, (graphics.guiHeight() - 16) - 3, player, player.getInventory().getItem(i), i2);
        }
        if (!offhand.isEmpty()) {
            int y = (graphics.guiHeight() - 16) - 3;
            if (offhandArm == HumanoidArm.LEFT) {
                int i3 = seed;
                int i4 = seed + 1;
                extractSlot(graphics, (screenCenter - 91) - 26, y, player, offhand, i3);
            } else {
                int i5 = seed;
                int i6 = seed + 1;
                extractSlot(graphics, screenCenter + 91 + 10, y, player, offhand, i5);
            }
        }
        if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
            float attackStrengthScale = this.minecraft.player.getAttackStrengthScale(0.0f);
            if (attackStrengthScale < 1.0f) {
                int y2 = graphics.guiHeight() - 20;
                int x2 = screenCenter + 91 + 6;
                if (offhandArm == HumanoidArm.RIGHT) {
                    x2 = (screenCenter - 91) - 22;
                }
                int progress = (int) (attackStrengthScale * 19.0f);
                graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE, x2, y2, 18, 18);
                graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE, 18, 18, 0, 18 - progress, x2, (y2 + 18) - progress, 18, progress);
            }
        }
    }

    private void extractSelectedItemName(final GuiGraphicsExtractor graphics) {
        if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
            MutableComponent str = Component.empty().append(this.lastToolHighlight.getHoverName()).withStyle(this.lastToolHighlight.getRarity().color());
            if (this.lastToolHighlight.has(DataComponents.CUSTOM_NAME)) {
                str.withStyle(ChatFormatting.ITALIC);
            }
            int strWidth = getFont().width(str);
            int x = (graphics.guiWidth() - strWidth) / 2;
            int y = graphics.guiHeight() - 59;
            if (!this.minecraft.gameMode.canHurtPlayer()) {
                y += 14;
            }
            int alpha = (int) ((this.toolHighlightTimer * 256.0f) / 10.0f);
            if (alpha > 255) {
                alpha = 255;
            }
            if (alpha > 0) {
                graphics.textWithBackdrop(getFont(), str, x, y, strWidth, ARGB.white(alpha));
            }
        }
    }

    private void extractDemoOverlay(final GuiGraphicsExtractor graphics) {
        Component msg;
        if (!this.minecraft.isDemo()) {
            return;
        }
        Profiler.get().push("demo");
        graphics.nextStratum();
        if (this.minecraft.level.getGameTime() >= 120500) {
            msg = DEMO_EXPIRED_TEXT;
        } else {
            msg = Component.translatable("demo.remainingTime", StringUtil.formatTickDuration((int) (120500 - this.minecraft.level.getGameTime()), this.minecraft.level.tickRateManager().tickrate()));
        }
        int width = getFont().width(msg);
        int textX = (graphics.guiWidth() - width) - 10;
        graphics.textWithBackdrop(getFont(), msg, textX, 5, width, -1);
        Profiler.get().pop();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.gui.Hud$1DisplayEntry  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/Hud$1DisplayEntry.class */
    public static final class C1DisplayEntry extends Record {
        private final Component name;
        private final Component score;
        private final int scoreWidth;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.Hud.1DisplayEntry.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.Hud.C1DisplayEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.Hud.1DisplayEntry.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.Hud.C1DisplayEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.Hud.1DisplayEntry.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.Hud.C1DisplayEntry.equals(java.lang.Object):boolean");
        }

        C1DisplayEntry(Component name, Component score, int scoreWidth) {
            this.name = name;
            this.score = score;
            this.scoreWidth = scoreWidth;
        }

        public Component name() {
            return this.name;
        }

        public Component score() {
            return this.score;
        }

        public int scoreWidth() {
            return this.scoreWidth;
        }
    }

    private void displayScoreboardSidebar(final GuiGraphicsExtractor graphics, final Objective objective) {
        Scoreboard scoreboard = objective.getScoreboard();
        NumberFormat objectiveScoreFormat = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
        C1DisplayEntry[] entriesToDisplay = (C1DisplayEntry[]) scoreboard.listPlayerScores(objective).stream().filter(input -> {
            return !input.isHidden();
        }).sorted(SCORE_DISPLAY_ORDER).limit(15L).map(score -> {
            PlayerTeam team = scoreboard.getPlayersTeam(score.owner());
            Component ownerName = score.ownerName();
            Component name = PlayerTeam.formatNameForTeam(team, ownerName);
            Component scoreString = score.formatValue(objectiveScoreFormat);
            int scoreWidth = getFont().width(scoreString);
            return new C1DisplayEntry(name, scoreString, scoreWidth);
        }).toArray(x$0 -> {
            return new C1DisplayEntry[x$0];
        });
        Component objectiveDisplayName = objective.getDisplayName();
        int objectiveDisplayNameWidth = getFont().width(objectiveDisplayName);
        int biggestWidth = objectiveDisplayNameWidth;
        int spacerWidth = getFont().width(SPACER);
        for (C1DisplayEntry entry : entriesToDisplay) {
            biggestWidth = Math.max(biggestWidth, getFont().width(entry.name) + (entry.scoreWidth > 0 ? spacerWidth + entry.scoreWidth : 0));
        }
        int width = biggestWidth;
        int entriesCount = entriesToDisplay.length;
        Objects.requireNonNull(getFont());
        int height = entriesCount * 9;
        int bottom = (graphics.guiHeight() / 2) + (height / 3);
        int left = (graphics.guiWidth() - width) - 3;
        int right = (graphics.guiWidth() - 3) + 2;
        int backgroundColor = this.minecraft.options.getBackgroundColor(0.3f);
        int headerBackgroundColor = this.minecraft.options.getBackgroundColor(0.4f);
        Objects.requireNonNull(getFont());
        int headerY = bottom - (entriesCount * 9);
        Objects.requireNonNull(getFont());
        graphics.fill(left - 2, (headerY - 9) - 1, right, headerY - 1, headerBackgroundColor);
        graphics.fill(left - 2, headerY - 1, right, bottom, backgroundColor);
        Objects.requireNonNull(getFont());
        graphics.text(getFont(), objectiveDisplayName, (left + (width / 2)) - (objectiveDisplayNameWidth / 2), headerY - 9, -1, false);
        for (int i = 0; i < entriesCount; i++) {
            C1DisplayEntry e = entriesToDisplay[i];
            Objects.requireNonNull(getFont());
            int y = bottom - ((entriesCount - i) * 9);
            graphics.text(getFont(), e.name, left, y, -1, false);
            graphics.text(getFont(), e.score, right - e.scoreWidth, y, -1, false);
        }
    }

    private Player getCameraPlayer() {
        Entity cameraEntity = this.minecraft.getCameraEntity();
        if (cameraEntity instanceof Player) {
            Player player = (Player) cameraEntity;
            return player;
        }
        return null;
    }

    private LivingEntity getPlayerVehicleWithHealth() {
        Entity vehicle;
        Player player = getCameraPlayer();
        if (player != null && (vehicle = player.getVehicle()) != null && (vehicle instanceof LivingEntity)) {
            LivingEntity livingEntity = (LivingEntity) vehicle;
            return livingEntity;
        }
        return null;
    }

    private int getVehicleMaxHearts(final LivingEntity vehicle) {
        if (vehicle == null || !vehicle.showVehicleHealth()) {
            return 0;
        }
        float maxVehicleHealth = vehicle.getMaxHealth();
        int hearts = ((int) (maxVehicleHealth + 0.5f)) / 2;
        if (hearts > 30) {
            hearts = 30;
        }
        return hearts;
    }

    private int getVisibleVehicleHeartRows(final int hearts) {
        return (int) Math.ceil(hearts / 10.0d);
    }

    private void extractPlayerHealth(final GuiGraphicsExtractor graphics) {
        Player player = getCameraPlayer();
        if (player == null) {
            return;
        }
        int currentHealth = Mth.ceil(player.getHealth());
        boolean blink = this.healthBlinkTime > ((long) this.tickCount) && ((this.healthBlinkTime - ((long) this.tickCount)) / 3) % 2 == 1;
        int oldHealth = this.displayHealth;
        this.healthExtractionRandom.setSeed(this.tickCount * 312871);
        int xLeft = (graphics.guiWidth() / 2) - 91;
        int xRight = (graphics.guiWidth() / 2) + 91;
        int yLineBase = graphics.guiHeight() - 39;
        float maxHealth = Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH), Math.max(oldHealth, currentHealth));
        int totalAbsorption = Mth.ceil(player.getAbsorptionAmount());
        int numHealthRows = Mth.ceil(((maxHealth + totalAbsorption) / 2.0f) / 10.0f);
        int healthRowHeight = Math.max(10 - (numHealthRows - 2), 3);
        int yLineAir = yLineBase - 10;
        int heartOffsetIndex = -1;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            heartOffsetIndex = this.tickCount % Mth.ceil(maxHealth + 5.0f);
        }
        Profiler.get().push("armor");
        extractArmor(graphics, player, yLineBase, numHealthRows, healthRowHeight, xLeft);
        Profiler.get().popPush("health");
        extractHearts(graphics, player, xLeft, yLineBase, healthRowHeight, heartOffsetIndex, maxHealth, currentHealth, oldHealth, totalAbsorption, blink);
        LivingEntity vehicleWithHearts = getPlayerVehicleWithHealth();
        int vehicleHearts = getVehicleMaxHearts(vehicleWithHearts);
        if (vehicleHearts == 0) {
            Profiler.get().popPush("food");
            extractFood(graphics, player, yLineBase, xRight);
            yLineAir -= 10;
        }
        Profiler.get().popPush("air");
        extractAirBubbles(graphics, player, vehicleHearts, yLineAir, xRight);
        Profiler.get().pop();
    }

    private static void extractArmor(final GuiGraphicsExtractor graphics, final Player player, final int yLineBase, final int numHealthRows, final int healthRowHeight, final int xLeft) {
        int armor = player.getArmorValue();
        if (armor <= 0) {
            return;
        }
        int yLineArmor = (yLineBase - ((numHealthRows - 1) * healthRowHeight)) - 10;
        for (int i = 0; i < 10; i++) {
            int xo = xLeft + (i * 8);
            if ((i * 2) + 1 < armor) {
                graphics.blitSprite(GuiPipeline.TEXTURED, ARMOR_FULL_SPRITE, xo, yLineArmor, 9, 9);
            }
            if ((i * 2) + 1 == armor) {
                graphics.blitSprite(GuiPipeline.TEXTURED, ARMOR_HALF_SPRITE, xo, yLineArmor, 9, 9);
            }
            if ((i * 2) + 1 > armor) {
                graphics.blitSprite(GuiPipeline.TEXTURED, ARMOR_EMPTY_SPRITE, xo, yLineArmor, 9, 9);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/Hud$HeartType.class */
    public enum HeartType {
        CONTAINER(Identifier.withDefaultNamespace("hud/heart/container"), Identifier.withDefaultNamespace("hud/heart/container_blinking"), Identifier.withDefaultNamespace("hud/heart/container"), Identifier.withDefaultNamespace("hud/heart/container_blinking"), Identifier.withDefaultNamespace("hud/heart/container_hardcore"), Identifier.withDefaultNamespace("hud/heart/container_hardcore_blinking"), Identifier.withDefaultNamespace("hud/heart/container_hardcore"), Identifier.withDefaultNamespace("hud/heart/container_hardcore_blinking")),
        NORMAL(Identifier.withDefaultNamespace("hud/heart/full"), Identifier.withDefaultNamespace("hud/heart/full_blinking"), Identifier.withDefaultNamespace("hud/heart/half"), Identifier.withDefaultNamespace("hud/heart/half_blinking"), Identifier.withDefaultNamespace("hud/heart/hardcore_full"), Identifier.withDefaultNamespace("hud/heart/hardcore_full_blinking"), Identifier.withDefaultNamespace("hud/heart/hardcore_half"), Identifier.withDefaultNamespace("hud/heart/hardcore_half_blinking")),
        POISONED(Identifier.withDefaultNamespace("hud/heart/poisoned_full"), Identifier.withDefaultNamespace("hud/heart/poisoned_full_blinking"), Identifier.withDefaultNamespace("hud/heart/poisoned_half"), Identifier.withDefaultNamespace("hud/heart/poisoned_half_blinking"), Identifier.withDefaultNamespace("hud/heart/poisoned_hardcore_full"), Identifier.withDefaultNamespace("hud/heart/poisoned_hardcore_full_blinking"), Identifier.withDefaultNamespace("hud/heart/poisoned_hardcore_half"), Identifier.withDefaultNamespace("hud/heart/poisoned_hardcore_half_blinking")),
        WITHERED(Identifier.withDefaultNamespace("hud/heart/withered_full"), Identifier.withDefaultNamespace("hud/heart/withered_full_blinking"), Identifier.withDefaultNamespace("hud/heart/withered_half"), Identifier.withDefaultNamespace("hud/heart/withered_half_blinking"), Identifier.withDefaultNamespace("hud/heart/withered_hardcore_full"), Identifier.withDefaultNamespace("hud/heart/withered_hardcore_full_blinking"), Identifier.withDefaultNamespace("hud/heart/withered_hardcore_half"), Identifier.withDefaultNamespace("hud/heart/withered_hardcore_half_blinking")),
        ABSORBING(Identifier.withDefaultNamespace("hud/heart/absorbing_full"), Identifier.withDefaultNamespace("hud/heart/absorbing_full_blinking"), Identifier.withDefaultNamespace("hud/heart/absorbing_half"), Identifier.withDefaultNamespace("hud/heart/absorbing_half_blinking"), Identifier.withDefaultNamespace("hud/heart/absorbing_hardcore_full"), Identifier.withDefaultNamespace("hud/heart/absorbing_hardcore_full_blinking"), Identifier.withDefaultNamespace("hud/heart/absorbing_hardcore_half"), Identifier.withDefaultNamespace("hud/heart/absorbing_hardcore_half_blinking")),
        FROZEN(Identifier.withDefaultNamespace("hud/heart/frozen_full"), Identifier.withDefaultNamespace("hud/heart/frozen_full_blinking"), Identifier.withDefaultNamespace("hud/heart/frozen_half"), Identifier.withDefaultNamespace("hud/heart/frozen_half_blinking"), Identifier.withDefaultNamespace("hud/heart/frozen_hardcore_full"), Identifier.withDefaultNamespace("hud/heart/frozen_hardcore_full_blinking"), Identifier.withDefaultNamespace("hud/heart/frozen_hardcore_half"), Identifier.withDefaultNamespace("hud/heart/frozen_hardcore_half_blinking"));
        
        private final Identifier full;
        private final Identifier fullBlinking;
        private final Identifier half;
        private final Identifier halfBlinking;
        private final Identifier hardcoreFull;
        private final Identifier hardcoreFullBlinking;
        private final Identifier hardcoreHalf;
        private final Identifier hardcoreHalfBlinking;

        HeartType(final Identifier full, final Identifier fullBlinking, final Identifier half, final Identifier halfBlinking, final Identifier hardcoreFull, final Identifier hardcoreFullBlinking, final Identifier hardcoreHalf, final Identifier hardcoreHalfBlinking) {
            this.full = full;
            this.fullBlinking = fullBlinking;
            this.half = half;
            this.halfBlinking = halfBlinking;
            this.hardcoreFull = hardcoreFull;
            this.hardcoreFullBlinking = hardcoreFullBlinking;
            this.hardcoreHalf = hardcoreHalf;
            this.hardcoreHalfBlinking = hardcoreHalfBlinking;
        }

        public Identifier getSprite(final boolean isHardcore, final boolean isHalf, final boolean isBlink) {
            return !isHardcore ? isHalf ? isBlink ? this.halfBlinking : this.half : isBlink ? this.fullBlinking : this.full : isHalf ? isBlink ? this.hardcoreHalfBlinking : this.hardcoreHalf : isBlink ? this.hardcoreFullBlinking : this.hardcoreFull;
        }

        private static HeartType forPlayer(final Player player) {
            HeartType type;
            if (player.hasEffect(MobEffects.POISON)) {
                type = POISONED;
            } else if (player.hasEffect(MobEffects.WITHER)) {
                type = WITHERED;
            } else if (player.isFullyFrozen()) {
                type = FROZEN;
            } else {
                type = NORMAL;
            }
            return type;
        }
    }

    private void extractHearts(final GuiGraphicsExtractor graphics, final Player player, final int xLeft, final int yLineBase, final int healthRowHeight, final int heartOffsetIndex, final float maxHealth, final int currentHealth, final int oldHealth, final int absorption, final boolean blink) {
        int absorptionHalves;
        HeartType type = HeartType.forPlayer(player);
        boolean isHardcore = player.level().getLevelData().isHardcore();
        int healthContainerCount = Mth.ceil(maxHealth / 2.0d);
        int absorptionContainerCount = Mth.ceil(absorption / 2.0d);
        int maxHealthHalvesCount = healthContainerCount * 2;
        int containerIndex = (healthContainerCount + absorptionContainerCount) - 1;
        while (containerIndex >= 0) {
            int row = containerIndex / 10;
            int column = containerIndex % 10;
            int xo = xLeft + (column * 8);
            int yo = yLineBase - (row * healthRowHeight);
            if (currentHealth + absorption <= 4) {
                yo += this.healthExtractionRandom.nextInt(2);
            }
            if (containerIndex < healthContainerCount && containerIndex == heartOffsetIndex) {
                yo -= 2;
            }
            extractHeart(graphics, HeartType.CONTAINER, xo, yo, isHardcore, blink, false);
            int halves = containerIndex * 2;
            boolean isAbsorptionHeart = containerIndex >= healthContainerCount;
            if (isAbsorptionHeart && (absorptionHalves = halves - maxHealthHalvesCount) < absorption) {
                boolean halfHeart = absorptionHalves + 1 == absorption;
                extractHeart(graphics, type == HeartType.WITHERED ? type : HeartType.ABSORBING, xo, yo, isHardcore, false, halfHeart);
            }
            if (blink && halves < oldHealth) {
                boolean halfHeart2 = halves + 1 == oldHealth;
                extractHeart(graphics, type, xo, yo, isHardcore, true, halfHeart2);
            }
            if (halves < currentHealth) {
                boolean halfHeart3 = halves + 1 == currentHealth;
                extractHeart(graphics, type, xo, yo, isHardcore, false, halfHeart3);
            }
            containerIndex--;
        }
    }

    private void extractHeart(final GuiGraphicsExtractor graphics, final HeartType type, final int xo, final int yo, final boolean isHardcore, final boolean blinks, final boolean half) {
        graphics.blitSprite(GuiPipeline.TEXTURED, type.getSprite(isHardcore, half, blinks), xo, yo, 9, 9);
    }

    private void extractAirBubbles(final GuiGraphicsExtractor graphics, final Player player, final int vehicleHearts, int yLineAir, final int xRight) {
        int maxAirSupplyTicks = player.getMaxAirSupply();
        int currentAirSupplyTicks = Math.clamp(player.getAirSupply(), 0, maxAirSupplyTicks);
        boolean isUnderWater = player.isEyeInFluid(FluidTags.WATER);
        if (isUnderWater || currentAirSupplyTicks < maxAirSupplyTicks) {
            int yLineAir2 = getAirBubbleYLine(vehicleHearts, yLineAir);
            int fullAirBubbles = getCurrentAirSupplyBubble(currentAirSupplyTicks, maxAirSupplyTicks, -2);
            int poppingAirBubblePosition = getCurrentAirSupplyBubble(currentAirSupplyTicks, maxAirSupplyTicks, 0);
            int emptyAirBubbles = 10 - getCurrentAirSupplyBubble(currentAirSupplyTicks, maxAirSupplyTicks, getEmptyBubbleDelayDuration(currentAirSupplyTicks, isUnderWater));
            boolean isPoppingBubble = fullAirBubbles != poppingAirBubblePosition;
            if (!isUnderWater) {
                this.lastBubblePopSoundPlayed = 0;
            }
            for (int airBubble = 1; airBubble <= 10; airBubble++) {
                int airBubbleXPos = (xRight - ((airBubble - 1) * 8)) - 9;
                if (airBubble <= fullAirBubbles) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, AIR_SPRITE, airBubbleXPos, yLineAir2, 9, 9);
                } else if (isPoppingBubble && airBubble == poppingAirBubblePosition && isUnderWater) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, AIR_POPPING_SPRITE, airBubbleXPos, yLineAir2, 9, 9);
                    playAirBubblePoppedSound(airBubble, player, emptyAirBubbles);
                } else if (airBubble > 10 - emptyAirBubbles) {
                    int wobbleYOffset = (emptyAirBubbles == 10 && this.tickCount % 2 == 0) ? this.healthExtractionRandom.nextInt(2) : 0;
                    graphics.blitSprite(GuiPipeline.TEXTURED, AIR_EMPTY_SPRITE, airBubbleXPos, yLineAir2 + wobbleYOffset, 9, 9);
                }
            }
        }
    }

    private int getAirBubbleYLine(final int vehicleHearts, int yLineAir) {
        int rowOffset = getVisibleVehicleHeartRows(vehicleHearts) - 1;
        return yLineAir - (rowOffset * 10);
    }

    private static int getCurrentAirSupplyBubble(final int currentAirSupplyTicks, final int maxAirSupplyTicks, final int tickOffset) {
        return Mth.ceil(((currentAirSupplyTicks + tickOffset) * 10) / maxAirSupplyTicks);
    }

    private static int getEmptyBubbleDelayDuration(final int currentAirSupplyTicks, final boolean isUnderWater) {
        return (currentAirSupplyTicks == 0 || !isUnderWater) ? 0 : 1;
    }

    private void playAirBubblePoppedSound(final int bubble, final Player player, final int emptyAirBubbles) {
        if (this.lastBubblePopSoundPlayed != bubble) {
            float soundVolume = 0.5f + (0.1f * Math.max(0, (emptyAirBubbles - 3) + 1));
            float soundPitch = 1.0f + (0.1f * Math.max(0, (emptyAirBubbles - 5) + 1));
            player.playSound(SoundEvents.HUD_BUBBLE_POP, soundVolume, soundPitch);
            this.lastBubblePopSoundPlayed = bubble;
        }
    }

    private void extractFood(final GuiGraphicsExtractor graphics, final Player player, final int yLineBase, final int xRight) {
        Identifier empty;
        Identifier half;
        Identifier full;
        FoodData foodData = player.getFoodData();
        int food = foodData.getFoodLevel();
        for (int i = 0; i < 10; i++) {
            int yo = yLineBase;
            if (player.hasEffect(MobEffects.HUNGER)) {
                empty = FOOD_EMPTY_HUNGER_SPRITE;
                half = FOOD_HALF_HUNGER_SPRITE;
                full = FOOD_FULL_HUNGER_SPRITE;
            } else {
                empty = FOOD_EMPTY_SPRITE;
                half = FOOD_HALF_SPRITE;
                full = FOOD_FULL_SPRITE;
            }
            if (player.getFoodData().getSaturationLevel() <= 0.0f && this.tickCount % ((food * 3) + 1) == 0) {
                yo += this.healthExtractionRandom.nextInt(3) - 1;
            }
            int xo = (xRight - (i * 8)) - 9;
            graphics.blitSprite(GuiPipeline.TEXTURED, empty, xo, yo, 9, 9);
            if ((i * 2) + 1 < food) {
                graphics.blitSprite(GuiPipeline.TEXTURED, full, xo, yo, 9, 9);
            }
            if ((i * 2) + 1 == food) {
                graphics.blitSprite(GuiPipeline.TEXTURED, half, xo, yo, 9, 9);
            }
        }
    }

    private void extractVehicleHealth(final GuiGraphicsExtractor graphics) {
        LivingEntity vehicleWithHearts = getPlayerVehicleWithHealth();
        if (vehicleWithHearts == null) {
            return;
        }
        int hearts = getVehicleMaxHearts(vehicleWithHearts);
        if (hearts == 0) {
            return;
        }
        int currentHealth = (int) Math.ceil(vehicleWithHearts.getHealth());
        Profiler.get().popPush("mountHealth");
        int yLine1 = graphics.guiHeight() - 39;
        int xRight = (graphics.guiWidth() / 2) + 91;
        int yo = yLine1;
        int baseHealth = 0;
        while (hearts > 0) {
            int rowHearts = Math.min(hearts, 10);
            hearts -= rowHearts;
            for (int i = 0; i < rowHearts; i++) {
                int xo = (xRight - (i * 8)) - 9;
                graphics.blitSprite(GuiPipeline.TEXTURED, HEART_VEHICLE_CONTAINER_SPRITE, xo, yo, 9, 9);
                if ((i * 2) + 1 + baseHealth < currentHealth) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, HEART_VEHICLE_FULL_SPRITE, xo, yo, 9, 9);
                }
                if ((i * 2) + 1 + baseHealth == currentHealth) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, HEART_VEHICLE_HALF_SPRITE, xo, yo, 9, 9);
                }
            }
            yo -= 10;
            baseHealth += 20;
        }
    }

    private void extractTextureOverlay(final GuiGraphicsExtractor graphics, final Identifier texture, final float alpha) {
        int color = ARGB.white(alpha);
        graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0, 0.0f, 0.0f, graphics.guiWidth(), graphics.guiHeight(), graphics.guiWidth(), graphics.guiHeight(), color);
    }

    private void extractSpyglassOverlay(final GuiGraphicsExtractor graphics, final float scale) {
        float srcWidth = Math.min(graphics.guiWidth(), graphics.guiHeight());
        float ratio = Math.min(graphics.guiWidth() / srcWidth, graphics.guiHeight() / srcWidth) * scale;
        int width = Mth.floor(srcWidth * ratio);
        int height = Mth.floor(srcWidth * ratio);
        int left = (graphics.guiWidth() - width) / 2;
        int top = (graphics.guiHeight() - height) / 2;
        int right = left + width;
        int bottom = top + height;
        graphics.blit(GuiPipeline.TEXTURED, SPYGLASS_SCOPE_LOCATION, left, top, 0.0f, 0.0f, width, height, width, height);
        graphics.fill(GuiPipeline.DEFAULT, 0, bottom, graphics.guiWidth(), graphics.guiHeight(), -16777216);
        graphics.fill(GuiPipeline.DEFAULT, 0, 0, graphics.guiWidth(), top, -16777216);
        graphics.fill(GuiPipeline.DEFAULT, 0, top, left, bottom, -16777216);
        graphics.fill(GuiPipeline.DEFAULT, right, top, graphics.guiWidth(), bottom, -16777216);
    }

    private void updateVignetteBrightness(final Entity camera) {
        BlockPos blockPos = BlockPos.containing(camera.getX(), camera.getEyeY(), camera.getZ());
        float levelBrightness = Lightmap.getBrightness(camera.level().dimensionType(), camera.level().getMaxLocalRawBrightness(blockPos));
        float brightness = Math.clamp(1.0f - levelBrightness, 0.0f, 1.0f);
        this.vignetteBrightness += (brightness - this.vignetteBrightness) * 0.01f;
    }

    private void extractVignette(final GuiGraphicsExtractor graphics, final Entity camera) {
        int color;
        WorldBorder worldBorder = this.minecraft.level.getWorldBorder();
        float borderWarningStrength = 0.0f;
        if (camera != null) {
            float distToBorder = (float) worldBorder.getDistanceToBorder(camera);
            double movingBlocksThreshold = Math.min(worldBorder.getLerpSpeed() * worldBorder.getWarningTime(), Math.abs(worldBorder.getLerpTarget() - worldBorder.getSize()));
            double warningDistance = Math.max(worldBorder.getWarningBlocks(), movingBlocksThreshold);
            if (distToBorder < warningDistance) {
                borderWarningStrength = 1.0f - ((float) (distToBorder / warningDistance));
            }
        }
        float brightness = Math.clamp(this.vignetteBrightness, 0.0f, 1.0f);
        if (borderWarningStrength > 0.0f) {
            float borderWarningStrength2 = Math.clamp(borderWarningStrength, 0.0f, 1.0f);
            float red = brightness * (1.0f - borderWarningStrength2);
            float greenBlue = brightness + ((1.0f - brightness) * borderWarningStrength2);
            color = ARGB.colorFromFloat(1.0f, red, greenBlue, greenBlue);
        } else {
            color = ARGB.colorFromFloat(1.0f, brightness, brightness, brightness);
        }
        graphics.blit(GuiPipeline.VIGNETTE, VIGNETTE_LOCATION, 0, 0, 0.0f, 0.0f, graphics.guiWidth(), graphics.guiHeight(), graphics.guiWidth(), graphics.guiHeight(), color);
    }

    private void extractPortalOverlay(final GuiGraphicsExtractor graphics, float alpha) {
        if (alpha < 1.0f) {
            float alpha2 = alpha * alpha;
            alpha = (alpha2 * alpha2 * 0.8f) + 0.2f;
        }
        int color = ARGB.white(alpha);
        TextureAtlasSprite slot = this.minecraft.getModelManager().getBlockStateModelSet().getParticleMaterial(Blocks.NETHER_PORTAL.defaultBlockState()).sprite();
        graphics.blitSprite(GuiPipeline.TEXTURED, slot, 0, 0, graphics.guiWidth(), graphics.guiHeight(), color);
    }

    private void extractConfusionOverlay(final GuiGraphicsExtractor graphics, final float strength) {
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        graphics.pose().pushMatrix();
        float size = Mth.lerp(strength, 2.0f, 1.0f);
        graphics.pose().translate(screenWidth / 2.0f, screenHeight / 2.0f);
        graphics.pose().scale(size, size);
        graphics.pose().translate((-screenWidth) / 2.0f, (-screenHeight) / 2.0f);
        float red = 0.2f * strength;
        float green = 0.4f * strength;
        float blue = 0.2f * strength;
        graphics.blit(GuiPipeline.NAUSEA_OVERLAY, NAUSEA_LOCATION, 0, 0, 0.0f, 0.0f, screenWidth, screenHeight, screenWidth, screenHeight, ARGB.colorFromFloat(1.0f, red, green, blue));
        graphics.pose().popMatrix();
    }

    private void extractSlot(final GuiGraphicsExtractor graphics, final int x, final int y, final Player player, final ItemStack itemStack, final int seed) {
        if (itemStack.isEmpty()) {
            return;
        }
        float pop = itemStack.getPopTime() - graphics.deltaTracker().getGameTimeDeltaPartialTick(false);
        if (pop > 0.0f) {
            float squeeze = 1.0f + (pop / 5.0f);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 8, y + 12);
            graphics.pose().scale(1.0f / squeeze, (squeeze + 1.0f) / 2.0f);
            graphics.pose().translate(-(x + 8), -(y + 12));
        }
        graphics.item(player, itemStack, x, y, seed);
        if (pop > 0.0f) {
            graphics.pose().popMatrix();
        }
        graphics.itemDecorations(this.minecraft.font, itemStack, x, y);
    }

    public void tick(final boolean pause) {
        tickAutosaveIndicator();
        if (!pause) {
            tick();
        }
    }

    private void tick() {
        if (this.overlayMessageTime > 0) {
            this.overlayMessageTime--;
        }
        if (this.titleTime > 0) {
            this.titleTime--;
            if (this.titleTime <= 0) {
                this.title = null;
                this.subtitle = null;
            }
        }
        this.tickCount++;
        tickPlayerHealth();
        Entity camera = this.minecraft.getCameraEntity();
        if (camera != null) {
            updateVignetteBrightness(camera);
        }
        if (this.minecraft.player != null) {
            ItemStack selected = this.minecraft.player.getInventory().getSelectedItem();
            if (selected.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (this.lastToolHighlight.isEmpty() || !selected.is((ItemStack) this.lastToolHighlight.getItem()) || !selected.getHoverName().equals(this.lastToolHighlight.getHoverName())) {
                this.toolHighlightTimer = (int) (40.0d * this.minecraft.options.notificationDisplayTime().get().doubleValue());
            } else if (this.toolHighlightTimer > 0) {
                this.toolHighlightTimer--;
            }
            this.lastToolHighlight = selected;
        }
        this.chat.tick();
    }

    private void tickPlayerHealth() {
        Player player = getCameraPlayer();
        if (player == null) {
            return;
        }
        int currentHealth = Mth.ceil(player.getHealth());
        long timeMillis = Util.getMillis();
        if (currentHealth < this.lastHealth && player.damageCooldownTime > 0) {
            this.lastHealthTime = timeMillis;
            this.healthBlinkTime = this.tickCount + 20;
        } else if (currentHealth > this.lastHealth && player.damageCooldownTime > 0) {
            this.lastHealthTime = timeMillis;
            this.healthBlinkTime = this.tickCount + 10;
        }
        if (timeMillis - this.lastHealthTime > 1000) {
            this.displayHealth = currentHealth;
            this.lastHealthTime = timeMillis;
        }
        this.lastHealth = currentHealth;
    }

    private void tickAutosaveIndicator() {
        MinecraftServer server = this.minecraft.getSingleplayerServer();
        boolean isAutosaving = server != null && server.isCurrentlySaving();
        this.lastAutosaveIndicatorValue = this.autosaveIndicatorValue;
        this.autosaveIndicatorValue = Mth.lerp(0.2f, this.autosaveIndicatorValue, isAutosaving ? 1.0f : 0.0f);
    }

    public void setNowPlaying(final Component string) {
        Component message = Component.translatable("record.nowPlaying", string);
        setOverlayMessage(message, true);
        this.minecraft.getNarrator().saySystemNow(message);
    }

    public void setOverlayMessage(final Component string, final boolean animate) {
        this.overlayMessageString = string;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = animate;
    }

    public void setTimes(final int fadeInTime, final int stayTime, final int fadeOutTime) {
        if (fadeInTime >= 0) {
            this.titleFadeInTime = fadeInTime;
        }
        if (stayTime >= 0) {
            this.titleStayTime = stayTime;
        }
        if (fadeOutTime >= 0) {
            this.titleFadeOutTime = fadeOutTime;
        }
        if (this.titleTime > 0) {
            this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
        }
    }

    public void setSubtitle(final Component subtitle) {
        this.subtitle = subtitle;
    }

    public void setTitle(final Component title) {
        this.title = title;
        this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
    }

    public void clearTitles() {
        this.title = null;
        this.subtitle = null;
        this.titleTime = 0;
    }

    public ChatComponent getChat() {
        return this.chat;
    }

    public WaypointStyleManager getWaypointStyles() {
        return this.waypointStyles;
    }

    public int getGuiTicks() {
        return this.tickCount;
    }

    public Font getFont() {
        return this.minecraft.font;
    }

    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }

    public PlayerTabOverlay getTabList() {
        return this.tabList;
    }

    public void onDisconnected() {
        this.tabList.reset();
        this.bossOverlay.reset();
        this.minecraft.gui.toastManager().clear();
        this.debugOverlay.reset();
        this.chat.clearMessages(true);
        clearTitles();
        resetTitleTimes();
    }

    public BossHealthOverlay getBossOverlay() {
        return this.bossOverlay;
    }

    public DebugScreenOverlay getDebugOverlay() {
        return this.debugOverlay;
    }

    public void clearCache() {
        this.debugOverlay.clearChunkCache();
    }

    public void extractSavingIndicator(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker) {
        int alpha;
        if (this.minecraft.options.showAutosaveIndicator().get().booleanValue()) {
            if ((this.autosaveIndicatorValue > 0.0f || this.lastAutosaveIndicatorValue > 0.0f) && (alpha = Mth.floor(255.0f * Math.clamp(Mth.lerp(deltaTracker.getRealtimeDeltaTicks(), this.lastAutosaveIndicatorValue, this.autosaveIndicatorValue), 0.0f, 1.0f))) > 0) {
                Font font = getFont();
                int width = font.width(SAVING_TEXT);
                int color = ARGB.color(alpha, -1);
                int textX = (graphics.guiWidth() - width) - 5;
                int guiHeight = graphics.guiHeight();
                Objects.requireNonNull(font);
                int textY = (guiHeight - 9) - 5;
                graphics.nextStratum();
                graphics.textWithBackdrop(font, SAVING_TEXT, textX, textY, width, color);
            }
        }
    }

    private boolean willPrioritizeExperienceInfo() {
        return this.minecraft.player.experienceDisplayStartTick + 100 > this.minecraft.player.tickCount;
    }

    private boolean willPrioritizeJumpInfo() {
        return this.minecraft.player.getJumpRidingScale() > 0.0f || ((Integer) Optionull.mapOrDefault(this.minecraft.player.jumpableVehicle(), (v0) -> {
            return v0.getJumpCooldown();
        }, 0)).intValue() > 0;
    }

    private ContextualInfo nextContextualInfoState() {
        boolean canShowLocatorInfo = this.minecraft.player.connection.getWaypointManager().hasWaypoints();
        boolean canShowVehicleJumpInfo = this.minecraft.player.jumpableVehicle() != null;
        boolean canShowExperienceInfo = this.minecraft.gameMode.hasExperience();
        if (canShowLocatorInfo) {
            if (canShowVehicleJumpInfo && willPrioritizeJumpInfo()) {
                return ContextualInfo.JUMPABLE_VEHICLE;
            }
            if (canShowExperienceInfo && willPrioritizeExperienceInfo()) {
                return ContextualInfo.EXPERIENCE;
            }
            return ContextualInfo.LOCATOR;
        } else if (canShowVehicleJumpInfo) {
            return ContextualInfo.JUMPABLE_VEHICLE;
        } else {
            if (canShowExperienceInfo) {
                return ContextualInfo.EXPERIENCE;
            }
            return ContextualInfo.EMPTY;
        }
    }
}
