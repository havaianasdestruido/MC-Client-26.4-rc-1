package net.minecraft.world.level.block;

import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SelectableSlotContainer.class */
public interface SelectableSlotContainer {
    int getRows();

    int getColumns();

    default OptionalInt getHitSlot(final BlockHitResult hitResult, final Direction blockFacing) {
        return (OptionalInt) getRelativeHitCoordinatesForBlockFace(hitResult, blockFacing).map(hitCoords -> {
            int row = getSection(1.0f - hitCoords.y, getRows());
            int column = getSection(hitCoords.x, getColumns());
            return OptionalInt.of(column + (row * getColumns()));
        }).orElseGet(OptionalInt::empty);
    }

    private static Optional<Vec2> getRelativeHitCoordinatesForBlockFace(final BlockHitResult hitResult, final Direction blockFacing) {
        Direction hitDirection = hitResult.getDirection();
        if (blockFacing != hitDirection) {
            return Optional.empty();
        }
        BlockPos hitBlockPos = hitResult.getBlockPos().relative(hitDirection);
        Vec3 relativeHit = hitResult.getLocation().subtract(hitBlockPos.getX(), hitBlockPos.getY(), hitBlockPos.getZ());
        double relativeX = relativeHit.x();
        double relativeY = relativeHit.y();
        double relativeZ = relativeHit.z();
        switch (hitDirection) {
            case NORTH:
                return Optional.of(new Vec2((float) (1.0d - relativeX), (float) relativeY));
            case SOUTH:
                return Optional.of(new Vec2((float) relativeX, (float) relativeY));
            case WEST:
                return Optional.of(new Vec2((float) relativeZ, (float) relativeY));
            case EAST:
                return Optional.of(new Vec2((float) (1.0d - relativeZ), (float) relativeY));
            case DOWN:
            case UP:
                return Optional.empty();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private static int getSection(final float relativeCoordinate, final int maxSections) {
        float targetedPixel = relativeCoordinate * 16.0f;
        float sectionSize = 16.0f / maxSections;
        return Math.clamp(Mth.floor(targetedPixel / sectionSize), 0, maxSections - 1);
    }
}
