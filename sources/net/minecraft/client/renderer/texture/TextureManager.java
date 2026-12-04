package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.renderpearl.util.UncheckedAutoCloseable;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureManager.class */
public class TextureManager implements PreparableReloadListener, UncheckedAutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Map<Identifier, Entry<?, ?>> byPath = new HashMap();
    private final ResourceManager resourceManager;
    private final TextureResources missingTexture;

    public TextureManager(final ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        NativeImage checkerboard = MissingTextureAtlasSprite.generateMissingImage();
        try {
            this.missingTexture = TextureResources.from2dImage(() -> {
                return "(intentionally-)Missing Texture";
            }, checkerboard);
            registerProvider(MissingTextureAtlasSprite.getLocation(), new ExternalTextureProvider(this.missingTexture));
            if (checkerboard != null) {
                checkerboard.close();
            }
        } catch (Throwable th) {
            if (checkerboard != null) {
                try {
                    checkerboard.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public <ResourcesType extends TextureProvider.IntermediaryResources, HandleType extends TextureHandle> void registerProvider(final Identifier location, final TextureProvider<ResourcesType, HandleType> provider) {
        Entry<?, ?> old = this.byPath.put(location, new Entry<>(location, provider, null));
        if (old != null) {
            safeClose(location, old);
        }
    }

    private void safeClose(final Identifier id, final Entry<?, ?> entry) {
        try {
            entry.close();
        } catch (Exception e) {
            LOGGER.warn("Failed to close texture {}", id, e);
        }
    }

    public TextureHandle getTexture(final Identifier location) {
        Entry<?, ?> entry = this.byPath.computeIfAbsent(location, loc -> {
            return new Entry(loc, TextureProvider2d.INSTANCE, null);
        });
        if (((Entry) entry).current == 0) {
            entry.loadCurrentTexture(this.resourceManager);
        }
        return ((Entry) entry).current;
    }

    public void release(final Identifier location) {
        Entry<?, ?> entry = this.byPath.remove(location);
        if (entry != null) {
            safeClose(location, entry);
        }
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        this.byPath.forEach(identifier, entry -> {
            entry.close();
        });
        this.byPath.clear();
        this.missingTexture.close();
    }

    @Override // net.minecraft.server.packs.resources.PreparableReloadListener
    public CompletableFuture<Void> reload(final PreparableReloadListener.SharedState currentReload, final Executor taskExecutor, final PreparableReloadListener.PreparationBarrier preparationBarrier, final Executor reloadExecutor) {
        ResourceManager manager = currentReload.resourceManager();
        Map<Entry<?, ?>, CompletableFuture<?>> reloads = new HashMap<>();
        this.byPath.forEach(identifier, entry -> {
            reloads.put(entry, entry.scheduleLoad(manager, taskExecutor));
        });
        CompletableFuture<Void> allOf = CompletableFuture.allOf((CompletableFuture[]) reloads.values().toArray(x$0 -> {
            return new CompletableFuture[x$0];
        }));
        Objects.requireNonNull(preparationBarrier);
        return allOf.thenCompose((v1) -> {
            return r1.wait(v1);
        }).thenAcceptAsync((Consumer<? super U>) r4 -> {
            reloads.forEach(entry2, reload -> {
                if (entry2.pendingReload == reload) {
                    entry2.finishReload();
                }
            });
        }, reloadExecutor).whenCompleteAsync(r42, th -> {
            reloads.forEach((v0, v1) -> {
                v0.discardPendingReload(v1);
            });
        }, reloadExecutor);
    }

    public void dumpTextures(final Path targetDir) {
        try {
            Files.createDirectories(targetDir, new FileAttribute[0]);
            this.byPath.forEach(location, entry -> {
                try {
                    entry.dumpContents(targetDir);
                } catch (Exception e) {
                    LOGGER.error("Failed to dump texture {}", location, e);
                }
            });
        } catch (IOException e) {
            LOGGER.error("Failed to create directory {}", targetDir, e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/texture/TextureManager$Entry.class */
    public static class Entry<ResourcesType extends TextureProvider.IntermediaryResources, HandleType extends TextureHandle> implements UncheckedAutoCloseable {
        private final Identifier identifier;
        private final TextureProvider<ResourcesType, HandleType> provider;
        private HandleType current;
        private CompletableFuture<ResourcesType> pendingReload;

        public Entry(final Identifier identifier, final TextureProvider<ResourcesType, HandleType> provider, final HandleType current) {
            this.identifier = identifier;
            this.provider = provider;
            this.current = current;
        }

        protected void loadCurrentTexture(final ResourceManager resourceManager) {
            try {
                ResourcesType content = loadContentsSafe(resourceManager);
                this.current = this.provider.createTexture(content, this.identifier);
                if (content != null) {
                    content.close();
                }
            } catch (Throwable t) {
                CrashReport report = CrashReport.forThrowable(t, "Uploading texture");
                CrashReportCategory category = report.addCategory("Uploaded texture");
                category.setDetail("Texture id", this.identifier);
                throw new ReportedException(report);
            }
        }

        private ResourcesType loadContentsSafe(final ResourceManager resourceManager) {
            try {
                return loadContents(resourceManager);
            } catch (Exception e) {
                TextureManager.LOGGER.error("Failed to load texture {}", this.identifier, e);
                return this.provider.missingState();
            }
        }

        private ResourcesType loadContents(final ResourceManager resourceManager) throws IOException {
            try {
                return this.provider.prepareState(resourceManager, this.identifier);
            } catch (FileNotFoundException e) {
                return this.provider.missingState();
            }
        }

        private CompletableFuture<ResourcesType> scheduleLoad(final ResourceManager resourceManager, final Executor executor) {
            discardPendingReload(this.pendingReload);
            this.pendingReload = CompletableFuture.supplyAsync(() -> {
                try {
                    return loadContents(resourceManager);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }, executor);
            return this.pendingReload;
        }

        private void discardPendingReload(final CompletableFuture<?> expectedReload) {
            if (this.pendingReload != null && this.pendingReload == expectedReload) {
                this.pendingReload.thenAccept((v0) -> {
                    v0.close();
                });
                this.pendingReload = null;
            }
        }

        private void finishReload() {
            if (this.pendingReload != null) {
                try {
                    ResourcesType state = this.pendingReload.join();
                    if (this.current != null) {
                        this.provider.releaseTexture(this.current);
                    }
                    this.current = this.provider.createTexture(state, this.identifier);
                    if (state != null) {
                        state.close();
                    }
                } finally {
                    this.pendingReload = null;
                }
            }
        }

        @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
        public void close() {
            discardPendingReload(this.pendingReload);
            if (this.current != null) {
                this.provider.releaseTexture(this.current);
            }
        }

        public void dumpContents(final Path outputDirectory) {
            if (this.current != null) {
                this.provider.dumpContents(this.identifier, outputDirectory, this.current);
            }
        }
    }
}
