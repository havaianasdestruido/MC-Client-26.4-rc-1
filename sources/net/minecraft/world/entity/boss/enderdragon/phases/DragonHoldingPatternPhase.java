package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonHoldingPatternPhase.class */
public class DragonHoldingPatternPhase extends AbstractDragonPhaseInstance {
    private static final TargetingConditions NEW_TARGET_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight();
    private Path currentPath;
    private Vec3 targetLocation;
    private boolean clockwise;

    public DragonHoldingPatternPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonHoldingPatternPhase> getPhase() {
        return EnderDragonPhase.HOLDING_PATTERN;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        double distToTarget = this.targetLocation == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
        if (distToTarget < 100.0d || distToTarget > 22500.0d || this.dragon.horizontalCollision || this.dragon.verticalCollision) {
            findNewTarget(level);
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void begin() {
        this.currentPath = null;
        this.targetLocation = null;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }

    private void findNewTarget(final ServerLevel level) {
        int targetNodeIndex;
        int targetNodeIndex2;
        double distSqr;
        if (this.currentPath != null && this.currentPath.isDone()) {
            BlockPos egg = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EnderDragonFight.getPodiumLocation(this.dragon.getFightOrigin()));
            int crystals = this.dragon.getDragonFight() == null ? 0 : this.dragon.getDragonFight().aliveCrystals();
            if (this.dragon.getRandom().nextInt(crystals + 3) == 0) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING_APPROACH);
                return;
            }
            Player playerNearestToEgg = level.getNearestPlayer(NEW_TARGET_TARGETING, this.dragon, egg.getX(), egg.getY(), egg.getZ());
            if (playerNearestToEgg != null) {
                distSqr = egg.distToCenterSqr(playerNearestToEgg.position()) / 512.0d;
            } else {
                distSqr = 64.0d;
            }
            if (playerNearestToEgg != null && (this.dragon.getRandom().nextInt((int) (distSqr + 2.0d)) == 0 || this.dragon.getRandom().nextInt(crystals + 2) == 0)) {
                strafePlayer(playerNearestToEgg);
                return;
            }
        }
        if (this.currentPath == null || this.currentPath.isDone()) {
            int currentNodeIndex = this.dragon.findClosestNode();
            int targetNodeIndex3 = currentNodeIndex;
            if (this.dragon.getRandom().nextInt(8) == 0) {
                this.clockwise = !this.clockwise;
                targetNodeIndex3 += 6;
            }
            if (this.clockwise) {
                targetNodeIndex = targetNodeIndex3 + 1;
            } else {
                targetNodeIndex = targetNodeIndex3 - 1;
            }
            if (this.dragon.getDragonFight() == null || this.dragon.getDragonFight().aliveCrystals() < 0) {
                targetNodeIndex2 = ((targetNodeIndex - 12) & 7) + 12;
            } else {
                targetNodeIndex2 = targetNodeIndex % 12;
                if (targetNodeIndex2 < 0) {
                    targetNodeIndex2 += 12;
                }
            }
            this.currentPath = this.dragon.findPath(currentNodeIndex, targetNodeIndex2, null);
            if (this.currentPath != null) {
                this.currentPath.advance();
            }
        }
        navigateToNextPathNode();
    }

    private void strafePlayer(final Player playerNearestToEgg) {
        this.dragon.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER);
        ((DragonStrafePlayerPhase) this.dragon.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER)).setTarget(playerNearestToEgg);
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

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void onCrystalDestroyed(final EndCrystal crystal, final BlockPos pos, final DamageSource source, final Player player) {
        if (player != null && this.dragon.canAttack(player)) {
            strafePlayer(player);
        }
    }
}
