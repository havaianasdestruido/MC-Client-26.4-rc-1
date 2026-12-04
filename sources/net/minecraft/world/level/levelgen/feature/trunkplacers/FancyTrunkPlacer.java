package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/FancyTrunkPlacer.class */
public class FancyTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<FancyTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return trunkPlacerParts(i).apply(i, (v1, v2, v3) -> {
            return new FancyTrunkPlacer(v1, v2, v3);
        });
    });
    private static final double TRUNK_HEIGHT_SCALE = 0.618d;
    private static final double CLUSTER_DENSITY_MAGIC = 1.382d;
    private static final double BRANCH_SLOPE = 0.381d;
    private static final double BRANCH_LENGTH_MAGIC = 0.328d;

    public FancyTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.FANCY_TRUNK_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree) {
        int height = treeHeight + 2;
        int trunkHeight = Mth.floor(height * TRUNK_HEIGHT_SCALE);
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), tree);
        int clustersPerY = Math.min(1, Mth.floor(CLUSTER_DENSITY_MAGIC + Math.pow((1.0d * height) / 13.0d, 2.0d)));
        int trunkTop = origin.getY() + trunkHeight;
        int relativeY = height - 5;
        List<FoliageCoords> foliageCoords = new ArrayList<>();
        foliageCoords.add(new FoliageCoords(origin.above(relativeY), trunkTop));
        while (relativeY >= 0) {
            float treeShape = treeShape(height, relativeY);
            if (treeShape >= 0.0f) {
                for (int i = 0; i < clustersPerY; i++) {
                    double radius = 1.0d * treeShape * (random.nextFloat() + BRANCH_LENGTH_MAGIC);
                    double angle = random.nextFloat() * 2.0f * 3.141592653589793d;
                    double x = (radius * Math.sin(angle)) + 0.5d;
                    double z = (radius * Math.cos(angle)) + 0.5d;
                    BlockPos checkStart = origin.offset(Mth.floor(x), relativeY - 1, Mth.floor(z));
                    BlockPos checkEnd = checkStart.above(5);
                    if (makeLimb(level, trunkSetter, random, checkStart, checkEnd, false, tree)) {
                        int dx = origin.getX() - checkStart.getX();
                        int dz = origin.getZ() - checkStart.getZ();
                        double branchHeight = checkStart.getY() - (Math.sqrt((dx * dx) + (dz * dz)) * BRANCH_SLOPE);
                        int branchTop = branchHeight > ((double) trunkTop) ? trunkTop : (int) branchHeight;
                        BlockPos checkBranchBase = new BlockPos(origin.getX(), branchTop, origin.getZ());
                        if (makeLimb(level, trunkSetter, random, checkBranchBase, checkStart, false, tree)) {
                            foliageCoords.add(new FoliageCoords(checkStart, checkBranchBase.getY()));
                        }
                    }
                }
            }
            relativeY--;
        }
        makeLimb(level, trunkSetter, random, origin, origin.above(trunkHeight), true, tree);
        makeBranches(level, trunkSetter, random, height, origin, foliageCoords, tree);
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        for (FoliageCoords foliageCoord : foliageCoords) {
            if (trimBranches(height, foliageCoord.getBranchBase() - origin.getY())) {
                attachments.add(foliageCoord.attachment);
            }
        }
        return attachments;
    }

    private boolean makeLimb(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final BlockPos startPos, final BlockPos endPos, final boolean doPlace, final TreeFeature tree) {
        if (!doPlace && Objects.equals(startPos, endPos)) {
            return true;
        }
        BlockPos delta = endPos.offset(-startPos.getX(), -startPos.getY(), -startPos.getZ());
        int steps = getSteps(delta);
        float dx = delta.getX() / steps;
        float dy = delta.getY() / steps;
        float dz = delta.getZ() / steps;
        for (int i = 0; i <= steps; i++) {
            BlockPos blockPos = startPos.offset(Mth.floor(0.5f + (i * dx)), Mth.floor(0.5f + (i * dy)), Mth.floor(0.5f + (i * dz)));
            if (doPlace) {
                placeLog(level, trunkSetter, random, blockPos, tree, state -> {
                    return state.trySetValue(RotatedPillarBlock.AXIS, getLogAxis(startPos, blockPos));
                });
            } else if (!isFree(level, blockPos)) {
                return false;
            }
        }
        return true;
    }

    private int getSteps(final BlockPos pos) {
        int absX = Mth.abs(pos.getX());
        int absY = Mth.abs(pos.getY());
        int absZ = Mth.abs(pos.getZ());
        return Math.max(absX, Math.max(absY, absZ));
    }

    private Direction.Axis getLogAxis(final BlockPos startPos, final BlockPos blockPos) {
        Direction.Axis axis = Direction.Axis.Y;
        int xdiff = Math.abs(blockPos.getX() - startPos.getX());
        int zdiff = Math.abs(blockPos.getZ() - startPos.getZ());
        int maxdiff = Math.max(xdiff, zdiff);
        if (maxdiff > 0) {
            if (xdiff == maxdiff) {
                axis = Direction.Axis.X;
            } else {
                axis = Direction.Axis.Z;
            }
        }
        return axis;
    }

    private boolean trimBranches(final int height, final int localY) {
        return ((double) localY) >= ((double) height) * 0.2d;
    }

    private void makeBranches(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int height, final BlockPos origin, final List<FoliageCoords> foliageCoords, final TreeFeature tree) {
        for (FoliageCoords endCoord : foliageCoords) {
            int branchBase = endCoord.getBranchBase();
            BlockPos baseCoord = new BlockPos(origin.getX(), branchBase, origin.getZ());
            if (!baseCoord.equals(endCoord.attachment.pos()) && trimBranches(height, branchBase - origin.getY())) {
                makeLimb(level, trunkSetter, random, baseCoord, endCoord.attachment.pos(), true, tree);
            }
        }
    }

    private static float treeShape(final int height, final int y) {
        if (y < height * 0.3f) {
            return -1.0f;
        }
        float radius = height / 2.0f;
        float adjacent = radius - y;
        float distance = Mth.sqrt((radius * radius) - (adjacent * adjacent));
        if (adjacent == 0.0f) {
            distance = radius;
        } else if (Math.abs(adjacent) >= radius) {
            return 0.0f;
        }
        return distance * 0.5f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/FancyTrunkPlacer$FoliageCoords.class */
    public static class FoliageCoords {
        private final FoliagePlacer.FoliageAttachment attachment;
        private final int branchBase;

        public FoliageCoords(final BlockPos pos, final int branchBase) {
            this.attachment = new FoliagePlacer.FoliageAttachment(pos, 0, false);
            this.branchBase = branchBase;
        }

        public int getBranchBase() {
            return this.branchBase;
        }
    }
}
