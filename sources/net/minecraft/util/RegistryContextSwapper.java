package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.HolderGetter;

/* loaded from: client (1).jar:net/minecraft/util/RegistryContextSwapper.class */
public interface RegistryContextSwapper {
    <T> DataResult<T> swapTo(Codec<T> codec, T value, HolderGetter.Provider newContext);
}
