package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/GrowingPlantBlock.class */
public abstract class GrowingPlantBlock extends Block {
    protected final Direction growthDirection;
    protected final boolean scheduleFluidTicks;
    protected final VoxelShape shape;

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract GrowingPlantHeadBlock getHeadBlock();

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract Block getBodyBlock();

    /* JADX INFO: Access modifiers changed from: protected */
    public GrowingPlantBlock(final BlockBehaviour.Properties properties, final Direction growthDirection, final VoxelShape shape, final boolean scheduleFluidTicks) {
        super(properties);
        this.growthDirection = growthDirection;
        this.shape = shape;
        this.scheduleFluidTicks = scheduleFluidTicks;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState growthDirectionState = context.getLevel().getBlockState(context.getClickedPos().relative(this.growthDirection));
        if (growthDirectionState.is((BlockState) getHeadBlock()) || growthDirectionState.is((BlockState) getBodyBlock())) {
            return getBodyBlock().defaultBlockState();
        }
        return getStateForPlacement(context.getLevel().getRandom());
    }

    public BlockState getStateForPlacement(final RandomSource random) {
        return defaultBlockState();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos attachedToPos = pos.relative(this.growthDirection.getOpposite());
        BlockState attachedToState = level.getBlockState(attachedToPos);
        if (canAttachTo(attachedToState)) {
            return attachedToState.is((BlockState) getHeadBlock()) || attachedToState.is((BlockState) getBodyBlock()) || attachedToState.isFaceSturdy(level, attachedToPos, this.growthDirection);
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canAttachTo(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shape;
    }
}
