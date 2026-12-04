package net.minecraft.client.main;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.mojang.blaze3d.TracyBootstrap;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.platform.ClientShutdownWatchdog;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.NativeLibrariesBootstrap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.util.UndashedUuid;
import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.NonOptionArgumentSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import joptsimple.OptionSpecBuilder;
import joptsimple.util.EnumConverter;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.Optionull;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.client.ClientBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.client.User;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.world.entity.Display;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/main/Main.class */
public class Main {
    static {
        System.setProperty("java.awt.headless", SnbtOperations.BUILTIN_TRUE);
    }

    public static void main(final String[] args) {
        try {
            SharedConstants.tryDetectVersion();
            try {
                OptionParser parser = new OptionParser();
                parser.allowsUnrecognizedOptions();
                parser.accepts("demo");
                parser.accepts("disableMultiplayer");
                parser.accepts("disableChat");
                parser.accepts("fullscreen");
                parser.accepts("checkGlErrors");
                OptionSpecBuilder accepts = parser.accepts("renderDebugLabels");
                OptionSpecBuilder accepts2 = parser.accepts("vulkanValidation");
                ArgumentAcceptingOptionSpec withValuesConvertedBy = parser.accepts("graphicsBackend").withRequiredArg().withValuesConvertedBy(new EnumConverter<PreferredGraphicsApi>(PreferredGraphicsApi.class) { // from class: net.minecraft.client.main.Main.1
                });
                OptionSpecBuilder accepts3 = parser.accepts("jfrProfile");
                OptionSpecBuilder accepts4 = parser.accepts("tracy");
                OptionSpecBuilder accepts5 = parser.accepts("tracyNoImages");
                ArgumentAcceptingOptionSpec withRequiredArg = parser.accepts("quickPlayPath").withRequiredArg();
                ArgumentAcceptingOptionSpec withOptionalArg = parser.accepts("quickPlaySingleplayer").withOptionalArg();
                ArgumentAcceptingOptionSpec withRequiredArg2 = parser.accepts("quickPlayMultiplayer").withRequiredArg();
                ArgumentAcceptingOptionSpec withRequiredArg3 = parser.accepts("quickPlayRealms").withRequiredArg();
                ArgumentAcceptingOptionSpec defaultsTo = parser.accepts("gameDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."), new File[0]);
                ArgumentAcceptingOptionSpec ofType = parser.accepts("assetsDir").withRequiredArg().ofType(File.class);
                ArgumentAcceptingOptionSpec ofType2 = parser.accepts("resourcePackDir").withRequiredArg().ofType(File.class);
                ArgumentAcceptingOptionSpec withRequiredArg4 = parser.accepts("proxyHost").withRequiredArg();
                ArgumentAcceptingOptionSpec ofType3 = parser.accepts("proxyPort").withRequiredArg().defaultsTo("8080", new String[0]).ofType(Integer.class);
                ArgumentAcceptingOptionSpec withRequiredArg5 = parser.accepts("proxyUser").withRequiredArg();
                ArgumentAcceptingOptionSpec withRequiredArg6 = parser.accepts("proxyPass").withRequiredArg();
                ArgumentAcceptingOptionSpec defaultsTo2 = parser.accepts("username").withRequiredArg().defaultsTo("Player" + (System.currentTimeMillis() % 1000), new String[0]);
                OptionSpecBuilder accepts6 = parser.accepts("offlineDeveloperMode");
                ArgumentAcceptingOptionSpec withRequiredArg7 = parser.accepts("uuid").withRequiredArg();
                ArgumentAcceptingOptionSpec defaultsTo3 = parser.accepts("xuid").withOptionalArg().defaultsTo(LocalTime.ROOT_LOCALE, new String[0]);
                ArgumentAcceptingOptionSpec defaultsTo4 = parser.accepts("clientId").withOptionalArg().defaultsTo(LocalTime.ROOT_LOCALE, new String[0]);
                ArgumentAcceptingOptionSpec required = parser.accepts("accessToken").withRequiredArg().required();
                ArgumentAcceptingOptionSpec required2 = parser.accepts("version").withRequiredArg().required();
                ArgumentAcceptingOptionSpec defaultsTo5 = parser.accepts(Display.TAG_WIDTH).withRequiredArg().ofType(Integer.class).defaultsTo(Integer.valueOf((int) MainTarget.DEFAULT_WIDTH), new Integer[0]);
                ArgumentAcceptingOptionSpec defaultsTo6 = parser.accepts(Display.TAG_HEIGHT).withRequiredArg().ofType(Integer.class).defaultsTo(Integer.valueOf((int) MainTarget.DEFAULT_HEIGHT), new Integer[0]);
                ArgumentAcceptingOptionSpec ofType4 = parser.accepts("fullscreenWidth").withRequiredArg().ofType(Integer.class);
                ArgumentAcceptingOptionSpec ofType5 = parser.accepts("fullscreenHeight").withRequiredArg().ofType(Integer.class);
                ArgumentAcceptingOptionSpec withRequiredArg8 = parser.accepts("assetIndex").withRequiredArg();
                ArgumentAcceptingOptionSpec defaultsTo7 = parser.accepts("versionType").withRequiredArg().defaultsTo("release", new String[0]);
                NonOptionArgumentSpec nonOptions = parser.nonOptions();
                try {
                    OptionSet optionSet = parser.parse(args);
                    File gameDir = (File) parseArgument(optionSet, defaultsTo);
                    String launchedVersion = (String) parseArgument(optionSet, required2);
                    try {
                        NativeLibrariesBootstrap.loadLibraries();
                        String stage = "Pre-bootstrap";
                        try {
                            if (optionSet.has(accepts3)) {
                                JvmProfiler.INSTANCE.start(Environment.CLIENT);
                            }
                            if (optionSet.has(accepts4)) {
                                TracyBootstrap.setup();
                            }
                            Stopwatch totalTimePreClassLoadTimer = Stopwatch.createStarted(Ticker.systemTicker());
                            Stopwatch preWindowPreClassLoadTimer = Stopwatch.createStarted(Ticker.systemTicker());
                            GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS, totalTimePreClassLoadTimer);
                            GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS, preWindowPreClassLoadTimer);
                            TracyClient.reportAppInfo("Minecraft Java Edition " + SharedConstants.getCurrentVersion().name());
                            CompletableFuture<?> dataFixerOptimization = DataFixers.optimize(DataFixTypes.TYPES_FOR_LEVEL_LIST);
                            CrashReport.preload();
                            Logger logger = LogUtils.getLogger();
                            Bootstrap.bootStrap();
                            ClientBootstrap.bootstrap();
                            GameLoadTimesEvent.INSTANCE.setBootstrapTime(Bootstrap.bootstrapDuration.get());
                            Bootstrap.validate();
                            stage = "Argument parsing";
                            List<String> leftoverArgs = optionSet.valuesOf(nonOptions);
                            if (!leftoverArgs.isEmpty()) {
                                logger.info("Completely ignored arguments: {}", leftoverArgs);
                            }
                            String hostName = (String) parseArgument(optionSet, withRequiredArg4);
                            Proxy proxy = Proxy.NO_PROXY;
                            if (hostName != null) {
                                try {
                                    proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(hostName, ((Integer) parseArgument(optionSet, ofType3)).intValue()));
                                } catch (Exception e) {
                                }
                            }
                            final String proxyUser = (String) parseArgument(optionSet, withRequiredArg5);
                            final String proxyPass = (String) parseArgument(optionSet, withRequiredArg6);
                            if (!proxy.equals(Proxy.NO_PROXY) && stringHasValue(proxyUser) && stringHasValue(proxyPass)) {
                                Authenticator.setDefault(new Authenticator() { // from class: net.minecraft.client.main.Main.2
                                    @Override // java.net.Authenticator
                                    protected PasswordAuthentication getPasswordAuthentication() {
                                        return new PasswordAuthentication(proxyUser, proxyPass.toCharArray());
                                    }
                                });
                            }
                            int width = ((Integer) parseArgument(optionSet, defaultsTo5)).intValue();
                            int height = ((Integer) parseArgument(optionSet, defaultsTo6)).intValue();
                            OptionalInt fullscreenWidth = ofNullable((Integer) parseArgument(optionSet, ofType4));
                            OptionalInt fullscreenHeight = ofNullable((Integer) parseArgument(optionSet, ofType5));
                            boolean isFullscreen = optionSet.has("fullscreen");
                            boolean isDemo = optionSet.has("demo");
                            boolean disableMultiplayer = optionSet.has("disableMultiplayer");
                            boolean disableChat = optionSet.has("disableChat");
                            boolean captureTracyImages = !optionSet.has(accepts5);
                            boolean renderDebugLabels = optionSet.has(accepts);
                            String versionType = (String) parseArgument(optionSet, defaultsTo7);
                            boolean vulkanValidation = optionSet.has(accepts2);
                            PreferredGraphicsApi forcedGraphicsApi = (PreferredGraphicsApi) parseArgument(optionSet, withValuesConvertedBy);
                            File assetsDir = optionSet.has(ofType) ? (File) parseArgument(optionSet, ofType) : new File(gameDir, "assets/");
                            File resourcePackDir = optionSet.has(ofType2) ? (File) parseArgument(optionSet, ofType2) : new File(gameDir, "resourcepacks/");
                            UUID uuid = hasValidUuid(withRequiredArg7, optionSet, logger) ? UndashedUuid.fromStringLenient((String) withRequiredArg7.value(optionSet)) : UUIDUtil.createOfflinePlayerUUID((String) defaultsTo2.value(optionSet));
                            String assetIndex = optionSet.has(withRequiredArg8) ? (String) withRequiredArg8.value(optionSet) : null;
                            String xuid = (String) optionSet.valueOf(defaultsTo3);
                            String clientId = (String) optionSet.valueOf(defaultsTo4);
                            String quickPlayLogPath = (String) parseArgument(optionSet, withRequiredArg);
                            GameConfig.QuickPlayVariant quickPlayVariant = getQuickPlayVariant(optionSet, withOptionalArg, withRequiredArg2, withRequiredArg3);
                            User user = new User((String) defaultsTo2.value(optionSet), uuid, (String) required.value(optionSet), emptyStringToEmptyOptional(xuid), emptyStringToEmptyOptional(clientId));
                            GameConfig gameConfig = new GameConfig(new GameConfig.UserData(user, proxy), new DisplayData(width, height, fullscreenWidth, fullscreenHeight, isFullscreen), new GameConfig.FolderData(gameDir, resourcePackDir, assetsDir, assetIndex), new GameConfig.GameData(isDemo, launchedVersion, versionType, disableMultiplayer, disableChat, captureTracyImages, vulkanValidation, renderDebugLabels, forcedGraphicsApi, optionSet.has(accepts6)), new GameConfig.QuickPlayData(quickPlayLogPath, quickPlayVariant));
                            Util.startTimerHackThread();
                            dataFixerOptimization.join();
                            Thread shutdownThread = new Thread("Client Shutdown Thread") { // from class: net.minecraft.client.main.Main.3
                                @Override // java.lang.Thread, java.lang.Runnable
                                public void run() {
                                    IntegratedServer server;
                                    Minecraft instance = Minecraft.getInstance();
                                    if (instance != null && (server = instance.getSingleplayerServer()) != null) {
                                        server.halt(true);
                                    }
                                }
                            };
                            shutdownThread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(logger));
                            Runtime.getRuntime().addShutdownHook(shutdownThread);
                            Minecraft minecraft = null;
                            try {
                                Thread.currentThread().setName("Render thread");
                                RenderSystem.initRenderThread();
                                minecraft = new Minecraft(gameConfig);
                                minecraft.run();
                                try {
                                    minecraft.exitWorldAndClose();
                                    ClientShutdownWatchdog.startShutdownWatchdog("post-main", true, null, gameConfig, Thread.currentThread().threadId());
                                } catch (Throwable t) {
                                    CrashReport report = CrashReport.forThrowable(t, "Game shutdown");
                                    Minecraft.fillReport(null, null, launchedVersion, null, report);
                                    Minecraft.crash(null, gameDir, report, -6);
                                }
                            } catch (SilentInitException e2) {
                                Util.shutdownExecutors();
                                logger.warn("Failed to create window: ", e2);
                            } catch (Throwable t2) {
                                CrashReport report2 = CrashReport.forThrowable(t2, "Initializing game");
                                CrashReportCategory initialization = report2.addCategory("Initialization");
                                NativeModuleLister.addCrashSection(initialization);
                                Minecraft.fillReport(minecraft, null, gameConfig.game.launchVersion, null, report2);
                                Minecraft.crash(minecraft, gameConfig.location.gameDirectory, report2, -1);
                            }
                        } catch (Throwable t3) {
                            CrashReport report3 = CrashReport.forThrowable(t3, stage);
                            CrashReportCategory initialization2 = report3.addCategory("Initialization");
                            NativeModuleLister.addCrashSection(initialization2);
                            Minecraft.fillReport(null, null, launchedVersion, null, report3);
                            Minecraft.crash(null, gameDir, report3, -1);
                        }
                    } catch (Throwable t4) {
                        CrashReport report4 = CrashReport.forThrowable(t4, "Loading native libraries");
                        CrashReportCategory initialization3 = report4.addCategory("Initialization");
                        NativeModuleLister.addCrashSection(initialization3);
                        Minecraft.fillReport(null, null, launchedVersion, null, report4);
                        Minecraft.crash(null, gameDir, report4, -3);
                    }
                } catch (Throwable t5) {
                    logEarlyException(t5);
                    System.exit(-5);
                }
            } catch (Throwable t6) {
                logEarlyException(t6);
                System.exit(-4);
            }
        } catch (Throwable t7) {
            logEarlyException(t7);
            System.exit(-7);
        }
    }

    @SuppressForbidden(reason = "Logging not available yet")
    private static void logEarlyException(final Throwable t) {
        t.printStackTrace();
    }

    private static GameConfig.QuickPlayVariant getQuickPlayVariant(final OptionSet optionSet, final OptionSpec<String> quickPlaySingleplayerOption, final OptionSpec<String> quickPlayMultiplayerOption, final OptionSpec<String> quickPlayRealmsOption) {
        Stream of = Stream.of((Object[]) new OptionSpec[]{quickPlaySingleplayerOption, quickPlayMultiplayerOption, quickPlayRealmsOption});
        Objects.requireNonNull(optionSet);
        long enabledOptions = of.filter(this::has).count();
        if (enabledOptions == 0) {
            return GameConfig.QuickPlayVariant.DISABLED;
        }
        if (enabledOptions > 1) {
            throw new IllegalArgumentException("Only one quick play option can be specified");
        }
        if (optionSet.has(quickPlaySingleplayerOption)) {
            String worldId = unescapeJavaArgument((String) parseArgument(optionSet, quickPlaySingleplayerOption));
            return new GameConfig.QuickPlaySinglePlayerData(worldId);
        } else if (optionSet.has(quickPlayMultiplayerOption)) {
            String serverAddress = unescapeJavaArgument((String) parseArgument(optionSet, quickPlayMultiplayerOption));
            return (GameConfig.QuickPlayVariant) Optionull.mapOrDefault(serverAddress, GameConfig.QuickPlayMultiplayerData::new, GameConfig.QuickPlayVariant.DISABLED);
        } else if (optionSet.has(quickPlayRealmsOption)) {
            String realmId = unescapeJavaArgument((String) parseArgument(optionSet, quickPlayRealmsOption));
            return (GameConfig.QuickPlayVariant) Optionull.mapOrDefault(realmId, GameConfig.QuickPlayRealmsData::new, GameConfig.QuickPlayVariant.DISABLED);
        } else {
            return GameConfig.QuickPlayVariant.DISABLED;
        }
    }

    private static String unescapeJavaArgument(final String arg) {
        if (arg == null) {
            return null;
        }
        return StringEscapeUtils.unescapeJava(arg);
    }

    private static Optional<String> emptyStringToEmptyOptional(final String xuid) {
        return xuid.isEmpty() ? Optional.empty() : Optional.of(xuid);
    }

    private static OptionalInt ofNullable(final Integer value) {
        return value != null ? OptionalInt.of(value.intValue()) : OptionalInt.empty();
    }

    private static <T> T parseArgument(final OptionSet optionSet, final OptionSpec<T> optionSpec) {
        try {
            return (T) optionSet.valueOf(optionSpec);
        } catch (Throwable t) {
            if (optionSpec instanceof ArgumentAcceptingOptionSpec) {
                ArgumentAcceptingOptionSpec<T> options = (ArgumentAcceptingOptionSpec) optionSpec;
                List<T> defaultValues = options.defaultValues();
                if (!defaultValues.isEmpty()) {
                    return defaultValues.get(0);
                }
            }
            throw t;
        }
    }

    private static boolean stringHasValue(final String string) {
        return (string == null || string.isEmpty()) ? false : true;
    }

    private static boolean hasValidUuid(final OptionSpec<String> uuidOption, final OptionSet optionSet, final Logger logger) {
        return optionSet.has(uuidOption) && isUuidValid(uuidOption, optionSet, logger);
    }

    private static boolean isUuidValid(final OptionSpec<String> uuidOption, final OptionSet optionSet, final Logger logger) {
        try {
            UndashedUuid.fromStringLenient((String) uuidOption.value(optionSet));
            return true;
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid UUID: '{}", uuidOption.value(optionSet));
            return false;
        }
    }
}
