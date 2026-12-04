package net.minecraft.core;

import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/core/DefaultedRegistry.class */
public interface DefaultedRegistry<T> extends Registry<T> {
    @Override // 
    Identifier getKey(T thing);

    @Override // 
    T getValue(Identifier key);

    @Override // 
    T byId(int id);

    Identifier getDefaultKey();
}
