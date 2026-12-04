package net.minecraft.util.filefix.virtualfilesystem;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.Util;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSCreationException;
import net.minecraft.util.filefix.virtualfilesystem.exception.CowFSSymlinkException;
import org.apache.commons.io.file.PathUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFileSystem.class */
public class CopyOnWriteFileSystem extends FileSystem {
    private static final Set<String> FILE_ATTRIBUTE_VIEWS = Set.of("basic");
    private static final Logger LOGGER = LogUtils.getLogger();
    private final CopyOnWriteFileStore store;
    private final Path baseDirectory;
    private final PathMatcher skippedPaths;
    private final Path tmpDirectory;
    private DirectoryNode fileTree;
    private final AtomicInteger tmpFileIndex = new AtomicInteger();
    private final CopyOnWriteFSProvider provider = new CopyOnWriteFSProvider(this);
    private final CopyOnWriteFSPath rootPath = getPath("/", new String[0]);

    /*  JADX ERROR: Dependency scan failed at insn: 0x0044: INVOKE_CUSTOM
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
    /*  JADX ERROR: Failed to decode insn: 0x0044: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.collectMoveOperations(java.nio.file.Path, net.minecraft.util.filefix.virtualfilesystem.DirectoryNode, net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem$Moves):void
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
    private void collectMoveOperations(java.nio.file.Path r6, net.minecraft.util.filefix.virtualfilesystem.DirectoryNode r7, net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves r8) {
        /*
            r5 = this;
            r0 = r7
            java.util.Collection r0 = r0.children()
            java.util.Iterator r0 = r0.iterator()
            r9 = r0
            r0 = r9
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto Lca
            r0 = r9
            java.lang.Object r0 = r0.next()
            net.minecraft.util.filefix.virtualfilesystem.Node r0 = (net.minecraft.util.filefix.virtualfilesystem.Node) r0
            r10 = r0
            r0 = r6
            r1 = r10
            java.lang.String r1 = r1.name()
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            java.lang.String r1 = (java.lang.String) r1
            java.nio.file.Path r0 = r0.resolve(r1)
            r11 = r0
            r0 = r10
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r12 = r0
            r0 = 0
            r13 = r0
            r0 = r12
            r1 = r13
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r6
            r3 = -1
            r4 = r8
            r5 = 0
            float r4 = r4 + r5
            java.lang.MatchException r5 = new java.lang.MatchException
            r6 = r5
            r7 = 0
            r8 = 0
            r6.<init>(r7, r8)
            throw r5
            r0 = r12
            net.minecraft.util.filefix.virtualfilesystem.FileNode r0 = (net.minecraft.util.filefix.virtualfilesystem.FileNode) r0
            r14 = r0
            net.minecraft.util.filefix.virtualfilesystem.FileMove r0 = new net.minecraft.util.filefix.virtualfilesystem.FileMove
            r1 = r0
            r2 = r14
            java.nio.file.Path r2 = r2.storagePath()
            r3 = r11
            r1.<init>(r2, r3)
            r15 = r0
            r0 = r14
            boolean r0 = r0.isCopy
            if (r0 == 0) goto L98
            r0 = r8
            java.util.List<net.minecraft.util.filefix.virtualfilesystem.FileMove> r0 = r0.copiedFiles
            r1 = r15
            boolean r0 = r0.add(r1)
            goto La4
            r0 = r8
            java.util.List<net.minecraft.util.filefix.virtualfilesystem.FileMove> r0 = r0.preexistingFiles
            r1 = r15
            boolean r0 = r0.add(r1)
            goto Lc3
            r0 = r12
            net.minecraft.util.filefix.virtualfilesystem.DirectoryNode r0 = (net.minecraft.util.filefix.virtualfilesystem.DirectoryNode) r0
            r15 = r0
            r0 = r8
            java.util.List<java.nio.file.Path> r0 = r0.directories
            r1 = r11
            boolean r0 = r0.add(r1)
            r0 = r5
            r1 = r11
            r2 = r15
            r3 = r8
            r0.collectMoveOperations(r1, r2, r3)
            goto L7
            return
            r0 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.collectMoveOperations(java.nio.file.Path, net.minecraft.util.filefix.virtualfilesystem.DirectoryNode, net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem$Moves):void");
    }

    private CopyOnWriteFileSystem(final String name, final Path baseDirectory, final Path tmpDirectory, final PathMatcher skippedPaths) throws IOException {
        this.baseDirectory = baseDirectory;
        this.tmpDirectory = tmpDirectory;
        this.skippedPaths = skippedPaths;
        this.store = new CopyOnWriteFileStore(name, this);
        this.fileTree = buildFileTreeFrom(baseDirectory);
    }

    public static CopyOnWriteFileSystem create(final String name, final Path baseDirectory, final Path tmpDirectory, final PathMatcher skippedPaths) throws IOException {
        if (Files.exists(tmpDirectory, new LinkOption[0])) {
            throw new CowFSCreationException("Temporary directory already exists: " + String.valueOf(tmpDirectory));
        }
        CopyOnWriteFileSystem fileSystem = new CopyOnWriteFileSystem(name, baseDirectory, tmpDirectory, skippedPaths);
        Files.createDirectory(tmpDirectory, new FileAttribute[0]);
        return fileSystem;
    }

    private DirectoryNode buildFileTreeFrom(final Path baseDirectory) throws IOException {
        final DirectoryNode fileTree = new DirectoryNode(this.rootPath);
        Files.walkFileTree(baseDirectory, new SimpleFileVisitor<Path>(this) { // from class: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.1
            final /* synthetic */ CopyOnWriteFileSystem this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult visitFile(final Path realPath, final BasicFileAttributes attrs) throws IOException {
                checkAttributes(realPath, attrs);
                if (this.this$0.skippedPaths.matches(realPath)) {
                    return FileVisitResult.CONTINUE;
                }
                CopyOnWriteFSPath cowPath = toCowPath(realPath);
                DirectoryNode parentNode = fileTree.directoryByPath((CopyOnWriteFSPath) Objects.requireNonNull(cowPath.getParent()));
                parentNode.addChild(new FileNode(cowPath, realPath, false));
                return FileVisitResult.CONTINUE;
            }

            @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
            public FileVisitResult preVisitDirectory(final Path realPath, final BasicFileAttributes attrs) throws IOException {
                checkAttributes(realPath, attrs);
                if (this.this$0.skippedPaths.matches(realPath)) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                if (realPath.equals(baseDirectory)) {
                    return FileVisitResult.CONTINUE;
                }
                CopyOnWriteFSPath cowPath = toCowPath(realPath);
                DirectoryNode parentNode = fileTree.directoryByPath((CopyOnWriteFSPath) Objects.requireNonNull(cowPath.getParent()));
                parentNode.addChild(new DirectoryNode(cowPath));
                return FileVisitResult.CONTINUE;
            }

            private static void checkAttributes(final Path realPath, final BasicFileAttributes attrs) throws CowFSCreationException {
                if (!attrs.isRegularFile() && !attrs.isDirectory()) {
                    throw new CowFSSymlinkException("Cannot build copy-on-write file system when symlink is present: " + String.valueOf(realPath));
                }
                if (!Files.isWritable(realPath)) {
                    throw new CowFSCreationException("Cannot build copy-on-write file system, missing write access for file: " + String.valueOf(realPath));
                }
            }

            private CopyOnWriteFSPath toCowPath(final Path realPath) {
                return fileTree.path().resolve(baseDirectory.relativize(realPath).toString());
            }
        });
        return fileTree;
    }

    @VisibleForTesting
    protected void resetFileTreeToBaseFolderContent() throws IOException {
        this.fileTree = buildFileTreeFrom(this.baseDirectory);
    }

    @Override // java.nio.file.FileSystem
    public CopyOnWriteFSProvider provider() {
        return this.provider;
    }

    @Override // java.nio.file.FileSystem, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        if (Files.exists(this.tmpDirectory, new LinkOption[0])) {
            PathUtils.deleteDirectory(this.tmpDirectory);
        }
    }

    @Override // java.nio.file.FileSystem
    public boolean isOpen() {
        return true;
    }

    @Override // java.nio.file.FileSystem
    public boolean isReadOnly() {
        return false;
    }

    @Override // java.nio.file.FileSystem
    public String getSeparator() {
        return backingFileSystem().getSeparator();
    }

    @Override // java.nio.file.FileSystem
    public Iterable<Path> getRootDirectories() {
        return List.of(rootPath());
    }

    @Override // java.nio.file.FileSystem
    public Iterable<FileStore> getFileStores() {
        return List.of(this.store);
    }

    @Override // java.nio.file.FileSystem
    public Set<String> supportedFileAttributeViews() {
        return FILE_ATTRIBUTE_VIEWS;
    }

    @Override // java.nio.file.FileSystem
    public CopyOnWriteFSPath getPath(final String first, final String... more) {
        return CopyOnWriteFSPath.of(this, first, more);
    }

    @Override // java.nio.file.FileSystem
    public PathMatcher getPathMatcher(final String syntaxAndPattern) {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.FileSystem
    public UserPrincipalLookupService getUserPrincipalLookupService() {
        throw new UnsupportedOperationException();
    }

    @Override // java.nio.file.FileSystem
    public WatchService newWatchService() {
        throw new UnsupportedOperationException();
    }

    public CopyOnWriteFileStore store() {
        return this.store;
    }

    public CopyOnWriteFSPath rootPath() {
        return this.rootPath;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public DirectoryNode fileTree() {
        return this.fileTree;
    }

    public Path baseDirectory() {
        return this.baseDirectory;
    }

    public Path tmpDirectory() {
        return this.tmpDirectory;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Path createTemporaryFilePath() {
        return this.tmpDirectory.resolve("tmp_" + this.tmpFileIndex.incrementAndGet());
    }

    public FileSystem backingFileSystem() {
        return this.tmpDirectory.getFileSystem();
    }

    /* loaded from: client (1).jar:net/minecraft/util/filefix/virtualfilesystem/CopyOnWriteFileSystem$Moves.class */
    public static final class Moves extends Record {
        private final List<Path> directories;
        private final List<FileMove> copiedFiles;
        private final List<FileMove> preexistingFiles;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.filefix.virtualfilesystem.CopyOnWriteFileSystem.Moves.equals(java.lang.Object):boolean");
        }

        public Moves(List<Path> directories, List<FileMove> copiedFiles, List<FileMove> preexistingFiles) {
            this.directories = directories;
            this.copiedFiles = copiedFiles;
            this.preexistingFiles = preexistingFiles;
        }

        public List<Path> directories() {
            return this.directories;
        }

        public List<FileMove> copiedFiles() {
            return this.copiedFiles;
        }

        public List<FileMove> preexistingFiles() {
            return this.preexistingFiles;
        }
    }

    public Moves collectMoveOperations(final Path outPath) {
        Moves result = new Moves(new ArrayList(), new ArrayList(), new ArrayList());
        collectMoveOperations(outPath, this.fileTree, result);
        return result;
    }

    public static void createDirectories(final List<Path> directories) throws IOException {
        for (Path directory : directories) {
            Files.createDirectory(directory, new FileAttribute[0]);
        }
    }

    public static void hardLinkFiles(final List<FileMove> moves) throws IOException {
        for (FileMove move : moves) {
            if (!Files.exists(move.to(), new LinkOption[0])) {
                if (Files.isRegularFile(move.from(), new LinkOption[0])) {
                    Files.createLink(move.to(), move.from());
                } else {
                    throw new IllegalStateException("Not a regular file: " + String.valueOf(move.from()));
                }
            }
        }
    }

    public static void moveFiles(final List<FileMove> moves) throws IOException {
        for (FileMove move : moves) {
            Files.move(move.from(), move.to(), new CopyOption[0]);
        }
    }

    public static void moveFilesWithRetry(final List<FileMove> moves, final CopyOption... options) throws IOException {
        for (FileMove move : moves) {
            if (Files.exists(move.from(), new LinkOption[0]) || !Files.exists(move.to(), new LinkOption[0])) {
                if (Files.isRegularFile(move.from(), new LinkOption[0])) {
                    Files.move(move.from(), move.to(), options);
                } else {
                    throw new IOException("Not a regular file: " + String.valueOf(move.from()));
                }
            }
        }
    }

    public static List<FileMove> tryRevertMoves(final List<FileMove> moves, final CopyOption... options) {
        List<FileMove> failedMoves = new ArrayList<>();
        for (FileMove move : moves) {
            if (Files.exists(move.to(), new LinkOption[0]) || !Files.exists(move.from(), new LinkOption[0])) {
                if (Files.isRegularFile(move.to(), new LinkOption[0])) {
                    boolean success = Util.safeMoveFile(move.to(), move.from(), options);
                    if (success) {
                        LOGGER.info("Reverted move from {} to {}", move.from(), move.to());
                    } else {
                        LOGGER.error("Failed to revert move from {} to {}", move.from(), move.to());
                        failedMoves.add(move);
                    }
                } else {
                    LOGGER.error("Skipping reverting move from {} to {} as it's not a file", move.from(), move.to());
                    failedMoves.add(move);
                }
            }
        }
        if (failedMoves.isEmpty()) {
            LOGGER.info("Successfully reverted back to previous world state");
        } else {
            LOGGER.error("Completed reverting with errors");
        }
        return failedMoves;
    }
}
