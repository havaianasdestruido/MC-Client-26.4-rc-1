package net.minecraft.util.filefix;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.DirectoryLock;
import net.minecraft.util.FileUtil;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem;
import net.minecraft.util.filefix.virtualfilesystem.FileMove;
import net.minecraft.util.worldupdate.UpgradeProgress;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.apache.commons.io.file.PathUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/filefix/FileFixerUpper.class */
public class FileFixerUpper {
    private static final int FILE_FIXER_INTRODUCTION_VERSION = 4772;
    private static final String FILE_FIX_DIRECTORY_NAME = "filefix";
    private static final String NEW_WORLD_TEMP_NAME = "new_world";
    private static final String UPGRADE_IN_PROGRESS_NAME = "upgrade_in_progress.json";
    private final DataFixerBuilder.Result dataFixer;
    private final List<FileFix> fileFixes;
    private final int latestFileFixerVersion;
    private static final Gson GSON = new Gson().newBuilder().setPrettyPrinting().create();
    private static final Logger LOGGER = LogUtils.getLogger();

    public FileFixerUpper(final DataFixerBuilder.Result dataFixer, final List<FileFix> fileFixes, final int latestFileFixerVersion) {
        this.dataFixer = dataFixer;
        this.fileFixes = List.copyOf(fileFixes);
        this.latestFileFixerVersion = latestFileFixerVersion;
    }

    public static int worldVersionToFileFixerVersion(final int levelDataVersion) {
        if (levelDataVersion < FILE_FIXER_INTRODUCTION_VERSION) {
            return 0;
        }
        return levelDataVersion;
    }

    public boolean requiresFileFixing(final int levelDataVersion) {
        return worldVersionToFileFixerVersion(levelDataVersion) < this.latestFileFixerVersion;
    }

    public Dynamic<?> fix(final LevelStorageSource.LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final UpgradeProgress upgradeProgress) throws FileFixException {
        return fix(worldAccess, levelDataTag, upgradeProgress, SharedConstants.getCurrentVersion().dataVersion().version());
    }

    @VisibleForTesting
    public Dynamic<?> fix(final LevelStorageSource.LevelStorageAccess worldAccess, Dynamic<?> levelDataTag, final UpgradeProgress upgradeProgress, final int toVersion) throws FileFixException {
        int loadedVersion = NbtUtils.getDataVersion(levelDataTag);
        if (requiresFileFixing(loadedVersion)) {
            LOGGER.info("Starting upgrade for world \"{}\"", worldAccess.getLevelId());
            upgradeProgress.notifications().worldUpgradeStarted();
            Path worldFolder = worldAccess.getLevelDirectory().path();
            Path fileFixDirectory = worldFolder.resolve(FILE_FIX_DIRECTORY_NAME);
            Path tempWorld = fileFixDirectory.resolve(NEW_WORLD_TEMP_NAME);
            try {
                List<FileMove> moves = startOrContinueFileFixing(upgradeProgress, toVersion, worldFolder, tempWorld, fileFixDirectory, loadedVersion);
                try {
                    swapInFixedWorld(worldAccess, moves, fileFixDirectory, tempWorld, upgradeProgress);
                    try {
                        levelDataTag = worldAccess.getUnfixedDataTag(false);
                        loadedVersion = NbtUtils.getDataVersion(levelDataTag);
                    } catch (IOException e) {
                        upgradeProgress.notifications().worldUpgradeFailed("The world upgrade failed while reading level.dat");
                        throw new UncheckedIOException(e);
                    }
                } catch (AbortedFileFixException e2) {
                    if (e2.notRevertedMoves().isEmpty()) {
                        cleanup(fileFixDirectory);
                        upgradeProgress.notifications().worldUpgradeFailed("The world upgrade failed while swapping in the file-fixed world");
                    } else {
                        upgradeProgress.notifications().worldUpgradeFailed("The world upgrade failed while swapping in the file-fixed world and some moves were not reverted");
                    }
                    throw e2;
                }
            } catch (IOException e3) {
                upgradeProgress.notifications().worldUpgradeFailed("The world upgrade failed during file fixing");
                throw new AbortedFileFixException(e3);
            }
        }
        Dynamic<?> fixedLevelDataTag = DataFixTypes.LEVEL.updateToCurrentVersion(this.dataFixer.fixer(), levelDataTag, loadedVersion);
        return addVersionsToLevelData(fixedLevelDataTag, toVersion);
    }

    private List<FileMove> startOrContinueFileFixing(final UpgradeProgress upgradeProgress, final int toVersion, final Path worldFolder, final Path tempWorld, final Path fileFixDirectory, final int loadedVersion) throws IOException {
        List<FileMove> moves;
        Path upgradeInProgressFile = fileFixDirectory.resolve(UPGRADE_IN_PROGRESS_NAME);
        if (Files.exists(upgradeInProgressFile, new LinkOption[0])) {
            LOGGER.warn("Found previously interrupted world upgrade, attempting to continue it");
            moves = readMoves(worldFolder, tempWorld, upgradeInProgressFile);
        } else {
            if (Files.exists(fileFixDirectory, new LinkOption[0])) {
                deleteDirectory(fileFixDirectory);
            }
            try {
                Files.createDirectory(fileFixDirectory, new FileAttribute[0]);
                moves = applyFileFixersOnCow(upgradeProgress, loadedVersion, toVersion, worldFolder, fileFixDirectory, tempWorld);
            } catch (Exception e) {
                cleanup(fileFixDirectory);
                throw e;
            }
        }
        return moves;
    }

    private static void deleteDirectory(final Path directory) throws IOException {
        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() { // from class: net.minecraft.util.filefix.FileFixerUpper.1
            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult visitFile(final Path realPath, final BasicFileAttributes attrs) {
                try {
                    Files.deleteIfExists(realPath);
                } catch (IOException e) {
                }
                return FileVisitResult.CONTINUE;
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult postVisitDirectory(final Path realPath, final IOException e) {
                try {
                    Files.deleteIfExists(realPath);
                } catch (IOException e2) {
                }
                return FileVisitResult.CONTINUE;
            }
        });
        if (Files.exists(directory, new LinkOption[0])) {
            PathUtils.deleteDirectory(directory);
        }
    }

    private static void cleanup(final Path fileFixDirectory) {
        try {
            deleteDirectory(fileFixDirectory);
        } catch (Exception ex) {
            LOGGER.error("Failed to clean up", ex);
        }
    }

    private List<FileMove> applyFileFixersOnCow(final UpgradeProgress upgradeProgress, final int loadedVersion, final int toVersion, final Path worldFolder, final Path fileFixDirectory, final Path tempWorld) throws IOException {
        String path = worldFolder.getFileName().toString();
        Path resolve = fileFixDirectory.resolve("cow");
        Objects.requireNonNull(fileFixDirectory);
        CopyOnWriteFileSystem fs = CopyOnWriteFileSystem.create(path, worldFolder, resolve, (v1) -> {
            return r3.equals(v1);
        });
        try {
            applyFileFixers(upgradeProgress, loadedVersion, toVersion, fs.rootPath());
            CopyOnWriteFileSystem.Moves moves = fs.collectMoveOperations(tempWorld);
            Files.createDirectory(tempWorld, new FileAttribute[0]);
            CopyOnWriteFileSystem.createDirectories(moves.directories());
            CopyOnWriteFileSystem.moveFiles(moves.copiedFiles());
            List<FileMove> preexistingFiles = moves.preexistingFiles();
            if (fs != null) {
                fs.close();
            }
            return preexistingFiles;
        } catch (Throwable th) {
            if (fs != null) {
                try {
                    fs.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @VisibleForTesting
    public void applyFileFixers(final UpgradeProgress upgradeProgress, final int loadedVersion, final int toVersion, final Path basePath) throws IOException {
        List<FileFix> applicableFixers = getApplicableFixers(loadedVersion, toVersion);
        upgradeProgress.setType(UpgradeProgress.Type.FILES);
        countFiles(applicableFixers, upgradeProgress);
        upgradeProgress.setStatus(UpgradeProgress.Status.UPGRADING);
        upgradeProgress.setApplicableFixerAmount(applicableFixers.size());
        for (FileFix fileFix : applicableFixers) {
            upgradeProgress.incrementRunningFileFixer();
            fileFix.runFixOperations(basePath, upgradeProgress);
        }
        writeUpdatedLevelData(basePath, toVersion);
        Files.deleteIfExists(basePath.resolve("level.dat_old"));
        Files.deleteIfExists(basePath.resolve(DirectoryLock.LOCK_FILE));
    }

    private List<FileFix> getApplicableFixers(final int fromVersion, final int toVersion) {
        int fileFixerFromVersion = worldVersionToFileFixerVersion(fromVersion);
        return this.fileFixes.stream().filter(fileFix -> {
            return fileFix.getVersion() > fileFixerFromVersion && fileFix.getVersion() <= toVersion;
        }).toList();
    }

    private void countFiles(final List<FileFix> applicableFixers, final UpgradeProgress upgradeProgress) {
        upgradeProgress.setStatus(UpgradeProgress.Status.COUNTING);
        int totalFiles = 0;
        for (FileFix fileFix : applicableFixers) {
            totalFiles += fileFix.countFileOperations();
        }
        upgradeProgress.addTotalFileFixOperations(totalFiles);
    }

    private void writeUpdatedLevelData(final Path worldFolder, final int toVersion) throws IOException {
        Path levelDatPath = worldFolder.resolve(LevelResource.LEVEL_DATA_FILE.id());
        CompoundTag unfixedLevelDat = NbtIo.readCompressed(levelDatPath, NbtAccounter.defaultQuota());
        CompoundTag unfixedDataTag = unfixedLevelDat.getCompoundOrEmpty(LevelStorageSource.TAG_DATA);
        int dataVersion = NbtUtils.getDataVersion(unfixedDataTag);
        Dynamic<?> fixed = addVersionsToLevelData(DataFixTypes.LEVEL.update(this.dataFixer.fixer(), new Dynamic(NbtOps.INSTANCE, unfixedDataTag), dataVersion, toVersion), toVersion);
        Dynamic<?> dynamic = fixed.emptyMap().set(LevelStorageSource.TAG_DATA, fixed);
        NbtIo.writeCompressed((CompoundTag) dynamic.convert(NbtOps.INSTANCE).getValue(), levelDatPath);
    }

    private static Dynamic<?> addVersionsToLevelData(Dynamic<?> fixed, final int toVersion) {
        return PrimaryLevelData.writeVersionTag(PrimaryLevelData.writeLastPlayed(NbtUtils.addDataVersion(fixed, toVersion)));
    }

    @VisibleForTesting
    protected static void swapInFixedWorld(final LevelStorageSource.LevelStorageAccess worldAccess, final List<FileMove> moves, final Path fileFixDirectory, final Path tempWorld, final UpgradeProgress upgradeProgress) throws FileFixException {
        Path worldFolder = worldAccess.getLevelDirectory().path();
        Path savesDirectory = worldFolder.getParent();
        String worldName = worldFolder.getFileName().toString();
        try {
            FileSystemCapabilities fileSystemCapabilities = detectFileSystemCapabilities(fileFixDirectory);
            Path tempWorldTopLevel = savesDirectory.resolve(FileUtil.findAvailableName(savesDirectory, worldName + " upgraded", LocalTime.ROOT_LOCALE));
            Path oldWorldFolder = savesDirectory.resolve(FileUtil.findAvailableName(savesDirectory, worldName + " OUTDATED", LocalTime.ROOT_LOCALE));
            if (!fileSystemCapabilities.atomicMove()) {
                throw new AtomicMoveNotSupportedFileFixException(fileSystemCapabilities);
            }
            CopyOption[] moveOptions = fileSystemCapabilities.getMoveOptions();
            LOGGER.info("File system capabilities: {}", fileSystemCapabilities);
            Path movesFile = fileFixDirectory.resolve(UPGRADE_IN_PROGRESS_NAME);
            try {
                if (fileSystemCapabilities.hardLinks()) {
                    CopyOnWriteFileSystem.hardLinkFiles(moves);
                } else {
                    writeMoves(moves, worldFolder, tempWorld, movesFile);
                }
                LOGGER.info("Applying file structure changes for world \"{}\"", worldAccess.getLevelId());
                if (fileSystemCapabilities.hardLinks()) {
                    try {
                        LOGGER.info("Moving new hardlinked world to top level");
                        Files.move(tempWorld, tempWorldTopLevel, moveOptions);
                    } catch (Exception e) {
                        LOGGER.error("Encountered error trying to move world folder:", e);
                        throw new AbortedFileFixException(e, List.of(), fileSystemCapabilities);
                    }
                } else {
                    try {
                        LOGGER.info("Moving files into new file structure");
                        CopyOnWriteFileSystem.moveFilesWithRetry(moves, moveOptions);
                        LOGGER.info("Moving new world to top level");
                        Files.move(tempWorld, tempWorldTopLevel, moveOptions);
                        LOGGER.info("Complete move");
                        try {
                            Files.deleteIfExists(movesFile);
                        } catch (IOException e2) {
                            LOGGER.warn("Failed to delete {}", movesFile, e2);
                        }
                    } catch (Exception e3) {
                        LOGGER.error("Encountered error while trying to create new world folder:", e3);
                        List<FileMove> failedMoves = CopyOnWriteFileSystem.tryRevertMoves(moves, moveOptions);
                        if (failedMoves.isEmpty()) {
                            try {
                                Files.deleteIfExists(movesFile);
                            } catch (IOException e4) {
                                LOGGER.warn("Failed to delete {}", movesFile, e3);
                            }
                        }
                        throw new AbortedFileFixException(e3, failedMoves, fileSystemCapabilities);
                    }
                }
                LOGGER.info("Start cleanup");
                try {
                    Files.deleteIfExists(worldFolder.resolve("level.dat"));
                    Files.deleteIfExists(worldFolder.resolve("level.dat_old"));
                } catch (Exception e5) {
                    LOGGER.warn("Failed to delete outdated level.dat files: ", e5);
                }
                MutableBoolean succeeded = new MutableBoolean();
                try {
                    worldAccess.releaseTemporarilyAndRun(() -> {
                        LOGGER.info("Moving out old world folder");
                        try {
                            Files.move(worldFolder, oldWorldFolder, moveOptions);
                        } catch (Exception e6) {
                            LOGGER.warn("Failed to move outdated world folder out of the way; will try to delete instead: ", e6);
                            try {
                                deleteDirectory(worldFolder);
                            } catch (Exception e7) {
                                LOGGER.warn("Failed to delete outdated world folder: ", e6);
                                throw new FailedCleanupFileFixException(e6, tempWorldTopLevel.getFileName().toString(), fileSystemCapabilities);
                            }
                        }
                        LOGGER.info("Moving in new world folder");
                        try {
                            Files.move(tempWorldTopLevel, worldFolder, moveOptions);
                            succeeded.setTrue();
                        } catch (Exception e8) {
                            LOGGER.warn("Failed to move in new world folder: ", e8);
                            throw new FailedCleanupFileFixException(e8, tempWorldTopLevel.getFileName().toString(), fileSystemCapabilities);
                        }
                    });
                    LOGGER.info("Done applying file structure changes for world \"{}\". Cleaning up outdated data...", worldAccess.getLevelId());
                    try {
                        if (Files.exists(oldWorldFolder, new LinkOption[0])) {
                            deleteDirectory(oldWorldFolder);
                        }
                    } catch (Exception e6) {
                        LOGGER.warn("Failed to clean up old world folder", e6);
                    }
                    LOGGER.info("Upgrade done for world \"{}\"", worldAccess.getLevelId());
                    upgradeProgress.notifications().worldUpgradeFinished();
                } catch (IOException e7) {
                    Path newWorldFolder = succeeded.isTrue() ? worldFolder : tempWorldTopLevel;
                    throw new FailedCleanupFileFixException(e7, newWorldFolder.getFileName().toString(), fileSystemCapabilities);
                }
            } catch (Exception e8) {
                throw new AbortedFileFixException(e8, List.of(), fileSystemCapabilities);
            }
        } catch (Exception e9) {
            throw new AbortedFileFixException(e9);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/filefix/FileFixerUpper$UpgradeInProgress.class */
    public static final class UpgradeInProgress extends Record {
        private final List<FileMove> moves;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.FileFixerUpper.UpgradeInProgress.equals(java.lang.Object):boolean");
        }

        public UpgradeInProgress(List<FileMove> moves) {
            this.moves = moves;
        }

        public List<FileMove> moves() {
            return this.moves;
        }

        public static Codec<UpgradeInProgress> codec(final Path fromDirectory, final Path toDirectory) {
            return RecordCodecBuilder.create(i -> {
                return i.group(FileMove.moveCodec(fromDirectory, toDirectory).listOf().fieldOf("moves").forGetter((v0) -> {
                    return v0.moves();
                })).apply(i, UpgradeInProgress::new);
            });
        }
    }

    private static void writeMoves(final List<FileMove> moves, final Path fromDirectory, final Path toDirectory, final Path filePath) throws IOException {
        Codec<UpgradeInProgress> codec = UpgradeInProgress.codec(fromDirectory, toDirectory);
        JsonElement json = (JsonElement) codec.encodeStart(JsonOps.INSTANCE, new UpgradeInProgress(moves)).getOrThrow();
        Files.writeString(filePath, GSON.toJson(json), new OpenOption[]{StandardOpenOption.DSYNC, StandardOpenOption.CREATE, StandardOpenOption.WRITE});
    }

    private static List<FileMove> readMoves(final Path fromDirectory, final Path toDirectory, final Path filePath) throws IOException {
        JsonObject json = (JsonObject) GSON.fromJson(Files.readString(filePath), JsonObject.class);
        Codec<UpgradeInProgress> codec = UpgradeInProgress.codec(fromDirectory, toDirectory);
        return ((UpgradeInProgress) ((Pair) codec.decode(JsonOps.INSTANCE, json).getOrThrow()).getFirst()).moves;
    }

    /* loaded from: client (1).jar:net/minecraft/util/filefix/FileFixerUpper$Builder.class */
    public static class Builder {
        private final int currentVersion;
        private int latestFileFixerVersion;
        public final List<FileFix> fileFixes = new ArrayList();
        private final List<Schema> knownSchemas = new ArrayList();

        public Builder(final int currentVersion) {
            this.currentVersion = currentVersion;
        }

        public void addFixer(final FileFix fileFix) {
            if (!this.knownSchemas.contains(fileFix.getSchema())) {
                throw new IllegalArgumentException("Tried to add file fixer with unknown schema. Add it through FileFixerUpper#addSchema instead");
            }
            int fileFixVersion = fileFix.getVersion();
            if (fileFix.getVersion() > this.currentVersion) {
                throw new IllegalArgumentException(String.format(Locale.ROOT, "Tried to add too recent file fix for version: %s. The data version of the game is: %s", Integer.valueOf(fileFixVersion), Integer.valueOf(this.currentVersion)));
            }
            if (!this.fileFixes.isEmpty()) {
                FileFix last = (FileFix) this.fileFixes.getLast();
                if (last.getVersion() > fileFixVersion) {
                    throw new IllegalArgumentException(String.format(Locale.ROOT, "Tried to add too recent file fix for version: %s. The most recent file fix version is %s", Integer.valueOf(fileFixVersion), Integer.valueOf(last.getVersion())));
                }
            }
            this.fileFixes.add(fileFix);
        }

        public Schema addSchema(final DataFixerBuilder fixerUpper, final int version, final BiFunction<Integer, Schema, Schema> factory) {
            this.latestFileFixerVersion = Math.max(version, this.latestFileFixerVersion);
            Schema schema = fixerUpper.addSchema(version, factory);
            this.knownSchemas.add(schema);
            return schema;
        }

        public FileFixerUpper build(final DataFixerBuilder.Result dataFixer) {
            return new FileFixerUpper(dataFixer, this.fileFixes, this.latestFileFixerVersion);
        }
    }

    public static FileSystemCapabilities detectFileSystemCapabilities(final Path dir) throws IOException {
        return new FileSystemCapabilities(supportsAtomicMove(dir), supportsHardLinks(dir));
    }

    private static boolean supportsAtomicMove(final Path dir) throws IOException {
        Path sourceFile = dir.resolve(UUID.randomUUID().toString());
        Path targetFile = dir.resolve(UUID.randomUUID().toString());
        try {
            Files.createFile(sourceFile, new FileAttribute[0]);
            try {
                Files.move(sourceFile, targetFile, StandardCopyOption.ATOMIC_MOVE);
                Files.deleteIfExists(sourceFile);
                Files.deleteIfExists(targetFile);
                return true;
            } catch (AtomicMoveNotSupportedException e) {
                return false;
            }
        } finally {
            Files.deleteIfExists(sourceFile);
            Files.deleteIfExists(targetFile);
        }
    }

    private static boolean supportsHardLinks(final Path dir) throws IOException {
        Path sourceFile = dir.resolve(UUID.randomUUID().toString());
        Path targetFile = dir.resolve(UUID.randomUUID().toString());
        try {
            Files.createFile(sourceFile, new FileAttribute[0]);
            try {
                Files.createLink(targetFile, sourceFile);
                Files.deleteIfExists(sourceFile);
                Files.deleteIfExists(targetFile);
                return true;
            } catch (Exception e) {
                return false;
            }
        } finally {
            Files.deleteIfExists(sourceFile);
            Files.deleteIfExists(targetFile);
        }
    }
}
