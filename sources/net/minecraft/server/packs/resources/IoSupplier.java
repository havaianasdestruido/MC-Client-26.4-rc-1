package net.minecraft.server.packs.resources;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/server/packs/resources/IoSupplier.class */
public interface IoSupplier<T> {
    T get() throws IOException;

    static IoSupplier<InputStream> create(final Path path) {
        return () -> {
            return Files.newInputStream(path, new OpenOption[0]);
        };
    }

    static IoSupplier<InputStream> create(final ZipFile zipFile, final ZipEntry entry) {
        return () -> {
            return zipFile.getInputStream(entry);
        };
    }
}
