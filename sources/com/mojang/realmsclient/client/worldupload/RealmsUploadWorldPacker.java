package com.mojang.realmsclient.client.worldupload;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.zip.GZIPOutputStream;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/RealmsUploadWorldPacker.class */
public class RealmsUploadWorldPacker {
    private static final long SIZE_LIMIT = 5368709120L;
    private static final String WORLD_FOLDER_NAME = "world";
    private final BooleanSupplier isCanceled;
    private final Path directoryToPack;

    public static File pack(final Path directoryToPack, final BooleanSupplier isCanceled) throws IOException {
        return new RealmsUploadWorldPacker(directoryToPack, isCanceled).tarGzipArchive(File.createTempFile("realms-upload-file", ".tar.gz"));
    }

    private RealmsUploadWorldPacker(final Path directoryToPack, final BooleanSupplier isCanceled) {
        this.isCanceled = isCanceled;
        this.directoryToPack = directoryToPack;
    }

    private File tarGzipArchive(final File file) throws IOException {
        try {
            OutputStream output = new FileOutputStream(file);
            GZIPOutputStream gzip = new GZIPOutputStream(output);
            try {
                TarArchiveOutputStream tar = new TarArchiveOutputStream(gzip);
                try {
                    tar.setLongFileMode(3);
                    addFileToTarGz(tar, this.directoryToPack, WORLD_FOLDER_NAME, true);
                    if (this.isCanceled.getAsBoolean()) {
                        throw new RealmsUploadCanceledException();
                    }
                    tar.finish();
                    tar.close();
                    gzip.close();
                    output.close();
                    verifyBelowSizeLimit(file.length());
                    return file;
                } catch (Throwable th) {
                    try {
                        tar.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                try {
                    gzip.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
                throw th3;
            }
        } catch (IOException | Error | RuntimeException e) {
            try {
                Files.deleteIfExists(file.toPath());
            } catch (IOException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    private void addFileToTarGz(final TarArchiveOutputStream out, final Path path, final String base, final boolean root) throws IOException {
        if (this.isCanceled.getAsBoolean()) {
            throw new RealmsUploadCanceledException();
        }
        verifyBelowSizeLimit(out.getBytesWritten());
        File file = path.toFile();
        String entryName = root ? base : base + file.getName();
        TarArchiveEntry entry = new TarArchiveEntry(file, entryName);
        out.putArchiveEntry(entry);
        if (file.isFile()) {
            InputStream is = new FileInputStream(file);
            try {
                is.transferTo(out);
                is.close();
                out.closeArchiveEntry();
                return;
            } catch (Throwable th) {
                try {
                    is.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
        out.closeArchiveEntry();
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                addFileToTarGz(out, child.toPath(), entryName + "/", false);
            }
        }
    }

    private void verifyBelowSizeLimit(final long sizeInByte) {
        if (sizeInByte > SIZE_LIMIT) {
            throw new RealmsUploadTooLargeException(SIZE_LIMIT);
        }
    }
}
