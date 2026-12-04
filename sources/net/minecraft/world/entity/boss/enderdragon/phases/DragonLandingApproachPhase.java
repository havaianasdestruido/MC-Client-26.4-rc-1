package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonLandingApproachPhase.class */
public class DragonLandingApproachPhase extends AbstractDragonPhaseInstance {
    private static final TargetingConditions NEAR_EGG_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
    private Path currentPath;
    private Vec3 targetLocation;

    public DragonLandingApproachPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonLandingApproachPhase> getPhase() {
        return EnderDragonPhase.LANDING_APPROACH;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void begin() {
        this.currentPath = null;
        this.targetLocation = null;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        double distToTarget = this.targetLocation == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
        if (distToTarget < 100.0d || distToTarget > 22500.0d || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
            findNewTarget(level);
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }

    private void findNewTarget(final ServerLevel level) {
        int targetNodeIndex;
        if (this.currentPath == null || this.currentPath.isDone()) {
            int currentNodeIndex = this.dragon.findClosestNode();
            BlockPos egg = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EnderDragonFight.getPodiumLocation(this.dragon.getFightOrigin()));
            Player playerNearestToEgg = level.getNearestPlayer(NEAR_EGG_TARGETING, this.dragon, egg.getX(), egg.getY(), egg.getZ());
            if (playerNearestToEgg != null) {
                Vec3 aim = new Vec3(playerNearestToEgg.getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, playerNearestToEgg.getZ()).normalize();
                targetNodeIndex = this.dragon.findClosestNode((-aim.x) * 40.0d, 105.0d, (-aim.z) * 40.0d);
            } else {
                targetNodeIndex = this.dragon.findClosestNode(40.0d, egg.getY(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            Node finalNode = new Node(egg.getX(), egg.getY(), egg.getZ());
            this.currentPath = this.dragon.findPath(currentNodeIndex, targetNodeIndex, finalNode);
            if (this.currentPath != null) {
                this.currentPath.advance();
            }
        }
        navigateToNextPathNode();
        if (this.currentPath != null && this.currentPath.isDone()) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
        }
    }

    private void navigateToNextPathNode() {
        double yTarget;
        if (this.currentPath != null && !this.currentPath.isDone()) {
            Vec3i current = this.currentPath.getNextNodePos();
            this.currentPath.advance();
            double xTarget = current.getX();
            double zTarget = current.getZ();
            do {
                yTarget = current.getY() + (this.dragon.getRandom().nextFloat() * 20.0f);
            } while (yTarget < current.getY());
            this.targetLocation = new Vec3(xTarget, yTarget, zTarget);
        }
    }
}
