package net.minecraft.util;

import com.google.common.hash.Funnels;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hasher;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/HttpUtil.class */
public class HttpUtil {
    private static final Logger LOGGER = LogUtils.getLogger();

    /* loaded from: client (1).jar:net/minecraft/util/HttpUtil$DownloadProgressListener.class */
    public interface DownloadProgressListener {
        void requestStart();

        void downloadStart(OptionalLong sizeBytes);

        void downloadedBytes(long bytesSoFar);

        void requestFinished(boolean success);
    }

    private HttpUtil() {
    }

    public static Path downloadFile(final Path targetDir, final URL url, final Map<String, String> headers, final HashFunction hashFunction, final HashCode requestedHash, final int maxSize, final Proxy proxy, final DownloadProgressListener listener) {
        Path targetFile;
        listener.requestStart();
        if (requestedHash != null) {
            targetFile = cachedFilePath(targetDir, requestedHash);
            try {
                if (checkExistingFile(targetFile, hashFunction, requestedHash)) {
                    LOGGER.info("Returning cached file since actual hash matches requested");
                    listener.requestFinished(true);
                    updateModificationTime(targetFile);
                    return targetFile;
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to check cached file {}", targetFile, e);
            }
            try {
                LOGGER.warn("Existing file {} not found or had mismatched hash", targetFile);
                Files.deleteIfExists(targetFile);
            } catch (IOException e2) {
                listener.requestFinished(false);
                throw new UncheckedIOException("Failed to remove existing file " + String.valueOf(targetFile), e2);
            }
        } else {
            targetFile = null;
        }
        try {
            HttpURLConnection connection = (HttpURLConnection) url.openConnection(proxy);
            connection.setInstanceFollowRedirects(true);
            Objects.requireNonNull(connection);
            headers.forEach(this::setRequestProperty);
            InputStream input = connection.getInputStream();
            long contentLength = connection.getContentLengthLong();
            OptionalLong size = contentLength != -1 ? OptionalLong.of(contentLength) : OptionalLong.empty();
            FileUtil.createDirectoriesSafe(targetDir);
            listener.downloadStart(size);
            if (size.isPresent() && size.getAsLong() > maxSize) {
                throw new IOException("Filesize is bigger than maximum allowed (file is " + String.valueOf(size) + ", limit is " + maxSize + ")");
            }
            if (targetFile != null) {
                HashCode actualHash = downloadAndHash(hashFunction, maxSize, listener, input, targetFile);
                if (!actualHash.equals(requestedHash)) {
                    throw new IOException("Hash of downloaded file (" + String.valueOf(actualHash) + ") did not match requested (" + String.valueOf(requestedHash) + ")");
                }
                listener.requestFinished(true);
                Path path = targetFile;
                IOUtils.closeQuietly(input);
                return path;
            }
            Path tmpPath = Files.createTempFile(targetDir, "download", ".tmp", new FileAttribute[0]);
            try {
                HashCode actualHash2 = downloadAndHash(hashFunction, maxSize, listener, input, tmpPath);
                Path actualPath = cachedFilePath(targetDir, actualHash2);
                if (!checkExistingFile(actualPath, hashFunction, actualHash2)) {
                    Files.move(tmpPath, actualPath, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    updateModificationTime(actualPath);
                }
                listener.requestFinished(true);
                Files.deleteIfExists(tmpPath);
                IOUtils.closeQuietly(input);
                return actualPath;
            } catch (Throwable th) {
                Files.deleteIfExists(tmpPath);
                throw th;
            }
        } catch (Throwable th2) {
            IOUtils.closeQuietly((InputStream) null);
            throw th2;
        }
    }

    private static void updateModificationTime(final Path targetFile) {
        try {
            Files.setLastModifiedTime(targetFile, FileTime.from(Instant.now()));
        } catch (IOException e) {
            LOGGER.warn("Failed to update modification time of {}", targetFile, e);
        }
    }

    private static HashCode hashFile(final Path file, final HashFunction hashFunction) throws IOException {
        Hasher hasher = hashFunction.newHasher();
        OutputStream outputStream = Funnels.asOutputStream(hasher);
        try {
            InputStream fileInput = Files.newInputStream(file, new OpenOption[0]);
            fileInput.transferTo(outputStream);
            if (fileInput != null) {
                fileInput.close();
            }
            if (outputStream != null) {
                outputStream.close();
            }
            return hasher.hash();
        } catch (Throwable th) {
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static boolean checkExistingFile(final Path file, final HashFunction hashFunction, final HashCode expectedHash) throws IOException {
        if (Files.exists(file, new LinkOption[0])) {
            HashCode actualHash = hashFile(file, hashFunction);
            if (actualHash.equals(expectedHash)) {
                return true;
            }
            LOGGER.warn("Mismatched hash of file {}, expected {} but found {}", new Object[]{file, expectedHash, actualHash});
            return false;
        }
        return false;
    }

    private static Path cachedFilePath(final Path targetDir, final HashCode requestedHash) {
        return targetDir.resolve(requestedHash.toString());
    }

    private static HashCode downloadAndHash(final HashFunction hashFunction, final int maxSize, final DownloadProgressListener listener, final InputStream input, final Path downloadFile) throws IOException {
        OutputStream output = Files.newOutputStream(downloadFile, StandardOpenOption.CREATE);
        try {
            Hasher hasher = hashFunction.newHasher();
            byte[] buffer = new byte[8196];
            long readSoFar = 0;
            while (true) {
                int read = input.read(buffer);
                if (read >= 0) {
                    readSoFar += read;
                    listener.downloadedBytes(readSoFar);
                    if (readSoFar > maxSize) {
                        IOException iOException = new IOException("Filesize was bigger than maximum allowed (got >= " + readSoFar + ", limit was " + iOException + ")");
                        throw iOException;
                    } else if (Thread.interrupted()) {
                        LOGGER.error("INTERRUPTED");
                        throw new IOException("Download interrupted");
                    } else {
                        output.write(buffer, 0, read);
                        hasher.putBytes(buffer, 0, read);
                    }
                } else {
                    HashCode hash = hasher.hash();
                    if (output != null) {
                        output.close();
                    }
                    return hash;
                }
            }
        } catch (Throwable th) {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static int getAvailablePort() {
        try {
            ServerSocket server = new ServerSocket(0);
            int localPort = server.getLocalPort();
            server.close();
            return localPort;
        } catch (IOException e) {
            return 25564;
        }
    }

    public static boolean isPortAvailable(final int port) {
        if (port < 0 || port > 65535) {
            return false;
        }
        try {
            ServerSocket server = new ServerSocket(port);
            boolean z = server.getLocalPort() == port;
            server.close();
            return z;
        } catch (IOException e) {
            return false;
        }
    }
}
