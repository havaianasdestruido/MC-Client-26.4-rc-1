package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SegmentableBlock.class */
public interface SegmentableBlock {
    public static final int MIN_SEGMENT = 1;
    public static final int MAX_SEGMENT = 4;
    public static final IntegerProperty AMOUNT = BlockStateProperties.SEGMENT_AMOUNT;

    default Function<BlockState, VoxelShape> getShapeCalculator(final EnumProperty<Direction> facing, final IntegerProperty amount) {
        Map<Direction, VoxelShape> shapes = Shapes.rotateHorizontal(Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d, getShapeHeight(), 8.0d));
        return state -> {
            VoxelShape shape = Shapes.empty();
            Direction direction = (Direction) state.getValue(facing);
            int count = ((Integer) state.getValue(amount)).intValue();
            for (int i = 0; i < count; i++) {
                shape = Shapes.or(shape, (VoxelShape) shapes.get(direction));
                direction = direction.getCounterClockWise();
            }
            return shape.singleEncompassing();
        };
    }

    default IntegerProperty getSegmentAmountProperty() {
        return AMOUNT;
    }

    default double getShapeHeight() {
        return 1.0d;
    }

    default boolean canBeReplaced(final BlockState state, final BlockPlaceContext context, final IntegerProperty segment) {
        return !context.isSecondaryUseActive() && context.getItemInHand().is((ItemStack) state.getBlock().asItem()) && ((Integer) state.getValue(segment)).intValue() < 4;
    }

    default BlockState getStateForPlacement(final BlockPlaceContext context, final Block block, final IntegerProperty segment, final EnumProperty<Direction> facing) {
        BlockState state = context.getClickedBlockState();
        if (state.is((BlockState) block)) {
            return state.setValue(segment, Integer.valueOf(Math.min(4, ((Integer) state.getValue(segment)).intValue() + 1)));
        }
        return block.defaultBlockState().setValue(facing, context.getHorizontalDirection().getOpposite());
    }
}
