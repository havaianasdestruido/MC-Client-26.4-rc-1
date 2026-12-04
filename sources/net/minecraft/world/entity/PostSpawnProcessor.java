package net.minecraft.world.entity;

import java.util.Objects;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/world/entity/PostSpawnProcessor.class */
public interface PostSpawnProcessor<T extends Entity> {
    void apply(T target);

    default PostSpawnProcessor<T> andThen(final PostSpawnProcessor<? super T> after) {
        Objects.requireNonNull(after);
        return t -> {
            apply(t);
            after.apply(t);
        };
    }

    static <T extends Entity> PostSpawnProcessor<T> nop() {
        return entity -> {
        };
    }
}
