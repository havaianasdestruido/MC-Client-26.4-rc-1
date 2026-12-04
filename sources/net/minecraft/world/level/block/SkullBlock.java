package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SkullBlock.class */
public class SkullBlock extends AbstractSkullBlock {
    public static final int MAX = RotationSegment.getMaxSegmentIndex();
    private static final int ROTATIONS = MAX + 1;
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    private static final VoxelShape SHAPE = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d);
    private static final VoxelShape SHAPE_PIGLIN = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.0d);
    private static final VoxelShape SHAPE_DRAGON_OUTLINE = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 8.5d);

    /* loaded from: client (1).jar:net/minecraft/world/level/block/SkullBlock$Type.class */
    public interface Type extends StringRepresentable {
        public static final Map<String, Type> TYPES = new Object2ObjectArrayMap();
        public static final Codec<Type> CODEC;

        static {
            Function function = (v0) -> {
                return v0.getSerializedName();
            };
            Map<String, Type> map = TYPES;
            Objects.requireNonNull(map);
            CODEC = Codec.stringResolver(function, (v1) -> {
                return r1.get(v1);
            });
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/SkullBlock$Types.class */
    public enum Types implements Type {
        SKELETON("skeleton"),
        WITHER_SKELETON("wither_skeleton"),
        PLAYER("player"),
        ZOMBIE("zombie"),
        CREEPER("creeper"),
        PIGLIN("piglin"),
        DRAGON("dragon");
        
        private final String name;

        Types(final String name) {
            this.name = name;
            TYPES.put(name, this);
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SkullBlock(final Type type, final BlockBehaviour.Properties properties) {
        super(type, properties);
        registerDefaultState(defaultBlockState().setValue(ROTATION, 0));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (getType() == Types.DRAGON) {
            return SHAPE_DRAGON_OUTLINE;
        }
        return getCollisionShape(state, level, pos, context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getType() == Types.PIGLIN ? SHAPE_PIGLIN : SHAPE;
    }

    @Override // net.minecraft.world.level.block.AbstractSkullBlock, net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(ROTATION, Integer.valueOf(RotationSegment.convertToSegment(context.getRotation())));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(ROTATION, Integer.valueOf(rotation.rotate(((Integer) state.getValue(ROTATION)).intValue(), ROTATIONS)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.setValue(ROTATION, Integer.valueOf(mirror.mirror(((Integer) state.getValue(ROTATION)).intValue(), ROTATIONS)));
    }

    @Override // net.minecraft.world.level.block.AbstractSkullBlock, net.minecraft.world.level.block.Block
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION);
    }
}
