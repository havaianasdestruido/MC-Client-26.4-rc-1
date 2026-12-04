package com.mojang.renderpearl.backend.opengl;

import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.api.device.GpuBackend;
import com.mojang.renderpearl.api.device.GpuDebugOptions;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.frontend.FrontendGpuDevice;
import java.nio.ByteBuffer;
import java.util.Objects;
import org.lwjgl.opengl.GL;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlBackend.class */
public class GlBackend implements GpuBackend {
    private static final int VERSION_MAJOR = 3;
    private static final int VERSION_MINOR = 3;
    private boolean libraryLoaded;
    private BackendCreationException libraryLoadFailure;

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public String getName() {
        return "OpenGL";
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public void loadLibrary() throws BackendCreationException {
        if (this.libraryLoaded) {
            return;
        }
        if (this.libraryLoadFailure != null) {
            throw this.libraryLoadFailure;
        }
        if (!SDLVideo.SDL_GL_LoadLibrary((ByteBuffer) null)) {
            this.libraryLoadFailure = new BackendCreationException("OpenGL is not supported: " + ((String) Objects.requireNonNullElse(SDLError.SDL_GetError(), "<no error>")), BackendCreationException.Reason.OPENGL_MISSING);
            throw this.libraryLoadFailure;
        }
        GL.destroy();
        GL.create(SDLVideo::SDL_GL_GetProcAddress);
        if (GL.getFunctionProvider().getFunctionAddress("glGetError") != SDLVideo.SDL_GL_GetProcAddress("glGetError")) {
            this.libraryLoadFailure = new BackendCreationException("glGetError mismatch", BackendCreationException.Reason.OPENGL_MISSING);
            SDLVideo.SDL_GL_UnloadLibrary();
            throw this.libraryLoadFailure;
        }
        this.libraryLoaded = true;
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public void unloadLibrary() {
        if (!this.libraryLoaded) {
            return;
        }
        GL.destroy();
        SDLVideo.SDL_GL_UnloadLibrary();
        this.libraryLoaded = false;
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public long createWindow(final String title, final int width, final int height, final long flags) {
        SDLVideo.SDL_GL_SetAttribute(17, 3);
        SDLVideo.SDL_GL_SetAttribute(18, 3);
        SDLVideo.SDL_GL_SetAttribute(20, 1);
        SDLVideo.SDL_GL_SetAttribute(19, 2);
        SDLVideo.SDL_GL_SetAttribute(22, 1);
        return SDLVideo.SDL_CreateWindow(title, width, height, 2 | flags);
    }

    @Override // com.mojang.renderpearl.api.device.GpuBackend
    public GpuDevice createDevice(final String applicationName, final int applicationVersion, final GpuDebugOptions debugOptions) throws BackendCreationException {
        return new FrontendGpuDevice(new GlDevice(this, debugOptions), debugOptions);
    }
}
