package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/TickingBlockEntity.class */
public interface TickingBlockEntity {
    void tick();

    boolean isRemoved();

    BlockPos getPos();

    String getType();
}
