package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SaplingBlock.class */
public class SaplingBlock extends VegetationBlock implements BonemealableBlock {
    public static final int BRIGHTNESS_FOR_SAPLING_GROWTH = 9;
    public static final int TICK_CHANCE_FOR_SAPLING_GROWTH = 7;
    protected final TreeGrower treeGrower;
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    private static final VoxelShape SHAPE = Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 12.0d);

    /* JADX INFO: Access modifiers changed from: protected */
    public SaplingBlock(final TreeGrower treeGrower, final BlockBehaviour.Properties properties) {
        super(properties);
        this.treeGrower = treeGrower;
        registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0) {
            advanceTree(level, pos, state, random);
        }
    }

    public void advanceTree(final ServerLevel level, final BlockPos pos, final BlockState state, final RandomSource random) {
        if (((Integer) state.getValue(STAGE)).intValue() == 0) {
            level.setBlock(pos, state.cycle(STAGE), 260);
        } else {
            this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
        }
    }

    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (!this.treeGrower.canGrow(serverLevel, pos, state)) {
            return false;
        }
        int heightOffset = this.treeGrower.getMinimumHeight(serverLevel).orElse(0);
        return level.isInsideBuildHeight(pos.above(heightOffset));
    }

    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return ((double) level.getRandom().nextFloat()) < 0.45d;
    }

    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        advanceTree(level, pos, state, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}
