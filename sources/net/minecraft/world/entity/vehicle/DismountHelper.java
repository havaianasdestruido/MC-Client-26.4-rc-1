package net.minecraft.world.entity.vehicle;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/DismountHelper.class */
public class DismountHelper {
    /* JADX WARN: Type inference failed for: r0v7, types: [int[], int[][]] */
    public static int[][] offsetsForDirection(final Direction forward) {
        Direction right = forward.getClockWise();
        Direction left = right.getOpposite();
        Direction back = forward.getOpposite();
        return new int[]{new int[]{right.getStepX(), right.getStepZ()}, new int[]{left.getStepX(), left.getStepZ()}, new int[]{back.getStepX() + right.getStepX(), back.getStepZ() + right.getStepZ()}, new int[]{back.getStepX() + left.getStepX(), back.getStepZ() + left.getStepZ()}, new int[]{forward.getStepX() + right.getStepX(), forward.getStepZ() + right.getStepZ()}, new int[]{forward.getStepX() + left.getStepX(), forward.getStepZ() + left.getStepZ()}, new int[]{back.getStepX(), back.getStepZ()}, new int[]{forward.getStepX(), forward.getStepZ()}};
    }

    public static boolean isBlockFloorValid(final double blockFloorHeight) {
        return !Double.isInfinite(blockFloorHeight) && blockFloorHeight < 1.0d;
    }

    public static boolean canDismountTo(final CollisionGetter level, final LivingEntity passenger, final AABB box) {
        Iterable<VoxelShape> blockCollisions = level.getBlockCollisions(passenger, box);
        for (VoxelShape collision : blockCollisions) {
            if (!collision.isEmpty()) {
                return false;
            }
        }
        if (!level.getWorldBorder().isWithinBounds(box)) {
            return false;
        }
        return true;
    }

    public static boolean canDismountTo(final CollisionGetter level, final Vec3 location, final LivingEntity passenger, final Pose dismountPose) {
        return canDismountTo(level, passenger, passenger.getLocalBoundsForPose(dismountPose).move(location));
    }

    public static VoxelShape nonClimbableShape(final BlockGetter level, final BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.is((TagKey) BlockTags.CLIMBABLE) || ((blockState.getBlock() instanceof TrapDoorBlock) && ((Boolean) blockState.getValue(TrapDoorBlock.OPEN)).booleanValue())) {
            return Shapes.empty();
        }
        return blockState.getCollisionShape(level, pos);
    }

    public static double findCeilingFrom(final BlockPos pos, final int blocks, final Function<BlockPos, VoxelShape> shapeGetter) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int y = 0;
        while (y < blocks) {
            VoxelShape collisionShape = shapeGetter.apply(cursor);
            if (!collisionShape.isEmpty()) {
                return pos.getY() + y + collisionShape.min(Direction.Axis.Y);
            }
            y++;
            cursor.move(Direction.UP);
        }
        return Double.POSITIVE_INFINITY;
    }

    public static Vec3 findSafeDismountLocation(final EntityType<?> type, final CollisionGetter level, final BlockPos blockPos, final boolean checkDangerous) {
        if (checkDangerous && type.isBlockDangerous(level.getBlockState(blockPos))) {
            return null;
        }
        double floorHeight = level.getBlockFloorHeight(nonClimbableShape(level, blockPos), () -> {
            return nonClimbableShape(level, blockPos.below());
        });
        if (!isBlockFloorValid(floorHeight)) {
            return null;
        }
        if (checkDangerous && floorHeight <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && type.isBlockDangerous(level.getBlockState(blockPos.below()))) {
            return null;
        }
        Vec3 position = Vec3.upFromBottomCenterOf(blockPos, floorHeight);
        AABB aabb = type.getDimensions().makeBoundingBox(position);
        Iterable<VoxelShape> worldCollisions = level.getBlockCollisions(null, aabb);
        for (VoxelShape shape : worldCollisions) {
            if (!shape.isEmpty()) {
                return null;
            }
        }
        if ((type == EntityTypes.PLAYER && (level.getBlockState(blockPos).is((TagKey) BlockTags.INVALID_SPAWN_INSIDE) || level.getBlockState(blockPos.above()).is((TagKey) BlockTags.INVALID_SPAWN_INSIDE))) || !level.getWorldBorder().isWithinBounds(aabb)) {
            return null;
        }
        return position;
    }
}
