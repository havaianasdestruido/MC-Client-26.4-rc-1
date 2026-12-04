package net.minecraft.server.packs.linkfs;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.ProviderMismatchException;
import java.nio.file.ReadOnlyFileSystemException;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.server.packs.linkfs.PathContents;
import net.minecraft.util.DummyFileAttributes;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: client (1).jar:net/minecraft/server/packs/linkfs/LinkFSPath.class */
public class LinkFSPath implements Path {
    private static final Comparator<LinkFSPath> PATH_COMPARATOR = Comparator.comparing((v0) -> {
        return v0.pathToString();
    });
    private final String name;
    private final LinkFileSystem fileSystem;
    private final LinkFSPath parent;
    private List<String> pathToRoot;
    private String pathString;
    private final PathContents pathContents;

    public LinkFSPath(final LinkFileSystem fileSystem, final String name, final LinkFSPath parent, final PathContents pathContents) {
        this.fileSystem = fileSystem;
        this.name = name;
        this.parent = parent;
        this.pathContents = pathContents;
    }

    private LinkFSPath createRelativePath(final LinkFSPath parent, final String name) {
        return new LinkFSPath(this.fileSystem, name, parent, PathContents.RELATIVE);
    }

    @Override // java.nio.file.Path
    public LinkFileSystem getFileSystem() {
        return this.fileSystem;
    }

    @Override // java.nio.file.Path
    public boolean isAbsolute() {
        return this.pathContents != PathContents.RELATIVE;
    }

    @Override // java.nio.file.Path
    public File toFile() {
        PathContents pathContents = this.pathContents;
        if (pathContents instanceof PathContents.FileContents) {
            PathContents.FileContents file = (PathContents.FileContents) pathContents;
            return file.contents().toFile();
        }
        throw new UnsupportedOperationException("Path " + pathToString() + " does not represent file");
    }

    @Override // java.nio.file.Path
    public LinkFSPath getRoot() {
        if (isAbsolute()) {
            return this.fileSystem.rootPath();
        }
        return null;
    }

    @Override // java.nio.file.Path
    public LinkFSPath getFileName() {
        return createRelativePath(null, this.name);
    }

    @Override // java.nio.file.Path
    public LinkFSPath getParent() {
        return this.parent;
    }

    @Override // java.nio.file.Path
    public int getNameCount() {
        return pathToRoot().size();
    }

    private List<String> pathToRoot() {
        if (this.name.isEmpty()) {
            return List.of();
        }
        if (this.pathToRoot == null) {
            ImmutableList.Builder<String> result = ImmutableList.builder();
            if (this.parent != null) {
                result.addAll(this.parent.pathToRoot());
            }
            result.add(this.name);
            this.pathToRoot = result.build();
        }
        return this.pathToRoot;
    }

    @Override // java.nio.file.Path
    public LinkFSPath getName(final int index) {
        List<String> names = pathToRoot();
        if (index < 0 || index >= names.size()) {
            throw new IllegalArgumentException("Invalid index: " + index);
        }
        return createRelativePath(null, names.get(index));
    }

    @Override // java.nio.file.Path
    public LinkFSPath subpath(final int beginIndex, final int endIndex) {
        List<String> names = pathToRoot();
        if (beginIndex < 0 || endIndex > names.size() || beginIndex >= endIndex) {
            throw new IllegalArgumentException();
        }
        LinkFSPath current = null;
        for (int i = beginIndex; i < endIndex; i++) {
            current = createRelativePath(current, names.get(i));
        }
        return current;
    }

    @Override // java.nio.file.Path
    public boolean startsWith(final Path other) {
        if (other.isAbsolute() == isAbsolute() && (other instanceof LinkFSPath)) {
            LinkFSPath otherLink = (LinkFSPath) other;
            if (otherLink.fileSystem != this.fileSystem) {
                return false;
            }
            List<String> thisNames = pathToRoot();
            List<String> otherNames = otherLink.pathToRoot();
            int otherSize = otherNames.size();
            if (otherSize > thisNames.size()) {
                return false;
            }
            for (int i = 0; i < otherSize; i++) {
                if (!otherNames.get(i).equals(thisNames.get(i))) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override // java.nio.file.Path
    public boolean endsWith(final Path other) {
        if ((!other.isAbsolute() || isAbsolute()) && (other instanceof LinkFSPath)) {
            LinkFSPath otherLink = (LinkFSPath) other;
            if (otherLink.fileSystem != this.fileSystem) {
                return false;
            }
            List<String> thisNames = pathToRoot();
            List<String> otherNames = otherLink.pathToRoot();
            int otherSize = otherNames.size();
            int delta = thisNames.size() - otherSize;
            if (delta < 0) {
                return false;
            }
            for (int i = otherSize - 1; i >= 0; i--) {
                if (!otherNames.get(i).equals(thisNames.get(delta + i))) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override // java.nio.file.Path
    public LinkFSPath normalize() {
        return this;
    }

    @Override // java.nio.file.Path
    public LinkFSPath resolve(final Path other) {
        LinkFSPath otherLink = toLinkPath(other);
        if (other.isAbsolute()) {
            return otherLink;
        }
        return resolve(otherLink.pathToRoot());
    }

    private LinkFSPath resolve(final List<String> names) {
        LinkFSPath current = this;
        for (String name : names) {
            current = current.resolveName(name);
        }
        return current;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public LinkFSPath resolveName(final String name) {
        if (isRelativeOrMissing(this.pathContents)) {
            return new LinkFSPath(this.fileSystem, name, this, this.pathContents);
        }
        PathContents pathContents = this.pathContents;
        if (pathContents instanceof PathContents.DirectoryContents) {
            PathContents.DirectoryContents directory = (PathContents.DirectoryContents) pathContents;
            LinkFSPath child = directory.children().get(name);
            return child != null ? child : new LinkFSPath(this.fileSystem, name, this, PathContents.MISSING);
        } else if (this.pathContents instanceof PathContents.FileContents) {
            return new LinkFSPath(this.fileSystem, name, this, PathContents.MISSING);
        } else {
            throw new AssertionError("All content types should be already handled");
        }
    }

    private static boolean isRelativeOrMissing(final PathContents contents) {
        return contents == PathContents.MISSING || contents == PathContents.RELATIVE;
    }

    @Override // java.nio.file.Path
    public LinkFSPath relativize(final Path other) {
        LinkFSPath otherLink = toLinkPath(other);
        if (isAbsolute() != otherLink.isAbsolute()) {
            throw new IllegalArgumentException("absolute mismatch");
        }
        List<String> thisNames = pathToRoot();
        List<String> otherNames = otherLink.pathToRoot();
        if (thisNames.size() >= otherNames.size()) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < thisNames.size(); i++) {
            if (!thisNames.get(i).equals(otherNames.get(i))) {
                throw new IllegalArgumentException();
            }
        }
        return otherLink.subpath(thisNames.size(), otherNames.size());
    }

    @Override // java.nio.file.Path
    public URI toUri() {
        try {
            return new URI(LinkFSProvider.SCHEME, this.fileSystem.store().name(), pathToString(), null);
        } catch (URISyntaxException e) {
            throw new AssertionError("Failed to create URI", e);
        }
    }

    @Override // java.nio.file.Path
    public LinkFSPath toAbsolutePath() {
        if (isAbsolute()) {
            return this;
        }
        return this.fileSystem.rootPath().resolve((Path) this);
    }

    @Override // java.nio.file.Path
    public LinkFSPath toRealPath(final LinkOption... options) {
        return toAbsolutePath();
    }

    @Override // java.nio.file.Path, java.nio.file.Watchable
    public WatchKey register(final WatchService watcher, final WatchEvent.Kind<?>[] events, final WatchEvent.Modifier... modifiers) {
        throw new UnsupportedOperationException();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.lang.Comparable
    public int compareTo(final Path other) {
        LinkFSPath otherPath = toLinkPath(other);
        return PATH_COMPARATOR.compare(this, otherPath);
    }

    @Override // java.nio.file.Path
    public boolean equals(final Object other) {
        boolean hasRealContents;
        if (other == this) {
            return true;
        }
        if (other instanceof LinkFSPath) {
            LinkFSPath that = (LinkFSPath) other;
            if (this.fileSystem == that.fileSystem && (hasRealContents = hasRealContents()) == that.hasRealContents()) {
                return hasRealContents ? this.pathContents == that.pathContents : Objects.equals(this.parent, that.parent) && Objects.equals(this.name, that.name);
            }
            return false;
        }
        return false;
    }

    private boolean hasRealContents() {
        return !isRelativeOrMissing(this.pathContents);
    }

    @Override // java.nio.file.Path
    public int hashCode() {
        return hasRealContents() ? this.pathContents.hashCode() : this.name.hashCode();
    }

    @Override // java.nio.file.Path
    public String toString() {
        return pathToString();
    }

    private String pathToString() {
        if (this.pathString == null) {
            StringBuilder builder = new StringBuilder();
            if (isAbsolute()) {
                builder.append("/");
            }
            Joiner.on("/").appendTo(builder, pathToRoot());
            this.pathString = builder.toString();
        }
        return this.pathString;
    }

    private LinkFSPath toLinkPath(final Path path) {
        if (path == null) {
            throw new NullPointerException();
        }
        if (path instanceof LinkFSPath) {
            LinkFSPath p = (LinkFSPath) path;
            if (p.fileSystem == this.fileSystem) {
                return p;
            }
        }
        throw new ProviderMismatchException();
    }

    public boolean exists() {
        return hasRealContents();
    }

    public Path getTargetPath() {
        PathContents pathContents = this.pathContents;
        if (pathContents instanceof PathContents.FileContents) {
            PathContents.FileContents file = (PathContents.FileContents) pathContents;
            return file.contents();
        }
        return null;
    }

    public PathContents.DirectoryContents getDirectoryContents() {
        PathContents pathContents = this.pathContents;
        if (pathContents instanceof PathContents.DirectoryContents) {
            PathContents.DirectoryContents dir = (PathContents.DirectoryContents) pathContents;
            return dir;
        }
        return null;
    }

    public BasicFileAttributeView getBasicAttributeView() {
        return new BasicFileAttributeView(this) { // from class: net.minecraft.server.packs.linkfs.LinkFSPath.1
            final /* synthetic */ LinkFSPath this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.nio.file.attribute.BasicFileAttributeView, java.nio.file.attribute.AttributeView
            public String name() {
                return "basic";
            }

            @Override // java.nio.file.attribute.BasicFileAttributeView
            public BasicFileAttributes readAttributes() throws IOException {
                return this.this$0.getBasicAttributes();
            }

            @Override // java.nio.file.attribute.BasicFileAttributeView
            public void setTimes(final FileTime lastModifiedTime, final FileTime lastAccessTime, final FileTime createTime) {
                throw new ReadOnlyFileSystemException();
            }
        };
    }

    public BasicFileAttributes getBasicAttributes() throws IOException {
        if (this.pathContents instanceof PathContents.DirectoryContents) {
            return DummyFileAttributes.DIRECTORY;
        }
        if (this.pathContents instanceof PathContents.FileContents) {
            return DummyFileAttributes.FILE;
        }
        throw new NoSuchFileException(pathToString());
    }
}
