package net.minecraft.world.level.levelgen.densityfunction;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/densityfunction/TilingMode.class */
public enum TilingMode implements StringRepresentable {
    CLAMP_TO_EDGE("clamp_to_edge"),
    REPEAT("repeat"),
    MIRRORED_REPEAT("mirrored_repeat");
    
    public static final Codec<TilingMode> CODEC = StringRepresentable.fromEnum(TilingMode::values);
    private final String name;

    TilingMode(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
