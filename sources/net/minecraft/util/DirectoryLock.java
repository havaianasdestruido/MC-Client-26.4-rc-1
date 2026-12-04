package net.minecraft.util;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/* loaded from: client (1).jar:net/minecraft/util/DirectoryLock.class */
public class DirectoryLock implements AutoCloseable {
    public static final String LOCK_FILE = "session.lock";
    private final FileChannel lockFile;
    private final FileLock lock;
    private static final ByteBuffer DUMMY;

    static {
        byte[] chars = "☃".getBytes(StandardCharsets.UTF_8);
        DUMMY = ByteBuffer.allocateDirect(chars.length);
        DUMMY.put(chars);
        DUMMY.flip();
    }

    public static DirectoryLock create(final Path dir) throws IOException {
        Path lockPath = dir.resolve(LOCK_FILE);
        FileUtil.createDirectoriesSafe(dir);
        FileChannel lockFile = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            lockFile.write(DUMMY.duplicate());
            lockFile.force(true);
            FileLock lock = lockFile.tryLock();
            if (lock == null) {
                throw LockException.alreadyLocked(lockPath);
            }
            return new DirectoryLock(lockFile, lock);
        } catch (IOException e) {
            try {
                lockFile.close();
            } catch (IOException nested) {
                e.addSuppressed(nested);
            }
            throw e;
        }
    }

    private DirectoryLock(final FileChannel lockFile, final FileLock lock) {
        this.lockFile = lockFile;
        this.lock = lock;
    }

    @Override // java.lang.AutoCloseable
    public void close() throws IOException {
        try {
            if (this.lock.isValid()) {
                this.lock.release();
            }
        } finally {
            if (this.lockFile.isOpen()) {
                this.lockFile.close();
            }
        }
    }

    public boolean isValid() {
        return this.lock.isValid();
    }

    /*  JADX ERROR: JadxRuntimeException in pass: BlockProcessor
        jadx.core.utils.exceptions.JadxRuntimeException: Unreachable block: B:17:0x003b
        	at jadx.core.dex.visitors.blocks.BlockProcessor.checkForUnreachableBlocks(BlockProcessor.java:81)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:47)
        	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:39)
        */
    public static boolean isLocked(java.nio.file.Path r6) throws java.io.IOException {
        /*
            r0 = r6
            java.lang.String r1 = "session.lock"
            java.nio.file.Path r0 = r0.resolve(r1)
            r7 = r0
            r0 = r7
            r1 = 1
            java.nio.file.OpenOption[] r1 = new java.nio.file.OpenOption[r1]     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            r2 = r1
            r3 = 0
            java.nio.file.StandardOpenOption r4 = java.nio.file.StandardOpenOption.WRITE     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            r2[r3] = r4     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            java.nio.channels.FileChannel r0 = java.nio.channels.FileChannel.open(r0, r1)     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            r8 = r0
            r0 = r8
            java.nio.channels.FileLock r0 = r0.tryLock()     // Catch: java.lang.Throwable -> L54 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            r9 = r0
            r0 = r9
            if (r0 != 0) goto L25
            r0 = 1
            goto L26
        L25:
            r0 = 0
        L26:
            r10 = r0
            r0 = r9
            if (r0 == 0) goto L30
            r0 = r9
            r0.close()     // Catch: java.lang.Throwable -> L54 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L30:
            r0 = r8
            if (r0 == 0) goto L38
            r0 = r8
            r0.close()     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L38:
            r0 = r10
            return r0
        L3b:
            r10 = move-exception
            r0 = r9
            if (r0 == 0) goto L51
            r0 = r9
            r0.close()     // Catch: java.lang.Throwable -> L48 java.lang.Throwable -> L54 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            goto L51
        L48:
            r11 = move-exception
            r0 = r10
            r1 = r11
            r0.addSuppressed(r1)     // Catch: java.lang.Throwable -> L54 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L51:
            r0 = r10
            throw r0     // Catch: java.lang.Throwable -> L54 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L54:
            r9 = move-exception
            r0 = r8
            if (r0 == 0) goto L68
            r0 = r8
            r0.close()     // Catch: java.lang.Throwable -> L60 java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
            goto L68
        L60:
            r10 = move-exception
            r0 = r9
            r1 = r10
            r0.addSuppressed(r1)     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L68:
            r0 = r9
            throw r0     // Catch: java.nio.file.AccessDeniedException -> L6a java.nio.file.NoSuchFileException -> L6d
        L6a:
            r8 = move-exception
            r0 = 1
            return r0
        L6d:
            r8 = move-exception
            r0 = 0
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.util.DirectoryLock.isLocked(java.nio.file.Path):boolean");
    }

    /* loaded from: client (1).jar:net/minecraft/util/DirectoryLock$LockException.class */
    public static class LockException extends IOException {
        private LockException(final Path path, final String message) {
            super(String.valueOf(path.toAbsolutePath()) + ": " + message);
        }

        public static LockException alreadyLocked(final Path path) {
            return new LockException(path, "already locked (possibly by other Minecraft instance?)");
        }
    }
}
