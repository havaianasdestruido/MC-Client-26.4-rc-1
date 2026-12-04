package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CropBlock.class */
public class CropBlock extends VegetationBlock implements BonemealableBlock {
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    private static final VoxelShape[] SHAPES = Block.boxes(7, age -> {
        return Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2 + (age * 2));
    });

    /* JADX INFO: Access modifiers changed from: protected */
    public CropBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(getAgeProperty(), 0));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES[getAge(state)];
    }

    @Override // net.minecraft.world.level.block.VegetationBlock
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is((TagKey) BlockTags.SUPPORTS_CROPS);
    }

    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    public int getMaxAge() {
        return 7;
    }

    public int getAge(final BlockState state) {
        return ((Integer) state.getValue(getAgeProperty())).intValue();
    }

    public BlockState getStateForAge(final int age) {
        return defaultBlockState().setValue(getAgeProperty(), Integer.valueOf(age));
    }

    public final boolean isMaxAge(final BlockState state) {
        return getAge(state) >= getMaxAge();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return !isMaxAge(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int age;
        if (level.getRawBrightness(pos, 0) >= 9 && (age = getAge(state)) < getMaxAge()) {
            float growthSpeed = getGrowthSpeed(this, level, pos);
            if (random.nextInt(((int) (25.0f / growthSpeed)) + 1) == 0) {
                level.setBlock(pos, getStateForAge(age + 1), 2);
            }
        }
    }

    public void growCrops(final Level level, final BlockPos pos, final BlockState state) {
        int age = Math.min(getMaxAge(), getAge(state) + getBonemealAgeIncrease(level));
        level.setBlock(pos, getStateForAge(age), 2);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getBonemealAgeIncrease(final Level level) {
        return Mth.nextInt(level.getRandom(), 2, 5);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static float getGrowthSpeed(final Block type, final BlockGetter level, final BlockPos pos) {
        float speed = 1.0f;
        BlockPos below = pos.below();
        for (int xx = -1; xx <= 1; xx++) {
            for (int zz = -1; zz <= 1; zz++) {
                float blockSpeed = 0.0f;
                BlockState blockState = level.getBlockState(below.offset(xx, 0, zz));
                if (blockState.is((TagKey) BlockTags.GROWS_CROPS)) {
                    blockSpeed = 1.0f;
                    if (((Integer) blockState.getValueOrElse(FarmlandBlock.MOISTURE, 0)).intValue() > 0) {
                        blockSpeed = 3.0f;
                    }
                }
                if (xx != 0 || zz != 0) {
                    blockSpeed /= 4.0f;
                }
                speed += blockSpeed;
            }
        }
        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        boolean horizontal = level.getBlockState(west).is((BlockState) type) || level.getBlockState(east).is((BlockState) type);
        boolean vertical = level.getBlockState(north).is((BlockState) type) || level.getBlockState(south).is((BlockState) type);
        if (horizontal && vertical) {
            speed /= 2.0f;
        } else {
            boolean diagonal = level.getBlockState(west.north()).is((BlockState) type) || level.getBlockState(east.north()).is((BlockState) type) || level.getBlockState(east.south()).is((BlockState) type) || level.getBlockState(west.south()).is((BlockState) type);
            if (diagonal) {
                speed /= 2.0f;
            }
        }
        return speed;
    }

    @Override // net.minecraft.world.level.block.VegetationBlock, net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return hasSufficientLight(level, pos) && super.canSurvive(state, level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean hasSufficientLight(final LevelReader level, final BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if ((entity instanceof Ravager) && ((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                serverLevel.destroyBlock(pos, true, entity);
            }
        }
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
    }

    protected ItemLike getBaseSeedId() {
        return Items.WHEAT_SEEDS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(getBaseSeedId());
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return !isMaxAge(state);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        growCrops(level, pos, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
