package net.minecraft.util.filefix.virtualfilesystem;

import java.io.IOException;
import java.net.URI;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Objects;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSIllegalArgumentException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSNoSuchFileException;

/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSPath.class */
public class CopyOnWriteFSPath implements Path {
    private final Path path;
    private final CopyOnWriteFileSystem fs;
    private final boolean isAbsolute;

    private CopyOnWriteFSPath(final Path path, final CopyOnWriteFileSystem fs, final boolean isAbsolute) {
        this.path = path;
        this.fs = fs;
        this.isAbsolute = isAbsolute;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static CopyOnWriteFSPath of(final CopyOnWriteFileSystem fs, String first, final String... more) {
        boolean isAbsolute = false;
        while (first.startsWith("/")) {
            isAbsolute = true;
            first = first.substring(1);
        }
        return new CopyOnWriteFSPath(fs.backingFileSystem().getPath(first, more), fs, isAbsolute);
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFileSystem getFileSystem() {
        return this.fs;
    }

    @Override // java.nio.file.Path
    public boolean isAbsolute() {
        return this.isAbsolute;
    }

    @Override // java.nio.file.Path
    public Path getRoot() {
        if (isAbsolute()) {
            return this.fs.rootPath();
        }
        return null;
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath getFileName() {
        if (isRoot()) {
            return null;
        }
        return new CopyOnWriteFSPath(this.path.getFileName(), this.fs, false);
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath getParent() {
        if (isRoot()) {
            return null;
        }
        Path parent = this.path.getParent();
        if (parent == null) {
            if (isAbsolute()) {
                return this.fs.rootPath();
            }
            return null;
        }
        return new CopyOnWriteFSPath(parent, this.fs, isAbsolute());
    }

    @Override // java.nio.file.Path
    public int getNameCount() {
        if (this.path.toString().isEmpty() && this.isAbsolute) {
            return 0;
        }
        return this.path.getNameCount();
    }

    @Override // java.nio.file.Path
    public Path getName(final int index) {
        if (isRoot()) {
            throw new IllegalArgumentException();
        }
        return new CopyOnWriteFSPath(this.path.getName(index), this.fs, false);
    }

    @Override // java.nio.file.Path
    public Path subpath(final int beginIndex, final int endIndex) {
        return new CopyOnWriteFSPath(this.path.subpath(beginIndex, endIndex), this.fs, false);
    }

    @Override // java.nio.file.Path
    public boolean startsWith(final Path other) {
        CopyOnWriteFSPath otherCow = asCow(other);
        if (isAbsolute() != otherCow.isAbsolute()) {
            return false;
        }
        return this.path.startsWith(otherCow.path);
    }

    @Override // java.nio.file.Path
    public boolean endsWith(final Path other) {
        CopyOnWriteFSPath otherCow = asCow(other);
        if (otherCow.isAbsolute()) {
            if (isAbsolute()) {
                return equals(otherCow);
            }
            return false;
        }
        return this.path.endsWith(otherCow.path);
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath normalize() {
        Path normalize = this.path.normalize();
        if (isAbsolute() && (normalize.startsWith(".") || normalize.startsWith(".."))) {
            return this.fs.rootPath();
        }
        return new CopyOnWriteFSPath(normalize, this.fs, isAbsolute());
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath resolve(final Path other) {
        CopyOnWriteFSPath otherCow = asCow(other);
        if (other.isAbsolute()) {
            return otherCow;
        }
        Path result = this.path.resolve(otherCow.path);
        return new CopyOnWriteFSPath(result, this.fs, isAbsolute());
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath resolve(final String other) {
        return resolve((Path) getFileSystem().getPath(other, new String[0]));
    }

    /* renamed from: resolve */
    public CopyOnWriteFSPath m2858resolve(final String first, final String... more) {
        CopyOnWriteFSPath result = resolve(first);
        for (String s : more) {
            result = result.resolve(s);
        }
        return result;
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath relativize(final Path other) {
        CopyOnWriteFSPath otherCow = asCow(other);
        if (isAbsolute() != otherCow.isAbsolute()) {
            throw new IllegalArgumentException("'other' is different type of Path");
        }
        Path result = this.path.relativize(otherCow.path);
        return new CopyOnWriteFSPath(result, this.fs, false);
    }

    @Override // java.nio.file.Path
    public URI toUri() {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath toAbsolutePath() {
        if (isAbsolute()) {
            return this;
        }
        return new CopyOnWriteFSPath(this.path, this.fs, true);
    }

    @Override // java.nio.file.Path
    public CopyOnWriteFSPath toRealPath(final LinkOption... options) throws CowFSNoSuchFileException {
        return this.fs.provider().getRealPath(this);
    }

    @Override // java.nio.file.Path, java.nio.file.Watchable
    public WatchKey register(final WatchService watcher, final WatchEvent.Kind<?>[] events, final WatchEvent.Modifier... modifiers) throws IOException {
        throw new UnsupportedOperationException();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.lang.Comparable
    public int compareTo(final Path other) {
        CopyOnWriteFSPath otherCow = asCow(other);
        return toString().compareTo(otherCow.toString());
    }

    @Override // java.nio.file.Path
    public String toString() {
        return isAbsolute() ? "/" + String.valueOf(this.path) : this.path.toString();
    }

    @Override // java.nio.file.Path
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CopyOnWriteFSPath paths = (CopyOnWriteFSPath) o;
        return this.isAbsolute == paths.isAbsolute && Objects.equals(this.path, paths.path) && Objects.equals(this.fs, paths.fs);
    }

    @Override // java.nio.file.Path
    public int hashCode() {
        return Objects.hash(this.path, this.fs, Boolean.valueOf(this.isAbsolute));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isRoot() {
        return getNameCount() == 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static CopyOnWriteFSPath asCow(final Path other) {
        if (other instanceof CopyOnWriteFSPath) {
            CopyOnWriteFSPath copyOnWriteFSPath = (CopyOnWriteFSPath) other;
            return copyOnWriteFSPath;
        }
        throw new CowFSIllegalArgumentException("Other path is of mismatching file system");
    }
}
