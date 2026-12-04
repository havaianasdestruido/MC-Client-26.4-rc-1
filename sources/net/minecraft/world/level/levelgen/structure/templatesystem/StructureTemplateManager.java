package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.DirectoryTemplateSource;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.ResourceManagerTemplateSource;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.TemplatePathFactory;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.TemplateSource;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager.class */
public class StructureTemplateManager {
    public static final String STRUCTURE_DIRECTORY_NAME = "structure";
    private final Map<Identifier, Optional<StructureTemplate>> structureRepository = new ConcurrentHashMap();
    private final ResourceManagerTemplateSource resourceManagerSource;
    private final List<TemplateSource> sources;
    private final TemplatePathFactory worldTemplates;
    private final TemplatePathFactory testTemplates;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String STRUCTURE_FILE_EXTENSION = ".nbt";
    public static final FileToIdConverter WORLD_STRUCTURE_LISTER = new FileToIdConverter("structure", STRUCTURE_FILE_EXTENSION);
    private static final String STRUCTURE_TEXT_FILE_EXTENSION = ".snbt";
    private static final FileToIdConverter WORLD_TEXT_STRUCTURE_LISTER = new FileToIdConverter("structure", STRUCTURE_TEXT_FILE_EXTENSION);
    private static final FileToIdConverter RESOURCE_STRUCTURE_LISTER = new FileToIdConverter("structure", STRUCTURE_FILE_EXTENSION);
    public static final FileToIdConverter RESOURCE_TEXT_STRUCTURE_LISTER = new FileToIdConverter("structure", STRUCTURE_TEXT_FILE_EXTENSION);

    public StructureTemplateManager(final ResourceManager resourceManager, final LevelStorageSource.LevelStorageAccess storage, final DataFixer fixerUpper, final HolderGetter<Block> blockLookup) {
        this.resourceManagerSource = new ResourceManagerTemplateSource(fixerUpper, blockLookup, resourceManager, RESOURCE_STRUCTURE_LISTER);
        Path generatedDir = storage.getLevelPath(LevelResource.GENERATED_DIR).normalize();
        this.worldTemplates = new TemplatePathFactory(generatedDir);
        if (StructureUtils.testStructuresTargetDir != null) {
            this.testTemplates = new TemplatePathFactory(StructureUtils.testStructuresTargetDir, PackType.SERVER_DATA);
        } else {
            this.testTemplates = null;
        }
        ImmutableList.Builder<TemplateSource> sources = ImmutableList.builder();
        sources.add(new DirectoryTemplateSource(fixerUpper, blockLookup, generatedDir, WORLD_STRUCTURE_LISTER, false));
        if (StructureUtils.testStructuresSourceDir != null) {
            sources.add(new DirectoryTemplateSource(fixerUpper, blockLookup, StructureUtils.testStructuresSourceDir, PackType.SERVER_DATA, RESOURCE_TEXT_STRUCTURE_LISTER, true));
        }
        sources.add(this.resourceManagerSource);
        this.sources = sources.build();
    }

    public StructureTemplate getOrEmpty(final Identifier id) {
        return get(id).orElse(StructureTemplate.EMPTY);
    }

    public Optional<StructureTemplate> get(final Identifier id) {
        return this.structureRepository.computeIfAbsent(id, this::tryLoad);
    }

    public Stream<Identifier> listTemplates() {
        return this.sources.stream().flatMap((v0) -> {
            return v0.list();
        }).distinct();
    }

    private Optional<StructureTemplate> tryLoad(final Identifier id) {
        Optional<StructureTemplate> loaded;
        for (TemplateSource source : this.sources) {
            try {
                loaded = source.load(id);
            } catch (Exception e) {
            }
            if (loaded.isPresent()) {
                return loaded;
            }
        }
        return Optional.empty();
    }

    public void onResourceManagerReload(final ResourceManager resourceManager) {
        this.resourceManagerSource.setResourceManager(resourceManager);
        this.structureRepository.clear();
    }

    public void store(final Identifier id, final StructureTemplate template) {
        this.structureRepository.put(id, Optional.of(template));
    }

    public boolean save(final Identifier id) {
        Path file;
        boolean saveAsText;
        Optional<StructureTemplate> structureTemplate = this.structureRepository.get(id);
        if (structureTemplate.isEmpty()) {
            return false;
        }
        if (SharedConstants.DEBUG_SAVE_STRUCTURES_AS_SNBT) {
            file = this.worldTemplates.createAndValidatePathToStructure(id, WORLD_TEXT_STRUCTURE_LISTER);
            saveAsText = true;
        } else {
            file = this.worldTemplates.createAndValidatePathToStructure(id, WORLD_STRUCTURE_LISTER);
            saveAsText = false;
        }
        try {
            return save(file, structureTemplate.get(), saveAsText);
        } catch (Exception e) {
            LOGGER.warn("Failed to save structure file {} to {}", new Object[]{id, file, e});
            return false;
        }
    }

    public static boolean save(final Path file, final StructureTemplate structureTemplate, final boolean asText) throws IOException {
        Path parent = file.getParent();
        if (parent == null) {
            return false;
        }
        FileUtil.createDirectoriesSafe(parent);
        CompoundTag tag = structureTemplate.save(new CompoundTag());
        if (asText) {
            NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, file, NbtUtils.structureToSnbt(tag));
            return true;
        }
        OutputStream output = new FileOutputStream(file.toFile());
        try {
            NbtIo.writeCompressed(tag, output);
            output.close();
            return true;
        } catch (Throwable th) {
            try {
                output.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public TemplatePathFactory worldTemplates() {
        return this.worldTemplates;
    }

    public TemplatePathFactory testTemplates() {
        return this.testTemplates;
    }

    public void remove(final Identifier id) {
        this.structureRepository.remove(id);
    }
}
