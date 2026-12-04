package net.minecraft.world.level.block.state;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.FellFromLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.SolidDebugger;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour.class */
public abstract class BlockBehaviour implements FeatureElement {
    protected static final Direction[] UPDATE_SHAPE_ORDER = {Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP};
    protected final boolean hasCollision;
    protected final float explosionResistance;
    protected final boolean isRandomlyTicking;
    protected final Optional<ResourceKey<BlockSoundSet>> blockSoundSet;
    protected final float friction;
    protected final float speedFactor;
    protected final float jumpFactor;
    protected final float bounceRestitution;
    protected final float fallDistanceReduction;
    protected final boolean dynamicShape;
    protected final FeatureFlagSet requiredFeatures;
    protected final Properties properties;
    protected final Optional<ResourceKey<LootTable>> drops;
    protected final String descriptionId;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$OffsetFunction.class */
    public interface OffsetFunction {
        Vec3 evaluate(BlockState state, BlockPos pos);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$OffsetType.class */
    public enum OffsetType {
        NONE,
        XZ,
        XYZ
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$PostProcess.class */
    public interface PostProcess {
        BlockPos getPostProcessPos(BlockState state, BlockGetter level, BlockPos pos);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$StateArgumentPredicate.class */
    public interface StateArgumentPredicate<A> {
        boolean test(BlockState state, BlockGetter level, BlockPos pos, A a);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$StatePredicate.class */
    public interface StatePredicate {
        boolean test(BlockState state, BlockGetter level, BlockPos pos);
    }

    public abstract Item asItem();

    protected abstract Block asBlock();

    public BlockBehaviour(final Properties properties) {
        this.hasCollision = properties.hasCollision;
        this.drops = properties.effectiveDrops();
        this.descriptionId = properties.effectiveDescriptionId();
        this.explosionResistance = properties.explosionResistance;
        this.isRandomlyTicking = properties.isRandomlyTicking;
        this.blockSoundSet = properties.blockSoundSet;
        this.friction = properties.friction;
        this.speedFactor = properties.speedFactor;
        this.jumpFactor = properties.jumpFactor;
        this.bounceRestitution = properties.bounceRestitution;
        this.fallDistanceReduction = properties.fallDistanceReduction;
        this.dynamicShape = properties.dynamicShape;
        this.requiredFeatures = properties.requiredFeatures;
        this.properties = properties;
    }

    public Properties properties() {
        return this.properties;
    }

    protected void updateIndirectNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos, final int updateFlags, final int updateLimit) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        switch (type) {
            case LAND:
                return !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            case WATER:
                return state.getFluidState().is((TagKey) FluidTags.WATER);
            case AIR:
                return !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
    }

    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        if (state.isAir() || explosion.getBlockInteraction() == Explosion.BlockInteraction.TRIGGER_BLOCK) {
            return;
        }
        Block block = state.getBlock();
        if (block.dropFromExplosion(explosion)) {
            BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            LootParams.Builder params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity).withOptionalParameter(LootContextParams.THIS_ENTITY, explosion.getDirectSourceEntity());
            if (explosion.getBlockInteraction() == Explosion.BlockInteraction.DESTROY_WITH_DECAY) {
                params.withParameter(LootContextParams.EXPLOSION_RADIUS, Float.valueOf(explosion.radius()));
            }
            boolean doDropExperienceHack = explosion.getIndirectSourceEntity() instanceof Player;
            state.spawnAfterBreak(level, pos, ItemStack.EMPTY, doDropExperienceHack, explosion.getDirectSourceEntity());
            state.getDrops(params).forEach(stack -> {
                onHit.accept(stack, pos);
            });
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        block.wasExploded(level, pos, explosion);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return InteractionResult.PASS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    protected boolean showAsInteractableInSpectatorMode(final BlockState state, final Level level, final BlockPos pos, final BlockHitResult hitResult) {
        return state.getMenuProvider(level, pos) != null || (state.getBlock() instanceof Portal);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int b0, final int b1) {
        return false;
    }

    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.MODEL;
    }

    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public FluidState getFluidState(final BlockState state) {
        return Fluids.EMPTY.defaultFluidState();
    }

    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return false;
    }

    protected float getMaxHorizontalOffset() {
        return 0.25f;
    }

    protected float getMaxVerticalOffset() {
        return 0.2f;
    }

    @Override // net.minecraft.world.flag.FeatureElement
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }

    protected boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
        return false;
    }

    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        return state.canBeReplaced() && (context.getItemInHand().isEmpty() || !context.getItemInHand().is((ItemStack) asItem()));
    }

    protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
        return state.canBeReplaced() || !state.isSolid();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        if (this.drops.isEmpty()) {
            return Collections.emptyList();
        }
        LootParams lootParams = params.withParameter(LootContextParams.BLOCK_STATE, state).create(LootContextParamSets.BLOCK);
        ServerLevel level = lootParams.getLevel();
        LootTable table = level.getServer().reloadableRegistries().getLootTable(this.drops.get());
        return table.getRandomItems(lootParams);
    }

    protected long getSeed(final BlockState state, final BlockPos pos) {
        return Mth.getSeed(pos);
    }

    protected VoxelShape getOcclusionShape(final BlockState state) {
        return state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return getCollisionShape(state, level, pos, CollisionContext.empty());
    }

    protected VoxelShape getInteractionShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }

    protected int getLightDampening(final BlockState state) {
        if (state.isSolidRender()) {
            return 15;
        }
        return state.propagatesSkylightDown() ? 0 : 1;
    }

    protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        return null;
    }

    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return true;
    }

    protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.isCollisionShapeFullBlock(level, pos) ? 0.2f : 1.0f;
    }

    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return 0;
    }

    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.block();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.hasCollision ? state.getShape(level, pos) : Shapes.empty();
    }

    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return Shapes.block();
    }

    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Block.isShapeFullBlock(state.getCollisionShape(level, pos));
    }

    protected VoxelShape getVisualShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getCollisionShape(state, level, pos, context);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
    }

    protected float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
        float destroySpeed = state.getDestroySpeed(level, pos);
        if (destroySpeed == -1.0f) {
            return 0.0f;
        }
        int modifier = player.hasCorrectToolForDrops(state) ? 30 : 100;
        return (player.getDestroySpeed(state) / destroySpeed) / modifier;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience, final Entity breaker) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
    }

    protected boolean isSignalSource(final BlockState state) {
        return false;
    }

    protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return state.isSignalSource() && direction != null;
    }

    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return ownSignal(state, level, pos);
    }

    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
    }

    protected FellFromLocation getFellFromLocation(final BlockState state, final Level level, final BlockPos pos, final LivingEntity mob) {
        return FellFromLocation.OTHER_CLIMBABLE;
    }

    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return 0;
    }

    public final Optional<ResourceKey<LootTable>> getLootTable() {
        return this.drops;
    }

    public final String getDescriptionId() {
        return this.descriptionId;
    }

    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
    }

    protected boolean propagatesSkylightDown(final BlockState state) {
        return !Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) && state.getFluidState().isEmpty();
    }

    protected boolean isRandomlyTicking(final BlockState state) {
        return this.isRandomlyTicking;
    }

    protected Optional<ResourceKey<BlockSoundSet>> getSounds(final BlockState state) {
        return this.blockSoundSet;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(asItem());
    }

    public MapColor defaultMapColor() {
        return this.properties.mapColor.apply(asBlock().defaultBlockState());
    }

    public float defaultDestroyTime() {
        return this.properties.destroyTime;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$Properties.class */
    public static class Properties {
        private float explosionResistance;
        private float destroyTime;
        private boolean requiresCorrectToolForDrops;
        private boolean isRandomlyTicking;
        private float bounceRestitution;
        private ResourceKey<Block> id;
        private boolean isAir;
        private boolean ignitedByLava;
        @Deprecated
        private boolean liquid;
        @Deprecated
        private boolean forceSolidOff;
        private boolean forceSolidOn;
        private boolean replaceable;
        private boolean dynamicShape;
        private OffsetFunction offsetFunction;
        private float fallDistanceReduction;
        private Function<BlockState, MapColor> mapColor = blockState -> {
            return MapColor.NONE;
        };
        private boolean hasCollision = true;
        private Optional<ResourceKey<BlockSoundSet>> blockSoundSet = Optional.of(BlockSoundSets.STONE);
        private ToIntFunction<BlockState> lightEmission = blockState -> {
            return 0;
        };
        private float friction = 0.6f;
        private float speedFactor = 1.0f;
        private float jumpFactor = 1.0f;
        private DependantName<Block, Optional<ResourceKey<LootTable>>> drops = id -> {
            return Optional.of(ResourceKey.create(Registries.LOOT_TABLE, id.identifier().withPrefix("blocks/")));
        };
        private DependantName<Block, String> descriptionId = id -> {
            return Util.makeDescriptionId("block", id.identifier());
        };
        private boolean canOcclude = true;
        private PushReaction pushReaction = PushReaction.PUSH_PULL;
        private boolean spawnTerrainParticles = true;
        private NoteBlockInstrument instrument = NoteBlock.DEFAULT_INSTRUMENT;
        private StateArgumentPredicate<EntityType<?>> isValidSpawn = state, level, pos, entityType -> {
            return state.isFaceSturdy(level, pos, Direction.UP) && state.getLightEmission() < 14;
        };
        private StatePredicate isRedstoneConductor = (v0, v1, v2) -> {
            return v0.isCollisionShapeFullBlock(v1, v2);
        };
        private StatePredicate isSuffocating = state, level, pos -> {
            return state.is((TagKey) BlockTags.CAUSES_SUFFOCATION) && state.isCollisionShapeFullBlock(level, pos);
        };
        private StateArgumentPredicate<AABB> isViewBlocking = state, level, pos, aabb -> {
            return this.isSuffocating.test(state, level, pos);
        };
        private PostProcess postProcess = blockState, blockGetter, blockPos -> {
            return null;
        };
        private Predicate<BlockState> emissiveRendering = blockState -> {
            return false;
        };
        private FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;

        private Properties() {
        }

        public static Properties of() {
            return new Properties();
        }

        public static Properties ofFullCopy(final BlockBehaviour block) {
            Properties copyTo = ofLegacyCopy(block);
            Properties copyFrom = block.properties;
            copyTo.jumpFactor = copyFrom.jumpFactor;
            copyTo.isRedstoneConductor = copyFrom.isRedstoneConductor;
            copyTo.isValidSpawn = copyFrom.isValidSpawn;
            copyTo.postProcess = copyFrom.postProcess;
            copyTo.isSuffocating = copyFrom.isSuffocating;
            copyTo.isViewBlocking = copyFrom.isViewBlocking;
            copyTo.drops = copyFrom.drops;
            copyTo.descriptionId = copyFrom.descriptionId;
            return copyTo;
        }

        @Deprecated
        public static Properties ofLegacyCopy(final BlockBehaviour block) {
            Properties copyTo = new Properties();
            Properties copyFrom = block.properties;
            copyTo.destroyTime = copyFrom.destroyTime;
            copyTo.explosionResistance = copyFrom.explosionResistance;
            copyTo.hasCollision = copyFrom.hasCollision;
            copyTo.isRandomlyTicking = copyFrom.isRandomlyTicking;
            copyTo.lightEmission = copyFrom.lightEmission;
            copyTo.mapColor = copyFrom.mapColor;
            copyTo.blockSoundSet = copyFrom.blockSoundSet;
            copyTo.friction = copyFrom.friction;
            copyTo.speedFactor = copyFrom.speedFactor;
            copyTo.bounceRestitution = copyFrom.bounceRestitution;
            copyTo.dynamicShape = copyFrom.dynamicShape;
            copyTo.canOcclude = copyFrom.canOcclude;
            copyTo.isAir = copyFrom.isAir;
            copyTo.ignitedByLava = copyFrom.ignitedByLava;
            copyTo.liquid = copyFrom.liquid;
            copyTo.forceSolidOff = copyFrom.forceSolidOff;
            copyTo.forceSolidOn = copyFrom.forceSolidOn;
            copyTo.pushReaction = copyFrom.pushReaction;
            copyTo.requiresCorrectToolForDrops = copyFrom.requiresCorrectToolForDrops;
            copyTo.offsetFunction = copyFrom.offsetFunction;
            copyTo.spawnTerrainParticles = copyFrom.spawnTerrainParticles;
            copyTo.requiredFeatures = copyFrom.requiredFeatures;
            copyTo.emissiveRendering = copyFrom.emissiveRendering;
            copyTo.instrument = copyFrom.instrument;
            copyTo.replaceable = copyFrom.replaceable;
            return copyTo;
        }

        public Properties mapColor(final MapColor mapColor) {
            this.mapColor = blockState -> {
                return mapColor;
            };
            return this;
        }

        public Properties mapColor(final Function<BlockState, MapColor> mapColor) {
            this.mapColor = mapColor;
            return this;
        }

        public Properties noCollision() {
            this.hasCollision = false;
            this.canOcclude = false;
            return this;
        }

        public Properties noOcclusion() {
            this.canOcclude = false;
            return this;
        }

        public Properties friction(final float friction) {
            this.friction = friction;
            return this;
        }

        public Properties speedFactor(final float speedFactor) {
            this.speedFactor = speedFactor;
            return this;
        }

        public Properties jumpFactor(final float jumpFactor) {
            this.jumpFactor = jumpFactor;
            return this;
        }

        public Properties bounceRestitution(final float bounceRestitution) {
            this.bounceRestitution = bounceRestitution;
            return this;
        }

        public Properties fallDistanceReduction(final float fallDistanceReduction) {
            this.fallDistanceReduction = fallDistanceReduction;
            return this;
        }

        public Properties sound(final ResourceKey<BlockSoundSet> blockSoundSet) {
            this.blockSoundSet = Optional.of(blockSoundSet);
            return this;
        }

        public Properties noSound() {
            this.blockSoundSet = Optional.empty();
            return this;
        }

        public Properties lightLevel(final ToIntFunction<BlockState> lightEmission) {
            this.lightEmission = lightEmission;
            return this;
        }

        public Properties strength(final float destroyTime, final float explosionResistance) {
            return destroyTime(destroyTime).explosionResistance(explosionResistance);
        }

        public Properties instabreak() {
            return strength(0.0f);
        }

        public Properties strength(final float destroyTime) {
            strength(destroyTime, destroyTime);
            return this;
        }

        public Properties randomTicks() {
            this.isRandomlyTicking = true;
            return this;
        }

        public Properties dynamicShape() {
            this.dynamicShape = true;
            return this;
        }

        public Properties noLootTable() {
            this.drops = DependantName.fixed(Optional.empty());
            return this;
        }

        public Properties overrideLootTable(final Optional<ResourceKey<LootTable>> table) {
            this.drops = DependantName.fixed(table);
            return this;
        }

        protected Optional<ResourceKey<LootTable>> effectiveDrops() {
            return this.drops.get((ResourceKey) Objects.requireNonNull(this.id, "Block id not set"));
        }

        public Properties ignitedByLava() {
            this.ignitedByLava = true;
            return this;
        }

        public Properties liquid() {
            this.liquid = true;
            return this;
        }

        public Properties forceSolidOn() {
            this.forceSolidOn = true;
            return this;
        }

        @Deprecated
        public Properties forceSolidOff() {
            this.forceSolidOff = true;
            return this;
        }

        public Properties pushReaction(final PushReaction pushReaction) {
            this.pushReaction = pushReaction;
            return this;
        }

        public Properties air() {
            this.isAir = true;
            return this;
        }

        public Properties isValidSpawn(final StateArgumentPredicate<EntityType<?>> isValidSpawn) {
            this.isValidSpawn = isValidSpawn;
            return this;
        }

        public Properties isRedstoneConductor(final StatePredicate isRedstoneConductor) {
            this.isRedstoneConductor = isRedstoneConductor;
            return this;
        }

        public Properties isSuffocating(final StatePredicate isSuffocating) {
            this.isSuffocating = isSuffocating;
            return this;
        }

        public Properties isViewBlocking(final StateArgumentPredicate<AABB> isViewBlocking) {
            this.isViewBlocking = isViewBlocking;
            return this;
        }

        public Properties postProcess(final PostProcess postProcess) {
            this.postProcess = postProcess;
            return this;
        }

        public Properties emissiveRendering(final Predicate<BlockState> emissiveRendering) {
            this.emissiveRendering = emissiveRendering;
            return this;
        }

        public Properties requiresCorrectToolForDrops() {
            this.requiresCorrectToolForDrops = true;
            return this;
        }

        public Properties destroyTime(final float destroyTime) {
            this.destroyTime = destroyTime;
            return this;
        }

        public Properties explosionResistance(final float explosionResistance) {
            this.explosionResistance = Math.max(0.0f, explosionResistance);
            return this;
        }

        public Properties offsetType(final OffsetType offsetType) {
            OffsetFunction offsetFunction;
            switch (offsetType.ordinal()) {
                case 0:
                    offsetFunction = null;
                    break;
                case 1:
                    offsetFunction = state, pos -> {
                        Block block = state.getBlock();
                        long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
                        float maxHorizontalOffset = block.getMaxHorizontalOffset();
                        double x = Math.clamp(((((float) (seed & 15)) / 15.0f) - 0.5d) * 0.5d, -maxHorizontalOffset, maxHorizontalOffset);
                        double z = Math.clamp(((((float) ((seed >> 8) & 15)) / 15.0f) - 0.5d) * 0.5d, -maxHorizontalOffset, maxHorizontalOffset);
                        return new Vec3(x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, z);
                    };
                    break;
                case 2:
                    offsetFunction = state2, pos2 -> {
                        Block block = state2.getBlock();
                        long seed = Mth.getSeed(pos2.getX(), 0, pos2.getZ());
                        double y = ((((float) ((seed >> 4) & 15)) / 15.0f) - 1.0d) * block.getMaxVerticalOffset();
                        float maxHorizontalOffset = block.getMaxHorizontalOffset();
                        double x = Math.clamp(((((float) (seed & 15)) / 15.0f) - 0.5d) * 0.5d, -maxHorizontalOffset, maxHorizontalOffset);
                        double z = Math.clamp(((((float) ((seed >> 8) & 15)) / 15.0f) - 0.5d) * 0.5d, -maxHorizontalOffset, maxHorizontalOffset);
                        return new Vec3(x, y, z);
                    };
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            this.offsetFunction = offsetFunction;
            return this;
        }

        public Properties noTerrainParticles() {
            this.spawnTerrainParticles = false;
            return this;
        }

        public Properties requiredFeatures(final FeatureFlag... flags) {
            this.requiredFeatures = FeatureFlags.REGISTRY.subset(flags);
            return this;
        }

        public Properties instrument(final NoteBlockInstrument instrument) {
            this.instrument = instrument;
            return this;
        }

        public Properties replaceable() {
            this.replaceable = true;
            return this;
        }

        public Properties setId(final ResourceKey<Block> id) {
            this.id = id;
            return this;
        }

        public Properties overrideDescription(final String descriptionId) {
            this.descriptionId = DependantName.fixed(descriptionId);
            return this;
        }

        protected String effectiveDescriptionId() {
            return this.descriptionId.get((ResourceKey) Objects.requireNonNull(this.id, "Block id not set"));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase.class */
    public static abstract class BlockStateBase extends StateHolder<Block, BlockState> implements TypedInstance<Block> {
        private static final Direction[] DIRECTIONS = Direction.values();
        private static final VoxelShape[] EMPTY_OCCLUSION_SHAPES = (VoxelShape[]) Util.make(new VoxelShape[DIRECTIONS.length], s -> {
            Arrays.fill(s, Shapes.empty());
        });
        private static final VoxelShape[] FULL_BLOCK_OCCLUSION_SHAPES = (VoxelShape[]) Util.make(new VoxelShape[DIRECTIONS.length], s -> {
            Arrays.fill(s, Shapes.block());
        });
        private final int lightEmission;
        private final boolean useShapeForLightOcclusion;
        private final boolean isAir;
        private final boolean ignitedByLava;
        @Deprecated
        private final boolean liquid;
        @Deprecated
        private boolean legacySolid;
        private final PushReaction pushReaction;
        private final MapColor mapColor;
        private final float destroySpeed;
        private final boolean requiresCorrectToolForDrops;
        private final boolean canOcclude;
        private final StatePredicate isRedstoneConductor;
        private final StatePredicate isSuffocating;
        private final StateArgumentPredicate<AABB> isViewBlocking;
        private final PostProcess postProcess;
        private final Predicate<BlockState> emissiveRendering;
        private final OffsetFunction offsetFunction;
        private final boolean spawnTerrainParticles;
        private final NoteBlockInstrument instrument;
        private final boolean replaceable;
        private Cache cache;
        private FluidState fluidState;
        private boolean isRandomlyTicking;
        private boolean solidRender;
        private VoxelShape occlusionShape;
        private VoxelShape[] occlusionShapesByFace;
        private boolean propagatesSkylightDown;
        private int lightDampening;

        protected abstract BlockState asState();

        /* JADX INFO: Access modifiers changed from: protected */
        public BlockStateBase(final Block owner, final Property<?>[] propertyKeys, final Comparable<?>[] propertyValues) {
            super(owner, propertyKeys, propertyValues);
            this.fluidState = Fluids.EMPTY.defaultFluidState();
            Properties properties = owner.properties;
            this.lightEmission = properties.lightEmission.applyAsInt(asState());
            this.useShapeForLightOcclusion = owner.useShapeForLightOcclusion(asState());
            this.isAir = properties.isAir;
            this.ignitedByLava = properties.ignitedByLava;
            this.liquid = properties.liquid;
            this.pushReaction = properties.pushReaction;
            this.mapColor = properties.mapColor.apply(asState());
            this.destroySpeed = properties.destroyTime;
            this.requiresCorrectToolForDrops = properties.requiresCorrectToolForDrops;
            this.canOcclude = properties.canOcclude;
            this.isRedstoneConductor = properties.isRedstoneConductor;
            this.isSuffocating = properties.isSuffocating;
            this.isViewBlocking = properties.isViewBlocking;
            this.postProcess = properties.postProcess;
            this.emissiveRendering = properties.emissiveRendering;
            this.offsetFunction = properties.offsetFunction;
            this.spawnTerrainParticles = properties.spawnTerrainParticles;
            this.instrument = properties.instrument;
            this.replaceable = properties.replaceable;
        }

        private boolean calculateSolid() {
            if (((Block) this.owner).properties.forceSolidOn) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.FORCE_SOLID_ON);
            }
            if (((Block) this.owner).properties.forceSolidOff) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.FORCE_SOLID_OFF);
            }
            if (this.cache == null) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.NULL_CACHE);
            }
            VoxelShape shape = this.cache.collisionShape;
            if (shape.isEmpty()) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.EMPTY_COLLISION_SHAPE);
            }
            AABB bounds = shape.bounds();
            if (bounds.getSize() >= 0.7291666666666666d) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.LARGE_ENOUGH_COLLISION_SHAPE);
            }
            if (bounds.getYsize() >= 1.0d) {
                return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.HIGH_ENOUGH_COLLISION_SHAPE);
            }
            return SolidDebugger.logAndGet(typeHolder(), SolidDebugger.Reason.FALLTHROUGH);
        }

        public void initCache() {
            Direction[] directionArr;
            this.fluidState = ((Block) this.owner).getFluidState(asState());
            this.isRandomlyTicking = ((Block) this.owner).isRandomlyTicking(asState());
            if (!getBlock().hasDynamicShape()) {
                this.cache = new Cache(asState());
            }
            this.legacySolid = calculateSolid();
            this.occlusionShape = this.canOcclude ? ((Block) this.owner).getOcclusionShape(asState()) : Shapes.empty();
            this.solidRender = Block.isShapeFullBlock(this.occlusionShape);
            if (this.occlusionShape.isEmpty()) {
                this.occlusionShapesByFace = EMPTY_OCCLUSION_SHAPES;
            } else if (this.solidRender) {
                this.occlusionShapesByFace = FULL_BLOCK_OCCLUSION_SHAPES;
            } else {
                this.occlusionShapesByFace = new VoxelShape[DIRECTIONS.length];
                for (Direction direction : DIRECTIONS) {
                    this.occlusionShapesByFace[direction.ordinal()] = this.occlusionShape.getFaceShape(direction);
                }
            }
            this.propagatesSkylightDown = ((Block) this.owner).propagatesSkylightDown(asState());
            this.lightDampening = ((Block) this.owner).getLightDampening(asState());
        }

        public Block getBlock() {
            return (Block) this.owner;
        }

        @Override // net.minecraft.core.TypedInstance
        public Holder<Block> typeHolder() {
            return getBlock().builtInRegistryHolder();
        }

        @Deprecated
        public boolean isSolid() {
            return this.legacySolid;
        }

        public boolean isValidSpawn(final BlockGetter level, final BlockPos pos, final EntityType<?> type) {
            return getBlock().properties.isValidSpawn.test(asState(), level, pos, type);
        }

        public boolean propagatesSkylightDown() {
            return this.propagatesSkylightDown;
        }

        public int getLightDampening() {
            return this.lightDampening;
        }

        public VoxelShape getFaceOcclusionShape(final Direction direction) {
            return this.occlusionShapesByFace[direction.ordinal()];
        }

        public VoxelShape getOcclusionShape() {
            return this.occlusionShape;
        }

        public boolean hasLargeCollisionShape() {
            return this.cache == null || this.cache.largeCollisionShape;
        }

        public boolean useShapeForLightOcclusion() {
            return this.useShapeForLightOcclusion;
        }

        public int getLightEmission() {
            return this.lightEmission;
        }

        public boolean isAir() {
            return this.isAir;
        }

        public boolean ignitedByLava() {
            return this.ignitedByLava;
        }

        @Deprecated
        public boolean liquid() {
            return this.liquid;
        }

        public MapColor getMapColor(final BlockGetter level, final BlockPos pos) {
            return this.mapColor;
        }

        public BlockState rotate(final Rotation rotation) {
            return getBlock().rotate(asState(), rotation);
        }

        public BlockState mirror(final Mirror mirror) {
            return getBlock().mirror(asState(), mirror);
        }

        public RenderShape getRenderShape() {
            return getBlock().getRenderShape(asState());
        }

        public boolean emissiveRendering() {
            return this.emissiveRendering.test(asState());
        }

        public float getShadeBrightness(final BlockGetter level, final BlockPos pos) {
            return getBlock().getShadeBrightness(asState(), level, pos);
        }

        public boolean isRedstoneConductor(final BlockGetter level, final BlockPos pos) {
            return this.isRedstoneConductor.test(asState(), level, pos);
        }

        public boolean isSignalSource() {
            return getBlock().isSignalSource(asState());
        }

        public boolean shouldRedstoneWireConnectTo(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return getBlock().shouldRedstoneWireConnectTo(asState(), level, pos, direction);
        }

        public int getOwnSignal(final BlockGetter level, final BlockPos pos) {
            return getBlock().ownSignal(asState(), level, pos);
        }

        public int getSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return getBlock().getSignal(asState(), level, pos, direction);
        }

        public boolean hasAnalogOutputSignal() {
            return getBlock().hasAnalogOutputSignal(asState());
        }

        public int getAnalogOutputSignal(final Level level, final BlockPos pos, final Direction direction) {
            return getBlock().getAnalogOutputSignal(asState(), level, pos, direction);
        }

        public float getDestroySpeed(final BlockGetter level, final BlockPos pos) {
            return this.destroySpeed;
        }

        public float getDestroyProgress(final Player player, final BlockGetter level, final BlockPos pos) {
            return getBlock().getDestroyProgress(asState(), player, level, pos);
        }

        public int getDirectSignal(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return getBlock().getDirectSignal(asState(), level, pos, direction);
        }

        public PushReaction getPistonPushReaction() {
            return this.pushReaction;
        }

        public boolean isSolidRender() {
            return this.solidRender;
        }

        public boolean canOcclude() {
            return this.canOcclude;
        }

        public boolean skipRendering(final BlockState neighborState, final Direction direction) {
            return getBlock().skipRendering(asState(), neighborState, direction);
        }

        public VoxelShape getShape(final BlockGetter level, final BlockPos pos) {
            return getShape(level, pos, CollisionContext.empty());
        }

        public VoxelShape getShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return getBlock().getShape(asState(), level, pos, context);
        }

        public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos) {
            if (this.cache != null) {
                return this.cache.collisionShape;
            }
            return getCollisionShape(level, pos, CollisionContext.empty());
        }

        public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return getBlock().getCollisionShape(asState(), level, pos, context);
        }

        public VoxelShape getEntityInsideCollisionShape(final BlockGetter level, final BlockPos pos, final Entity entity) {
            return getBlock().getEntityInsideCollisionShape(asState(), level, pos, entity);
        }

        public VoxelShape getBlockSupportShape(final BlockGetter level, final BlockPos pos) {
            return getBlock().getBlockSupportShape(asState(), level, pos);
        }

        public VoxelShape getVisualShape(final BlockGetter level, final BlockPos pos, final CollisionContext context) {
            return getBlock().getVisualShape(asState(), level, pos, context);
        }

        public VoxelShape getInteractionShape(final BlockGetter level, final BlockPos pos) {
            return getBlock().getInteractionShape(asState(), level, pos);
        }

        public final boolean entityCanStandOn(final BlockGetter level, final BlockPos pos, final Entity entity) {
            return entityCanStandOnFace(level, pos, entity, Direction.UP);
        }

        public final boolean entityCanStandOnFace(final BlockGetter level, final BlockPos pos, final Entity entity, final Direction faceDirection) {
            return Block.isFaceFull(getCollisionShape(level, pos, CollisionContext.of(entity)), faceDirection);
        }

        public Vec3 getOffset(final BlockPos pos) {
            OffsetFunction function = this.offsetFunction;
            if (function != null) {
                return function.evaluate(asState(), pos);
            }
            return Vec3.ZERO;
        }

        public boolean hasOffsetFunction() {
            return this.offsetFunction != null;
        }

        public boolean triggerEvent(final Level level, final BlockPos pos, final int b0, final int b1) {
            return getBlock().triggerEvent(asState(), level, pos, b0, b1);
        }

        public void handleNeighborChanged(final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
            getBlock().neighborChanged(asState(), level, pos, block, orientation, movedByPiston);
        }

        public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, final int updateFlags) {
            updateNeighbourShapes(level, pos, updateFlags, 512);
        }

        public final void updateNeighbourShapes(final LevelAccessor level, final BlockPos pos, final int updateFlags, final int updateLimit) {
            Direction[] directionArr;
            BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
            for (Direction direction : BlockBehaviour.UPDATE_SHAPE_ORDER) {
                blockPos.setWithOffset(pos, direction);
                level.neighborShapeChanged(direction.getOpposite(), blockPos, pos, asState(), updateFlags, updateLimit);
            }
        }

        public final void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, final int updateFlags) {
            updateIndirectNeighbourShapes(level, pos, updateFlags, 512);
        }

        public void updateIndirectNeighbourShapes(final LevelAccessor level, final BlockPos pos, final int updateFlags, final int updateLimit) {
            getBlock().updateIndirectNeighbourShapes(asState(), level, pos, updateFlags, updateLimit);
        }

        public void onPlace(final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
            getBlock().onPlace(asState(), level, pos, oldState, movedByPiston);
        }

        public void affectNeighborsAfterRemoval(final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
            getBlock().affectNeighborsAfterRemoval(asState(), level, pos, movedByPiston);
        }

        public void onExplosionHit(final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
            getBlock().onExplosionHit(asState(), level, pos, explosion, onHit);
        }

        public void tick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
            getBlock().tick(asState(), level, pos, random);
        }

        public void randomTick(final ServerLevel level, final BlockPos pos, final RandomSource random) {
            getBlock().randomTick(asState(), level, pos, random);
        }

        public void entityInside(final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
            getBlock().entityInside(asState(), level, pos, entity, effectApplier, isPrecise);
        }

        public FellFromLocation getFellFromLocation(final Level level, final BlockPos pos, final LivingEntity mob) {
            return getBlock().getFellFromLocation(asState(), level, pos, mob);
        }

        public void spawnAfterBreak(final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience, final Entity breaker) {
            getBlock().spawnAfterBreak(asState(), level, pos, tool, dropExperience, breaker);
        }

        public List<ItemStack> getDrops(final LootParams.Builder params) {
            return getBlock().getDrops(asState(), params);
        }

        public InteractionResult useItemOn(final ItemStack itemStack, final Level level, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
            return getBlock().useItemOn(itemStack, asState(), level, hitResult.getBlockPos(), player, hand, hitResult);
        }

        public InteractionResult useWithoutItem(final Level level, final Player player, final BlockHitResult hitResult) {
            return getBlock().useWithoutItem(asState(), level, hitResult.getBlockPos(), player, hitResult);
        }

        public boolean showAsInteractableInSpectatorMode(final Level level, final BlockPos pos, final BlockHitResult hitResult) {
            return getBlock().showAsInteractableInSpectatorMode(asState(), level, pos, hitResult);
        }

        public void attack(final Level level, final BlockPos pos, final Player player) {
            getBlock().attack(asState(), level, pos, player);
        }

        public boolean isSuffocating(final BlockGetter level, final BlockPos pos) {
            return this.isSuffocating.test(asState(), level, pos);
        }

        public boolean isLightPermeable() {
            return !this.solidRender || getLightDampening() == 0;
        }

        public boolean isViewBlocking(final BlockGetter level, final BlockPos blockPos, final AABB nearPlaneBox) {
            return this.isViewBlocking.test(asState(), level, blockPos, nearPlaneBox);
        }

        public BlockState updateShape(final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
            return getBlock().updateShape(asState(), level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }

        public boolean isPathfindable(final PathComputationType type) {
            return getBlock().isPathfindable(asState(), type);
        }

        public boolean canBeReplaced(final BlockPlaceContext context) {
            return getBlock().canBeReplaced(asState(), context);
        }

        public boolean canBeReplaced(final Fluid fluid) {
            return getBlock().canBeReplaced(asState(), fluid);
        }

        public boolean canBeReplaced() {
            return this.replaceable;
        }

        public boolean canSurvive(final LevelReader level, final BlockPos pos) {
            return getBlock().canSurvive(asState(), level, pos);
        }

        public BlockPos getPostProcessPos(final BlockGetter level, final BlockPos pos) {
            return this.postProcess.getPostProcessPos(asState(), level, pos);
        }

        public MenuProvider getMenuProvider(final Level level, final BlockPos pos) {
            return getBlock().getMenuProvider(asState(), level, pos);
        }

        public boolean is(final TagKey<Block> tag, final Predicate<BlockStateBase> predicate) {
            return is((TagKey) tag) && predicate.test(this);
        }

        public boolean hasBlockEntity() {
            return getBlock() instanceof EntityBlock;
        }

        public boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
            return getBlock().shouldChangedStateKeepBlockEntity(oldState);
        }

        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockEntityType<T> type) {
            if (getBlock() instanceof EntityBlock) {
                return ((EntityBlock) getBlock()).getTicker(level, asState(), type);
            }
            return null;
        }

        public FluidState getFluidState() {
            return this.fluidState;
        }

        public boolean isRandomlyTicking() {
            return this.isRandomlyTicking;
        }

        public long getSeed(final BlockPos pos) {
            return getBlock().getSeed(asState(), pos);
        }

        public Optional<ResourceKey<BlockSoundSet>> getSounds() {
            return getBlock().getSounds(asState());
        }

        public Optional<Holder<BlockSoundSet>> getSoundsAsHolder(final LevelReader level) {
            Optional<ResourceKey<BlockSoundSet>> sounds = getSounds();
            RegistryAccess registryAccess = level.registryAccess();
            Objects.requireNonNull(registryAccess);
            return sounds.flatMap(this::get);
        }

        public BlockSoundSet getSounds(final LevelReader level) {
            return (BlockSoundSet) getSoundsAsHolder(level).map((v0) -> {
                return v0.value();
            }).orElse(BlockSoundSet.EMPTY);
        }

        public void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile entity) {
            getBlock().onProjectileHit(level, state, blockHit, entity);
        }

        public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction direction) {
            return isFaceSturdy(level, pos, direction, SupportType.FULL);
        }

        public boolean isFaceSturdy(final BlockGetter level, final BlockPos pos, final Direction direction, final SupportType supportType) {
            if (this.cache != null) {
                return this.cache.isFaceSturdy(direction, supportType);
            }
            return supportType.isSupporting(asState(), level, pos, direction);
        }

        public boolean isCollisionShapeFullBlock(final BlockGetter level, final BlockPos pos) {
            if (this.cache != null) {
                return this.cache.isCollisionShapeFullBlock;
            }
            return getBlock().isCollisionShapeFullBlock(asState(), level, pos);
        }

        public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final boolean includeData) {
            return getBlock().getCloneItemStack(level, pos, asState(), includeData);
        }

        public boolean requiresCorrectToolForDrops() {
            return this.requiresCorrectToolForDrops;
        }

        public boolean shouldSpawnTerrainParticles() {
            return this.spawnTerrainParticles;
        }

        public BlockState withPropertiesOf(final BlockState source) {
            BlockState result = asState();
            for (Property<?> property : source.getBlock().getStateDefinition().getProperties()) {
                result = copyProperty(source, result, property);
            }
            return result;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public static <T extends Comparable<T>> BlockState copyProperty(final BlockState from, final BlockState to, final Property<T> property) {
            return (BlockState) to.trySetValue(property, from.getValue(property));
        }

        public NoteBlockInstrument instrument() {
            return this.instrument;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase$Cache.class */
        public static final class Cache {
            private static final Direction[] DIRECTIONS = Direction.values();
            private static final int SUPPORT_TYPE_COUNT = SupportType.values().length;
            public final VoxelShape collisionShape;
            public final boolean largeCollisionShape;
            private final boolean[] faceSturdy;
            public final boolean isCollisionShapeFullBlock;

            private Cache(final BlockState state) {
                Direction[] directionArr;
                SupportType[] values;
                Block block = state.getBlock();
                this.collisionShape = block.getCollisionShape(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                if (!this.collisionShape.isEmpty() && state.hasOffsetFunction()) {
                    throw new IllegalStateException(String.format(Locale.ROOT, "%s has a collision shape and an offset type, but is not marked as dynamicShape in its properties.", BuiltInRegistries.BLOCK.getKey(block)));
                }
                this.largeCollisionShape = Arrays.stream(Direction.Axis.values()).anyMatch(axis -> {
                    return this.collisionShape.min(axis) < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE || this.collisionShape.max(axis) > 1.0d;
                });
                this.faceSturdy = new boolean[DIRECTIONS.length * SUPPORT_TYPE_COUNT];
                for (Direction direction : DIRECTIONS) {
                    for (SupportType type : SupportType.values()) {
                        this.faceSturdy[getFaceSupportIndex(direction, type)] = type.isSupporting(state, EmptyBlockGetter.INSTANCE, BlockPos.ZERO, direction);
                    }
                }
                this.isCollisionShapeFullBlock = Block.isShapeFullBlock(state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
            }

            public boolean isFaceSturdy(final Direction direction, final SupportType supportType) {
                return this.faceSturdy[getFaceSupportIndex(direction, supportType)];
            }

            private static int getFaceSupportIndex(final Direction direction, final SupportType supportType) {
                return (direction.ordinal() * SUPPORT_TYPE_COUNT) + supportType.ordinal();
            }
        }
    }
}
