package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.AbstractHugeMushroomFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/MushroomBlock.class */
public class MushroomBlock extends VegetationBlock implements BonemealableBlock {
    private static final int SEARCH_RADIUS = 4;
    private static final int MAX_NEIGHBORS_TO_GROW = 4;
    private static final VoxelShape SHAPE = Block.column(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d);
    private final ResourceKey<Feature> feature;

    public MushroomBlock(final ResourceKey<Feature> feature, final BlockBehaviour.Properties properties) {
        super(properties);
        this.feature = feature;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, BlockPos pos, final RandomSource random) {
        if (random.nextInt(25) != 0 || !canSpread(level, pos)) {
            return;
        }
        BlockPos offset = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
        for (int i = 0; i < 4; i++) {
            if (canSpreadTo(level, offset)) {
                pos = offset;
            }
            offset = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
        }
        if (canSpreadTo(level, offset)) {
            level.setBlock(offset, state, 2);
        }
    }

    @VisibleForTesting
    public static boolean canSpread(final ServerLevel level, final BlockPos pos) {
        BlockPos minPos = pos.offset(-4, -1, -4);
        BlockPos maxPos = pos.offset(4, 1, 4);
        Block block = level.getBlockState(pos).getBlock();
        return level.findBlocksIn(minPos, maxPos).filterState(state -> {
            return state.is((BlockState) block);
        }).atMostMatched(4);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canSupportCenter(level, pos);
    }

    @VisibleForTesting
    public static boolean canSpreadTo(final LevelReader level, final BlockPos pos) {
        if (!level.isEmptyBlock(pos)) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below.is((TagKey) BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT)) {
            return true;
        }
        if (level.getRawBrightness(pos, 0) >= 13 || !canSupportCenter(level, pos)) {
            return false;
        }
        return true;
    }

    public boolean growMushroom(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
        Optional<? extends Holder<Feature>> feature = level.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(this.feature);
        if (feature.isEmpty()) {
            return false;
        }
        level.removeBlock(pos, false);
        if (((Feature) ((Holder) feature.get()).value()).place(level, level.getChunkSource().getGenerator(), random, pos)) {
            return true;
        }
        level.setBlockAndUpdate(pos, state);
        return false;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            Optional<? extends Holder<Feature>> featureHolder = serverLevel.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(this.feature);
            if (featureHolder.isPresent()) {
                Feature feature = (Feature) ((Holder) featureHolder.get()).value();
                if (feature instanceof AbstractHugeMushroomFeature) {
                    AbstractHugeMushroomFeature mushroomFeature = (AbstractHugeMushroomFeature) feature;
                    int minHeight = 4 + mushroomFeature.foliageRadius();
                    return level.isInsideBuildHeight(pos.above(minHeight));
                }
                return false;
            }
            return false;
        }
        return false;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return ((double) random.nextFloat()) < 0.4d;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        growMushroom(level, pos, state, random);
    }

    protected static boolean canSupportCenter(final LevelReader level, final BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }
}
