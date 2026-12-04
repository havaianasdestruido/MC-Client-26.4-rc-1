package net.minecraft.util.filefix.virtualfilesystem;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.attribute.FileStoreAttributeView;

/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFileStore.class */
public class CopyOnWriteFileStore extends FileStore {
    private final String name;
    private final CopyOnWriteFileSystem fs;

    public CopyOnWriteFileStore(final String name, final CopyOnWriteFileSystem fs) {
        this.name = name;
        this.fs = fs;
    }

    @Override // java.nio.file.FileStore
    public String name() {
        return this.name;
    }

    @Override // java.nio.file.FileStore
    public String type() {
        return "copy-on-write";
    }

    @Override // java.nio.file.FileStore
    public boolean isReadOnly() {
        return false;
    }

    @Override // java.nio.file.FileStore
    public long getTotalSpace() throws IOException {
        return Files.getFileStore(this.fs.tmpDirectory()).getTotalSpace();
    }

    @Override // java.nio.file.FileStore
    public long getUsableSpace() throws IOException {
        return Files.getFileStore(this.fs.tmpDirectory()).getUsableSpace();
    }

    @Override // java.nio.file.FileStore
    public long getUnallocatedSpace() throws IOException {
        return Files.getFileStore(this.fs.tmpDirectory()).getUnallocatedSpace();
    }

    @Override // java.nio.file.FileStore
    public boolean supportsFileAttributeView(final Class<? extends FileAttributeView> type) {
        return type == BasicFileAttributeView.class;
    }

    @Override // java.nio.file.FileStore
    public boolean supportsFileAttributeView(final String name) {
        return "basic".equals(name);
    }

    @Override // java.nio.file.FileStore
    public <V extends FileStoreAttributeView> V getFileStoreAttributeView(final Class<V> type) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.FileStore
    public Object getAttribute(final String attribute) throws IOException {
        throw new UnsupportedOperationException();
    }
}
