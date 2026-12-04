package com.mojang.realmsclient.client;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsDefaultUncaughtExceptionHandler;
import com.mojang.realmsclient.gui.screens.RealmsDownloadLatestWorldScreen;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Iterator;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.ContentValidationException;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.output.CountingOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.CheckReturnValue;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/FileDownload.class */
public class FileDownload {
    private volatile boolean cancelled;
    private volatile boolean finished;
    private volatile boolean error;
    private volatile boolean extracting;
    private volatile File tempFile;
    private volatile File resourcePackPath;
    private volatile CompletableFuture<?> pendingRequest;
    private Thread currentThread;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String[] INVALID_FILE_NAMES = {"CON", "COM", "PRN", "AUX", "CLOCK$", "NUL", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"};

    /* JADX WARN: Multi-variable type inference failed */
    private <T> T joinCancellableRequest(final CompletableFuture<T> pendingRequest) throws Throwable {
        this.pendingRequest = pendingRequest;
        try {
            if (this.cancelled) {
                pendingRequest.cancel(true);
                return null;
            }
            try {
                return (T) pendingRequest.join();
            } catch (CompletionException e) {
                throw e.getCause();
            }
        } catch (CancellationException e2) {
            return null;
        }
    }

    private static HttpClient createClient() {
        return HttpClient.newBuilder().executor(Util.nonCriticalIoPool()).connectTimeout(Duration.ofMinutes(2L)).build();
    }

    private static HttpRequest.Builder createRequest(final String downloadLink) {
        return HttpRequest.newBuilder(URI.create(downloadLink)).timeout(Duration.ofMinutes(2L));
    }

    @CheckReturnValue
    public static OptionalLong contentLength(final String downloadLink) {
        try {
            HttpClient client = createClient();
            HttpResponse<Void> response = client.send(createRequest(downloadLink).HEAD().build(), HttpResponse.BodyHandlers.discarding());
            OptionalLong firstValueAsLong = response.headers().firstValueAsLong("Content-Length");
            if (client != null) {
                client.close();
            }
            return firstValueAsLong;
        } catch (Exception e) {
            LOGGER.error("Unable to get content length for download");
            return OptionalLong.empty();
        }
    }

    public void download(final WorldDownload worldDownload, final String worldName, final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, final LevelStorageSource levelStorageSource) {
        if (this.currentThread != null) {
            return;
        }
        this.currentThread = new Thread(() -> {
            HttpClient client = createClient();
            try {
                try {
                    this.tempFile = File.createTempFile("backup", ".tar.gz");
                    download(downloadStatus, client, worldDownload.downloadLink(), this.tempFile);
                    finishWorldDownload(worldName.trim(), this.tempFile, levelStorageSource, downloadStatus);
                    this.pendingRequest = null;
                    if (this.tempFile != null) {
                        this.tempFile.delete();
                    }
                    this.tempFile = null;
                } catch (Exception e) {
                    LOGGER.error("Caught exception while downloading world", e);
                    this.error = true;
                    this.pendingRequest = null;
                    if (this.tempFile != null) {
                        this.tempFile.delete();
                    }
                    this.tempFile = null;
                }
                if (!this.error) {
                    String resourcePackLink = worldDownload.resourcePackUrl();
                    if (!resourcePackLink.isEmpty() && !worldDownload.resourcePackHash().isEmpty()) {
                        try {
                            this.tempFile = File.createTempFile("resources", ".tar.gz");
                            download(downloadStatus, client, resourcePackLink, this.tempFile);
                            finishResourcePackDownload(downloadStatus, this.tempFile, worldDownload);
                            this.pendingRequest = null;
                            if (this.tempFile != null) {
                                this.tempFile.delete();
                            }
                            this.tempFile = null;
                        } catch (Exception e2) {
                            LOGGER.error("Caught exception while downloading resource pack", e2);
                            this.error = true;
                            this.pendingRequest = null;
                            if (this.tempFile != null) {
                                this.tempFile.delete();
                            }
                            this.tempFile = null;
                        }
                    }
                    this.finished = true;
                    if (client != null) {
                        client.close();
                    }
                } else if (client != null) {
                    client.close();
                }
            } catch (Throwable t$) {
                if (client != null) {
                    try {
                        client.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        }, "Realms world download");
        this.currentThread.setUncaughtExceptionHandler(new RealmsDefaultUncaughtExceptionHandler(LOGGER));
        this.currentThread.start();
    }

    private void download(final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, final HttpClient client, final String url, final File target) throws IOException {
        HttpRequest request = createRequest(url).GET().build();
        try {
            HttpResponse<InputStream> response = (HttpResponse) joinCancellableRequest(client.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream()));
            if (response == null || this.cancelled) {
                return;
            }
            if (response.statusCode() != 200) {
                this.error = true;
                return;
            }
            downloadStatus.totalBytes = response.headers().firstValueAsLong("Content-Length").orElse(0L);
            InputStream is = (InputStream) response.body();
            try {
                OutputStream os = new FileOutputStream(target);
                is.transferTo(new DownloadCountingOutputStream(os, downloadStatus));
                os.close();
                if (is != null) {
                    is.close();
                }
            } catch (Throwable th) {
                if (is != null) {
                    try {
                        is.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Error e) {
            throw e;
        } catch (Throwable e2) {
            LOGGER.error("Failed to download file", e2);
            this.error = true;
        }
    }

    public void cancel() {
        if (this.tempFile != null) {
            this.tempFile.delete();
            this.tempFile = null;
        }
        this.cancelled = true;
        CompletableFuture<?> pendingRequest = this.pendingRequest;
        if (pendingRequest != null) {
            pendingRequest.cancel(true);
        }
    }

    public boolean isFinished() {
        return this.finished;
    }

    public boolean isError() {
        return this.error;
    }

    public boolean isExtracting() {
        return this.extracting;
    }

    public static String findAvailableFolderName(String folder) {
        String[] strArr;
        String folder2 = folder.replaceAll("[\\./\"]", PalettedPermutations.DEFAULT_SEPARATOR);
        for (String invalidName : INVALID_FILE_NAMES) {
            if (folder2.equalsIgnoreCase(invalidName)) {
                folder2 = "_" + folder2 + "_";
            }
        }
        return folder2;
    }

    private void untarGzipArchive(String name, final File file, final LevelStorageSource levelStorageSource) throws IOException {
        char[] cArr;
        String finalName;
        LevelStorageSource.LevelStorageAccess access;
        Pattern namePattern = Pattern.compile(".*-([0-9]+)$");
        int number = 1;
        for (char replacer : FileUtil.ILLEGAL_FILE_CHARACTERS) {
            name = name.replace(replacer, '_');
        }
        if (StringUtils.isEmpty(name)) {
            name = "Realm";
        }
        String name2 = findAvailableFolderName(name);
        try {
            Iterator<LevelStorageSource.LevelDirectory> it = levelStorageSource.findLevelCandidates().iterator();
            while (it.hasNext()) {
                LevelStorageSource.LevelDirectory level = it.next();
                String levelId = level.directoryName();
                if (levelId.toLowerCase(Locale.ROOT).startsWith(name2.toLowerCase(Locale.ROOT))) {
                    Matcher matcher = namePattern.matcher(levelId);
                    if (matcher.matches()) {
                        int parsedNumber = Integer.parseInt(matcher.group(1));
                        if (parsedNumber > number) {
                            number = parsedNumber;
                        }
                    } else {
                        number++;
                    }
                }
            }
            if (!levelStorageSource.isNewLevelIdAcceptable(name2) || number > 1) {
                finalName = name2 + (number == 1 ? LocalTime.ROOT_LOCALE : "-" + number);
                if (!levelStorageSource.isNewLevelIdAcceptable(finalName)) {
                    boolean foundName = false;
                    while (!foundName) {
                        number++;
                        finalName = name2 + (number == 1 ? LocalTime.ROOT_LOCALE : "-" + number);
                        if (levelStorageSource.isNewLevelIdAcceptable(finalName)) {
                            foundName = true;
                        }
                    }
                }
            } else {
                finalName = name2;
            }
            TarArchiveInputStream tarIn = null;
            Path worldPath = Minecraft.getInstance().getLevelSource().getLevelPath(finalName).normalize();
            try {
                try {
                    FileUtil.createDirectoriesSafe(worldPath);
                    tarIn = new TarArchiveInputStream(new GzipCompressorInputStream(new BufferedInputStream(new FileInputStream(file))));
                    TarArchiveEntry tarEntry = tarIn.getNextTarEntry();
                    while (tarEntry != null) {
                        Path destPath = worldPath.resolve(Path.of("world", new String[0]).relativize(Path.of(tarEntry.getName(), new String[0]))).normalize();
                        if (destPath.startsWith(worldPath)) {
                            if (tarEntry.isDirectory()) {
                                FileUtil.createDirectoriesSafe(destPath);
                            } else {
                                Path parent = destPath.getParent();
                                if (parent != null) {
                                    FileUtil.createDirectoriesSafe(parent);
                                }
                                FileOutputStream output = new FileOutputStream(destPath.toFile());
                                try {
                                    IOUtils.copy(tarIn, output);
                                    output.close();
                                } catch (Throwable th) {
                                    try {
                                        output.close();
                                    } catch (Throwable th2) {
                                        th.addSuppressed(th2);
                                    }
                                    throw th;
                                }
                            }
                            tarEntry = tarIn.getNextTarEntry();
                        } else {
                            LOGGER.warn("Unexpected entry in Realms world download: {}", tarEntry.getName());
                            tarEntry = tarIn.getNextTarEntry();
                        }
                    }
                    if (tarIn != null) {
                        tarIn.close();
                    }
                    if (file != null) {
                        file.delete();
                    }
                    try {
                        LevelStorageSource.LevelStorageAccess access2 = levelStorageSource.validateAndCreateAccess(finalName);
                        access2.renameAndDropPlayer(finalName);
                        if (access2 != null) {
                            access2.close();
                        }
                    } catch (IOException | NbtException | ReportedNbtException e) {
                        LOGGER.error("Failed to modify unpacked realms level {}", finalName, e);
                    } catch (ContentValidationException e2) {
                        LOGGER.warn("Failed to download file", e2);
                    }
                    this.resourcePackPath = worldPath.resolve(LevelResource.MAP_RESOURCE_FILE.id()).toFile();
                } catch (Exception e3) {
                    LOGGER.error("Error extracting world", e3);
                    this.error = true;
                    if (tarIn != null) {
                        tarIn.close();
                    }
                    if (file != null) {
                        file.delete();
                    }
                    try {
                        LevelStorageSource.LevelStorageAccess access3 = levelStorageSource.validateAndCreateAccess(finalName);
                        access3.renameAndDropPlayer(finalName);
                        if (access3 != null) {
                            access3.close();
                        }
                    } catch (IOException | NbtException | ReportedNbtException e4) {
                        LOGGER.error("Failed to modify unpacked realms level {}", finalName, e4);
                    } catch (ContentValidationException e5) {
                        LOGGER.warn("Failed to download file", e5);
                    }
                    this.resourcePackPath = worldPath.resolve(LevelResource.MAP_RESOURCE_FILE.id()).toFile();
                }
            } catch (Throwable th3) {
                if (tarIn != null) {
                    tarIn.close();
                }
                if (file != null) {
                    file.delete();
                }
                try {
                    access = levelStorageSource.validateAndCreateAccess(finalName);
                } catch (IOException | NbtException | ReportedNbtException e6) {
                    LOGGER.error("Failed to modify unpacked realms level {}", finalName, e6);
                } catch (ContentValidationException e7) {
                    LOGGER.warn("Failed to download file", e7);
                }
                try {
                    access.renameAndDropPlayer(finalName);
                    if (access != null) {
                        access.close();
                    }
                    this.resourcePackPath = worldPath.resolve(LevelResource.MAP_RESOURCE_FILE.id()).toFile();
                    throw th3;
                } catch (Throwable th4) {
                    if (access != null) {
                        try {
                            access.close();
                        } catch (Throwable th5) {
                            th4.addSuppressed(th5);
                        }
                    }
                    throw th4;
                }
            }
        } catch (Exception e8) {
            LOGGER.error("Error getting level list", e8);
            this.error = true;
        }
    }

    private void finishWorldDownload(final String worldName, final File tempFile, final LevelStorageSource levelStorageSource, final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus) {
        if (downloadStatus.bytesWritten >= downloadStatus.totalBytes && !this.cancelled && !this.error) {
            try {
                this.extracting = true;
                untarGzipArchive(worldName, tempFile, levelStorageSource);
            } catch (IOException e) {
                LOGGER.error("Error extracting archive", e);
                this.error = true;
            }
        }
    }

    private void finishResourcePackDownload(final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus, final File tempFile, final WorldDownload worldDownload) {
        if (downloadStatus.bytesWritten >= downloadStatus.totalBytes && !this.cancelled) {
            try {
                String actualHash = Hashing.sha1().hashBytes(Files.toByteArray(tempFile)).toString();
                if (actualHash.equals(worldDownload.resourcePackHash())) {
                    FileUtils.copyFile(tempFile, this.resourcePackPath);
                    this.finished = true;
                } else {
                    LOGGER.error("Resourcepack had wrong hash (expected {}, found {}). Deleting it.", worldDownload.resourcePackHash(), actualHash);
                    FileUtils.deleteQuietly(tempFile);
                    this.error = true;
                }
            } catch (IOException e) {
                LOGGER.error("Error copying resourcepack file", e);
                this.error = true;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/client/FileDownload$DownloadCountingOutputStream.class */
    public static class DownloadCountingOutputStream extends CountingOutputStream {
        private final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus;

        public DownloadCountingOutputStream(final OutputStream out, final RealmsDownloadLatestWorldScreen.DownloadStatus downloadStatus) {
            super(out);
            this.downloadStatus = downloadStatus;
        }

        protected void afterWrite(final int n) throws IOException {
            super.afterWrite(n);
            this.downloadStatus.bytesWritten = getByteCount();
        }
    }
}
