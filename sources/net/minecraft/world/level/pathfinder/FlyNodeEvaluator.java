package net.minecraft.world.level.pathfinder;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/pathfinder/FlyNodeEvaluator.class */
public class FlyNodeEvaluator extends WalkNodeEvaluator {
    private final Long2ObjectMap<PathType> pathTypeByPosCache = new Long2ObjectOpenHashMap();
    private static final float SMALL_MOB_SIZE = 1.0f;
    private static final float SMALL_MOB_INFLATED_START_NODE_BOUNDING_BOX = 1.1f;
    private static final int MAX_START_NODE_CANDIDATES = 10;

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public void prepare(final PathNavigationRegion level, final Mob entity) {
        super.prepare(level, entity);
        this.pathTypeByPosCache.clear();
        entity.onPathfindingStart();
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public void done() {
        this.mob.onPathfindingDone();
        this.pathTypeByPosCache.clear();
        super.done();
    }

    /* JADX WARN: Incorrect condition in loop: B:8:0x0041 */
    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public net.minecraft.world.level.pathfinder.Node getStart() {
        /*
            r9 = this;
            r0 = r9
            boolean r0 = r0.canFloat()
            if (r0 == 0) goto L6b
            r0 = r9
            net.minecraft.world.entity.Mob r0 = r0.mob
            boolean r0 = r0.isInWater()
            if (r0 == 0) goto L6b
            r0 = r9
            net.minecraft.world.entity.Mob r0 = r0.mob
            int r0 = r0.getBlockY()
            r10 = r0
            net.minecraft.core.BlockPos$MutableBlockPos r0 = new net.minecraft.core.BlockPos$MutableBlockPos
            r1 = r0
            r2 = r9
            net.minecraft.world.entity.Mob r2 = r2.mob
            double r2 = r2.getX()
            r3 = r10
            double r3 = (double) r3
            r4 = r9
            net.minecraft.world.entity.Mob r4 = r4.mob
            double r4 = r4.getZ()
            r1.<init>(r2, r3, r4)
            r11 = r0
            r0 = r9
            net.minecraft.world.level.pathfinder.PathfindingContext r0 = r0.currentContext
            r1 = r11
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r12 = r0
        L3a:
            r0 = r12
            net.minecraft.world.level.block.Block r1 = net.minecraft.world.level.block.Blocks.WATER
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L68
            int r10 = r10 + 1
            r0 = r11
            r1 = r9
            net.minecraft.world.entity.Mob r1 = r1.mob
            double r1 = r1.getX()
            r2 = r10
            double r2 = (double) r2
            r3 = r9
            net.minecraft.world.entity.Mob r3 = r3.mob
            double r3 = r3.getZ()
            net.minecraft.core.BlockPos$MutableBlockPos r0 = r0.set(r1, r2, r3)
            r0 = r9
            net.minecraft.world.level.pathfinder.PathfindingContext r0 = r0.currentContext
            r1 = r11
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r12 = r0
            goto L3a
        L68:
            goto L7a
        L6b:
            r0 = r9
            net.minecraft.world.entity.Mob r0 = r0.mob
            double r0 = r0.getY()
            r1 = 4602678819172646912(0x3fe0000000000000, double:0.5)
            double r0 = r0 + r1
            int r0 = net.minecraft.util.Mth.floor(r0)
            r10 = r0
        L7a:
            r0 = r9
            net.minecraft.world.entity.Mob r0 = r0.mob
            double r0 = r0.getX()
            r1 = r10
            double r1 = (double) r1
            r2 = r9
            net.minecraft.world.entity.Mob r2 = r2.mob
            double r2 = r2.getZ()
            net.minecraft.core.BlockPos r0 = net.minecraft.core.BlockPos.containing(r0, r1, r2)
            r11 = r0
            r0 = r9
            r1 = r11
            boolean r0 = r0.canStartAt(r1)
            if (r0 != 0) goto Lcb
            r0 = r9
            r1 = r9
            net.minecraft.world.entity.Mob r1 = r1.mob
            java.lang.Iterable r0 = r0.iteratePathfindingStartNodeCandidatePositions(r1)
            java.util.Iterator r0 = r0.iterator()
            r12 = r0
        La4:
            r0 = r12
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto Lcb
            r0 = r12
            java.lang.Object r0 = r0.next()
            net.minecraft.core.BlockPos r0 = (net.minecraft.core.BlockPos) r0
            r13 = r0
            r0 = r9
            r1 = r13
            boolean r0 = r0.canStartAt(r1)
            if (r0 == 0) goto Lc8
            r0 = r9
            r1 = r13
            net.minecraft.world.level.pathfinder.Node r0 = super.getStartNode(r1)
            return r0
        Lc8:
            goto La4
        Lcb:
            r0 = r9
            r1 = r11
            net.minecraft.world.level.pathfinder.Node r0 = super.getStartNode(r1)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.pathfinder.FlyNodeEvaluator.getStart():net.minecraft.world.level.pathfinder.Node");
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator
    protected boolean canStartAt(final BlockPos pos) {
        PathType blockPathType = getCachedPathType(pos.getX(), pos.getY(), pos.getZ());
        return this.mob.getPathfindingMalus(blockPathType) >= 0.0f;
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public Target getTarget(final double x, final double y, final double z) {
        return getTargetNodeAt(x, y, z);
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public int getNeighbors(final Node[] neighbors, final Node pos) {
        int count = 0;
        Node south = findAcceptedNode(pos.x, pos.y, pos.z + 1);
        if (isOpen(south)) {
            count = 0 + 1;
            neighbors[0] = south;
        }
        Node west = findAcceptedNode(pos.x - 1, pos.y, pos.z);
        if (isOpen(west)) {
            int i = count;
            count++;
            neighbors[i] = west;
        }
        Node east = findAcceptedNode(pos.x + 1, pos.y, pos.z);
        if (isOpen(east)) {
            int i2 = count;
            count++;
            neighbors[i2] = east;
        }
        Node north = findAcceptedNode(pos.x, pos.y, pos.z - 1);
        if (isOpen(north)) {
            int i3 = count;
            count++;
            neighbors[i3] = north;
        }
        Node up = findAcceptedNode(pos.x, pos.y + 1, pos.z);
        if (isOpen(up)) {
            int i4 = count;
            count++;
            neighbors[i4] = up;
        }
        Node down = findAcceptedNode(pos.x, pos.y - 1, pos.z);
        if (isOpen(down)) {
            int i5 = count;
            count++;
            neighbors[i5] = down;
        }
        Node southUp = findAcceptedNode(pos.x, pos.y + 1, pos.z + 1);
        if (isOpen(southUp) && hasMalus(south) && hasMalus(up)) {
            int i6 = count;
            count++;
            neighbors[i6] = southUp;
        }
        Node westUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z);
        if (isOpen(westUp) && hasMalus(west) && hasMalus(up)) {
            int i7 = count;
            count++;
            neighbors[i7] = westUp;
        }
        Node eastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z);
        if (isOpen(eastUp) && hasMalus(east) && hasMalus(up)) {
            int i8 = count;
            count++;
            neighbors[i8] = eastUp;
        }
        Node northUp = findAcceptedNode(pos.x, pos.y + 1, pos.z - 1);
        if (isOpen(northUp) && hasMalus(north) && hasMalus(up)) {
            int i9 = count;
            count++;
            neighbors[i9] = northUp;
        }
        Node southDown = findAcceptedNode(pos.x, pos.y - 1, pos.z + 1);
        if (isOpen(southDown) && hasMalus(south) && hasMalus(down)) {
            int i10 = count;
            count++;
            neighbors[i10] = southDown;
        }
        Node westDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z);
        if (isOpen(westDown) && hasMalus(west) && hasMalus(down)) {
            int i11 = count;
            count++;
            neighbors[i11] = westDown;
        }
        Node eastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z);
        if (isOpen(eastDown) && hasMalus(east) && hasMalus(down)) {
            int i12 = count;
            count++;
            neighbors[i12] = eastDown;
        }
        Node northDown = findAcceptedNode(pos.x, pos.y - 1, pos.z - 1);
        if (isOpen(northDown) && hasMalus(north) && hasMalus(down)) {
            int i13 = count;
            count++;
            neighbors[i13] = northDown;
        }
        Node northEast = findAcceptedNode(pos.x + 1, pos.y, pos.z - 1);
        if (isOpen(northEast) && hasMalus(north) && hasMalus(east)) {
            int i14 = count;
            count++;
            neighbors[i14] = northEast;
        }
        Node southEast = findAcceptedNode(pos.x + 1, pos.y, pos.z + 1);
        if (isOpen(southEast) && hasMalus(south) && hasMalus(east)) {
            int i15 = count;
            count++;
            neighbors[i15] = southEast;
        }
        Node northWest = findAcceptedNode(pos.x - 1, pos.y, pos.z - 1);
        if (isOpen(northWest) && hasMalus(north) && hasMalus(west)) {
            int i16 = count;
            count++;
            neighbors[i16] = northWest;
        }
        Node southWest = findAcceptedNode(pos.x - 1, pos.y, pos.z + 1);
        if (isOpen(southWest) && hasMalus(south) && hasMalus(west)) {
            int i17 = count;
            count++;
            neighbors[i17] = southWest;
        }
        Node northEastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z - 1);
        if (isOpen(northEastUp) && hasMalus(northEast) && hasMalus(north) && hasMalus(east) && hasMalus(up) && hasMalus(northUp) && hasMalus(eastUp)) {
            int i18 = count;
            count++;
            neighbors[i18] = northEastUp;
        }
        Node southEastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z + 1);
        if (isOpen(southEastUp) && hasMalus(southEast) && hasMalus(south) && hasMalus(east) && hasMalus(up) && hasMalus(southUp) && hasMalus(eastUp)) {
            int i19 = count;
            count++;
            neighbors[i19] = southEastUp;
        }
        Node northWestUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z - 1);
        if (isOpen(northWestUp) && hasMalus(northWest) && hasMalus(north) && hasMalus(west) && hasMalus(up) && hasMalus(northUp) && hasMalus(westUp)) {
            int i20 = count;
            count++;
            neighbors[i20] = northWestUp;
        }
        Node southWestUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z + 1);
        if (isOpen(southWestUp) && hasMalus(southWest) && hasMalus(south) && hasMalus(west) && hasMalus(up) && hasMalus(southUp) && hasMalus(westUp)) {
            int i21 = count;
            count++;
            neighbors[i21] = southWestUp;
        }
        Node northEastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z - 1);
        if (isOpen(northEastDown) && hasMalus(northEast) && hasMalus(north) && hasMalus(east) && hasMalus(down) && hasMalus(northDown) && hasMalus(eastDown)) {
            int i22 = count;
            count++;
            neighbors[i22] = northEastDown;
        }
        Node southEastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z + 1);
        if (isOpen(southEastDown) && hasMalus(southEast) && hasMalus(south) && hasMalus(east) && hasMalus(down) && hasMalus(southDown) && hasMalus(eastDown)) {
            int i23 = count;
            count++;
            neighbors[i23] = southEastDown;
        }
        Node northWestDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z - 1);
        if (isOpen(northWestDown) && hasMalus(northWest) && hasMalus(north) && hasMalus(west) && hasMalus(down) && hasMalus(northDown) && hasMalus(westDown)) {
            int i24 = count;
            count++;
            neighbors[i24] = northWestDown;
        }
        Node southWestDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z + 1);
        if (isOpen(southWestDown) && hasMalus(southWest) && hasMalus(south) && hasMalus(west) && hasMalus(down) && hasMalus(southDown) && hasMalus(westDown)) {
            int i25 = count;
            count++;
            neighbors[i25] = southWestDown;
        }
        return count;
    }

    private boolean hasMalus(final Node node) {
        return node != null && node.costMalus >= 0.0f;
    }

    private boolean isOpen(final Node node) {
        return (node == null || node.closed) ? false : true;
    }

    protected Node findAcceptedNode(final int x, final int y, final int z) {
        Node best = null;
        PathType pathType = getCachedPathType(x, y, z);
        float pathCost = this.mob.getPathfindingMalus(pathType);
        if (pathCost >= 0.0f) {
            best = getNode(x, y, z);
            best.type = pathType;
            best.costMalus = Math.max(best.costMalus, pathCost);
            if (pathType == PathType.WALKABLE) {
                best.costMalus += 1.0f;
            }
        }
        return best;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator
    public PathType getCachedPathType(final int x, final int y, final int z) {
        return (PathType) this.pathTypeByPosCache.computeIfAbsent(BlockPos.asLong(x, y, z), key -> {
            return getPathTypeOfMob(this.currentContext, x, y, z, this.mob);
        });
    }

    @Override // net.minecraft.world.level.pathfinder.WalkNodeEvaluator, net.minecraft.world.level.pathfinder.NodeEvaluator
    public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
        PathType blockPathType = context.getPathTypeFromState(x, y, z);
        if (blockPathType == PathType.OPEN && y >= context.level().getMinY() + 1) {
            BlockPos belowPos = new BlockPos(x, y - 1, z);
            PathType belowType = context.getPathTypeFromState(belowPos.getX(), belowPos.getY(), belowPos.getZ());
            if (belowType == PathType.FIRE || belowType == PathType.LAVA) {
                blockPathType = PathType.FIRE;
            } else if (belowType == PathType.DAMAGING) {
                blockPathType = PathType.DAMAGING;
            } else if (belowType == PathType.AVOID_IN_AIR) {
                blockPathType = PathType.AVOID_IN_AIR;
            } else if (belowType == PathType.FENCE) {
                if (!belowPos.equals(context.mobPosition())) {
                    blockPathType = PathType.FENCE;
                }
            } else {
                blockPathType = (belowType == PathType.WALKABLE || belowType == PathType.OPEN || belowType == PathType.WATER) ? PathType.OPEN : PathType.WALKABLE;
            }
        }
        if (blockPathType == PathType.WALKABLE || blockPathType == PathType.OPEN) {
            blockPathType = checkNeighbourBlocks(context, x, y, z, blockPathType);
        }
        return blockPathType;
    }

    private Iterable<BlockPos> iteratePathfindingStartNodeCandidatePositions(final Mob mob) {
        AABB boundingBox = mob.getBoundingBox();
        boolean isSmallMob = boundingBox.getSize() < 1.0d;
        if (!isSmallMob) {
            return List.of(BlockPos.containing(boundingBox.minX, mob.getBlockY(), boundingBox.minZ), BlockPos.containing(boundingBox.minX, mob.getBlockY(), boundingBox.maxZ), BlockPos.containing(boundingBox.maxX, mob.getBlockY(), boundingBox.minZ), BlockPos.containing(boundingBox.maxX, mob.getBlockY(), boundingBox.maxZ));
        }
        double zPadding = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.100000023841858d - boundingBox.getZsize());
        double xPadding = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.100000023841858d - boundingBox.getXsize());
        double yPadding = Math.max((double) RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.100000023841858d - boundingBox.getYsize());
        AABB inflatedBoundingBox = boundingBox.inflate(xPadding, yPadding, zPadding);
        return BlockPos.randomBetweenClosed(mob.getRandom(), 10, Mth.floor(inflatedBoundingBox.minX), Mth.floor(inflatedBoundingBox.minY), Mth.floor(inflatedBoundingBox.minZ), Mth.floor(inflatedBoundingBox.maxX), Mth.floor(inflatedBoundingBox.maxY), Mth.floor(inflatedBoundingBox.maxZ));
    }
}
