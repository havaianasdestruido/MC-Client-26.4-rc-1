package net.minecraft.world.level;

import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/CollisionGetter.class */
public interface CollisionGetter extends BlockGetter {
    WorldBorder getWorldBorder();

    BlockGetter getChunkForCollisions(int chunkX, int chunkZ);

    List<VoxelShape> getEntityCollisions(final Entity source, final AABB testArea);

    default boolean isUnobstructed(final Entity source, final VoxelShape shape) {
        return true;
    }

    default boolean isUnobstructed(final BlockState state, final BlockPos pos, final CollisionContext context) {
        VoxelShape shape = state.getCollisionShape(this, pos, context);
        return shape.isEmpty() || isUnobstructed(null, shape.move(pos));
    }

    default boolean isUnobstructed(final Entity ignore) {
        return isUnobstructed(ignore, Shapes.create(ignore.getBoundingBox()));
    }

    default boolean noCollision(final AABB aabb) {
        return noCollision(null, aabb);
    }

    default boolean noCollision(final Entity source) {
        return noCollision(source, source.getBoundingBox());
    }

    default boolean noCollision(final Entity entity, final AABB aabb) {
        return noCollision(entity, aabb, false);
    }

    default boolean noCollision(final double x, final double z, final AABB aabb) {
        return noCollision(x, z, aabb, false);
    }

    default boolean noCollision(final Entity entity, final AABB aabb, final boolean alwaysCollideWithFluids) {
        return noBlockCollision(entity, aabb, alwaysCollideWithFluids) && noEntityCollision(entity, aabb) && noBorderCollision(entity, aabb);
    }

    default boolean noCollision(final double x, final double z, final AABB aabb, final boolean alwaysCollideWithFluids) {
        return noBlockCollision(null, aabb, alwaysCollideWithFluids) && noEntityCollision(null, aabb) && noBorderCollision(x, z, aabb);
    }

    default boolean noBlockCollision(final Entity entity, final AABB aabb) {
        return noBlockCollision(entity, aabb, false);
    }

    default boolean noBlockCollision(final Entity entity, final AABB aabb, final boolean alwaysCollideWithFluids) {
        Iterable<VoxelShape> blockCollisions = alwaysCollideWithFluids ? getBlockAndLiquidCollisions(entity, aabb) : getBlockCollisions(entity, aabb);
        for (VoxelShape blockCollision : blockCollisions) {
            if (!blockCollision.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    default boolean noEntityCollision(final Entity entity, final AABB aabb) {
        return getEntityCollisions(entity, aabb).isEmpty();
    }

    default boolean noBorderCollision(final Entity entity, final AABB aabb) {
        return entity == null || noBorderCollision(entity.getX(), entity.getZ(), aabb);
    }

    default boolean noBorderCollision(final double x, final double z, final AABB aabb) {
        VoxelShape borderShape = borderCollision(x, z, aabb);
        return borderShape == null || !Shapes.joinIsNotEmpty(borderShape, Shapes.create(aabb), BooleanOp.AND);
    }

    default Iterable<VoxelShape> getCollisions(final Entity source, final AABB box) {
        List<VoxelShape> entityCollisions = getEntityCollisions(source, box);
        Iterable<VoxelShape> blockCollisions = getBlockCollisions(source, box);
        return entityCollisions.isEmpty() ? blockCollisions : Iterables.concat(entityCollisions, blockCollisions);
    }

    default Iterable<VoxelShape> getPreMoveCollisions(final Entity source, final AABB box, final Vec3 oldPos) {
        List<VoxelShape> entityCollisions = getEntityCollisions(source, box);
        Iterable<VoxelShape> blockCollisions = getBlockCollisionsFromContext(CollisionContext.withPosition(source, oldPos.y), box);
        return entityCollisions.isEmpty() ? blockCollisions : Iterables.concat(entityCollisions, blockCollisions);
    }

    default Iterable<VoxelShape> getBlockCollisions(final Entity source, final AABB box) {
        return getBlockCollisionsFromContext(source == null ? CollisionContext.empty() : CollisionContext.of(source), box);
    }

    default Iterable<VoxelShape> getBlockAndLiquidCollisions(final Entity source, final AABB box) {
        return getBlockCollisionsFromContext(source == null ? CollisionContext.emptyWithFluidCollisions() : CollisionContext.of(source, true), box);
    }

    default Iterable<VoxelShape> getBlockCollisionsFromContext(final CollisionContext source, final AABB box) {
        return () -> {
            return new BlockCollisions(this, source, box, false, p, shape -> {
                return shape;
            });
        };
    }

    private default VoxelShape borderCollision(final double x, final double z, final AABB box) {
        WorldBorder worldBorder = getWorldBorder();
        if (worldBorder.isInsideCloseToBorder(x, z, box)) {
            return worldBorder.getCollisionShape();
        }
        return null;
    }

    default BlockHitResult clipIncludingBorder(final ClipContext c) {
        BlockHitResult hitResult = clip(c);
        WorldBorder worldBorder = getWorldBorder();
        if (worldBorder.isWithinBounds(c.getFrom()) && !worldBorder.isWithinBounds(hitResult.getLocation())) {
            Vec3 delta = hitResult.getLocation().subtract(c.getFrom());
            Direction deltaDirection = Direction.getApproximateNearest(delta.x, delta.y, delta.z);
            Vec3 hit = worldBorder.clampVec3ToBound(hitResult.getLocation());
            return new BlockHitResult(hit, deltaDirection, BlockPos.containing(hit), false, true);
        }
        return hitResult;
    }

    default boolean collidesWithSuffocatingBlock(final Entity source, final AABB box) {
        BlockCollisions<VoxelShape> blockCollisions = new BlockCollisions<>(this, source, box, true, (BiFunction<BlockPos.MutableBlockPos, VoxelShape, VoxelShape>) p, shape -> {
            return shape;
        });
        while (blockCollisions.hasNext()) {
            if (!((VoxelShape) blockCollisions.next()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    default Optional<BlockPos> findSupportingBlock(final Entity source, final AABB box) {
        BlockPos mainSupport = null;
        double mainSupportDistance = Double.MAX_VALUE;
        BlockCollisions<BlockPos> blockCollisions = new BlockCollisions<>(this, source, box, false, (BiFunction<BlockPos.MutableBlockPos, VoxelShape, BlockPos>) pos, shape -> {
            return pos;
        });
        while (blockCollisions.hasNext()) {
            BlockPos pos2 = (BlockPos) blockCollisions.next();
            double distance = pos2.distToCenterSqr(source.position());
            if (distance < mainSupportDistance || (distance == mainSupportDistance && (mainSupport == null || mainSupport.compareTo((Vec3i) pos2) < 0))) {
                mainSupport = pos2.immutable();
                mainSupportDistance = distance;
            }
        }
        return Optional.ofNullable(mainSupport);
    }

    default Optional<Vec3> findFreePosition(final Entity source, final VoxelShape allowedCenters, final Vec3 preferredCenter, final double sizeX, final double sizeY, final double sizeZ) {
        if (allowedCenters.isEmpty()) {
            return Optional.empty();
        }
        AABB searchArea = allowedCenters.bounds().inflate(sizeX, sizeY, sizeZ);
        VoxelShape expandedCollisions = (VoxelShape) StreamSupport.stream(getBlockCollisions(source, searchArea).spliterator(), false).filter(shape -> {
            return getWorldBorder() == null || getWorldBorder().isWithinBounds(shape.bounds());
        }).flatMap(shape2 -> {
            return shape2.toAabbs().stream();
        }).map(aabb -> {
            return aabb.inflate(sizeX / 2.0d, sizeY / 2.0d, sizeZ / 2.0d);
        }).map(Shapes::create).reduce(Shapes.empty(), Shapes::or);
        VoxelShape freeSpots = Shapes.join(allowedCenters, expandedCollisions, BooleanOp.ONLY_FIRST);
        return freeSpots.closestPointTo(preferredCenter);
    }
}
