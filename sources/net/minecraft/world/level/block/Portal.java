package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;

/* loaded from: client (1).jar:net/minecraft/world/level/block/Portal.class */
public interface Portal {

    /* loaded from: client (1).jar:net/minecraft/world/level/block/Portal$Transition.class */
    public enum Transition {
        CONFUSION,
        NONE
    }

    TeleportTransition getPortalDestination(final ServerLevel currentLevel, final Entity entity, final BlockPos portalEntryPos);

    default int getPortalTransitionTime(final ServerLevel level, final Entity entity) {
        return 0;
    }

    default Transition getLocalTransition() {
        return Transition.NONE;
    }
}
