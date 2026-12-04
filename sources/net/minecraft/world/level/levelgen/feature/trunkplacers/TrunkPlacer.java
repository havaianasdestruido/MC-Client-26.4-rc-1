package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/trunkplacers/TrunkPlacer.class */
public abstract class TrunkPlacer {
    public static final Codec<TrunkPlacer> CODEC = BuiltInRegistries.TRUNK_PLACER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    private static final int MAX_BASE_HEIGHT = 32;
    private static final int MAX_RAND = 24;
    public static final int MAX_HEIGHT = 80;
    protected final int baseHeight;
    protected final int heightRandA;
    protected final int heightRandB;

    protected abstract TrunkPlacerType<?> type();

    public abstract List<FoliagePlacer.FoliageAttachment> placeTrunk(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final int treeHeight, final BlockPos origin, final TreeFeature tree);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <P extends TrunkPlacer> Products.P3<RecordCodecBuilder.Mu<P>, Integer, Integer, Integer> trunkPlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group(Codec.intRange(0, 32).fieldOf("base_height").forGetter(p -> {
            return Integer.valueOf(p.baseHeight);
        }), Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(p2 -> {
            return Integer.valueOf(p2.heightRandA);
        }), Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(p3 -> {
            return Integer.valueOf(p3.heightRandB);
        }));
    }

    public TrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        this.baseHeight = baseHeight;
        this.heightRandA = heightRandA;
        this.heightRandB = heightRandB;
    }

    public int getBaseHeight() {
        return this.baseHeight;
    }

    public int getTreeHeight(final RandomSource random) {
        return this.baseHeight + random.nextInt(this.heightRandA + 1) + random.nextInt(this.heightRandB + 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void placeBelowTrunkBlock(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree) {
        BlockState blockBelowTrunk = tree.belowTrunkProvider().value().getOptionalState(level, random, pos);
        if (blockBelowTrunk != null) {
            trunkSetter.accept(pos, blockBelowTrunk);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean placeLog(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree) {
        return placeLog(level, trunkSetter, random, pos, tree, Function.identity());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean placeLog(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final BlockPos pos, final TreeFeature tree, final Function<BlockState, BlockState> stateModifier) {
        if (validTreePos(level, pos)) {
            trunkSetter.accept(pos, stateModifier.apply(tree.trunkProvider().value().getState(level, random, pos)));
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void placeLogIfFree(final WorldGenLevel level, final BiConsumer<BlockPos, BlockState> trunkSetter, final RandomSource random, final BlockPos.MutableBlockPos pos, final TreeFeature tree) {
        if (isFree(level, pos)) {
            placeLog(level, trunkSetter, random, pos, tree);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean validTreePos(final WorldGenLevel level, final BlockPos pos) {
        return TreeFeature.validTreePos(level, pos);
    }

    public boolean isFree(final WorldGenLevel level, final BlockPos pos) {
        return validTreePos(level, pos) || level.isStateAtPosition(pos, state -> {
            return state.is((TagKey) BlockTags.LOGS);
        });
    }
}
