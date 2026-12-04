package net.minecraft.world.level;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/level/WorldGenLevel.class */
public interface WorldGenLevel extends ServerLevelAccessor {
    long getSeed();

    default boolean ensureCanWrite(final BlockPos pos) {
        return true;
    }

    default void setCurrentlyGenerating(final Supplier<String> currentlyGenerating) {
    }
}
