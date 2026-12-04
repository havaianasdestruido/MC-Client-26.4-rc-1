package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import com.mojang.authlib.services.ProfileActionType;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.authlib.services.signaling.MinecraftServicesSignalingService;
import com.mojang.blaze3d.TracyFrameCapture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.ClientShutdownWatchdog;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.blaze3d.platform.MonitorManager;
import com.mojang.blaze3d.platform.SDLEventHandler;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.TimerQuery;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.Section;
import com.mojang.jtracy.SectionCategory;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.api.device.GpuDebugOptions;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.Optionull;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.ResourceLoadStateTracker;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugEntrySystemSpecs;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.PresenceHandler;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.multiplayer.chat.ChatRestriction;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.LocalPlayerResolver;
import net.minecraft.client.profiling.ClientMetricsSamplersProvider;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.DryFoliageColorReloadListener;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.palette.PalettedTextureManager;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.KeybindResolver;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DialogTags;
import net.minecraft.util.DevUtil;
import net.minecraft.util.FileUtil;
import net.minecraft.util.FileZipper;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.ModCheck;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.TimeSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.ContinuousProfiler;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.ScoreHolder;
import org.apache.commons.io.FileUtils;
import org.lwjgl.sdl.SDLInit;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/Minecraft.class */
public class Minecraft extends ReentrantBlockableEventLoop<Runnable> implements WindowEventHandler {
    private static Minecraft instance;
    private static final int MAX_TICKS_PER_UPDATE = 10;
    public static final String UPDATE_DRIVERS_ADVICE = "Please make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions).";
    private final long canary;
    private final Path resourcePackDirectory;
    private final CompletableFuture<ProfileResult> profileFuture;
    private final TextureManager textureManager;
    private final ShaderManager shaderManager;
    private final DataFixer fixerUpper;
    private final MonitorManager monitorManager;
    private final Window window;
    private final GpuSurface windowSurface;
    private final SDLEventHandler sdlEventHandler;
    private final TextInputManager textInputManager;
    private final DeltaTracker.Timer deltaTracker;
    public final LevelExtractor levelExtractor;
    public final LevelRenderer levelRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemModelResolver itemModelResolver;
    private final MapRenderer mapRenderer;
    public final ParticleEngine particleEngine;
    private final User user;
    private final MinecraftServicesSignalingService signalingClient;
    public final Font font;
    public final Font fontFilterFishy;
    public final GameRenderer gameRenderer;
    public final Gui gui;
    public final Options options;
    public final DebugScreenEntryList debugEntries;
    private final HotbarManager hotbarManager;
    public final MouseHandler mouseHandler;
    public final KeyboardHandler keyboardHandler;
    private InputType lastInputType;
    public final File gameDirectory;
    private final String launchedVersion;
    private final Proxy proxy;
    private final boolean offlineDeveloperMode;
    private final LevelStorageSource levelSource;
    private final boolean demo;
    private final boolean allowsMultiplayer;
    private final boolean allowsChat;
    private final ReloadableResourceManager resourceManager;
    private final VanillaPackResources vanillaPackResources;
    private final DownloadedPackSource downloadedPackSource;
    private final PackRepository resourcePackRepository;
    private final LanguageManager languageManager;
    private final BlockColors blockColors;
    private final TracyFrameCapture tracyFrameCapture;
    private final SoundManager soundManager;
    private final MusicManager musicManager;
    private final FontManager fontManager;
    private final GpuWarnlistManager gpuWarnlistManager;
    private final PeriodicNotificationManager regionalCompliancies;
    private final UserApiService userApiService;
    private final CompletableFuture<UserApiService.UserProperties> userPropertiesFuture;
    private final SkinManager skinManager;
    private final AtlasManager atlasManager;
    private final ModelManager modelManager;
    private final PalettedTextureManager palettedTextureManager;
    private final MapTextureManager mapTextureManager;
    private final Tutorial tutorial;
    private final PlayerSocialManager playerSocialManager;
    private final RemoteFriendListUpdateHandler remoteFriendListUpdateHandler;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final ClientTelemetryManager telemetryManager;
    private final ProfileKeyPairManager profileKeyPairManager;
    private final RealmsDataFetcher realmsDataFetcher;
    private final QuickPlayLog quickPlayLog;
    private final Services services;
    private final ProfileResolver localProfileResolver;
    private final PlayerSkinRenderCache playerSkinRenderCache;
    private final TimerQuery timerQuery;
    public MultiPlayerGameMode gameMode;
    public ClientLevel level;
    public LocalPlayer player;
    private IntegratedServer singleplayerServer;
    private Connection pendingConnection;
    private boolean isLocalServer;
    private Section tracyLevelSection;
    public Entity crosshairPickEntity;
    public HitResult hitResult;
    private int rightClickDelay;
    protected int missTime;
    private volatile boolean pause;
    private long lastNanoTime;
    private long lastTime;
    private int frames;
    private Thread gameThread;
    private volatile boolean running;
    private static int fps;
    private long frameTimeNs;
    private final FramerateLimitTracker framerateLimitTracker;
    public boolean multiDrawIndirect;
    public boolean wireframe;
    public boolean smartCull;
    private long lastActiveTime;
    private CompletableFuture<Void> pendingReload;
    private int fpsPieRenderTicks;
    private final ContinuousProfiler fpsPieProfiler;
    private MetricsRecorder metricsRecorder;
    private final ResourceLoadStateTracker reloadStateTracker;
    private long savedCpuDuration;
    private double gpuUtilization;
    private final GameNarrator narrator;
    private ReportingContext reportingContext;
    private final DirectoryValidator directoryValidator;
    private boolean gameLoadFinished;
    private final long clientStartTimeMs;
    private long clientTickCount;
    private final PacketProcessor packetProcessor;
    private final SimpleGizmoCollector perTickGizmos;
    private List<SimpleGizmoCollector.GizmoInstance> drainedLatestTickGizmos;
    private boolean windowSurfaceNeedsReconfiguring;
    private boolean surfaceIsInvalid;
    private BackendCreationException backendCreationException;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SectionCategory TRACY_CURRENT_LEVEL = TracyClient.createSectionCategory("Level");
    public static final Identifier DEFAULT_FONT = Identifier.withDefaultNamespace("default");
    private static final Identifier REGIONAL_COMPLIANCIES = Identifier.withDefaultNamespace("regional_compliancies.json");
    private static final CompletableFuture<Unit> RESOURCE_RELOAD_INITIAL_TASK = CompletableFuture.completedFuture(Unit.INSTANCE);

    /*  JADX ERROR: Dependency scan failed at insn: 0x0028: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0028: INVOKE_CUSTOM, method: net.minecraft.client.Minecraft.pickBlockOrEntity():void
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
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private void pickBlockOrEntity() {
        /*
            r4 = this;
            r0 = r4
            net.minecraft.world.phys.HitResult r0 = r0.hitResult
            if (r0 == 0) goto L14
            r0 = r4
            net.minecraft.world.phys.HitResult r0 = r0.hitResult
            net.minecraft.world.phys.HitResult$Type r0 = r0.getType()
            net.minecraft.world.phys.HitResult$Type r1 = net.minecraft.world.phys.HitResult.Type.MISS
            if (r0 != r1) goto L15
            return
            r0 = r4
            boolean r0 = r0.hasControlDown()
            r5 = r0
            r0 = r4
            net.minecraft.world.phys.HitResult r0 = r0.hitResult
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r6 = r0
            r0 = 0
            r7 = r0
            r0 = r6
            r1 = r7
            // decode failed: Can't encode constant CLASS as encoded value
            r4 = r1
            r1 = -1
            r2 = r5
            r3 = 0
            r2 = r2[r3]
            r3 = r6
            net.minecraft.world.phys.BlockHitResult r3 = (net.minecraft.world.phys.BlockHitResult) r3
            r8 = r3
            r3 = r4
            net.minecraft.client.multiplayer.MultiPlayerGameMode r3 = r3.gameMode
            r4 = r8
            net.minecraft.core.BlockPos r4 = r4.getBlockPos()
            r5 = r5
            r3.handlePickItemFromBlock(r4, r5)
            goto L70
            r3 = r6
            net.minecraft.world.phys.EntityHitResult r3 = (net.minecraft.world.phys.EntityHitResult) r3
            r9 = r3
            r3 = r4
            net.minecraft.client.multiplayer.MultiPlayerGameMode r3 = r3.gameMode
            r4 = r9
            net.minecraft.world.entity.Entity r4 = r4.getEntity()
            r5 = r5
            r3.handlePickItemFromEntity(r4, r5)
            goto L70
            return
            r3 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.Minecraft.pickBlockOrEntity():void");
    }

    public Minecraft(final GameConfig gameConfig) {
        super("Client", true);
        PreferredGraphicsApi preferredGraphicsApi;
        this.canary = Double.doubleToLongBits(3.141592653589793d);
        this.deltaTracker = new DeltaTracker.Timer(20.0f, 0L, this::getTickTargetMillis);
        this.lastInputType = InputType.NONE;
        this.regionalCompliancies = new PeriodicNotificationManager(REGIONAL_COMPLIANCIES, Minecraft::countryEqualsISO3);
        this.lastNanoTime = Util.getNanos();
        this.multiDrawIndirect = true;
        this.smartCull = true;
        this.lastActiveTime = Util.getMillis();
        this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
        this.reloadStateTracker = new ResourceLoadStateTracker();
        this.perTickGizmos = new SimpleGizmoCollector();
        this.drainedLatestTickGizmos = new ArrayList();
        this.windowSurfaceNeedsReconfiguring = true;
        this.surfaceIsInvalid = true;
        instance = this;
        this.clientStartTimeMs = System.currentTimeMillis();
        this.gameDirectory = gameConfig.location.gameDirectory;
        File assetsDirectory = gameConfig.location.assetDirectory;
        this.resourcePackDirectory = gameConfig.location.resourcePackDirectory.toPath();
        this.launchedVersion = gameConfig.game.launchVersion;
        Path gameDirPath = this.gameDirectory.toPath();
        this.directoryValidator = LevelStorageSource.parseValidator(gameDirPath.resolve(LevelStorageSource.ALLOWED_SYMLINKS_CONFIG_NAME));
        ClientPackSource clientPackSource = new ClientPackSource(gameConfig.location.getExternalAssetSource(), this.directoryValidator);
        this.downloadedPackSource = new DownloadedPackSource(this, gameDirPath.resolve("downloads"), gameConfig.user);
        RepositorySource directoryPacks = new FolderRepositorySource(this.resourcePackDirectory, PackType.CLIENT_RESOURCES, PackSource.DEFAULT, this.directoryValidator);
        this.resourcePackRepository = new PackRepository(clientPackSource, this.downloadedPackSource.createRepositorySource(), directoryPacks);
        this.vanillaPackResources = clientPackSource.getVanillaPack();
        this.proxy = gameConfig.user.proxy;
        this.offlineDeveloperMode = gameConfig.game.offlineDeveloperMode;
        MinecraftServicesDiscoveryService discoveryService = MinecraftServicesDiscoveryService.create(this.proxy, !this.offlineDeveloperMode, SharedConstants.getCurrentVersion().id());
        this.services = Services.create(discoveryService, this.gameDirectory);
        this.user = gameConfig.user.user;
        this.profileFuture = this.offlineDeveloperMode ? CompletableFuture.completedFuture(null) : CompletableFuture.supplyAsync(() -> {
            return this.services.sessionService().fetchProfile(this.user.getProfileId(), true);
        }, Util.nonCriticalIoPool());
        this.userApiService = createUserApiService(discoveryService, gameConfig);
        this.userPropertiesFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return this.userApiService.fetchProperties();
            } catch (AuthenticationException e) {
                LOGGER.error("Failed to fetch user properties", e);
                return UserApiService.OFFLINE_PROPERTIES;
            }
        }, Util.nonCriticalIoPool());
        LOGGER.info("Setting user: {}", this.user.getName());
        LOGGER.debug("(Session ID is {})", this.user.getSessionId());
        this.demo = gameConfig.game.demo;
        this.allowsMultiplayer = !gameConfig.game.disableMultiplayer;
        this.allowsChat = !gameConfig.game.disableChat;
        this.singleplayerServer = null;
        KeybindResolver.setKeyResolver(KeyMapping::createNameSupplier);
        this.fixerUpper = DataFixers.getDataFixer();
        this.gameThread = Thread.currentThread();
        this.options = new Options(this, this.gameDirectory);
        this.debugEntries = new DebugScreenEntryList(this.gameDirectory, this.fixerUpper);
        boolean lastStartWasClean = this.options.startedCleanly;
        this.options.startedCleanly = false;
        this.options.save();
        this.running = true;
        this.tutorial = new Tutorial(this, this.options);
        this.hotbarManager = new HotbarManager(gameDirPath, this.fixerUpper);
        LOGGER.info("Backend library: {}", RenderSystem.getBackendDescription());
        DisplayData displayData = gameConfig.display;
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            displayData = gameConfig.display.withSize(this.options.overrideWidth, this.options.overrideHeight);
        }
        displayData = this.options.fullscreen().get().booleanValue() ? displayData.withFullscreen(true) : displayData;
        if (!lastStartWasClean) {
            displayData = displayData.withFullscreen(false);
            this.options.fullscreen().set(false);
            this.options.fullscreenVideoModeString = null;
            LOGGER.warn("Detected unexpected shutdown during last game startup: resetting fullscreen mode");
        }
        Util.setTimeSource(RenderSystem.initBackendSystem());
        this.monitorManager = new MonitorManager();
        StringBuilder errorMsgBuilder = new StringBuilder("No supported graphics backend was found.");
        GpuBackend backend = null;
        GpuDevice device = null;
        PreferredGraphicsApi forcedGraphicsApi = gameConfig.game.forcedGraphicsApi;
        if (forcedGraphicsApi != null) {
            LOGGER.warn("Graphics backend forced to {} by launch argument, in-game preferred graphics backend setting is ignored", forcedGraphicsApi.getSerializedName());
        }
        if (forcedGraphicsApi == null) {
            preferredGraphicsApi = this.options.preferredGraphicsBackend().get();
        } else {
            preferredGraphicsApi = forcedGraphicsApi;
        }
        PreferredGraphicsApi preferredGraphicsBackend = preferredGraphicsApi;
        GpuBackend[] backendsToTry = preferredGraphicsBackend.getBackendsToTry();
        String initialWindowTitle = createTitle();
        for (GpuBackend backendToTry : backendsToTry) {
            boolean libraryLoaded = false;
            try {
                backendToTry.loadLibrary();
                libraryLoaded = true;
                device = backendToTry.createDevice("Minecraft Java Edition", SharedConstants.getCurrentVersion().dataVersion().version(), new GpuDebugOptions(this.options.glDebugVerbosity, SharedConstants.DEBUG_SYNCHRONOUS_GL_LOGS, gameConfig.game.renderDebugLabels, gameConfig.game.vulkanValidation, SharedConstants.IS_RENDERDOC_ATTACHED, DevUtil.IS_RUNNING_IN_IDE));
                backend = backendToTry;
                break;
            } catch (BackendCreationException exception) {
                LOGGER.error("Failed to create backend {}", backendToTry.getName(), exception);
                errorMsgBuilder.append("\n\n- Tried ").append(backendToTry.getName()).append(": \n  ").append(exception.getMessage());
                if (this.backendCreationException == null || exception.getReason() != BackendCreationException.Reason.OPENGL_MISSING) {
                    this.backendCreationException = exception;
                }
                if (libraryLoaded) {
                    backendToTry.unloadLibrary();
                }
            }
        }
        if (device == null) {
            errorMsgBuilder.append("\n\n").append(UPDATE_DRIVERS_ADVICE);
            String errorMsg = errorMsgBuilder.toString();
            MessageBox.error(errorMsg);
            throw new Window.WindowInitFailed(errorMsg);
        }
        RenderSystem.initRenderer(device);
        RenderSystem.trackBackendLibraryForShutdown(backend);
        DeviceInfo deviceInfo = device.getDeviceInfo();
        LOGGER.info("Using graphics backend {}, using drivers: {}", deviceInfo.backendName(), deviceInfo.driverInfo());
        LOGGER.info("Using graphics device: {} ({})", deviceInfo.name(), deviceInfo.vendorName());
        LOGGER.info("Using graphics device extensions: {}", String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, deviceInfo.underlyingExtensions()));
        int maxSize = deviceInfo.limits().maxTextureSizeForFormat(GpuFormat.RGBA8_UNORM);
        this.window = new Window(this, displayData, this.options.fullscreenVideoModeString, this.options.exclusiveFullscreen().get().booleanValue(), initialWindowTitle, this.monitorManager, backend, maxSize);
        try {
            this.window.setIcon(this.vanillaPackResources.fullResources(), SharedConstants.getCurrentVersion().stable() ? IconSet.RELEASE : IconSet.SNAPSHOT);
        } catch (IOException e) {
            LOGGER.error("Couldn't set icon", e);
        }
        GpuDevice gpuDevice = device;
        long handle = this.window.handle();
        Window window = this.window;
        Objects.requireNonNull(window);
        this.windowSurface = gpuDevice.createSurface(handle, this::isIconified, this.options.preferDXGIPresent().get().booleanValue() && deviceInfo.features().dxgiSurface());
        this.window.setNeedsBorderlessFullscreenPadding(Util.getPlatform() == Util.OS.WINDOWS && !this.windowSurface.isDXGI());
        this.sdlEventHandler = new SDLEventHandler(this, this.window);
        this.textInputManager = new TextInputManager(this.window);
        this.sdlEventHandler.flushInputEvents();
        this.window.setWindowCloseCallback(new Runnable(this) { // from class: net.minecraft.client.Minecraft.1
            private boolean threadStarted;
            final /* synthetic */ Minecraft this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Runnable
            public void run() {
                if (!this.threadStarted) {
                    this.threadStarted = true;
                    ClientShutdownWatchdog.startShutdownWatchdog("window close callback", false, this.this$0, gameConfig, this.this$0.gameThread.threadId());
                }
            }
        });
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS);
        this.mouseHandler = new MouseHandler(this);
        this.keyboardHandler = new KeyboardHandler(this);
        this.options.applyGraphicsPreset(this.options.graphicsPreset().get());
        this.resourceManager = new ReloadableResourceManager(PackType.CLIENT_RESOURCES);
        this.resourcePackRepository.reload();
        this.options.loadSelectedResourcePacks(this.resourcePackRepository);
        this.languageManager = new LanguageManager(this, this.options.languageCode, clientLanguage -> {
            if (this.player != null) {
                this.player.connection.updateSearchTrees();
            }
        });
        this.resourceManager.registerReloadListener(this.languageManager);
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.registerReloadListener(this.textureManager);
        this.shaderManager = new ShaderManager(this.textureManager, this::triggerResourcePackRecovery);
        this.resourceManager.registerReloadListener(this.shaderManager);
        SkinTextureDownloader skinTextureDownloader = new SkinTextureDownloader(this.proxy, this.textureManager, this);
        this.skinManager = new SkinManager(assetsDirectory.toPath().resolve("skins"), this.services, skinTextureDownloader, this);
        this.levelSource = new LevelStorageSource(gameDirPath.resolve("saves"), gameDirPath.resolve("backups"), this.directoryValidator, this.fixerUpper);
        this.musicManager = new MusicManager(this);
        this.soundManager = new SoundManager(this.options);
        this.resourceManager.registerReloadListener(this.soundManager);
        this.atlasManager = new AtlasManager(this.textureManager, this.options.mipmapLevels().get().intValue());
        this.resourceManager.registerReloadListener(this.atlasManager);
        this.localProfileResolver = new LocalPlayerResolver(this, this.services.profileResolver());
        this.playerSkinRenderCache = new PlayerSkinRenderCache(this.textureManager, this.skinManager, this.localProfileResolver);
        ClientMannequin.registerOverrides(this.playerSkinRenderCache);
        this.fontManager = new FontManager(this.textureManager, this.atlasManager, this.playerSkinRenderCache);
        this.font = this.fontManager.createFont();
        this.fontFilterFishy = this.fontManager.createFontFilterFishy();
        this.resourceManager.registerReloadListener(this.fontManager);
        updateFontOptions();
        this.resourceManager.registerReloadListener(new GrassColorReloadListener());
        this.resourceManager.registerReloadListener(new FoliageColorReloadListener());
        this.resourceManager.registerReloadListener(new DryFoliageColorReloadListener());
        RenderSystem.setupDefaultState();
        this.blockColors = BlockColors.createDefault();
        this.modelManager = new ModelManager(this.blockColors, this.atlasManager, this.playerSkinRenderCache);
        this.resourceManager.registerReloadListener(this.modelManager);
        EquipmentAssetManager equipmentAssets = new EquipmentAssetManager();
        this.resourceManager.registerReloadListener(equipmentAssets);
        BlockModelResolver blockModelResolver = new BlockModelResolver(this.modelManager);
        this.itemModelResolver = new ItemModelResolver(this.modelManager);
        this.palettedTextureManager = new PalettedTextureManager(this.resourceManager, this.textureManager);
        this.resourceManager.registerReloadListener(this.palettedTextureManager);
        this.mapTextureManager = new MapTextureManager(this.textureManager);
        this.mapRenderer = new MapRenderer(this.atlasManager, this.mapTextureManager);
        FriendsService friendsService = discoveryService.createFriendsService(this.user.getAccessToken());
        this.remoteFriendListUpdateHandler = new RemoteFriendListUpdateHandler(friendsService, this);
        this.playerSocialManager = new PlayerSocialManager(this, this.userApiService, friendsService, this.remoteFriendListUpdateHandler);
        if (this.playerSocialManager.isFriendListEnabled()) {
            this.remoteFriendListUpdateHandler.start();
        }
        this.entityRenderDispatcher = new EntityRenderDispatcher(this.textureManager, blockModelResolver, this.itemModelResolver, this.mapRenderer, this.atlasManager, this.font, this.options, this.modelManager.entityModels(), equipmentAssets, this.playerSkinRenderCache, this.palettedTextureManager);
        this.resourceManager.registerReloadListener(this.entityRenderDispatcher);
        this.blockEntityRenderDispatcher = new BlockEntityRenderDispatcher(this.font, this.modelManager.entityModels(), blockModelResolver, this.itemModelResolver, this.entityRenderDispatcher, this.atlasManager, this.playerSkinRenderCache);
        this.resourceManager.registerReloadListener(this.blockEntityRenderDispatcher);
        ParticleResources particleResources = new ParticleResources();
        this.resourceManager.registerReloadListener(particleResources);
        this.particleEngine = new ParticleEngine(this.level, particleResources);
        ParticleEngine particleEngine = this.particleEngine;
        Objects.requireNonNull(particleEngine);
        particleResources.onReload(this::clearParticles);
        this.gameRenderer = new GameRenderer(this, new FirstPersonHandsAndItemsRenderer(this), this.modelManager, this.itemModelResolver);
        this.resourceManager.registerReloadListener(this.gameRenderer);
        WindowRenderState windowRenderState = this.gameRenderer.gameRenderState().windowRenderState;
        windowRenderState.width = this.window.getWidth();
        windowRenderState.height = this.window.getHeight();
        this.levelRenderer = new LevelRenderer(this.entityRenderDispatcher, this.blockEntityRenderDispatcher, this.modelManager, this.textureManager, this.atlasManager, this.shaderManager, this.gameRenderer, this.window.getWidth(), this.window.getHeight());
        this.levelExtractor = new LevelExtractor(this, this.gameRenderer.gameRenderState().levelRenderState, this.levelRenderer);
        this.resourceManager.registerReloadListener(this.levelExtractor);
        this.resourceManager.registerReloadListener(this.levelRenderer.cloudRenderer());
        this.gpuWarnlistManager = new GpuWarnlistManager();
        this.resourceManager.registerReloadListener(this.gpuWarnlistManager);
        this.resourceManager.registerReloadListener(this.regionalCompliancies);
        this.gui = new Gui(this, new Hud(this), this.gameRenderer.gameRenderState().guiRenderState);
        this.gui.registerReloadListeners(this.resourceManager);
        RealmsClient realmsClient = RealmsClient.getOrCreate(this);
        this.realmsDataFetcher = new RealmsDataFetcher(realmsClient);
        RenderTarget mainRenderTarget = this.gameRenderer.mainRenderTarget();
        if (mainRenderTarget.width != this.window.getWidth() || mainRenderTarget.height != this.window.getHeight()) {
            StringBuilder message = new StringBuilder("Recovering from unsupported resolution (" + this.window.getWidth() + "x" + this.window.getHeight() + ").\nPlease make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions).");
            try {
                List<String> messages = device.getLastDebugMessages();
                if (!messages.isEmpty()) {
                    message.append("\n\nReported GL debug messages:\n").append(String.join(SigningCryptoUtils.MIME_LINE_SEPARATOR, messages));
                }
            } catch (Throwable th) {
            }
            this.window.setWindowed(mainRenderTarget.width, mainRenderTarget.height);
            MessageBox.error(message.toString());
        }
        this.window.setAllowCursorChanges(this.options.allowCursorChanges().get().booleanValue());
        this.window.setQuitShortcuts(this.options.quitShortcuts().get().booleanValue());
        if (InputQuirks.EMULATE_RIGHT_CLICK_WITH_CTRL_KEY) {
            MacosUtil.setCtrlClickEmulatesRightClick(this.options.ctrlClickEmulatesRightClick().get().booleanValue());
        }
        MacosUtil.setFullscreenMenuVisibility(this.options.macFullscreenMenuVisibility().get().booleanValue());
        resizeGui();
        loadCriticalShaders();
        this.telemetryManager = new ClientTelemetryManager(this, this.userApiService, this.user);
        this.profileKeyPairManager = this.offlineDeveloperMode ? ProfileKeyPairManager.EMPTY_KEY_MANAGER : ProfileKeyPairManager.create(this.userApiService, this.user, gameDirPath);
        this.narrator = new GameNarrator(this);
        this.narrator.checkStatus(this.options.narrator().get() != NarratorStatus.OFF);
        this.reportingContext = ReportingContext.create(ReportEnvironment.local(), this.userApiService);
        TitleScreen.registerTextures(this.textureManager);
        LoadingOverlay.registerTextures(this.textureManager);
        this.gameRenderer.registerPanoramaTextures(this.textureManager);
        this.timerQuery = new TimerQuery();
        this.gui.setScreen(new GenericMessageScreen(Component.translatable("gui.loadingMinecraft")));
        List<PackResources> packs = this.resourcePackRepository.openAllSelected();
        this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.INITIAL, packs);
        ReloadInstance reloadInstance = this.resourceManager.createReload(Util.backgroundExecutor().forName("resourceLoad"), this, RESOURCE_RELOAD_INITIAL_TASK, packs);
        GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
        GameLoadCookie loadCookie = new GameLoadCookie(realmsClient, gameConfig.quickPlay);
        this.gui.setOverlay(new LoadingOverlay(this, reloadInstance, maybeT -> {
            Util.ifElse(maybeT, t -> {
                rollbackResourcePacks(t, loadCookie);
            }, () -> {
                if (DevUtil.IS_RUNNING_IN_IDE) {
                    selfTest();
                }
                this.reloadStateTracker.finishReload();
                onResourceLoadFinished(loadCookie);
            });
        }, false));
        this.quickPlayLog = QuickPlayLog.of(gameConfig.quickPlay.logPath());
        this.framerateLimitTracker = new FramerateLimitTracker(this.options, this);
        TimeSource.NanoTimeSource timeSource = Util.timeSource();
        IntSupplier intSupplier = () -> {
            return this.fpsPieRenderTicks;
        };
        FramerateLimitTracker framerateLimitTracker = this.framerateLimitTracker;
        Objects.requireNonNull(framerateLimitTracker);
        this.fpsPieProfiler = new ContinuousProfiler(timeSource, intSupplier, this::isHeavilyThrottled);
        if (TracyClient.isAvailable() && gameConfig.game.captureTracyImages) {
            this.tracyFrameCapture = new TracyFrameCapture();
        } else {
            this.tracyFrameCapture = null;
        }
        this.packetProcessor = new PacketProcessor(this.gameThread);
        showWindow();
        this.telemetryManager.getOutsideSessionSender().send(TelemetryEventType.GRAPHICS_CAPABILITIES, properties -> {
            properties.putIfNotNull(TelemetryProperty.BACKEND_NAME, RenderSystem.getDevice().getDeviceInfo().backendName());
            if (this.backendCreationException != null) {
                properties.put(TelemetryProperty.BACKEND_FAILURE_MESSAGE, this.backendCreationException.getMessage());
                properties.put(TelemetryProperty.BACKEND_FAILURE_REASON, this.backendCreationException.getReason().displayName());
                properties.put(TelemetryProperty.BACKEND_FAILURE_MISSING_CAPABILITIES, String.join(",", this.backendCreationException.getMissingCapabilities()));
                return;
            }
            properties.put(TelemetryProperty.BACKEND_FAILURE_MESSAGE, LocalTime.ROOT_LOCALE);
            properties.put(TelemetryProperty.BACKEND_FAILURE_REASON, LocalTime.ROOT_LOCALE);
            properties.put(TelemetryProperty.BACKEND_FAILURE_MISSING_CAPABILITIES, LocalTime.ROOT_LOCALE);
        });
        if (this.offlineDeveloperMode) {
            this.signalingClient = null;
            return;
        }
        this.signalingClient = discoveryService.createSignalingService(this.user.getAccessToken());
        MinecraftServicesSignalingService minecraftServicesSignalingService = this.signalingClient;
        PresenceHandler presenceHandler = this.playerSocialManager.getPresenceHandler();
        Objects.requireNonNull(presenceHandler);
        minecraftServicesSignalingService.addPresenceListener(this::updatePresenceWith);
        this.signalingClient.addFriendsListener(update -> {
            this.remoteFriendListUpdateHandler.applyFriendUpdate(update.updateType(), update.friendDto());
        });
        this.signalingClient.start();
    }

    private void showWindow() {
        this.window.show();
        this.sdlEventHandler.pumpEvents();
        framebufferSizeChanged();
        renderFrame(false);
    }

    public boolean hasShiftDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
    }

    public boolean hasControlDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
    }

    public boolean hasAltDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LALT) || InputConstants.isKeyDown(InputConstants.KEY_RALT);
    }

    private void onResourceLoadFinished(final GameLoadCookie loadCookie) {
        if (!this.gameLoadFinished) {
            this.gameLoadFinished = true;
            onGameLoadFinished(loadCookie);
        }
    }

    private void onGameLoadFinished(final GameLoadCookie cookie) {
        Runnable showScreen = this.gui.buildInitialScreens(cookie);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS);
        GameLoadTimesEvent.INSTANCE.send(this.telemetryManager.getOutsideSessionSender());
        showScreen.run();
        this.options.startedCleanly = true;
        this.options.save();
    }

    public boolean isGameLoadFinished() {
        return this.gameLoadFinished;
    }

    private static boolean countryEqualsISO3(final Object iso3Locale) {
        try {
            return Locale.getDefault().getISO3Country().equals(iso3Locale);
        } catch (MissingResourceException e) {
            return false;
        }
    }

    public void updateTitle() {
        this.window.setTitle(createTitle());
    }

    private String createTitle() {
        StringBuilder builder = new StringBuilder(JfrProfiler.ROOT_CATEGORY);
        if (checkModStatus().shouldReportAsModified()) {
            builder.append(ScoreHolder.WILDCARD_NAME);
        }
        builder.append(" ");
        builder.append(SharedConstants.getCurrentVersion().name());
        ClientPacketListener connection = getConnection();
        if (connection != null && connection.getConnection().isConnected()) {
            builder.append(" - ");
            ServerData server = getCurrentServer();
            if (this.singleplayerServer != null && !this.singleplayerServer.isPublished()) {
                builder.append(I18n.get("title.singleplayer", new Object[0]));
            } else if (server != null && server.isRealm()) {
                builder.append(I18n.get("title.multiplayer.realms", new Object[0]));
            } else if (this.singleplayerServer != null || (server != null && server.isLan())) {
                builder.append(I18n.get("title.multiplayer.lan", new Object[0]));
            } else {
                builder.append(I18n.get("title.multiplayer.other", new Object[0]));
            }
        }
        return builder.toString();
    }

    private static UserApiService createUserApiService(final MinecraftServicesDiscoveryService discoveryService, final GameConfig config) {
        if (config.game.offlineDeveloperMode) {
            return UserApiService.OFFLINE;
        }
        return discoveryService.createUserApiService(config.user.user.getAccessToken());
    }

    public boolean isOfflineDeveloperMode() {
        return this.offlineDeveloperMode;
    }

    public static ModCheck checkModStatus() {
        return ModCheck.identify("vanilla", ClientBrandRetriever::getClientModName, "Client", Minecraft.class);
    }

    private void loadCriticalShaders() {
        GameRenderer gameRenderer = this.gameRenderer;
        GameRenderer.preloadUiShader(this.vanillaPackResources.asResourceManager());
    }

    private void rollbackResourcePacks(final Throwable t, final GameLoadCookie loadCookie) {
        if (this.resourcePackRepository.getSelectedIds().size() > 1) {
            clearResourcePacksOnError(t, null, loadCookie);
        } else {
            Util.throwAsRuntime(t);
        }
    }

    public void clearResourcePacksOnError(final Throwable t, final Component message, final GameLoadCookie loadCookie) {
        LOGGER.info("Caught error loading resourcepacks, removing all selected resourcepacks", t);
        this.reloadStateTracker.startRecovery(t);
        this.downloadedPackSource.onRecovery();
        this.resourcePackRepository.setSelected(Collections.emptyList());
        this.options.resourcePacks.clear();
        this.options.incompatibleResourcePacks.clear();
        this.options.save();
        reloadResourcePacks(true, loadCookie).thenRunAsync(() -> {
            addResourcePackLoadFailToast(message);
        }, (Executor) this);
    }

    private void abortResourcePackRecovery() {
        this.gui.setOverlay(null);
        if (this.level != null) {
            this.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            disconnectWithProgressScreen();
        }
        this.gui.setScreen(new TitleScreen());
        addResourcePackLoadFailToast(null);
    }

    private void addResourcePackLoadFailToast(final Component message) {
        ToastManager toastManager = this.gui.toastManager();
        SystemToast.addOrUpdate(toastManager, SystemToast.SystemToastId.PACK_LOAD_FAILURE, Component.translatable("resourcePack.load_fail"), message);
    }

    public void triggerResourcePackRecovery(final Exception exception) {
        if (!this.resourcePackRepository.isAbleToClearAnyPack()) {
            if (this.resourcePackRepository.getSelectedIds().size() <= 1) {
                LOGGER.error(LogUtils.FATAL_MARKER, "Failed to recover from resource pack error", exception);
                emergencySaveAndCrash(new CrashReport(exception.getMessage(), exception));
                return;
            }
            schedule(this::abortResourcePackRecovery);
            return;
        }
        clearResourcePacksOnError(exception, Component.translatable("resourcePack.runtime_failure"), null);
    }

    public void run() {
        this.gameThread = Thread.currentThread();
        if (Runtime.getRuntime().availableProcessors() > 4) {
            this.gameThread.setPriority(10);
        }
        DiscontinuousFrame tickFrame = TracyClient.createDiscontinuousFrame("Client Tick");
        boolean oomRecovery = false;
        while (this.running) {
            try {
                try {
                    SingleTickProfiler tickProfiler = SingleTickProfiler.createTickProfiler("Renderer");
                    boolean shouldCollectFrameProfile = getDebugOverlay().showProfilerChart();
                    Profiler.Scope ignored = Profiler.use(constructProfiler(shouldCollectFrameProfile, tickProfiler));
                    try {
                        this.metricsRecorder.startTick();
                        tickFrame.start();
                        RenderSystem.pollEvents(this.sdlEventHandler);
                        runTick(!oomRecovery);
                        tickFrame.end();
                        this.metricsRecorder.endTick();
                        if (ignored != null) {
                            ignored.close();
                        }
                        finishProfilers(shouldCollectFrameProfile, tickProfiler);
                    } catch (Throwable th) {
                        if (ignored != null) {
                            try {
                                ignored.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                        break;
                    }
                } catch (OutOfMemoryError e) {
                    if (oomRecovery) {
                        throw e;
                    }
                    emergencySave();
                    this.gui.setScreen(new OutOfMemoryScreen());
                    System.gc();
                    LOGGER.error(LogUtils.FATAL_MARKER, "Out of memory", e);
                    oomRecovery = true;
                }
            } catch (ReportedException e2) {
                LOGGER.error(LogUtils.FATAL_MARKER, "Reported exception thrown!", e2);
                emergencySaveAndCrash(e2.getReport());
                return;
            } catch (Throwable t) {
                LOGGER.error(LogUtils.FATAL_MARKER, "Unreported exception thrown!", t);
                emergencySaveAndCrash(new CrashReport("Unexpected error", t));
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void updateFontOptions() {
        this.fontManager.updateOptions(this.options);
    }

    public String getLaunchedVersion() {
        return this.launchedVersion;
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    public void delayCrash(final CrashReport crash) {
        super.delayCrash(fillReport(crash));
    }

    public void emergencySaveAndCrash(final CrashReport partialReport) {
        MemoryReserve.release();
        CrashReport finalReport = fillReport(partialReport);
        int exitCode = saveReportAndShutdownSoundManager(this, this.gameDirectory, finalReport, -1);
        emergencySave();
        System.exit(exitCode);
    }

    public static void saveReport(final File gameDirectory, final CrashReport crash) {
        saveReport(gameDirectory, crash, -1);
    }

    public static int saveReport(final File gameDirectory, final CrashReport crash, final int reportExitCode) {
        Path crashDir = gameDirectory.toPath().resolve("crash-reports");
        Path crashFile = crashDir.resolve("crash-" + Util.getFilenameFormattedDateTime() + "-client.txt");
        try {
            Bootstrap.realStdoutPrintln(crash.getFriendlyReport(ReportType.CRASH));
        } catch (Throwable t) {
            LOGGER.error("Failed to print exception", t);
        }
        LOGGER.debug("Disabling console - remaining logs will be available only in log file");
        try {
            if (crash.getSaveFile() != null) {
                Bootstrap.realStdoutPrintln("#@!@# Game crashed! Crash report saved to: #@!@# " + String.valueOf(crash.getSaveFile().toAbsolutePath()));
                Bootstrap.shutdownStdout();
                return reportExitCode;
            } else if (crash.saveToFile(crashFile, ReportType.CRASH)) {
                Bootstrap.realStdoutPrintln("#@!@# Game crashed! Crash report saved to: #@!@# " + String.valueOf(crashFile.toAbsolutePath()));
                Bootstrap.shutdownStdout();
                return reportExitCode;
            } else {
                Bootstrap.realStdoutPrintln("#@?@# Game crashed! Crash report could not be saved. #@?@#");
                Bootstrap.shutdownStdout();
                return -2;
            }
        } catch (Throwable th) {
            Bootstrap.shutdownStdout();
            throw th;
        }
    }

    public static void crash(final Minecraft minecraft, final File gameDirectory, final CrashReport crash, final int exitCode) {
        int actualExitCode = saveReportAndShutdownSoundManager(minecraft, gameDirectory, crash, exitCode);
        System.exit(actualExitCode);
    }

    public static int saveReportAndShutdownSoundManager(final Minecraft minecraft, final File gameDirectory, final CrashReport crash, final int exitCode) {
        int actualExitCode = saveReport(gameDirectory, crash, exitCode);
        if (minecraft != null) {
            minecraft.soundManager.emergencyShutdown();
        }
        return actualExitCode;
    }

    public boolean isEnforceUnicode() {
        return this.options.forceUnicodeFont().get().booleanValue();
    }

    public CompletableFuture<Void> reloadResourcePacks() {
        return reloadResourcePacks(false, null);
    }

    private CompletableFuture<Void> reloadResourcePacks(final boolean isRecovery, final GameLoadCookie loadCookie) {
        if (this.pendingReload != null) {
            return this.pendingReload;
        }
        CompletableFuture<Void> result = new CompletableFuture<>();
        if (!isRecovery && (this.gui.overlay() instanceof LoadingOverlay)) {
            this.pendingReload = result;
            return result;
        }
        this.resourcePackRepository.reload();
        List<PackResources> packs = this.resourcePackRepository.openAllSelected();
        if (!isRecovery) {
            this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.MANUAL, packs);
        }
        this.gui.setOverlay(new LoadingOverlay(this, this.resourceManager.createReload(Util.backgroundExecutor().forName("resourceLoad"), this, RESOURCE_RELOAD_INITIAL_TASK, packs), maybeT -> {
            Util.ifElse(maybeT, t -> {
                if (isRecovery) {
                    this.downloadedPackSource.onRecoveryFailure();
                    abortResourcePackRecovery();
                    return;
                }
                rollbackResourcePacks(t, loadCookie);
            }, () -> {
                this.levelExtractor.allChanged();
                this.reloadStateTracker.finishReload();
                this.downloadedPackSource.onReloadSuccess();
                result.complete(null);
                onResourceLoadFinished(loadCookie);
            });
        }, !isRecovery));
        return result;
    }

    private void selfTest() {
        boolean error = false;
        BlockStateModelSet blockModelSet = getModelManager().getBlockStateModelSet();
        BlockStateModel missingModel = blockModelSet.missingModel();
        for (Block block : BuiltInRegistries.BLOCK) {
            UnmodifiableIterator it = block.getStateDefinition().getPossibleStates().iterator();
            while (it.hasNext()) {
                BlockState state = (BlockState) it.next();
                if (state.getRenderShape() == RenderShape.MODEL) {
                    BlockStateModel model = blockModelSet.get(state);
                    if (model == missingModel) {
                        LOGGER.debug("Missing model for: {}", state);
                        error = true;
                    }
                }
            }
        }
        TextureAtlasSprite missingIcon = missingModel.particleMaterial().sprite();
        for (Block block2 : BuiltInRegistries.BLOCK) {
            UnmodifiableIterator it2 = block2.getStateDefinition().getPossibleStates().iterator();
            while (it2.hasNext()) {
                BlockState state2 = (BlockState) it2.next();
                TextureAtlasSprite particleIcon = blockModelSet.getParticleMaterial(state2).sprite();
                if (!state2.isAir() && particleIcon == missingIcon) {
                    LOGGER.debug("Missing particle icon for: {}", state2);
                }
            }
        }
        if (error | TelemetryEventType.selfTest() | MenuScreens.selfTest() | EntityRenderers.validateRegistrations()) {
            throw new IllegalStateException("Your game data is foobar, fix the errors above!");
        }
    }

    public LevelStorageSource getLevelSource() {
        return this.levelSource;
    }

    public void exitWorldAndClose() {
        try {
            LOGGER.info("Stopping!");
            if (this.level != null) {
                this.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            }
            disconnectWithProgressScreen();
            if (this.gui.screen() != null) {
                this.gui.screen().removed();
            }
        } finally {
            close();
        }
    }

    @Override // net.minecraft.util.thread.TaskScheduler, java.lang.AutoCloseable
    public void close() {
        Util.shutdownTimeSource();
        try {
            this.playerSocialManager.getPresenceHandler().sendOfflinePresence();
            if (this.signalingClient != null) {
                this.signalingClient.close();
            }
            this.remoteFriendListUpdateHandler.close();
            this.timerQuery.close();
            this.telemetryManager.close();
            this.regionalCompliancies.close();
            this.atlasManager.close();
            this.fontManager.close();
            this.gameRenderer.close();
            this.shaderManager.close();
            this.levelRenderer.close();
            this.soundManager.destroy();
            this.palettedTextureManager.close();
            this.mapTextureManager.close();
            this.textureManager.close();
            this.skinManager.close();
            this.resourceManager.close();
            if (this.tracyFrameCapture != null) {
                this.tracyFrameCapture.close();
            }
            this.narrator.destroy();
            FreeTypeUtil.destroy();
            this.windowSurface.close();
            RenderSystem.shutdownRenderer();
            this.window.close();
            RenderSystem.unloadTrackedBackendLibrary();
            SDLInit.SDL_Quit();
            Util.shutdownExecutors();
        } finally {
        }
    }

    private void runTick(final boolean advanceGameTime) {
        this.window.setErrorSection("Pre render");
        if (this.window.shouldClose()) {
            stop();
        }
        if (this.pendingReload != null && !(this.gui.overlay() instanceof LoadingOverlay)) {
            CompletableFuture<Void> future = this.pendingReload;
            this.pendingReload = null;
            reloadResourcePacks().thenRun(() -> {
                future.complete(null);
            });
        }
        this.playerSocialManager.getPresenceHandler().tick();
        int ticksToDo = advanceGameTime ? this.deltaTracker.advanceGameTime(Util.getMillis()) : 0;
        ProfilerFiller profiler = Profiler.get();
        if (advanceGameTime) {
            Gizmos.TemporaryCollection ignored = collectPerTickGizmos();
            try {
                profiler.push("scheduledPacketProcessing");
                this.packetProcessor.processQueuedPackets();
                profiler.popPush("scheduledExecutables");
                runAllTasks();
                profiler.pop();
                if (ignored != null) {
                    ignored.close();
                }
                profiler.push("tick");
                if (ticksToDo > 0 && isLevelRunningNormally()) {
                    profiler.push("textures");
                    this.atlasManager.tick();
                    profiler.pop();
                }
                for (int i = 0; i < Math.min(10, ticksToDo); i++) {
                    profiler.incrementCounter("clientTick");
                    ignored = collectPerTickGizmos();
                    try {
                        tick();
                        if (ignored != null) {
                            ignored.close();
                        }
                    } finally {
                    }
                }
                if (ticksToDo > 0 && (this.level == null || this.level.tickRateManager().runsNormally())) {
                    this.drainedLatestTickGizmos = this.perTickGizmos.drainGizmos();
                }
            } finally {
            }
        }
        this.window.setErrorSection("Render");
        Gizmos.TemporaryCollection ignored2 = this.levelExtractor.collectPerFrameMainThreadGizmos();
        try {
            profiler.push("sound");
            this.soundManager.updateSource(this.gameRenderer.mainCamera());
            profiler.popPush("mouse");
            this.mouseHandler.handleAccumulatedMovement();
            if (ignored2 != null) {
                ignored2.close();
            }
            try {
                try {
                    profiler.popPush("frame");
                    renderFrame(advanceGameTime);
                    profiler.pop();
                    this.window.setErrorSection("Post render");
                    boolean previouslyPaused = this.pause;
                    this.pause = hasSingleplayerServer() && this.gui.isPausing() && !this.singleplayerServer.isPublished();
                    if (!previouslyPaused && this.pause) {
                        this.soundManager.pauseAllExcept(SoundSource.MUSIC, SoundSource.UI);
                    }
                    this.deltaTracker.updatePauseState(this.pause);
                    this.deltaTracker.updateFrozenState(!isLevelRunningNormally());
                } catch (Exception e) {
                    CrashReport report = CrashReport.forThrowable(e, "Render Frame");
                    CrashReportCategory manualCrashDetails = report.addCategory("Render Frame Details");
                    NativeModuleLister.addCrashSection(manualCrashDetails);
                    manualCrashDetails.setDetail("Post effects", this.gameRenderer.getRequestedPostEffects());
                    throw new ReportedException(report);
                }
            } finally {
                profiler.pop();
            }
        } finally {
            if (ignored2 != null) {
                try {
                    ignored2.close();
                } catch (Throwable th) {
                    th.addSuppressed(th);
                }
            }
        }
    }

    public void renderFrame(final boolean advanceGameTime) {
        boolean recordGpuUtilization;
        if (this.windowSurface.isAcquired()) {
            return;
        }
        ProfilerFiller profiler = Profiler.get();
        Gizmos.TemporaryCollection ignored = this.levelExtractor.collectPerFrameMainThreadGizmos();
        try {
            profiler.push("update window");
            this.window.updateFullscreenIfChanged();
            if ((this.windowSurfaceNeedsReconfiguring || (this.windowSurface.isSuboptimal() && !this.surfaceIsInvalid)) && !this.window.isIconified()) {
                Window.FramebufferSize framebufferSize = this.window.queryFramebufferSize();
                GpuSurface.PresentMode presentMode = GpuSurface.PresentMode.getSupportedVsyncMode(this.windowSurface.supportedPresentModes(), this.options.enableVsync().get().booleanValue());
                GpuSurface.Configuration config = new GpuSurface.Configuration(framebufferSize.width(), framebufferSize.height(), presentMode);
                try {
                    this.windowSurface.configure(config);
                    this.surfaceIsInvalid = false;
                    this.windowSurfaceNeedsReconfiguring = false;
                } catch (SurfaceException exception) {
                    String message = exception.getMessage();
                    LOGGER.info("Couldn't configure surface to {}: {}", config, message);
                    this.surfaceIsInvalid = true;
                }
            }
            if (!this.surfaceIsInvalid) {
                try {
                    this.windowSurface.acquireNextTexture();
                } catch (SurfaceException ex) {
                    String message2 = ex.getMessage();
                    LOGGER.info("Couldn't acquire next surface texture with config {}: {}", this.windowSurface.currentConfiguration(), message2);
                    this.surfaceIsInvalid = true;
                    this.windowSurfaceNeedsReconfiguring = true;
                }
            }
            profiler.popPush("update");
            this.deltaTracker.advanceRealTime(Util.getMillis());
            if (this.debugEntries.isCurrentlyEnabled(DebugScreenEntries.GPU_UTILIZATION) || this.metricsRecorder.isRecording()) {
                recordGpuUtilization = this.timerQuery.getStatus() == TimerQuery.Status.NOT_RECORDING;
                if (recordGpuUtilization) {
                    this.timerQuery.beginProfile();
                }
            } else {
                recordGpuUtilization = false;
                this.gpuUtilization = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }
            long renderStartTimer = Util.getNanos();
            pauseIfInactive();
            this.gui.update(this.deltaTracker);
            if (isGameLoadFinished() && advanceGameTime && this.level != null) {
                this.level.update();
            }
            this.gameRenderer.update(this.deltaTracker);
            float worldPartialTicks = this.deltaTracker.getGameTimeDeltaPartialTick(false);
            pick(worldPartialTicks);
            profiler.popPush("extract");
            this.gameRenderer.gameRenderState().framerateLimit = this.framerateLimitTracker.getFramerateLimit();
            this.gameRenderer.extract(this.deltaTracker, advanceGameTime);
            if (ignored != null) {
                ignored.close();
            }
            ignored = this.levelRenderer.collectPerFrameRenderThreadGizmos();
            try {
                profiler.popPush("gpuAsync");
                RenderSystem.executePendingTasks();
                profiler.pop();
                this.gameRenderer.render();
                if (ignored != null) {
                    ignored.close();
                }
                profiler.push("swapchainBlit");
                if (this.windowSurface.isAcquired()) {
                    GpuTextureView colorTexture = this.gameRenderer.mainRenderTarget().getColorTextureView();
                    if (colorTexture == null) {
                        throw new IllegalStateException("Can't blit to screen, color texture doesn't exist yet");
                    }
                    this.windowSurface.blitFromTexture(RenderSystem.getDevice().createCommandEncoder(), colorTexture);
                }
                this.frameTimeNs = Util.getNanos() - renderStartTimer;
                if (recordGpuUtilization) {
                    this.timerQuery.endProfile();
                }
                if (this.tracyFrameCapture != null) {
                    profiler.popPush("tracyCapture");
                    this.tracyFrameCapture.upload();
                    this.tracyFrameCapture.capture(this.gameRenderer.mainRenderTarget());
                }
                profiler.popPush("submit");
                RenderSystem.getDevice().createCommandEncoder().submit();
                profiler.popPush("present");
                if (this.windowSurface.isAcquired()) {
                    this.windowSurface.present();
                }
                profiler.popPush("endFrame");
                if (this.tracyFrameCapture != null) {
                    this.tracyFrameCapture.endFrame();
                }
                RenderSystem.getDynamicUniforms().reset();
                this.levelRenderer.endFrame();
                profiler.popPush("frameLimiter");
                int framerateLimit = this.gameRenderer.gameRenderState().framerateLimit;
                if (framerateLimit < 260) {
                    FramerateLimiter.limitDisplayFPS(framerateLimit);
                }
                profiler.popPush("fpsUpdate");
                this.frames++;
                long currentTime = Util.getNanos();
                long frameDuration = currentTime - this.lastNanoTime;
                if (recordGpuUtilization) {
                    this.savedCpuDuration = frameDuration;
                }
                getDebugOverlay().logFrameDuration(frameDuration);
                this.lastNanoTime = currentTime;
                this.gpuUtilization = (this.timerQuery.get() * 100.0d) / this.savedCpuDuration;
                while (Util.getMillis() >= this.lastTime + 1000) {
                    fps = this.frames;
                    this.lastTime += 1000;
                    this.frames = 0;
                }
                profiler.pop();
            } finally {
            }
        } finally {
        }
    }

    private void pauseIfInactive() {
        if (this.window.isFocused() || !this.options.pauseOnLostFocus) {
            this.lastActiveTime = Util.getMillis();
        } else if (Util.getMillis() - this.lastActiveTime > 500) {
            pauseGame(false);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private ProfilerFiller constructProfiler(final boolean shouldCollectFrameProfile, final SingleTickProfiler tickProfiler) {
        ProfilerFiller result;
        if (!shouldCollectFrameProfile) {
            this.fpsPieProfiler.disable();
            if (!this.metricsRecorder.isRecording() && tickProfiler == null) {
                return InactiveProfiler.INSTANCE;
            }
        }
        if (shouldCollectFrameProfile) {
            if (!this.fpsPieProfiler.isEnabled()) {
                this.fpsPieRenderTicks = 0;
                this.fpsPieProfiler.enable();
            }
            this.fpsPieRenderTicks++;
            result = this.fpsPieProfiler.getFiller();
        } else {
            result = InactiveProfiler.INSTANCE;
        }
        if (this.metricsRecorder.isRecording()) {
            result = ProfilerFiller.combine(result, this.metricsRecorder.getProfiler());
        }
        return SingleTickProfiler.decorateFiller(result, tickProfiler);
    }

    private void finishProfilers(final boolean shouldCollectFrameProfile, final SingleTickProfiler tickProfiler) {
        if (tickProfiler != null) {
            tickProfiler.endTick();
        }
        ProfilerPieChart profilerPieChart = getDebugOverlay().getProfilerPieChart();
        if (shouldCollectFrameProfile) {
            profilerPieChart.setPieChartResults(this.fpsPieProfiler.getResults());
        } else {
            profilerPieChart.setPieChartResults(null);
        }
    }

    @Override // com.mojang.blaze3d.platform.WindowEventHandler
    public void framebufferSizeChanged() {
        invalidateSurfaceConfiguration();
        resizeGui();
    }

    @Override // com.mojang.blaze3d.platform.WindowEventHandler
    public void resizeGui() {
        int guiScale = this.window.calculateScale(this.options.guiScale().get().intValue(), isEnforceUnicode());
        this.window.setGuiScale(guiScale);
        if (this.gui.screen() != null) {
            this.gui.screen().resize(this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
        }
        this.mouseHandler.resyncMousePosition();
        this.mouseHandler.setIgnoreFirstMove();
    }

    @Override // com.mojang.blaze3d.platform.WindowEventHandler
    public void cursorEntered() {
        this.mouseHandler.cursorEntered();
    }

    @Override // com.mojang.blaze3d.platform.WindowEventHandler
    public void fullscreenStateChanged(final boolean fullscreen) {
        if (this.options.fullscreen().get().booleanValue() != fullscreen) {
            if (fullscreen && this.window != null) {
                this.options.exclusiveFullscreen().set(Boolean.valueOf(this.window.isExclusiveFullscreen()));
            }
            this.options.fullscreen().set(Boolean.valueOf(fullscreen));
            this.options.save();
            if (this.gui != null) {
                Screen screen = this.gui.screen();
                if (screen instanceof VideoSettingsScreen) {
                    VideoSettingsScreen videoSettingsScreen = (VideoSettingsScreen) screen;
                    videoSettingsScreen.updateFullscreenButton(fullscreen);
                }
            }
        }
    }

    public int getFps() {
        return fps;
    }

    public long getFrameTimeNs() {
        return this.frameTimeNs;
    }

    public void sendLowDiskSpaceWarning() {
        execute(() -> {
            SystemToast.onLowDiskSpace(this);
        });
    }

    private void emergencySave() {
        MemoryReserve.release();
        try {
            if (this.isLocalServer && this.singleplayerServer != null) {
                this.singleplayerServer.halt(true);
            }
            disconnectWithSavingScreen();
        } catch (Throwable th) {
        }
        System.gc();
    }

    public boolean debugClientMetricsStart(final Consumer<Component> debugFeedback) {
        Consumer<Path> whenClientMetricsRecordingFinished;
        if (this.metricsRecorder.isRecording()) {
            debugClientMetricsStop();
            return false;
        }
        Consumer<ProfileResults> onStopped = results -> {
            if (results == EmptyProfileResults.EMPTY) {
                return;
            }
            int ticks = results.getTickDuration();
            double durationInSeconds = results.getNanoDuration() / TimeUtil.NANOSECONDS_PER_SECOND;
            execute(() -> {
                debugFeedback.accept(Component.translatable("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", Double.valueOf(durationInSeconds)), Integer.valueOf(ticks), String.format(Locale.ROOT, "%.2f", Double.valueOf(ticks / durationInSeconds))));
            });
        };
        Consumer<Path> onFinished = profilePath -> {
            Component profilePathComponent = Component.literal(profilePath.toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(s -> {
                return s.withClickEvent(new ClickEvent.OpenFile(profilePath.getParent()));
            });
            execute(() -> {
                debugFeedback.accept(Component.translatable("debug.profiling.stop", profilePathComponent));
            });
        };
        SystemReport systemReport = fillSystemReport(new SystemReport(), this, this.languageManager, this.launchedVersion, this.options);
        Consumer<List<Path>> profileReports = logs -> {
            Path profilePath2 = archiveProfilingReport(systemReport, logs);
            onFinished.accept(profilePath2);
        };
        if (this.singleplayerServer == null) {
            whenClientMetricsRecordingFinished = path -> {
                profileReports.accept(ImmutableList.of(path));
            };
        } else {
            this.singleplayerServer.fillSystemReport(systemReport);
            CompletableFuture<Path> clientMetricRecordingResult = new CompletableFuture<>();
            CompletableFuture<Path> serverMetricRecordingResult = new CompletableFuture<>();
            CompletableFuture.allOf(clientMetricRecordingResult, serverMetricRecordingResult).thenRunAsync(() -> {
                profileReports.accept(ImmutableList.of((Path) clientMetricRecordingResult.join(), (Path) serverMetricRecordingResult.join()));
            }, (Executor) Util.ioPool());
            IntegratedServer integratedServer = this.singleplayerServer;
            Consumer<ProfileResults> consumer = ignored -> {
            };
            Objects.requireNonNull(serverMetricRecordingResult);
            integratedServer.startRecordingMetrics(consumer, (v1) -> {
                r2.complete(v1);
            });
            Objects.requireNonNull(clientMetricRecordingResult);
            whenClientMetricsRecordingFinished = (v1) -> {
                r0.complete(v1);
            };
        }
        this.metricsRecorder = ActiveMetricsRecorder.createStarted(new ClientMetricsSamplersProvider(Util.timeSource(), this.levelRenderer, this.levelExtractor), Util.timeSource(), Util.ioPool(), new MetricsPersister("client"), results2 -> {
            this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
            onStopped.accept(results2);
        }, whenClientMetricsRecordingFinished);
        return true;
    }

    private void debugClientMetricsStop() {
        this.metricsRecorder.end();
        if (this.singleplayerServer != null) {
            this.singleplayerServer.finishRecordingMetrics();
        }
    }

    private void debugClientMetricsCancel() {
        this.metricsRecorder.cancel();
        if (this.singleplayerServer != null) {
            this.singleplayerServer.cancelRecordingMetrics();
        }
    }

    private Path archiveProfilingReport(final SystemReport systemReport, final List<Path> profilingResultPaths) {
        String levelName;
        if (isLocalServer()) {
            levelName = getSingleplayerServer().getWorldData().getLevelName();
        } else {
            ServerData server = getCurrentServer();
            levelName = server != null ? server.name : "unknown";
        }
        try {
            String profilingName = String.format(Locale.ROOT, "%s-%s-%s", Util.getFilenameFormattedDateTime(), levelName, SharedConstants.getCurrentVersion().id());
            String zipFileName = FileUtil.findAvailableName(MetricsPersister.PROFILING_RESULTS_DIR, profilingName, ".zip");
            Path archivePath = MetricsPersister.PROFILING_RESULTS_DIR.resolve(zipFileName);
            try {
                FileZipper fileZipper = new FileZipper(archivePath);
                fileZipper.add(Paths.get("system.txt", new String[0]), systemReport.toLineSeparatedString());
                fileZipper.add(Paths.get("client", new String[0]).resolve(this.options.getFile().getName()), this.options.dumpOptionsForReport());
                Objects.requireNonNull(fileZipper);
                profilingResultPaths.forEach(this::add);
                fileZipper.close();
                return archivePath;
            } finally {
                for (Path path : profilingResultPaths) {
                    try {
                        FileUtils.forceDelete(path.toFile());
                    } catch (IOException e) {
                        LOGGER.warn("Failed to delete temporary profiling result {}", path, e);
                    }
                }
            }
        } catch (IOException e2) {
            throw new UncheckedIOException(e2);
        }
    }

    public void stop() {
        this.running = false;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void pauseGame(final boolean suppressPauseMenuIfWeReallyArePausing) {
        boolean canGameReallyBePaused = hasSingleplayerServer() && !this.singleplayerServer.isPublished();
        this.gui.setPauseScreen(suppressPauseMenuIfWeReallyArePausing, canGameReallyBePaused);
        if (this.player != null && this.player.isUsingItem()) {
            this.player.cancelUsingItem();
        }
    }

    private void continueAttack(final boolean down) {
        if (!down) {
            this.missTime = 0;
        }
        if (this.missTime > 0 || this.player.isUsingItem()) {
            return;
        }
        ItemStack heldItem = this.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (heldItem.has(DataComponents.PIERCING_WEAPON)) {
            return;
        }
        SwingAnimation swingAnimation = heldItem.getAttackAnimation();
        if (down && this.hitResult != null && this.hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) this.hitResult;
            BlockPos pos = blockHit.getBlockPos();
            if (!this.level.getBlockState(pos).isAir()) {
                Direction direction = blockHit.getDirection();
                if (this.gameMode.continueDestroyBlock(pos, direction)) {
                    this.player.swing(InteractionHand.MAIN_HAND, swingAnimation, false);
                    this.player.connection.send(ServerboundPunchPacket.INSTANCE);
                    return;
                }
                return;
            }
            return;
        }
        this.gameMode.stopDestroyBlock();
    }

    private boolean startAttack() {
        if (this.missTime > 0) {
            return false;
        }
        if (this.hitResult == null) {
            LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
            if (this.gameMode.hasMissTime()) {
                this.missTime = 10;
                return false;
            }
            return false;
        } else if (this.player.isHandsBusy()) {
            return false;
        } else {
            if (this.gameMode.isSpectator()) {
                HitResult hitResult = this.hitResult;
                if (hitResult instanceof EntityHitResult) {
                    EntityHitResult entityHitResult = (EntityHitResult) hitResult;
                    this.gameMode.spectate(entityHitResult.getEntity());
                    return true;
                }
                this.gameMode.spectatorNoAction();
                return true;
            }
            ItemStack heldItem = this.player.getItemInHand(InteractionHand.MAIN_HAND);
            if (!heldItem.isItemEnabled(this.level.enabledFeatures()) || this.player.cannotAttackWithItem(heldItem, 0)) {
                return false;
            }
            SwingAnimation attackAnimation = heldItem.getAttackAnimation();
            boolean endAttack = false;
            PiercingWeapon piercingWeapon = (PiercingWeapon) heldItem.get(DataComponents.PIERCING_WEAPON);
            if (piercingWeapon != null) {
                this.gameMode.piercingAttack(attackAnimation, piercingWeapon);
                return true;
            }
            switch (this.hitResult.getType()) {
                case ENTITY:
                    AttackRange customItemRange = (AttackRange) heldItem.get(DataComponents.ATTACK_RANGE);
                    if (customItemRange == null || customItemRange.isInRange(this.player, this.hitResult.getLocation())) {
                        this.gameMode.attack(this.player, ((EntityHitResult) this.hitResult).getEntity());
                        break;
                    }
                    break;
                case BLOCK:
                    BlockHitResult blockHit = (BlockHitResult) this.hitResult;
                    BlockPos pos = blockHit.getBlockPos();
                    if (!this.level.getBlockState(pos).isAir()) {
                        this.gameMode.startDestroyBlock(pos, blockHit.getDirection());
                        if (this.level.getBlockState(pos).isAir()) {
                            endAttack = true;
                            break;
                        }
                    }
                    break;
                case MISS:
                    if (this.gameMode.hasMissTime()) {
                        this.missTime = 10;
                    }
                    this.player.resetAttackStrengthTicker();
                    break;
            }
            this.player.swing(InteractionHand.MAIN_HAND, attackAnimation, false);
            this.player.connection.send(ServerboundPunchPacket.INSTANCE);
            return endAttack;
        }
    }

    private void startUseItem() {
        InteractionHand[] values;
        if (this.gameMode.isDestroying()) {
            return;
        }
        this.rightClickDelay = 4;
        if (this.player.isHandsBusy()) {
            return;
        }
        if (this.hitResult == null) {
            LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack heldItem = this.player.getItemInHand(hand);
            if (!heldItem.isItemEnabled(this.level.enabledFeatures())) {
                return;
            }
            SwingAnimation swingAnimation = heldItem.getInteractAnimation();
            if (this.hitResult != null) {
                switch (this.hitResult.getType()) {
                    case ENTITY:
                        EntityHitResult entityHit = (EntityHitResult) this.hitResult;
                        Entity entity = entityHit.getEntity();
                        if (!this.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
                            return;
                        }
                        if (this.player.isWithinEntityInteractionRange(entity, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)) {
                            InteractionResult result = this.gameMode.interact(this.player, entity, entityHit, hand);
                            if (result instanceof InteractionResult.Success) {
                                InteractionResult.Success success = (InteractionResult.Success) result;
                                if (success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
                                    this.player.swing(hand, swingAnimation, false);
                                    return;
                                }
                                return;
                            }
                        }
                        break;
                    case BLOCK:
                        BlockHitResult blockHit = (BlockHitResult) this.hitResult;
                        int oldCount = heldItem.getCount();
                        InteractionResult useResult = this.gameMode.useItemOn(this.player, hand, blockHit);
                        if (useResult instanceof InteractionResult.Success) {
                            InteractionResult.Success success2 = (InteractionResult.Success) useResult;
                            if (success2.swingSource() == InteractionResult.SwingSource.PREDICTED) {
                                this.player.swing(hand, swingAnimation, false);
                                if (heldItem.isEmpty()) {
                                    return;
                                }
                                if (heldItem.getCount() != oldCount || this.player.hasInfiniteMaterials()) {
                                    this.player.itemUsed(hand);
                                    return;
                                }
                                return;
                            }
                            return;
                        } else if (useResult instanceof InteractionResult.Fail) {
                            return;
                        }
                        break;
                }
            }
            if (!heldItem.isEmpty()) {
                InteractionResult useItemResult = this.gameMode.useItem(this.player, hand);
                if (useItemResult instanceof InteractionResult.Success) {
                    InteractionResult.Success success3 = (InteractionResult.Success) useItemResult;
                    if (success3.swingSource() == InteractionResult.SwingSource.PREDICTED) {
                        this.player.swing(hand, swingAnimation, false);
                    }
                    this.player.itemUsed(hand);
                    return;
                }
            }
        }
    }

    public MusicManager getMusicManager() {
        return this.musicManager;
    }

    public void tick() {
        this.clientTickCount++;
        if (this.level != null && !this.pause) {
            this.level.tickRateManager().tick();
        }
        if (this.rightClickDelay > 0) {
            this.rightClickDelay--;
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("gameMode");
        if (!this.pause && this.level != null) {
            this.gameMode.tick();
        }
        profiler.pop();
        pick(1.0f);
        this.tutorial.onLookAt(this.level, this.hitResult);
        profiler.push("gui");
        this.gui.tick();
        if (this.gui.screen() != null) {
            this.missTime = 10000;
        }
        if (this.gui.overlay() == null && this.gui.screen() == null) {
            profiler.popPush("Keybindings");
            handleKeybinds();
            if (this.missTime > 0) {
                this.missTime--;
            }
        }
        if (this.level != null) {
            if (!this.pause) {
                profiler.popPush("gameRenderer");
                this.gameRenderer.tick();
                profiler.popPush(StructureTemplate.ENTITIES_TAG);
                this.level.tickEntities();
                profiler.popPush("blockEntities");
                this.level.tickBlockEntities();
                if (this.player != null && !this.player.isRemoved()) {
                    profiler.popPush("playerSync");
                    this.player.sendChanges();
                }
            }
        } else if (this.gameRenderer.spectatedEntityPostEffect() != null) {
            this.gameRenderer.clearSpectatedEntityPostEffect();
        }
        this.musicManager.tick();
        this.soundManager.tick(this.pause);
        if (this.level != null) {
            if (!this.pause) {
                profiler.popPush("level");
                if (!this.options.joinedFirstServer && isMultiplayerServer()) {
                    this.gui.addSocialInteractionsToast();
                    this.options.joinedFirstServer = true;
                    this.options.save();
                }
                this.tutorial.tick();
                try {
                    this.level.tick(() -> {
                        return true;
                    });
                } catch (Throwable t) {
                    CrashReport report = CrashReport.forThrowable(t, "Exception in world tick");
                    if (this.level == null) {
                        CrashReportCategory levelCategory = report.addCategory("Affected level");
                        levelCategory.setDetail("Problem", "Level is null!");
                    } else {
                        this.level.fillReportDetails(report);
                    }
                    throw new ReportedException(report);
                }
            }
            profiler.popPush("animateTick");
            if (!this.pause && isLevelRunningNormally()) {
                this.level.animateTick(this.player.getBlockX(), this.player.getBlockY(), this.player.getBlockZ());
            }
            profiler.popPush("particles");
            if (!this.pause && isLevelRunningNormally()) {
                this.particleEngine.tick();
            }
            ClientPacketListener connection = getConnection();
            if (connection != null && !this.pause) {
                connection.send(ServerboundClientTickEndPacket.INSTANCE);
            }
        } else if (this.pendingConnection != null) {
            profiler.popPush("pendingConnection");
            this.pendingConnection.tick();
        }
        profiler.popPush("keyboard");
        this.keyboardHandler.tick();
        profiler.pop();
    }

    private boolean isLevelRunningNormally() {
        return this.level == null || this.level.tickRateManager().runsNormally();
    }

    public boolean isMultiplayerServer() {
        return !this.isLocalServer || (this.singleplayerServer != null && this.singleplayerServer.isPublished());
    }

    private void handleKeybinds() {
        while (this.options.keyTogglePerspective.consumeClick()) {
            CameraType previous = this.options.getCameraType();
            this.options.setCameraType(this.options.getCameraType().cycle());
            if (previous.isFirstPerson() != this.options.getCameraType().isFirstPerson()) {
                this.gameRenderer.checkEntityPostEffect(this.options.getCameraType().isFirstPerson() ? getCameraEntity() : null);
            }
        }
        while (this.options.keySmoothCamera.consumeClick()) {
            this.options.smoothCamera = !this.options.smoothCamera;
        }
        this.gui.handleKeybinds();
        while (this.options.keyToggleSpectatorShaderEffects.consumeClick()) {
            this.gameRenderer.toggleSpectatorPostEffect();
        }
        for (int i = 0; i < 9; i++) {
            boolean savePressed = this.options.keySaveHotbarActivator.isDown();
            boolean loadPressed = this.options.keyLoadHotbarActivator.isDown();
            if (this.options.keyHotbarSlots[i].consumeClick()) {
                if (this.player.isSpectator()) {
                    this.gui.hud.getSpectatorGui().onHotbarSelected(i);
                } else if (this.player.hasInfiniteMaterials() && this.gui.screen() == null && (loadPressed || savePressed)) {
                    CreativeModeInventoryScreen.handleHotbarLoadOrSave(this, i, loadPressed, savePressed);
                } else {
                    this.player.getInventory().setSelectedSlot(i);
                }
            }
        }
        while (this.options.keyInventory.consumeClick()) {
            if (this.gameMode.isServerControlledInventory()) {
                this.player.sendOpenInventory();
            } else {
                this.tutorial.onOpenInventory();
                if (this.player.hasInfiniteMaterials()) {
                    this.gui.setScreen(new CreativeModeInventoryScreen(this.player, this.player.connection.enabledFeatures(), this.options.operatorItemsTab().get().booleanValue()));
                } else {
                    this.gui.setScreen(new InventoryScreen(this.player));
                }
            }
        }
        while (this.options.keyQuickActions.consumeClick()) {
            getQuickActionsDialog().ifPresent(dialog -> {
                this.player.connection.showDialog(dialog, this.gui.screen());
            });
        }
        while (this.options.keySwapOffhand.consumeClick()) {
            if (!this.player.isSpectator()) {
                getConnection().send(new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
            }
        }
        while (this.options.keyDrop.consumeClick()) {
            if (!this.player.isSpectator()) {
                this.gameMode.dropItem(this.player, hasControlDown());
            }
        }
        boolean instantAttack = false;
        if (this.player.isUsingItem()) {
            if (!this.options.keyUse.isDown()) {
                this.gameMode.releaseUsingItem(this.player);
            }
            do {
            } while (this.options.keyAttack.consumeClick());
            do {
            } while (this.options.keyUse.consumeClick());
            do {
            } while (this.options.keyPickItem.consumeClick());
        } else {
            while (this.options.keyAttack.consumeClick()) {
                instantAttack |= startAttack();
            }
            while (this.options.keyUse.consumeClick()) {
                startUseItem();
            }
            while (this.options.keyPickItem.consumeClick()) {
                pickBlockOrEntity();
            }
            while (this.options.keySpectatorHotbar.consumeClick()) {
                if (this.player.isSpectator()) {
                    this.gui.hud.getSpectatorGui().onHotbarActionKeyPressed();
                }
            }
        }
        if (this.options.keyUse.isDown() && this.rightClickDelay == 0 && !this.player.isUsingItem()) {
            startUseItem();
        }
        continueAttack(this.gui.screen() == null && !instantAttack && this.options.keyAttack.isDown() && this.mouseHandler.isMouseGrabbed());
    }

    private Optional<Holder<Dialog>> getQuickActionsDialog() {
        Registry<Dialog> dialogRegistry = this.player.connection.registryAccess().lookupOrThrow((ResourceKey) Registries.DIALOG);
        return dialogRegistry.get(DialogTags.QUICK_ACTIONS).flatMap(quickActions -> {
            if (quickActions.size() == 0) {
                return Optional.empty();
            }
            if (quickActions.size() == 1) {
                return Optional.of(quickActions.get(0));
            }
            return dialogRegistry.get(Dialogs.QUICK_ACTIONS);
        });
    }

    public ClientTelemetryManager getTelemetryManager() {
        return this.telemetryManager;
    }

    public MetricsRecorder getMetricsRecorder() {
        return this.metricsRecorder;
    }

    public double getGpuUtilization() {
        return this.gpuUtilization;
    }

    public ProfileKeyPairManager getProfileKeyPairManager() {
        return this.profileKeyPairManager;
    }

    public WorldOpenFlows createWorldOpenFlows() {
        return new WorldOpenFlows(this, this.levelSource);
    }

    public void doWorldLoad(final LevelStorageSource.LevelStorageAccess levelSourceAccess, final PackRepository packRepository, final WorldStem worldStem, final Optional<GameRules> gameRules, final boolean newWorld) {
        disconnectWithProgressScreen();
        Instant worldLoadStart = Instant.now();
        LevelLoadTracker loadTracker = new LevelLoadTracker(newWorld ? 500L : 0L);
        LevelLoadingScreen screen = new LevelLoadingScreen(loadTracker, LevelLoadingScreen.Reason.OTHER);
        this.gui.setScreen(screen);
        int chunkStatusViewRadius = Math.max(5, 3) + ChunkLevel.RADIUS_AROUND_FULL_CHUNK + 1;
        try {
            levelSourceAccess.saveDataTag(worldStem.worldDataAndGenSettings().data());
            LevelLoadListener loadListener = LevelLoadListener.compose(loadTracker, LoggingLevelLoadListener.forSingleplayer());
            this.singleplayerServer = (IntegratedServer) MinecraftServer.spin(thread -> {
                return new IntegratedServer(thread, this, levelSourceAccess, packRepository, worldStem, gameRules, this.services, loadListener);
            });
            loadTracker.setServerChunkStatusView(this.singleplayerServer.createChunkLoadStatusView(chunkStatusViewRadius));
            this.isLocalServer = true;
            updateReportEnvironment(ReportEnvironment.local());
            this.quickPlayLog.setWorldData(QuickPlayLog.Type.SINGLEPLAYER, levelSourceAccess.getLevelId(), worldStem.worldDataAndGenSettings().data().getLevelName());
            ProfilerFiller profiler = Profiler.get();
            profiler.push("waitForServer");
            long tickLengthNs = TimeUnit.SECONDS.toNanos(1L) / 60;
            while (true) {
                if (!this.singleplayerServer.isReady() || this.gui.overlay() != null) {
                    long finishTime = Util.getNanos() + tickLengthNs;
                    RenderSystem.pumpEvents(this.sdlEventHandler);
                    screen.tick();
                    if (this.gui.overlay() != null) {
                        this.gui.overlay().tick();
                    }
                    renderFrame(false);
                    runAllTasks();
                    managedBlock(() -> {
                        return Util.getNanos() > finishTime;
                    });
                } else {
                    profiler.pop();
                    Duration worldLoadDuration = Duration.between(worldLoadStart, Instant.now());
                    SocketAddress socketAddress = this.singleplayerServer.getConnection().startMemoryChannel();
                    Connection connection = Connection.connectToLocalServer(socketAddress);
                    connection.initiateServerboundPlayConnection(ServerConnectionDetails.local(socketAddress), new ClientHandshakePacketListenerImpl(connection, this, null, null, newWorld, worldLoadDuration, component -> {
                    }, loadTracker, null));
                    connection.send(new ServerboundHelloPacket(getUser().getName(), getUser().getProfileId()));
                    this.pendingConnection = connection;
                    return;
                }
            }
        } catch (Throwable t) {
            CrashReport report = CrashReport.forThrowable(t, "Starting integrated server");
            CrashReportCategory category = report.addCategory("Starting integrated server");
            category.setDetail("Level ID", levelSourceAccess.getLevelId());
            category.setDetail("Level Name", () -> {
                return worldStem.worldDataAndGenSettings().data().getLevelName();
            });
            throw new ReportedException(report);
        }
    }

    public void setLevel(final ClientLevel level) {
        this.level = level;
        updateLevelInEngines(level);
    }

    public void disconnectFromWorld(final Component message) {
        boolean localServer = isLocalServer();
        ServerData currentServer = getCurrentServer();
        if (this.level != null) {
            this.level.disconnect(message);
        }
        if (localServer) {
            disconnectWithSavingScreen();
        } else {
            disconnectWithProgressScreen();
        }
        TitleScreen titleScreen = new TitleScreen();
        if (localServer) {
            this.gui.setScreen(titleScreen);
        } else if (currentServer != null && currentServer.isRealm()) {
            this.gui.setScreen(new RealmsMainScreen(titleScreen));
        } else {
            this.gui.setScreen(new JoinMultiplayerScreen(titleScreen));
        }
    }

    public void disconnectWithSavingScreen() {
        disconnect(new GenericMessageScreen(Gui.SAVING_LEVEL), false);
    }

    public void disconnectWithProgressScreen() {
        disconnectWithProgressScreen(true);
    }

    public void disconnectWithProgressScreen(final boolean stopSound) {
        disconnect(new ProgressScreen(true), false, stopSound);
    }

    public void disconnect(final Screen screen, final boolean keepResourcePacks) {
        disconnect(screen, keepResourcePacks, true);
    }

    public void disconnect(final Screen screen, final boolean keepResourcePacks, final boolean stopSound) {
        ClientPacketListener connection = getConnection();
        if (connection != null) {
            dropAllTasks();
            connection.close();
            if (!keepResourcePacks) {
                clearDownloadedResourcePacks();
            }
        }
        this.playerSocialManager.stopOnlineMode();
        if (this.metricsRecorder.isRecording()) {
            debugClientMetricsCancel();
        }
        IntegratedServer server = this.singleplayerServer;
        this.singleplayerServer = null;
        this.gameRenderer.resetData();
        this.gameMode = null;
        this.narrator.clear();
        this.gui.setClientLevelTeardownInProgress(true);
        try {
            if (this.level != null) {
                this.gui.hud.onDisconnected();
            }
            this.level = null;
            if (server != null) {
                server.halt(false);
                this.gui.setScreen(new GenericMessageScreen(Gui.SAVING_LEVEL));
                ProfilerFiller profiler = Profiler.get();
                profiler.push("waitForServer");
                while (!server.isShutdown()) {
                    RenderSystem.pumpEvents(this.sdlEventHandler);
                    renderFrame(false);
                }
                profiler.pop();
            }
            setScreenAndShow(screen);
            this.isLocalServer = false;
            updateLevelInEngines(null, stopSound);
            this.player = null;
            this.gui.setClientLevelTeardownInProgress(false);
        } catch (Throwable th) {
            this.gui.setClientLevelTeardownInProgress(false);
            throw th;
        }
    }

    public void clearDownloadedResourcePacks() {
        this.downloadedPackSource.cleanupAfterDisconnect();
        runAllTasks();
    }

    public void clearClientLevel(final Screen screen) {
        ClientPacketListener connection = getConnection();
        if (connection != null) {
            connection.clearLevel();
        }
        if (this.metricsRecorder.isRecording()) {
            debugClientMetricsCancel();
        }
        this.gameRenderer.resetData();
        this.gameMode = null;
        this.narrator.clear();
        this.gui.setClientLevelTeardownInProgress(true);
        try {
            setScreenAndShow(screen);
            this.gui.hud.onDisconnected();
            this.level = null;
            updateLevelInEngines(null);
            this.player = null;
        } finally {
            this.gui.setClientLevelTeardownInProgress(false);
        }
    }

    public void setScreenAndShow(final Screen screen) {
        Zone ignored = Profiler.get().zone("forcedTick");
        try {
            this.gui.setScreen(screen);
            renderFrame(false);
            if (ignored != null) {
                ignored.close();
            }
        } catch (Throwable th) {
            if (ignored != null) {
                try {
                    ignored.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private void updateLevelInEngines(final ClientLevel level) {
        updateLevelInEngines(level, true);
    }

    private void updateLevelInEngines(final ClientLevel level, final boolean stopSound) {
        String name;
        if (stopSound) {
            this.soundManager.stop();
        }
        setCameraEntity(null);
        this.pendingConnection = null;
        this.levelExtractor.setLevel(level);
        this.particleEngine.setLevel(level);
        this.gameRenderer.setLevel(level);
        updateTitle();
        if (this.tracyLevelSection != null) {
            this.tracyLevelSection.close();
            this.tracyLevelSection = null;
        }
        if (level != null) {
            if (isLocalServer()) {
                if (isMultiplayerServer()) {
                    name = "Multiplayer (host)";
                } else {
                    name = "Singleplayer";
                }
            } else {
                name = "Multiplayer (client)";
            }
            this.tracyLevelSection = TRACY_CURRENT_LEVEL.enterSection(name);
        }
    }

    private UserApiService.UserProperties userProperties() {
        return this.userPropertiesFuture.join();
    }

    public boolean telemetryOptInExtra() {
        return extraTelemetryAvailable() && this.options.telemetryOptInExtra().get().booleanValue();
    }

    public boolean extraTelemetryAvailable() {
        return allowsTelemetry() && userProperties().flag(UserApiService.UserFlag.OPTIONAL_TELEMETRY_AVAILABLE);
    }

    public boolean allowsTelemetry() {
        if (DevUtil.IS_RUNNING_IN_IDE && !SharedConstants.DEBUG_FORCE_TELEMETRY) {
            return false;
        }
        return userProperties().flag(UserApiService.UserFlag.TELEMETRY_ENABLED);
    }

    public boolean allowsMultiplayer() {
        return this.allowsMultiplayer && userProperties().flag(UserApiService.UserFlag.SERVERS_ALLOWED) && multiplayerBan() == null && !isNameBanned();
    }

    public boolean allowsRealms() {
        return userProperties().flag(UserApiService.UserFlag.REALMS_ALLOWED) && multiplayerBan() == null;
    }

    public boolean friendsEnabled() {
        return userProperties().flag(UserApiService.UserFlag.FRIENDS_ENABLED) && !this.offlineDeveloperMode;
    }

    public boolean handleGlobalKeyPress(final InputConstants.Key key, final boolean controlDown) {
        if (this.options.keyDebugModifier.isDown()) {
            return false;
        }
        if (this.options.keyFullscreen.matches(key)) {
            toggleFullscreen();
            return true;
        } else if (this.options.keyScreenshot.matches(key)) {
            Screenshot.grab(this, controlDown);
            return true;
        } else {
            Screen current = this.gui.screen();
            if ((current == null || !current.isInputCaptured()) && this.options.keyFriends.matches(key)) {
                return toggleFriendsScreen();
            }
            return false;
        }
    }

    private void toggleFullscreen() {
        boolean fullscreen = !this.options.fullscreen().get().booleanValue();
        this.options.fullscreen().set(Boolean.valueOf(fullscreen));
        this.options.save();
        if (this.gui != null) {
            Screen screen = this.gui.screen();
            if (screen instanceof VideoSettingsScreen) {
                VideoSettingsScreen videoSettingsScreen = (VideoSettingsScreen) screen;
                videoSettingsScreen.updateFullscreenButton(fullscreen);
            }
        }
    }

    private boolean toggleFriendsScreen() {
        if (isDemo() || isOfflineDeveloperMode()) {
            return false;
        }
        Screen current = this.gui.screen();
        if (current instanceof FriendsOverlayScreen) {
            FriendsOverlayScreen friends = (FriendsOverlayScreen) current;
            friends.onClose();
            return true;
        } else if (current == null || (current instanceof TitleScreen) || (current instanceof PauseScreen)) {
            OnlineOptionsScreen.confirmFriendsListEnabled(this, () -> {
                this.gui.setScreen(new FriendsOverlayScreen(this, current));
            }, current);
            return true;
        } else {
            return false;
        }
    }

    public boolean allowFriendRequests() {
        return userProperties().flag(UserApiService.UserFlag.ACCEPT_FRIEND_INVITES);
    }

    public boolean allowChatOnlyWithFriend() {
        return SharedConstants.DEBUG_CHAT_FRIENDS_ONLY || userProperties().flag(UserApiService.UserFlag.CHAT_FRIENDS_ONLY);
    }

    public BanDetails multiplayerBan() {
        return (BanDetails) userProperties().bannedScopes().get("MULTIPLAYER");
    }

    public boolean isNameBanned() {
        ProfileResult result = this.profileFuture.getNow(null);
        return result != null && result.actions().contains(ProfileActionType.FORCED_NAME_CHANGE);
    }

    public boolean isBlocked(final UUID uuid) {
        return !isLocalOrUnknownPlayer(uuid) && this.playerSocialManager.shouldHideMessageFrom(uuid);
    }

    public boolean isFriendOnlyRestricted(final UUID uuid) {
        if (!allowChatOnlyWithFriend()) {
            return false;
        }
        ClientPacketListener conn = getConnection();
        if (conn == null || !conn.getLocalGameProfile().id().equals(uuid)) {
            return (getPlayerSocialManager().isFriendListEnabled() && getPlayerSocialManager().isFriend(uuid)) ? false : true;
        }
        return false;
    }

    private boolean isLocalOrUnknownPlayer(final UUID uuid) {
        if (uuid.equals(Util.NIL_UUID)) {
            return true;
        }
        return this.player != null && uuid.equals(this.player.getUUID());
    }

    public ChatAbilities computeChatAbilities() {
        ChatAbilities.Builder builder = new ChatAbilities.Builder();
        ChatVisiblity visiblityOption = this.options.chatVisibility().get();
        if (visiblityOption == ChatVisiblity.HIDDEN) {
            builder.addRestriction(ChatRestriction.CHAT_AND_COMMANDS_DISABLED_BY_OPTIONS);
        } else if (visiblityOption == ChatVisiblity.SYSTEM) {
            builder.addRestriction(ChatRestriction.CHAT_DISABLED_BY_OPTIONS);
        }
        if (isMultiplayerServer()) {
            if (!this.allowsChat) {
                builder.addRestriction(ChatRestriction.DISABLED_BY_LAUNCHER);
            }
            if (SharedConstants.DEBUG_CHAT_DISABLED || !userProperties().flag(UserApiService.UserFlag.CHAT_ALLOWED)) {
                builder.addRestriction(ChatRestriction.DISABLED_BY_PROFILE);
            }
        }
        return builder.build();
    }

    public final boolean isDemo() {
        return this.demo;
    }

    public final boolean canSwitchGameMode() {
        return (this.player == null || this.gameMode == null) ? false : true;
    }

    public boolean canUseRestrictedDebugFeatures() {
        return SharedConstants.DEBUG_ENABLED || DevUtil.IS_RUNNING_IN_IDE;
    }

    public ClientPacketListener getConnection() {
        if (this.player == null) {
            return null;
        }
        return this.player.connection;
    }

    public CrashReport fillReport(final CrashReport report) {
        SystemReport systemReport = report.getSystemReport();
        try {
            fillSystemReport(systemReport, this, this.languageManager, this.launchedVersion, this.options);
            fillUptime(report.addCategory("Uptime"));
            CrashReportCategory addCategory = report.addCategory("Window");
            Window window = this.window;
            Objects.requireNonNull(window);
            addCategory.setDetail("Error section", this::getErrorSection);
            if (this.level != null) {
                this.level.fillReportDetails(report);
            }
            if (this.singleplayerServer != null) {
                this.singleplayerServer.fillSystemReport(systemReport);
            }
            this.reloadStateTracker.fillCrashReport(report);
        } catch (Throwable t) {
            LOGGER.error("Failed to collect details", t);
        }
        return report;
    }

    public static void fillReport(final Minecraft minecraft, final LanguageManager languageManager, final String launchedVersion, final Options options, final CrashReport report) {
        SystemReport system = report.getSystemReport();
        fillSystemReport(system, minecraft, languageManager, launchedVersion, options);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String formatSeconds(final double timeInSeconds) {
        return String.format(Locale.ROOT, "%.3fs", Double.valueOf(timeInSeconds));
    }

    private void fillUptime(final CrashReportCategory category) {
        category.setDetail("JVM uptime", () -> {
            return formatSeconds(ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0d);
        });
        category.setDetail("Wall uptime", () -> {
            return formatSeconds((System.currentTimeMillis() - this.clientStartTimeMs) / 1000.0d);
        });
        category.setDetail("High-res time", () -> {
            return formatSeconds(Util.getMillis() / 1000.0d);
        });
        category.setDetail("Client ticks", () -> {
            return String.format(Locale.ROOT, "%d ticks / %.3fs", Long.valueOf(this.clientTickCount), Double.valueOf(this.clientTickCount / 20.0d));
        });
    }

    private static SystemReport fillSystemReport(final SystemReport systemReport, final Minecraft minecraft, final LanguageManager languageManager, final String launchedVersion, final Options options) {
        String gpuWarnings;
        systemReport.setDetail("Launched Version", () -> {
            return launchedVersion;
        });
        String launcherBrand = getLauncherBrand();
        if (launcherBrand != null) {
            systemReport.setDetail("Launcher name", launcherBrand);
        }
        systemReport.setDetail("Backend library", RenderSystem::getBackendDescription);
        systemReport.setDetail("Window size", () -> {
            return minecraft != null ? minecraft.window.getWidth() + "x" + minecraft.window.getHeight() : "<not initialized>";
        });
        systemReport.setDetail("Surface Info", () -> {
            if (minecraft == null || minecraft.windowSurface == null) {
                return "<no surface>";
            }
            StringBuilder builder = new StringBuilder();
            if (minecraft.windowSurface.isDXGI()) {
                builder.append("DXGI, ");
            }
            if (minecraft.windowSurface.isAcquired()) {
                builder.append("acquired, ");
            }
            if (minecraft.windowSurface.isSuboptimal()) {
                builder.append("suboptimal, ");
            }
            if (minecraft.windowSurface.currentConfiguration().isEmpty()) {
                builder.append("unconfigured");
            } else {
                GpuSurface.Configuration config = minecraft.windowSurface.currentConfiguration().get();
                builder.append(config.presentMode()).append(ComponentUtils.DEFAULT_SEPARATOR_TEXT);
                builder.append(config.width()).append(" x ").append(config.height());
            }
            return builder.toString();
        });
        systemReport.setDetail("SDL Platform", Window::getPlatform);
        GpuDevice device = RenderSystem.tryGetDevice();
        DeviceInfo deviceInfo = device == null ? null : device.getDeviceInfo();
        if (deviceInfo != null) {
            systemReport.setDetail("Graphics Device", deviceInfo.name());
            systemReport.setDetail("Graphics Backend", deviceInfo.backendName());
            systemReport.setDetail("Graphics Vendor", deviceInfo.vendorName());
            systemReport.setDetail("Graphics Drivers", deviceInfo.driverInfo());
            systemReport.setDetail("Graphics Device Extensions", String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, deviceInfo.underlyingExtensions()));
            systemReport.setDetail("Graphics Device Type", deviceInfo.type().toString());
            systemReport.setDetail("Graphics Device Features", deviceInfo.features().toString());
        } else {
            systemReport.setDetail("Graphics Device", "<none>");
        }
        if (minecraft != null && minecraft.backendCreationException != null) {
            BackendCreationException exception = minecraft.backendCreationException;
            systemReport.setDetail("Backend failure message", exception.getMessage());
            systemReport.setDetail("Backend failure reason", exception.getReason().displayName());
            systemReport.setDetail("Backend failure missing capabilities", String.join(ComponentUtils.DEFAULT_SEPARATOR_TEXT, exception.getMissingCapabilities()));
        }
        systemReport.setDetail("GL debug messages", () -> {
            if (device == null) {
                return "<no renderer available>";
            }
            if (device.isDebuggingEnabled()) {
                return String.join(SigningCryptoUtils.MIME_LINE_SEPARATOR, device.getLastDebugMessages());
            }
            return "<debugging unavailable>";
        });
        systemReport.setDetail("Is Modded", () -> {
            return checkModStatus().fullDescription();
        });
        systemReport.setDetail("Universe", () -> {
            return minecraft != null ? Long.toHexString(minecraft.canary) : "404";
        });
        systemReport.setDetail("Type", "Client");
        if (options != null) {
            if (minecraft != null && (gpuWarnings = minecraft.getGpuWarnlistManager().getAllWarnings()) != null) {
                systemReport.setDetail("GPU Warnings", gpuWarnings);
            }
            systemReport.setDetail("Transparency", options.improvedTransparency().get().booleanValue() ? "shader" : "regular");
            systemReport.setDetail("Render Distance", options.getEffectiveRenderDistance() + "/" + String.valueOf(options.renderDistance().get()) + " chunks");
            systemReport.setDetail("Narrator config", options.narrator().get().toString());
        }
        if (minecraft != null) {
            systemReport.setDetail("Narrator status", () -> {
                return Boolean.valueOf(minecraft.narrator.isActive());
            });
            systemReport.setDetail("Resource Packs", () -> {
                return PackRepository.displayPackList(minecraft.getResourcePackRepository().getSelectedPacks());
            });
            systemReport.setDetail("Sound Cache", () -> {
                SoundBufferLibrary.DebugOutput.Counter counter = new SoundBufferLibrary.DebugOutput.Counter();
                minecraft.getSoundManager().getSoundCacheDebugStats(counter);
                return String.format(Locale.ROOT, "%d bytes in %d buffers", Long.valueOf(counter.totalSize()), Integer.valueOf(counter.totalCount()));
            });
        }
        if (languageManager != null) {
            systemReport.setDetail("Current Language", () -> {
                return languageManager.getSelected();
            });
        }
        systemReport.setDetail("Locale", String.valueOf(Locale.getDefault()));
        systemReport.setDetail("System encoding", () -> {
            return System.getProperty("sun.jnu.encoding", "<not set>");
        });
        systemReport.setDetail("File encoding", () -> {
            return System.getProperty("file.encoding", "<not set>");
        });
        systemReport.setDetail("CPU", DebugEntrySystemSpecs::getCpuInfo);
        return systemReport;
    }

    public static Minecraft getInstance() {
        return instance;
    }

    public CompletableFuture<Void> delayTextureReload() {
        return submit(this::reloadResourcePacks).thenCompose((Function<? super V, ? extends CompletionStage<U>>) result -> {
            return result;
        });
    }

    public void updateReportEnvironment(final ReportEnvironment environment) {
        if (!this.reportingContext.matches(environment)) {
            this.reportingContext = ReportingContext.create(environment, this.userApiService);
        }
    }

    public ServerData getCurrentServer() {
        return (ServerData) Optionull.map(getConnection(), (v0) -> {
            return v0.getServerData();
        });
    }

    public boolean isLocalServer() {
        return this.isLocalServer;
    }

    public boolean hasSingleplayerServer() {
        return this.isLocalServer && this.singleplayerServer != null;
    }

    public IntegratedServer getSingleplayerServer() {
        return this.singleplayerServer;
    }

    public boolean isLocalPlayer(final UUID profileId) {
        return profileId.equals(getUser().getProfileId());
    }

    public User getUser() {
        return this.user;
    }

    public ProfileResult getProfileResult() {
        return this.profileFuture.join();
    }

    public GameProfile getGameProfile() {
        ProfileResult profileResult = this.profileFuture.join();
        if (profileResult != null) {
            return profileResult.profile();
        }
        return new GameProfile(this.user.getProfileId(), this.user.getName());
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public TextureManager getTextureManager() {
        return this.textureManager;
    }

    public ShaderManager getShaderManager() {
        return this.shaderManager;
    }

    public ResourceManager getResourceManager() {
        return this.resourceManager;
    }

    public PackRepository getResourcePackRepository() {
        return this.resourcePackRepository;
    }

    public VanillaPackResources getVanillaPackResources() {
        return this.vanillaPackResources;
    }

    public DownloadedPackSource getDownloadedPackSource() {
        return this.downloadedPackSource;
    }

    public Path getResourcePackDirectory() {
        return this.resourcePackDirectory;
    }

    public LanguageManager getLanguageManager() {
        return this.languageManager;
    }

    public boolean isPaused() {
        return this.pause;
    }

    public GpuWarnlistManager getGpuWarnlistManager() {
        return this.gpuWarnlistManager;
    }

    public SoundManager getSoundManager() {
        return this.soundManager;
    }

    public Music getSituationalMusic() {
        Music screenMusic = (Music) Optionull.map(this.gui.screen(), (v0) -> {
            return v0.getBackgroundMusic();
        });
        if (screenMusic != null) {
            return screenMusic;
        }
        Camera camera = this.gameRenderer.mainCamera();
        if (this.player != null) {
            Level playerLevel = this.player.level();
            if (playerLevel.dimension() == Level.END && this.gui.hud.getBossOverlay().shouldPlayMusic()) {
                return Musics.END_BOSS;
            }
            BackgroundMusic backgroundMusic = (BackgroundMusic) camera.attributeProbe().getValue(EnvironmentAttributes.BACKGROUND_MUSIC, 1.0f);
            boolean isCreative = this.player.getAbilities().instabuild && this.player.getAbilities().mayfly;
            boolean isUnderwater = this.player.isUnderWater();
            return backgroundMusic.select(isCreative, isUnderwater).orElse(null);
        }
        return Musics.MENU;
    }

    public float getMusicVolume() {
        if (this.gui.screen() != null && this.gui.screen().getBackgroundMusic() != null) {
            return 1.0f;
        }
        return ((Float) this.gameRenderer.mainCamera().attributeProbe().getValue(EnvironmentAttributes.MUSIC_VOLUME, 1.0f)).floatValue();
    }

    public Services services() {
        return this.services;
    }

    public SkinManager getSkinManager() {
        return this.skinManager;
    }

    public Entity getCameraEntity() {
        return this.gameRenderer.mainCamera().entity();
    }

    public void setCameraEntity(final Entity cameraEntity) {
        this.gameRenderer.mainCamera().setEntity(cameraEntity);
        this.gameRenderer.checkEntityPostEffect(cameraEntity);
    }

    public boolean shouldEntityAppearGlowing(final Entity entity) {
        return entity.isCurrentlyGlowing() || (this.player != null && this.player.isSpectator() && this.options.keySpectatorOutlines.isDown() && entity.is((Entity) EntityTypes.PLAYER));
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    public Thread getRunningThread() {
        return this.gameThread;
    }

    @Override // net.minecraft.util.thread.TaskScheduler
    public Runnable wrapRunnable(final Runnable runnable) {
        return runnable;
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected boolean shouldRun(final Runnable task) {
        return true;
    }

    public EntityRenderDispatcher getEntityRenderDispatcher() {
        return this.entityRenderDispatcher;
    }

    public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
        return this.blockEntityRenderDispatcher;
    }

    public MapRenderer getMapRenderer() {
        return this.mapRenderer;
    }

    public DataFixer getFixerUpper() {
        return this.fixerUpper;
    }

    public DeltaTracker getDeltaTracker() {
        return this.deltaTracker;
    }

    public BlockColors getBlockColors() {
        return this.blockColors;
    }

    public boolean showOnlyReducedInfo() {
        return (this.player != null && this.player.isReducedDebugInfo()) || this.options.reducedDebugInfo().get().booleanValue();
    }

    public Tutorial getTutorial() {
        return this.tutorial;
    }

    public boolean isWindowActive() {
        return this.window.isFocused();
    }

    public HotbarManager getHotbarManager() {
        return this.hotbarManager;
    }

    public ModelManager getModelManager() {
        return this.modelManager;
    }

    public AtlasManager getAtlasManager() {
        return this.atlasManager;
    }

    public PalettedTextureManager getPalettedTextureManager() {
        return this.palettedTextureManager;
    }

    public MapTextureManager getMapTextureManager() {
        return this.mapTextureManager;
    }

    public Component grabPanoramixScreenshot(final File folder) {
        int ow = this.window.getWidth();
        int oh = this.window.getHeight();
        RenderTarget target = this.gameRenderer.mainRenderTarget();
        float xRot = this.player.getXRot();
        float yRot = this.player.getYRot();
        float xRotO = this.player.xRotO;
        float yRotO = this.player.yRotO;
        this.gameRenderer.setRenderBlockOutline(false);
        Camera camera = this.gameRenderer.mainCamera();
        try {
            try {
                camera.enablePanoramicMode();
                this.window.setWidth(4096);
                this.window.setHeight(4096);
                target.resize(4096, 4096);
                for (int i = 0; i < 6; i++) {
                    switch (i) {
                        case 0:
                            this.player.setYRot(yRot);
                            this.player.setXRot(0.0f);
                            break;
                        case 1:
                            this.player.setYRot((yRot + 90.0f) % 360.0f);
                            this.player.setXRot(0.0f);
                            break;
                        case 2:
                            this.player.setYRot((yRot + 180.0f) % 360.0f);
                            this.player.setXRot(0.0f);
                            break;
                        case 3:
                            this.player.setYRot((yRot - 90.0f) % 360.0f);
                            this.player.setXRot(0.0f);
                            break;
                        case 4:
                            this.player.setYRot(yRot);
                            this.player.setXRot(-90.0f);
                            break;
                        case 5:
                        default:
                            this.player.setYRot(yRot);
                            this.player.setXRot(90.0f);
                            break;
                    }
                    this.player.yRotO = this.player.getYRot();
                    this.player.xRotO = this.player.getXRot();
                    this.gameRenderer.update(DeltaTracker.ONE);
                    this.gameRenderer.extract(DeltaTracker.ONE, true);
                    this.gameRenderer.renderLevel();
                    try {
                        Thread.sleep(10L);
                    } catch (InterruptedException e) {
                    }
                    Screenshot.grab(folder, "panorama_" + i + ".png", target, 4, component -> {
                    });
                }
                Component name = Component.literal(folder.getName()).withStyle(ChatFormatting.UNDERLINE).withStyle(s -> {
                    return s.withClickEvent(new ClickEvent.OpenFile(folder.getAbsoluteFile()));
                });
                MutableComponent translatable = Component.translatable("screenshot.success", name);
                this.player.setXRot(xRot);
                this.player.setYRot(yRot);
                this.player.xRotO = xRotO;
                this.player.yRotO = yRotO;
                this.gameRenderer.setRenderBlockOutline(true);
                this.window.setWidth(ow);
                this.window.setHeight(oh);
                target.resize(ow, oh);
                camera.disablePanoramicMode();
                return translatable;
            } catch (Exception e2) {
                LOGGER.error("Couldn't save image", e2);
                MutableComponent translatable2 = Component.translatable("screenshot.failure", e2.getMessage());
                this.player.setXRot(xRot);
                this.player.setYRot(yRot);
                this.player.xRotO = xRotO;
                this.player.yRotO = yRotO;
                this.gameRenderer.setRenderBlockOutline(true);
                this.window.setWidth(ow);
                this.window.setHeight(oh);
                target.resize(ow, oh);
                camera.disablePanoramicMode();
                return translatable2;
            }
        } catch (Throwable th) {
            this.player.setXRot(xRot);
            this.player.setYRot(yRot);
            this.player.xRotO = xRotO;
            this.player.yRotO = yRotO;
            this.gameRenderer.setRenderBlockOutline(true);
            this.window.setWidth(ow);
            this.window.setHeight(oh);
            target.resize(ow, oh);
            camera.disablePanoramicMode();
            throw th;
        }
    }

    public PlayerSocialManager getPlayerSocialManager() {
        return this.playerSocialManager;
    }

    public Window getWindow() {
        return this.window;
    }

    public TextInputManager textInputManager() {
        return this.textInputManager;
    }

    public void onTextInputFocusChange(final GuiEventListener element, final boolean isFocused) {
        this.textInputManager.onTextInputFocusChange(element, isFocused);
        if (this.gui.screen() != null) {
            if (isFocused) {
                this.keyboardHandler.resubmitLastPreeditEvent(element);
            } else {
                KeyboardHandler.submitPreeditEvent(element, null);
            }
        }
    }

    public GpuSurface windowSurface() {
        return this.windowSurface;
    }

    public FramerateLimitTracker getFramerateLimitTracker() {
        return this.framerateLimitTracker;
    }

    public DebugScreenOverlay getDebugOverlay() {
        return this.gui.hud.getDebugOverlay();
    }

    public void updateMaxMipLevel(final int mipmapLevels) {
        this.atlasManager.updateMaxMipLevel(mipmapLevels);
    }

    public EntityModelSet getEntityModels() {
        return this.modelManager.entityModels().get();
    }

    public boolean isTextFilteringEnabled() {
        return userProperties().flag(UserApiService.UserFlag.PROFANITY_FILTER_ENABLED);
    }

    public void prepareForMultiplayer() {
        this.playerSocialManager.startOnlineMode();
        getProfileKeyPairManager().prepareKeyPair();
    }

    public InputType getLastInputType() {
        return this.lastInputType;
    }

    public void setLastInputType(final InputType lastInputType) {
        this.lastInputType = lastInputType;
        this.mouseHandler.onInputTypeChanged(lastInputType);
    }

    public GameNarrator getNarrator() {
        return this.narrator;
    }

    public ReportingContext getReportingContext() {
        return this.reportingContext;
    }

    public RealmsDataFetcher realmsDataFetcher() {
        return this.realmsDataFetcher;
    }

    public QuickPlayLog quickPlayLog() {
        return this.quickPlayLog;
    }

    public DirectoryValidator directoryValidator() {
        return this.directoryValidator;
    }

    public PlayerSkinRenderCache playerSkinRenderCache() {
        return this.playerSkinRenderCache;
    }

    public ProfileResolver localProfileResolver() {
        return this.localProfileResolver;
    }

    private float getTickTargetMillis(final float defaultTickTargetMillis) {
        if (this.level != null) {
            TickRateManager manager = this.level.tickRateManager();
            if (manager.runsNormally()) {
                return Math.max(defaultTickTargetMillis, manager.millisecondsPerTick());
            }
        }
        return defaultTickTargetMillis;
    }

    public ItemModelResolver getItemModelResolver() {
        return this.itemModelResolver;
    }

    public boolean canInterruptScreen() {
        return this.gui.canInterruptScreen();
    }

    public void invalidateSurfaceConfiguration() {
        this.windowSurfaceNeedsReconfiguring = true;
    }

    public static String getLauncherBrand() {
        return System.getProperty("minecraft.launcher.brand");
    }

    public PacketProcessor packetProcessor() {
        return this.packetProcessor;
    }

    public Gizmos.TemporaryCollection collectPerTickGizmos() {
        return Gizmos.withCollector(this.perTickGizmos);
    }

    public Collection<SimpleGizmoCollector.GizmoInstance> getPerTickGizmos() {
        return this.drainedLatestTickGizmos;
    }

    private void pick(final float partialTicks) {
        Entity entity;
        Entity cameraEntity = getCameraEntity();
        if (cameraEntity == null || this.level == null || this.player == null) {
            return;
        }
        Profiler.get().push("pick");
        this.hitResult = this.player.raycastHitResult(partialTicks, cameraEntity);
        HitResult hitResult = this.hitResult;
        if (hitResult instanceof EntityHitResult) {
            EntityHitResult entityHitResult = (EntityHitResult) hitResult;
            entity = entityHitResult.getEntity();
        } else {
            entity = null;
        }
        this.crosshairPickEntity = entity;
        Profiler.get().pop();
    }

    public void showDebugChat(final Component message) {
        this.gui.hud.getChat().addClientSystemMessage(message);
        getNarrator().saySystemQueued(message);
    }
}
