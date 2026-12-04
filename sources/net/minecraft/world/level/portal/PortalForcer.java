package net.minecraft.world.level.portal;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

/* loaded from: client (1).jar:net/minecraft/world/level/portal/PortalForcer.class */
public class PortalForcer {
    public static final int TICKET_RADIUS = 3;
    private static final int NETHER_PORTAL_RADIUS = 16;
    private static final int OVERWORLD_PORTAL_RADIUS = 128;
    private static final int FRAME_HEIGHT = 5;
    private static final int FRAME_WIDTH = 4;
    private static final int FRAME_BOX = 3;
    private static final int FRAME_HEIGHT_START = -1;
    private static final int FRAME_HEIGHT_END = 4;
    private static final int FRAME_WIDTH_START = -1;
    private static final int FRAME_WIDTH_END = 3;
    private static final int FRAME_BOX_START = -1;
    private static final int FRAME_BOX_END = 2;
    private static final int NOTHING_FOUND = -1;
    private final ServerLevel level;

    public PortalForcer(final ServerLevel level) {
        this.level = level;
    }

    public Optional<BlockPos> findClosestPortalPosition(final BlockPos approximateExitPos, final boolean toNether, final WorldBorder worldBorder) {
        PoiManager poiManager = this.level.getPoiManager();
        int radius = toNether ? 16 : 128;
        poiManager.ensureLoadedAndValid(this.level, approximateExitPos, radius);
        Stream<R> map = poiManager.getInSquare(type -> {
            return type.is(PoiTypeIds.NETHER_PORTAL);
        }, approximateExitPos, radius, PoiManager.Occupancy.ANY).map((v0) -> {
            return v0.getPos();
        });
        Objects.requireNonNull(worldBorder);
        return map.filter(this::isWithinBounds).filter(pos -> {
            return this.level.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
        }).min(Comparator.comparingDouble(p -> {
            return p.distSqr(approximateExitPos);
        }).thenComparingInt((v0) -> {
            return v0.getY();
        }));
    }

    public Optional<BlockUtil.FoundRectangle> createPortal(final BlockPos origin, final Direction.Axis portalAxis) {
        int deltaY;
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, portalAxis);
        double closestFullDistanceSqr = -1.0d;
        BlockPos closestFullPosition = null;
        double closestPartialDistanceSqr = -1.0d;
        BlockPos closestPartialPosition = null;
        WorldBorder worldBorder = this.level.getWorldBorder();
        int maxPlaceableY = Math.min(this.level.getMaxY(), (this.level.getMinY() + this.level.getLogicalHeight()) - 1);
        BlockPos.MutableBlockPos mutable = origin.mutable();
        for (BlockPos.MutableBlockPos columnPos : BlockPos.spiralAround(origin, 16, Direction.EAST, Direction.SOUTH)) {
            int height = Math.min(maxPlaceableY, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, columnPos.getX(), columnPos.getZ()));
            if (worldBorder.isWithinBounds(columnPos) && worldBorder.isWithinBounds(columnPos.move(direction, 1))) {
                columnPos.move(direction.getOpposite(), 1);
                int y = height;
                while (y >= this.level.getMinY()) {
                    columnPos.setY(y);
                    if (canPortalReplaceBlock(columnPos)) {
                        int firstEmptyY = y;
                        while (y > this.level.getMinY() && canPortalReplaceBlock(columnPos.move(Direction.DOWN))) {
                            y--;
                        }
                        if (y + 4 <= maxPlaceableY && ((deltaY = firstEmptyY - y) <= 0 || deltaY >= 3)) {
                            columnPos.setY(y);
                            if (canHostFrame(columnPos, mutable, direction, 0)) {
                                double distance = origin.distSqr(columnPos);
                                if (canHostFrame(columnPos, mutable, direction, -1) && canHostFrame(columnPos, mutable, direction, 1) && (closestFullDistanceSqr == -1.0d || closestFullDistanceSqr > distance)) {
                                    closestFullDistanceSqr = distance;
                                    closestFullPosition = columnPos.immutable();
                                }
                                if (closestFullDistanceSqr == -1.0d && (closestPartialDistanceSqr == -1.0d || closestPartialDistanceSqr > distance)) {
                                    closestPartialDistanceSqr = distance;
                                    closestPartialPosition = columnPos.immutable();
                                }
                            }
                        }
                    }
                    y--;
                }
            }
        }
        if (closestFullDistanceSqr == -1.0d && closestPartialDistanceSqr != -1.0d) {
            closestFullPosition = closestPartialPosition;
            closestFullDistanceSqr = closestPartialDistanceSqr;
        }
        if (closestFullDistanceSqr == -1.0d) {
            int minStartY = Math.max(this.level.getMinY() - (-1), 70);
            int maxStartY = maxPlaceableY - 9;
            if (maxStartY < minStartY) {
                return Optional.empty();
            }
            BlockPos closestFullPosition2 = new BlockPos(origin.getX() - (direction.getStepX() * 1), Math.clamp(origin.getY(), minStartY, maxStartY), origin.getZ() - (direction.getStepZ() * 1)).immutable();
            closestFullPosition = worldBorder.clampToBounds(closestFullPosition2);
            Direction clockWise = direction.getClockWise();
            for (int box = -1; box < 2; box++) {
                for (int width = 0; width < 2; width++) {
                    int height2 = -1;
                    while (height2 < 3) {
                        BlockState blockState = height2 < 0 ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        mutable.setWithOffset(closestFullPosition, (width * direction.getStepX()) + (box * clockWise.getStepX()), height2, (width * direction.getStepZ()) + (box * clockWise.getStepZ()));
                        this.level.setBlockAndUpdate(mutable, blockState);
                        height2++;
                    }
                }
            }
        }
        for (int width2 = -1; width2 < 3; width2++) {
            for (int height3 = -1; height3 < 4; height3++) {
                if (width2 == -1 || width2 == 2 || height3 == -1 || height3 == 3) {
                    mutable.setWithOffset(closestFullPosition, width2 * direction.getStepX(), height3, width2 * direction.getStepZ());
                    this.level.setBlockAndUpdate(mutable, Blocks.OBSIDIAN.defaultBlockState());
                }
            }
        }
        BlockState portalBlockState = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, portalAxis);
        for (int width3 = 0; width3 < 2; width3++) {
            for (int height4 = 0; height4 < 3; height4++) {
                mutable.setWithOffset(closestFullPosition, width3 * direction.getStepX(), height4, width3 * direction.getStepZ());
                this.level.setBlock(mutable, portalBlockState, 18);
            }
        }
        return Optional.of(new BlockUtil.FoundRectangle(closestFullPosition.immutable(), 2, 3));
    }

    private boolean canPortalReplaceBlock(final BlockPos.MutableBlockPos pos) {
        BlockState blockState = this.level.getBlockState(pos);
        return blockState.canBeReplaced() && blockState.getFluidState().isEmpty();
    }

    private boolean canHostFrame(final BlockPos origin, final BlockPos.MutableBlockPos mutable, final Direction direction, final int offset) {
        Direction clockWise = direction.getClockWise();
        for (int width = -1; width < 3; width++) {
            for (int height = -1; height < 4; height++) {
                mutable.setWithOffset(origin, (direction.getStepX() * width) + (clockWise.getStepX() * offset), height, (direction.getStepZ() * width) + (clockWise.getStepZ() * offset));
                if (height < 0 && !this.level.getBlockState(mutable).isSolid()) {
                    return false;
                }
                if (height >= 0 && !canPortalReplaceBlock(mutable)) {
                    return false;
                }
            }
        }
        return true;
    }
}
