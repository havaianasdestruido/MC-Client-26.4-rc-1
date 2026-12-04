package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ChorusFlowerBlock.class */
public class ChorusFlowerBlock extends Block {
    public static final int DEAD_AGE = 5;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_5;
    private static final VoxelShape SHAPE_BLOCK_SUPPORT = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 15.0d);
    private final Block plant;

    /* JADX INFO: Access modifiers changed from: protected */
    public ChorusFlowerBlock(final Block plant, final BlockBehaviour.Properties properties) {
        super(properties);
        this.plant = plant;
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return ((Integer) state.getValue(AGE)).intValue() < 5;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return SHAPE_BLOCK_SUPPORT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x00bb, code lost:
        if (r16 <= r10.nextInt(r14 ? 5 : 4)) goto L70;
     */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void randomTick(final net.minecraft.world.level.block.state.BlockState r7, final net.minecraft.server.level.ServerLevel r8, final net.minecraft.core.BlockPos r9, final net.minecraft.util.RandomSource r10) {
        /*
            Method dump skipped, instructions count: 418
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.ChorusFlowerBlock.randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource):void");
    }

    private void placeGrownFlower(final Level level, final BlockPos pos, final int age) {
        level.setBlock(pos, defaultBlockState().setValue(AGE, Integer.valueOf(age)), 2);
        level.levelEvent(LevelEvent.SOUND_CHORUS_GROW, pos, 0);
    }

    private void placeDeadFlower(final Level level, final BlockPos pos) {
        level.setBlock(pos, defaultBlockState().setValue(AGE, 5), 2);
        level.levelEvent(LevelEvent.SOUND_CHORUS_DEATH, pos, 0);
    }

    private static boolean allNeighborsEmpty(final LevelReader level, final BlockPos pos, final Direction ignore) {
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (direction != ignore && !level.isEmptyBlock(pos.relative(direction))) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour != Direction.UP && !state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        if (belowState.is((BlockState) this.plant) || belowState.is((TagKey) BlockTags.SUPPORTS_CHORUS_FLOWER)) {
            return true;
        }
        if (!belowState.isAir()) {
            return false;
        }
        boolean oneNeighbor = false;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (neighbor.is((BlockState) this.plant)) {
                if (oneNeighbor) {
                    return false;
                }
                oneNeighbor = true;
            } else if (!neighbor.isAir()) {
                return false;
            }
        }
        return oneNeighbor;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    public static void generatePlant(final LevelAccessor level, final BlockPos target, final RandomSource random, final int maxHorizontalSpread) {
        level.setBlock(target, ChorusPlantBlock.getStateWithConnections(level, target, Blocks.CHORUS_PLANT.defaultBlockState()), 2);
        growTreeRecursive(level, target, random, target, maxHorizontalSpread, 0);
    }

    private static void growTreeRecursive(final LevelAccessor level, final BlockPos current, final RandomSource random, final BlockPos startPos, final int maxHorizontalSpread, final int depth) {
        Block chorus = Blocks.CHORUS_PLANT;
        int height = random.nextInt(4) + 1;
        if (depth == 0) {
            height++;
        }
        for (int i = 0; i < height; i++) {
            BlockPos target = current.above(i + 1);
            if (!allNeighborsEmpty(level, target, null)) {
                return;
            }
            level.setBlock(target, ChorusPlantBlock.getStateWithConnections(level, target, chorus.defaultBlockState()), 2);
            level.setBlock(target.below(), ChorusPlantBlock.getStateWithConnections(level, target.below(), chorus.defaultBlockState()), 2);
        }
        boolean placedStem = false;
        if (depth < 4) {
            int stems = random.nextInt(4);
            if (depth == 0) {
                stems++;
            }
            for (int i2 = 0; i2 < stems; i2++) {
                Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                BlockPos target2 = current.above(height).relative(direction);
                if (Math.abs(target2.getX() - startPos.getX()) < maxHorizontalSpread && Math.abs(target2.getZ() - startPos.getZ()) < maxHorizontalSpread && level.isEmptyBlock(target2) && level.isEmptyBlock(target2.below()) && allNeighborsEmpty(level, target2, direction.getOpposite())) {
                    placedStem = true;
                    level.setBlock(target2, ChorusPlantBlock.getStateWithConnections(level, target2, chorus.defaultBlockState()), 2);
                    level.setBlock(target2.relative(direction.getOpposite()), ChorusPlantBlock.getStateWithConnections(level, target2.relative(direction.getOpposite()), chorus.defaultBlockState()), 2);
                    growTreeRecursive(level, target2, random, startPos, maxHorizontalSpread, depth + 1);
                }
            }
        }
        if (!placedStem) {
            level.setBlock(current.above(height), Blocks.CHORUS_FLOWER.defaultBlockState().setValue(AGE, 5), 2);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
        BlockPos pos = blockHit.getBlockPos();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (projectile.mayInteract(serverLevel, pos) && projectile.mayBreak(serverLevel, pos)) {
                level.destroyBlock(pos, true, projectile);
            }
        }
    }
}
