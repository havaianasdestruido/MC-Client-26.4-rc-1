package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;

/* loaded from: client (1).jar:net/minecraft/world/level/ServerLevelAccessor.class */
public interface ServerLevelAccessor extends LevelAccessor {
    ServerLevel getLevel();

    DifficultyInstance getCurrentDifficultyAt(BlockPos pos);

    default void addFreshEntityWithPassengers(final Entity entity) {
        entity.getSelfAndPassengers().forEach(this::addFreshEntity);
    }
}
