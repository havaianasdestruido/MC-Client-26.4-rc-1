package net.minecraft.client.gui.font.providers;

import com.mojang.logging.LogUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/font/providers/FreeTypeUtil.class */
public class FreeTypeUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Object LIBRARY_LOCK = new Object();
    private static long library = 0;

    public static long getLibrary() {
        long j;
        synchronized (LIBRARY_LOCK) {
            if (library == 0) {
                MemoryStack stack = MemoryStack.stackPush();
                PointerBuffer libraryBuffer = stack.mallocPointer(1);
                assertError(FreeType.FT_Init_FreeType(libraryBuffer), "Initializing FreeType library");
                library = libraryBuffer.get();
                if (stack != null) {
                    stack.close();
                }
            }
            j = library;
        }
        return j;
    }

    public static void assertError(final int errorCode, final String type) {
        if (errorCode != 0) {
            throw new IllegalStateException("FreeType error: " + describeError(errorCode) + " (" + type + ")");
        }
    }

    public static boolean checkError(final int errorCode, final String type) {
        if (errorCode != 0) {
            LOGGER.error("FreeType error: {} ({})", describeError(errorCode), type);
            return true;
        }
        return false;
    }

    private static String describeError(final int code) {
        String string = FreeType.FT_Error_String(code);
        if (string != null) {
            return string;
        }
        return "Unrecognized error: 0x" + Integer.toHexString(code);
    }

    public static FT_Vector setVector(final FT_Vector vector, final float x, final float y) {
        long fixedPointX = Math.round(x * 64.0f);
        long fixedPointY = Math.round(y * 64.0f);
        return vector.set(fixedPointX, fixedPointY);
    }

    public static float x(final FT_Vector vector) {
        return ((float) vector.x()) / 64.0f;
    }

    public static void destroy() {
        synchronized (LIBRARY_LOCK) {
            if (library != 0) {
                FreeType.FT_Done_Library(library);
                library = 0L;
            }
        }
    }
}
