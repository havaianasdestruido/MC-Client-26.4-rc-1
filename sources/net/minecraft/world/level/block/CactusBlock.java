package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CactusBlock.class */
public class CactusBlock extends Block {
    public static final int MAX_AGE = 15;
    private static final int MAX_CACTUS_GROWING_HEIGHT = 3;
    private static final int ATTEMPT_GROW_CACTUS_FLOWER_AGE = 8;
    private static final double ATTEMPT_GROW_CACTUS_FLOWER_SMALL_CACTUS_CHANCE = 0.1d;
    private static final double ATTEMPT_GROW_CACTUS_FLOWER_TALL_CACTUS_CHANCE = 0.25d;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
    private static final VoxelShape SHAPE = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_COLLISION = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 15.0d);

    /* JADX INFO: Access modifiers changed from: protected */
    public CactusBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        BlockPos above = pos.above();
        if (!level.isEmptyBlock(above)) {
            return;
        }
        int height = 1;
        int age = ((Integer) state.getValue(AGE)).intValue();
        while (level.getBlockState(pos.below(height)).is((BlockState) this)) {
            height++;
            if (height == 3 && age == 15) {
                return;
            }
        }
        if (age == 8 && canSurvive(defaultBlockState(), level, pos.above())) {
            double chanceToGrowFlower = height >= 3 ? 0.25d : 0.1d;
            if (random.nextDouble() <= chanceToGrowFlower) {
                level.setBlockAndUpdate(above, Blocks.CACTUS_FLOWER.defaultBlockState());
            }
        } else if (age == 15 && height < 3) {
            level.setBlockAndUpdate(above, defaultBlockState());
            BlockState aboveBlock = state.setValue(AGE, 0);
            level.setBlock(pos, aboveBlock, 260);
            level.neighborChanged(aboveBlock, above, this, null, false);
        }
        if (age < 15) {
            level.setBlock(pos, state.setValue(AGE, Integer.valueOf(age + 1)), 260);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE_COLLISION;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX WARN: Removed duplicated region for block: B:5:0x0012  */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected boolean canSurvive(final net.minecraft.world.level.block.state.BlockState r5, final net.minecraft.world.level.LevelReader r6, final net.minecraft.core.BlockPos r7) {
        /*
            r4 = this;
            net.minecraft.core.Direction$Plane r0 = net.minecraft.core.Direction.Plane.HORIZONTAL
            java.util.Iterator r0 = r0.iterator()
            r8 = r0
        L8:
            r0 = r8
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L4e
            r0 = r8
            java.lang.Object r0 = r0.next()
            net.minecraft.core.Direction r0 = (net.minecraft.core.Direction) r0
            r9 = r0
            r0 = r6
            r1 = r7
            r2 = r9
            net.minecraft.core.BlockPos r1 = r1.relative(r2)
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r10 = r0
            r0 = r10
            boolean r0 = r0.isSolid()
            if (r0 != 0) goto L49
            r0 = r6
            r1 = r7
            r2 = r9
            net.minecraft.core.BlockPos r1 = r1.relative(r2)
            net.minecraft.world.level.material.FluidState r0 = r0.getFluidState(r1)
            net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> r1 = net.minecraft.tags.FluidTags.LAVA
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L4b
        L49:
            r0 = 0
            return r0
        L4b:
            goto L8
        L4e:
            r0 = r6
            r1 = r7
            net.minecraft.core.BlockPos r1 = r1.below()
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r8 = r0
            r0 = r8
            r1 = r4
            boolean r0 = r0.is(r1)
            if (r0 != 0) goto L6e
            r0 = r8
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> r1 = net.minecraft.tags.BlockTags.SUPPORTS_CACTUS
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L82
        L6e:
            r0 = r6
            r1 = r7
            net.minecraft.core.BlockPos r1 = r1.above()
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            boolean r0 = r0.liquid()
            if (r0 != 0) goto L82
            r0 = 1
            goto L83
        L82:
            r0 = 0
        L83:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.CactusBlock.canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos):boolean");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        entity.hurt(level.damageSources().cactus(), 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
