package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.FileFixerAbortedScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.RecoverWorldDataScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.CommonColors;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.filefix.AbortedFileFixException;
import net.minecraft.util.filefix.CanceledFileFixException;
import net.minecraft.util.filefix.FailedCleanupFileFixException;
import net.minecraft.util.filefix.FileFixException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSSymlinkException;
import net.minecraft.util.worldupdate.UpgradeProgress;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.ContentValidationException;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldOpenFlows.class */
public class WorldOpenFlows {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final UUID WORLD_PACK_ID = UUID.fromString("640a6a92-b6cb-48a0-b391-831586500359");
    private final Minecraft minecraft;
    private final LevelStorageSource levelSource;

    public WorldOpenFlows(final Minecraft minecraft, final LevelStorageSource levelSource) {
        this.minecraft = minecraft;
        this.levelSource = levelSource;
    }

    public void createFreshLevel(final String levelId, final LevelSettings levelSettings, final WorldOptions options, final Function<HolderLookup.Provider, WorldDimensions> dimensionsProvider, final Screen parentScreen) {
        this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.data_read")));
        LevelStorageSource.LevelStorageAccess levelSourceAccess = createWorldAccess(levelId);
        if (levelSourceAccess == null) {
            return;
        }
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelSourceAccess);
        WorldDataConfiguration dataConfiguration = levelSettings.dataConfiguration();
        try {
            WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, dataConfiguration, false, false);
            WorldStem worldStem = (WorldStem) loadWorldDataBlocking(packConfig, context -> {
                WorldDimensions dimensions = (WorldDimensions) dimensionsProvider.apply(context.datapackWorldRegistries());
                WorldDimensions.Complete completeDimensions = dimensions.bake(context.datapackDimensions().lookupOrThrow((ResourceKey) Registries.LEVEL_STEM));
                return new WorldLoader.DataLoadOutput(new LevelDataAndDimensions.WorldDataAndGenSettings(new PrimaryLevelData(levelSettings, completeDimensions.specialWorldProperty(), completeDimensions.lifecycle()), new WorldGenSettings(options, dimensions)), completeDimensions.dimensionsRegistryAccess());
            }, WorldStem::new);
            this.minecraft.doWorldLoad(levelSourceAccess, packRepository, worldStem, Optional.empty(), true);
        } catch (Exception e) {
            LOGGER.warn("Failed to load datapacks, can't proceed with server load", e);
            levelSourceAccess.safeClose();
            this.minecraft.gui.setScreen(parentScreen);
        }
    }

    private LevelStorageSource.LevelStorageAccess createWorldAccess(final String levelId) {
        try {
            return this.levelSource.validateAndCreateAccess(levelId);
        } catch (IOException e) {
            LOGGER.warn("Failed to read level {} data", levelId, e);
            SystemToast.onWorldAccessFailure(this.minecraft, levelId);
            this.minecraft.gui.setScreen(null);
            return null;
        } catch (ContentValidationException e2) {
            LOGGER.warn("{}", e2.getMessage());
            this.minecraft.gui.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> {
                this.minecraft.gui.setScreen(null);
            }));
            return null;
        }
    }

    public void createLevelFromExistingSettings(final LevelStorageSource.LevelStorageAccess levelSourceAccess, final ReloadableServerResources serverResources, final LayeredRegistryAccess<RegistryLayer> registryAccess, final LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings, final Optional<GameRules> gameRules) {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelSourceAccess);
        CloseableResourceManager resourceManager = (CloseableResourceManager) new WorldLoader.PackConfig(packRepository, worldDataAndGenSettings.data().getDataConfiguration(), false, false).createResourceManager().getSecond();
        this.minecraft.doWorldLoad(levelSourceAccess, packRepository, new WorldStem(resourceManager, serverResources, registryAccess, worldDataAndGenSettings), gameRules, true);
    }

    public WorldStem loadWorldStem(final LevelStorageSource.LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final boolean safeMode, final PackRepository packRepository) throws Exception {
        WorldLoader.PackConfig packConfig = LevelStorageSource.getPackConfig(levelDataTag, packRepository, safeMode);
        return (WorldStem) loadWorldDataBlocking(packConfig, context -> {
            Registry<LevelStem> datapackDimensions = context.datapackDimensions().lookupOrThrow((ResourceKey) Registries.LEVEL_STEM);
            LevelDataAndDimensions data = LevelStorageSource.getLevelDataAndDimensions(worldAccess, levelDataTag, context.dataConfiguration(), datapackDimensions, context.datapackWorldRegistries());
            return new WorldLoader.DataLoadOutput(data.worldDataAndGenSettings(), data.dimensions().dimensionsRegistryAccess());
        }, WorldStem::new);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows$1Data  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldOpenFlows$1Data.class */
    public static final class C1Data extends Record {
        private final LevelSettings levelSettings;
        private final WorldOptions options;
        private final Registry<LevelStem> existingDimensions;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.1Data.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.C1Data.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.1Data.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.C1Data.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.1Data.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldOpenFlows.C1Data.equals(java.lang.Object):boolean");
        }

        C1Data(LevelSettings levelSettings, WorldOptions options, Registry<LevelStem> existingDimensions) {
            this.levelSettings = levelSettings;
            this.options = options;
            this.existingDimensions = existingDimensions;
        }

        public LevelSettings levelSettings() {
            return this.levelSettings;
        }

        public WorldOptions options() {
            return this.options;
        }

        public Registry<LevelStem> existingDimensions() {
            return this.existingDimensions;
        }
    }

    public Pair<LevelSettings, WorldCreationContext> recreateWorldData(final LevelStorageSource.LevelStorageAccess levelSourceAccess) throws Exception {
        PackRepository packRepository = ServerPacksSource.createPackRepository(levelSourceAccess);
        Dynamic<?> unfixedDataTag = levelSourceAccess.getUnfixedDataTag(false);
        int dataVersion = NbtUtils.getDataVersion(unfixedDataTag);
        if (DataFixers.getFileFixer().requiresFileFixing(dataVersion)) {
            throw new IllegalStateException("Can't recreate world before file fixing; shouldn't be able to get here");
        }
        Dynamic<?> levelDataTag = DataFixTypes.LEVEL.updateToCurrentVersion(DataFixers.getDataFixer(), unfixedDataTag, dataVersion);
        WorldLoader.PackConfig packConfig = LevelStorageSource.getPackConfig(levelDataTag, packRepository, false);
        return (Pair) loadWorldDataBlocking(packConfig, context -> {
            Registry<LevelStem> noDatapackDimensions = new MappedRegistry(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
            LevelDataAndDimensions existingData = LevelStorageSource.getLevelDataAndDimensions(levelSourceAccess, levelDataTag, context.dataConfiguration(), noDatapackDimensions, context.datapackWorldRegistries());
            return new WorldLoader.DataLoadOutput(new C1Data(existingData.worldDataAndGenSettings().data().getLevelSettings(), existingData.worldDataAndGenSettings().genSettings().options(), existingData.dimensions().dimensions()), context.datapackDimensions());
        }, resources, managers, registries, loadedData -> {
            resources.close();
            DataResult<GameRuleMap> existingGameRules = LevelStorageSource.readExistingSavedData(levelSourceAccess, registries.compositeAccess(), GameRuleMap.TYPE);
            existingGameRules.ifError(e -> {
                LOGGER.error("Failed to parse existing game rules: {}", e.message());
            });
            InitialWorldCreationOptions initialWorldCreationOptions = new InitialWorldCreationOptions(WorldCreationUiState.SelectedGameMode.SURVIVAL, (GameRuleMap) existingGameRules.result().orElse(GameRuleMap.of()), null);
            return Pair.of(loadedData.levelSettings, new WorldCreationContext(loadedData.options, new WorldDimensions(loadedData.existingDimensions), registries, managers, loadedData.levelSettings.dataConfiguration(), initialWorldCreationOptions));
        });
    }

    private <D, R> R loadWorldDataBlocking(final WorldLoader.PackConfig packConfig, final WorldLoader.WorldDataSupplier<D> worldDataGetter, final WorldLoader.ResultFactory<D, R> worldDataSupplier) throws Exception {
        long start = Util.getMillis();
        WorldLoader.InitConfig config = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, LevelBasedPermissionSet.GAMEMASTER);
        CompletableFuture<R> resourceLoad = WorldLoader.load(config, worldDataGetter, worldDataSupplier, Util.backgroundExecutor(), this.minecraft);
        Minecraft minecraft = this.minecraft;
        Objects.requireNonNull(resourceLoad);
        minecraft.managedBlock(this::isDone);
        long end = Util.getMillis();
        LOGGER.debug("World resource load blocked for {} ms", Long.valueOf(end - start));
        return resourceLoad.get();
    }

    private void askForBackup(final LevelStorageSource.LevelStorageAccess levelAccess, final boolean oldCustomized, final Runnable proceedCallback, final Runnable cancelCallback) {
        Component backupQuestion;
        Component backupWarning;
        if (oldCustomized) {
            backupQuestion = Component.translatable("selectWorld.backupQuestion.customized");
            backupWarning = Component.translatable("selectWorld.backupWarning.customized");
        } else {
            backupQuestion = Component.translatable("selectWorld.backupQuestion.experimental");
            backupWarning = Component.translatable("selectWorld.backupWarning.experimental");
        }
        this.minecraft.gui.setScreen(new BackupConfirmScreen(cancelCallback, backup, eraseCache -> {
            EditWorldScreen.conditionallyMakeBackupAndShowToast(backup, levelAccess).thenAcceptAsync(bool -> {
                proceedCallback.run();
            }, (Executor) this.minecraft);
        }, backupQuestion, backupWarning, false));
    }

    public static void confirmWorldCreation(final Minecraft minecraft, final CreateWorldScreen parent, final Lifecycle lifecycle, final Runnable task, final boolean skipWarning) {
        BooleanConsumer callback = confirmed -> {
            if (confirmed) {
                task.run();
            } else {
                minecraft.gui.setScreen(parent);
            }
        };
        if (skipWarning || lifecycle == Lifecycle.stable()) {
            task.run();
        } else if (lifecycle == Lifecycle.experimental()) {
            minecraft.gui.setScreen(new ConfirmScreen(callback, Component.translatable("selectWorld.warning.experimental.title"), Component.translatable("selectWorld.warning.experimental.question")));
        } else {
            minecraft.gui.setScreen(new ConfirmScreen(callback, Component.translatable("selectWorld.warning.deprecated.title"), Component.translatable("selectWorld.warning.deprecated.question")));
        }
    }

    public void openWorld(final String levelId, final Runnable onCancel) {
        this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.data_read")));
        LevelStorageSource.LevelStorageAccess worldAccess = createWorldAccess(levelId);
        if (worldAccess == null) {
            return;
        }
        openWorldLoadLevelData(worldAccess, onCancel);
    }

    private void openWorldLoadLevelData(final LevelStorageSource.LevelStorageAccess worldAccess, final Runnable onCancel) {
        this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.data_read")));
        try {
            Dynamic<?> levelDataTag = worldAccess.getUnfixedDataTag(false);
            LevelSummary summary = worldAccess.fixAndGetSummaryFromTag(levelDataTag);
            openWorldCheckVersionCompatibility(worldAccess, summary, levelDataTag, onCancel);
        } catch (IOException | NbtException | ReportedNbtException e) {
            this.minecraft.gui.setScreen(new RecoverWorldDataScreen(this.minecraft, success -> {
                if (success) {
                    openWorldLoadLevelData(worldAccess, onCancel);
                    return;
                }
                worldAccess.safeClose();
                onCancel.run();
            }, worldAccess));
        } catch (OutOfMemoryError e2) {
            MemoryReserve.release();
            String detailedMessage = "Ran out of memory trying to read level data of world folder \"" + worldAccess.getLevelId() + "\"";
            LOGGER.error(LogUtils.FATAL_MARKER, "{}", detailedMessage);
            OutOfMemoryError detailedException = new OutOfMemoryError("Ran out of memory reading level data");
            detailedException.initCause(e2);
            CrashReport crashReport = CrashReport.forThrowable(detailedException, detailedMessage);
            CrashReportCategory worldDetails = crashReport.addCategory("World details");
            worldDetails.setDetail("World folder", worldAccess.getLevelId());
            throw new ReportedException(crashReport);
        }
    }

    private void openWorldCheckVersionCompatibility(final LevelStorageSource.LevelStorageAccess worldAccess, final LevelSummary summary, final Dynamic<?> levelDataTag, final Runnable onCancel) {
        if (!summary.isCompatible()) {
            worldAccess.safeClose();
            this.minecraft.gui.setScreen(new AlertScreen(onCancel, Component.translatable("selectWorld.incompatible.title").withColor(CommonColors.RED), Component.translatable("selectWorld.incompatible.description", summary.getWorldVersionName())));
            return;
        }
        LevelSummary.BackupStatus backupStatus = summary.backupStatus();
        if (backupStatus.shouldBackup()) {
            String questionKey = "selectWorld.backupQuestion." + backupStatus.getTranslationKey();
            String warningKey = "selectWorld.backupWarning." + backupStatus.getTranslationKey();
            MutableComponent backupQuestion = Component.translatable(questionKey);
            if (backupStatus.isSevere()) {
                backupQuestion.withColor(CommonColors.SOFT_RED);
            }
            Component backupWarning = Component.translatable(warningKey, summary.getWorldVersionName(), SharedConstants.getCurrentVersion().name());
            this.minecraft.gui.setScreen(new BackupConfirmScreen(() -> {
                worldAccess.safeClose();
                onCancel.run();
            }, backup, eraseCache -> {
                createBackupAndOpenWorld(worldAccess, levelDataTag, onCancel, backup);
            }, backupQuestion, backupWarning, false));
            return;
        }
        upgradeAndOpenWorld(worldAccess, levelDataTag, onCancel);
    }

    private void createBackupAndOpenWorld(final LevelStorageSource.LevelStorageAccess levelAccess, final Dynamic<?> levelDataTag, final Runnable onCancel, final boolean backup) {
        EditWorldScreen.conditionallyMakeBackupAndShowToast(backup, levelAccess).thenAcceptAsync(bool -> {
            upgradeAndOpenWorld(levelAccess, levelDataTag, onCancel);
        }, (Executor) this.minecraft);
    }

    private void upgradeAndOpenWorld(final LevelStorageSource.LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final Runnable onCancel) {
        Runnable cleanup = () -> {
            worldAccess.safeClose();
            onCancel.run();
        };
        int dataVersion = NbtUtils.getDataVersion(levelDataTag);
        boolean requiresFileFixing = DataFixers.getFileFixer().requiresFileFixing(dataVersion);
        UpgradeProgress upgradeProgress = new UpgradeProgress();
        if (requiresFileFixing) {
            FileFixerProgressScreen progressScreen = new FileFixerProgressScreen(upgradeProgress);
            this.minecraft.setScreenAndShow(progressScreen);
        }
        Util.backgroundExecutor().execute(() -> {
            Dynamic<?> levelDataTagFixed = tryFileFixAndReportErrors(worldAccess, levelDataTag, upgradeProgress, cleanup);
            if (levelDataTagFixed == null) {
                return;
            }
            this.minecraft.execute(() -> {
                if (requiresFileFixing) {
                    ConfirmScreen loadConfirmScreen = new ConfirmScreen(result -> {
                        if (result) {
                            openWorldLoadLevelStem(worldAccess, levelDataTagFixed, false, onCancel);
                        } else {
                            cleanup.run();
                        }
                    }, Component.translatable("upgradeWorld.done"), Component.translatable("upgradeWorld.joinNow"));
                    this.minecraft.setScreenAndShow(loadConfirmScreen);
                    return;
                }
                openWorldLoadLevelStem(worldAccess, levelDataTagFixed, false, onCancel);
            });
        });
    }

    private Dynamic<?> tryFileFixAndReportErrors(final LevelStorageSource.LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final UpgradeProgress upgradeProgress, final Runnable cleanup) {
        try {
            Dynamic<?> levelDataTagFixed = DataFixers.getFileFixer().fix(worldAccess, levelDataTag, upgradeProgress);
            return levelDataTagFixed;
        } catch (AbortedFileFixException e) {
            this.minecraft.execute(() -> {
                Component message;
                LOGGER.error("File fixing was aborted", e);
                if (e.getCause() instanceof CowFSSymlinkException) {
                    this.minecraft.setScreenAndShow(new AlertScreen(cleanup, Component.translatable("upgradeWorld.symlink.title"), Component.translatable("upgradeWorld.symlink.message")));
                    return;
                }
                if (e.getCause() instanceof FileAlreadyExistsException) {
                    message = Component.translatable("upgradeWorld.aborted.file_already_exists");
                } else {
                    message = Component.translatable("upgradeWorld.aborted.message");
                }
                this.minecraft.setScreenAndShow(new FileFixerAbortedScreen(cleanup, message));
            });
            return null;
        } catch (CanceledFileFixException e2) {
            this.minecraft.execute(() -> {
                this.minecraft.setScreenAndShow(new AlertScreen(cleanup, Component.translatable("upgradeWorld.canceled.title"), Component.translatable("upgradeWorld.canceled.message"), CommonComponents.GUI_OK, true));
            });
            return null;
        } catch (FailedCleanupFileFixException e3) {
            this.minecraft.execute(() -> {
                this.minecraft.setScreenAndShow(new AlertScreen(cleanup, Component.translatable("upgradeWorld.failed_cleanup.title"), Component.translatable("upgradeWorld.failed_cleanup.message", Component.literal(e3.newWorldFolderName()).withColor(CommonColors.GRAY))));
            });
            return null;
        } catch (FileFixException e4) {
            this.minecraft.delayCrash(e4.makeReportedException().getReport());
            return null;
        } catch (Exception e5) {
            LOGGER.error("Failed to upgrade the file structure of the world.", e5);
            CrashReport report = CrashReport.forThrowable(e5, "Failed to update file structure");
            this.minecraft.delayCrash(report);
            return null;
        }
    }

    private void openWorldLoadLevelStem(final LevelStorageSource.LevelStorageAccess worldAccess, final Dynamic<?> levelDataTag, final boolean safeMode, final Runnable onCancel) {
        this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("selectWorld.resource_load")));
        PackRepository packRepository = ServerPacksSource.createPackRepository(worldAccess);
        try {
            WorldStem worldStem = loadWorldStem(worldAccess, levelDataTag, safeMode, packRepository);
            for (LevelStem levelStem : worldStem.registries().compositeAccess().lookupOrThrow((ResourceKey) Registries.LEVEL_STEM)) {
                levelStem.generator().validate();
            }
            openWorldCheckWorldStemCompatibility(worldAccess, worldStem, packRepository, onCancel);
        } catch (Exception e) {
            LOGGER.warn("Failed to load level data or datapacks, can't proceed with server load", e);
            if (!safeMode) {
                this.minecraft.gui.setScreen(new DatapackLoadFailureScreen(() -> {
                    worldAccess.safeClose();
                    onCancel.run();
                }, () -> {
                    openWorldLoadLevelStem(worldAccess, levelDataTag, true, onCancel);
                }));
                return;
            }
            worldAccess.safeClose();
            this.minecraft.gui.setScreen(new AlertScreen(onCancel, Component.translatable("datapackFailure.safeMode.failed.title"), Component.translatable("datapackFailure.safeMode.failed.description"), CommonComponents.GUI_BACK, true));
        }
    }

    private void openWorldCheckWorldStemCompatibility(final LevelStorageSource.LevelStorageAccess worldAccess, final WorldStem worldStem, final PackRepository packRepository, final Runnable onCancel) {
        LevelDataAndDimensions.WorldDataAndGenSettings worldDataAndGenSettings = worldStem.worldDataAndGenSettings();
        WorldData data = worldDataAndGenSettings.data();
        boolean oldCustomized = worldDataAndGenSettings.genSettings().options().isOldCustomizedWorld();
        boolean unstable = data.worldGenSettingsLifecycle() != Lifecycle.stable();
        if (oldCustomized || unstable) {
            askForBackup(worldAccess, oldCustomized, () -> {
                openWorldLoadBundledResourcePack(worldAccess, worldStem, packRepository, onCancel);
            }, () -> {
                worldStem.close();
                worldAccess.safeClose();
                onCancel.run();
            });
        } else {
            openWorldLoadBundledResourcePack(worldAccess, worldStem, packRepository, onCancel);
        }
    }

    private void openWorldLoadBundledResourcePack(final LevelStorageSource.LevelStorageAccess worldAccess, final WorldStem worldStem, final PackRepository packRepository, final Runnable onCancel) {
        DownloadedPackSource packSource = this.minecraft.getDownloadedPackSource();
        loadBundledResourcePack(packSource, worldAccess).thenApply(unused -> {
            return true;
        }).exceptionallyComposeAsync(t -> {
            LOGGER.warn("Failed to load pack: ", t);
            return promptBundledPackLoadFailure();
        }, this.minecraft).thenAcceptAsync(result -> {
            if (result.booleanValue()) {
                openWorldCheckDiskSpace(worldAccess, worldStem, packSource, packRepository, onCancel);
                return;
            }
            packSource.popAll();
            worldStem.close();
            worldAccess.safeClose();
            onCancel.run();
        }, (Executor) this.minecraft).exceptionally(e -> {
            this.minecraft.delayCrash(CrashReport.forThrowable(e, "Load world"));
            return null;
        });
    }

    private void openWorldCheckDiskSpace(final LevelStorageSource.LevelStorageAccess worldAccess, final WorldStem worldStem, final DownloadedPackSource packSource, final PackRepository packRepository, final Runnable onCancel) {
        if (worldAccess.checkForLowDiskSpace()) {
            Screen screen = new ConfirmScreen(skip -> {
                if (skip) {
                    openWorldDoLoad(worldAccess, worldStem, packRepository);
                    return;
                }
                packSource.popAll();
                worldStem.close();
                worldAccess.safeClose();
                onCancel.run();
            }, Component.translatable("selectWorld.warning.lowDiskSpace.title").withStyle(ChatFormatting.RED), Component.translatable("selectWorld.warning.lowDiskSpace.description"), CommonComponents.GUI_CONTINUE, CommonComponents.GUI_BACK);
            this.minecraft.gui.setScreen(screen);
            return;
        }
        openWorldDoLoad(worldAccess, worldStem, packRepository);
    }

    private void openWorldDoLoad(final LevelStorageSource.LevelStorageAccess worldAccess, final WorldStem worldStem, final PackRepository packRepository) {
        this.minecraft.doWorldLoad(worldAccess, packRepository, worldStem, Optional.empty(), false);
    }

    private CompletableFuture<Void> loadBundledResourcePack(final DownloadedPackSource packSource, final LevelStorageSource.LevelStorageAccess levelSourceAccess) {
        Path mapResourceFile = levelSourceAccess.getLevelPath(LevelResource.MAP_RESOURCE_FILE);
        if (Files.exists(mapResourceFile, new LinkOption[0]) && !Files.isDirectory(mapResourceFile, new LinkOption[0])) {
            packSource.configureForLocalWorld();
            CompletableFuture<Void> result = packSource.waitForPackFeedback(WORLD_PACK_ID);
            packSource.pushLocalPack(WORLD_PACK_ID, mapResourceFile);
            return result;
        }
        return CompletableFuture.completedFuture(null);
    }

    private CompletableFuture<Boolean> promptBundledPackLoadFailure() {
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        Objects.requireNonNull(result);
        Screen screen = new ConfirmScreen((v1) -> {
            r2.complete(v1);
        }, Component.translatable("multiplayer.texturePrompt.failure.line1"), Component.translatable("multiplayer.texturePrompt.failure.line2"), CommonComponents.GUI_PROCEED, CommonComponents.GUI_CANCEL);
        this.minecraft.gui.setScreen(screen);
        return result;
    }
}
