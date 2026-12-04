package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/NetherFungusBlock.class */
public class NetherFungusBlock extends VegetationBlock implements BonemealableBlock {
    private static final double BONEMEAL_SUCCESS_PROBABILITY = 0.4d;
    private static final VoxelShape SHAPE = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 9.0d);
    private final Block requiredBlock;
    private final ResourceKey<Feature> feature;
    private final TagKey<Block> supportBlocks;

    /* JADX INFO: Access modifiers changed from: protected */
    public NetherFungusBlock(final ResourceKey<Feature> feature, final Block requiredBlock, final TagKey<Block> supportBlocks, final BlockBehaviour.Properties properties) {
        super(properties);
        this.feature = feature;
        this.requiredBlock = requiredBlock;
        this.supportBlocks = supportBlocks;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.VegetationBlock
    public boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is((TagKey) this.supportBlocks);
    }

    private Optional<? extends Holder<Feature>> getFeature(final LevelReader level) {
        return level.registryAccess().lookupOrThrow((ResourceKey) Registries.FEATURE).get(this.feature);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockState belowState = level.getBlockState(pos.below());
        return belowState.is((BlockState) this.requiredBlock) && level.isInsideBuildHeight(pos.above());
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return ((double) random.nextFloat()) < BONEMEAL_SUCCESS_PROBABILITY;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        getFeature(level).ifPresent(feature -> {
            ((Feature) feature.value()).place(level, level.getChunkSource().getGenerator(), random, pos);
        });
    }
}
