package net.minecraft.client;

import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.ClipboardManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugEnvironmentAttributeOptionsScreen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.commands.VersionCommand;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/KeyboardHandler.class */
public class KeyboardHandler {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int DEBUG_CRASH_TIME = 10000;
    private final Minecraft minecraft;
    private final ClipboardManager clipboardManager = new ClipboardManager();
    private long debugCrashKeyTime = -1;
    private long debugCrashKeyReportedTime = -1;
    private long debugCrashKeyReportedCount = -1;
    private boolean usedDebugKeyAsModifier;
    private PreeditEvent lastPreeditEvent;

    public KeyboardHandler(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private boolean handleChunkDebugKeys(final KeyEvent event) {
        switch (event.shortcutKey()) {
            case 101:
                if (this.minecraft.player == null) {
                    return false;
                }
                boolean chunkSectionPaths = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_PATHS);
                debugFeedback("SectionPath: " + (chunkSectionPaths ? "shown" : "hidden"));
                return true;
            case 102:
                boolean fogEnabled = FogRenderer.toggleFog();
                debugFeedbackEnabledStatus("Fog: ", fogEnabled);
                return true;
            case 103:
            case 104:
            case 105:
            case 106:
            case InputConstants.KEY_F16 /* 107 */:
            case 110:
            case InputConstants.KEY_F21 /* 112 */:
            case 113:
            case 114:
            case InputConstants.KEY_F24 /* 115 */:
            case 116:
            default:
                return false;
            case 108:
                this.minecraft.smartCull = !this.minecraft.smartCull;
                debugFeedbackEnabledStatus("SmartCull: ", this.minecraft.smartCull);
                return true;
            case 109:
                this.minecraft.multiDrawIndirect = !this.minecraft.multiDrawIndirect;
                debugFeedbackEnabledStatus("MultiDrawIndirect: ", this.minecraft.multiDrawIndirect);
                return true;
            case 111:
                if (this.minecraft.player == null) {
                    return false;
                }
                boolean renderOctree = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_OCTREE);
                debugFeedbackEnabledStatus("Frustum culling Octree: ", renderOctree);
                return true;
            case InputConstants.KEYCODE_U /* 117 */:
                if (event.hasShiftDown()) {
                    this.minecraft.gameRenderer.mainCamera().killFrustum();
                    debugFeedback("Killed frustum");
                } else {
                    this.minecraft.gameRenderer.mainCamera().captureFrustum();
                    debugFeedback("Captured frustum");
                }
                return true;
            case InputConstants.KEYCODE_V /* 118 */:
                if (this.minecraft.player == null) {
                    return false;
                }
                boolean sectionVisibility = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_SECTION_VISIBILITY);
                debugFeedbackEnabledStatus("SectionVisibility: ", sectionVisibility);
                return true;
            case InputConstants.KEYCODE_W /* 119 */:
                this.minecraft.wireframe = !this.minecraft.wireframe;
                if (this.minecraft.wireframe && !RenderSystem.isWireframeAvailable()) {
                    this.minecraft.wireframe = false;
                    debugFeedback("Unable to enable WireFrame");
                } else {
                    debugFeedbackEnabledStatus("WireFrame: ", this.minecraft.wireframe);
                }
                return true;
        }
    }

    private void debugFeedbackEnabledStatus(final String prefix, final boolean isEnabled) {
        debugFeedback(prefix + (isEnabled ? "enabled" : "disabled"));
    }

    private static Component decorateDebugComponent(final ChatFormatting formatting, final Component component) {
        return Component.empty().append(Component.translatable("debug.prefix").withStyle(formatting, ChatFormatting.BOLD)).append(CommonComponents.SPACE).append(component);
    }

    private void debugWarningComponent(final Component component) {
        this.minecraft.showDebugChat(decorateDebugComponent(ChatFormatting.RED, component));
    }

    private void debugFeedbackComponent(final Component component) {
        this.minecraft.showDebugChat(decorateDebugComponent(ChatFormatting.YELLOW, component));
    }

    private void debugFeedbackTranslated(final String pattern) {
        debugFeedbackComponent(Component.translatable(pattern));
    }

    private void debugFeedback(final String message) {
        debugFeedbackComponent(Component.literal(message));
    }

    private boolean handleDebugKeys(final KeyEvent event) {
        if (this.debugCrashKeyTime > 0 && this.debugCrashKeyTime < Util.getMillis() - 100) {
            return true;
        }
        if (SharedConstants.DEBUG_HOTKEYS && handleChunkDebugKeys(event)) {
            return true;
        }
        if (SharedConstants.DEBUG_FEATURE_COUNT) {
            switch (event.shortcutKey()) {
                case 108:
                    FeatureCountTracker.logCounts();
                    return true;
                case 114:
                    FeatureCountTracker.clearCounts();
                    return true;
            }
        }
        Options options = this.minecraft.options;
        boolean debugAction = false;
        if (options.keyDebugReloadChunk.matches(event)) {
            this.minecraft.levelExtractor.allChanged();
            debugFeedbackTranslated("debug.reload_chunks.message");
            debugAction = true;
        }
        if (options.keyDebugShowHitboxes.matches(event) && this.minecraft.player != null && !this.minecraft.showOnlyReducedInfo()) {
            boolean renderHitBoxes = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.ENTITY_HITBOXES);
            debugFeedbackTranslated(renderHitBoxes ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            debugAction = true;
        }
        if (options.keyDebugClearChat.matches(event)) {
            this.minecraft.gui.hud.getChat().clearMessages(false);
            debugAction = true;
        }
        if (options.keyDebugShowChunkBorders.matches(event) && this.minecraft.player != null && !this.minecraft.showOnlyReducedInfo()) {
            boolean displayChunkborder = this.minecraft.debugEntries.toggleStatus(DebugScreenEntries.CHUNK_BORDERS);
            debugFeedbackTranslated(displayChunkborder ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            debugAction = true;
        }
        if (options.keyDebugShowAdvancedTooltips.matches(event)) {
            options.advancedItemTooltips = !options.advancedItemTooltips;
            debugFeedbackTranslated(options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
            options.save();
            debugAction = true;
        }
        if (options.keyDebugCopyRecreateCommand.matches(event)) {
            if (this.minecraft.player != null && !this.minecraft.showOnlyReducedInfo()) {
                copyRecreateCommand(this.minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER), !event.hasShiftDown());
            }
            debugAction = true;
        }
        if (options.keyDebugSpectate.matches(event)) {
            if (this.minecraft.player == null || !GameModeCommand.PERMISSION_CHECK.check(this.minecraft.player.permissions())) {
                debugFeedbackTranslated("debug.creative_spectator.error");
            } else if (!this.minecraft.player.isSpectator()) {
                this.minecraft.player.connection.send(new ServerboundChangeGameModePacket(GameType.SPECTATOR));
            } else {
                GameType newGameType = (GameType) MoreObjects.firstNonNull(this.minecraft.gameMode.getPreviousPlayerMode(), GameType.CREATIVE);
                this.minecraft.player.connection.send(new ServerboundChangeGameModePacket(newGameType));
            }
            debugAction = true;
        }
        if (options.keyDebugSwitchGameMode.matches(event) && this.minecraft.level != null && this.minecraft.gui.screen() == null) {
            if (this.minecraft.canSwitchGameMode() && GameModeCommand.PERMISSION_CHECK.check(this.minecraft.player.permissions())) {
                this.minecraft.gui.setScreen(new GameModeSwitcherScreen());
            } else {
                debugFeedbackTranslated("debug.gamemodes.error");
            }
            debugAction = true;
        }
        if (options.keyDebugDebugOptions.matches(event)) {
            if (this.minecraft.gui.screen() instanceof DebugOptionsScreen) {
                this.minecraft.gui.screen().onClose();
            } else if (this.minecraft.canInterruptScreen()) {
                if (this.minecraft.gui.screen() != null) {
                    this.minecraft.gui.screen().onClose();
                }
                this.minecraft.gui.setScreen(new DebugOptionsScreen());
            }
            debugAction = true;
        }
        if (this.minecraft.canUseRestrictedDebugFeatures() && !this.minecraft.showOnlyReducedInfo() && options.keyDebugEnvironmentAttributeOptions.matches(event)) {
            if (this.minecraft.gui.screen() instanceof DebugEnvironmentAttributeOptionsScreen) {
                this.minecraft.gui.screen().onClose();
            } else if (this.minecraft.canInterruptScreen()) {
                this.minecraft.gui.setScreen(new DebugEnvironmentAttributeOptionsScreen(this.minecraft.gui.screen()));
            }
            debugAction = true;
        }
        if (options.keyDebugFocusPause.matches(event)) {
            options.pauseOnLostFocus = !options.pauseOnLostFocus;
            options.save();
            debugFeedbackTranslated(options.pauseOnLostFocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
            debugAction = true;
        }
        if (options.keyDebugDumpDynamicTextures.matches(event)) {
            Path gameDirectory = this.minecraft.gameDirectory.toPath().toAbsolutePath();
            Path debugTexturePath = TextureUtil.getDebugTexturePath(gameDirectory);
            this.minecraft.getTextureManager().dumpTextures(debugTexturePath);
            this.minecraft.getAtlasManager().dumpAllSprites(debugTexturePath);
            Component pathComponent = Component.literal(gameDirectory.relativize(debugTexturePath).toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(s -> {
                return s.withClickEvent(new ClickEvent.OpenFile(debugTexturePath));
            });
            debugFeedbackComponent(Component.translatable("debug.dump_dynamic_textures", pathComponent));
            debugAction = true;
        }
        if (options.keyDebugReloadResourcePacks.matches(event)) {
            debugFeedbackTranslated("debug.reload_resourcepacks.message");
            this.minecraft.reloadResourcePacks();
            debugAction = true;
        }
        if (options.keyDebugProfiling.matches(event)) {
            if (this.minecraft.debugClientMetricsStart(this::debugFeedbackComponent)) {
                debugFeedbackComponent(Component.translatable("debug.profiling.start", 10, options.keyDebugModifier.getTranslatedKeyMessage(), options.keyDebugProfiling.getTranslatedKeyMessage()));
            }
            debugAction = true;
        }
        if (options.keyDebugCopyLocation.matches(event) && this.minecraft.player != null && !this.minecraft.showOnlyReducedInfo()) {
            debugFeedbackTranslated("debug.copy_location.message");
            setClipboard(String.format(Locale.ROOT, "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f", this.minecraft.player.level().dimension().identifier(), Double.valueOf(this.minecraft.player.getX()), Double.valueOf(this.minecraft.player.getY()), Double.valueOf(this.minecraft.player.getZ()), Float.valueOf(this.minecraft.player.getYRot()), Float.valueOf(this.minecraft.player.getXRot())));
            debugAction = true;
        }
        if (options.keyDebugDumpVersion.matches(event)) {
            debugFeedbackTranslated("debug.version.header");
            Minecraft minecraft = this.minecraft;
            Objects.requireNonNull(minecraft);
            VersionCommand.dumpVersion(this::showDebugChat);
            debugAction = true;
        }
        if (options.keyDebugPofilingChart.matches(event)) {
            this.minecraft.getDebugOverlay().toggleProfilerChart();
            debugAction = true;
        }
        if (options.keyDebugFpsCharts.matches(event)) {
            this.minecraft.getDebugOverlay().toggleFpsCharts();
            debugAction = true;
        }
        if (options.keyDebugNetworkCharts.matches(event)) {
            this.minecraft.getDebugOverlay().toggleNetworkCharts();
            debugAction = true;
        }
        if (options.keyDebugLightmapTexture.matches(event)) {
            this.minecraft.getDebugOverlay().toggleLightmapTexture();
            debugAction = true;
        }
        if (options.keyDebugSwitchTranslucencyMode.matches(event)) {
            options.improvedTransparency().set(Boolean.valueOf(!this.minecraft.options.improvedTransparency().get().booleanValue()));
            options.save();
            debugFeedbackTranslated(options.improvedTransparency().get().booleanValue() ? "debug.improvedTransparency.on" : "debug.improvedTransparency.off");
            debugAction = true;
        }
        return debugAction;
    }

    private void copyRecreateCommand(final boolean addNbt, final boolean pullFromServer) {
        HitResult hitResult = this.minecraft.hitResult;
        if (hitResult == null) {
            return;
        }
        switch (hitResult.getType()) {
            case BLOCK:
                BlockPos blockPos = ((BlockHitResult) hitResult).getBlockPos();
                Level level = this.minecraft.player.level();
                BlockState state = level.getBlockState(blockPos);
                if (addNbt) {
                    if (pullFromServer) {
                        this.minecraft.player.connection.getDebugQueryHandler().queryBlockEntityTag(blockPos, tag -> {
                            copyCreateBlockCommand(state, blockPos, tag);
                            debugFeedbackTranslated("debug.inspect.server.block");
                        });
                        return;
                    }
                    BlockEntity blockEntity = level.getBlockEntity(blockPos);
                    CompoundTag tag2 = blockEntity != null ? blockEntity.saveWithoutMetadata(level.registryAccess()) : null;
                    copyCreateBlockCommand(state, blockPos, tag2);
                    debugFeedbackTranslated("debug.inspect.client.block");
                    return;
                }
                copyCreateBlockCommand(state, blockPos, null);
                debugFeedbackTranslated("debug.inspect.client.block");
                return;
            case ENTITY:
                Entity entity = ((EntityHitResult) hitResult).getEntity();
                Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
                if (addNbt) {
                    if (pullFromServer) {
                        this.minecraft.player.connection.getDebugQueryHandler().queryEntityTag(entity.getId(), tag3 -> {
                            copyCreateEntityCommand(id, entity.position(), tag3);
                            debugFeedbackTranslated("debug.inspect.server.entity");
                        });
                        return;
                    }
                    ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER);
                    try {
                        TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
                        entity.saveWithoutId(output);
                        copyCreateEntityCommand(id, entity.position(), output.buildResult());
                        reporter.close();
                        debugFeedbackTranslated("debug.inspect.client.entity");
                        return;
                    } catch (Throwable th) {
                        try {
                            reporter.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                }
                copyCreateEntityCommand(id, entity.position(), null);
                debugFeedbackTranslated("debug.inspect.client.entity");
                return;
            default:
                return;
        }
    }

    private void copyCreateBlockCommand(final BlockState state, final BlockPos blockPos, final CompoundTag entityTag) {
        StringBuilder description = new StringBuilder(BlockStateParser.serialize(state));
        if (entityTag != null) {
            description.append(entityTag);
        }
        String command = String.format(Locale.ROOT, "/setblock %d %d %d %s", Integer.valueOf(blockPos.getX()), Integer.valueOf(blockPos.getY()), Integer.valueOf(blockPos.getZ()), description);
        setClipboard(command);
    }

    private void copyCreateEntityCommand(final Identifier id, final Vec3 pos, final CompoundTag entityTag) {
        String command;
        if (entityTag != null) {
            entityTag.remove(Entity.TAG_UUID);
            entityTag.remove(Entity.TAG_POS);
            String snbt = NbtUtils.toPrettyComponent(entityTag).getString();
            command = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f %s", id, Double.valueOf(pos.x), Double.valueOf(pos.y), Double.valueOf(pos.z), snbt);
        } else {
            command = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f", id, Double.valueOf(pos.x), Double.valueOf(pos.y), Double.valueOf(pos.z));
        }
        setClipboard(command);
    }

    /* JADX WARN: Code restructure failed: missing block: B:120:0x0303, code lost:
        if (r0.showsPauseMenu() != false) goto L113;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x0150, code lost:
        if (r0.lastKeySelection <= (net.minecraft.util.Util.getMillis() - 20)) goto L46;
     */
    /* JADX WARN: Removed duplicated region for block: B:144:0x0374  */
    /* JADX WARN: Removed duplicated region for block: B:146:0x037b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void keyPress(final long r8, final int r10, final net.minecraft.client.input.KeyEvent r11) {
        /*
            Method dump skipped, instructions count: 1099
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.KeyboardHandler.keyPress(long, int, net.minecraft.client.input.KeyEvent):void");
    }

    public void charTyped(final long handle, final CharacterEvent event) {
        Screen screen;
        if (handle == 0 || handle != this.minecraft.getWindow().handle() || (screen = this.minecraft.gui.screen()) == null || this.minecraft.gui.overlay() != null) {
            return;
        }
        try {
            screen.charTyped(event);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "charTyped event handler");
            CrashReportCategory keyDetails = report.addCategory("Key");
            keyDetails.setDetail("Codepoint", Integer.valueOf(event.codepoint()));
            throw new ReportedException(report);
        }
    }

    public void textInput(final long handle, final String text) {
        textEditing(handle, null);
        text.codePoints().forEach(codepoint -> {
            charTyped(handle, new CharacterEvent(codepoint));
        });
    }

    public void textEditing(final long handle, final PreeditEvent event) {
        if (handle == 0 || handle != this.minecraft.getWindow().handle()) {
            return;
        }
        this.lastPreeditEvent = event;
        Screen screen = this.minecraft.gui.screen();
        if (screen == null || this.minecraft.gui.overlay() != null) {
            return;
        }
        submitPreeditEvent(screen, event);
    }

    public void resubmitLastPreeditEvent(final GuiEventListener screen) {
        submitPreeditEvent(screen, this.lastPreeditEvent);
    }

    public static void submitPreeditEvent(final GuiEventListener element, final PreeditEvent event) {
        try {
            element.preeditUpdated(event);
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "IME pre-edit event handler");
            CrashReportCategory keyDetails = report.addCategory("Event");
            keyDetails.setDetail("Contents", () -> {
                return String.valueOf(event);
            });
            throw new ReportedException(report);
        }
    }

    public String getClipboard() {
        return this.clipboardManager.getClipboard();
    }

    public void setClipboard(final String clipboard) {
        if (!clipboard.isEmpty()) {
            this.clipboardManager.setClipboard(clipboard);
        }
    }

    public void tick() {
        if (this.debugCrashKeyTime > 0) {
            long now = Util.getMillis();
            long remainingTime = 10000 - (now - this.debugCrashKeyTime);
            long reportedTime = now - this.debugCrashKeyReportedTime;
            if (remainingTime < 0) {
                if (this.minecraft.hasControlDown()) {
                    Blaze3D.youJustLostTheGame();
                }
                CrashReport report = new CrashReport("Manually triggered debug crash", new Throwable("Manually triggered debug crash"));
                CrashReportCategory manualCrashDetails = report.addCategory("Manual crash details");
                NativeModuleLister.addCrashSection(manualCrashDetails);
                throw new ReportedException(report);
            } else if (reportedTime >= 1000) {
                if (this.debugCrashKeyReportedCount == 0) {
                    debugFeedbackComponent(Component.translatable("debug.crash.message", this.minecraft.options.keyDebugModifier.getTranslatedKeyMessage(), this.minecraft.options.keyDebugCrash.getTranslatedKeyMessage()));
                } else {
                    debugWarningComponent(Component.translatable("debug.crash.warning", Integer.valueOf(Mth.ceil(((float) remainingTime) / 1000.0f))));
                }
                this.debugCrashKeyReportedTime = now;
                this.debugCrashKeyReportedCount++;
            }
        }
    }
}
