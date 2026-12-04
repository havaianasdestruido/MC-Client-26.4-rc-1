package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/BlockGetter.class */
public interface BlockGetter extends LevelHeightAccessor {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/BlockGetter$BlockStepVisitor.class */
    public interface BlockStepVisitor {
        boolean visit(BlockPos pos, int iteration);
    }

    BlockEntity getBlockEntity(BlockPos pos);

    BlockState getBlockState(final BlockPos pos);

    FluidState getFluidState(BlockPos pos);

    default <T extends BlockEntity> Optional<T> getBlockEntity(final BlockPos pos, final BlockEntityType<T> type) {
        BlockEntity blockEntity = getBlockEntity(pos);
        if (blockEntity == null || blockEntity.getType() != type) {
            return Optional.empty();
        }
        return Optional.of(blockEntity);
    }

    default int getLightEmission(final BlockPos pos) {
        return getBlockState(pos).getLightEmission();
    }

    default Stream<BlockState> getBlockStates(final AABB box) {
        return BlockPos.betweenClosedStream(box).map(this::getBlockState);
    }

    default BlockHitResult isBlockInLine(final ClipBlockStateContext c) {
        return (BlockHitResult) traverseBlocks(c.getFrom(), c.getTo(), c, context, pos -> {
            BlockState blockState = getBlockState(pos);
            Vec3 delta = context.getFrom().subtract(context.getTo());
            if (context.isTargetBlock().test(blockState)) {
                return new BlockHitResult(context.getTo(), Direction.getApproximateNearest(delta.x, delta.y, delta.z), BlockPos.containing(context.getTo()), false);
            }
            return null;
        }, context2 -> {
            Vec3 delta = context2.getFrom().subtract(context2.getTo());
            return BlockHitResult.miss(context2.getTo(), Direction.getApproximateNearest(delta.x, delta.y, delta.z), BlockPos.containing(context2.getTo()));
        });
    }

    default BlockHitResult clip(final ClipContext c) {
        return (BlockHitResult) traverseBlocks(c.getFrom(), c.getTo(), c, context, pos -> {
            BlockState blockState = getBlockState(pos);
            FluidState fluidState = getFluidState(pos);
            Vec3 from = context.getFrom();
            Vec3 to = context.getTo();
            VoxelShape blockShape = context.getBlockShape(blockState, this, pos);
            BlockHitResult blockResult = clipWithInteractionOverride(from, to, pos, blockShape, blockState);
            VoxelShape fluidShape = context.getFluidShape(fluidState, this, pos);
            BlockHitResult liquidResult = fluidShape.clip(from, to, pos);
            double blockDistanceSquared = blockResult == null ? Double.MAX_VALUE : context.getFrom().distanceToSqr(blockResult.getLocation());
            double liquidDistanceSquared = liquidResult == null ? Double.MAX_VALUE : context.getFrom().distanceToSqr(liquidResult.getLocation());
            return blockDistanceSquared <= liquidDistanceSquared ? blockResult : liquidResult;
        }, context2 -> {
            Vec3 delta = context2.getFrom().subtract(context2.getTo());
            return BlockHitResult.miss(context2.getTo(), Direction.getApproximateNearest(delta.x, delta.y, delta.z), BlockPos.containing(context2.getTo()));
        });
    }

    default BlockHitResult clipWithInteractionOverride(final Vec3 from, final Vec3 to, final BlockPos pos, final VoxelShape blockShape, final BlockState blockState) {
        BlockHitResult hitOverride;
        BlockHitResult result = blockShape.clip(from, to, pos);
        if (result != null && (hitOverride = blockState.getInteractionShape(this, pos).clip(from, to, pos)) != null && hitOverride.getLocation().subtract(from).lengthSqr() < result.getLocation().subtract(from).lengthSqr()) {
            return result.withDirection(hitOverride.getDirection());
        }
        return result;
    }

    default double getBlockFloorHeight(final VoxelShape blockShape, final Supplier<VoxelShape> belowBlockShape) {
        if (!blockShape.isEmpty()) {
            return blockShape.max(Direction.Axis.Y);
        }
        double belowFloor = belowBlockShape.get().max(Direction.Axis.Y);
        if (belowFloor >= 1.0d) {
            return belowFloor - 1.0d;
        }
        return Double.NEGATIVE_INFINITY;
    }

    default double getBlockFloorHeight(final BlockPos pos) {
        return getBlockFloorHeight(getBlockState(pos).getCollisionShape(this, pos), () -> {
            BlockPos below = pos.below();
            return getBlockState(below).getCollisionShape(this, below);
        });
    }

    static <T, C> T traverseBlocks(final Vec3 from, final Vec3 to, final C context, final BiFunction<C, BlockPos, T> consumer, final Function<C, T> missFactory) {
        T result;
        if (from.equals(to)) {
            return missFactory.apply(context);
        }
        double toX = Mth.lerp(-1.0E-7d, to.x, from.x);
        double toY = Mth.lerp(-1.0E-7d, to.y, from.y);
        double toZ = Mth.lerp(-1.0E-7d, to.z, from.z);
        double fromX = Mth.lerp(-1.0E-7d, from.x, to.x);
        double fromY = Mth.lerp(-1.0E-7d, from.y, to.y);
        double fromZ = Mth.lerp(-1.0E-7d, from.z, to.z);
        int currentBlockX = Mth.floor(fromX);
        int currentBlockY = Mth.floor(fromY);
        int currentBlockZ = Mth.floor(fromZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(currentBlockX, currentBlockY, currentBlockZ);
        T first = consumer.apply(context, pos);
        if (first != null) {
            return first;
        }
        double dx = toX - fromX;
        double dy = toY - fromY;
        double dz = toZ - fromZ;
        int signX = Mth.sign(dx);
        int signY = Mth.sign(dy);
        int signZ = Mth.sign(dz);
        double tDeltaX = signX == 0 ? Double.MAX_VALUE : signX / dx;
        double tDeltaY = signY == 0 ? Double.MAX_VALUE : signY / dy;
        double tDeltaZ = signZ == 0 ? Double.MAX_VALUE : signZ / dz;
        double tX = tDeltaX * (signX > 0 ? 1.0d - Mth.frac(fromX) : Mth.frac(fromX));
        double tY = tDeltaY * (signY > 0 ? 1.0d - Mth.frac(fromY) : Mth.frac(fromY));
        double tZ = tDeltaZ * (signZ > 0 ? 1.0d - Mth.frac(fromZ) : Mth.frac(fromZ));
        do {
            if (tX <= 1.0d || tY <= 1.0d || tZ <= 1.0d) {
                if (tX < tY) {
                    if (tX < tZ) {
                        currentBlockX += signX;
                        tX += tDeltaX;
                    } else {
                        currentBlockZ += signZ;
                        tZ += tDeltaZ;
                    }
                } else if (tY < tZ) {
                    currentBlockY += signY;
                    tY += tDeltaY;
                } else {
                    currentBlockZ += signZ;
                    tZ += tDeltaZ;
                }
                result = consumer.apply(context, pos.set(currentBlockX, currentBlockY, currentBlockZ));
            } else {
                return missFactory.apply(context);
            }
        } while (result == null);
        return result;
    }

    static boolean forEachBlockIntersectedBetween(final Vec3 from, final Vec3 to, final AABB aabbAtTarget, final BlockStepVisitor visitor) {
        Vec3 travel = to.subtract(from);
        if (travel.lengthSqr() < Mth.square(1.0E-5f)) {
            for (BlockPos blockPos : BlockPos.betweenClosed(aabbAtTarget)) {
                if (!visitor.visit(blockPos, 0)) {
                    return false;
                }
            }
            return true;
        }
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        for (BlockPos blockPos2 : BlockPos.betweenCornersInDirection(aabbAtTarget.move(travel.scale(-1.0d)), travel)) {
            if (!visitor.visit(blockPos2, 0)) {
                return false;
            }
            longOpenHashSet.add(blockPos2.asLong());
        }
        int iterations = addCollisionsAlongTravel(longOpenHashSet, travel, aabbAtTarget, visitor);
        if (iterations < 0) {
            return false;
        }
        for (BlockPos blockPos3 : BlockPos.betweenCornersInDirection(aabbAtTarget, travel)) {
            if (longOpenHashSet.add(blockPos3.asLong()) && !visitor.visit(blockPos3, iterations + 1)) {
                return false;
            }
        }
        return true;
    }

    private static int addCollisionsAlongTravel(final LongSet visitedBlocks, final Vec3 deltaMove, final AABB aabbAtTarget, final BlockStepVisitor visitor) {
        double boxSizeX = aabbAtTarget.getXsize();
        double boxSizeY = aabbAtTarget.getYsize();
        double boxSizeZ = aabbAtTarget.getZsize();
        Vec3i cornerDir = getFurthestCorner(deltaMove);
        Vec3 toCenter = aabbAtTarget.getCenter();
        Vec3 toCorner = new Vec3(toCenter.x() + (boxSizeX * 0.5d * cornerDir.getX()), toCenter.y() + (boxSizeY * 0.5d * cornerDir.getY()), toCenter.z() + (boxSizeZ * 0.5d * cornerDir.getZ()));
        Vec3 fromCorner = toCorner.subtract(deltaMove);
        int cornerVisitedBlockX = Mth.floor(fromCorner.x);
        int cornerVisitedBlockY = Mth.floor(fromCorner.y);
        int cornerVisitedBlockZ = Mth.floor(fromCorner.z);
        int signX = Mth.sign(deltaMove.x);
        int signY = Mth.sign(deltaMove.y);
        int signZ = Mth.sign(deltaMove.z);
        double tDeltaX = signX == 0 ? Double.MAX_VALUE : signX / deltaMove.x;
        double tDeltaY = signY == 0 ? Double.MAX_VALUE : signY / deltaMove.y;
        double tDeltaZ = signZ == 0 ? Double.MAX_VALUE : signZ / deltaMove.z;
        double tX = tDeltaX * (signX > 0 ? 1.0d - Mth.frac(fromCorner.x) : Mth.frac(fromCorner.x));
        double tY = tDeltaY * (signY > 0 ? 1.0d - Mth.frac(fromCorner.y) : Mth.frac(fromCorner.y));
        double tZ = tDeltaZ * (signZ > 0 ? 1.0d - Mth.frac(fromCorner.z) : Mth.frac(fromCorner.z));
        int iterations = 0;
        while (true) {
            if (tX <= 1.0d || tY <= 1.0d || tZ <= 1.0d) {
                if (tX < tY) {
                    if (tX < tZ) {
                        cornerVisitedBlockX += signX;
                        tX += tDeltaX;
                    } else {
                        cornerVisitedBlockZ += signZ;
                        tZ += tDeltaZ;
                    }
                } else if (tY < tZ) {
                    cornerVisitedBlockY += signY;
                    tY += tDeltaY;
                } else {
                    cornerVisitedBlockZ += signZ;
                    tZ += tDeltaZ;
                }
                Optional<Vec3> hitPointOpt = AABB.clip(cornerVisitedBlockX, cornerVisitedBlockY, cornerVisitedBlockZ, cornerVisitedBlockX + 1, cornerVisitedBlockY + 1, cornerVisitedBlockZ + 1, fromCorner, toCorner);
                if (!hitPointOpt.isEmpty()) {
                    iterations++;
                    Vec3 hitPoint = hitPointOpt.get();
                    double cornerHitX = Math.clamp(hitPoint.x, cornerVisitedBlockX + 9.999999747378752E-6d, (cornerVisitedBlockX + 1.0d) - 9.999999747378752E-6d);
                    double cornerHitY = Math.clamp(hitPoint.y, cornerVisitedBlockY + 9.999999747378752E-6d, (cornerVisitedBlockY + 1.0d) - 9.999999747378752E-6d);
                    double cornerHitZ = Math.clamp(hitPoint.z, cornerVisitedBlockZ + 9.999999747378752E-6d, (cornerVisitedBlockZ + 1.0d) - 9.999999747378752E-6d);
                    int oppositeCornerX = Mth.floor(cornerHitX - (boxSizeX * cornerDir.getX()));
                    int oppositeCornerY = Mth.floor(cornerHitY - (boxSizeY * cornerDir.getY()));
                    int oppositeCornerZ = Mth.floor(cornerHitZ - (boxSizeZ * cornerDir.getZ()));
                    for (BlockPos pos : BlockPos.betweenCornersInDirection(cornerVisitedBlockX, cornerVisitedBlockY, cornerVisitedBlockZ, oppositeCornerX, oppositeCornerY, oppositeCornerZ, deltaMove)) {
                        if (visitedBlocks.add(pos.asLong()) && !visitor.visit(pos, iterations)) {
                            return -1;
                        }
                    }
                    continue;
                }
            } else {
                return iterations;
            }
        }
    }

    private static Vec3i getFurthestCorner(final Vec3 direction) {
        double xDot = Math.abs(Vec3.X_AXIS.dot(direction));
        double yDot = Math.abs(Vec3.Y_AXIS.dot(direction));
        double zDot = Math.abs(Vec3.Z_AXIS.dot(direction));
        int xSign = direction.x >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? 1 : -1;
        int ySign = direction.y >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? 1 : -1;
        int zSign = direction.z >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? 1 : -1;
        if (xDot <= yDot && xDot <= zDot) {
            return new Vec3i(-xSign, -zSign, ySign);
        }
        if (yDot <= zDot) {
            return new Vec3i(zSign, -ySign, -xSign);
        }
        return new Vec3i(-ySign, xSign, -zSign);
    }
}
