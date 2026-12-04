package net.minecraft.world.level.block;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/* loaded from: client (1).jar:net/minecraft/world/level/block/GrassBlock.class */
public class GrassBlock extends SpreadingSnowyBlock implements BonemealableBlock {
    private static final int ATTEMPT_COUNT = 128;
    private static final float GROW_TALL_GRASS_CHANCE = 0.1f;
    private static final float PLACE_FLOWER_CHANCE = 0.125f;

    public GrassBlock(final BlockBehaviour.Properties properties) {
        super(properties, BlockItemIds.DIRT.block());
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return level.getBlockState(pos.above()).isAir() && level.isInsideBuildHeight(pos.above());
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockPos above = pos.above();
        for (int attempt = 0; attempt < 128; attempt++) {
            BlockPos testPos = above;
            int randomizeCount = attempt / 16;
            int i = 0;
            while (true) {
                if (i < randomizeCount) {
                    int dx = random.nextIntBetweenInclusive(-1, 1);
                    int dy = (random.nextIntBetweenInclusive(-1, 1) * random.nextInt(3)) / 2;
                    int dz = random.nextIntBetweenInclusive(-1, 1);
                    testPos = testPos.offset(dx, dy, dz);
                    if (stopBonemealSpread(level, testPos)) {
                        break;
                    }
                    i++;
                } else {
                    placeBonemealEffect(level, random, testPos, source);
                    break;
                }
            }
        }
    }

    private static void placeBonemealEffect(final ServerLevel level, final RandomSource random, final BlockPos testPos, final BonemealSource source) {
        BlockState grass = Blocks.SHORT_GRASS.defaultBlockState();
        Optional<Holder.Reference<T>> optional = level.registryAccess().lookupOrThrow((ResourceKey) Registries.PLACED_FEATURE).get(VegetationPlacements.GRASS_BONEMEAL);
        BlockState testState = level.getBlockState(testPos);
        if (testState.is((BlockState) grass.getBlock()) && random.nextFloat() < 0.1f) {
            BonemealableBlock bonemealableBlock = (BonemealableBlock) grass.getBlock();
            if (bonemealableBlock.isValidBonemealTarget(level, testPos, testState, source)) {
                bonemealableBlock.performBonemeal(level, random, testPos, testState, source);
            }
        }
        if (!testState.isAir() || level.isOutsideBuildHeight(testPos)) {
            return;
        }
        if (random.nextFloat() >= PLACE_FLOWER_CHANCE) {
            if (optional.isPresent()) {
                ((PlacedFeature) ((Holder.Reference) optional.get()).value()).place(level, level.getChunkSource().getGenerator(), random, testPos);
                return;
            }
            return;
        }
        List<Feature> features = level.getBiome(testPos).value().getGenerationSettings().getBoneMealFeatures();
        if (features.isEmpty()) {
            return;
        }
        Feature placementFeature = (Feature) Util.getRandom(features, random);
        placementFeature.place(level, level.getChunkSource().getGenerator(), random, testPos);
    }

    private boolean stopBonemealSpread(final ServerLevel level, final BlockPos testPos) {
        return !level.getBlockState(testPos.below()).is((BlockState) this) || level.getBlockState(testPos).isCollisionShapeFullBlock(level, testPos);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public BonemealableBlock.Type getType() {
        return BonemealableBlock.Type.NEIGHBOR_SPREADER;
    }
}
