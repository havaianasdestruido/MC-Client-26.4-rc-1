package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.MapCodec;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/ScatteredOreFeature.class */
public class ScatteredOreFeature extends AbstractOreFeature {
    private static final int MAX_DIST_FROM_ORIGIN = 7;
    public static final MapCodec<ScatteredOreFeature> CODEC = makeCodec((v1, v2, v3) -> {
        return new ScatteredOreFeature(v1, v2, v3);
    });

    public ScatteredOreFeature(final List<BlockReplacement> targetStates, final int size, final float discardChanceOnAirExposure) {
        super(targetStates, size, discardChanceOnAirExposure);
    }

    public ScatteredOreFeature(final RuleTest target, final BlockState state, final int size, final float discardChanceOnAirExposure) {
        this(List.of(BlockReplacement.replace(target, state)), size, discardChanceOnAirExposure);
    }

    @Override // net.minecraft.world.level.levelgen.feature.AbstractOreFeature, net.minecraft.world.level.levelgen.feature.Feature
    public MapCodec<ScatteredOreFeature> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.Feature
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos origin) {
        int numberOfTries = random.nextInt(this.size + 1);
        BlockPos.MutableBlockPos targetPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < numberOfTries; i++) {
            offsetTargetPos(targetPos, random, origin, Math.min(i, 7));
            BlockState blockState = level.getBlockState(targetPos);
            Iterator<BlockReplacement> it = this.targetStates.iterator();
            while (true) {
                if (it.hasNext()) {
                    BlockReplacement targetState = it.next();
                    if (targetState.target().test(blockState, targetPos, random)) {
                        Objects.requireNonNull(level);
                        if (checkAirExposure(this::getBlockState, random, targetPos)) {
                            level.setBlock(targetPos, targetState.state(), 2);
                        }
                    }
                }
            }
        }
        return true;
    }

    private void offsetTargetPos(final BlockPos.MutableBlockPos targetPos, final RandomSource random, final BlockPos origin, final int maxDistFromOriginForThisTry) {
        int xd = getRandomPlacementInOneAxisRelativeToOrigin(random, maxDistFromOriginForThisTry);
        int yd = getRandomPlacementInOneAxisRelativeToOrigin(random, maxDistFromOriginForThisTry);
        int zd = getRandomPlacementInOneAxisRelativeToOrigin(random, maxDistFromOriginForThisTry);
        targetPos.setWithOffset(origin, xd, yd, zd);
    }

    private int getRandomPlacementInOneAxisRelativeToOrigin(final RandomSource random, final int maxDistanceFromOrigin) {
        return Math.round((random.nextFloat() - random.nextFloat()) * maxDistanceFromOrigin);
    }
}
