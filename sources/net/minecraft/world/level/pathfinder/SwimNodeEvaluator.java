package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/SwimNodeEvaluator.class */
public class SwimNodeEvaluator extends NodeEvaluator {
    private final boolean allowBreaching;
    private final Long2ObjectMap<PathType> pathTypesByPosCache = new Long2ObjectOpenHashMap();

    public SwimNodeEvaluator(final boolean allowBreaching) {
        this.allowBreaching = allowBreaching;
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public void prepare(final PathNavigationRegion level, final Mob entity) {
        super.prepare(level, entity);
        this.pathTypesByPosCache.clear();
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public void done() {
        super.done();
        this.pathTypesByPosCache.clear();
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public Node getStart() {
        return getNode(Mth.floor(this.mob.getBoundingBox().minX), Mth.floor(this.mob.getBoundingBox().minY + 0.5d), Mth.floor(this.mob.getBoundingBox().minZ));
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public Target getTarget(final double x, final double y, final double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public int getNeighbors(final Node[] neighbors, final Node pos) {
        Direction[] values;
        int count = 0;
        Map<Direction, Node> nodes = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            Node node = findAcceptedNode(pos.x + direction.getStepX(), pos.y + direction.getStepY(), pos.z + direction.getStepZ());
            nodes.put(direction, node);
            if (isNodeValid(node)) {
                int i = count;
                count++;
                neighbors[i] = node;
            }
        }
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction2 = it.next();
            Direction secondDirection = direction2.getClockWise();
            if (hasMalus(nodes.get(direction2)) && hasMalus(nodes.get(secondDirection))) {
                Node diagonalNode = findAcceptedNode(pos.x + direction2.getStepX() + secondDirection.getStepX(), pos.y, pos.z + direction2.getStepZ() + secondDirection.getStepZ());
                if (isNodeValid(diagonalNode)) {
                    int i2 = count;
                    count++;
                    neighbors[i2] = diagonalNode;
                }
            }
        }
        return count;
    }

    protected boolean isNodeValid(final Node node) {
        return (node == null || node.closed) ? false : true;
    }

    private static boolean hasMalus(final Node node) {
        return node != null && node.costMalus >= 0.0f;
    }

    protected Node findAcceptedNode(final int x, final int y, final int z) {
        Node best = null;
        PathType pathType = getCachedBlockType(x, y, z);
        if ((this.allowBreaching && pathType == PathType.BREACH) || pathType == PathType.WATER) {
            float pathCost = this.mob.getPathfindingMalus(pathType);
            if (pathCost >= 0.0f) {
                best = getNode(x, y, z);
                best.type = pathType;
                best.costMalus = Math.max(best.costMalus, pathCost);
                if (this.currentContext.level().getFluidState(new BlockPos(x, y, z)).isEmpty()) {
                    best.costMalus += 8.0f;
                }
            }
        }
        return best;
    }

    protected PathType getCachedBlockType(final int x, final int y, final int z) {
        return (PathType) this.pathTypesByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z), k -> {
            return getPathType(this.currentContext, x, y, z);
        });
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        return getPathTypeOfMob(context, x, y, z, this.mob);
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathTypeOfMob(final PathfindingContext context, final int x, final int y, final int z, final Mob mob) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int xx = x; xx < x + this.entityWidth; xx++) {
            for (int yy = y; yy < y + this.entityHeight; yy++) {
                for (int zz = z; zz < z + this.entityDepth; zz++) {
                    BlockState blockState = context.getBlockState(pos.set(xx, yy, zz));
                    FluidState fluidState = blockState.getFluidState();
                    BlockState belowState = context.getBlockState(pos.below());
                    if (fluidState.isEmpty() && belowState.isPathfindable(PathComputationType.WATER) && blockState.isAir()) {
                        return PathType.BREACH;
                    }
                    if (!fluidState.is((TagKey) FluidTags.WATER)) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }
        if (context.getBlockState(pos).isPathfindable(PathComputationType.WATER)) {
            return PathType.WATER;
        }
        return PathType.BLOCKED;
    }
}
