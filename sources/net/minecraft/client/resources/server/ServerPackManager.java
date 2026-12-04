package net.minecraft.client.resources.server;

import com.google.common.hash.HashCode;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.resources.server.DownloadQueue;
import net.minecraft.client.resources.server.PackLoadFeedback;
import net.minecraft.client.resources.server.PackReloadConfig;

/* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager.class */
public class ServerPackManager {
    private final PackDownloader downloader;
    private final PackLoadFeedback packLoadFeedback;
    private final PackReloadConfig reloadConfig;
    private final Runnable updateRequest;
    private PackPromptStatus packPromptStatus;
    private final List<ServerPackData> packs = new ArrayList();

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager$ActivationStatus.class */
    public enum ActivationStatus {
        INACTIVE,
        PENDING,
        ACTIVE
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager$PackDownloadStatus.class */
    public enum PackDownloadStatus {
        REQUESTED,
        PENDING,
        DONE
    }

    /* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager$PackPromptStatus.class */
    public enum PackPromptStatus {
        PENDING,
        ALLOWED,
        DECLINED
    }

    public ServerPackManager(final PackDownloader downloader, final PackLoadFeedback packLoadFeedback, final PackReloadConfig reloadConfig, final Runnable updateRequest, final PackPromptStatus packPromptStatus) {
        this.downloader = downloader;
        this.packLoadFeedback = packLoadFeedback;
        this.reloadConfig = reloadConfig;
        this.updateRequest = updateRequest;
        this.packPromptStatus = packPromptStatus;
    }

    private void registerForUpdate() {
        this.updateRequest.run();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager$RemovalReason.class */
    public enum RemovalReason {
        DOWNLOAD_FAILED(PackLoadFeedback.FinalResult.DOWNLOAD_FAILED),
        ACTIVATION_FAILED(PackLoadFeedback.FinalResult.ACTIVATION_FAILED),
        DECLINED(PackLoadFeedback.FinalResult.DECLINED),
        DISCARDED(PackLoadFeedback.FinalResult.DISCARDED),
        SERVER_REMOVED(null),
        SERVER_REPLACED(null);
        
        private final PackLoadFeedback.FinalResult serverResponse;

        RemovalReason(final PackLoadFeedback.FinalResult serverResponse) {
            this.serverResponse = serverResponse;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/server/ServerPackManager$ServerPackData.class */
    public static class ServerPackData {
        private final UUID id;
        private final URL url;
        private final HashCode hash;
        private Path path;
        private RemovalReason removalReason;
        private PackDownloadStatus downloadStatus = PackDownloadStatus.REQUESTED;
        private ActivationStatus activationStatus = ActivationStatus.INACTIVE;
        private boolean promptAccepted;

        private ServerPackData(final UUID id, final URL url, final HashCode hash) {
            this.id = id;
            this.url = url;
            this.hash = hash;
        }

        public void setRemovalReasonIfNotSet(final RemovalReason removalReason) {
            if (this.removalReason == null) {
                this.removalReason = removalReason;
            }
        }

        public boolean isRemoved() {
            return this.removalReason != null;
        }
    }

    private void markExistingPacksAsRemoved(final UUID id) {
        for (ServerPackData pack : this.packs) {
            if (pack.id.equals(id)) {
                pack.setRemovalReasonIfNotSet(RemovalReason.SERVER_REPLACED);
            }
        }
    }

    public void pushPack(final UUID id, final URL url, final HashCode hash) {
        if (this.packPromptStatus == PackPromptStatus.DECLINED) {
            this.packLoadFeedback.reportFinalResult(id, PackLoadFeedback.FinalResult.DECLINED);
        } else {
            pushNewPack(id, new ServerPackData(id, url, hash));
        }
    }

    public void pushLocalPack(final UUID id, final Path path) {
        if (this.packPromptStatus == PackPromptStatus.DECLINED) {
            this.packLoadFeedback.reportFinalResult(id, PackLoadFeedback.FinalResult.DECLINED);
            return;
        }
        try {
            URL url = path.toUri().toURL();
            ServerPackData pack = new ServerPackData(id, url, null);
            pack.downloadStatus = PackDownloadStatus.DONE;
            pack.path = path;
            pushNewPack(id, pack);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Can't convert path to URL " + String.valueOf(path), e);
        }
    }

    private void pushNewPack(final UUID id, final ServerPackData pack) {
        markExistingPacksAsRemoved(id);
        this.packs.add(pack);
        if (this.packPromptStatus == PackPromptStatus.ALLOWED) {
            acceptPack(pack);
        }
        registerForUpdate();
    }

    private void acceptPack(final ServerPackData pack) {
        this.packLoadFeedback.reportUpdate(pack.id, PackLoadFeedback.Update.ACCEPTED);
        pack.promptAccepted = true;
    }

    private ServerPackData findPackInfo(final UUID id) {
        for (ServerPackData pack : this.packs) {
            if (!pack.isRemoved() && pack.id.equals(id)) {
                return pack;
            }
        }
        return null;
    }

    public void popPack(final UUID id) {
        ServerPackData packInfo = findPackInfo(id);
        if (packInfo != null) {
            packInfo.setRemovalReasonIfNotSet(RemovalReason.SERVER_REMOVED);
            registerForUpdate();
        }
    }

    public void popAll() {
        for (ServerPackData pack : this.packs) {
            pack.setRemovalReasonIfNotSet(RemovalReason.SERVER_REMOVED);
        }
        registerForUpdate();
    }

    public void allowServerPacks() {
        this.packPromptStatus = PackPromptStatus.ALLOWED;
        for (ServerPackData pack : this.packs) {
            if (!pack.promptAccepted && !pack.isRemoved()) {
                acceptPack(pack);
            }
        }
        registerForUpdate();
    }

    public void rejectServerPacks() {
        this.packPromptStatus = PackPromptStatus.DECLINED;
        for (ServerPackData pack : this.packs) {
            if (!pack.promptAccepted) {
                pack.setRemovalReasonIfNotSet(RemovalReason.DECLINED);
            }
        }
        registerForUpdate();
    }

    public void resetPromptStatus() {
        this.packPromptStatus = PackPromptStatus.PENDING;
    }

    public void tick() {
        boolean downloadsPending = updateDownloads();
        if (!downloadsPending) {
            triggerReloadIfNeeded();
        }
        cleanupRemovedPacks();
    }

    private void cleanupRemovedPacks() {
        this.packs.removeIf(data -> {
            if (data.activationStatus == ActivationStatus.INACTIVE && data.removalReason != null) {
                PackLoadFeedback.FinalResult response = data.removalReason.serverResponse;
                if (response != null) {
                    this.packLoadFeedback.reportFinalResult(data.id, response);
                    return true;
                }
                return true;
            }
            return false;
        });
    }

    private void onDownload(final Collection<ServerPackData> data, final DownloadQueue.BatchResult result) {
        if (!result.failed().isEmpty()) {
            for (ServerPackData pack : this.packs) {
                if (pack.activationStatus != ActivationStatus.ACTIVE) {
                    if (result.failed().contains(pack.id)) {
                        pack.setRemovalReasonIfNotSet(RemovalReason.DOWNLOAD_FAILED);
                    } else {
                        pack.setRemovalReasonIfNotSet(RemovalReason.DISCARDED);
                    }
                }
            }
        }
        for (ServerPackData pack2 : data) {
            Path packFile = result.downloaded().get(pack2.id);
            if (packFile != null) {
                pack2.downloadStatus = PackDownloadStatus.DONE;
                pack2.path = packFile;
                if (!pack2.isRemoved()) {
                    this.packLoadFeedback.reportUpdate(pack2.id, PackLoadFeedback.Update.DOWNLOADED);
                }
            }
        }
        registerForUpdate();
    }

    private boolean updateDownloads() {
        List<ServerPackData> downloadPacks = new ArrayList<>();
        boolean downloadsInProgress = false;
        for (ServerPackData pack : this.packs) {
            if (!pack.isRemoved() && pack.promptAccepted) {
                if (pack.downloadStatus != PackDownloadStatus.DONE) {
                    downloadsInProgress = true;
                }
                if (pack.downloadStatus == PackDownloadStatus.REQUESTED) {
                    pack.downloadStatus = PackDownloadStatus.PENDING;
                    downloadPacks.add(pack);
                }
            }
        }
        if (!downloadPacks.isEmpty()) {
            Map<UUID, DownloadQueue.DownloadRequest> downloadRequests = new HashMap<>();
            for (ServerPackData pack2 : downloadPacks) {
                downloadRequests.put(pack2.id, new DownloadQueue.DownloadRequest(pack2.url, pack2.hash));
            }
            this.downloader.download(downloadRequests, result -> {
                onDownload(downloadPacks, result);
            });
        }
        return downloadsInProgress;
    }

    private void triggerReloadIfNeeded() {
        boolean needsReload = false;
        final List<ServerPackData> packsToLoad = new ArrayList<>();
        final List<ServerPackData> packsToUnload = new ArrayList<>();
        for (ServerPackData pack : this.packs) {
            if (pack.activationStatus == ActivationStatus.PENDING) {
                return;
            }
            boolean shouldBeActive = pack.promptAccepted && pack.downloadStatus == PackDownloadStatus.DONE && !pack.isRemoved();
            if (shouldBeActive && pack.activationStatus == ActivationStatus.INACTIVE) {
                packsToLoad.add(pack);
                needsReload = true;
            }
            if (pack.activationStatus == ActivationStatus.ACTIVE) {
                if (!shouldBeActive) {
                    needsReload = true;
                    packsToUnload.add(pack);
                } else {
                    packsToLoad.add(pack);
                }
            }
        }
        if (needsReload) {
            for (ServerPackData pack2 : packsToLoad) {
                if (pack2.activationStatus != ActivationStatus.ACTIVE) {
                    pack2.activationStatus = ActivationStatus.PENDING;
                }
            }
            for (ServerPackData pack3 : packsToUnload) {
                pack3.activationStatus = ActivationStatus.PENDING;
            }
            this.reloadConfig.scheduleReload(new PackReloadConfig.Callbacks(this) { // from class: net.minecraft.client.resources.server.ServerPackManager.1
                final /* synthetic */ ServerPackManager this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.client.resources.server.PackReloadConfig.Callbacks
                public void onSuccess() {
                    for (ServerPackData pack4 : packsToLoad) {
                        pack4.activationStatus = ActivationStatus.ACTIVE;
                        if (pack4.removalReason == null) {
                            this.this$0.packLoadFeedback.reportFinalResult(pack4.id, PackLoadFeedback.FinalResult.APPLIED);
                        }
                    }
                    for (ServerPackData pack5 : packsToUnload) {
                        pack5.activationStatus = ActivationStatus.INACTIVE;
                    }
                    this.this$0.registerForUpdate();
                }

                @Override // net.minecraft.client.resources.server.PackReloadConfig.Callbacks
                public void onFailure(final boolean isRecovery) {
                    if (!isRecovery) {
                        packsToLoad.clear();
                        for (ServerPackData pack4 : this.this$0.packs) {
                            switch (pack4.activationStatus.ordinal()) {
                                case 0:
                                    pack4.setRemovalReasonIfNotSet(RemovalReason.DISCARDED);
                                    break;
                                case 1:
                                    pack4.activationStatus = ActivationStatus.INACTIVE;
                                    pack4.setRemovalReasonIfNotSet(RemovalReason.ACTIVATION_FAILED);
                                    break;
                                case 2:
                                    packsToLoad.add(pack4);
                                    break;
                            }
                        }
                        this.this$0.registerForUpdate();
                        return;
                    }
                    for (ServerPackData pack5 : this.this$0.packs) {
                        if (pack5.activationStatus == ActivationStatus.PENDING) {
                            pack5.activationStatus = ActivationStatus.INACTIVE;
                        }
                    }
                }

                @Override // net.minecraft.client.resources.server.PackReloadConfig.Callbacks
                public List<PackReloadConfig.IdAndPath> packsToLoad() {
                    return packsToLoad.stream().map(pack4 -> {
                        return new PackReloadConfig.IdAndPath(pack4.id, pack4.path);
                    }).toList();
                }
            });
        }
    }
}
