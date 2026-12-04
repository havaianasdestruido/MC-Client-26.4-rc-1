package net.minecraft.world.level.pathfinder;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/WalkNodeEvaluator.class */
public class WalkNodeEvaluator extends NodeEvaluator {
    public static final double SPACE_BETWEEN_WALL_POSTS = 0.5d;
    private static final double DEFAULT_MOB_JUMP_HEIGHT = 1.125d;
    private final Long2ObjectMap<PathType> pathTypesByPosCacheByMob = new Long2ObjectOpenHashMap();
    private final Object2BooleanMap<AABB> collisionCache = new Object2BooleanOpenHashMap();
    private final Node[] reusableNeighbors = new Node[Direction.Plane.HORIZONTAL.length()];

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public void prepare(final PathNavigationRegion level, final Mob entity) {
        super.prepare(level, entity);
        entity.onPathfindingStart();
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public void done() {
        this.mob.onPathfindingDone();
        this.pathTypesByPosCacheByMob.clear();
        this.collisionCache.clear();
        super.done();
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public Node getStart() {
        BlockPos.MutableBlockPos reusablePos = new BlockPos.MutableBlockPos();
        int startY = this.mob.getBlockY();
        BlockState blockState = this.currentContext.getBlockState(reusablePos.set(this.mob.getX(), startY, this.mob.getZ()));
        if (this.mob.canStandOnFluid(blockState.getFluidState())) {
            while (this.mob.canStandOnFluid(blockState.getFluidState())) {
                startY++;
                blockState = this.currentContext.getBlockState(reusablePos.set(this.mob.getX(), startY, this.mob.getZ()));
            }
            startY--;
        } else if (canFloat() && this.mob.isInFloatableFluid()) {
            while (blockState.getFluidState().is((TagKey) FluidTags.ENTITY_FLOATABLE)) {
                startY++;
                blockState = this.currentContext.getBlockState(reusablePos.set(this.mob.getX(), startY, this.mob.getZ()));
            }
            startY--;
        } else if (this.mob.onGround()) {
            startY = Mth.floor(this.mob.getY() + 0.5d);
        } else {
            reusablePos.set(this.mob.getX(), this.mob.getY() + 1.0d, this.mob.getZ());
            while (reusablePos.getY() > this.currentContext.level().getMinY()) {
                startY = reusablePos.getY();
                reusablePos.setY(reusablePos.getY() - 1);
                BlockState belowBlockState = this.currentContext.getBlockState(reusablePos);
                if (!belowBlockState.isAir() && !belowBlockState.isPathfindable(PathComputationType.LAND)) {
                    break;
                }
            }
        }
        BlockPos startPos = this.mob.blockPosition();
        if (!canStartAt(reusablePos.set(startPos.getX(), startY, startPos.getZ()))) {
            AABB mobBB = this.mob.getBoundingBox();
            if (canStartAt(reusablePos.set(mobBB.minX, startY, mobBB.minZ)) || canStartAt(reusablePos.set(mobBB.minX, startY, mobBB.maxZ)) || canStartAt(reusablePos.set(mobBB.maxX, startY, mobBB.minZ)) || canStartAt(reusablePos.set(mobBB.maxX, startY, mobBB.maxZ))) {
                return getStartNode(reusablePos);
            }
        }
        return getStartNode(new BlockPos(startPos.getX(), startY, startPos.getZ()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Node getStartNode(final BlockPos pos) {
        Node node = getNode(pos);
        node.type = getCachedPathType(node.x, node.y, node.z);
        node.costMalus = this.mob.getPathfindingMalus(node.type);
        return node;
    }

    protected boolean canStartAt(final BlockPos pos) {
        PathType blockPathType = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return blockPathType != PathType.OPEN && this.mob.getPathfindingMalus(blockPathType) >= 0.0f;
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public Target getTarget(final double x, final double y, final double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public int getNeighbors(final Node[] neighbors, final Node pos) {
        int p = 0;
        int jumpSize = 0;
        PathType blockPathTypeAbove = getCachedPathType(pos.x, pos.y + 1, pos.z);
        PathType blockPathTypeCurrent = getCachedPathType(pos.x, pos.y, pos.z);
        if (this.mob.getPathfindingMalus(blockPathTypeAbove) >= 0.0f && blockPathTypeCurrent != PathType.STICKY) {
            jumpSize = Mth.floor(Math.max(1.0f, this.mob.maxUpStep()));
        }
        double posHeight = getFloorLevel(new BlockPos(pos.x, pos.y, pos.z));
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            Node node = findAcceptedNode(pos.x + direction.getStepX(), pos.y, pos.z + direction.getStepZ(), jumpSize, posHeight, direction, blockPathTypeCurrent);
            this.reusableNeighbors[direction.get2DDataValue()] = node;
            if (isNeighborValid(node, pos)) {
                int i = p;
                p++;
                neighbors[i] = node;
            }
        }
        Iterator<Direction> it2 = Direction.Plane.HORIZONTAL.iterator();
        while (it2.hasNext()) {
            Direction direction2 = it2.next();
            Direction secondDirection = direction2.getClockWise();
            if (isDiagonalValid(pos, this.reusableNeighbors[direction2.get2DDataValue()], this.reusableNeighbors[secondDirection.get2DDataValue()])) {
                Node diagonalNode = findAcceptedNode(pos.x + direction2.getStepX() + secondDirection.getStepX(), pos.y, pos.z + direction2.getStepZ() + secondDirection.getStepZ(), jumpSize, posHeight, direction2, blockPathTypeCurrent);
                if (isDiagonalValid(diagonalNode)) {
                    int i2 = p;
                    p++;
                    neighbors[i2] = diagonalNode;
                }
            }
        }
        return p;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isNeighborValid(final Node neighbor, final Node current) {
        return (neighbor == null || neighbor.closed || (neighbor.costMalus < 0.0f && current.costMalus >= 0.0f)) ? false : true;
    }

    protected boolean isDiagonalValid(final Node pos, final Node ew, final Node ns) {
        if (ns == null || ew == null || ns.y > pos.y || ew.y > pos.y || ew.type == PathType.WALKABLE_DOOR || ns.type == PathType.WALKABLE_DOOR) {
            return false;
        }
        if (this.mob.getBbWidth() > 1.0f && (ew.costMalus > 0.0f || ns.costMalus > 0.0f)) {
            return false;
        }
        boolean canPassBetweenPosts = ns.type == PathType.FENCE && ew.type == PathType.FENCE && ((double) this.mob.getBbWidth()) < 0.5d;
        return (ns.y < pos.y || ns.costMalus >= 0.0f || canPassBetweenPosts) && (ew.y < pos.y || ew.costMalus >= 0.0f || canPassBetweenPosts);
    }

    protected boolean isDiagonalValid(final Node diagonal) {
        return (diagonal == null || diagonal.closed || diagonal.type == PathType.WALKABLE_DOOR || diagonal.costMalus < 0.0f) ? false : true;
    }

    private static boolean doesBlockHavePartialCollision(final PathType type) {
        return type == PathType.FENCE || type == PathType.DOOR_WOOD_CLOSED || type == PathType.DOOR_IRON_CLOSED;
    }

    private boolean canReachWithoutCollision(final Node posTo) {
        AABB bb = this.mob.getBoundingBox();
        Vec3 delta = new Vec3((posTo.x - this.mob.getX()) + (bb.getXsize() / 2.0d), (posTo.y - this.mob.getY()) + (bb.getYsize() / 2.0d), (posTo.z - this.mob.getZ()) + (bb.getZsize() / 2.0d));
        int steps = Mth.ceil(delta.length() / bb.getSize());
        Vec3 delta2 = delta.scale(1.0f / steps);
        for (int i = 1; i <= steps; i++) {
            bb = bb.move(delta2);
            if (hasCollisions(bb)) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public double getFloorLevel(final BlockPos pos) {
        BlockGetter level = this.currentContext.level();
        if ((canFloat() || isAmphibious()) && level.getFluidState(pos).is((TagKey) FluidTags.ENTITY_FLOATABLE)) {
            return pos.getY() + 0.5d;
        }
        return getFloorLevel(level, pos);
    }

    public static double getFloorLevel(final BlockGetter level, final BlockPos pos) {
        BlockPos target = pos.below();
        VoxelShape shape = level.getBlockState(target).getCollisionShape(level, target);
        return target.getY() + (shape.isEmpty() ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : shape.max(Direction.Axis.Y));
    }

    protected boolean isAmphibious() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Node findAcceptedNode(final int x, final int y, final int z, final int jumpSize, final double nodeHeight, final Direction travelDirection, final PathType blockPathTypeCurrent) {
        Node best = null;
        BlockPos.MutableBlockPos reusablePos = new BlockPos.MutableBlockPos();
        double maxYTarget = getFloorLevel(reusablePos.set(x, y, z));
        if (maxYTarget - nodeHeight > getMobJumpHeight()) {
            return null;
        }
        PathType pathType = getCachedPathType(x, y, z);
        float pathCost = this.mob.getPathfindingMalus(pathType);
        if (pathCost >= 0.0f) {
            best = getNodeAndUpdateCostToMax(x, y, z, pathType, pathCost);
        }
        if (doesBlockHavePartialCollision(blockPathTypeCurrent) && best != null && best.costMalus >= 0.0f && !canReachWithoutCollision(best)) {
            best = null;
        }
        if (pathType == PathType.WALKABLE || (isAmphibious() && pathType == PathType.WATER)) {
            return best;
        }
        if ((best == null || best.costMalus < 0.0f) && jumpSize > 0 && ((pathType != PathType.FENCE || canWalkOverFences()) && pathType != PathType.UNPASSABLE_RAIL && pathType != PathType.DROP_DOWN && pathType != PathType.POWDER_SNOW)) {
            best = tryJumpOn(x, y, z, jumpSize, nodeHeight, travelDirection, blockPathTypeCurrent, reusablePos);
        } else if (!isAmphibious() && pathType == PathType.WATER && !canFloat()) {
            best = tryFindFirstNonWaterBelow(x, y, z, best);
        } else if (pathType == PathType.OPEN) {
            best = tryFindFirstGroundNodeBelow(x, y, z);
        } else if (doesBlockHavePartialCollision(pathType) && best == null) {
            best = getClosedNode(x, y, z, pathType);
        }
        return best;
    }

    private double getMobJumpHeight() {
        return Math.max((double) DEFAULT_MOB_JUMP_HEIGHT, this.mob.maxUpStep());
    }

    private Node getNodeAndUpdateCostToMax(final int x, final int y, final int z, final PathType pathType, final float cost) {
        Node node = getNode(x, y, z);
        node.type = pathType;
        node.costMalus = Math.max(node.costMalus, cost);
        return node;
    }

    private Node getBlockedNode(final int x, final int y, final int z) {
        Node node = getNode(x, y, z);
        node.type = PathType.BLOCKED;
        node.costMalus = -1.0f;
        return node;
    }

    private Node getClosedNode(final int x, final int y, final int z, final PathType pathType) {
        Node node = getNode(x, y, z);
        node.closed = true;
        node.type = pathType;
        node.costMalus = pathType.getMalus();
        return node;
    }

    private Node tryJumpOn(final int x, final int y, final int z, final int jumpSize, final double nodeHeight, final Direction travelDirection, final PathType blockPathTypeCurrent, final BlockPos.MutableBlockPos reusablePos) {
        Node nodeAbove = findAcceptedNode(x, y + 1, z, jumpSize - 1, nodeHeight, travelDirection, blockPathTypeCurrent);
        if (nodeAbove == null) {
            return null;
        }
        if (this.mob.getBbWidth() >= 1.0f) {
            return nodeAbove;
        }
        if (nodeAbove.type != PathType.OPEN && nodeAbove.type != PathType.WALKABLE) {
            return nodeAbove;
        }
        double centerX = (x - travelDirection.getStepX()) + 0.5d;
        double centerZ = (z - travelDirection.getStepZ()) + 0.5d;
        double halfWidth = this.mob.getBbWidth() / 2.0d;
        AABB grow = new AABB(centerX - halfWidth, getFloorLevel(reusablePos.set(centerX, y + 1, centerZ)) + 0.001d, centerZ - halfWidth, centerX + halfWidth, (this.mob.getBbHeight() + getFloorLevel(reusablePos.set(nodeAbove.x, nodeAbove.y, nodeAbove.z))) - 0.002d, centerZ + halfWidth);
        if (hasCollisions(grow)) {
            return null;
        }
        return nodeAbove;
    }

    private Node tryFindFirstNonWaterBelow(final int x, int y, final int z, Node best) {
        while (true) {
            y--;
            if (y > this.mob.level().getMinY()) {
                PathType pathTypeLocal = getCachedPathType(x, y, z);
                if (pathTypeLocal == PathType.WATER) {
                    best = getNodeAndUpdateCostToMax(x, y, z, pathTypeLocal, this.mob.getPathfindingMalus(pathTypeLocal));
                } else {
                    return best;
                }
            } else {
                return best;
            }
        }
    }

    private Node tryFindFirstGroundNodeBelow(final int x, final int y, final int z) {
        for (int currentY = y - 1; currentY >= this.mob.level().getMinY(); currentY--) {
            if (y - currentY > this.mob.getMaxFallDistance()) {
                return getBlockedNode(x, currentY, z);
            }
            PathType pathType = getCachedPathType(x, currentY, z);
            float pathCost = this.mob.getPathfindingMalus(pathType);
            if (pathType != PathType.OPEN) {
                if (pathCost >= 0.0f) {
                    return getNodeAndUpdateCostToMax(x, currentY, z, pathType, pathCost);
                } else {
                    return getBlockedNode(x, currentY, z);
                }
            }
        }
        return getBlockedNode(x, y, z);
    }

    private boolean hasCollisions(final AABB aabb) {
        return this.collisionCache.computeIfAbsent(aabb, bb -> {
            return !this.currentContext.level().noCollision(this.mob, aabb);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public PathType getCachedPathType(final int x, final int y, final int z) {
        return (PathType) this.pathTypesByPosCacheByMob.computeIfAbsent(BlockPos.asLong(x, y, z), k -> {
            return getPathTypeOfMob(this.currentContext, x, y, z, this.mob);
        });
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathTypeOfMob(final PathfindingContext context, final int x, final int y, final int z, final Mob mob) {
        Set<PathType> blockTypes = getPathTypeWithinMobBB(context, x, y, z);
        if (blockTypes.size() == 1) {
            return blockTypes.iterator().next();
        }
        if (blockTypes.contains(PathType.FENCE)) {
            return PathType.FENCE;
        }
        if (blockTypes.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL;
        }
        PathType highestMalusPathTypeWithinBB = PathType.BLOCKED;
        float highestMalusWithinBB = mob.getPathfindingMalus(highestMalusPathTypeWithinBB);
        for (PathType pathType : blockTypes) {
            float malusForPathType = mob.getPathfindingMalus(pathType);
            if (malusForPathType < 0.0f) {
                return pathType;
            }
            if (malusForPathType >= highestMalusWithinBB) {
                highestMalusWithinBB = malusForPathType;
                highestMalusPathTypeWithinBB = pathType;
            }
        }
        PathType currentNodePathType = getPathType(context, x, y, z);
        boolean isLargeMob = this.entityWidth > 1;
        if (isLargeMob) {
            boolean isCurrentNodeCheaper = mob.getPathfindingMalus(currentNodePathType) < highestMalusWithinBB;
            boolean capMalusDueToCheapNode = isCurrentNodeCheaper && mob.getPathfindingMalus(PathType.BIG_MOBS_CLOSE_TO_DANGER) < highestMalusWithinBB;
            if (capMalusDueToCheapNode) {
                return PathType.BIG_MOBS_CLOSE_TO_DANGER;
            }
            return highestMalusPathTypeWithinBB;
        } else if (currentNodePathType == PathType.OPEN && highestMalusPathTypeWithinBB != PathType.OPEN && highestMalusWithinBB == 0.0f) {
            return PathType.OPEN;
        } else {
            return highestMalusPathTypeWithinBB;
        }
    }

    public Set<PathType> getPathTypeWithinMobBB(final PathfindingContext context, final int x, final int y, final int z) {
        EnumSet<PathType> blockTypes = EnumSet.noneOf(PathType.class);
        for (int dx = 0; dx < this.entityWidth; dx++) {
            for (int dy = 0; dy < this.entityHeight; dy++) {
                for (int dz = 0; dz < this.entityDepth; dz++) {
                    int xx = dx + x;
                    int yy = dy + y;
                    int zz = dz + z;
                    PathType blockType = getPathType(context, xx, yy, zz);
                    BlockPos mobPosition = this.mob.blockPosition();
                    boolean canPassDoors = canPassDoors();
                    if (blockType == PathType.DOOR_WOOD_CLOSED && canOpenDoors() && canPassDoors) {
                        blockType = PathType.WALKABLE_DOOR;
                    }
                    if (blockType == PathType.DOOR_OPEN && !canPassDoors) {
                        blockType = PathType.BLOCKED;
                    }
                    if (blockType == PathType.RAIL && getPathType(context, mobPosition.getX(), mobPosition.getY(), mobPosition.getZ()) != PathType.RAIL && getPathType(context, mobPosition.getX(), mobPosition.getY() - 1, mobPosition.getZ()) != PathType.RAIL) {
                        blockType = PathType.UNPASSABLE_RAIL;
                    }
                    blockTypes.add(blockType);
                }
            }
        }
        return blockTypes;
    }

    @Override // net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        return getPathTypeStatic(context, new BlockPos.MutableBlockPos(x, y, z));
    }

    public static PathType getPathTypeStatic(final Mob mob, final BlockPos pos) {
        return getPathTypeStatic(new PathfindingContext(mob.level(), mob), pos.mutable());
    }

    public static PathType getPathTypeStatic(final PathfindingContext context, final BlockPos.MutableBlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        PathType blockPathType = context.getPathTypeFromState(x, y, z);
        if (blockPathType != PathType.OPEN || y < context.level().getMinY() + 1) {
            return blockPathType;
        }
        switch (context.getPathTypeFromState(x, y - 1, z)) {
            case OPEN:
            case WATER:
            case LAVA:
            case WALKABLE:
                return PathType.OPEN;
            case FIRE:
                return PathType.FIRE;
            case DAMAGING:
                return PathType.DAMAGING;
            case STICKY:
                return PathType.STICKY;
            case POWDER_SNOW:
                return PathType.ON_TOP_OF_POWDER_SNOW;
            case DAMAGE_CAUTIOUS:
                return PathType.DAMAGE_CAUTIOUS;
            case DROP_DOWN:
                return PathType.ON_TOP_OF_DROP_DOWN;
            default:
                return checkNeighbourBlocks(context, x, y, z, PathType.WALKABLE);
        }
    }

    public static PathType checkNeighbourBlocks(final PathfindingContext context, final int x, final int y, final int z, final PathType blockPathType) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx != 0 || dz != 0) {
                        PathType pathType = context.getPathTypeFromState(x + dx, y + dy, z + dz);
                        if (pathType == PathType.DAMAGING) {
                            return PathType.DAMAGING_IN_NEIGHBOR;
                        }
                        if (pathType == PathType.FIRE || pathType == PathType.LAVA) {
                            return PathType.FIRE_IN_NEIGHBOR;
                        }
                        if (pathType == PathType.WATER) {
                            return PathType.WATER_BORDER;
                        }
                        if (pathType == PathType.DAMAGE_CAUTIOUS) {
                            return PathType.DAMAGE_CAUTIOUS;
                        }
                    }
                }
            }
        }
        return blockPathType;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static PathType getPathTypeFromState(final BlockGetter level, final BlockPos pos) {
        PathType[] values;
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        for (PathType pathType : PathType.values()) {
            if (pathType.isForState(blockState)) {
                return pathType;
            }
        }
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.is((TagKey) FluidTags.LAVA)) {
            return PathType.LAVA;
        }
        if (isBurningBlock(blockState)) {
            return PathType.FIRE;
        }
        if (block instanceof DoorBlock) {
            DoorBlock door = (DoorBlock) block;
            if (((Boolean) blockState.getValue(DoorBlock.OPEN)).booleanValue()) {
                return PathType.DOOR_OPEN;
            }
            return door.type().canOpenByHand() ? PathType.DOOR_WOOD_CLOSED : PathType.DOOR_IRON_CLOSED;
        } else if (blockState.is((TagKey) BlockTags.FENCES) || blockState.is((TagKey) BlockTags.WALLS) || ((block instanceof FenceGateBlock) && !((Boolean) blockState.getValue(FenceGateBlock.OPEN)).booleanValue())) {
            return PathType.FENCE;
        } else {
            if (!blockState.isPathfindable(PathComputationType.LAND)) {
                return PathType.BLOCKED;
            }
            if (fluidState.is((TagKey) FluidTags.WATER)) {
                return PathType.WATER;
            }
            return PathType.OPEN;
        }
    }
}
