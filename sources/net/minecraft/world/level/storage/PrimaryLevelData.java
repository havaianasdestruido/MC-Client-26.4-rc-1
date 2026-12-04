package net.minecraft.world.level.storage;

import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.OptionalDynamic;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.storage.LevelData;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/PrimaryLevelData.class */
public class PrimaryLevelData implements ServerLevelData, WorldData {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String LEVEL_NAME = "LevelName";
    protected static final String OLD_PLAYER = "Player";
    protected static final String SINGLEPLAYER_UUID = "singleplayer_uuid";
    protected static final String OLD_WORLD_GEN_SETTINGS = "WorldGenSettings";
    private LevelSettings settings;
    private final SpecialWorldProperty specialWorldProperty;
    private final Lifecycle worldGenSettingsLifecycle;
    private LevelData.RespawnData respawnData;
    private long gameTime;
    private final UUID singlePlayerUUID;
    private final int version;
    private boolean initialized;
    private final Set<String> knownServerBrands;
    private boolean wasModded;
    private final Set<String> removedFeatureFlags;
    private final List<Integer> versionHistory;

    @Deprecated
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/PrimaryLevelData$SpecialWorldProperty.class */
    public enum SpecialWorldProperty {
        NONE,
        FLAT,
        DEBUG
    }

    private PrimaryLevelData(final UUID singlePlayerUUID, final boolean wasModded, final LevelData.RespawnData respawnData, final long gameTime, final int version, final boolean initialized, final Set<String> knownServerBrands, final Set<String> removedFeatureFlags, final LevelSettings settings, final SpecialWorldProperty specialWorldProperty, final Lifecycle worldGenSettingsLifecycle, final List<Integer> versionHistory) {
        this.wasModded = wasModded;
        this.respawnData = respawnData;
        this.gameTime = gameTime;
        this.version = version;
        this.initialized = initialized;
        this.knownServerBrands = knownServerBrands;
        this.removedFeatureFlags = removedFeatureFlags;
        this.singlePlayerUUID = singlePlayerUUID;
        this.settings = settings;
        this.specialWorldProperty = specialWorldProperty;
        this.worldGenSettingsLifecycle = worldGenSettingsLifecycle;
        this.versionHistory = versionHistory;
    }

    public PrimaryLevelData(final LevelSettings levelSettings, final SpecialWorldProperty specialWorldProperty, final Lifecycle lifecycle) {
        this(null, false, LevelData.RespawnData.DEFAULT, 0L, WorldData.ANVIL_VERSION_ID, false, new LinkedHashSet(), new HashSet(), levelSettings.copy(), specialWorldProperty, lifecycle, List.of());
    }

    public static <T> PrimaryLevelData parse(final Dynamic<T> input, final LevelSettings settings, final SpecialWorldProperty specialWorldProperty, final Lifecycle worldGenSettingsLifecycle) {
        long gameTime = input.get("Time").asLong(0L);
        LevelVersion levelVersion = LevelVersion.parse(input);
        OptionalDynamic optionalDynamic = input.get(SINGLEPLAYER_UUID);
        Codec<UUID> codec = UUIDUtil.CODEC;
        Objects.requireNonNull(codec);
        return new PrimaryLevelData((UUID) optionalDynamic.flatMap(this::parse).result().orElse(null), input.get("WasModded").asBoolean(false), (LevelData.RespawnData) input.get("spawn").read(LevelData.RespawnData.CODEC).result().orElse(LevelData.RespawnData.DEFAULT), gameTime, levelVersion.levelDataVersion(), input.get("initialized").asBoolean(true), (Set) input.get("ServerBrands").asStream().flatMap(b -> {
            return b.asString().result().stream();
        }).collect(Collectors.toCollection(LinkedHashSet::new)), (Set) input.get("removed_features").asStream().flatMap(b2 -> {
            return b2.asString().result().stream();
        }).collect(Collectors.toSet()), settings, specialWorldProperty, worldGenSettingsLifecycle, input.get("version_history").orElseEmptyList().asList(d -> {
            return Integer.valueOf(d.asInt(-1));
        }));
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public CompoundTag createTag(UUID singlePlayerUUID) {
        if (singlePlayerUUID == null) {
            singlePlayerUUID = this.singlePlayerUUID;
        }
        CompoundTag tag = new CompoundTag();
        setTagData(tag, singlePlayerUUID);
        return tag;
    }

    private void setTagData(final CompoundTag tag, final UUID singlePlayerUUID) {
        tag.put("ServerBrands", stringCollectionToTag(this.knownServerBrands));
        tag.putBoolean("WasModded", this.wasModded);
        if (!this.removedFeatureFlags.isEmpty()) {
            tag.put("removed_features", stringCollectionToTag(this.removedFeatureFlags));
        }
        writeVersionTag(tag);
        writeVersionHistory(tag);
        NbtUtils.addCurrentDataVersion(tag);
        tag.putInt("GameType", this.settings.gameType().getId());
        tag.store("spawn", (Codec<Codec<LevelData.RespawnData>>) LevelData.RespawnData.CODEC, (Codec<LevelData.RespawnData>) this.respawnData);
        tag.putLong("Time", this.gameTime);
        writeLastPlayed(tag);
        tag.putString(LEVEL_NAME, this.settings.levelName());
        tag.putInt("version", WorldData.ANVIL_VERSION_ID);
        tag.putBoolean("allowCommands", this.settings.allowCommands());
        tag.putBoolean("initialized", this.initialized);
        tag.store("difficulty_settings", (Codec<Codec<LevelSettings.DifficultySettings>>) LevelSettings.DifficultySettings.CODEC, (Codec<LevelSettings.DifficultySettings>) this.settings.difficultySettings());
        if (singlePlayerUUID != null) {
            tag.storeNullable(SINGLEPLAYER_UUID, UUIDUtil.CODEC, singlePlayerUUID);
        }
        tag.store(WorldDataConfiguration.MAP_CODEC, this.settings.dataConfiguration());
    }

    public static void writeLastPlayed(final CompoundTag tag) {
        tag.putLong("LastPlayed", Util.getEpochMillis());
    }

    public static Dynamic<?> writeLastPlayed(final Dynamic<?> tag) {
        return tag.set("LastPlayed", tag.createLong(Util.getEpochMillis()));
    }

    public static void writeVersionTag(final CompoundTag tag) {
        CompoundTag worldVersion = new CompoundTag();
        worldVersion.putString(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, SharedConstants.getCurrentVersion().name());
        worldVersion.putInt("Id", SharedConstants.getCurrentVersion().dataVersion().version());
        worldVersion.putBoolean("Snapshot", !SharedConstants.getCurrentVersion().stable());
        worldVersion.putString("Series", SharedConstants.getCurrentVersion().dataVersion().series());
        tag.put("Version", worldVersion);
    }

    public static Dynamic<?> writeVersionTag(final Dynamic<?> tag) {
        Dynamic<?> worldVersion = tag.emptyMap().set(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, tag.createString(SharedConstants.getCurrentVersion().name())).set("Id", tag.createInt(SharedConstants.getCurrentVersion().dataVersion().version())).set("Snapshot", tag.createBoolean(!SharedConstants.getCurrentVersion().stable())).set("Series", tag.createString(SharedConstants.getCurrentVersion().dataVersion().series()));
        return tag.set("Version", worldVersion);
    }

    public void writeVersionHistory(final CompoundTag tag) {
        ListTag list = new ListTag();
        Stream<R> map = this.versionHistory.stream().map((v0) -> {
            return IntTag.valueOf(v0);
        });
        Objects.requireNonNull(list);
        map.forEach((v1) -> {
            r1.add(v1);
        });
        int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        if (this.versionHistory.isEmpty() || ((Integer) this.versionHistory.getLast()).intValue() != currentVersion) {
            list.add(IntTag.valueOf(currentVersion));
        }
        tag.put("version_history", list);
    }

    private static ListTag stringCollectionToTag(final Set<String> values) {
        ListTag result = new ListTag();
        Stream<R> map = values.stream().map(StringTag::valueOf);
        Objects.requireNonNull(result);
        map.forEach((v1) -> {
            r1.add(v1);
        });
        return result;
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public LevelData.RespawnData getRespawnData() {
        return this.respawnData;
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public long getGameTime() {
        return this.gameTime;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public UUID getSinglePlayerUUID() {
        return this.singlePlayerUUID;
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setGameTime(final long time) {
        this.gameTime = time;
    }

    @Override // net.minecraft.world.level.storage.WritableLevelData
    public void setSpawn(final LevelData.RespawnData respawnData) {
        this.respawnData = respawnData;
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public String getLevelName() {
        return this.settings.levelName();
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public int getVersion() {
        return this.version;
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public GameType getGameType() {
        return this.settings.gameType();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setGameType(final GameType gameType) {
        this.settings = this.settings.withGameType(gameType);
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public boolean isHardcore() {
        return this.settings.difficultySettings().hardcore();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public boolean isAllowCommands() {
        return this.settings.allowCommands();
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setAllowCommands(final boolean allowCommands) {
        this.settings = this.settings.withAllowCommands(allowCommands);
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public boolean isInitialized() {
        return this.initialized;
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData
    public void setInitialized(final boolean initialized) {
        this.initialized = initialized;
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public Difficulty getDifficulty() {
        return this.settings.difficultySettings().difficulty();
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public void setDifficulty(final Difficulty difficulty) {
        this.settings = this.settings.withDifficulty(difficulty);
    }

    @Override // net.minecraft.world.level.storage.LevelData
    public boolean isDifficultyLocked() {
        return this.settings.difficultySettings().locked();
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public void setDifficultyLocked(final boolean difficultyLocked) {
        this.settings = this.settings.withDifficultyLock(difficultyLocked);
    }

    @Override // net.minecraft.world.level.storage.ServerLevelData, net.minecraft.world.level.storage.LevelData
    public void fillCrashReportCategory(final CrashReportCategory category, final LevelHeightAccessor levelHeightAccessor) {
        super.fillCrashReportCategory(category, levelHeightAccessor);
        super.fillCrashReportCategory(category);
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public boolean isFlatWorld() {
        return this.specialWorldProperty == SpecialWorldProperty.FLAT;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public boolean isDebugWorld() {
        return this.specialWorldProperty == SpecialWorldProperty.DEBUG;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public Lifecycle worldGenSettingsLifecycle() {
        return this.worldGenSettingsLifecycle;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public WorldDataConfiguration getDataConfiguration() {
        return this.settings.dataConfiguration();
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public void setDataConfiguration(final WorldDataConfiguration dataConfiguration) {
        this.settings = this.settings.withDataConfiguration(dataConfiguration);
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public void setModdedInfo(final String serverBrand, final boolean isModded) {
        this.knownServerBrands.add(serverBrand);
        this.wasModded |= isModded;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public boolean wasModded() {
        return this.wasModded;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public Set<String> getKnownServerBrands() {
        return ImmutableSet.copyOf(this.knownServerBrands);
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public Set<String> getRemovedFeatureFlags() {
        return Set.copyOf(this.removedFeatureFlags);
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public ServerLevelData overworldData() {
        return this;
    }

    @Override // net.minecraft.world.level.storage.WorldData
    public LevelSettings getLevelSettings() {
        return this.settings.copy();
    }
}
