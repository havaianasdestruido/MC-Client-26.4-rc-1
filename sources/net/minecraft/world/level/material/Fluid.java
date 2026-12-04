package net.minecraft.world.level.material;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/material/Fluid.class */
public abstract class Fluid {
    public static final IdMapper<FluidState> FLUID_STATE_REGISTRY = new IdMapper<>();
    protected final StateDefinition<Fluid, FluidState> stateDefinition;
    private final ResourceKey<Item> bucketItem;
    private final Optional<SoundEvent> pickupSound;
    private final ParticleOptions dripParticle;
    private final float explosionResistance;
    private final boolean randomTicking;
    private FluidState defaultFluidState;
    private final Holder.Reference<Fluid> builtInRegistryHolder = BuiltInRegistries.FLUID.createIntrusiveHolder(this);
    private final float drag;
    private final FogType fogType;
    private final boolean useCameraPositionForFogDetection;
    private final float fallDistanceMultiplier;
    private final OptionalDouble dripstoneTransferProbability;
    private final boolean pathfindable;

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract boolean canBeReplacedWith(FluidState state, final BlockGetter level, final BlockPos pos, FluidState other, Direction direction);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState fluidState);

    public abstract int getTickDelay(LevelReader level);

    public abstract float getHeight(FluidState fluidState, final BlockGetter level, final BlockPos pos);

    public abstract float getOwnHeight(FluidState fluidState);

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract BlockState createLegacyBlock(FluidState fluidState);

    public abstract boolean isSource(FluidState fluidState);

    public abstract boolean isFalling(final FluidState fluidState);

    public abstract int getAmount(FluidState fluidState);

    public abstract VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos);

    /* JADX INFO: Access modifiers changed from: protected */
    public Fluid(final Properties properties) {
        StateDefinition.Builder<Fluid, FluidState> builder = new StateDefinition.Builder<>(this);
        createFluidStateDefinition(builder);
        this.stateDefinition = builder.create((v0) -> {
            return v0.defaultFluidState();
        }, FluidState::new);
        registerDefaultState(makeDefaultState(this.stateDefinition.any()));
        this.bucketItem = properties.bucketItem;
        this.pickupSound = properties.pickupSound;
        this.dripParticle = properties.dripParticle;
        this.explosionResistance = properties.explosionResistance;
        this.randomTicking = properties.randomTicking;
        this.drag = properties.drag;
        this.fogType = properties.fogType;
        this.useCameraPositionForFogDetection = properties.useCameraPositionForFogDetection;
        this.fallDistanceMultiplier = properties.fallDistanceMultiplier;
        this.dripstoneTransferProbability = properties.dripstoneTransferProbability;
        this.pathfindable = properties.pathfindable;
    }

    protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
    }

    protected FluidState makeDefaultState(final FluidState state) {
        return state;
    }

    public StateDefinition<Fluid, FluidState> getStateDefinition() {
        return this.stateDefinition;
    }

    protected final void registerDefaultState(final FluidState state) {
        this.defaultFluidState = state;
    }

    public final FluidState defaultFluidState() {
        return this.defaultFluidState;
    }

    public ResourceKey<Item> getBucket() {
        return this.bucketItem;
    }

    public float getFallDistanceMultiplier() {
        return this.fallDistanceMultiplier;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void animateTick(final Level level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tick(final ServerLevel level, final BlockPos pos, final BlockState blockState, final FluidState fluidState) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void randomTick(final ServerLevel level, final BlockPos pos, final FluidState fluidState, final RandomSource random) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ParticleOptions getDripParticle() {
        return this.dripParticle;
    }

    public double getFlowScale(final Level level) {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isRandomlyTicking() {
        return this.randomTicking;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isEmpty() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getExplosionResistance() {
        return this.explosionResistance;
    }

    public AABB getAABB(final FluidState state, final BlockGetter level, final BlockPos pos) {
        if (isEmpty()) {
            return null;
        }
        float height = state.getHeight(level, pos);
        return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0d, pos.getY() + height, pos.getZ() + 1.0d);
    }

    public Optional<SoundEvent> getPickupSound() {
        return this.pickupSound;
    }

    @Deprecated
    public Holder.Reference<Fluid> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    public float getDrag() {
        return this.drag;
    }

    public FogType getFogType() {
        return this.fogType;
    }

    public boolean getUseCameraPositionForFogDetection() {
        return this.useCameraPositionForFogDetection;
    }

    public OptionalDouble dripstoneTransferProbability() {
        return this.dripstoneTransferProbability;
    }

    public boolean isPathfindable() {
        return this.pathfindable;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/material/Fluid$Properties.class */
    public static class Properties {
        private ParticleOptions dripParticle;
        private float explosionResistance;
        private boolean randomTicking;
        private boolean useCameraPositionForFogDetection;
        private float fallDistanceMultiplier;
        private boolean pathfindable;
        private ResourceKey<Item> bucketItem = BlockItemIds.AIR.item();
        private Optional<SoundEvent> pickupSound = Optional.empty();
        private float drag = 1.0f;
        private FogType fogType = FogType.NONE;
        private OptionalDouble dripstoneTransferProbability = OptionalDouble.empty();

        private Properties() {
        }

        public static Properties of() {
            return new Properties();
        }

        public Properties bucketItem(final ResourceKey<Item> bucketItem) {
            this.bucketItem = bucketItem;
            return this;
        }

        public Properties soundEvent(final SoundEvent pickupSound) {
            this.pickupSound = Optional.of(pickupSound);
            return this;
        }

        public Properties dripParticle(final ParticleOptions dripParticle) {
            this.dripParticle = dripParticle;
            return this;
        }

        public Properties explosionResistance(final float explosionResistance) {
            this.explosionResistance = explosionResistance;
            return this;
        }

        public Properties randomTicking() {
            this.randomTicking = true;
            return this;
        }

        public Properties drag(final float drag) {
            this.drag = drag;
            return this;
        }

        public Properties fogType(final FogType fogType) {
            this.fogType = fogType;
            return this;
        }

        public Properties useCameraPositionForFogDetection() {
            this.useCameraPositionForFogDetection = true;
            return this;
        }

        public Properties fallDistanceMultiplier(final float fallDistanceMultiplier) {
            this.fallDistanceMultiplier = fallDistanceMultiplier;
            return this;
        }

        public Properties dripstoneTransferProbability(final double dripstoneTransferProbability) {
            this.dripstoneTransferProbability = OptionalDouble.of(dripstoneTransferProbability);
            return this;
        }

        public Properties pathfindable() {
            this.pathfindable = true;
            return this;
        }
    }
}
