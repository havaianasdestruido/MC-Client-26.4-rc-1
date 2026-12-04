package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SugarCaneBlock.class */
public class SugarCaneBlock extends Block {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
    private static final VoxelShape SHAPE = Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);

    /* JADX INFO: Access modifiers changed from: protected */
    public SugarCaneBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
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
        if (level.isEmptyBlock(pos.above())) {
            int height = 1;
            while (level.getBlockState(pos.below(height)).is((BlockState) this)) {
                height++;
            }
            if (height < 3) {
                int age = ((Integer) state.getValue(AGE)).intValue();
                if (age == 15) {
                    level.setBlockAndUpdate(pos.above(), defaultBlockState());
                    level.setBlock(pos, state.setValue(AGE, 0), 260);
                    return;
                }
                level.setBlock(pos, state.setValue(AGE, Integer.valueOf(age + 1)), 260);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x003a  */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected boolean canSurvive(final net.minecraft.world.level.block.state.BlockState r5, final net.minecraft.world.level.LevelReader r6, final net.minecraft.core.BlockPos r7) {
        /*
            r4 = this;
            r0 = r6
            r1 = r7
            net.minecraft.core.BlockPos r1 = r1.below()
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r8 = r0
            r0 = r8
            r1 = r4
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L17
            r0 = 1
            return r0
        L17:
            r0 = r8
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> r1 = net.minecraft.tags.BlockTags.SUPPORTS_SUGAR_CANE
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L7f
            r0 = r7
            net.minecraft.core.BlockPos r0 = r0.below()
            r9 = r0
            net.minecraft.core.Direction$Plane r0 = net.minecraft.core.Direction.Plane.HORIZONTAL
            java.util.Iterator r0 = r0.iterator()
            r10 = r0
        L30:
            r0 = r10
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L7f
            r0 = r10
            java.lang.Object r0 = r0.next()
            net.minecraft.core.Direction r0 = (net.minecraft.core.Direction) r0
            r11 = r0
            r0 = r6
            r1 = r9
            r2 = r11
            net.minecraft.core.BlockPos r1 = r1.relative(r2)
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r12 = r0
            r0 = r6
            r1 = r9
            r2 = r11
            net.minecraft.core.BlockPos r1 = r1.relative(r2)
            net.minecraft.world.level.material.FluidState r0 = r0.getFluidState(r1)
            r13 = r0
            r0 = r13
            net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> r1 = net.minecraft.tags.FluidTags.SUPPORTS_SUGAR_CANE_ADJACENTLY
            boolean r0 = r0.is(r1)
            if (r0 != 0) goto L7a
            r0 = r12
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> r1 = net.minecraft.tags.BlockTags.SUPPORTS_SUGAR_CANE_ADJACENTLY
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L7c
        L7a:
            r0 = 1
            return r0
        L7c:
            goto L30
        L7f:
            r0 = 0
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.SugarCaneBlock.canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos):boolean");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
