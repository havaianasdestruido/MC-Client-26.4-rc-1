package net.minecraft.client.gui.screens.worldselection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.util.FileUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageException;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldCreationUiState.class */
public class WorldCreationUiState {
    private static final Component DEFAULT_WORLD_NAME = Component.translatable("selectWorld.newWorld");
    private SelectedGameMode gameMode;
    private Boolean allowCommands;
    private String seed;
    private boolean generateStructures;
    private boolean bonusChest;
    private final Path savesFolder;
    private String targetFolder;
    private WorldCreationContext settings;
    private WorldTypeEntry worldType;
    private GameRules gameRules;
    private final List<Consumer<WorldCreationUiState>> listeners = new ArrayList();
    private String name = DEFAULT_WORLD_NAME.getString();
    private Difficulty difficulty = Difficulty.NORMAL;
    private final List<WorldTypeEntry> normalPresetList = new ArrayList();
    private final List<WorldTypeEntry> altPresetList = new ArrayList();

    public WorldCreationUiState(final Path savesFolder, final WorldCreationContext settings, final Optional<ResourceKey<WorldPreset>> preset, final OptionalLong seed) {
        this.gameMode = SelectedGameMode.SURVIVAL;
        this.savesFolder = savesFolder;
        this.settings = settings;
        this.worldType = new WorldTypeEntry(findPreset(settings, preset).orElse(null));
        updatePresetLists();
        this.seed = seed.isPresent() ? Long.toString(seed.getAsLong()) : LocalTime.ROOT_LOCALE;
        this.generateStructures = settings.options().generateStructures();
        this.bonusChest = settings.options().generateBonusChest();
        this.targetFolder = findResultFolder(this.name);
        this.gameMode = settings.initialWorldCreationOptions().selectedGameMode();
        this.gameRules = new GameRules(settings.dataConfiguration().enabledFeatures());
        this.gameRules.setAll(settings.initialWorldCreationOptions().gameRuleOverwrites(), (MinecraftServer) null);
        Optional.ofNullable(settings.initialWorldCreationOptions().flatLevelPreset()).flatMap(key -> {
            return settings.worldgenLoadContext().lookup(Registries.FLAT_LEVEL_GENERATOR_PRESET).flatMap(registry -> {
                return registry.get(key);
            });
        }).map(reference -> {
            return ((FlatLevelGeneratorPreset) reference.value()).settings();
        }).ifPresent(generatorSettings -> {
            updateDimensions(PresetEditor.flatWorldConfigurator(generatorSettings));
        });
    }

    public void addListener(final Consumer<WorldCreationUiState> action) {
        this.listeners.add(action);
    }

    public void onChanged() {
        boolean bonusChest = isBonusChest();
        if (bonusChest != this.settings.options().generateBonusChest()) {
            this.settings = this.settings.withOptions(options -> {
                return options.withBonusChest(bonusChest);
            });
        }
        boolean generateStructures = isGenerateStructures();
        if (generateStructures != this.settings.options().generateStructures()) {
            this.settings = this.settings.withOptions(options2 -> {
                return options2.withStructures(generateStructures);
            });
        }
        for (Consumer<WorldCreationUiState> listener : this.listeners) {
            listener.accept(this);
        }
    }

    public void setName(final String name) {
        this.name = name;
        this.targetFolder = findResultFolder(name);
        onChanged();
    }

    private String findResultFolder(final String name) {
        if (!Files.exists(this.savesFolder, new LinkOption[0])) {
            try {
                Files.createDirectory(this.savesFolder, new FileAttribute[0]);
            } catch (IOException e) {
                throw new LevelStorageException(Component.literal("Could not create save folder"), e);
            }
        }
        String trimmedName = name.trim();
        try {
            return FileUtil.findAvailableName(this.savesFolder, !trimmedName.isEmpty() ? trimmedName : DEFAULT_WORLD_NAME.getString(), LocalTime.ROOT_LOCALE);
        } catch (Exception e2) {
            try {
                return FileUtil.findAvailableName(this.savesFolder, "World", LocalTime.ROOT_LOCALE);
            } catch (IOException e3) {
                throw new LevelStorageException(Component.literal("Could not create world folder"), e3);
            }
        }
    }

    public String getName() {
        return this.name;
    }

    public String getTargetFolder() {
        return this.targetFolder;
    }

    public void setGameMode(final SelectedGameMode gameMode) {
        this.gameMode = gameMode;
        onChanged();
    }

    public SelectedGameMode getGameMode() {
        if (isDebug()) {
            return SelectedGameMode.DEBUG;
        }
        return this.gameMode;
    }

    public void setDifficulty(final Difficulty difficulty) {
        this.difficulty = difficulty;
        onChanged();
    }

    public Difficulty getDifficulty() {
        if (isHardcore()) {
            return Difficulty.HARD;
        }
        return this.difficulty;
    }

    public boolean isHardcore() {
        return getGameMode() == SelectedGameMode.HARDCORE;
    }

    public void setAllowCommands(final boolean allowCommands) {
        this.allowCommands = Boolean.valueOf(allowCommands);
        onChanged();
    }

    public boolean isAllowCommands() {
        if (isDebug()) {
            return true;
        }
        if (isHardcore()) {
            return false;
        }
        if (this.allowCommands == null) {
            return getGameMode() == SelectedGameMode.CREATIVE;
        }
        return this.allowCommands.booleanValue();
    }

    public void setSeed(final String seed) {
        this.seed = seed;
        this.settings = this.settings.withOptions(options -> {
            return options.withSeed(WorldOptions.parseSeed(getSeed()));
        });
        onChanged();
    }

    public String getSeed() {
        return this.seed;
    }

    public void setGenerateStructures(final boolean generateStructures) {
        this.generateStructures = generateStructures;
        onChanged();
    }

    public boolean isGenerateStructures() {
        if (isDebug()) {
            return false;
        }
        return this.generateStructures;
    }

    public void setBonusChest(final boolean bonusChest) {
        this.bonusChest = bonusChest;
        onChanged();
    }

    public boolean isBonusChest() {
        if (isDebug() || isHardcore()) {
            return false;
        }
        return this.bonusChest;
    }

    public void setSettings(final WorldCreationContext settings) {
        this.settings = settings;
        updatePresetLists();
        onChanged();
    }

    public WorldCreationContext getSettings() {
        return this.settings;
    }

    public void updateDimensions(final WorldCreationContext.DimensionsUpdater modifier) {
        this.settings = this.settings.withDimensions(modifier);
        onChanged();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean tryUpdateDataConfiguration(final WorldDataConfiguration newConfig) {
        WorldDataConfiguration oldConfig = this.settings.dataConfiguration();
        if (oldConfig.dataPacks().getEnabled().equals(newConfig.dataPacks().getEnabled()) && oldConfig.enabledFeatures().equals(newConfig.enabledFeatures())) {
            this.settings = new WorldCreationContext(this.settings.options(), this.settings.datapackDimensions(), this.settings.selectedDimensions(), this.settings.worldgenRegistries(), this.settings.dataPackResources(), newConfig, this.settings.initialWorldCreationOptions());
            return true;
        }
        return false;
    }

    public boolean isDebug() {
        return this.settings.selectedDimensions().isDebug();
    }

    public void setWorldType(final WorldTypeEntry worldType) {
        this.worldType = worldType;
        Holder<WorldPreset> preset = worldType.preset();
        if (preset != null) {
            updateDimensions(registryAccess, dimensions -> {
                return ((WorldPreset) preset.value()).createWorldDimensions();
            });
        }
    }

    public WorldTypeEntry getWorldType() {
        return this.worldType;
    }

    public PresetEditor getPresetEditor() {
        Holder<WorldPreset> preset = getWorldType().preset();
        if (preset != null) {
            return PresetEditor.EDITORS.get(preset.unwrapKey());
        }
        return null;
    }

    public List<WorldTypeEntry> getNormalPresetList() {
        return this.normalPresetList;
    }

    public List<WorldTypeEntry> getAltPresetList() {
        return this.altPresetList;
    }

    private void updatePresetLists() {
        Registry<WorldPreset> presetRegistry = getSettings().worldgenLoadContext().lookupOrThrow((ResourceKey) Registries.WORLD_PRESET);
        this.normalPresetList.clear();
        this.normalPresetList.addAll(getNonEmptyList(presetRegistry, WorldPresetTags.NORMAL).orElseGet(() -> {
            return presetRegistry.listElements().map((v1) -> {
                return new WorldTypeEntry(v1);
            }).toList();
        }));
        this.altPresetList.clear();
        this.altPresetList.addAll(getNonEmptyList(presetRegistry, WorldPresetTags.EXTENDED).orElse(this.normalPresetList));
        Holder<WorldPreset> preset = this.worldType.preset();
        if (preset != null) {
            WorldTypeEntry newPreset = (WorldTypeEntry) findPreset(getSettings(), preset.unwrapKey()).map(WorldTypeEntry::new).orElse((WorldTypeEntry) this.normalPresetList.getFirst());
            boolean isCustomizablePreset = PresetEditor.EDITORS.get(preset.unwrapKey()) != null;
            if (isCustomizablePreset) {
                this.worldType = newPreset;
            } else {
                setWorldType(newPreset);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldCreationUiState$WorldTypeEntry.class */
    public static final class WorldTypeEntry extends Record {
        private final Holder<WorldPreset> preset;
        private static final Component CUSTOM_WORLD_DESCRIPTION = Component.translatable("generator.custom");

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry.equals(java.lang.Object):boolean");
        }

        public WorldTypeEntry(Holder<WorldPreset> preset) {
            this.preset = preset;
        }

        public Holder<WorldPreset> preset() {
            return this.preset;
        }

        public Component describePreset() {
            return (Component) Optional.ofNullable(this.preset).flatMap((v0) -> {
                return v0.unwrapKey();
            }).map(key -> {
                return Component.translatable(key.identifier().toLanguageKey("generator"));
            }).orElse(CUSTOM_WORLD_DESCRIPTION);
        }

        public boolean isAmplified() {
            return Optional.ofNullable(this.preset).flatMap((v0) -> {
                return v0.unwrapKey();
            }).filter(k -> {
                return k.equals(WorldPresets.AMPLIFIED);
            }).isPresent();
        }
    }

    private static Optional<Holder<WorldPreset>> findPreset(final WorldCreationContext settings, final Optional<ResourceKey<WorldPreset>> preset) {
        return preset.flatMap(k -> {
            return settings.worldgenLoadContext().lookupOrThrow((ResourceKey) Registries.WORLD_PRESET).get(k);
        });
    }

    private static Optional<List<WorldTypeEntry>> getNonEmptyList(final Registry<WorldPreset> presetRegistry, final TagKey<WorldPreset> id) {
        return presetRegistry.get(id).map(tag -> {
            return tag.stream().map(WorldTypeEntry::new).toList();
        }).filter(l -> {
            return !l.isEmpty();
        });
    }

    public void setGameRules(final GameRules gameRules) {
        this.gameRules = gameRules;
        onChanged();
    }

    public GameRules getGameRules() {
        return this.gameRules;
    }

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/WorldCreationUiState$SelectedGameMode.class */
    public enum SelectedGameMode {
        SURVIVAL("survival", GameType.SURVIVAL),
        HARDCORE("hardcore", GameType.SURVIVAL),
        CREATIVE("creative", GameType.CREATIVE),
        DEBUG("spectator", GameType.SPECTATOR);
        
        public final GameType gameType;
        public final Component displayName;
        private final Component info;

        SelectedGameMode(final String name, final GameType gameType) {
            this.gameType = gameType;
            this.displayName = Component.translatable("selectWorld.gameMode." + name);
            this.info = Component.translatable("selectWorld.gameMode." + name + ".info");
        }

        public Component getInfo() {
            return this.info;
        }
    }
}
