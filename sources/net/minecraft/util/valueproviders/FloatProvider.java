package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;

/* loaded from: client (1).jar:net/minecraft/util/valueproviders/FloatProvider.class */
public interface FloatProvider extends SampledFloat {
    float min();

    float max();

    MapCodec<? extends FloatProvider> codec();
}
