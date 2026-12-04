package net.minecraft.world.level.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtFormatException;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.nbt.visitors.SkipFields;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.util.DirectoryLock;
import net.minecraft.util.FileUtil;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.PathAllowList;
import org.apache.commons.io.function.IORunnable;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelStorageSource.class */
public class LevelStorageSource {
    public static final String TAG_DATA = "Data";
    public static final String ALLOWED_SYMLINKS_CONFIG_NAME = "allowed_symlinks.txt";
    private static final int DISK_SPACE_WARNING_THRESHOLD = 67108864;
    private final Path baseDir;
    private final Path backupDir;
    private final DataFixer fixerUpper;
    private final DirectoryValidator worldDirValidator;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final PathMatcher NO_SYMLINKS_ALLOWED = path -> {
        return false;
    };
    private static final Component LOAD_FOLDER_ACCESS_MESSAGE = Component.translatable("selectWorld.load_folder_access");

    public LevelStorageSource(final Path baseDir, final Path backupDir, final DirectoryValidator worldDirValidator, final DataFixer fixerUpper) {
        this.fixerUpper = fixerUpper;
        try {
            FileUtil.createDirectoriesSafe(baseDir);
            this.baseDir = baseDir;
            this.backupDir = backupDir;
            this.worldDirValidator = worldDirValidator;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static DirectoryValidator parseValidator(final Path configPath) {
        if (Files.exists(configPath, new LinkOption[0])) {
            try {
                BufferedReader reader = Files.newBufferedReader(configPath);
                DirectoryValidator directoryValidator = new DirectoryValidator(PathAllowList.readPlain(reader));
                if (reader != null) {
                    reader.close();
                }
                return directoryValidator;
            } catch (Exception e) {
                LOGGER.error("Failed to parse {}, disallowing all symbolic links", ALLOWED_SYMLINKS_CONFIG_NAME, e);
            }
        }
        return new DirectoryValidator(NO_SYMLINKS_ALLOWED);
    }

    public static LevelStorageSource createDefault(final Path path) {
        DirectoryValidator validator = parseValidator(path.resolve(ALLOWED_SYMLINKS_CONFIG_NAME));
        return new LevelStorageSource(path, path.resolve("../backups"), validator, DataFixers.getDataFixer());
    }

    public static WorldDataConfiguration readDataConfig(final Dynamic<?> levelData) {
        DataResult parse = WorldDataConfiguration.CODEC.parse(levelData);
        Logger logger = LOGGER;
        Objects.requireNonNull(logger);
        return (WorldDataConfiguration) parse.resultOrPartial(this::error).orElse(WorldDataConfiguration.DEFAULT);
    }

    public static WorldLoader.PackConfig getPackConfig(final Dynamic<?> levelDataTag, final PackRepository packRepository, final boolean safeMode) {
        return new WorldLoader.PackConfig(packRepository, readDataConfig(levelDataTag), safeMode, false);
    }

    public static LevelDataAndDimensions getLevelDataAndDimensions(final LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final WorldDataConfiguration dataConfiguration, final Registry<LevelStem> datapackDimensions, final HolderLookup.Provider registryAccess) {
        if (DataFixers.getFileFixer().requiresFileFixing(NbtUtils.getDataVersion(levelDataTag))) {
            throw new IllegalStateException("Cannot get level data without file fixing first");
        }
        Dynamic<?> dataTag = RegistryOps.injectRegistryContext(levelDataTag, registryAccess);
        WorldGenSettings worldGenSettings = (WorldGenSettings) readExistingSavedData(worldAccess, registryAccess, WorldGenSettings.TYPE).mapOrElse(Function.identity(), error -> {
            LOGGER.error("Unable to read or access the world gen settings file! Falling back to the default settings with a random world seed. {}", error.message());
            return new WorldGenSettings(WorldOptions.defaultWithRandomSeed(), new WorldDimensions(datapackDimensions));
        });
        LevelSettings settings = LevelSettings.parse(dataTag, dataConfiguration);
        WorldDimensions.Complete dimensions = worldGenSettings.dimensions().bake(datapackDimensions);
        Lifecycle lifecycle = dimensions.lifecycle().add(registryAccess.allRegistriesLifecycle());
        PrimaryLevelData worldData = PrimaryLevelData.parse(dataTag, settings, dimensions.specialWorldProperty(), lifecycle);
        return LevelDataAndDimensions.create(worldData, worldGenSettings, dimensions);
    }

    public static <T extends SavedData> DataResult<T> readExistingSavedData(final LevelStorageAccess access, final HolderGetter.Provider registryAccess, final SavedDataType<T> savedDataType) {
        Path dataLocation = savedDataType.id().withSuffix(".dat").resolveAgainst(access.getLevelPath(LevelResource.DATA));
        try {
            CompoundTag fileContents = NbtIo.readCompressed(dataLocation, NbtAccounter.unlimitedHeap());
            int dataVersion = NbtUtils.getDataVersion(fileContents, (int) SavedDataStorage.LEGACY_DATA_VERSION);
            CompoundTag fixedContents = savedDataType.dataFixType().updateToCurrentVersion(DataFixers.getDataFixer(), fileContents, dataVersion);
            return savedDataType.codec().parse(registryAccess.createSerializationContext(NbtOps.INSTANCE), fixedContents.getCompoundOrEmpty("data"));
        } catch (IOException e) {
            Objects.requireNonNull(e);
            return DataResult.error(this::getMessage);
        }
    }

    public static void writeGameRules(final WorldData worldData, final Path worldFolder, final GameRules gameRules) throws IOException {
        Codec<GameRules> codec = GameRules.codec(worldData.enabledFeatures());
        writeSavedData(worldFolder, NbtOps.INSTANCE, GameRuleMap.TYPE, codec, gameRules);
    }

    public static void writeWorldGenSettings(final HolderGetter.Provider registryAccess, final Path worldFolder, final WorldGenSettings worldGenSettings) throws IOException {
        RegistryOps<Tag> ops = registryAccess.createSerializationContext(NbtOps.INSTANCE);
        writeSavedData(worldFolder, ops, WorldGenSettings.TYPE, WorldGenSettings.CODEC, worldGenSettings);
    }

    private static <T> void writeSavedData(final Path worldFolder, final DynamicOps<Tag> ops, final SavedDataType<?> type, final Codec<T> codec, final T data) throws IOException {
        Tag encoded = (Tag) codec.encodeStart(ops, data).getOrThrow();
        CompoundTag fullTag = new CompoundTag();
        fullTag.put("data", encoded);
        NbtUtils.addCurrentDataVersion(fullTag);
        Path path = type.id().withSuffix(".dat").resolveAgainst(worldFolder.resolve("data"));
        FileUtil.createDirectoriesSafe(path.getParent());
        NbtIo.writeCompressed(fullTag, path);
    }

    public String getName() {
        return "Anvil";
    }

    public LevelCandidates findLevelCandidates() throws LevelStorageException {
        if (!Files.exists(this.baseDir, new LinkOption[0])) {
            try {
                Files.createDirectory(this.baseDir, new FileAttribute[0]);
            } catch (IOException e) {
                throw new LevelStorageException(LOAD_FOLDER_ACCESS_MESSAGE, e);
            }
        } else if (!Files.isDirectory(this.baseDir, new LinkOption[0])) {
            throw new LevelStorageException(LOAD_FOLDER_ACCESS_MESSAGE);
        }
        try {
            Stream<Path> paths = Files.list(this.baseDir);
            List<LevelDirectory> candidates = paths.filter(x$0 -> {
                return Files.isDirectory(x$0, new LinkOption[0]);
            }).map(LevelDirectory::new).filter(directory -> {
                return Files.isRegularFile(directory.dataFile(), new LinkOption[0]) || Files.isRegularFile(directory.oldDataFile(), new LinkOption[0]);
            }).toList();
            LevelCandidates levelCandidates = new LevelCandidates(candidates);
            if (paths != null) {
                paths.close();
            }
            return levelCandidates;
        } catch (IOException e2) {
            throw new LevelStorageException(LOAD_FOLDER_ACCESS_MESSAGE);
        }
    }

    public CompletableFuture<List<LevelSummary>> loadLevelSummaries(final LevelCandidates candidates) {
        List<CompletableFuture<LevelSummary>> futures = new ArrayList<>(candidates.levels.size());
        for (LevelDirectory level : candidates.levels) {
            futures.add(CompletableFuture.supplyAsync(() -> {
                try {
                    boolean locked = DirectoryLock.isLocked(level.path());
                    try {
                        return readLevelSummary(level, locked);
                    } catch (OutOfMemoryError e) {
                        MemoryReserve.release();
                        String detailedMessage = "Ran out of memory trying to read summary of world folder \"" + level.directoryName() + "\"";
                        LOGGER.error(LogUtils.FATAL_MARKER, "{}", detailedMessage);
                        OutOfMemoryError detailedException = new OutOfMemoryError("Ran out of memory reading level data");
                        detailedException.initCause(e);
                        CrashReport crashReport = CrashReport.forThrowable(detailedException, detailedMessage);
                        CrashReportCategory worldDetails = crashReport.addCategory("World details");
                        worldDetails.setDetail("Folder Name", level.directoryName());
                        try {
                            long size = Files.size(level.dataFile());
                            worldDetails.setDetail("level.dat size", Long.valueOf(size));
                        } catch (IOException ex) {
                            worldDetails.setDetailError("level.dat size", ex);
                        }
                        throw new ReportedException(crashReport);
                    }
                } catch (Exception e2) {
                    LOGGER.warn("Failed to read {} lock", level.path(), e2);
                    return null;
                }
            }, Util.backgroundExecutor().forName("loadLevelSummaries")));
        }
        return Util.sequenceFailFastAndCancel(futures).thenApply(levels -> {
            return levels.stream().filter((v0) -> {
                return Objects.nonNull(v0);
            }).sorted().toList();
        });
    }

    private int getStorageVersion() {
        return WorldData.ANVIL_VERSION_ID;
    }

    private static CompoundTag readLevelDataTagRaw(final Path dataFile) throws IOException {
        return NbtIo.readCompressed(dataFile, NbtAccounter.uncompressedQuota());
    }

    private LevelSummary readLevelSummary(final LevelDirectory level, final boolean locked) {
        Path dataFile = level.dataFile();
        if (Files.exists(dataFile, new LinkOption[0])) {
            try {
                this.worldDirValidator.validateAndResolveLink(dataFile);
                Tag result = readLightweightData(dataFile);
                if (result instanceof CompoundTag) {
                    CompoundTag root = (CompoundTag) result;
                    CompoundTag tag = root.getCompoundOrEmpty(TAG_DATA);
                    int dataVersion = NbtUtils.getDataVersion(tag);
                    Dynamic<?> updated = DataFixTypes.LEVEL_SUMMARY.updateToCurrentVersion(this.fixerUpper, new Dynamic(NbtOps.INSTANCE, tag), dataVersion);
                    return makeLevelSummary(updated, level, locked, dataVersion);
                }
                LOGGER.warn("Invalid root tag in {}", dataFile);
            } catch (ContentValidationException e) {
                LOGGER.warn("{}", e.getMessage());
                return new LevelSummary.SymlinkLevelSummary(level.directoryName(), level.iconFile());
            } catch (Exception e2) {
                LOGGER.error("Exception reading {}", dataFile, e2);
            }
        }
        return new LevelSummary.CorruptedLevelSummary(level.directoryName(), level.iconFile(), getFileModificationTime(level));
    }

    private static long getFileModificationTime(final LevelDirectory level) {
        Instant timeStamp = getFileModificationTime(level.dataFile());
        if (timeStamp == null) {
            timeStamp = getFileModificationTime(level.oldDataFile());
        }
        if (timeStamp == null) {
            return -1L;
        }
        return timeStamp.toEpochMilli();
    }

    private static Instant getFileModificationTime(final Path path) {
        try {
            return Files.getLastModifiedTime(path, new LinkOption[0]).toInstant();
        } catch (IOException e) {
            return null;
        }
    }

    private LevelSummary makeLevelSummary(final Dynamic<?> dataTag, final LevelDirectory levelDirectory, final boolean locked, final int dataVersion) {
        LevelVersion levelVersion = LevelVersion.parse(dataTag);
        int levelDataVersion = levelVersion.levelDataVersion();
        if (levelDataVersion == 19132 || levelDataVersion == 19133) {
            boolean requiresManualConversion = levelDataVersion != getStorageVersion();
            boolean requiresFileFixing = DataFixers.getFileFixer().requiresFileFixing(dataVersion);
            Path icon = levelDirectory.iconFile();
            WorldDataConfiguration dataConfiguration = readDataConfig(dataTag);
            LevelSettings settings = LevelSettings.parse(dataTag, dataConfiguration);
            FeatureFlagSet enabledFeatureFlags = parseFeatureFlagsFromSummary(dataTag);
            boolean experimental = FeatureFlags.isExperimental(enabledFeatureFlags);
            return new LevelSummary(settings, levelVersion, levelDirectory.directoryName(), requiresManualConversion, requiresFileFixing, locked, experimental, icon);
        }
        throw new NbtFormatException("Unknown data version: " + Integer.toHexString(levelDataVersion));
    }

    private static FeatureFlagSet parseFeatureFlagsFromSummary(final Dynamic<?> tag) {
        Set<Identifier> enabledFlags = (Set) tag.get(WorldDataConfiguration.ENABLED_FEATURES_ID).asStream().flatMap(entry -> {
            return entry.asString().result().map(Identifier::tryParse).stream();
        }).collect(Collectors.toSet());
        return FeatureFlags.REGISTRY.fromNames(enabledFlags, unknownId -> {
        });
    }

    private static Tag readLightweightData(final Path dataFile) throws IOException {
        SkipFields parser = new SkipFields(new FieldSelector(TAG_DATA, CompoundTag.TYPE, "Player"), new FieldSelector(TAG_DATA, CompoundTag.TYPE, "WorldGenSettings"));
        NbtIo.parseCompressed(dataFile, parser, NbtAccounter.uncompressedQuota());
        return parser.getResult();
    }

    public boolean isNewLevelIdAcceptable(final String levelId) {
        try {
            Path fullPath = getLevelPath(levelId);
            Files.createDirectory(fullPath, new FileAttribute[0]);
            Files.deleteIfExists(fullPath);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean levelExists(final String levelId) {
        try {
            return Files.isDirectory(getLevelPath(levelId), new LinkOption[0]);
        } catch (InvalidPathException e) {
            return false;
        }
    }

    public Path getLevelPath(final String levelId) {
        return this.baseDir.resolve(levelId);
    }

    public Path getBaseDir() {
        return this.baseDir;
    }

    public Path getBackupPath() {
        return this.backupDir;
    }

    public LevelStorageAccess validateAndCreateAccess(final String levelId) throws IOException, ContentValidationException {
        Path levelPath = getLevelPath(levelId);
        this.worldDirValidator.validateDirectory(levelPath, true);
        return new LevelStorageAccess(this, levelId, levelPath);
    }

    public LevelStorageAccess createAccess(final String levelId) throws IOException {
        Path levelPath = getLevelPath(levelId);
        return new LevelStorageAccess(this, levelId, levelPath);
    }

    public DirectoryValidator getWorldDirValidator() {
        return this.worldDirValidator;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess.class */
    public class LevelStorageAccess implements AutoCloseable {
        private DirectoryLock lock;
        private final LevelDirectory levelDirectory;
        private final String levelId;
        private final Map<LevelResource, Path> resources;
        final /* synthetic */ LevelStorageSource this$0;

        private LevelStorageAccess(final LevelStorageSource this$0, final String levelId, final Path path) throws IOException {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.resources = new HashMap();
            this.levelId = levelId;
            this.levelDirectory = new LevelDirectory(path);
            createLock();
        }

        private void createLock() throws IOException {
            this.lock = DirectoryLock.create(this.levelDirectory.path);
        }

        public void releaseTemporarilyAndRun(final IORunnable runnable) throws IOException {
            close();
            try {
                runnable.run();
            } finally {
                createLock();
            }
        }

        public long estimateDiskSpace() {
            try {
                return Files.getFileStore(this.levelDirectory.path).getUsableSpace();
            } catch (Exception e) {
                return DynamicGraphMinFixedPoint.SOURCE;
            }
        }

        public boolean checkForLowDiskSpace() {
            return estimateDiskSpace() < 67108864;
        }

        public void safeClose() {
            try {
                close();
            } catch (IOException e) {
                LevelStorageSource.LOGGER.warn("Failed to unlock access to level {}", getLevelId(), e);
            }
        }

        public LevelStorageSource parent() {
            return this.this$0;
        }

        public LevelDirectory getLevelDirectory() {
            return this.levelDirectory;
        }

        public String getLevelId() {
            return this.levelId;
        }

        public Path getLevelPath(final LevelResource resource) {
            Map<LevelResource, Path> map = this.resources;
            LevelDirectory levelDirectory = this.levelDirectory;
            Objects.requireNonNull(levelDirectory);
            return map.computeIfAbsent(resource, this::resourcePath);
        }

        public Path getDimensionPath(final ResourceKey<Level> name) {
            return DimensionType.getStorageFolder(name, this.levelDirectory.path());
        }

        private void checkLock() {
            if (!this.lock.isValid()) {
                throw new IllegalStateException("Lock is no longer valid");
            }
        }

        public PlayerDataStorage createPlayerStorage() {
            checkLock();
            return new PlayerDataStorage(this, this.this$0.fixerUpper);
        }

        public void collectIssues(final boolean useFallback) throws IOException {
            checkLock();
            Dynamic<?> unfixedDataTag = getUnfixedDataTag(useFallback);
            int dataVersion = NbtUtils.getDataVersion(unfixedDataTag);
            Dynamic<?> fixedDataTag = DataFixTypes.LEVEL.updateToCurrentVersion(this.this$0.fixerUpper, unfixedDataTag, dataVersion);
            this.this$0.makeLevelSummary(fixedDataTag, this.levelDirectory, false, dataVersion);
        }

        public LevelSummary fixAndGetSummary() throws IOException {
            checkLock();
            return fixAndGetSummaryFromTag(getUnfixedDataTag(false));
        }

        public LevelSummary fixAndGetSummaryFromTag(final Dynamic<?> dataTag) {
            checkLock();
            int dataVersion = NbtUtils.getDataVersion(dataTag);
            Dynamic<?> dataTagFixed = DataFixTypes.LEVEL_SUMMARY.updateToCurrentVersion(this.this$0.fixerUpper, dataTag, dataVersion);
            return this.this$0.makeLevelSummary(dataTagFixed, this.levelDirectory, false, dataVersion);
        }

        public Dynamic<?> getUnfixedDataTagWithFallback() throws IOException {
            Dynamic<?> unfixedDataTag;
            try {
                unfixedDataTag = getUnfixedDataTag(false);
            } catch (IOException | NbtException | ReportedNbtException e) {
                LevelStorageSource.LOGGER.warn("Failed to load world data from {}", this.levelDirectory.dataFile(), e);
                LevelStorageSource.LOGGER.info("Attempting to use fallback {}", this.levelDirectory.oldDataFile());
                unfixedDataTag = getUnfixedDataTag(true);
                restoreLevelDataFromOld();
            }
            return unfixedDataTag;
        }

        public Dynamic<?> getUnfixedDataTag(final boolean useFallback) throws IOException {
            checkLock();
            Path dataFile = getDataFile(useFallback);
            CompoundTag root = LevelStorageSource.readLevelDataTagRaw(dataFile);
            return new Dynamic<>(NbtOps.INSTANCE, root.getCompoundOrEmpty(LevelStorageSource.TAG_DATA));
        }

        private Path getDataFile(final boolean useFallback) {
            return useFallback ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile();
        }

        public void saveDataTag(final WorldData levelData) {
            saveDataTag(levelData, null);
        }

        public void saveDataTag(final WorldData levelData, final UUID singleplayerUUID) {
            CompoundTag dataTag = levelData.createTag(singleplayerUUID);
            CompoundTag root = new CompoundTag();
            root.put(LevelStorageSource.TAG_DATA, dataTag);
            saveLevelData(root);
        }

        public void saveLevelData(final Dynamic<?> tag) {
            Tag genericTag = (Tag) tag.convert(NbtOps.INSTANCE).getValue();
            CompoundTag root = new CompoundTag();
            root.put(LevelStorageSource.TAG_DATA, genericTag);
            saveLevelData(root);
        }

        private void saveLevelData(final CompoundTag root) {
            Path worldDir = this.levelDirectory.path();
            try {
                Path dataFile = Files.createTempFile(worldDir, "level", ".dat", new FileAttribute[0]);
                NbtIo.writeCompressed(root, dataFile);
                Path oldDataFile = this.levelDirectory.oldDataFile();
                Path currentFile = this.levelDirectory.dataFile();
                Util.safeReplaceFile(currentFile, dataFile, oldDataFile);
            } catch (Exception e) {
                LevelStorageSource.LOGGER.error("Failed to save level {}", worldDir, e);
            }
        }

        public Optional<Path> getIconFile() {
            if (!this.lock.isValid()) {
                return Optional.empty();
            }
            return Optional.of(this.levelDirectory.iconFile());
        }

        public void deleteLevel() throws IOException {
            checkLock();
            final Path lockPath = this.levelDirectory.lockFile();
            LevelStorageSource.LOGGER.info("Deleting level {}", this.levelId);
            for (int attempt = 1; attempt <= 5; attempt++) {
                LevelStorageSource.LOGGER.info("Attempt {}...", Integer.valueOf(attempt));
                try {
                    Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>(this) { // from class: net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess.1
                        final /* synthetic */ LevelStorageAccess this$1;

                        {
                            Objects.requireNonNull(this);
                            this.this$1 = this;
                        }

                        @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                        public FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) throws IOException {
                            if (!file.equals(lockPath)) {
                                LevelStorageSource.LOGGER.debug("Deleting {}", file);
                                Files.deleteIfExists(file);
                            }
                            return FileVisitResult.CONTINUE;
                        }

                        @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                        public FileVisitResult postVisitDirectory(final Path dir, final IOException exc) throws IOException {
                            if (exc != null) {
                                throw exc;
                            }
                            if (dir.equals(this.this$1.levelDirectory.path())) {
                                this.this$1.lock.close();
                                Files.deleteIfExists(lockPath);
                            }
                            Files.deleteIfExists(dir);
                            return FileVisitResult.CONTINUE;
                        }
                    });
                    return;
                } catch (IOException e) {
                    if (attempt < 5) {
                        LevelStorageSource.LOGGER.warn("Failed to delete {}", this.levelDirectory.path(), e);
                        try {
                            Thread.sleep(500L);
                        } catch (InterruptedException e2) {
                        }
                    } else {
                        throw e;
                    }
                }
            }
        }

        public void renameLevel(final String newName) throws IOException {
            modifyLevelDataWithoutDatafix(tag -> {
                tag.putString(PrimaryLevelData.LEVEL_NAME, newName.trim());
            });
        }

        public void renameAndDropPlayer(final String newName) throws IOException {
            modifyLevelDataWithoutDatafix(tag -> {
                tag.putString(PrimaryLevelData.LEVEL_NAME, newName.trim());
                tag.remove("singleplayer_uuid");
            });
        }

        private void modifyLevelDataWithoutDatafix(final Consumer<CompoundTag> updater) throws IOException {
            checkLock();
            CompoundTag root = LevelStorageSource.readLevelDataTagRaw(this.levelDirectory.dataFile());
            updater.accept(root.getCompoundOrEmpty(LevelStorageSource.TAG_DATA));
            saveLevelData(root);
        }

        public long makeWorldBackup() throws IOException {
            checkLock();
            String zipFilePrefix = FileNameDateFormatter.FORMATTER.format(ZonedDateTime.now()) + "_" + this.levelId;
            Path root = this.this$0.getBackupPath();
            try {
                FileUtil.createDirectoriesSafe(root);
                Path zipFilePath = root.resolve(FileUtil.findAvailableName(root, zipFilePrefix, ".zip"));
                final ZipOutputStream stream = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(zipFilePath, new OpenOption[0])));
                try {
                    final Path rootPath = Paths.get(this.levelId, new String[0]);
                    Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>(this) { // from class: net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess.2
                        final /* synthetic */ LevelStorageAccess this$1;

                        {
                            Objects.requireNonNull(this);
                            this.this$1 = this;
                        }

                        @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                        public FileVisitResult visitFile(final Path path, final BasicFileAttributes attrs) throws IOException {
                            if (path.endsWith(DirectoryLock.LOCK_FILE)) {
                                return FileVisitResult.CONTINUE;
                            }
                            String entryPath = rootPath.resolve(this.this$1.levelDirectory.path().relativize(path)).toString().replace('\\', '/');
                            ZipEntry entry = new ZipEntry(entryPath);
                            stream.putNextEntry(entry);
                            com.google.common.io.Files.asByteSource(path.toFile()).copyTo(stream);
                            stream.closeEntry();
                            return FileVisitResult.CONTINUE;
                        }
                    });
                    stream.close();
                    return Files.size(zipFilePath);
                } catch (Throwable th) {
                    try {
                        stream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        public boolean hasWorldData() {
            return Files.exists(this.levelDirectory.dataFile(), new LinkOption[0]) || Files.exists(this.levelDirectory.oldDataFile(), new LinkOption[0]);
        }

        @Override // java.lang.AutoCloseable
        public void close() throws IOException {
            this.lock.close();
        }

        public boolean restoreLevelDataFromOld() {
            return Util.safeReplaceOrMoveFile(this.levelDirectory.dataFile(), this.levelDirectory.oldDataFile(), this.levelDirectory.corruptedDataFile(ZonedDateTime.now()), true);
        }

        public Instant getFileModificationTime(final boolean fallback) {
            return LevelStorageSource.getFileModificationTime(getDataFile(fallback));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelStorageSource$LevelCandidates.class */
    public static final class LevelCandidates extends Record implements Iterable<LevelDirectory> {
        private final List<LevelDirectory> levels;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelCandidates.equals(java.lang.Object):boolean");
        }

        public LevelCandidates(List<LevelDirectory> levels) {
            this.levels = levels;
        }

        public List<LevelDirectory> levels() {
            return this.levels;
        }

        public boolean isEmpty() {
            return this.levels.isEmpty();
        }

        @Override // java.lang.Iterable
        public Iterator<LevelDirectory> iterator() {
            return this.levels.iterator();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/LevelStorageSource$LevelDirectory.class */
    public static final class LevelDirectory extends Record {
        private final Path path;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.LevelStorageSource.LevelDirectory.equals(java.lang.Object):boolean");
        }

        public LevelDirectory(Path path) {
            this.path = path;
        }

        public Path path() {
            return this.path;
        }

        public String directoryName() {
            return this.path.getFileName().toString();
        }

        public Path dataFile() {
            return resourcePath(LevelResource.LEVEL_DATA_FILE);
        }

        public Path oldDataFile() {
            return resourcePath(LevelResource.OLD_LEVEL_DATA_FILE);
        }

        public Path corruptedDataFile(final ZonedDateTime time) {
            return this.path.resolve(LevelResource.LEVEL_DATA_FILE.id() + "_corrupted_" + time.format(FileNameDateFormatter.FORMATTER));
        }

        public Path rawDataFile(final ZonedDateTime time) {
            return this.path.resolve(LevelResource.LEVEL_DATA_FILE.id() + "_raw_" + time.format(FileNameDateFormatter.FORMATTER));
        }

        public Path iconFile() {
            return resourcePath(LevelResource.ICON_FILE);
        }

        public Path lockFile() {
            return resourcePath(LevelResource.LOCK_FILE);
        }

        public Path resourcePath(final LevelResource resource) {
            return this.path.resolve(resource.id());
        }
    }
}
