package net.minecraft.client.renderer.texture;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/client/renderer/texture/MipmapStrategy.class */
public enum MipmapStrategy implements StringRepresentable {
    AUTO("auto"),
    MEAN("mean"),
    CUTOUT("cutout"),
    STRICT_CUTOUT("strict_cutout"),
    DARK_CUTOUT("dark_cutout");
    
    public static final Codec<MipmapStrategy> CODEC = StringRepresentable.fromValues(MipmapStrategy::values);
    private final String name;

    MipmapStrategy(final String name) {
        this.name = name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }
}
