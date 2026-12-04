package com.mojang.realmsclient.client.worldupload;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.FileUpload;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.UploadInfo;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.UploadResult;
import com.mojang.realmsclient.util.UploadTokenCache;
import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.SharedConstants;
import net.minecraft.client.User;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/client/worldupload/RealmsWorldUpload.class */
public class RealmsWorldUpload {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int UPLOAD_RETRIES = 20;
    private final Path worldFolder;
    private final RealmsSlot realmsSlot;
    private final User user;
    private final long realmId;
    private final RealmsWorldUploadStatusTracker statusCallback;
    private volatile ContentV2WorldUploader contentV2Uploader;
    private final RealmsClient client = RealmsClient.getOrCreate();
    private final UploadCancellation cancellation = new UploadCancellation();

    public RealmsWorldUpload(final Path worldFolder, final RealmsSlot realmsSlot, final User user, final long realmId, final RealmsWorldUploadStatusTracker statusCallback) {
        this.worldFolder = worldFolder;
        this.realmsSlot = realmsSlot;
        this.user = user;
        this.realmId = realmId;
        this.statusCallback = statusCallback;
    }

    public CompletableFuture<?> packAndUpload() {
        return CompletableFuture.runAsync(() -> {
            File archive = null;
            try {
                try {
                    try {
                        try {
                            try {
                                this.cancellation.throwIfCancelled();
                                boolean useContentV2Upload = this.client.isContentV2UploadEnabled();
                                Path path = this.worldFolder;
                                UploadCancellation uploadCancellation = this.cancellation;
                                Objects.requireNonNull(uploadCancellation);
                                archive = RealmsUploadWorldPacker.pack(path, this::isCancelled);
                                this.cancellation.throwIfCancelled();
                                if (useContentV2Upload) {
                                    uploadContentV2(archive);
                                } else {
                                    uploadLegacy(archive, requestUploadInfoWithRetries());
                                }
                                this.client.updateSlot(this.realmId, this.realmsSlot.slotId, this.realmsSlot.options, this.realmsSlot.settings);
                                if (archive != null) {
                                    LOGGER.debug("Deleting file {}", archive.getAbsolutePath());
                                    if (!archive.delete()) {
                                        LOGGER.warn("Could not delete upload archive {}", archive);
                                    }
                                }
                            } catch (Throwable th) {
                                if (archive != null) {
                                    LOGGER.debug("Deleting file {}", archive.getAbsolutePath());
                                    if (!archive.delete()) {
                                        LOGGER.warn("Could not delete upload archive {}", archive);
                                    }
                                }
                                throw th;
                            }
                        } catch (RealmsServiceException e) {
                            throw new RealmsUploadFailedException(e.realmsError.errorMessage());
                        }
                    } catch (InterruptedException e2) {
                        Thread.currentThread().interrupt();
                        throw new RealmsUploadCanceledException();
                    }
                } catch (RealmsUploadException e3) {
                    throw e3;
                }
            } catch (CancellationException e4) {
                throw new RealmsUploadCanceledException();
            }
        }, Util.nonCriticalIoPool());
    }

    public void cancel() {
        ContentV2WorldUploader uploader = this.contentV2Uploader;
        if (uploader != null) {
            uploader.cancel();
        } else {
            this.cancellation.cancel();
        }
    }

    private void uploadContentV2(final File archive) {
        try {
            ContentV2WorldUploader uploader = new ContentV2WorldUploader(this.client, this.statusCallback, this.cancellation);
            this.contentV2Uploader = uploader;
            uploader.upload(archive.toPath(), this.realmId, this.realmsSlot.slotId, "tar.gz");
            uploader.close();
        } finally {
            this.contentV2Uploader = null;
        }
    }

    private void uploadLegacy(final File archive, final UploadInfo uploadInfo) throws Throwable {
        this.statusCallback.setUploading();
        FileUpload fileUpload = new FileUpload(archive, this.realmId, this.realmsSlot.slotId, uploadInfo, this.user, SharedConstants.getCurrentVersion().name(), this.realmsSlot.options.version, this.statusCallback.getUploadStatus());
        try {
            try {
                UploadResult result = (UploadResult) this.cancellation.join(fileUpload.startUpload());
                String errorMessage = result.getSimplifiedErrorMessage();
                if (errorMessage != null) {
                    throw new RealmsUploadFailedException(errorMessage);
                }
                UploadTokenCache.invalidate(this.realmId);
                fileUpload.close();
            } catch (CompletionException e) {
                throw e.getCause();
            }
        } catch (Throwable th) {
            try {
                fileUpload.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private UploadInfo requestUploadInfoWithRetries() throws RealmsServiceException, InterruptedException {
        UploadInfo uploadInfo;
        for (int i = 0; i < 20; i++) {
            this.cancellation.throwIfCancelled();
            try {
                uploadInfo = this.client.requestUploadInfo(this.realmId);
                this.cancellation.throwIfCancelled();
            } catch (RetryCallException e) {
                Thread.sleep(e.delaySeconds * 1000);
            }
            if (uploadInfo == null) {
                continue;
            } else if (!uploadInfo.worldClosed()) {
                throw new RealmsUploadWorldNotClosedException();
                break;
            } else {
                return uploadInfo;
            }
        }
        throw new RealmsUploadWorldNotClosedException();
    }
}
