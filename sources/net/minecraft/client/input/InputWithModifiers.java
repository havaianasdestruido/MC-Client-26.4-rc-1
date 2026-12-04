package net.minecraft.client.input;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* loaded from: client (1).jar:net/minecraft/client/input/InputWithModifiers.class */
public interface InputWithModifiers {

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:net/minecraft/client/input/InputWithModifiers$Modifiers.class */
    public @interface Modifiers {
    }

    int input();

    int modifiers();

    default int shortcutKey() {
        return input();
    }

    default boolean isSelection() {
        return input() == 40 || input() == 44 || input() == 88;
    }

    default boolean isConfirmation() {
        return input() == 40 || input() == 88;
    }

    default boolean isEscape() {
        return input() == 41;
    }

    default boolean isLeft() {
        return input() == 80;
    }

    default boolean isRight() {
        return input() == 79;
    }

    default boolean isUp() {
        return input() == 82;
    }

    default boolean isDown() {
        return input() == 81;
    }

    default boolean isCycleFocus() {
        return input() == 43;
    }

    default boolean hasAltDown() {
        return (modifiers() & 768) != 0;
    }

    default boolean hasShiftDown() {
        return (modifiers() & 3) != 0;
    }

    default boolean hasControlDown() {
        return (modifiers() & 192) != 0;
    }

    default boolean hasControlDownWithQuirk() {
        return (modifiers() & InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER) != 0;
    }

    default boolean isSelectAll() {
        return shortcutKey() == 97 && hasControlDownWithQuirk() && !hasShiftDown() && !hasAltDown();
    }

    default boolean isCopy() {
        return shortcutKey() == 99 && hasControlDownWithQuirk() && !hasShiftDown() && !hasAltDown();
    }

    default boolean isPaste() {
        return shortcutKey() == 118 && hasControlDownWithQuirk() && !hasShiftDown() && !hasAltDown();
    }

    default boolean isCut() {
        return shortcutKey() == 120 && hasControlDownWithQuirk() && !hasShiftDown() && !hasAltDown();
    }
}
