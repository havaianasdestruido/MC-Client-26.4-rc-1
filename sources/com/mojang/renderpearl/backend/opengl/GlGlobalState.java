package com.mojang.renderpearl.backend.opengl;

import org.lwjgl.sdl.SDLVideo;

/* loaded from: client (1).jar:com/mojang/renderpearl/backend/opengl/GlGlobalState.class */
class GlGlobalState {
    private static long currentWindow = 0;
    private static long currentContext = 0;

    GlGlobalState() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean isWindowCurrent(final long window) {
        return window == currentWindow;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean isContextCurrent(final long context) {
        return context == currentContext;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void makeCurrent(final long window, final long context) {
        if (currentWindow == window && currentContext == context) {
            return;
        }
        currentWindow = window;
        currentContext = context;
        SDLVideo.SDL_GL_MakeCurrent(window, context);
    }
}
