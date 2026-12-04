package net.minecraft.world.level.material;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/material/FluidState.class */
public final class FluidState extends StateHolder<Fluid, FluidState> implements TypedInstance<Fluid> {
    public static final Codec<FluidState> CODEC = codec(BuiltInRegistries.FLUID.byNameCodec(), (v0) -> {
        return v0.defaultFluidState();
    }, (v0) -> {
        return v0.getStateDefinition();
    }).stable();
    public static final int AMOUNT_MAX = 9;
    public static final int AMOUNT_FULL = 8;

    public FluidState(final Fluid owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
        super(owner, propertyKeys, propertyValues);
    }

    public Fluid getType() {
        return (Fluid) this.owner;
    }

    public boolean isSource() {
        return getType().isSource(this);
    }

    public boolean isSourceOfType(final Fluid fluidType) {
        return this.owner == fluidType && ((Fluid) this.owner).isSource(this);
    }

    public boolean isSourceOfType(final TagKey<Fluid> fluidTag) {
        return ((Fluid) this.owner).builtInRegistryHolder().is(fluidTag) && ((Fluid) this.owner).isSource(this);
    }

    public boolean isFalling() {
        return ((Fluid) this.owner).isFalling(this);
    }

    public boolean isEmpty() {
        return getType().isEmpty();
    }

    public float getHeight(final BlockGetter level, final BlockPos pos) {
        return getType().getHeight(this, level, pos);
    }

    public float getHeightForCamera(final BlockGetter level, final BlockPos pos) {
        if (isSource()) {
            BlockPos posAbove = pos.above();
            if (level.getBlockState(posAbove).isFaceSturdy(level, posAbove, Direction.DOWN)) {
                return 1.0f;
            }
        }
        return getHeight(level, pos);
    }

    public float getOwnHeight() {
        return getType().getOwnHeight(this);
    }

    public boolean isFull() {
        return getAmount() == 8;
    }

    public int getAmount() {
        return getType().getAmount(this);
    }

    public boolean shouldRenderBackwardUpFace(final BlockGetter level, final BlockPos above) {
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                BlockPos offset = above.offset(ox, 0, oz);
                FluidState fluidState = level.getFluidState(offset);
                if (!fluidState.is((FluidState) getType()) && !level.getBlockState(offset).isSolidRender()) {
                    return true;
                }
            }
        }
        return false;
    }

    public void tick(final ServerLevel level, final BlockPos pos, final BlockState blockState) {
        getType().tick(level, pos, blockState, this);
    }

    public void animateTick(final Level level, final BlockPos pos, final RandomSource random) {
        getType().animateTick(level, pos, this, random);
    }

    public boolean isRandomlyTicking() {
        return getType().isRandomlyTicking();
    }

    public void randomTick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        getType().randomTick(level, pos, this, random);
    }

    public Vec3 getFlow(final BlockGetter level, final BlockPos pos) {
        return getType().getFlow(level, pos, this);
    }

    public BlockState createLegacyBlock() {
        return getType().createLegacyBlock(this);
    }

    public ParticleOptions getDripParticle() {
        return getType().getDripParticle();
    }

    @Override // net.minecraft.core.TypedInstance
    public Holder<Fluid> typeHolder() {
        return getType().builtInRegistryHolder();
    }

    public float getExplosionResistance() {
        return getType().getExplosionResistance();
    }

    public boolean canBeReplacedWith(final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
        return getType().canBeReplacedWith(this, level, pos, other, direction);
    }

    public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
        return getType().getShape(this, level, pos);
    }

    public AABB getAABB(final BlockGetter level, final BlockPos pos) {
        return getType().getAABB(this, level, pos);
    }

    public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
        getType().entityInside(level, pos, entity, effectApplier);
    }
}
