package net.minecraft.world.entity.ai.goal;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/MoveThroughVillageGoal.class */
public class MoveThroughVillageGoal extends Goal {
    protected final PathfinderMob mob;
    private final double speedModifier;
    private Path path;
    private BlockPos poiPos;
    private final boolean onlyAtNight;
    private final List<BlockPos> visited = new ArrayList();
    private final int distanceToPoi;
    private final BooleanSupplier canDealWithDoors;

    public MoveThroughVillageGoal(final PathfinderMob mob, final double speedModifier, final boolean onlyAtNight, final int distanceToPoi, final BooleanSupplier canDealWithDoors) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.onlyAtNight = onlyAtNight;
        this.distanceToPoi = distanceToPoi;
        this.canDealWithDoors = canDealWithDoors;
        setFlags(EnumSet.of(Goal.Flag.MOVE));
        if (!GoalUtils.hasGroundPathNavigation(mob)) {
            throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
        }
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        Vec3 landPos;
        if (!GoalUtils.hasGroundPathNavigation(this.mob)) {
            return false;
        }
        updateVisited();
        if (this.onlyAtNight && this.mob.level().isBrightOutside()) {
            return false;
        }
        ServerLevel level = (ServerLevel) this.mob.level();
        BlockPos pos = this.mob.blockPosition();
        if (!level.isCloseToVillage(pos, 6) || (landPos = LandRandomPos.getPos(this.mob, 15, 7, p -> {
            if (!level.isVillage(p)) {
                return Double.NEGATIVE_INFINITY;
            }
            Optional<BlockPos> newPoiPos = level.getPoiManager().find(e -> {
                return e.is(PoiTypeTags.VILLAGE);
            }, this::hasNotVisited, p, 10, PoiManager.Occupancy.IS_OCCUPIED);
            return ((Double) newPoiPos.map(poiPos -> {
                return Double.valueOf(-poiPos.distSqr(pos));
            }).orElse(Double.valueOf(Double.NEGATIVE_INFINITY))).doubleValue();
        })) == null) {
            return false;
        }
        Optional<BlockPos> target = level.getPoiManager().find(e -> {
            return e.is(PoiTypeTags.VILLAGE);
        }, this::hasNotVisited, BlockPos.containing(landPos), 10, PoiManager.Occupancy.IS_OCCUPIED);
        if (target.isEmpty()) {
            return false;
        }
        this.poiPos = target.get().immutable();
        PathNavigation navigation = this.mob.getNavigation();
        navigation.setCanOpenDoors(this.canDealWithDoors.getAsBoolean());
        this.path = navigation.createPath(this.poiPos, 0);
        navigation.setCanOpenDoors(true);
        if (this.path == null) {
            Vec3 partialStep = DefaultRandomPos.getPosTowards(this.mob, 10, 7, Vec3.atBottomCenterOf(this.poiPos), 1.5707963705062866d);
            if (partialStep == null) {
                return false;
            }
            navigation.setCanOpenDoors(this.canDealWithDoors.getAsBoolean());
            this.path = this.mob.getNavigation().createPath(partialStep.x, partialStep.y, partialStep.z, 0);
            navigation.setCanOpenDoors(true);
            if (this.path == null) {
                return false;
            }
        }
        int i = 0;
        while (true) {
            if (i >= this.path.getNodeCount()) {
                break;
            }
            Node node = this.path.getNode(i);
            BlockPos doorPos = new BlockPos(node.x, node.y + 1, node.z);
            if (!DoorBlock.isWoodenDoor(this.mob.level(), doorPos)) {
                i++;
            } else {
                this.path = this.mob.getNavigation().createPath(node.x, node.y, node.z, 0);
                break;
            }
        }
        return this.path != null;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return (this.mob.getNavigation().isDone() || this.poiPos.closerToCenterThan(this.mob.position(), (double) (this.mob.getBbWidth() + ((float) this.distanceToPoi)))) ? false : true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.mob.getNavigation().moveTo(this.path, this.speedModifier);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        if (this.mob.getNavigation().isDone() || this.poiPos.closerToCenterThan(this.mob.position(), this.distanceToPoi)) {
            this.visited.add(this.poiPos);
        }
    }

    private boolean hasNotVisited(final BlockPos poi) {
        for (BlockPos visitedPoi : this.visited) {
            if (Objects.equals(poi, visitedPoi)) {
                return false;
            }
        }
        return true;
    }

    private void updateVisited() {
        if (this.visited.size() > 15) {
            this.visited.remove(0);
        }
    }
}
