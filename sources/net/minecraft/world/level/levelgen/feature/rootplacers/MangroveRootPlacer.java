package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/rootplacers/MangroveRootPlacer.class */
public class MangroveRootPlacer extends RootPlacer {
    public static final int ROOT_WIDTH_LIMIT = 8;
    public static final int ROOT_LENGTH_LIMIT = 15;
    public static final MapCodec<MangroveRootPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return rootPlacerParts(i).and(MangroveRootPlacement.CODEC.fieldOf("mangrove_root_placement").forGetter(c -> {
            return c.mangroveRootPlacement;
        })).apply(i, MangroveRootPlacer::new);
    });
    private final MangroveRootPlacement mangroveRootPlacement;

    public MangroveRootPlacer(final IntProvider trunkOffsetY, final Holder<BlockStateProvider> rootProvider, final Optional<AboveRootPlacement> aboveRootPlacement, final MangroveRootPlacement mangroveRootPlacement) {
        super(trunkOffsetY, rootProvider, aboveRootPlacement);
        this.mangroveRootPlacement = mangroveRootPlacement;
    }

    @Override // net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer
    public boolean placeRoots(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> rootSetter, final RandomSource random, final BlockPos origin, final BlockPos trunkOrigin, final TreeFeature tree) {
        List<BlockPos> rootPositions = new ArrayList<>();
        BlockPos.MutableBlockPos columnPos = origin.mutable();
        while (columnPos.getY() < trunkOrigin.getY()) {
            if (!canPlaceRoot(level, columnPos)) {
                return false;
            }
            columnPos.move(Direction.UP);
        }
        rootPositions.add(trunkOrigin.below());
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction dir = it.next();
            BlockPos pos = trunkOrigin.relative(dir);
            List<BlockPos> positionsInDirection = new ArrayList<>();
            if (!simulateRoots(level, random, pos, dir, trunkOrigin, positionsInDirection, 0)) {
                return false;
            }
            rootPositions.addAll(positionsInDirection);
            rootPositions.add(trunkOrigin.relative(dir));
        }
        for (BlockPos rootPos : rootPositions) {
            placeRoot(level, rootSetter, random, rootPos, tree);
        }
        return true;
    }

    private boolean simulateRoots(final LevelSimulatedReader level, final RandomSource random, final BlockPos rootPos, final Direction dir, final BlockPos rootOrigin, final List<BlockPos> rootPositions, final int layer) {
        int maxRootLength = this.mangroveRootPlacement.maxRootLength();
        if (layer == maxRootLength || rootPositions.size() > maxRootLength) {
            return false;
        }
        List<BlockPos> potentialRootPositions = potentialRootPositions(rootPos, dir, random, rootOrigin);
        for (BlockPos pos : potentialRootPositions) {
            if (canPlaceRoot(level, pos)) {
                rootPositions.add(pos);
                if (!simulateRoots(level, random, pos, dir, rootOrigin, rootPositions, layer + 1)) {
                    return false;
                }
            }
        }
        return true;
    }

    protected List<BlockPos> potentialRootPositions(final BlockPos pos, final Direction prevDir, final RandomSource random, final BlockPos rootOrigin) {
        BlockPos below = pos.below();
        BlockPos nextTo = pos.relative(prevDir);
        int width = pos.distManhattan(rootOrigin);
        int maxRootWidth = this.mangroveRootPlacement.maxRootWidth();
        float randomSkewChance = this.mangroveRootPlacement.randomSkewChance();
        if (width > maxRootWidth - 3 && width <= maxRootWidth) {
            return random.nextFloat() < randomSkewChance ? List.of(below, nextTo.below()) : List.of(below);
        } else if (width > maxRootWidth) {
            return List.of(below);
        } else {
            if (random.nextFloat() < randomSkewChance) {
                return List.of(below);
            }
            return random.nextBoolean() ? List.of(nextTo) : List.of(below);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer
    public boolean canPlaceRoot(final LevelSimulatedReader level, final BlockPos pos) {
        return super.canPlaceRoot(level, pos) || level.isStateAtPosition(pos, state -> {
            return state.is((HolderSet) this.mangroveRootPlacement.canGrowThrough());
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer
    public void placeRoot(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> rootSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree) {
        if (level.isStateAtPosition(pos, s -> {
            return s.is((HolderSet) this.mangroveRootPlacement.muddyRootsIn());
        })) {
            BlockState muddyRoots = this.mangroveRootPlacement.muddyRootsProvider().value().getState(level, random, pos);
            rootSetter.accept(pos, getPotentiallyWaterloggedState(level, pos, muddyRoots));
            return;
        }
        super.placeRoot(level, rootSetter, random, pos, tree);
    }

    @Override // net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer
    protected RootPlacerType<?> type() {
        return RootPlacerType.MANGROVE_ROOT_PLACER;
    }
}
