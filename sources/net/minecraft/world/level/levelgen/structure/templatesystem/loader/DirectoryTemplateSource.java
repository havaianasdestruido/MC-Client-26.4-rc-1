package net.minecraft.world.level.levelgen.structure.templatesystem.loader;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/loader/DirectoryTemplateSource.class */
public class DirectoryTemplateSource extends TemplateSource {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path sourceDir;
    private final FileToIdConverter fileToIdConverter;
    private final boolean loadAsText;

    public DirectoryTemplateSource(final DataFixer fixerUpper, final HolderGetter<Block> blockLookup, final Path sourceDir, final PackType packType, final FileToIdConverter fileToIdConverter, final boolean loadAsText) {
        this(fixerUpper, blockLookup, sourceDir.resolve(packType.getDirectory()), fileToIdConverter, loadAsText);
    }

    public DirectoryTemplateSource(final DataFixer fixerUpper, final HolderGetter<Block> blockLookup, final Path sourceDir, final FileToIdConverter fileToIdConverter, final boolean loadAsText) {
        super(fixerUpper, blockLookup);
        this.sourceDir = sourceDir;
        this.fileToIdConverter = fileToIdConverter;
        this.loadAsText = loadAsText;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.loader.TemplateSource
    public Optional<StructureTemplate> load(final Identifier id) {
        if (!Files.isDirectory(this.sourceDir, new LinkOption[0])) {
            return Optional.empty();
        }
        IoSupplier<InputStream> resource = PathPackResources.getResource(this.sourceDir, this.fileToIdConverter.idToFile(id));
        if (resource == null) {
            return Optional.empty();
        }
        return load(resource, this.loadAsText, e -> {
            LOGGER.error("Couldn't load structure from {}:{}", new Object[]{this.sourceDir, id, e});
        });
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.loader.TemplateSource
    public Stream<Identifier> list() {
        if (!Files.isDirectory(this.sourceDir, new LinkOption[0])) {
            return Stream.empty();
        }
        Stream.Builder<Identifier> resultBuilder = Stream.builder();
        Set<String> namespaces = PathPackResources.getNamespaces(this.sourceDir);
        for (String namespace : namespaces) {
            PathPackResources.listResources(this.sourceDir, namespace, this.fileToIdConverter.prefix(), id, ioSupplier -> {
                if (this.fileToIdConverter.extensionMatches(id)) {
                    resultBuilder.accept(this.fileToIdConverter.fileToId(id));
                }
            });
        }
        return resultBuilder.build();
    }
}
