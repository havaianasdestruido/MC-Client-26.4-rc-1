package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CrossCollisionBlock.class */
public abstract class CrossCollisionBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = (Map) PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(e -> {
        return ((Direction) e.getKey()).getAxis().isHorizontal();
    }).collect(Util.toMap());
    private final Function<BlockState, VoxelShape> collisionShapes;
    private final Function<BlockState, VoxelShape> shapes;

    /* JADX INFO: Access modifiers changed from: protected */
    public CrossCollisionBlock(final float postWidth, final float postHeight, final float wallWidth, final float wallHeight, final float collisionHeight, final BlockBehaviour.Properties properties) {
        super(properties);
        this.collisionShapes = makeShapes(postWidth, collisionHeight, wallWidth, 0.0f, collisionHeight);
        this.shapes = makeShapes(postWidth, postHeight, wallWidth, 0.0f, wallHeight);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Function<BlockState, VoxelShape> makeShapes(final float postWidth, final float postHeight, final float wallWidth, final float wallBottom, final float wallTop) {
        VoxelShape post = Block.column(postWidth, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, postHeight);
        Map<Direction, VoxelShape> arms = Shapes.rotateHorizontal(Block.boxZ(wallWidth, wallBottom, wallTop, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d));
        return getShapeForEachState(state -> {
            VoxelShape shape = post;
            for (Map.Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
                if (((Boolean) state.getValue(entry.getValue())).booleanValue()) {
                    shape = Shapes.or(shape, (VoxelShape) arms.get(entry.getKey()));
                }
            }
            return shape;
        }, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !((Boolean) state.getValue(WATERLOGGED)).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.collisionShapes.apply(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                return state.setValue(NORTH, (Boolean) state.getValue(SOUTH)).setValue(EAST, (Boolean) state.getValue(WEST)).setValue(SOUTH, (Boolean) state.getValue(NORTH)).setValue(WEST, (Boolean) state.getValue(EAST));
            case COUNTERCLOCKWISE_90:
                return state.setValue(NORTH, (Boolean) state.getValue(EAST)).setValue(EAST, (Boolean) state.getValue(SOUTH)).setValue(SOUTH, (Boolean) state.getValue(WEST)).setValue(WEST, (Boolean) state.getValue(NORTH));
            case CLOCKWISE_90:
                return state.setValue(NORTH, (Boolean) state.getValue(WEST)).setValue(EAST, (Boolean) state.getValue(NORTH)).setValue(SOUTH, (Boolean) state.getValue(EAST)).setValue(WEST, (Boolean) state.getValue(SOUTH));
            default:
                return state;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT:
                return state.setValue(NORTH, (Boolean) state.getValue(SOUTH)).setValue(SOUTH, (Boolean) state.getValue(NORTH));
            case FRONT_BACK:
                return state.setValue(EAST, (Boolean) state.getValue(WEST)).setValue(WEST, (Boolean) state.getValue(EAST));
            default:
                return super.mirror(state, mirror);
        }
    }
}
