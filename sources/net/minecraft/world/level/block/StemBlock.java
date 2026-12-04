package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/StemBlock.class */
public class StemBlock extends VegetationBlock implements BonemealableBlock {
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    private static final VoxelShape[] SHAPES = Block.boxes(7, age -> {
        return Block.column(2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2 + (age * 2));
    });
    private final ResourceKey<Block> fruit;
    private final ResourceKey<Block> attachedStem;
    private final ResourceKey<Item> seed;
    private final TagKey<Block> stemSupportBlocks;
    private final TagKey<Block> fruitSupportBlocks;

    /* JADX INFO: Access modifiers changed from: protected */
    public StemBlock(final ResourceKey<Block> fruit, final ResourceKey<Block> attachedStem, final ResourceKey<Item> seed, final TagKey<Block> stemSupportBlocks, final TagKey<Block> fruitSupportBlocks, final BlockBehaviour.Properties properties) {
        super(properties);
        this.fruit = fruit;
        this.attachedStem = attachedStem;
        this.seed = seed;
        this.stemSupportBlocks = stemSupportBlocks;
        this.fruitSupportBlocks = fruitSupportBlocks;
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES[((Integer) state.getValue(AGE)).intValue()];
    }

    @Override // net.minecraft.world.level.block.VegetationBlock
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is((TagKey) this.stemSupportBlocks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        float growthSpeed = CropBlock.getGrowthSpeed(this, level, pos);
        if (random.nextInt(((int) (25.0f / growthSpeed)) + 1) == 0) {
            int age = ((Integer) state.getValue(AGE)).intValue();
            if (age < 7) {
                level.setBlock(pos, state.setValue(AGE, Integer.valueOf(age + 1)), 2);
                return;
            }
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos relative = pos.relative(direction);
            BlockState stateBelow = level.getBlockState(relative.below());
            if (level.getBlockState(relative).isAir() && stateBelow.is((TagKey) this.fruitSupportBlocks)) {
                Registry<Block> blocks = level.registryAccess().lookupOrThrow((ResourceKey) Registries.BLOCK);
                Optional<Block> fruit = blocks.getOptional(this.fruit);
                Optional<Block> stem = blocks.getOptional(this.attachedStem);
                if (fruit.isPresent() && stem.isPresent()) {
                    level.setBlockAndUpdate(relative, fruit.get().defaultBlockState());
                    level.setBlockAndUpdate(pos, stem.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction));
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack((ItemLike) DataFixUtils.orElse(level.registryAccess().lookupOrThrow((ResourceKey) Registries.ITEM).getOptional(this.seed), this));
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return ((Integer) state.getValue(AGE)).intValue() != 7;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        int age = Math.min(7, ((Integer) state.getValue(AGE)).intValue() + Mth.nextInt(random, 2, 5));
        BlockState newState = state.setValue(AGE, Integer.valueOf(age));
        level.setBlock(pos, newState, 2);
        if (age == 7) {
            newState.randomTick(level, pos, random);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
