package net.minecraft.server.dialog.input;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;

/* loaded from: client (1).jar:net/minecraft/server/dialog/input/InputControlTypes.class */
public class InputControlTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends InputControl>> registry) {
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("boolean"), BooleanInput.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("number_range"), NumberRangeInput.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace("single_option"), SingleOptionInput.MAP_CODEC);
        Registry.register((WritableRegistry) registry, Identifier.withDefaultNamespace(Display.TextDisplay.TAG_TEXT), TextInput.MAP_CODEC);
    }
}
