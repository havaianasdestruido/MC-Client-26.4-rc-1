package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import org.lwjgl.sdl.SDLVideo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlSurface.class */
public class GlSurface implements GpuSurfaceBackend {
    private static final Set<GpuSurface.PresentMode> SUPPORTED_PRESENT_MODES = EnumSet.of(GpuSurface.PresentMode.FIFO, GpuSurface.PresentMode.IMMEDIATE);
    private final GlDevice device;
    private final long windowHandle;
    private final BooleanSupplier isIconified;
    private int swapchainWidth;
    private int swapchainHeight;

    /* JADX INFO: Access modifiers changed from: package-private */
    public GlSurface(final GlDevice device, final long windowHandle, final BooleanSupplier isIconified) {
        this.device = device;
        this.windowHandle = windowHandle;
        this.isIconified = isIconified;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isDXGI() {
        return false;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void configure(final GpuSurface.Configuration config) throws SurfaceException {
        this.device.makeCurrent(this.windowHandle);
        SDLVideo.SDL_GL_SetSwapInterval(config.presentMode() == GpuSurface.PresentMode.FIFO ? 1 : 0);
        this.swapchainWidth = config.width();
        this.swapchainHeight = config.height();
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public boolean isSuboptimal() {
        return false;
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void acquireNextTexture() throws SurfaceException {
        if (this.isIconified.getAsBoolean()) {
            throw new SurfaceException("Cannot acquire minimized window");
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void blitFromTexture(final CommandEncoderBackend commandEncoder, final GpuTextureView textureView) {
        ((GlCommandEncoder) commandEncoder).presentTexture(this.windowHandle, textureView, this.swapchainWidth, this.swapchainHeight);
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public void present() {
        SDLVideo.SDL_GL_SwapWindow(this.windowHandle);
    }

    @Override // com.mojang.renderpearl.util.UncheckedAutoCloseable, java.lang.AutoCloseable
    public void close() {
        if (GlGlobalState.isWindowCurrent(this.windowHandle)) {
            this.device.makeCurrent(0L);
        }
    }

    @Override // com.mojang.renderpearl.backend.api.GpuSurfaceBackend
    public Collection<GpuSurface.PresentMode> supportedPresentModes() {
        return SUPPORTED_PRESENT_MODES;
    }
}
