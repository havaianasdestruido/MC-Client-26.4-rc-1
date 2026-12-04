package net.minecraft.world.level.block.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/ContainerOpenersCounter.class */
public abstract class ContainerOpenersCounter {
    private static final int CHECK_TICK_DELAY = 5;
    private int openCount;
    private double maxInteractionRange;

    protected abstract void onOpen(final Level level, final BlockPos pos, final BlockState blockState);

    protected abstract void onClose(final Level level, final BlockPos pos, final BlockState blockState);

    protected abstract void openerCountChanged(final Level level, final BlockPos pos, final BlockState blockState, int previous, int current);

    public abstract boolean isOwnContainer(final Player player);

    public void incrementOpeners(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState blockState, final double maxInteractionRange) {
        int previous = this.openCount;
        this.openCount = previous + 1;
        if (previous == 0) {
            onOpen(level, pos, blockState);
            level.gameEvent(entity, GameEvent.CONTAINER_OPEN, pos);
            scheduleRecheck(level, pos, blockState);
        }
        openerCountChanged(level, pos, blockState, previous, this.openCount);
        this.maxInteractionRange = Math.max(maxInteractionRange, this.maxInteractionRange);
    }

    public void decrementOpeners(final LivingEntity entity, final Level level, final BlockPos pos, final BlockState blockState) {
        int previous = this.openCount;
        this.openCount = previous - 1;
        if (this.openCount == 0) {
            onClose(level, pos, blockState);
            level.gameEvent(entity, GameEvent.CONTAINER_CLOSE, pos);
            this.maxInteractionRange = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        openerCountChanged(level, pos, blockState, previous, this.openCount);
    }

    public List<ContainerUser> getEntitiesWithContainerOpen(final Level level, final BlockPos pos) {
        double range = this.maxInteractionRange + 4.0d;
        AABB searchBox = new AABB(pos).inflate(range);
        return (List) level.getEntities((Entity) null, searchBox, entity -> {
            return hasContainerOpen(entity, pos);
        }).stream().map(entity2 -> {
            return (ContainerUser) entity2;
        }).collect(Collectors.toList());
    }

    private boolean hasContainerOpen(final Entity entity, final BlockPos blockPos) {
        if (entity instanceof ContainerUser) {
            ContainerUser containerUser = (ContainerUser) entity;
            if (!containerUser.getLivingEntity().isSpectator()) {
                return containerUser.hasContainerOpen(this, blockPos);
            }
            return false;
        }
        return false;
    }

    public void recheckOpeners(final Level level, final BlockPos pos, final BlockState blockState) {
        List<ContainerUser> containerUsers = getEntitiesWithContainerOpen(level, pos);
        this.maxInteractionRange = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        for (ContainerUser containerUser : containerUsers) {
            this.maxInteractionRange = Math.max(containerUser.getContainerInteractionRange(), this.maxInteractionRange);
        }
        int openCount = containerUsers.size();
        int prevCount = this.openCount;
        if (prevCount != openCount) {
            boolean isOpen = openCount != 0;
            boolean wasOpen = prevCount != 0;
            if (isOpen && !wasOpen) {
                onOpen(level, pos, blockState);
                level.gameEvent((Entity) null, GameEvent.CONTAINER_OPEN, pos);
            } else if (!isOpen) {
                onClose(level, pos, blockState);
                level.gameEvent((Entity) null, GameEvent.CONTAINER_CLOSE, pos);
            }
            this.openCount = openCount;
        }
        openerCountChanged(level, pos, blockState, prevCount, openCount);
        if (openCount > 0) {
            scheduleRecheck(level, pos, blockState);
        }
    }

    public int getOpenerCount() {
        return this.openCount;
    }

    private static void scheduleRecheck(final Level level, final BlockPos blockPos, final BlockState blockState) {
        level.scheduleTick(blockPos, blockState.getBlock(), 5);
    }
}
