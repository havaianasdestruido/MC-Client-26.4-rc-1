package net.minecraft.server.packs;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/packs/FilePackResources.class */
public class FilePackResources extends AbstractPackMetadataResources implements PackResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final SharedZipFileAccess zipFileAccess;
    private final String prefix;

    private FilePackResources(final PackLocationInfo location, final SharedZipFileAccess zipFileAccess, final String prefix) {
        super(location);
        this.zipFileAccess = zipFileAccess;
        this.prefix = prefix;
    }

    private static String getPathFromLocation(final PackType type, final Identifier location) {
        return String.format(Locale.ROOT, "%s/%s/%s", type.getDirectory(), location.getNamespace(), location.getPath());
    }

    @Override // net.minecraft.server.packs.PackMetadataResources
    public IoSupplier<InputStream> getRootResource(final String... path) {
        return getResource(String.join("/", path));
    }

    @Override // net.minecraft.server.packs.PackResources
    public IoSupplier<InputStream> getResource(final PackType type, final Identifier location) {
        return getResource(getPathFromLocation(type, location));
    }

    private String addPrefix(final String path) {
        if (this.prefix.isEmpty()) {
            return path;
        }
        return this.prefix + "/" + path;
    }

    private IoSupplier<InputStream> getResource(final String path) {
        ZipEntry entry;
        ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile == null || (entry = zipFile.getEntry(addPrefix(path))) == null) {
            return null;
        }
        return IoSupplier.create(zipFile, entry);
    }

    @Override // net.minecraft.server.packs.PackResources
    public Set<String> getNamespaces(final PackType type) {
        ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile == null) {
            return Set.of();
        }
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        Set<String> namespaces = new HashSet<>();
        String typePrefix = addPrefix(type.getDirectory() + "/");
        while (entries.hasMoreElements()) {
            ZipEntry zipEntry = entries.nextElement();
            String name = zipEntry.getName();
            String namespace = extractNamespace(typePrefix, name);
            if (!namespace.isEmpty()) {
                if (Identifier.isValidNamespace(namespace)) {
                    namespaces.add(namespace);
                } else {
                    LOGGER.warn("Non {} character in namespace {} in pack {}, ignoring", new Object[]{Identifier.ALLOWED_NAMESPACE_CHARACTERS, namespace, this.zipFileAccess.file});
                }
            }
        }
        return namespaces;
    }

    @VisibleForTesting
    public static String extractNamespace(final String prefix, final String name) {
        if (!name.startsWith(prefix)) {
            return LocalTime.ROOT_LOCALE;
        }
        int prefixLength = prefix.length();
        int firstPart = name.indexOf(47, prefixLength);
        if (firstPart == -1) {
            return name.substring(prefixLength);
        }
        return name.substring(prefixLength, firstPart);
    }

    @Override // net.minecraft.server.packs.PackMetadataResources, java.lang.AutoCloseable
    public void close() {
        this.zipFileAccess.close();
    }

    @Override // net.minecraft.server.packs.PackResources
    public void listResources(final PackType type, final String namespace, final String directory, final PackResources.ResourceOutput output) {
        ZipFile zipFile = this.zipFileAccess.getOrCreateZipFile();
        if (zipFile == null) {
            return;
        }
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        String root = addPrefix(type.getDirectory() + "/" + namespace + "/");
        String prefix = root + directory + "/";
        while (entries.hasMoreElements()) {
            ZipEntry zipEntry = entries.nextElement();
            if (!zipEntry.isDirectory()) {
                String name = zipEntry.getName();
                if (name.startsWith(prefix)) {
                    String path = name.substring(root.length());
                    Identifier id = Identifier.tryBuild(namespace, path);
                    if (id != null) {
                        output.accept(id, IoSupplier.create(zipFile, zipEntry));
                    } else {
                        LOGGER.warn("Invalid path in datapack: {}:{}, ignoring", namespace, path);
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/packs/FilePackResources$SharedZipFileAccess.class */
    public static class SharedZipFileAccess implements AutoCloseable {
        private final File file;
        private ZipFile zipFile;
        private boolean failedToLoad;

        private SharedZipFileAccess(final File file) {
            this.file = file;
        }

        private ZipFile getOrCreateZipFile() {
            if (this.failedToLoad) {
                return null;
            }
            if (this.zipFile == null) {
                try {
                    this.zipFile = new ZipFile(this.file);
                } catch (IOException e) {
                    FilePackResources.LOGGER.error("Failed to open pack {}", this.file, e);
                    this.failedToLoad = true;
                    return null;
                }
            }
            return this.zipFile;
        }

        @Override // java.lang.AutoCloseable
        public void close() {
            if (this.zipFile != null) {
                IOUtils.closeQuietly(this.zipFile);
                this.zipFile = null;
            }
        }

        protected void finalize() throws Throwable {
            close();
            super.finalize();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/server/packs/FilePackResources$FileResourcesSupplier.class */
    public static class FileResourcesSupplier implements Pack.ResourcesSupplier {
        private final File content;

        public FileResourcesSupplier(final Path content) {
            this(content.toFile());
        }

        public FileResourcesSupplier(final File content) {
            this.content = content;
        }

        @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
        public PackMetadataResources openMetadata(final PackLocationInfo location) {
            SharedZipFileAccess fileAccess = new SharedZipFileAccess(this.content);
            return new FilePackResources(location, fileAccess, LocalTime.ROOT_LOCALE);
        }

        @Override // net.minecraft.server.packs.repository.Pack.ResourcesSupplier
        public Stream<PackResources> openResources(final PackLocationInfo location, final Pack.Metadata metadata) {
            SharedZipFileAccess fileAccess = new SharedZipFileAccess(this.content);
            PackResources primary = new FilePackResources(location, fileAccess, LocalTime.ROOT_LOCALE);
            List<String> overlays = metadata.overlays();
            if (overlays.isEmpty()) {
                return Stream.of(primary);
            }
            List<PackResources> overlayResources = new ArrayList<>(overlays.size());
            for (String overlay : overlays) {
                overlayResources.add(new FilePackResources(location, fileAccess, overlay));
            }
            return Stream.of(new OverlayedPackResources(primary, overlayResources));
        }
    }
}
