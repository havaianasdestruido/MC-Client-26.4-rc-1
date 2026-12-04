package net.minecraft.util.filefix.access;

import java.lang.AutoCloseable;
import java.nio.file.Path;

/* loaded from: client (1).jar:net/minecraft/util/filefix/access/FileResourceType.class */
public class FileResourceType<T extends AutoCloseable> {
    private final AccessFactory<T> factory;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/filefix/access/FileResourceType$AccessFactory.class */
    public interface AccessFactory<T> {
        T create(Path path, int dataVersion);
    }

    public FileResourceType(final AccessFactory<T> factory) {
        this.factory = factory;
    }

    public T create(final Path path, final int dataVersion) {
        return this.factory.create(path, dataVersion);
    }
}
