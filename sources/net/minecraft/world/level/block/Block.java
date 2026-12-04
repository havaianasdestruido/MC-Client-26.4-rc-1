package net.minecraft.world.level.block;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/Block.class */
public class Block extends BlockBehaviour implements ItemLike {
    private final Holder.Reference<Block> builtInRegistryHolder;
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockState> BLOCK_STATE_REGISTRY_STREAM_CODEC;
    private static final LoadingCache<VoxelShape, Boolean> SHAPE_FULL_BLOCK_CACHE;
    public static final int UPDATE_NEIGHBORS = 1;
    public static final int UPDATE_CLIENTS = 2;
    public static final int UPDATE_INVISIBLE = 4;
    public static final int UPDATE_IMMEDIATE = 8;
    public static final int UPDATE_KNOWN_SHAPE = 16;
    public static final int UPDATE_SUPPRESS_DROPS = 32;
    public static final int UPDATE_MOVE_BY_PISTON = 64;
    public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128;
    public static final int UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS = 256;
    public static final int UPDATE_SKIP_ON_PLACE = 512;
    public static final int UPDATE_NONE = 260;
    public static final int UPDATE_ALL = 3;
    public static final int UPDATE_ALL_IMMEDIATE = 11;
    public static final int UPDATE_SKIP_ALL_SIDEEFFECTS = 816;
    public static final float INDESTRUCTIBLE = -1.0f;
    public static final float INSTANT = 0.0f;
    public static final int UPDATE_LIMIT = 512;
    protected final StateDefinition<Block, BlockState> stateDefinition;
    private BlockState defaultBlockState;
    private Item item;
    private static final int CACHE_SIZE = 256;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<ShapePairKey>> OCCLUSION_CACHE;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final IdMapper<BlockState> BLOCK_STATE_REGISTRY = new IdMapper<>();

    @Target({ElementType.TYPE_USE})
    @Retention(RetentionPolicy.CLASS)
    /* loaded from: client (1).jar:net/minecraft/world/level/block/Block$UpdateFlags.class */
    public @interface UpdateFlags {
    }

    static {
        IdMapper<BlockState> idMapper = BLOCK_STATE_REGISTRY;
        Objects.requireNonNull(idMapper);
        IntFunction intFunction = this::byIdOrThrow;
        IdMapper<BlockState> idMapper2 = BLOCK_STATE_REGISTRY;
        Objects.requireNonNull(idMapper2);
        BLOCK_STATE_REGISTRY_STREAM_CODEC = ByteBufCodecs.idMapper(intFunction, (v1) -> {
            return r1.getIdOrThrow(v1);
        }).cast();
        SHAPE_FULL_BLOCK_CACHE = CacheBuilder.newBuilder().maximumSize(512L).weakKeys().build(new CacheLoader<VoxelShape, Boolean>() { // from class: net.minecraft.world.level.block.Block.1
            public Boolean load(final VoxelShape shape) {
                return Boolean.valueOf(!Shapes.joinIsNotEmpty(Shapes.block(), shape, BooleanOp.NOT_SAME));
            }
        });
        OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
            Object2ByteLinkedOpenHashMap<ShapePairKey> map = new Object2ByteLinkedOpenHashMap<ShapePairKey>(256, 0.25f) { // from class: net.minecraft.world.level.block.Block.2
                protected void rehash(final int newN) {
                }
            };
            map.defaultReturnValue(Byte.MAX_VALUE);
            return map;
        });
    }

    public static int getId(final BlockState blockState) {
        int id;
        if (blockState == null || (id = BLOCK_STATE_REGISTRY.getId(blockState)) == -1) {
            return 0;
        }
        return id;
    }

    public static BlockState stateById(final int idWithData) {
        BlockState state = BLOCK_STATE_REGISTRY.byId(idWithData);
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    public static Block byItem(final Item item) {
        if (item instanceof BlockItem) {
            BlockItem blockItem = (BlockItem) item;
            return blockItem.getBlock();
        }
        return Blocks.AIR;
    }

    public static BlockState pushEntitiesUp(final BlockState state, final BlockState newState, final LevelAccessor level, final BlockPos pos) {
        VoxelShape offsetShape = Shapes.joinUnoptimized(state.getCollisionShape(level, pos), newState.getCollisionShape(level, pos), BooleanOp.ONLY_SECOND).move(pos);
        if (offsetShape.isEmpty()) {
            return newState;
        }
        List<Entity> collidingEntities = level.getEntities(null, offsetShape.bounds());
        for (Entity collidingEntity : collidingEntities) {
            double offset = Shapes.collide(Direction.Axis.Y, collidingEntity.getBoundingBox().move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), List.of(offsetShape), -1.0d);
            collidingEntity.teleportRelative(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d + offset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        return newState;
    }

    public static VoxelShape box(final double minX, final double minY, final double minZ, final double maxX, final double maxY, final double maxZ) {
        return Shapes.box(minX / 16.0d, minY / 16.0d, minZ / 16.0d, maxX / 16.0d, maxY / 16.0d, maxZ / 16.0d);
    }

    public static VoxelShape[] boxes(final int endInclusive, final IntFunction<VoxelShape> voxelShapeFactory) {
        return (VoxelShape[]) IntStream.rangeClosed(0, endInclusive).mapToObj(voxelShapeFactory).toArray(x$0 -> {
            return new VoxelShape[x$0];
        });
    }

    public static VoxelShape cube(final double size) {
        return cube(size, size, size);
    }

    public static VoxelShape cube(final double sizeX, final double sizeY, final double sizeZ) {
        double halfY = sizeY / 2.0d;
        return column(sizeX, sizeZ, 8.0d - halfY, 8.0d + halfY);
    }

    public static VoxelShape column(final double sizeXZ, final double minY, final double maxY) {
        return column(sizeXZ, sizeXZ, minY, maxY);
    }

    public static VoxelShape column(final double sizeX, final double sizeZ, final double minY, final double maxY) {
        double halfX = sizeX / 2.0d;
        double halfZ = sizeZ / 2.0d;
        return box(8.0d - halfX, minY, 8.0d - halfZ, 8.0d + halfX, maxY, 8.0d + halfZ);
    }

    public static VoxelShape boxZ(final double sizeXY, final double minZ, final double maxZ) {
        return boxZ(sizeXY, sizeXY, minZ, maxZ);
    }

    public static VoxelShape boxZ(final double sizeX, final double sizeY, final double minZ, final double maxZ) {
        double halfY = sizeY / 2.0d;
        return boxZ(sizeX, 8.0d - halfY, 8.0d + halfY, minZ, maxZ);
    }

    public static VoxelShape boxZ(final double sizeX, final double minY, final double maxY, final double minZ, final double maxZ) {
        double halfX = sizeX / 2.0d;
        return box(8.0d - halfX, minY, minZ, 8.0d + halfX, maxY, maxZ);
    }

    public static BlockState updateFromNeighbourShapes(final BlockState state, final LevelAccessor level, final BlockPos pos) {
        Direction[] directionArr;
        BlockState newState = state;
        BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
        for (Direction direction : UPDATE_SHAPE_ORDER) {
            neighbourPos.setWithOffset(pos, direction);
            newState = newState.updateShape(level, level, pos, direction, neighbourPos, level.getBlockState(neighbourPos), level.getRandom());
        }
        return newState;
    }

    public static void updateOrDestroy(final BlockState blockState, final BlockState newState, final LevelAccessor level, final BlockPos blockPos, final int updateFlags) {
        updateOrDestroy(blockState, newState, level, blockPos, updateFlags, 512);
    }

    public static void updateOrDestroy(final BlockState blockState, final BlockState newState, final LevelAccessor level, final BlockPos blockPos, final int updateFlags, final int updateLimit) {
        if (newState != blockState) {
            if (newState.isAir()) {
                if (!level.isClientSide()) {
                    level.destroyBlock(blockPos, (updateFlags & 32) == 0, null, updateLimit);
                    return;
                }
                return;
            }
            level.setBlock(blockPos, newState, updateFlags & (-33), updateLimit);
        }
    }

    public Block(final BlockBehaviour.Properties properties) {
        super(properties);
        this.builtInRegistryHolder = BuiltInRegistries.BLOCK.createIntrusiveHolder(this);
        StateDefinition.Builder<Block, BlockState> builder = new StateDefinition.Builder<>(this);
        createBlockStateDefinition(builder);
        this.stateDefinition = builder.create((v0) -> {
            return v0.defaultBlockState();
        }, BlockState::new);
        registerDefaultState(this.stateDefinition.any());
        if (DevUtil.IS_RUNNING_IN_IDE) {
            String className = getClass().getSimpleName();
            if (!className.endsWith("Block")) {
                LOGGER.error("Block classes should end with Block and {} doesn't.", className);
            }
        }
    }

    public static boolean isExceptionForConnection(final BlockState state) {
        return (state.getBlock() instanceof LeavesBlock) || state.is((BlockState) Blocks.BARRIER) || state.is((BlockState) Blocks.CARVED_PUMPKIN) || state.is((BlockState) Blocks.JACK_O_LANTERN) || state.is((BlockState) Blocks.MELON) || state.is((BlockState) Blocks.PUMPKIN) || state.is((TagKey) BlockTags.SHULKER_BOXES);
    }

    public static boolean dropFromBlockInteractLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final BlockPos interactedBlockPos, final BlockState interactedBlockState, final BlockEntity interactedBlockEntity, final ItemInstance tool, final Entity interactingEntity, final BiConsumer<ServerLevel, ItemStack> consumer) {
        return dropFromLootTable(level, key, params -> {
            return params.withParameter(LootContextParams.BLOCK_STATE, interactedBlockState).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(interactedBlockPos)).withOptionalParameter(LootContextParams.BLOCK_ENTITY, interactedBlockEntity).withOptionalParameter(LootContextParams.INTERACTING_ENTITY, interactingEntity).withOptionalParameter(LootContextParams.TOOL, tool).create(LootContextParamSets.BLOCK_INTERACT);
        }, consumer);
    }

    protected static boolean dropFromLootTable(final ServerLevel level, final ResourceKey<LootTable> key, final Function<LootParams.Builder, LootParams> paramsBuilder, final BiConsumer<ServerLevel, ItemStack> consumer) {
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = paramsBuilder.apply(new LootParams.Builder(level));
        ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(params);
        if (!randomItems.isEmpty()) {
            randomItems.forEach(stack -> {
                consumer.accept(level, stack);
            });
            return true;
        }
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/Block$ShapePairKey.class */
    private static final class ShapePairKey extends Record {
        private final VoxelShape first;
        private final VoxelShape second;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.block.Block.ShapePairKey.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.Block.ShapePairKey.toString():java.lang.String");
        }

        private ShapePairKey(VoxelShape first, VoxelShape second) {
            this.first = first;
            this.second = second;
        }

        public VoxelShape first() {
            return this.first;
        }

        public VoxelShape second() {
            return this.second;
        }

        public boolean equals(final Object o) {
            if (o instanceof ShapePairKey) {
                ShapePairKey that = (ShapePairKey) o;
                if (this.first == that.first && this.second == that.second) {
                    return true;
                }
            }
            return false;
        }

        public int hashCode() {
            return (System.identityHashCode(this.first) * 31) + System.identityHashCode(this.second);
        }
    }

    public static boolean shouldRenderFace(final BlockState state, final BlockState neighborState, final Direction direction) {
        VoxelShape shape;
        VoxelShape occluder = neighborState.getFaceOcclusionShape(direction.getOpposite());
        if (occluder == Shapes.block() || state.skipRendering(neighborState, direction)) {
            return false;
        }
        if (occluder == Shapes.empty() || (shape = state.getFaceOcclusionShape(direction)) == Shapes.empty()) {
            return true;
        }
        ShapePairKey key = new ShapePairKey(shape, occluder);
        Object2ByteLinkedOpenHashMap<ShapePairKey> cache = OCCLUSION_CACHE.get();
        byte cached = cache.getAndMoveToFirst(key);
        if (cached != Byte.MAX_VALUE) {
            return cached != 0;
        }
        boolean result = Shapes.joinIsNotEmpty(shape, occluder, BooleanOp.ONLY_FIRST);
        if (cache.size() == 256) {
            cache.removeLastByte();
        }
        cache.putAndMoveToFirst(key, (byte) (result ? 1 : 0));
        return result;
    }

    public static boolean canSupportRigidBlock(final BlockGetter level, final BlockPos below) {
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP, SupportType.RIGID);
    }

    public static boolean canSupportCenter(final LevelReader level, final BlockPos belowPos, final Direction direction) {
        BlockState state = level.getBlockState(belowPos);
        if (direction == Direction.DOWN && state.is((TagKey) BlockTags.UNSTABLE_BOTTOM_CENTER)) {
            return false;
        }
        return state.isFaceSturdy(level, belowPos, direction, SupportType.CENTER);
    }

    public static boolean isFaceFull(final VoxelShape shape, final Direction direction) {
        VoxelShape faceShape = shape.getFaceShape(direction);
        return isShapeFullBlock(faceShape);
    }

    public static boolean isShapeFullBlock(final VoxelShape shape) {
        return ((Boolean) SHAPE_FULL_BLOCK_CACHE.getUnchecked(shape)).booleanValue();
    }

    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
    }

    public void destroy(final LevelAccessor level, final BlockPos pos, final BlockState state) {
    }

    public static List<ItemStack> getDrops(final BlockState state, final ServerLevel level, final BlockPos pos, final BlockEntity blockEntity, final Entity breaker, final ItemInstance tool) {
        LootParams.Builder params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.THIS_ENTITY, breaker).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
        return state.getDrops(params);
    }

    public static void dropResources(final BlockState state, final Level level, final BlockPos pos) {
        dropResources(state, level, pos, null, null, ItemStack.EMPTY);
    }

    public static void dropResources(final BlockState state, final LevelAccessor level, final BlockPos pos, final BlockEntity blockEntity) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            dropResources(state, serverLevel, pos, blockEntity, null, ItemStack.EMPTY);
        }
    }

    public static void dropResources(final BlockState state, final Level level, final BlockPos pos, final BlockEntity blockEntity, final Entity breaker, final ItemStack tool) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            getDrops(state, serverLevel, pos, blockEntity, breaker, tool).forEach(stack -> {
                popResource(level, pos, stack);
            });
            state.spawnAfterBreak(serverLevel, pos, tool, true, breaker);
        }
    }

    public static void popResource(final Level level, final BlockPos pos, final ItemStack itemStack) {
        double halfHeight = EntityTypes.ITEM.getHeight() / 2.0d;
        RandomSource random = level.getRandom();
        double x = pos.getX() + 0.5d + Mth.nextDouble(random, -0.25d, 0.25d);
        double y = ((pos.getY() + 0.5d) + Mth.nextDouble(random, -0.25d, 0.25d)) - halfHeight;
        double z = pos.getZ() + 0.5d + Mth.nextDouble(random, -0.25d, 0.25d);
        popResource(level, () -> {
            return new ItemEntity(level, x, y, z, itemStack);
        }, itemStack);
    }

    public static void popResourceFromFace(final Level level, final BlockPos pos, final Direction face, final ItemStack itemStack) {
        int stepX = face.getStepX();
        int stepY = face.getStepY();
        int stepZ = face.getStepZ();
        double halfWidth = EntityTypes.ITEM.getWidth() / 2.0d;
        double halfHeight = EntityTypes.ITEM.getHeight() / 2.0d;
        RandomSource random = level.getRandom();
        double x = pos.getX() + 0.5d + (stepX == 0 ? Mth.nextDouble(random, -0.25d, 0.25d) : stepX * (0.5d + halfWidth));
        double y = ((pos.getY() + 0.5d) + (stepY == 0 ? Mth.nextDouble(random, -0.25d, 0.25d) : stepY * (0.5d + halfHeight))) - halfHeight;
        double z = pos.getZ() + 0.5d + (stepZ == 0 ? Mth.nextDouble(random, -0.25d, 0.25d) : stepZ * (0.5d + halfWidth));
        double deltaX = stepX == 0 ? Mth.nextDouble(random, -0.1d, 0.1d) : stepX * 0.1d;
        double deltaY = stepY == 0 ? Mth.nextDouble(random, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d) : (stepY * 0.1d) + 0.1d;
        double deltaZ = stepZ == 0 ? Mth.nextDouble(random, -0.1d, 0.1d) : stepZ * 0.1d;
        popResource(level, () -> {
            return new ItemEntity(level, x, y, z, itemStack, deltaX, deltaY, deltaZ);
        }, itemStack);
    }

    private static void popResource(final Level level, final Supplier<ItemEntity> entityFactory, final ItemStack itemStack) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (itemStack.isEmpty() || !((Boolean) serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue()) {
                return;
            }
            ItemEntity entity = entityFactory.get();
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void popExperience(final ServerLevel level, final BlockPos pos, final int amount) {
        if (((Boolean) level.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue()) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), amount);
        }
    }

    public float getExplosionResistance() {
        return this.explosionResistance;
    }

    public void wasExploded(final ServerLevel level, final BlockPos pos, final Explosion explosion) {
    }

    public void stepOn(final Level level, final BlockPos pos, final BlockState onState, final Entity entity) {
    }

    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState();
    }

    public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack destroyedWith) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005f);
        dropResources(state, level, pos, blockEntity, player, destroyedWith);
    }

    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
    }

    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return (state.isSolid() || state.liquid()) ? false : true;
    }

    public MutableComponent getName() {
        return Component.translatable(getDescriptionId());
    }

    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        double reducedFallDistance = fallDistance * (1.0f - getFallDistanceReduction());
        entity.causeFallDamage(reducedFallDistance, 1.0f, entity.damageSources().fall());
    }

    public void bounceOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
    }

    public float getBounceRestitution() {
        return this.bounceRestitution;
    }

    public float getFallDistanceReduction() {
        return this.fallDistanceReduction;
    }

    public float getFriction() {
        return this.friction;
    }

    public float getSpeedFactor() {
        return this.speedFactor;
    }

    public float getJumpFactor() {
        return this.jumpFactor;
    }

    public void spawnDestroyByEntityParticles(final Level level, final Entity entity, final BlockPos pos, final BlockState state) {
        level.levelEvent(entity, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, pos, getId(state));
    }

    public void spawnDestroyParticles(final Level level, final BlockPos pos, final BlockState state) {
        spawnDestroyByEntityParticles(level, null, pos, state);
    }

    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        spawnDestroyByEntityParticles(level, player, pos, state);
        if (state.is((TagKey) BlockTags.GUARDED_BY_PIGLINS) && (level instanceof ServerLevel)) {
            ServerLevel serverLevel = (ServerLevel) level;
            PiglinAi.angerNearbyPiglins(serverLevel, player, false);
        }
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        return state;
    }

    public void handlePrecipitation(final BlockState state, final Level level, final BlockPos pos, final Biome.Precipitation precipitation) {
    }

    public boolean dropFromExplosion(final Explosion explosion) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
    }

    public StateDefinition<Block, BlockState> getStateDefinition() {
        return this.stateDefinition;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void registerDefaultState(final BlockState state) {
        this.defaultBlockState = state;
    }

    public final BlockState defaultBlockState() {
        return this.defaultBlockState;
    }

    public final BlockState withPropertiesOf(final BlockState source) {
        BlockState result = defaultBlockState();
        for (Property<?> property : source.getBlock().getStateDefinition().getProperties()) {
            result = BlockBehaviour.BlockStateBase.copyProperty(source, result, property);
        }
        return result;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour, net.minecraft.world.level.ItemLike
    public Item asItem() {
        if (this.item == null) {
            this.item = Item.byBlock(this);
        }
        return this.item;
    }

    public boolean hasDynamicShape() {
        return this.dynamicShape;
    }

    public String toString() {
        return "Block{" + BuiltInRegistries.BLOCK.wrapAsHolder(this).getRegisteredName() + "}";
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected Block asBlock() {
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Function<BlockState, VoxelShape> getShapeForEachState(final Function<BlockState, VoxelShape> shapeCalculator) {
        ImmutableMap immutableMap = (ImmutableMap) this.stateDefinition.getPossibleStates().stream().collect(ImmutableMap.toImmutableMap(Function.identity(), shapeCalculator));
        Objects.requireNonNull(immutableMap);
        return (v1) -> {
            return r0.get(v1);
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Function<BlockState, VoxelShape> getShapeForEachState(final Function<BlockState, VoxelShape> shapeCalculator, final Property<?>... ignoredProperties) {
        Map<? extends Property<?>, Object> defaults = (Map) Arrays.stream(ignoredProperties).collect(Collectors.toMap(k -> {
            return k;
        }, k2 -> {
            return k2.getPossibleValues().getFirst();
        }));
        ImmutableMap<BlockState, VoxelShape> map = (ImmutableMap) this.stateDefinition.getPossibleStates().stream().filter(state -> {
            return defaults.entrySet().stream().allMatch(entry -> {
                return state.getValue((Property) entry.getKey()) == entry.getValue();
            });
        }).collect(ImmutableMap.toImmutableMap(Function.identity(), shapeCalculator));
        return blockState -> {
            for (Map.Entry<? extends Property<?>, Object> entry : defaults.entrySet()) {
                blockState = (BlockState) setValueHelper(blockState, (Property) entry.getKey(), entry.getValue());
            }
            return (VoxelShape) map.get(blockState);
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(final S state, final Property<T> property, final Object value) {
        return (S) state.setValue(property, (Comparable) value);
    }

    @Deprecated
    public Holder.Reference<Block> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void tryDropExperience(final ServerLevel level, final BlockPos pos, final ItemStack tool, final IntProvider xpRange) {
        int experience = EnchantmentHelper.processBlockExperience(level, tool, xpRange.sample(level.getRandom()));
        if (experience > 0) {
            popExperience(level, pos, experience);
        }
    }
}
