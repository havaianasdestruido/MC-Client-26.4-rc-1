package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/PoplarTrunkPlacer.class */
public class PoplarTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<PoplarTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return trunkPlacerParts(i).and(i.group(IntProviders.codec(0, 8).fieldOf("trunk_height_above_branches").forGetter(t -> {
            return t.trunkHeightAboveBranches;
        }), IntProviders.codec(1, 4).fieldOf("branch_amount").forGetter(t2 -> {
            return t2.branchAmount;
        }))).apply(i, (v1, v2, v3, v4, v5) -> {
            return new PoplarTrunkPlacer(v1, v2, v3, v4, v5);
        });
    });
    private final IntProvider trunkHeightAboveBranches;
    private final IntProvider branchAmount;

    public PoplarTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final IntProvider trunkHeightAboveBranches, final IntProvider branchAmount) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkHeightAboveBranches = trunkHeightAboveBranches;
        this.branchAmount = branchAmount;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.POPLAR_TRUNK_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), tree);
        int trunkHeightUpToFoliageBranches = treeHeight - this.trunkHeightAboveBranches.sample(random);
        for (int y = 0; y < treeHeight; y++) {
            placeLog(level, trunkSetter, random, origin.above(y), tree);
            List<Direction> directions = getShuffledBranchDirections(random);
            if (trunkHeightUpToFoliageBranches - 1 == y) {
                int branches = this.branchAmount.sample(random);
                for (int x = 0; x < branches; x++) {
                    Direction branchDirection = directions.get(x);
                    placeLog(level, trunkSetter, random, origin.above(y).relative(branchDirection, 1), tree, getSidewaysStateModifier(branchDirection));
                }
            }
        }
        return List.of(new FoliagePlacer.FoliageAttachment(origin.above(trunkHeightUpToFoliageBranches), 0, false));
    }

    private static Function<BlockState, BlockState> getSidewaysStateModifier(final Direction branchDirection) {
        return state -> {
            return state.trySetValue(RotatedPillarBlock.AXIS, branchDirection.getAxis());
        };
    }

    private static List<Direction> getShuffledBranchDirections(final RandomSource random) {
        return (List) Direction.allShuffled(random).stream().filter(direction -> {
            return !direction.getAxis().isVertical();
        }).collect(Collectors.toList());
    }
}
