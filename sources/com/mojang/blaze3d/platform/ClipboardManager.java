package com.mojang.blaze3d.platform;

import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.StringDecomposer;
import org.lwjgl.sdl.SDLClipboard;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/ClipboardManager.class */
public class ClipboardManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    public String getClipboard() {
        String clipboard = SDLClipboard.SDL_GetClipboardText();
        if (clipboard == null) {
            LOGGER.error("Failed to read clipboard: {}", SDLError.SDL_GetError());
            return LocalTime.ROOT_LOCALE;
        }
        return StringDecomposer.filterBrokenSurrogates(clipboard);
    }

    public void setClipboard(final String contents) {
        Boolean result = setClipboardOnStack(contents);
        if (result == null) {
            result = Boolean.valueOf(setClipboardInMemory(contents));
        }
        if (!result.booleanValue()) {
            LOGGER.error("Failed to set clipboard: {}", SDLError.SDL_GetError());
        }
    }

    private static Boolean setClipboardOnStack(final String contents) {
        MemoryStack stack = MemoryStack.stackPush();
        try {
            try {
                ByteBuffer buffer = stack.UTF8(contents, true);
                Boolean valueOf = Boolean.valueOf(SDLClipboard.SDL_SetClipboardText(buffer));
                if (stack != null) {
                    stack.close();
                }
                return valueOf;
            } catch (OutOfMemoryError e) {
                if (stack != null) {
                    stack.close();
                }
                return null;
            }
        } catch (Throwable th) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    private static boolean setClipboardInMemory(final String contents) {
        ByteBuffer buffer = MemoryUtil.memUTF8(contents, true);
        try {
            return SDLClipboard.SDL_SetClipboardText(buffer);
        } finally {
            MemoryUtil.memFree(buffer);
        }
    }
}
