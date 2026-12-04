package net.minecraft.server.dedicated;

import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.jsonrpc.security.SecurityConfig;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/dedicated/DedicatedServerProperties.class */
public class DedicatedServerProperties extends Settings<DedicatedServerProperties> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private static final Splitter COMMA_SPLITTER = Splitter.on(',').trimResults();
    private static final Splitter COMMA_SPLITTER_NO_EMPTY = COMMA_SPLITTER.omitEmptyStrings();
    public static final String MANAGEMENT_SERVER_TLS_ENABLED_KEY = "management-server-tls-enabled";
    public static final String MANAGEMENT_SERVER_TLS_KEYSTORE_KEY = "management-server-tls-keystore";
    public static final String MANAGEMENT_SERVER_TLS_KEYSTORE_PASSWORD_KEY = "management-server-tls-keystore-password";
    public final boolean onlineMode;
    public final boolean preventProxyConnections;
    public final String serverIp;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> allowFlight;
    public final Settings<DedicatedServerProperties>.MutableValue<String> motd;
    public final String statusContactDetails;
    public final boolean codeOfConduct;
    public final String bugReportLink;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> forceGameMode;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> enforceWhitelist;
    public final Settings<DedicatedServerProperties>.MutableValue<Difficulty> difficulty;
    public final Settings<DedicatedServerProperties>.MutableValue<GameType> gameMode;
    public final String levelName;
    public final int serverPort;
    public final boolean managementServerEnabled;
    public final String managementServerHost;
    public final int managementServerPort;
    public final String managementServerSecret;
    public final boolean managementServerTlsEnabled;
    public final String managementServerTlsKeystore;
    public final String managementServerTlsKeystorePassword;
    public final String managementServerAllowedOrigins;
    public final Boolean announcePlayerAchievements;
    public final boolean enableQuery;
    public final int queryPort;
    public final boolean enableRcon;
    public final int rconPort;
    public final String rconPassword;
    public final boolean hardcore;
    public final boolean useNativeTransport;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> spawnProtection;
    public final Settings<DedicatedServerProperties>.MutableValue<LevelBasedPermissionSet> opPermissions;
    public final LevelBasedPermissionSet functionPermissions;
    public final long maxTickTime;
    public final int maxChainedNeighborUpdates;
    public final int rateLimitPacketsPerSecond;
    public final int commandSpamThresholdSeconds;
    public final int chatSpamThresholdSeconds;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> viewDistance;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> simulationDistance;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> maxPlayers;
    public final int networkCompressionThreshold;
    public final boolean broadcastRconToOps;
    public final boolean broadcastConsoleToOps;
    public final int maxWorldSize;
    public final boolean syncChunkWrites;
    public final String regionFileComression;
    public final boolean enableJmxMonitoring;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> enableStatus;
    public final boolean enableLegacyStatus;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> hideOnlinePlayers;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> entityBroadcastRangePercentage;
    public final String textFilteringConfig;
    public final int textFilteringVersion;
    public final Optional<MinecraftServer.ServerResourcePackInfo> serverResourcePackInfo;
    public final DataPackConfig initialDataPackConfiguration;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> playerIdleTimeout;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> statusHeartbeatInterval;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> whiteList;
    public final boolean enforceSecureProfile;
    public final boolean logIPs;
    public final Settings<DedicatedServerProperties>.MutableValue<Integer> pauseWhenEmptySeconds;
    public final String allowedConnectionIds;
    public final int keyRotationPeriodSeconds;
    private final WorldDimensionData worldDimensionData;
    public final WorldOptions worldOptions;
    public final Settings<DedicatedServerProperties>.MutableValue<Boolean> acceptsTransfers;

    public DedicatedServerProperties(final Properties settings) {
        super(settings);
        this.onlineMode = get("online-mode", true);
        this.preventProxyConnections = get("prevent-proxy-connections", false);
        this.serverIp = get("server-ip", LocalTime.ROOT_LOCALE);
        this.allowFlight = (Settings<T>.MutableValue<Boolean>) getMutable("allow-flight", false);
        this.motd = (Settings<T>.MutableValue<String>) getMutable("motd", "A Minecraft Server");
        this.statusContactDetails = get("status-contact-details", LocalTime.ROOT_LOCALE);
        this.codeOfConduct = get("enable-code-of-conduct", false);
        this.bugReportLink = get("bug-report-link", LocalTime.ROOT_LOCALE);
        this.forceGameMode = (Settings<T>.MutableValue<Boolean>) getMutable("force-gamemode", false);
        this.enforceWhitelist = (Settings<T>.MutableValue<Boolean>) getMutable("enforce-whitelist", false);
        this.difficulty = getMutable("difficulty", dispatchNumberOrString(Difficulty::byId, Difficulty::byName), (v0) -> {
            return v0.getSerializedName();
        }, Difficulty.EASY);
        this.gameMode = getMutable("gamemode", dispatchNumberOrString(GameType::byId, GameType::byName), (v0) -> {
            return v0.getName();
        }, GameType.SURVIVAL);
        this.levelName = get("level-name", "world");
        this.serverPort = get("server-port", SharedConstants.DEFAULT_MINECRAFT_PORT);
        this.managementServerEnabled = get("management-server-enabled", false);
        this.managementServerHost = get("management-server-host", "localhost");
        this.managementServerPort = get("management-server-port", 0);
        this.managementServerSecret = get("management-server-secret", SecurityConfig.generateSecretKey());
        this.managementServerTlsEnabled = get(MANAGEMENT_SERVER_TLS_ENABLED_KEY, true);
        this.managementServerTlsKeystore = get(MANAGEMENT_SERVER_TLS_KEYSTORE_KEY, LocalTime.ROOT_LOCALE);
        this.managementServerTlsKeystorePassword = get(MANAGEMENT_SERVER_TLS_KEYSTORE_PASSWORD_KEY, LocalTime.ROOT_LOCALE);
        this.managementServerAllowedOrigins = get("management-server-allowed-origins", LocalTime.ROOT_LOCALE);
        this.announcePlayerAchievements = getLegacyBoolean("announce-player-achievements");
        this.enableQuery = get("enable-query", false);
        this.queryPort = get("query.port", SharedConstants.DEFAULT_MINECRAFT_PORT);
        this.enableRcon = get("enable-rcon", false);
        this.rconPort = get("rcon.port", 25575);
        this.rconPassword = get("rcon.password", LocalTime.ROOT_LOCALE);
        this.hardcore = get("hardcore", false);
        this.useNativeTransport = get("use-native-transport", true);
        this.spawnProtection = (Settings<T>.MutableValue<Integer>) getMutable("spawn-protection", 16);
        this.opPermissions = getMutable("op-permission-level", DedicatedServerProperties::deserializePermission, DedicatedServerProperties::serializePermission, LevelBasedPermissionSet.OWNER);
        this.functionPermissions = (LevelBasedPermissionSet) get("function-permission-level", DedicatedServerProperties::deserializePermission, DedicatedServerProperties::serializePermission, LevelBasedPermissionSet.GAMEMASTER);
        this.maxTickTime = get("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
        this.maxChainedNeighborUpdates = get("max-chained-neighbor-updates", SharedConstants.MAX_CHAINED_NEIGHBOR_UPDATES);
        this.rateLimitPacketsPerSecond = get("rate-limit", 0);
        this.commandSpamThresholdSeconds = get("command-spam-threshold-seconds", 10);
        this.chatSpamThresholdSeconds = get("chat-spam-threshold-seconds", 10);
        this.viewDistance = (Settings<T>.MutableValue<Integer>) getMutable("view-distance", 10);
        this.simulationDistance = (Settings<T>.MutableValue<Integer>) getMutable("simulation-distance", 10);
        this.maxPlayers = (Settings<T>.MutableValue<Integer>) getMutable("max-players", 20);
        this.networkCompressionThreshold = get("network-compression-threshold", 256);
        this.broadcastRconToOps = get("broadcast-rcon-to-ops", true);
        this.broadcastConsoleToOps = get("broadcast-console-to-ops", true);
        this.maxWorldSize = get("max-world-size", v -> {
            return Integer.valueOf(Math.clamp(v.intValue(), 1, MinecraftServer.ABSOLUTE_MAX_WORLD_SIZE));
        }, MinecraftServer.ABSOLUTE_MAX_WORLD_SIZE);
        this.syncChunkWrites = get("sync-chunk-writes", true);
        this.regionFileComression = get("region-file-compression", "deflate");
        this.enableJmxMonitoring = get("enable-jmx-monitoring", false);
        this.enableStatus = (Settings<T>.MutableValue<Boolean>) getMutable("enable-status", true);
        this.enableLegacyStatus = get("enable-legacy-status", true);
        this.hideOnlinePlayers = (Settings<T>.MutableValue<Boolean>) getMutable("hide-online-players", false);
        this.entityBroadcastRangePercentage = getMutable("entity-broadcast-range-percentage", v2 -> {
            return Integer.valueOf(Math.clamp(Integer.parseInt(v2), 10, 1000));
        }, 100);
        this.textFilteringConfig = get("text-filtering-config", LocalTime.ROOT_LOCALE);
        this.textFilteringVersion = get("text-filtering-version", 0);
        this.playerIdleTimeout = (Settings<T>.MutableValue<Integer>) getMutable("player-idle-timeout", 0);
        this.statusHeartbeatInterval = (Settings<T>.MutableValue<Integer>) getMutable("status-heartbeat-interval", 0);
        this.whiteList = (Settings<T>.MutableValue<Boolean>) getMutable("white-list", true);
        this.enforceSecureProfile = get("enforce-secure-profile", true);
        this.logIPs = get("log-ips", true);
        this.pauseWhenEmptySeconds = (Settings<T>.MutableValue<Integer>) getMutable("pause-when-empty-seconds", 60);
        this.allowedConnectionIds = get("allowed-connection-ids", LocalTime.ROOT_LOCALE);
        this.keyRotationPeriodSeconds = get("key-rotation-period-seconds", 60);
        this.acceptsTransfers = (Settings<T>.MutableValue<Boolean>) getMutable("accepts-transfers", false);
        String levelSeed = get("level-seed", LocalTime.ROOT_LOCALE);
        boolean generateStructures = get("generate-structures", true);
        long seed = WorldOptions.parseSeed(levelSeed).orElse(WorldOptions.randomSeed());
        this.worldOptions = new WorldOptions(seed, generateStructures, false);
        this.worldDimensionData = new WorldDimensionData((JsonObject) get("generator-settings", (Function<String, Function>) s -> {
            return GsonHelper.parse(!s.isEmpty() ? s : "{}");
        }, (Function) new JsonObject()), (String) get("level-type", (Function<String, Function>) v3 -> {
            return v3.toLowerCase(Locale.ROOT);
        }, (Function) WorldPresets.NORMAL.identifier().toString()));
        this.serverResourcePackInfo = getServerPackInfo(get("resource-pack-id", LocalTime.ROOT_LOCALE), get("resource-pack", LocalTime.ROOT_LOCALE), get("resource-pack-sha1", LocalTime.ROOT_LOCALE), getLegacyString("resource-pack-hash"), get("require-resource-pack", false), get("resource-pack-prompt", LocalTime.ROOT_LOCALE));
        this.initialDataPackConfiguration = getDatapackConfig(get("initial-enabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getEnabled())), get("initial-disabled-packs", String.join(",", WorldDataConfiguration.DEFAULT.dataPacks().getDisabled())));
    }

    public static DedicatedServerProperties fromFile(final Path file) {
        return new DedicatedServerProperties(loadFromFile(file));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.server.dedicated.Settings
    public DedicatedServerProperties reload(final HolderGetter.Provider registryAccess, final Properties properties) {
        return new DedicatedServerProperties(properties);
    }

    private static Component parseResourcePackPrompt(final String prompt) {
        if (!Strings.isNullOrEmpty(prompt)) {
            try {
                JsonElement element = StrictJsonParser.parse(prompt);
                return (Component) ComponentSerialization.CODEC.parse(RegistryAccess.EMPTY.createSerializationContext(JsonOps.INSTANCE), element).resultOrPartial(msg -> {
                    LOGGER.warn("Failed to parse resource pack prompt '{}': {}", prompt, msg);
                }).orElse(null);
            } catch (Exception e) {
                LOGGER.warn("Failed to parse resource pack prompt '{}'", prompt, e);
                return null;
            }
        }
        return null;
    }

    private static Optional<MinecraftServer.ServerResourcePackInfo> getServerPackInfo(final String id, final String url, final String resourcePackSha1, final String resourcePackHash, final boolean requireResourcePack, final String resourcePackPrompt) {
        String hash;
        UUID parsedId;
        if (url.isEmpty()) {
            return Optional.empty();
        }
        if (!resourcePackSha1.isEmpty()) {
            hash = resourcePackSha1;
            if (!Strings.isNullOrEmpty(resourcePackHash)) {
                LOGGER.warn("resource-pack-hash is deprecated and found along side resource-pack-sha1. resource-pack-hash will be ignored.");
            }
        } else if (!Strings.isNullOrEmpty(resourcePackHash)) {
            LOGGER.warn("resource-pack-hash is deprecated. Please use resource-pack-sha1 instead.");
            hash = resourcePackHash;
        } else {
            hash = LocalTime.ROOT_LOCALE;
        }
        if (hash.isEmpty()) {
            LOGGER.warn("You specified a resource pack without providing a sha1 hash. Pack will be updated on the client only if you change the name of the pack.");
        } else if (!SHA1.matcher(hash).matches()) {
            LOGGER.warn("Invalid sha1 for resource-pack-sha1");
        }
        Component prompt = parseResourcePackPrompt(resourcePackPrompt);
        if (id.isEmpty()) {
            parsedId = UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8));
            LOGGER.warn("resource-pack-id missing, using default of {}", parsedId);
        } else {
            try {
                parsedId = UUID.fromString(id);
            } catch (IllegalArgumentException e) {
                LOGGER.warn("Failed to parse '{}' into UUID", id);
                return Optional.empty();
            }
        }
        return Optional.of(new MinecraftServer.ServerResourcePackInfo(parsedId, url, hash, requireResourcePack, prompt));
    }

    private static DataPackConfig getDatapackConfig(final String enabledPacks, final String disabledPacks) {
        List<String> enabledPacksIds = COMMA_SPLITTER.splitToList(enabledPacks);
        List<String> disabledPacksIds = COMMA_SPLITTER.splitToList(disabledPacks);
        return new DataPackConfig(enabledPacksIds, disabledPacksIds);
    }

    public static LevelBasedPermissionSet deserializePermission(final String value) {
        try {
            PermissionLevel permissionLevel = PermissionLevel.byId(Integer.parseInt(value));
            return LevelBasedPermissionSet.forLevel(permissionLevel);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String serializePermission(final LevelBasedPermissionSet permission) {
        return Integer.toString(permission.level().id());
    }

    public WorldDimensions createDimensions(final HolderLookup.Provider registries) {
        return this.worldDimensionData.create(registries);
    }

    public boolean acceptsConnectionId(final String id) {
        for (String s : COMMA_SPLITTER_NO_EMPTY.split(this.allowedConnectionIds)) {
            if (s.equals(id)) {
                return true;
            }
        }
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/server/dedicated/DedicatedServerProperties$WorldDimensionData.class */
    private static final class WorldDimensionData extends Record {
        private final JsonObject generatorSettings;
        private final String levelType;
        private static final Map<String, ResourceKey<WorldPreset>> LEGACY_PRESET_NAMES = Map.of("default", WorldPresets.NORMAL, "largebiomes", WorldPresets.LARGE_BIOMES);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.dedicated.DedicatedServerProperties.WorldDimensionData.equals(java.lang.Object):boolean");
        }

        private WorldDimensionData(JsonObject generatorSettings, String levelType) {
            this.generatorSettings = generatorSettings;
            this.levelType = levelType;
        }

        public JsonObject generatorSettings() {
            return this.generatorSettings;
        }

        public String levelType() {
            return this.levelType;
        }

        public WorldDimensions create(final HolderLookup.Provider registries) {
            HolderLookup<WorldPreset> worldPresets = registries.lookupOrThrow((ResourceKey) Registries.WORLD_PRESET);
            Holder.Reference<WorldPreset> defaultHolder = (Holder.Reference) worldPresets.get(WorldPresets.NORMAL).or(() -> {
                return worldPresets.listElements().findAny();
            }).orElseThrow(() -> {
                return new IllegalStateException("Invalid datapack contents: can't find default preset");
            });
            Optional or = Optional.ofNullable(Identifier.tryParse(this.levelType)).map(id -> {
                return ResourceKey.create(Registries.WORLD_PRESET, id);
            }).or(() -> {
                return Optional.ofNullable(LEGACY_PRESET_NAMES.get(this.levelType));
            });
            Objects.requireNonNull(worldPresets);
            Holder<WorldPreset> worldPreset = (Holder) or.flatMap(this::get).orElseGet(() -> {
                DedicatedServerProperties.LOGGER.warn("Failed to parse level-type {}, defaulting to {}", this.levelType, defaultHolder.key().identifier());
                return defaultHolder;
            });
            WorldDimensions worldDimensions = worldPreset.value().createWorldDimensions();
            if (worldPreset.is(WorldPresets.FLAT)) {
                RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
                DataResult parse = FlatLevelGeneratorSettings.CODEC.parse(new Dynamic(ops, generatorSettings()));
                Logger logger = DedicatedServerProperties.LOGGER;
                Objects.requireNonNull(logger);
                Optional<FlatLevelGeneratorSettings> parsedSettings = parse.resultOrPartial(this::error);
                if (parsedSettings.isPresent()) {
                    return worldDimensions.replaceOverworldGenerator(registries, new FlatLevelSource(parsedSettings.get()));
                }
            }
            return worldDimensions;
        }
    }
}
