package net.minecraft.util.filefix.virtualfilesystem;

import java.io.IOException;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.util.DummyFileAttributes;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSDirectoryNotEmptyException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSFileAlreadyExistsException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSFileSystemException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSNoSuchFileException;

/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider.class */
public class CopyOnWriteFSProvider extends FileSystemProvider {
    public static final String SCHEME = "x-mc-copy-on-write";
    private static final BasicFileAttributeView DUMMY_DIRECTORY_VIEW = new BasicFileAttributeView() { // from class: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.1
        @Override // java.nio.file.attribute.BasicFileAttributeView, java.nio.file.attribute.AttributeView
        public String name() {
            return "basic";
        }

        @Override // java.nio.file.attribute.BasicFileAttributeView
        public BasicFileAttributes readAttributes() {
            return DummyFileAttributes.DIRECTORY;
        }

        @Override // java.nio.file.attribute.BasicFileAttributeView
        public void setTimes(final FileTime lastModifiedTime, final FileTime lastAccessTime, final FileTime createTime) throws IOException {
        }
    };
    private final CopyOnWriteFileSystem fs;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider$ChannelFactory.class */
    private interface ChannelFactory<C> {
        C newChannel(Path path, Set<? extends OpenOption> options, FileAttribute<?>... attrs) throws IOException;
    }

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.newChannel(java.nio.file.Path, java.util.Set<? extends java.nio.file.OpenOption>, java.nio.file.attribute.FileAttribute<?>[], net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider$ChannelFactory<C>):C, file: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    private synchronized <C> C newChannel(java.nio.file.Path r1, java.util.Set<? extends java.nio.file.OpenOption> r2, java.nio.file.attribute.FileAttribute<?>[] r3, net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.ChannelFactory<C> r4) throws java.io.IOException {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.newChannel(java.nio.file.Path, java.util.Set<? extends java.nio.file.OpenOption>, java.nio.file.attribute.FileAttribute<?>[], net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider$ChannelFactory<C>):C, file: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.newChannel(java.nio.file.Path, java.util.Set, java.nio.file.attribute.FileAttribute[], net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider$ChannelFactory):java.lang.Object");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0022: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0022: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.checkAccess(java.nio.file.Path, java.nio.file.AccessMode[]):void
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized void checkAccess(java.nio.file.Path r6, java.nio.file.AccessMode... r7) throws java.io.IOException {
        /*
            r5 = this;
            r0 = r6
            net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSPath r0 = net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSPath.asCow(r0)
            r8 = r0
            r0 = r5
            net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem r0 = r0.fs
            net.minecraft.util.filefix.virtualfilesystem.DirectoryNode r0 = r0.fileTree()
            r1 = r8
            net.minecraft.util.filefix.virtualfilesystem.Node r0 = r0.byPath(r1)
            r9 = r0
            r0 = r9
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r11 = r0
            r0 = 0
            r12 = r0
            r0 = r11
            r1 = r12
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r5
            r3 = -1
            r4 = r6
            r5 = 0
            r6 = r8
            java.lang.MatchException r7 = new java.lang.MatchException
            r8 = r7
            r9 = 0
            r10 = 0
            r8.<init>(r9, r10)
            throw r7
            r0 = r5
            net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem r0 = r0.fs
            java.nio.file.Path r0 = r0.tmpDirectory()
            goto L5c
            r1 = r11
            net.minecraft.util.filefix.virtualfilesystem.FileNode r1 = (net.minecraft.util.filefix.virtualfilesystem.FileNode) r1
            r13 = r1
            r1 = r13
            java.nio.file.Path r1 = r1.storagePath()
            r10 = r0
            r0 = r10
            java.nio.file.FileSystem r0 = r0.getFileSystem()
            java.nio.file.spi.FileSystemProvider r0 = r0.provider()
            r1 = r10
            r2 = r7
            r0.checkAccess(r1, r2)
            return
            r0 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.checkAccess(java.nio.file.Path, java.nio.file.AccessMode[]):void");
    }

    /*  JADX ERROR: Method load error
        jadx.core.utils.exceptions.DecodeException: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.getFileAttributeView(java.nio.file.Path, java.lang.Class<V extends java.nio.file.attribute.FileAttributeView>, java.nio.file.LinkOption[]):V extends java.nio.file.attribute.FileAttributeView, file: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider.class
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:158)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        Caused by: java.lang.ArrayIndexOutOfBoundsException
        */
    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized <V extends java.nio.file.attribute.FileAttributeView> V getFileAttributeView(java.nio.file.Path r1, java.lang.Class<V> r2, java.nio.file.LinkOption... r3) {
        /*
        // Can't load method instructions: Load method exception: ArrayIndexOutOfBoundsException: null in method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.getFileAttributeView(java.nio.file.Path, java.lang.Class<V extends java.nio.file.attribute.FileAttributeView>, java.nio.file.LinkOption[]):V extends java.nio.file.attribute.FileAttributeView, file: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider.class
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.getFileAttributeView(java.nio.file.Path, java.lang.Class, java.nio.file.LinkOption[]):java.nio.file.attribute.FileAttributeView");
    }

    /*  JADX ERROR: Dependency scan failed at insn: 0x0024: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x0024: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.readAttributes(java.nio.file.Path, java.lang.Class<A extends java.nio.file.attribute.BasicFileAttributes>, java.nio.file.LinkOption[]):A extends java.nio.file.attribute.BasicFileAttributes
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized <A extends java.nio.file.attribute.BasicFileAttributes> A readAttributes(java.nio.file.Path r6, java.lang.Class<A> r7, java.nio.file.LinkOption... r8) throws java.io.IOException {
        /*
            r5 = this;
            r0 = r6
            net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSPath r0 = net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSPath.asCow(r0)
            r9 = r0
            r0 = r5
            net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem r0 = r0.fs
            net.minecraft.util.filefix.virtualfilesystem.DirectoryNode r0 = r0.fileTree()
            r1 = r9
            net.minecraft.util.filefix.virtualfilesystem.Node r0 = r0.byPath(r1)
            r10 = r0
            r0 = r10
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r11 = r0
            r0 = 0
            r12 = r0
            r0 = r11
            r1 = r12
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r6
            r3 = -1
            r4 = r8
            r5 = 0
            r6 = r6
            java.lang.MatchException r7 = new java.lang.MatchException
            r8 = r7
            r9 = 0
            r10 = 0
            r8.<init>(r9, r10)
            throw r7
            java.nio.file.attribute.BasicFileAttributes r0 = net.minecraft.util.DummyFileAttributes.DIRECTORY
            goto L61
            r1 = r11
            net.minecraft.util.filefix.virtualfilesystem.FileNode r1 = (net.minecraft.util.filefix.virtualfilesystem.FileNode) r1
            r13 = r1
            r1 = r13
            java.nio.file.Path r1 = r1.storagePath()
            r2 = r7
            r3 = r8
            java.nio.file.attribute.BasicFileAttributes r1 = java.nio.file.Files.readAttributes(r1, r2, r3)
            return r0
            r0 = 1
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.readAttributes(java.nio.file.Path, java.lang.Class, java.nio.file.LinkOption[]):java.nio.file.attribute.BasicFileAttributes");
    }

    public CopyOnWriteFSProvider(final CopyOnWriteFileSystem fileSystem) {
        this.fs = fileSystem;
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public String getScheme() {
        return SCHEME;
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public FileSystem newFileSystem(final URI uri, final Map<String, ?> env) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public FileSystem getFileSystem(final URI uri) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public Path getPath(final URI uri) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public SeekableByteChannel newByteChannel(final Path path, final Set<? extends OpenOption> options, final FileAttribute<?>... attrs) throws IOException {
        return (SeekableByteChannel) newChannel(path, options, attrs, Files::newByteChannel);
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public FileChannel newFileChannel(final Path path, final Set<? extends OpenOption> options, final FileAttribute<?>... attrs) throws IOException {
        return (FileChannel) newChannel(path, options, attrs, FileChannel::open);
    }

    private static boolean wantsWrite(final Set<? extends OpenOption> options) {
        return options.contains(StandardOpenOption.WRITE) || (!options.contains(StandardOpenOption.READ) && options.contains(StandardOpenOption.APPEND));
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized DirectoryStream<Path> newDirectoryStream(final Path dir, final DirectoryStream.Filter<? super Path> filter) throws IOException {
        CopyOnWriteFSPath cowPath = CopyOnWriteFSPath.asCow(dir);
        DirectoryNode directoryNode = this.fs.fileTree().directoryByPath(cowPath);
        final List<Path> result = new ArrayList<>();
        for (Node childNode : directoryNode.children()) {
            Path path = childNode.path();
            if (filter.accept(path)) {
                result.add(path);
            }
        }
        return new DirectoryStream<Path>(this) { // from class: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider.2
            {
                Objects.requireNonNull(this);
            }

            @Override // java.io.Closeable, java.lang.AutoCloseable
            public void close() {
            }

            @Override // java.nio.file.DirectoryStream, java.lang.Iterable
            public Iterator<Path> iterator() {
                return result.iterator();
            }
        };
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized void createDirectory(final Path dir, final FileAttribute<?>... attrs) throws IOException {
        CopyOnWriteFSPath cowPath = CopyOnWriteFSPath.asCow(dir);
        CopyOnWriteFSPath parent = cowPath.getParent();
        if (parent == null) {
            throw new CowFSFileAlreadyExistsException(cowPath.toString());
        }
        DirectoryNode parentFolder = this.fs.fileTree().directoryByPath(parent);
        String folderName = ((CopyOnWriteFSPath) Objects.requireNonNull(cowPath.getFileName())).toString();
        if (parentFolder.getChild(folderName) != null) {
            throw new CowFSFileAlreadyExistsException(cowPath.toString());
        }
        parentFolder.addChild(new DirectoryNode(cowPath));
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized void delete(final Path path) throws IOException {
        CopyOnWriteFSPath cowPath = CopyOnWriteFSPath.asCow(path);
        Node node = this.fs.fileTree().byPath(cowPath);
        if (node.parent == null) {
            throw new CowFSFileSystemException("Can't remove root");
        }
        String name = (String) Objects.requireNonNull(node.name());
        if (node instanceof DirectoryNode) {
            DirectoryNode directoryNode = (DirectoryNode) node;
            if (!directoryNode.children().isEmpty()) {
                throw new CowFSDirectoryNotEmptyException(cowPath.toString());
            }
        } else if (node instanceof FileNode) {
            FileNode fileNode = (FileNode) node;
            fileNode.deleteCopy();
        }
        node.parent.removeChild(name);
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public void copy(final Path source, final Path target, final CopyOption... options) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public synchronized void move(final Path source, final Path target, final CopyOption... options) throws IOException {
        CopyOnWriteFSPath sourceCow = CopyOnWriteFSPath.asCow(source);
        CopyOnWriteFSPath targetCow = CopyOnWriteFSPath.asCow(target);
        if (sourceCow.isRoot()) {
            throw new CowFSFileSystemException(String.valueOf(sourceCow) + ": can't move root directory");
        }
        boolean replaceExisting = false;
        for (CopyOption option : options) {
            if (option.equals(StandardCopyOption.ATOMIC_MOVE)) {
                throw new AtomicMoveNotSupportedException(sourceCow.toString(), targetCow.toString(), "CowFs does not support atomic move");
            }
            if (option.equals(StandardCopyOption.REPLACE_EXISTING)) {
                replaceExisting = true;
            }
        }
        Node sourceNode = this.fs.fileTree().byPathOrNull(sourceCow);
        if (sourceNode == null) {
            throw new CowFSNoSuchFileException(sourceCow.toString());
        }
        CopyOnWriteFSPath parent = targetCow.toAbsolutePath().getParent();
        if (parent == null) {
            throw new CowFSFileAlreadyExistsException(targetCow.toString());
        }
        Node targetParentNode = this.fs.fileTree().byPathOrNull(parent);
        if (targetParentNode instanceof DirectoryNode) {
            DirectoryNode folderTarget = (DirectoryNode) targetParentNode;
            String newName = ((CopyOnWriteFSPath) Objects.requireNonNull(targetCow.getFileName())).toString();
            Node oldChild = folderTarget.getChild(newName);
            if (oldChild != null) {
                if (oldChild.equals(sourceNode)) {
                    return;
                }
                if (replaceExisting) {
                    folderTarget.removeChild(newName);
                } else {
                    throw new CowFSFileAlreadyExistsException(targetCow.toString());
                }
            }
            ((DirectoryNode) Objects.requireNonNull(sourceNode.parent)).removeChild((String) Objects.requireNonNull(sourceNode.name()));
            sourceNode.setPath(targetCow);
            folderTarget.addChild(sourceNode);
            return;
        }
        throw new CowFSNoSuchFileException(targetCow.toString());
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public boolean isSameFile(final Path path, final Path path2) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public boolean isHidden(final Path path) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public FileStore getFileStore(final Path path) {
        throw new UnsupportedOperationException();
    }

    /* renamed from: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFSProvider$3  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFSProvider$3.class */
    class AnonymousClass3 implements BasicFileAttributeView {
        final /* synthetic */ CopyOnWriteFSPath val$cowPath;

        AnonymousClass3(final CopyOnWriteFSProvider this$0, final CopyOnWriteFSPath val$cowPath) {
            this.val$cowPath = val$cowPath;
            Objects.requireNonNull(this$0);
        }

        @Override // java.nio.file.attribute.BasicFileAttributeView, java.nio.file.attribute.AttributeView
        public String name() {
            return "basic";
        }

        @Override // java.nio.file.attribute.BasicFileAttributeView
        public BasicFileAttributes readAttributes() throws IOException {
            throw new CowFSNoSuchFileException(this.val$cowPath.toString());
        }

        @Override // java.nio.file.attribute.BasicFileAttributeView
        public void setTimes(final FileTime lastModifiedTime, final FileTime lastAccessTime, final FileTime createTime) throws IOException {
            throw new CowFSNoSuchFileException(this.val$cowPath.toString());
        }
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public Map<String, Object> readAttributes(final Path path, final String attributes, final LinkOption... options) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.spi.FileSystemProvider
    public void setAttribute(final Path path, final String attribute, final Object value, final LinkOption... options) {
        throw new UnsupportedOperationException();
    }

    public synchronized CopyOnWriteFSPath getRealPath(final CopyOnWriteFSPath path) throws CowFSNoSuchFileException {
        return this.fs.fileTree().byPath(path.toAbsolutePath()).path;
    }
}
