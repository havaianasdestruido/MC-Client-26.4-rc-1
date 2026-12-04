package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FileUtil;
import net.minecraft.util.Util;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/SkinTextureDownloader.class */
public class SkinTextureDownloader implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SKIN_WIDTH = 64;
    private static final int SKIN_HEIGHT = 64;
    private static final int LEGACY_SKIN_HEIGHT = 32;
    private final Proxy proxy;
    private final TextureManager textureManager;
    private final Executor mainThreadExecutor;
    private final Map<Identifier, TextureResources> textures = new HashMap();

    public SkinTextureDownloader(final Proxy proxy, final TextureManager textureManager, final Executor mainThreadExecutor) {
        this.proxy = proxy;
        this.textureManager = textureManager;
        this.mainThreadExecutor = mainThreadExecutor;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.textures.forEach(location, resources -> {
            this.textureManager.release(location);
            resources.close();
        });
    }

    public CompletableFuture<ClientAsset.Texture> downloadAndRegisterSkin(final Identifier textureId, final Path localCopy, final String url, final boolean processLegacySkin) {
        ClientAsset.DownloadedTexture texture = new ClientAsset.DownloadedTexture(textureId, url);
        return CompletableFuture.supplyAsync(() -> {
            try {
                NativeImage loadedSkin = downloadSkin(localCopy, texture.url());
                return processLegacySkin ? processLegacySkin(loadedSkin, texture.url()) : loadedSkin;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, Util.nonCriticalIoPool().forName("downloadTexture")).thenCompose(fixedSkin -> {
            return registerTextureInManager(texture, fixedSkin);
        });
    }

    private NativeImage downloadSkin(final Path localCopy, final String url) throws IOException {
        if (Files.isRegularFile(localCopy, new LinkOption[0])) {
            LOGGER.debug("Loading HTTP texture from local cache ({})", localCopy);
            InputStream inputStream = Files.newInputStream(localCopy, new OpenOption[0]);
            try {
                NativeImage read = NativeImage.read(inputStream);
                if (inputStream != null) {
                    inputStream.close();
                }
                return read;
            } catch (Throwable th) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        HttpURLConnection connection = null;
        LOGGER.debug("Downloading HTTP texture from {} to {}", url, localCopy);
        URI uri = URI.create(url);
        try {
            connection = (HttpURLConnection) uri.toURL().openConnection(this.proxy);
            connection.setDoInput(true);
            connection.setDoOutput(false);
            connection.connect();
            int responseCode = connection.getResponseCode();
            if (responseCode / 100 != 2) {
                throw new IOException("Failed to open " + String.valueOf(uri) + ", HTTP error code: " + responseCode);
            }
            byte[] imageContents = connection.getInputStream().readAllBytes();
            try {
                FileUtil.createDirectoriesSafe(localCopy.getParent());
                Files.write(localCopy, imageContents, new OpenOption[0]);
            } catch (IOException e) {
                LOGGER.warn("Failed to cache texture {} in {}", url, localCopy);
            }
            NativeImage read2 = NativeImage.read(imageContents);
            if (connection != null) {
                connection.disconnect();
            }
            return read2;
        } catch (Throwable th3) {
            if (connection != null) {
                connection.disconnect();
            }
            throw th3;
        }
    }

    private CompletableFuture<ClientAsset.Texture> registerTextureInManager(final ClientAsset.Texture textureId, final NativeImage contents) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Identifier texturePath = textureId.texturePath();
                Objects.requireNonNull(texturePath);
                TextureResources texture = TextureResources.from2dImage(this::toString, contents);
                this.textureManager.registerProvider(textureId.texturePath(), new ExternalTextureProvider(texture));
                TextureResources old = this.textures.put(textureId.texturePath(), texture);
                if (old != null) {
                    old.close();
                }
                if (contents != null) {
                    contents.close();
                }
                return textureId;
            } catch (Throwable t$) {
                if (contents != null) {
                    try {
                        contents.close();
                    } catch (Throwable x2) {
                        t$.addSuppressed(x2);
                    }
                }
                throw t$;
            }
        }, this.mainThreadExecutor);
    }

    private static NativeImage processLegacySkin(NativeImage image, final String url) {
        int height = image.getHeight();
        int width = image.getWidth();
        if (width != 64 || (height != 32 && height != 64)) {
            image.close();
            throw new IllegalStateException("Discarding incorrectly sized (" + width + "x" + height + ") skin texture from " + url);
        }
        boolean isLegacy = height == 32;
        if (isLegacy) {
            NativeImage newImage = new NativeImage(64, 64, true);
            newImage.copyFrom(image);
            image.close();
            image = newImage;
            image.fillRect(0, 32, 64, 32, 0);
            image.copyRect(4, 16, 16, 32, 4, 4, true, false);
            image.copyRect(8, 16, 16, 32, 4, 4, true, false);
            image.copyRect(0, 20, 24, 32, 4, 12, true, false);
            image.copyRect(4, 20, 16, 32, 4, 12, true, false);
            image.copyRect(8, 20, 8, 32, 4, 12, true, false);
            image.copyRect(12, 20, 16, 32, 4, 12, true, false);
            image.copyRect(44, 16, -8, 32, 4, 4, true, false);
            image.copyRect(48, 16, -8, 32, 4, 4, true, false);
            image.copyRect(40, 20, 0, 32, 4, 12, true, false);
            image.copyRect(44, 20, -8, 32, 4, 12, true, false);
            image.copyRect(48, 20, -16, 32, 4, 12, true, false);
            image.copyRect(52, 20, -8, 32, 4, 12, true, false);
        }
        setNoAlpha(image, 0, 0, 32, 16);
        if (isLegacy) {
            doNotchTransparencyHack(image, 32, 0, 64, 32);
        }
        setNoAlpha(image, 0, 16, 64, 32);
        setNoAlpha(image, 16, 48, 48, 64);
        return image;
    }

    private static void doNotchTransparencyHack(final NativeImage image, final int x0, final int y0, final int x1, final int y1) {
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                int pix = image.getPixel(x, y);
                if (ARGB.alpha(pix) < 128) {
                    return;
                }
            }
        }
        for (int x2 = x0; x2 < x1; x2++) {
            for (int y2 = y0; y2 < y1; y2++) {
                image.setPixel(x2, y2, image.getPixel(x2, y2) & 16777215);
            }
        }
    }

    private static void setNoAlpha(final NativeImage image, final int x0, final int y0, final int x1, final int y1) {
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                image.setPixel(x, y, ARGB.opaque(image.getPixel(x, y)));
            }
        }
    }
}
