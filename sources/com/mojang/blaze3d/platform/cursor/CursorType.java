package com.mojang.blaze3d.platform.cursor;

import org.lwjgl.sdl.SDLMouse;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/cursor/CursorType.class */
public class CursorType {
    public static final CursorType DEFAULT = new CursorType("default", 0);
    private final String name;
    private final long handle;

    private CursorType(final String name, final long handle) {
        this.name = name;
        this.handle = handle;
    }

    public void select() {
        long cursor = this.handle == 0 ? SDLMouse.SDL_GetDefaultCursor() : this.handle;
        SDLMouse.SDL_SetCursor(cursor);
    }

    public String toString() {
        return this.name;
    }

    public static CursorType createStandardCursor(final int shape, final String name, final CursorType fallback) {
        long handle = SDLMouse.SDL_CreateSystemCursor(shape);
        if (handle == 0) {
            return fallback;
        }
        return new CursorType(name, handle);
    }
}
