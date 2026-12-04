package net.minecraft.world.level.block;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/world/level/block/Group.class */
public interface Group<T> {
    List<T> asList();

    void forEach(final Consumer<T> consumer);

    <U> Group<U> map(final Function<T, U> mapper);
}
