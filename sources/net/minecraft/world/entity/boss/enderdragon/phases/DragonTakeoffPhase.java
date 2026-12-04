package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonTakeoffPhase.class */
public class DragonTakeoffPhase extends AbstractDragonPhaseInstance {
    private boolean firstTick;
    private Path currentPath;
    private Vec3 targetLocation;

    public DragonTakeoffPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        if (this.firstTick || this.currentPath == null) {
            this.firstTick = false;
            findNewTarget();
            return;
        }
        BlockPos egg = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EnderDragonFight.getPodiumLocation(this.dragon.getFightOrigin()));
        if (!egg.closerToCenterThan(this.dragon.position(), 10.0d)) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void begin() {
        this.firstTick = true;
        this.currentPath = null;
        this.targetLocation = null;
    }

    private void findNewTarget() {
        int targetNodeIndex;
        int currentNodeIndex = this.dragon.findClosestNode();
        Vec3 lookVector = this.dragon.getHeadLookVector(1.0f);
        int targetNodeIndex2 = this.dragon.findClosestNode((-lookVector.x) * 40.0d, 105.0d, (-lookVector.z) * 40.0d);
        if (this.dragon.getDragonFight() == null || this.dragon.getDragonFight().aliveCrystals() <= 0) {
            targetNodeIndex = ((targetNodeIndex2 - 12) & 7) + 12;
        } else {
            targetNodeIndex = targetNodeIndex2 % 12;
            if (targetNodeIndex < 0) {
                targetNodeIndex += 12;
            }
        }
        this.currentPath = this.dragon.findPath(currentNodeIndex, targetNodeIndex, null);
        navigateToNextPathNode();
    }

    private void navigateToNextPathNode() {
        double yTarget;
        if (this.currentPath != null) {
            this.currentPath.advance();
            if (!this.currentPath.isDone()) {
                Vec3i current = this.currentPath.getNextNodePos();
                this.currentPath.advance();
                do {
                    yTarget = current.getY() + (this.dragon.getRandom().nextFloat() * 20.0f);
                } while (yTarget < current.getY());
                this.targetLocation = new Vec3(current.getX(), yTarget, current.getZ());
            }
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonTakeoffPhase> getPhase() {
        return EnderDragonPhase.TAKEOFF;
    }
}
