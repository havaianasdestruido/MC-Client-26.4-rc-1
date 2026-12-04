package net.minecraft.server.packs;

import com.google.common.base.Joiner;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.DevUtil;
import net.minecraft.util.FileUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/PathPackResources.class */
public class PathPackResources extends AbstractPackMetadataResources implements PackResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Joiner PATH_JOINER = Joiner.on("/");
    private final Path root;

    public PathPackResources(final PackLocationInfo location, final Path root) {
        super(location);
        this.root = root;
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public IoSupplier<InputStream> getRootResource(final String... path) {
        FileUtil.validatePath(path);
        Path pathInRoot = FileUtil.resolvePath(this.root, List.of((Object[]) path));
        if (Files.exists(pathInRoot, new LinkOption[0])) {
            return IoSupplier.create(pathInRoot);
        }
        return null;
    }

    public static boolean validatePath(final Path path) {
        if (!SharedConstants.DEBUG_VALIDATE_RESOURCE_PATH_CASE || path.getFileSystem() != FileSystems.getDefault()) {
            return true;
        }
        try {
            return path.toRealPath(new LinkOption[0]).endsWith(path);
        } catch (IOException e) {
            LOGGER.warn("Failed to resolve real path for {}", path, e);
            return false;
        }
    }

    private Path topPackDir(final PackType type) {
        return this.root.resolve(type.getDirectory());
    }

    @Override // net.minecraft.server.packs.PackResources
    public IoSupplier<InputStream> getResource(final PackType type, final Identifier location) {
        Path topDir = topPackDir(type);
        return getResource(topDir, location);
    }

    public static IoSupplier<InputStream> getResource(final Path topDir, final Identifier location) {
        Path namespaceDir = topDir.resolve(location.getNamespace());
        return (IoSupplier) FileUtil.decomposePath(location.getPath()).mapOrElse(decomposedPath -> {
            Path resolvedPath = FileUtil.resolvePath(namespaceDir, decomposedPath);
            return returnFileIfExists(resolvedPath);
        }, error -> {
            LOGGER.error("Invalid path {}: {}", location, error.message());
            return null;
        });
    }

    private static IoSupplier<InputStream> returnFileIfExists(final Path resolvedPath) {
        if (Files.exists(resolvedPath, new LinkOption[0]) && validatePath(resolvedPath)) {
            return IoSupplier.create(resolvedPath);
        }
        return null;
    }

    @Override // net.minecraft.server.packs.PackResources
    public void listResources(final PackType type, final String namespace, final String directory, final PackResources.ResourceOutput output) {
        Path topDir = topPackDir(type);
        listResources(topDir, namespace, directory, output);
    }

    public static void listResources(final Path topPath, final String namespace, final String directory, final PackResources.ResourceOutput output) {
        FileUtil.decomposePath(directory).ifSuccess(decomposedPath -> {
            Path namespaceDir = topPath.resolve(namespace);
            listPath(namespace, namespaceDir, decomposedPath, output);
        }).ifError(error -> {
            LOGGER.error("Invalid path {}: {}", directory, error.message());
        });
    }

    public static void listPath(final String namespace, final Path topDir, final List<String> decomposedPrefixPath, final PackResources.ResourceOutput output) {
        Path targetPath = FileUtil.resolvePath(topDir, decomposedPrefixPath);
        try {
            Stream<Path> files = Files.find(targetPath, Integer.MAX_VALUE, PathPackResources::isRegularFile, new FileVisitOption[0]);
            files.forEach(file -> {
                String resourcePath = PATH_JOINER.join(topDir.relativize(file));
                Identifier identifier = Identifier.tryBuild(namespace, resourcePath);
                if (identifier != null) {
                    output.accept(identifier, IoSupplier.create(file));
                } else {
                    DevUtil.logAndPauseIfInIde(String.format(Locale.ROOT, "Invalid path in pack: %s:%s, ignoring", namespace, resourcePath));
                }
            });
            if (files != null) {
                files.close();
            }
        } catch (NoSuchFileException | NotDirectoryException e) {
        } catch (IOException e2) {
            LOGGER.error("Failed to list path {}", targetPath, e2);
        }
    }

    private static boolean isRegularFile(final Path file, final BasicFileAttributes attributes) {
        if (DevUtil.IS_RUNNING_IN_IDE) {
            return attributes.isRegularFile() && !StringUtils.equalsIgnoreCase(file.getFileName().toString(), ".ds_store");
        }
        return attributes.isRegularFile();
    }

    @Override // net.minecraft.server.packs.PackResources
    public Set<String> getNamespaces(final PackType type) {
        Path assetRoot = topPackDir(type);
        return getNamespaces(assetRoot);
    }

    public static Set<String> getNamespaces(final Path rootDir) {
        DirectoryStream<Path> directDirs;
        Set<String> namespaces = new HashSet<>();
        try {
            directDirs = Files.newDirectoryStream(rootDir);
        } catch (NoSuchFileException | NotDirectoryException e) {
        } catch (IOException e2) {
            LOGGER.error("Failed to list path {}", rootDir, e2);
        }
        try {
            for (Path directDir : directDirs) {
                if (!Files.isDirectory(directDir, new LinkOption[0])) {
                    LOGGER.warn("Non-directory entry {} found in namespace directory, rejecting", directDir);
                } else {
                    String namespace = directDir.getFileName().toString();
                    if (Identifier.isValidNamespace(namespace)) {
                        namespaces.add(namespace);
                    } else {
                        LOGGER.warn("Non {} character in namespace {} in pack directory {}, ignoring", new Object[]{Identifier.ALLOWED_NAMESPACE_CHARACTERS, namespace, rootDir});
                    }
                }
            }
            if (directDirs != null) {
                directDirs.close();
            }
            return namespaces;
        } catch (Throwable th) {
            if (directDirs != null) {
                try {
                    directDirs.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // net.minecraft.server.packs.PackMetadataResources, java.lang.AutoCloseable
    public void close() {
    }

    /* loaded from: client (1).jar:net/minecraft/server/packs/PathPackResources$PathResourcesSupplier.class */
    public static class PathResourcesSupplier implements Pack.ResourcesSupplier {
        private final Path content;

        public PathResourcesSupplier(final Path content) {
            this.content = content;
        }

        private PathPackResources openPrimaryResources(final PackLocationInfo location) {
            return new PathPackResources(location, this.content);
        }

        @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
        public PackMetadataResources openMetadata(final PackLocationInfo location) {
            return openPrimaryResources(location);
        }

        @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
        public Stream<PackResources> openResources(final PackLocationInfo location, final Pack.Metadata metadata) {
            PackResources primary = openPrimaryResources(location);
            List<String> overlays = metadata.overlays();
            if (overlays.isEmpty()) {
                return Stream.of(primary);
            }
            List<PackResources> overlayResources = new ArrayList<>(overlays.size());
            for (String overlay : overlays) {
                Path overlayRoot = this.content.resolve(overlay);
                overlayResources.add(new PathPackResources(location, overlayRoot));
            }
            return Stream.of(new OverlayedPackResources(primary, overlayResources));
        }
    }
}
