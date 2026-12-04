package net.minecraft.client.gui.screens.dialog.input;

import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.input.InputControl;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandler.class */
public interface InputControlHandler<T extends InputControl> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/dialog/input/InputControlHandler$Output.class */
    public interface Output {
        void accept(LayoutElement element, Action.ValueGetter valueGetter);
    }

    void addControl(T input, Screen screen, Output output);
}
