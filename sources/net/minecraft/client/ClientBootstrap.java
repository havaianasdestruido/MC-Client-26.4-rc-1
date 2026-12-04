package net.minecraft.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.dialog.DialogScreens;
import net.minecraft.client.gui.screens.dialog.body.DialogBodyHandlers;
import net.minecraft.client.gui.screens.dialog.input.InputControlHandlers;

/* loaded from: client (1).jar:net/minecraft/client/ClientBootstrap.class */
public class ClientBootstrap {
    private static volatile boolean isBootstrapped;

    public static void bootstrap() {
        if (isBootstrapped) {
            return;
        }
        isBootstrapped = true;
        DialogScreens.bootstrap();
        InputControlHandlers.bootstrap();
        DialogBodyHandlers.bootstrap();
        BuiltInClientRegistries.bootStrap();
    }
}
