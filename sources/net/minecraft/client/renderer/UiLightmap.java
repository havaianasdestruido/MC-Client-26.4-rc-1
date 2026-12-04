package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;

/* loaded from: client (1).jar:net/minecraft/client/renderer/UiLightmap.class */
public class UiLightmap implements AutoCloseable {
    private final GpuTextureView textureView;

    public UiLightmap() {
        GpuDevice device = RenderSystem.getDevice();
        GpuTexture texture = device.createTexture(() -> {
            return "UI Lightmap";
        }, 5, GpuFormat.RGBA8_UNORM, 1, 1, 1, 1);
        this.textureView = device.createTextureView(texture);
        NativeImage pixels = new NativeImage(1, 1, false);
        try {
            pixels.setPixel(0, 0, -1);
            pixels.writeToGpuTexture(device.createCommandEncoder(), texture);
            pixels.close();
            texture.close();
        } catch (Throwable th) {
            try {
                pixels.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public GpuTextureView getTextureView() {
        return this.textureView;
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        this.textureView.close();
    }
}
