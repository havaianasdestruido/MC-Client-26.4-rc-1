package net.minecraft.client.resources.server;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.Unit;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.resources.server.DownloadQueue;
import net.minecraft.client.resources.server.PackLoadFeedback;
import net.minecraft.client.resources.server.PackReloadConfig;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.util.HttpUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/resources/server/DownloadedPackSource.class */
public class DownloadedPackSource implements AutoCloseable {
    private static final Component SERVER_NAME = Component.translatable("resourcePack.server.name");
    private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final RepositorySource EMPTY_SOURCE = result -> {
    };
    private static final PackSelectionConfig DOWNLOADED_PACK_SELECTION = new PackSelectionConfig(true, Pack.Position.TOP, true);
    private static final PackLoadFeedback LOG_ONLY_FEEDBACK = new PackLoadFeedback() { // from class: net.minecraft.client.resources.server.DownloadedPackSource.1
        @Override // net.minecraft.client.resources.server.PackLoadFeedback
        public void reportUpdate(final UUID id, final PackLoadFeedback.Update update) {
            DownloadedPackSource.LOGGER.debug("Downloaded pack {} changed state to {}", id, update);
        }

        @Override // net.minecraft.client.resources.server.PackLoadFeedback
        public void reportFinalResult(final UUID id, final PackLoadFeedback.FinalResult result) {
            DownloadedPackSource.LOGGER.debug("Downloaded pack {} finished with state {}", id, result);
        }
    };
    private final Minecraft minecraft;
    private PackReloadConfig.Callbacks pendingReload;
    private final ServerPackManager manager;
    private final DownloadQueue downloadQueue;
    private int packIdSerialNumber;
    private RepositorySource packSource = EMPTY_SOURCE;
    private PackSource packType = PackSource.SERVER;
    private PackLoadFeedback packFeedback = LOG_ONLY_FEEDBACK;

    public DownloadedPackSource(final Minecraft minecraft, final Path packCache, final GameConfig.UserData user) {
        this.minecraft = minecraft;
        try {
            this.downloadQueue = new DownloadQueue(packCache);
            Objects.requireNonNull(minecraft);
            Executor executor = this::schedule;
            this.manager = new ServerPackManager(createDownloader(this.downloadQueue, executor, user.user, user.proxy), new PackLoadFeedback(this) { // from class: net.minecraft.client.resources.server.DownloadedPackSource.2
                final /* synthetic */ DownloadedPackSource this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.client.resources.server.PackLoadFeedback
                public void reportUpdate(final UUID id, final PackLoadFeedback.Update result) {
                    this.this$0.packFeedback.reportUpdate(id, result);
                }

                @Override // net.minecraft.client.resources.server.PackLoadFeedback
                public void reportFinalResult(final UUID id, final PackLoadFeedback.FinalResult result) {
                    this.this$0.packFeedback.reportFinalResult(id, result);
                }
            }, createReloadConfig(), createUpdateScheduler(executor), ServerPackManager.PackPromptStatus.PENDING);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to open download queue in directory " + String.valueOf(packCache), e);
        }
    }

    private HttpUtil.DownloadProgressListener createDownloadNotifier(final int totalCount) {
        return new HttpUtil.DownloadProgressListener(this) { // from class: net.minecraft.client.resources.server.DownloadedPackSource.3
            private final SystemToast.SystemToastId toastId;
            private Component title;
            private Component message;
            private int count;
            private int failCount;
            private OptionalLong totalBytes;
            final /* synthetic */ DownloadedPackSource this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
                this.toastId = new SystemToast.SystemToastId();
                this.title = Component.empty();
                this.message = null;
                this.totalBytes = OptionalLong.empty();
            }

            private void updateToast() {
                this.this$0.minecraft.execute(() -> {
                    SystemToast.addOrUpdate(this.this$0.minecraft.gui.toastManager(), this.toastId, this.title, this.message);
                });
            }

            private void updateProgress(final long bytesSoFar) {
                if (this.totalBytes.isPresent()) {
                    this.message = Component.translatable("download.pack.progress.percent", Long.valueOf((bytesSoFar * 100) / this.totalBytes.getAsLong()));
                } else {
                    this.message = Component.translatable("download.pack.progress.bytes", Unit.humanReadable(bytesSoFar));
                }
                updateToast();
            }

            @Override // net.minecraft.util.HttpUtil.DownloadProgressListener
            public void requestStart() {
                this.count++;
                this.title = Component.translatable("download.pack.title", Integer.valueOf(this.count), Integer.valueOf(totalCount));
                updateToast();
                DownloadedPackSource.LOGGER.debug("Starting pack {}/{} download", Integer.valueOf(this.count), Integer.valueOf(totalCount));
            }

            @Override // net.minecraft.util.HttpUtil.DownloadProgressListener
            public void downloadStart(final OptionalLong sizeBytes) {
                DownloadedPackSource.LOGGER.debug("File size = {} bytes", sizeBytes);
                this.totalBytes = sizeBytes;
                updateProgress(0L);
            }

            @Override // net.minecraft.util.HttpUtil.DownloadProgressListener
            public void downloadedBytes(final long bytesSoFar) {
                DownloadedPackSource.LOGGER.debug("Progress for pack {}: {} bytes", Integer.valueOf(this.count), Long.valueOf(bytesSoFar));
                updateProgress(bytesSoFar);
            }

            @Override // net.minecraft.util.HttpUtil.DownloadProgressListener
            public void requestFinished(final boolean success) {
                if (!success) {
                    DownloadedPackSource.LOGGER.info("Pack {} failed to download", Integer.valueOf(this.count));
                    this.failCount++;
                } else {
                    DownloadedPackSource.LOGGER.debug("Download ended for pack {}", Integer.valueOf(this.count));
                }
                if (this.count == totalCount) {
                    if (this.failCount > 0) {
                        this.title = Component.translatable("download.pack.failed", Integer.valueOf(this.failCount), Integer.valueOf(totalCount));
                        this.message = null;
                        updateToast();
                        return;
                    }
                    SystemToast.forceHide(this.this$0.minecraft.gui.toastManager(), this.toastId);
                }
            }
        };
    }

    private PackDownloader createDownloader(final DownloadQueue downloadQueue, final Executor mainThreadExecutor, final User user, final Proxy proxy) {
        return new PackDownloader(this) { // from class: net.minecraft.client.resources.server.DownloadedPackSource.4
            private static final int MAX_PACK_SIZE_BYTES = 262144000;
            private static final HashFunction CACHE_HASHING_FUNCTION = Hashing.sha1();
            final /* synthetic */ DownloadedPackSource this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            private Map<String, String> createDownloadHeaders() {
                WorldVersion version = SharedConstants.getCurrentVersion();
                return Map.of("X-Minecraft-Username", user.getName(), "X-Minecraft-UUID", UndashedUuid.toString(user.getProfileId()), "X-Minecraft-Version", version.name(), "X-Minecraft-Version-ID", version.id(), "X-Minecraft-Pack-Format", String.valueOf(version.packVersion(PackType.CLIENT_RESOURCES)), "User-Agent", "Minecraft Java/" + version.name());
            }

            @Override // net.minecraft.client.resources.server.PackDownloader
            public void download(final Map<UUID, DownloadQueue.DownloadRequest> requests, final Consumer<DownloadQueue.BatchResult> output) {
                downloadQueue.downloadBatch(new DownloadQueue.BatchConfig(CACHE_HASHING_FUNCTION, MAX_PACK_SIZE_BYTES, createDownloadHeaders(), proxy, this.this$0.createDownloadNotifier(requests.size())), requests).thenAcceptAsync((Consumer<? super DownloadQueue.BatchResult>) output, mainThreadExecutor);
            }
        };
    }

    private Runnable createUpdateScheduler(final Executor mainThreadExecutor) {
        return new Runnable(this) { // from class: net.minecraft.client.resources.server.DownloadedPackSource.5
            private boolean scheduledInMainExecutor;
            private boolean hasUpdates;
            final /* synthetic */ DownloadedPackSource this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Runnable
            public void run() {
                this.hasUpdates = true;
                if (!this.scheduledInMainExecutor) {
                    this.scheduledInMainExecutor = true;
                    mainThreadExecutor.execute(this::runAllUpdates);
                }
            }

            private void runAllUpdates() {
                while (this.hasUpdates) {
                    this.hasUpdates = false;
                    this.this$0.manager.tick();
                }
                this.scheduledInMainExecutor = false;
            }
        };
    }

    private PackReloadConfig createReloadConfig() {
        return this::startReload;
    }

    private List<Pack> loadRequestedPacks(final List<PackReloadConfig.IdAndPath> packsToLoad) {
        List<Pack> packs = new ArrayList<>(packsToLoad.size());
        for (PackReloadConfig.IdAndPath idAndPath : Lists.reverse(packsToLoad)) {
            Locale locale = Locale.ROOT;
            int i = this.packIdSerialNumber;
            this.packIdSerialNumber = i + 1;
            String name = String.format(locale, "server/%08X/%s", Integer.valueOf(i), idAndPath.id());
            Path path = idAndPath.path();
            PackLocationInfo packLocationInfo = new PackLocationInfo(name, SERVER_NAME, this.packType, Optional.empty());
            Pack.ResourcesSupplier resources = new FilePackResources.FileResourcesSupplier(path);
            PackFormat currentPackVersion = SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
            Pack.Metadata metadata = Pack.readPackMetadata(packLocationInfo, resources, currentPackVersion, PackType.CLIENT_RESOURCES);
            if (metadata == null) {
                LOGGER.warn("Invalid pack metadata in {}, ignoring all", path);
                return null;
            }
            packs.add(new Pack(packLocationInfo, resources, metadata, DOWNLOADED_PACK_SELECTION));
        }
        return packs;
    }

    public RepositorySource createRepositorySource() {
        return output -> {
            this.packSource.loadPacks(output);
        };
    }

    private static RepositorySource configureSource(final List<Pack> packs) {
        if (packs.isEmpty()) {
            return EMPTY_SOURCE;
        }
        Objects.requireNonNull(packs);
        return this::forEach;
    }

    private void startReload(final PackReloadConfig.Callbacks callbacks) {
        this.pendingReload = callbacks;
        List<PackReloadConfig.IdAndPath> normalPacks = callbacks.packsToLoad();
        List<Pack> packs = loadRequestedPacks(normalPacks);
        if (packs == null) {
            callbacks.onFailure(false);
            List<PackReloadConfig.IdAndPath> recoveryPacks = callbacks.packsToLoad();
            packs = loadRequestedPacks(recoveryPacks);
            if (packs == null) {
                LOGGER.warn("Double failure in loading server packs");
                packs = List.of();
            }
        }
        this.packSource = configureSource(packs);
        this.minecraft.reloadResourcePacks();
    }

    public void onRecovery() {
        if (this.pendingReload != null) {
            this.pendingReload.onFailure(false);
            List<Pack> packs = loadRequestedPacks(this.pendingReload.packsToLoad());
            if (packs == null) {
                LOGGER.warn("Double failure in loading server packs");
                packs = List.of();
            }
            this.packSource = configureSource(packs);
        }
    }

    public void onRecoveryFailure() {
        if (this.pendingReload != null) {
            this.pendingReload.onFailure(true);
            this.pendingReload = null;
            this.packSource = EMPTY_SOURCE;
        }
    }

    public void onReloadSuccess() {
        if (this.pendingReload != null) {
            this.pendingReload.onSuccess();
            this.pendingReload = null;
        }
    }

    private static HashCode tryParseSha1Hash(final String hash) {
        if (hash != null && SHA1.matcher(hash).matches()) {
            return HashCode.fromString(hash.toLowerCase(Locale.ROOT));
        }
        return null;
    }

    public void pushPack(final UUID id, final URL url, final String hash) {
        HashCode parsedHash = tryParseSha1Hash(hash);
        this.manager.pushPack(id, url, parsedHash);
    }

    public void pushLocalPack(final UUID id, final Path path) {
        this.manager.pushLocalPack(id, path);
    }

    public void popPack(final UUID id) {
        this.manager.popPack(id);
    }

    public void popAll() {
        this.manager.popAll();
    }

    private static PackLoadFeedback createPackResponseSender(final Connection connection) {
        return new PackLoadFeedback() { // from class: net.minecraft.client.resources.server.DownloadedPackSource.6
            @Override // net.minecraft.client.resources.server.PackLoadFeedback
            public void reportUpdate(final UUID id, final PackLoadFeedback.Update result) {
                ServerboundResourcePackPacket.Action action;
                DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", id, result);
                switch (AnonymousClass8.$SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$Update[result.ordinal()]) {
                    case 1:
                        action = ServerboundResourcePackPacket.Action.ACCEPTED;
                        break;
                    case 2:
                        action = ServerboundResourcePackPacket.Action.DOWNLOADED;
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                ServerboundResourcePackPacket.Action response = action;
                Connection.this.send(new ServerboundResourcePackPacket(id, response));
            }

            @Override // net.minecraft.client.resources.server.PackLoadFeedback
            public void reportFinalResult(final UUID id, final PackLoadFeedback.FinalResult result) {
                ServerboundResourcePackPacket.Action action;
                DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", id, result);
                switch (AnonymousClass8.$SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[result.ordinal()]) {
                    case 1:
                        action = ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED;
                        break;
                    case 2:
                        action = ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD;
                        break;
                    case 3:
                        action = ServerboundResourcePackPacket.Action.DECLINED;
                        break;
                    case 4:
                        action = ServerboundResourcePackPacket.Action.DISCARDED;
                        break;
                    case 5:
                        action = ServerboundResourcePackPacket.Action.FAILED_RELOAD;
                        break;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
                ServerboundResourcePackPacket.Action response = action;
                Connection.this.send(new ServerboundResourcePackPacket(id, response));
            }
        };
    }

    public void configureForServerControl(final Connection connection, final ServerPackManager.PackPromptStatus packPromptStatus) {
        this.packType = PackSource.SERVER;
        this.packFeedback = createPackResponseSender(connection);
        switch (packPromptStatus) {
            case ALLOWED:
                this.manager.allowServerPacks();
                return;
            case DECLINED:
                this.manager.rejectServerPacks();
                return;
            case PENDING:
                this.manager.resetPromptStatus();
                return;
            default:
                return;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.client.resources.server.DownloadedPackSource$8  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/client/resources/server/DownloadedPackSource$8.class */
    public static /* synthetic */ class AnonymousClass8 {
        static final /* synthetic */ int[] $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$Update;
        static final /* synthetic */ int[] $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult;

        static {
            try {
                $SwitchMap$net$minecraft$client$resources$server$ServerPackManager$PackPromptStatus[ServerPackManager.PackPromptStatus.ALLOWED.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$ServerPackManager$PackPromptStatus[ServerPackManager.PackPromptStatus.DECLINED.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$ServerPackManager$PackPromptStatus[ServerPackManager.PackPromptStatus.PENDING.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult = new int[PackLoadFeedback.FinalResult.values().length];
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[PackLoadFeedback.FinalResult.APPLIED.ordinal()] = 1;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[PackLoadFeedback.FinalResult.DOWNLOAD_FAILED.ordinal()] = 2;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[PackLoadFeedback.FinalResult.DECLINED.ordinal()] = 3;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[PackLoadFeedback.FinalResult.DISCARDED.ordinal()] = 4;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$FinalResult[PackLoadFeedback.FinalResult.ACTIVATION_FAILED.ordinal()] = 5;
            } catch (NoSuchFieldError e8) {
            }
            $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$Update = new int[PackLoadFeedback.Update.values().length];
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$Update[PackLoadFeedback.Update.ACCEPTED.ordinal()] = 1;
            } catch (NoSuchFieldError e9) {
            }
            try {
                $SwitchMap$net$minecraft$client$resources$server$PackLoadFeedback$Update[PackLoadFeedback.Update.DOWNLOADED.ordinal()] = 2;
            } catch (NoSuchFieldError e10) {
            }
        }
    }

    public void configureForLocalWorld() {
        this.packType = PackSource.WORLD;
        this.packFeedback = LOG_ONLY_FEEDBACK;
        this.manager.allowServerPacks();
    }

    public void allowServerPacks() {
        this.manager.allowServerPacks();
    }

    public void rejectServerPacks() {
        this.manager.rejectServerPacks();
    }

    public CompletableFuture<Void> waitForPackFeedback(final UUID packId) {
        final CompletableFuture<Void> result = new CompletableFuture<>();
        final PackLoadFeedback original = this.packFeedback;
        this.packFeedback = new PackLoadFeedback(this) { // from class: net.minecraft.client.resources.server.DownloadedPackSource.7
            final /* synthetic */ DownloadedPackSource this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.client.resources.server.PackLoadFeedback
            public void reportUpdate(final UUID id, final PackLoadFeedback.Update result2) {
                original.reportUpdate(id, result2);
            }

            @Override // net.minecraft.client.resources.server.PackLoadFeedback
            public void reportFinalResult(final UUID id, final PackLoadFeedback.FinalResult status) {
                if (packId.equals(id)) {
                    this.this$0.packFeedback = original;
                    if (status == PackLoadFeedback.FinalResult.APPLIED) {
                        result.complete(null);
                    } else {
                        result.completeExceptionally(new IllegalStateException("Failed to apply pack " + String.valueOf(id) + ", reason: " + String.valueOf(status)));
                    }
                }
                original.reportFinalResult(id, status);
            }
        };
        return result;
    }

    public void cleanupAfterDisconnect() {
        this.manager.popAll();
        this.packFeedback = LOG_ONLY_FEEDBACK;
        this.manager.resetPromptStatus();
    }

    @Override // java.lang.AutoCloseable
    public void close() throws IOException {
        this.downloadQueue.close();
    }
}
