package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/* loaded from: client (1).jar:net/minecraft/world/item/BoneMealItem.class */
public class BoneMealItem extends Item {
    public static final int GRASS_SPREAD_WIDTH = 3;
    public static final int GRASS_SPREAD_HEIGHT = 1;
    public static final int GRASS_COUNT_MULTIPLIER = 3;

    public BoneMealItem(final Item.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult useOn(final UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockPos relative = pos.relative(context.getClickedFace());
        ItemStack boneMealStack = context.getItemInHand();
        if (growCrop(boneMealStack, level, pos)) {
            if (!level.isClientSide()) {
                boneMealStack.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH);
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 15);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.SUCCESS;
        }
        BlockState clickedState = level.getBlockState(pos);
        boolean solidBlockFace = clickedState.isFaceSturdy(level, pos, context.getClickedFace());
        if (solidBlockFace && growWaterPlant(boneMealStack, level, relative, context.getClickedFace())) {
            if (!level.isClientSide()) {
                boneMealStack.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH);
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, relative, 15);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static boolean growCrop(final ItemStack itemStack, final Level level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BonemealableBlock) {
            BonemealableBlock block2 = (BonemealableBlock) block;
            if (block2.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION)) {
                if (level instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    if (block2.isBonemealSuccess(level, level.getRandom(), pos, state, BonemealSource.INTERACTION)) {
                        block2.performBonemeal(serverLevel, level.getRandom(), pos, state, BonemealSource.INTERACTION);
                    }
                    itemStack.shrink(1);
                    return true;
                }
                return true;
            }
            return false;
        }
        return false;
    }

    public static boolean growWaterPlant(final ItemStack itemStack, final Level level, final BlockPos pos, final Direction clickedFace) {
        if (!level.getBlockState(pos).is((BlockState) Blocks.WATER) || !level.getFluidState(pos).isFull()) {
            return false;
        }
        if (!(level instanceof ServerLevel)) {
            return true;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        RandomSource random = level.getRandom();
        for (int j = 0; j < 128; j++) {
            BlockPos testPos = pos;
            BlockState stateToGrow = Blocks.SEAGRASS.defaultBlockState();
            int i = 0;
            while (true) {
                if (i < j / 16) {
                    testPos = testPos.offset(random.nextInt(3) - 1, ((random.nextInt(3) - 1) * random.nextInt(3)) / 2, random.nextInt(3) - 1);
                    if (level.getBlockState(testPos).isCollisionShapeFullBlock(level, testPos)) {
                        break;
                    }
                    i++;
                } else {
                    Holder<Biome> testBiome = level.getBiome(testPos);
                    if (testBiome.is(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL)) {
                        if (j == 0 && clickedFace != null && clickedFace.getAxis().isHorizontal()) {
                            stateToGrow = ((BlockState) BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.WALL_CORALS, level.getRandom()).map(h -> {
                                return ((Block) h.value()).defaultBlockState();
                            }).orElse(stateToGrow)).trySetValue(BaseCoralWallFanBlock.FACING, clickedFace);
                        } else if (random.nextInt(4) == 0) {
                            stateToGrow = (BlockState) BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.UNDERWATER_BONEMEALS, level.getRandom()).map(h2 -> {
                                return ((Block) h2.value()).defaultBlockState();
                            }).orElse(stateToGrow);
                        }
                    }
                    if (stateToGrow.is(BlockTags.WALL_CORALS, s -> {
                        return s.hasProperty(BaseCoralWallFanBlock.FACING);
                    })) {
                        for (int d = 0; !stateToGrow.canSurvive(level, testPos) && d < 4; d++) {
                            stateToGrow = stateToGrow.setValue(BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
                        }
                    }
                    if (stateToGrow.canSurvive(level, testPos)) {
                        BlockState testState = level.getBlockState(testPos);
                        if (testState.is((BlockState) Blocks.WATER) && level.getFluidState(testPos).isFull()) {
                            level.setBlockAndUpdate(testPos, stateToGrow);
                        } else if (testState.is((BlockState) Blocks.SEAGRASS) && ((BonemealableBlock) Blocks.SEAGRASS).isValidBonemealTarget(level, testPos, testState, BonemealSource.INTERACTION) && random.nextInt(10) == 0) {
                            ((BonemealableBlock) Blocks.SEAGRASS).performBonemeal(serverLevel, random, testPos, testState, BonemealSource.INTERACTION);
                        }
                    }
                }
            }
        }
        itemStack.shrink(1);
        return true;
    }

    public static void addGrowthParticles(final LevelAccessor level, final BlockPos pos, final int count) {
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        if (!(block instanceof BonemealableBlock)) {
            if (blockState.is((BlockState) Blocks.WATER)) {
                ParticleUtils.spawnParticles(level, pos, count * 3, 3.0d, 1.0d, false, ParticleTypes.HAPPY_VILLAGER);
                return;
            }
            return;
        }
        BonemealableBlock bonemealableBlock = (BonemealableBlock) block;
        BlockPos particlePos = bonemealableBlock.getParticlePos(pos);
        switch (bonemealableBlock.getType()) {
            case NEIGHBOR_SPREADER:
                ParticleUtils.spawnParticles(level, particlePos, count * 3, 3.0d, 1.0d, false, ParticleTypes.HAPPY_VILLAGER);
                return;
            case GROWER:
                ParticleUtils.spawnParticleInBlock(level, particlePos, count, ParticleTypes.HAPPY_VILLAGER);
                return;
            default:
                return;
        }
    }
}
