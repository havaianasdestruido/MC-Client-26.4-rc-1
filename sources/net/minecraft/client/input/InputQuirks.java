package net.minecraft.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.minecraft.util.Util;
import org.lwjgl.sdl.SDLKeyboard;

/* loaded from: client (1).jar:net/minecraft/client/input/InputQuirks.class */
public class InputQuirks {
    private static final Util.OS PLATFORM = Util.getPlatform();
    private static final boolean ON_WINDOWS;
    private static final boolean ON_OSX;
    public static final boolean REPLACE_CTRL_KEY_WITH_CMD_KEY;
    public static final int EDIT_SHORTCUT_KEY_MODIFIER;
    public static final boolean EMULATE_RIGHT_CLICK_WITH_CTRL_KEY;
    public static final boolean RESTORE_KEY_STATE_AFTER_MOUSE_GRAB;
    private static final Map<String, String> KEYBOARD_DISPLAY_OVERRIDES;

    static {
        Map<String, String> of;
        ON_WINDOWS = PLATFORM == Util.OS.WINDOWS;
        ON_OSX = PLATFORM == Util.OS.OSX;
        REPLACE_CTRL_KEY_WITH_CMD_KEY = ON_OSX;
        EDIT_SHORTCUT_KEY_MODIFIER = REPLACE_CTRL_KEY_WITH_CMD_KEY ? InputConstants.MOD_SUPER : 192;
        EMULATE_RIGHT_CLICK_WITH_CTRL_KEY = ON_OSX;
        RESTORE_KEY_STATE_AFTER_MOUSE_GRAB = !ON_OSX;
        switch (PLATFORM) {
            case OSX:
                of = Map.of("key.keyboard.left.alt", "key.keyboard.left.option", "key.keyboard.right.alt", "key.keyboard.right.option", "key.keyboard.left.win", "key.keyboard.left.command", "key.keyboard.right.win", "key.keyboard.right.command");
                break;
            case WINDOWS:
                of = Map.of("key.keyboard.left.win", "key.keyboard.left.windows", "key.keyboard.right.win", "key.keyboard.right.windows");
                break;
            case LINUX:
                of = Map.of("key.keyboard.left.win", "key.keyboard.left.meta", "key.keyboard.right.win", "key.keyboard.right.meta");
                break;
            default:
                of = Map.of();
                break;
        }
        KEYBOARD_DISPLAY_OVERRIDES = of;
    }

    public static boolean isQuitShortcutDown() {
        int modifiers = SDLKeyboard.SDL_GetModState();
        return ON_OSX ? (modifiers & InputConstants.MOD_SUPER) != 0 && InputConstants.isKeyDown(20) : (modifiers & 768) != 0 && InputConstants.isKeyDown(61);
    }

    public static String keyboardTranslationKey(final String name) {
        return KEYBOARD_DISPLAY_OVERRIDES.getOrDefault(name, name);
    }
}
