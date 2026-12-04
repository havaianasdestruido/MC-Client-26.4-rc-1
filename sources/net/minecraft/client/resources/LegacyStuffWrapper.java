package net.minecraft.client.resources;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/* loaded from: client (1).jar:net/minecraft/client/resources/LegacyStuffWrapper.class */
public class LegacyStuffWrapper {
    @Deprecated
    public static int[] getPixels(final ResourceManager resourceManager, final Identifier location) throws IOException {
        InputStream resource = resourceManager.open(location);
        try {
            NativeImage image = NativeImage.read(resource);
            int[] makePixelArray = image.makePixelArray();
            if (image != null) {
                image.close();
            }
            if (resource != null) {
                resource.close();
            }
            return makePixelArray;
        } catch (Throwable th) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }
}
