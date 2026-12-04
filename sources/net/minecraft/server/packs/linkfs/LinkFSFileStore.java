package net.minecraft.server.packs.linkfs;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.attribute.FileStoreAttributeView;

/* loaded from: client (1).jar:net/minecraft/server/packs/linkfs/LinkFSFileStore.class */
class LinkFSFileStore extends FileStore {
    private final String name;

    public LinkFSFileStore(final String name) {
        this.name = name;
    }

    @Override // java.nio.file.FileStore
    public String name() {
        return this.name;
    }

    @Override // java.nio.file.FileStore
    public String type() {
        return "index";
    }

    @Override // java.nio.file.FileStore
    public boolean isReadOnly() {
        return true;
    }

    @Override // java.nio.file.FileStore
    public long getTotalSpace() {
        return 0L;
    }

    @Override // java.nio.file.FileStore
    public long getUsableSpace() {
        return 0L;
    }

    @Override // java.nio.file.FileStore
    public long getUnallocatedSpace() {
        return 0L;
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
        return null;
    }

    @Override // java.nio.file.FileStore
    public Object getAttribute(final String attribute) throws IOException {
        throw new UnsupportedOperationException();
    }
}
