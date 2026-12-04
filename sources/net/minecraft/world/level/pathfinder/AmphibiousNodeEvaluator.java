package net.minecraft.world.level.pathfinder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/AmphibiousNodeEvaluator.class */
public class AmphibiousNodeEvaluator extends WalkNodeEvaluator {
    private final boolean prefersShallowSwimming;
    private float oldWalkableCost;
    private float oldWaterBorderCost;

    public AmphibiousNodeEvaluator(final boolean prefersShallowSwimming) {
        this.prefersShallowSwimming = prefersShallowSwimming;
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public void prepare(final PathNavigationRegion level, final Mob entity) {
        super.prepare(level, entity);
        entity.setPathfindingMalus(PathType.WATER, 0.0f);
        this.oldWalkableCost = entity.getPathfindingMalus(PathType.WALKABLE);
        entity.setPathfindingMalus(PathType.WALKABLE, 6.0f);
        this.oldWaterBorderCost = entity.getPathfindingMalus(PathType.WATER_BORDER);
        entity.setPathfindingMalus(PathType.WATER_BORDER, 4.0f);
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public void done() {
        this.mob.setPathfindingMalus(PathType.WALKABLE, this.oldWalkableCost);
        this.mob.setPathfindingMalus(PathType.WATER_BORDER, this.oldWaterBorderCost);
        super.done();
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public Node getStart() {
        if (!this.mob.isInWater()) {
            return super.getStart();
        }
        return getStartNode(new BlockPos(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY + 0.5d), Mth.floor(this.mob.getBoundingBox().minZ)));
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public Target getTarget(final double x, final double y, final double z) {
        return getTargetNodeAt(x, y + 0.5d, z);
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public int getNeighbors(final Node[] neighbors, final Node pos) {
        int jumpSize;
        int numValidNeighbors = super.getNeighbors(neighbors, pos);
        PathType blockPathTypeAbove = getCachedPathType(pos.x, pos.y + 1, pos.z);
        PathType blockPathTypeCurrent = getCachedPathType(pos.x, pos.y, pos.z);
        if (this.mob.getPathfindingMalus(blockPathTypeAbove) >= 0.0f && blockPathTypeCurrent != PathType.STICKY) {
            jumpSize = Mth.floor(Math.max(1.0f, this.mob.maxUpStep()));
        } else {
            jumpSize = 0;
        }
        double posHeight = getFloorLevel(new BlockPos(pos.x, pos.y, pos.z));
        Node upNode = findAcceptedNode(pos.x, pos.y + 1, pos.z, Math.max(0, jumpSize - 1), posHeight, Direction.UP, blockPathTypeCurrent);
        Node downNode = findAcceptedNode(pos.x, pos.y - 1, pos.z, jumpSize, posHeight, Direction.DOWN, blockPathTypeCurrent);
        if (isVerticalNeighborValid(upNode, pos)) {
            numValidNeighbors++;
            neighbors[numValidNeighbors] = upNode;
        }
        if (isVerticalNeighborValid(downNode, pos) && blockPathTypeCurrent != PathType.DROP_DOWN) {
            int i = numValidNeighbors;
            numValidNeighbors++;
            neighbors[i] = downNode;
        }
        for (int i2 = 0; i2 < numValidNeighbors; i2++) {
            Node neighbor = neighbors[i2];
            if (neighbor.type == PathType.WATER && this.prefersShallowSwimming && neighbor.y < this.mob.level().getSeaLevel() - 10) {
                neighbor.costMalus += 1.0f;
            }
        }
        return numValidNeighbors;
    }

    private boolean isVerticalNeighborValid(final Node verticalNode, final Node pos) {
        return isNeighborValid(verticalNode, pos) && verticalNode.type == PathType.WATER;
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator
    protected boolean isAmphibious() {
        return true;
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        Direction[] values;
        PathType blockPathType = context.getPathTypeFromState(x, y, z);
        if (blockPathType == PathType.WATER) {
            BlockPos.MutableBlockPos reusablePos = new BlockPos.MutableBlockPos();
            for (Direction direction : Direction.values()) {
                reusablePos.set(x, y, z).move(direction);
                PathType pathType = context.getPathTypeFromState(reusablePos.getX(), reusablePos.getY(), reusablePos.getZ());
                if (pathType == PathType.BLOCKED) {
                    return PathType.WATER_BORDER;
                }
            }
            return PathType.WATER;
        }
        return super.getPathType(context, x, y, z);
    }
}
