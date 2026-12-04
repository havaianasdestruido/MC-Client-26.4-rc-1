package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TorchflowerCropBlock.class */
public class TorchflowerCropBlock extends CropBlock {
    public static final int MAX_AGE = 1;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    private static final VoxelShape[] SHAPES = Block.boxes(1, age -> {
        return Block.column(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6 + (age * 4));
    });
    private static final int BONEMEAL_INCREASE = 1;

    public TorchflowerCropBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.CropBlock, net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override // net.minecraft.world.level.block.CropBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES[getAge(state)];
    }

    @Override // net.minecraft.world.level.block.CropBlock
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override // net.minecraft.world.level.block.CropBlock
    public int getMaxAge() {
        return 2;
    }

    @Override // net.minecraft.world.level.block.CropBlock
    protected ItemLike getBaseSeedId() {
        return Items.TORCHFLOWER_SEEDS;
    }

    @Override // net.minecraft.world.level.block.CropBlock
    public BlockState getStateForAge(final int age) {
        if (age == 2) {
            return Blocks.TORCHFLOWER.defaultBlockState();
        }
        return super.getStateForAge(age);
    }

    @Override // net.minecraft.world.level.block.CropBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(3) != 0) {
            super.randomTick(state, level, pos, random);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.CropBlock
    public int getBonemealAgeIncrease(final Level level) {
        return 1;
    }
}
