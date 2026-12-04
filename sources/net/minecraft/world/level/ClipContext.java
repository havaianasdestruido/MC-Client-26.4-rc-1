package net.minecraft.world.level;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/ClipContext.class */
public class ClipContext {
    private final Vec3 from;
    private final Vec3 to;
    private final Block block;
    private final Fluid fluid;
    private final CollisionContext collisionContext;

    /* loaded from: client (1).jar:net/minecraft/world/level/ClipContext$ShapeGetter.class */
    public interface ShapeGetter {
        VoxelShape get(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context);
    }

    public ClipContext(final Vec3 from, final Vec3 to, final Block block, final Fluid fluid, final Entity entity) {
        this(from, to, block, fluid, CollisionContext.of(entity));
    }

    public ClipContext(final Vec3 from, final Vec3 to, final Block block, final Fluid fluid, final CollisionContext collisionContext) {
        this.from = from;
        this.to = to;
        this.block = block;
        this.fluid = fluid;
        this.collisionContext = collisionContext;
    }

    public Vec3 getTo() {
        return this.to;
    }

    public Vec3 getFrom() {
        return this.from;
    }

    public VoxelShape getBlockShape(final BlockState blockState, final BlockGetter level, final BlockPos pos) {
        return this.block.get(blockState, level, pos, this.collisionContext);
    }

    public VoxelShape getFluidShape(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
        return this.fluid.canPick(fluidState) ? fluidState.getShape(level, pos) : Shapes.empty();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/ClipContext$Block.class */
    public enum Block implements ShapeGetter {
        COLLIDER((v0, v1, v2, v3) -> {
            return v0.getCollisionShape(v1, v2, v3);
        }),
        OUTLINE((v0, v1, v2, v3) -> {
            return v0.getShape(v1, v2, v3);
        }),
        VISUAL((v0, v1, v2, v3) -> {
            return v0.getVisualShape(v1, v2, v3);
        });
        
        private final ShapeGetter shapeGetter;

        Block(final ShapeGetter getShape) {
            this.shapeGetter = getShape;
        }

        @Override // net.minecraft.world.level.ClipContext.ShapeGetter
        public VoxelShape get(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return this.shapeGetter.get(state, level, pos, context);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/ClipContext$Fluid.class */
    public enum Fluid {
        NONE(state -> {
            return false;
        }),
        SOURCE_ONLY((v0) -> {
            return v0.isSource();
        }),
        ANY(state2 -> {
            return !state2.isEmpty();
        }),
        WATER(fluidState -> {
            return fluidState.is((TagKey) FluidTags.WATER);
        });
        
        private final Predicate<FluidState> canPick;

        Fluid(final Predicate canPick) {
            this.canPick = canPick;
        }

        public boolean canPick(final FluidState fluidState) {
            return this.canPick.test(fluidState);
        }
    }
}
