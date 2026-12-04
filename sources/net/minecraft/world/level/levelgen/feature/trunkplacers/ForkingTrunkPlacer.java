package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/ForkingTrunkPlacer.class */
public class ForkingTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<ForkingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return trunkPlacerParts(i).apply(i, (v1, v2, v3) -> {
            return new ForkingTrunkPlacer(v1, v2, v3);
        });
    });

    public ForkingTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.FORKING_TRUNK_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), tree);
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        Direction leanDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int leanHeight = (treeHeight - random.nextInt(4)) - 1;
        int leanSteps = 3 - random.nextInt(3);
        BlockPos.MutableBlockPos logPos = new BlockPos.MutableBlockPos();
        int tx = origin.getX();
        int tz = origin.getZ();
        OptionalInt ey = OptionalInt.empty();
        for (int yo = 0; yo < treeHeight; yo++) {
            int yy = origin.getY() + yo;
            if (yo >= leanHeight && leanSteps > 0) {
                tx += leanDirection.getStepX();
                tz += leanDirection.getStepZ();
                leanSteps--;
            }
            if (placeLog(level, trunkSetter, random, logPos.set(tx, yy, tz), tree)) {
                ey = OptionalInt.of(yy + 1);
            }
        }
        if (ey.isPresent()) {
            attachments.add(new FoliagePlacer.FoliageAttachment(new BlockPos(tx, ey.getAsInt(), tz), 1, false));
        }
        int tx2 = origin.getX();
        int tz2 = origin.getZ();
        Direction branchDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (branchDirection != leanDirection) {
            int branchPos = (leanHeight - random.nextInt(2)) - 1;
            OptionalInt ey2 = OptionalInt.empty();
            int yo2 = branchPos;
            for (int branchSteps = 1 + random.nextInt(3); yo2 < treeHeight && branchSteps > 0; branchSteps--) {
                if (yo2 >= 1) {
                    int yy2 = origin.getY() + yo2;
                    tx2 += branchDirection.getStepX();
                    tz2 += branchDirection.getStepZ();
                    if (placeLog(level, trunkSetter, random, logPos.set(tx2, yy2, tz2), tree)) {
                        ey2 = OptionalInt.of(yy2 + 1);
                    }
                }
                yo2++;
            }
            if (ey2.isPresent()) {
                attachments.add(new FoliagePlacer.FoliageAttachment(new BlockPos(tx2, ey2.getAsInt(), tz2), 0, false));
            }
        }
        return attachments;
    }
}
