package net.minecraft.client;

/* loaded from: client (1).jar:net/minecraft/client/InputType.class */
public enum InputType {
    NONE,
    MOUSE,
    KEYBOARD_ARROW,
    KEYBOARD_TAB,
    KEYBOARD_SELECTION;

    public boolean isMouse() {
        return this == MOUSE;
    }

    public boolean isKeyboard() {
        return this == KEYBOARD_ARROW || this == KEYBOARD_TAB || this == KEYBOARD_SELECTION;
    }
}
