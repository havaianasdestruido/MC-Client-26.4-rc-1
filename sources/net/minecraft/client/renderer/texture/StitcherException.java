package net.minecraft.client.renderer.texture;

import java.util.Collection;
import java.util.Locale;
import net.minecraft.client.renderer.texture.Stitcher;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/StitcherException.class */
public class StitcherException extends RuntimeException {
    private final Collection<Stitcher.Entry> allSprites;

    public StitcherException(final Stitcher.Entry sprite, final Collection<Stitcher.Entry> allSprites) {
        super(String.format(Locale.ROOT, "Unable to fit: %s - size: %dx%d - Maybe try a lower resolution resourcepack?", sprite.name(), Integer.valueOf(sprite.width()), Integer.valueOf(sprite.height())));
        this.allSprites = allSprites;
    }

    public Collection<Stitcher.Entry> getAllSprites() {
        return this.allSprites;
    }
}
