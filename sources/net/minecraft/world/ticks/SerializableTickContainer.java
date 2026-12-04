package net.minecraft.world.ticks;

import java.util.List;

/* loaded from: client (1).jar:net/minecraft/world/ticks/SerializableTickContainer.class */
public interface SerializableTickContainer<T> {
    List<SavedTick<T>> pack(long currentTick);
}
