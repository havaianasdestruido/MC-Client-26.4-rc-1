package net.minecraft.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;

/* loaded from: client (1).jar:net/minecraft/client/TextureFilteringMethod.class */
public enum TextureFilteringMethod {
    NONE(0, "options.textureFiltering.none"),
    RGSS(1, "options.textureFiltering.rgss"),
    ANISOTROPIC(2, "options.textureFiltering.anisotropic");
    
    private static final IntFunction<TextureFilteringMethod> BY_ID = ByIdMap.continuous(p -> {
        return p.id;
    }, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    public static final Codec<TextureFilteringMethod> LEGACY_CODEC;
    private final int id;
    private final Component caption;

    static {
        PrimitiveCodec primitiveCodec = Codec.INT;
        IntFunction<TextureFilteringMethod> intFunction = BY_ID;
        Objects.requireNonNull(intFunction);
        LEGACY_CODEC = primitiveCodec.xmap((v1) -> {
            return r1.apply(v1);
        }, p -> {
            return Integer.valueOf(p.id);
        });
    }

    TextureFilteringMethod(final int id, final String key) {
        this.id = id;
        this.caption = Component.translatable(key);
    }

    public Component caption() {
        return this.caption;
    }
}
