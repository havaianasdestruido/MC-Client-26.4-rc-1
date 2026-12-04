package net.minecraft.world.level.levelgen.structure.templatesystem.loader;

import java.nio.file.Path;
import java.util.List;
import net.minecraft.IdentifierException;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.FileUtil;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/loader/TemplatePathFactory.class */
public class TemplatePathFactory {
    private final Path sourceDir;

    public TemplatePathFactory(final Path sourceDir, final PackType packType) {
        this(sourceDir.resolve(packType.getDirectory()));
    }

    public TemplatePathFactory(final Path sourceDir) {
        this.sourceDir = sourceDir;
    }

    public Path createAndValidatePathToStructure(final Identifier id, final FileToIdConverter converter) {
        return createAndValidatePathToStructure(converter.idToFile(id));
    }

    public Path createAndValidatePathToStructure(final Identifier resourceLocation) {
        Path namespacePath = this.sourceDir.resolve(resourceLocation.getNamespace());
        List<String> decomposedPath = (List) FileUtil.decomposePath(resourceLocation.getPath()).getOrThrow(msg -> {
            return new IdentifierException("Invalid file path '" + String.valueOf(resourceLocation) + "': " + msg);
        });
        if (!decomposedPath.stream().allMatch(FileUtil::isPathPartPortable)) {
            throw new IdentifierException("Resource path '" + String.valueOf(resourceLocation) + "' is not portable");
        }
        return FileUtil.resolvePath(namespacePath, decomposedPath);
    }
}
