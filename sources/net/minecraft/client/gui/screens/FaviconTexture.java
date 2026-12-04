package net.minecraft.client.gui.screens;

import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/FaviconTexture.class */
public class FaviconTexture implements AutoCloseable {
    private static final Identifier MISSING_LOCATION = Identifier.withDefaultNamespace("textures/misc/unknown_server.png");
    private static final int WIDTH = 64;
    private static final int HEIGHT = 64;
    private final TextureManager textureManager;
    private final Identifier textureLocation;
    private TextureResources texture;
    private boolean uploaded;
    private boolean closed;

    private FaviconTexture(final TextureManager textureManager, final Identifier textureLocation) {
        this.textureManager = textureManager;
        this.textureLocation = textureLocation;
    }

    public static FaviconTexture forWorld(final TextureManager textureManager, final String levelId) {
        return new FaviconTexture(textureManager, Identifier.withDefaultNamespace("worlds/" + Util.sanitizeName(levelId, Identifier::validPathChar) + "/" + String.valueOf(Hashing.sha1().hashUnencodedChars(levelId)) + "/icon"));
    }

    public static FaviconTexture forServer(final TextureManager textureManager, final String address) {
        return new FaviconTexture(textureManager, Identifier.withDefaultNamespace("servers/" + String.valueOf(Hashing.sha1().hashUnencodedChars(address)) + "/icon"));
    }

    public void upload(final NativeImage image) {
        try {
            if (image.getWidth() != 64 || image.getHeight() != 64) {
                throw new IllegalArgumentException("Icon must be 64x64, but was " + image.getWidth() + "x" + image.getHeight());
            }
            checkOpen();
            if (this.texture != null) {
                this.texture.close();
            }
            this.texture = TextureResources.from2dImage(() -> {
                return "Favicon " + String.valueOf(this.textureLocation);
            }, image);
            this.textureManager.registerProvider(this.textureLocation, new ExternalTextureProvider(this.texture));
            this.uploaded = true;
            if (image != null) {
                image.close();
            }
        } catch (Throwable t) {
            clear();
            throw t;
        }
    }

    public void clear() {
        checkOpen();
        if (this.texture != null) {
            this.textureManager.release(this.textureLocation);
            this.texture.close();
            this.texture = null;
        }
    }

    public Identifier textureLocation() {
        if (this.uploaded) {
            return this.textureLocation;
        }
        return MISSING_LOCATION;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        clear();
        this.closed = true;
    }

    public boolean isClosed() {
        return this.closed;
    }

    private void checkOpen() {
        if (this.closed) {
            throw new IllegalStateException("Icon already closed");
        }
    }
}
