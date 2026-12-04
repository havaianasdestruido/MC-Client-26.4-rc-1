package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/HangingMossBlock.class */
public class HangingMossBlock extends Block implements BonemealableBlock {
    private static final VoxelShape SHAPE_BASE = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_TIP = Block.column(14.0d, 2.0d, 16.0d);
    public static final BooleanProperty TIP = BlockStateProperties.TIP;

    public HangingMossBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ((Boolean) state.getValue(TIP)).booleanValue() ? SHAPE_TIP : SHAPE_BASE;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(500) == 0) {
            BlockState above = level.getBlockState(pos.above());
            if (above.is((TagKey) BlockTags.PALE_OAK_LOGS) || above.is((BlockState) Blocks.PALE_OAK_LEAVES)) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.PALE_HANGING_MOSS_IDLE, SoundSource.AMBIENT, 1.0f, 1.0f, false);
            }
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return canStayAtPosition(level, pos);
    }

    private boolean canStayAtPosition(final BlockGetter level, final BlockPos pos) {
        BlockPos neighbourPos = pos.relative(Direction.UP);
        BlockState blockState = level.getBlockState(neighbourPos);
        return MultifaceBlock.canAttachTo(level, Direction.UP, neighbourPos, blockState) || blockState.is((BlockState) this);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!canStayAtPosition(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return state.setValue(TIP, Boolean.valueOf(!level.getBlockState(pos.below()).is((BlockState) this)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!canStayAtPosition(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockPos growPos = getTip(level, pos).below();
        return canGrowInto(level.getBlockState(growPos)) && level.isInsideBuildHeight(growPos);
    }

    private boolean canGrowInto(final BlockState state) {
        return state.isAir();
    }

    public BlockPos getTip(final BlockGetter level, final BlockPos pos) {
        BlockState forwardState;
        BlockPos.MutableBlockPos forwardPos = pos.mutable();
        do {
            forwardPos.move(Direction.DOWN);
            forwardState = level.getBlockState(forwardPos);
        } while (forwardState.is((BlockState) this));
        return forwardPos.relative(Direction.UP).immutable();
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        BlockPos tipPos = getTip(level, pos).below();
        if (!canGrowInto(level.getBlockState(tipPos))) {
            return;
        }
        level.setBlockAndUpdate(tipPos, state.setValue(TIP, true));
    }
}
