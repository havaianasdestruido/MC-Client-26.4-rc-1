package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/phases/DragonStrafePlayerPhase.class */
public class DragonStrafePlayerPhase extends AbstractDragonPhaseInstance {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int FIREBALL_CHARGE_AMOUNT = 5;
    private int fireballCharge;
    private Path currentPath;
    private Vec3 targetLocation;
    private LivingEntity attackTarget;
    private boolean holdingPatternClockwise;

    public DragonStrafePlayerPhase(final EnderDragon dragon) {
        super(dragon);
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public void doServerTick(final ServerLevel level) {
        if (this.attackTarget == null) {
            LOGGER.warn("Skipping player strafe phase because no player was found");
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            return;
        }
        if (this.currentPath != null && this.currentPath.isDone()) {
            double xTarget = this.attackTarget.getX();
            double zTarget = this.attackTarget.getZ();
            double xTargetDist = xTarget - this.dragon.getX();
            double zTargetDist = zTarget - this.dragon.getZ();
            double dist = Math.sqrt((xTargetDist * xTargetDist) + (zTargetDist * zTargetDist));
            double heightOffset = Math.min((0.4000000059604645d + (dist / 80.0d)) - 1.0d, 10.0d);
            this.targetLocation = new Vec3(xTarget, this.attackTarget.getY() + heightOffset, zTarget);
        }
        double distToTarget = this.targetLocation == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : this.targetLocation.distanceToSqr(this.dragon.getX(), this.dragon.getY(), this.dragon.getZ());
        if (distToTarget < 100.0d || distToTarget > 22500.0d) {
            findNewTarget();
        }
        if (this.attackTarget.distanceToSqr(this.dragon) < 4096.0d) {
            if (this.dragon.hasLineOfSight(this.attackTarget)) {
                this.fireballCharge++;
                Vec3 aim = new Vec3(this.attackTarget.getX() - this.dragon.getX(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.attackTarget.getZ() - this.dragon.getZ()).normalize();
                Vec3 dir = new Vec3(Mth.sin(this.dragon.getYRot() * 0.017453292f), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -Mth.cos(this.dragon.getYRot() * 0.017453292f)).normalize();
                float dot = (float) dir.dot(aim);
                float angleDegs = ((float) (Math.acos(dot) * 57.2957763671875d)) + 0.5f;
                if (this.fireballCharge >= 5 && angleDegs >= 0.0f && angleDegs < 10.0f) {
                    Vec3 viewVector = this.dragon.getViewVector(1.0f);
                    double startingX = this.dragon.head.getX() - (viewVector.x * 1.0d);
                    double startingY = this.dragon.head.getY(0.5d) + 0.5d;
                    double startingZ = this.dragon.head.getZ() - (viewVector.z * 1.0d);
                    double xdd = this.attackTarget.getX() - startingX;
                    double ydd = this.attackTarget.getY(0.5d) - startingY;
                    double zdd = this.attackTarget.getZ() - startingZ;
                    Vec3 direction = new Vec3(xdd, ydd, zdd);
                    if (!this.dragon.isSilent()) {
                        level.levelEvent(null, LevelEvent.SOUND_DRAGON_FIREBALL, this.dragon.blockPosition(), 0);
                    }
                    DragonFireball entity = new DragonFireball(level, this.dragon, direction.normalize());
                    entity.snapTo(startingX, startingY, startingZ, 0.0f, 0.0f);
                    level.addFreshEntity(entity);
                    this.fireballCharge = 0;
                    if (this.currentPath != null) {
                        while (!this.currentPath.isDone()) {
                            this.currentPath.advance();
                        }
                    }
                    this.dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
                }
            } else if (this.fireballCharge > 0) {
                this.fireballCharge--;
            }
        } else if (this.fireballCharge > 0) {
            this.fireballCharge--;
        }
    }

    private void findNewTarget() {
        int targetNodeIndex;
        int targetNodeIndex2;
        if (this.currentPath == null || this.currentPath.isDone()) {
            int currentNodeIndex = this.dragon.findClosestNode();
            int targetNodeIndex3 = currentNodeIndex;
            if (this.dragon.getRandom().nextInt(8) == 0) {
                this.holdingPatternClockwise = !this.holdingPatternClockwise;
                targetNodeIndex3 += 6;
            }
            if (this.holdingPatternClockwise) {
                targetNodeIndex = targetNodeIndex3 + 1;
            } else {
                targetNodeIndex = targetNodeIndex3 - 1;
            }
            if (this.dragon.getDragonFight() == null || this.dragon.getDragonFight().aliveCrystals() <= 0) {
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
    public void begin() {
        this.fireballCharge = 0;
        this.targetLocation = null;
        this.currentPath = null;
        this.attackTarget = null;
    }

    public void setTarget(final LivingEntity target) {
        this.attackTarget = target;
        int currentNodeIndex = this.dragon.findClosestNode();
        int targetNodeIndex = this.dragon.findClosestNode(this.attackTarget.getX(), this.attackTarget.getY(), this.attackTarget.getZ());
        int finalXTarget = this.attackTarget.getBlockX();
        int finalZTarget = this.attackTarget.getBlockZ();
        double xd = finalXTarget - this.dragon.getX();
        double zd = finalZTarget - this.dragon.getZ();
        double sd = Math.sqrt((xd * xd) + (zd * zd));
        double ho = Math.min((0.4000000059604645d + (sd / 80.0d)) - 1.0d, 10.0d);
        int finalYTarget = Mth.floor(this.attackTarget.getY() + ho);
        Node finalNode = new Node(finalXTarget, finalYTarget, finalZTarget);
        this.currentPath = this.dragon.findPath(currentNodeIndex, targetNodeIndex, finalNode);
        if (this.currentPath != null) {
            this.currentPath.advance();
            navigateToNextPathNode();
        }
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance, net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public Vec3 getFlyTargetLocation() {
        return this.targetLocation;
    }

    @Override // net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance
    public EnderDragonPhase<DragonStrafePlayerPhase> getPhase() {
        return EnderDragonPhase.STRAFE_PLAYER;
    }
}
