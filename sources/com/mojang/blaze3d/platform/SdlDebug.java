package com.mojang.blaze3d.platform;

import com.mojang.logging.LogUtils;
import java.util.HexFormat;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import org.lwjgl.sdl.SDLLog;
import org.lwjgl.sdl.SDL_LogOutputFunction;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/blaze3d/platform/SdlDebug.class */
public class SdlDebug {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final HexFormat HEX_FORMAT = HexFormat.of().withUpperCase();
    private static final SDL_LogOutputFunction CALLBACK = SDL_LogOutputFunction.create(SdlDebug::onLogMessage);

    private SdlDebug() {
    }

    public static void init() {
        SDLLog.SDL_SetLogOutputFunction(CALLBACK, 0L);
        SDLLog.SDL_SetLogPriorities(LOGGER.isDebugEnabled() ? 3 : 4);
    }

    private static String printUnknownToken(final int token) {
        return "Unknown (0x" + HEX_FORMAT.toHexDigits(token) + ")";
    }

    private static String categoryToString(final int category) {
        switch (category) {
            case 0:
                return "APPLICATION";
            case 1:
                return "ERROR";
            case 2:
                return "ASSERT";
            case 3:
                return "SYSTEM";
            case 4:
                return "AUDIO";
            case 5:
                return "VIDEO";
            case 6:
                return "RENDER";
            case 7:
                return "INPUT";
            case 8:
                return "TEST";
            case 9:
                return "GPU";
            default:
                return printUnknownToken(category);
        }
    }

    private static void onLogMessage(final long userData, final int category, final int priority, final long message) {
        String text = message == 0 ? LocalTime.ROOT_LOCALE : MemoryUtil.memUTF8(message);
        String categoryName = categoryToString(category);
        switch (priority) {
            case 2:
            case 3:
                LOGGER.debug("SDL [{}]: {}", categoryName, text);
                return;
            case 4:
                LOGGER.info("SDL [{}]: {}", categoryName, text);
                return;
            case 5:
                LOGGER.warn("SDL [{}]: {}", categoryName, text);
                return;
            default:
                LOGGER.error("SDL [{}]: {}", categoryName, text);
                return;
        }
    }
}
