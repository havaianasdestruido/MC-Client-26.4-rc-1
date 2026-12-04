package net.minecraft.server.dialog.input;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/server/dialog/input/InputControl.class */
public interface InputControl {
    public static final MapCodec<InputControl> MAP_CODEC = BuiltInRegistries.INPUT_CONTROL_TYPE.byNameCodec().dispatchMap((v0) -> {
        return v0.mapCodec();
    }, c -> {
        return c;
    });

    MapCodec<? extends InputControl> mapCodec();
}
