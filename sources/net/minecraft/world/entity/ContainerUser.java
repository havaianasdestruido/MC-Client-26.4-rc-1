package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;

/* loaded from: client (1).jar:net/minecraft/world/entity/ContainerUser.class */
public interface ContainerUser {
    boolean hasContainerOpen(final ContainerOpenersCounter container, final BlockPos blockPos);

    double getContainerInteractionRange();

    default LivingEntity getLivingEntity() {
        if (this instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) this;
            return livingEntity;
        }
        throw new IllegalStateException("A container user must be a LivingEntity");
    }
}
