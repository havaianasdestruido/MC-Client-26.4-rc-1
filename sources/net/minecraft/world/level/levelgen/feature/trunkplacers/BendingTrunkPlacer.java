package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/BendingTrunkPlacer.class */
public class BendingTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<BendingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return trunkPlacerParts(i).and(i.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("min_height_for_leaves", 1).forGetter(c -> {
            return Integer.valueOf(c.minHeightForLeaves);
        }), IntProviders.codec(1, 64).fieldOf("bend_length").forGetter(c2 -> {
            return c2.bendLength;
        }))).apply(i, (v1, v2, v3, v4, v5) -> {
            return new BendingTrunkPlacer(v1, v2, v3, v4, v5);
        });
    });
    private final int minHeightForLeaves;
    private final IntProvider bendLength;

    public BendingTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final int minHeightForLeaves, final IntProvider bendLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.minHeightForLeaves = minHeightForLeaves;
        this.bendLength = bendLength;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.BENDING_TRUNK_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree) {
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int logHeight = treeHeight - 1;
        BlockPos.MutableBlockPos pos = origin.mutable();
        BlockPos belowPos = pos.below();
        placeBelowTrunkBlock(level, trunkSetter, random, belowPos, tree);
        List<FoliagePlacer.FoliageAttachment> foliagePoints = new ArrayList<>();
        for (int i = 0; i <= logHeight; i++) {
            if (i + 1 >= logHeight + random.nextInt(2)) {
                pos.move(direction);
            }
            if (TreeFeature.validTreePos(level, pos)) {
                placeLog(level, trunkSetter, random, pos, tree);
            }
            if (i >= this.minHeightForLeaves) {
                foliagePoints.add(new FoliagePlacer.FoliageAttachment(pos.immutable(), 0, false));
            }
            pos.move(Direction.UP);
        }
        int dirLength = this.bendLength.sample(random);
        for (int i2 = 0; i2 <= dirLength; i2++) {
            if (TreeFeature.validTreePos(level, pos)) {
                placeLog(level, trunkSetter, random, pos, tree);
            }
            foliagePoints.add(new FoliagePlacer.FoliageAttachment(pos.immutable(), 0, false));
            pos.move(direction);
        }
        return foliagePoints;
    }
}
