package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/AbstractCauldronBlock.class */
public abstract class AbstractCauldronBlock extends Block {
    protected static final int FLOOR_LEVEL = 4;
    private static final VoxelShape SHAPE_INSIDE = Block.column(12.0d, 4.0d, 16.0d);
    protected static final VoxelShape SHAPE = (VoxelShape) Util.make(() -> {
        return Shapes.join(Shapes.block(), Shapes.or(Block.column(16.0d, 8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d), Block.column(8.0d, 16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d), Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 3.0d), SHAPE_INSIDE), BooleanOp.ONLY_FIRST);
    });
    protected final CauldronInteraction.Dispatcher interactions;

    public abstract boolean isFull(final BlockState state);

    public AbstractCauldronBlock(final BlockBehaviour.Properties properties, final CauldronInteraction.Dispatcher interactions) {
        super(properties);
        this.interactions = interactions;
    }

    protected double getContentHeight(final BlockState state) {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        CauldronInteraction behavior = this.interactions.get(itemStack);
        return behavior.interact(state, level, pos, player, hand, itemStack);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return SHAPE_INSIDE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState cauldronState, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        Fluid fluid;
        BlockPos stalactitePos = PointedDripstoneBlock.findStalactiteTipAboveCauldron(level, pos);
        if (stalactitePos != null && (fluid = PointedDripstoneBlock.getCauldronFillFluidType(level, stalactitePos)) != Fluids.EMPTY && canReceiveStalactiteDrip(fluid)) {
            receiveStalactiteDrip(cauldronState, level, pos, fluid);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canReceiveStalactiteDrip(final Fluid fluid) {
        return false;
    }

    protected void receiveStalactiteDrip(final BlockState state, final Level level, final BlockPos pos, final Fluid fluid) {
    }
}
