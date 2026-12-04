package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/MegaJungleTrunkPlacer.class */
public class MegaJungleTrunkPlacer extends GiantTrunkPlacer {
    public static final MapCodec<MegaJungleTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return trunkPlacerParts(i).apply(i, (v1, v2, v3) -> {
            return new MegaJungleTrunkPlacer(v1, v2, v3);
        });
    });

    public MegaJungleTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.GiantTrunkPlacer, net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.MEGA_JUNGLE_TRUNK_PLACER;
    }

    @Override // net.minecraft.world.level.levelgen.feature.trunkplacers.GiantTrunkPlacer, net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>(super.placeTrunk(level, trunkSetter, random, treeHeight, origin, tree));
        int i = treeHeight - 2;
        int nextInt = random.nextInt(4);
        while (true) {
            int branchHeight = i - nextInt;
            if (branchHeight > treeHeight / 2) {
                float angle = random.nextFloat() * 6.2831855f;
                int bx = 0;
                int bz = 0;
                for (int b = 0; b < 5; b++) {
                    bx = (int) (1.5f + (Mth.cos(angle) * b));
                    bz = (int) (1.5f + (Mth.sin(angle) * b));
                    BlockPos pos = origin.offset(bx, (branchHeight - 3) + (b / 2), bz);
                    placeLog(level, trunkSetter, random, pos, tree);
                }
                attachments.add(new FoliagePlacer.FoliageAttachment(origin.offset(bx, branchHeight, bz), -2, false));
                i = branchHeight;
                nextInt = 2 + random.nextInt(4);
            } else {
                return attachments;
            }
        }
    }
}
