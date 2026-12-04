package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.portal.TeleportTransition;

/* loaded from: client (1).jar:net/minecraft/world/entity/PortalProcessor.class */
public class PortalProcessor {
    private final Portal portal;
    private BlockPos entryPosition;
    private int portalTime;
    private boolean insidePortalThisTick = true;

    public PortalProcessor(final Portal portal, final BlockPos portalEntryPosition) {
        this.portal = portal;
        this.entryPosition = portalEntryPosition;
    }

    public boolean processPortalTeleportation(final ServerLevel serverLevel, final Entity entity, final boolean allowedToTeleport) {
        if (this.insidePortalThisTick) {
            this.insidePortalThisTick = false;
            if (allowedToTeleport) {
                int i = this.portalTime;
                this.portalTime = i + 1;
                if (i >= this.portal.getPortalTransitionTime(serverLevel, entity)) {
                    return true;
                }
            }
            return false;
        }
        decayTick();
        return false;
    }

    public TeleportTransition getPortalDestination(final ServerLevel serverLevel, final Entity entity) {
        return this.portal.getPortalDestination(serverLevel, entity, this.entryPosition);
    }

    public Portal.Transition getPortalLocalTransition() {
        return this.portal.getLocalTransition();
    }

    private void decayTick() {
        this.portalTime = Math.max(this.portalTime - 4, 0);
    }

    public boolean hasExpired() {
        return this.portalTime <= 0;
    }

    public BlockPos getEntryPosition() {
        return this.entryPosition;
    }

    public void updateEntryPosition(final BlockPos entryPosition) {
        this.entryPosition = entryPosition;
    }

    public int getPortalTime() {
        return this.portalTime;
    }

    public boolean isInsidePortalThisTick() {
        return this.insidePortalThisTick;
    }

    public void setAsInsidePortalThisTick(final boolean insidePortal) {
        this.insidePortalThisTick = insidePortal;
    }

    public boolean isSamePortal(final Portal portal) {
        return this.portal == portal;
    }
}
