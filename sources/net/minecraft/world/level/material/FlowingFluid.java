package net.minecraft.world.level.material;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/material/FlowingFluid.class */
public abstract class FlowingFluid extends Fluid {
    private static final int CACHE_SIZE = 200;
    private final Map<FluidState, VoxelShape> shapes;
    public static final BooleanProperty SOURCE = BlockStateProperties.SOURCE;
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<BlockStatePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteLinkedOpenHashMap<BlockStatePairKey> map = new Object2ByteLinkedOpenHashMap<BlockStatePairKey>(200) { // from class: net.minecraft.world.level.material.FlowingFluid.1
            protected void rehash(final int newN) {
            }
        };
        map.defaultReturnValue(Byte.MAX_VALUE);
        return map;
    });

    protected abstract boolean canConvertToSource(ServerLevel level);

    protected abstract int getSlopeFindDistance(LevelReader level);

    protected abstract int getDropOff(LevelReader level);

    /* JADX INFO: Access modifiers changed from: protected */
    public FlowingFluid(final Fluid.Properties properties) {
        super(properties);
        this.shapes = new IdentityHashMap();
    }

    @Override // net.minecraft.world.level.material.Fluid
    protected void createFluidStateDefinition(final StateDefinition.Builder<Fluid, FluidState> builder) {
        builder.add(SOURCE);
        builder.add(LEVEL);
    }

    @Override // net.minecraft.world.level.material.Fluid
    protected FluidState makeDefaultState(final FluidState state) {
        return state.setValue(SOURCE, true).setValue(LEVEL, 8);
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x0104  */
    @Override // net.minecraft.world.level.material.Fluid
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public net.minecraft.world.phys.Vec3 getFlow(final net.minecraft.world.level.BlockGetter r10, final net.minecraft.core.BlockPos r11, final net.minecraft.world.level.material.FluidState r12) {
        /*
            Method dump skipped, instructions count: 335
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.material.FlowingFluid.getFlow(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.level.material.FluidState):net.minecraft.world.phys.Vec3");
    }

    private boolean affectsFlow(final FluidState neighbourFluid) {
        return neighbourFluid.isEmpty() || neighbourFluid.is((FluidState) this);
    }

    protected boolean isSolidFace(final BlockGetter level, final BlockPos pos, final Direction direction) {
        BlockState state = level.getBlockState(pos);
        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.is((FluidState) this)) {
            return false;
        }
        if (direction == Direction.UP) {
            return true;
        }
        if (state.getBlock() instanceof IceBlock) {
            return false;
        }
        return state.isFaceSturdy(level, pos, direction);
    }

    protected void spread(final ServerLevel level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (fluidState.isEmpty()) {
            return;
        }
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        FluidState belowFluid = belowState.getFluidState();
        if (canMaybePassThrough(level, pos, state, Direction.DOWN, belowPos, belowState, belowFluid)) {
            FluidState newBelowFluid = getNewLiquid(level, belowPos, belowState);
            if (belowFluid.canBeReplacedWith(level, belowPos, newBelowFluid, Direction.DOWN) && canHoldSpecificFluid(level, belowPos, belowState, newBelowFluid)) {
                spreadTo(level, belowPos, belowState, Direction.DOWN, newBelowFluid);
                if (sourceNeighborCount(level, pos) >= 3) {
                    spreadToSides(level, pos, fluidState, state);
                    return;
                }
                return;
            }
        }
        if (fluidState.isSource() || !isWaterHole(level, pos, state, belowPos, belowState)) {
            spreadToSides(level, pos, fluidState, state);
        }
    }

    private void spreadToSides(final ServerLevel level, final BlockPos pos, final FluidState fluidState, final BlockState state) {
        int neighbor = fluidState.getAmount() - getDropOff(level);
        if (fluidState.isFalling()) {
            neighbor = 7;
        }
        if (neighbor <= 0) {
            return;
        }
        Map<Direction, FluidState> spreads = getSpread(level, pos, state);
        for (Map.Entry<Direction, FluidState> entry : spreads.entrySet()) {
            Direction spread = entry.getKey();
            FluidState newNeighborFluid = entry.getValue();
            BlockPos neighborPos = pos.relative(spread);
            spreadTo(level, neighborPos, level.getBlockState(neighborPos), spread, newNeighborFluid);
        }
    }

    protected FluidState getNewLiquid(final ServerLevel level, final BlockPos pos, final BlockState state) {
        int highestNeighbor = 0;
        int neighbourSources = 0;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos relativePos = mutablePos.setWithOffset(pos, direction);
            BlockState blockState = level.getBlockState(relativePos);
            FluidState fluidState = blockState.getFluidState();
            if (fluidState.is((FluidState) this) && canPassThroughWall(direction, level, pos, state, relativePos, blockState)) {
                if (fluidState.isSource()) {
                    neighbourSources++;
                }
                highestNeighbor = Math.max(highestNeighbor, fluidState.getAmount());
            }
        }
        if (neighbourSources >= 2 && canConvertToSource(level)) {
            BlockState belowState = level.getBlockState(mutablePos.setWithOffset(pos, Direction.DOWN));
            FluidState belowFluid = belowState.getFluidState();
            if (belowState.isSolid() || isSourceBlockOfThisType(belowFluid)) {
                return getSource();
            }
        }
        BlockPos abovePos = mutablePos.setWithOffset(pos, Direction.UP);
        BlockState aboveState = level.getBlockState(abovePos);
        FluidState aboveFluid = aboveState.getFluidState();
        if (!aboveFluid.isEmpty() && aboveFluid.is((FluidState) this) && canPassThroughWall(Direction.UP, level, pos, state, abovePos, aboveState)) {
            return getFlowing(8);
        }
        int amount = highestNeighbor - getDropOff(level);
        if (amount <= 0) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return getFlowing(amount);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/material/FlowingFluid$BlockStatePairKey.class */
    public static final class BlockStatePairKey extends Record {
        private final BlockState first;
        private final BlockState second;
        private final Direction direction;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.material.FlowingFluid.BlockStatePairKey.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.material.FlowingFluid.BlockStatePairKey.toString():java.lang.String");
        }

        private BlockStatePairKey(BlockState first, BlockState second, Direction direction) {
            this.first = first;
            this.second = second;
            this.direction = direction;
        }

        public BlockState first() {
            return this.first;
        }

        public BlockState second() {
            return this.second;
        }

        public Direction direction() {
            return this.direction;
        }

        public boolean equals(final Object o) {
            if (o instanceof BlockStatePairKey) {
                BlockStatePairKey that = (BlockStatePairKey) o;
                if (this.first == that.first && this.second == that.second && this.direction == that.direction) {
                    return true;
                }
            }
            return false;
        }

        public int hashCode() {
            int result = System.identityHashCode(this.first);
            return (31 * ((31 * result) + System.identityHashCode(this.second))) + this.direction.hashCode();
        }
    }

    private static boolean canPassThroughWall(final Direction direction, final BlockGetter level, final BlockPos sourcePos, final BlockState sourceState, final BlockPos targetPos, final BlockState targetState) {
        VoxelShape targetShape;
        VoxelShape sourceShape;
        Object2ByteLinkedOpenHashMap<BlockStatePairKey> cache;
        BlockStatePairKey key;
        if (SharedConstants.DEBUG_DISABLE_LIQUID_SPREADING) {
            return false;
        }
        if ((SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD && targetPos.getZ() < 0) || (targetShape = targetState.getCollisionShape(level, targetPos)) == Shapes.block() || (sourceShape = sourceState.getCollisionShape(level, sourcePos)) == Shapes.block()) {
            return false;
        }
        if (sourceShape == Shapes.empty() && targetShape == Shapes.empty()) {
            return true;
        }
        if (sourceState.getBlock().hasDynamicShape() || targetState.getBlock().hasDynamicShape()) {
            cache = null;
        } else {
            cache = OCCLUSION_CACHE.get();
        }
        if (cache != null) {
            key = new BlockStatePairKey(sourceState, targetState, direction);
            byte cached = cache.getAndMoveToFirst(key);
            if (cached != Byte.MAX_VALUE) {
                return cached != 0;
            }
        } else {
            key = null;
        }
        boolean result = !Shapes.mergedFaceOccludes(sourceShape, targetShape, direction);
        if (cache != null) {
            if (cache.size() == 200) {
                cache.removeLastByte();
            }
            cache.putAndMoveToFirst(key, (byte) (result ? 1 : 0));
        }
        return result;
    }

    public FluidState getFlowing(final int amount) {
        return defaultFluidState().setValue(LEVEL, Integer.valueOf(amount)).setValue(SOURCE, false);
    }

    public FluidState getSource() {
        return defaultFluidState();
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean isSource(final FluidState fluidState) {
        return ((Boolean) fluidState.getValue(SOURCE)).booleanValue();
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean isFalling(final FluidState fluidState) {
        return !((Boolean) fluidState.getValue(SOURCE)).booleanValue() && fluidState.getAmount() == 8;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void spreadTo(final LevelAccessor level, final BlockPos pos, final BlockState state, final Direction direction, final FluidState target) {
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer) {
            LiquidBlockContainer container = (LiquidBlockContainer) block;
            container.placeLiquid(level, pos, state, target);
            return;
        }
        if (!state.isAir()) {
            beforeDestroyingBlock(level, pos, state);
            level.destroyBlock(pos, true);
        }
        level.setBlockAndUpdate(pos, target.createLegacyBlock());
    }

    protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
    }

    protected int getSlopeDistance(final LevelReader level, final BlockPos pos, final int pass, final Direction from, final BlockState state, final SpreadContext context) {
        int v;
        int lowest = 1000;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            if (direction != from) {
                BlockPos testPos = pos.relative(direction);
                BlockState testState = context.getBlockState(testPos);
                FluidState testFluidState = testState.getFluidState();
                if (!canPassThrough(level, pos, state, direction, testPos, testState, testFluidState)) {
                    continue;
                } else if (context.isHole(testPos)) {
                    return pass;
                } else {
                    if (pass < getSlopeFindDistance(level) && (v = getSlopeDistance(level, testPos, pass + 1, direction.getOpposite(), testState, context)) < lowest) {
                        lowest = v;
                    }
                }
            }
        }
        return lowest;
    }

    private boolean isWaterHole(final BlockGetter level, final BlockPos topPos, final BlockState topState, final BlockPos bottomPos, final BlockState bottomState) {
        if (!canPassThroughWall(Direction.DOWN, level, topPos, topState, bottomPos, bottomState)) {
            return false;
        }
        if (bottomState.getFluidState().is((FluidState) this)) {
            return true;
        }
        return canHoldFluid(level, bottomPos, bottomState, getFlowing(8));
    }

    private boolean canPassThrough(final BlockGetter level, final BlockPos sourcePos, final BlockState sourceState, final Direction direction, final BlockPos testPos, final BlockState testState, final FluidState testFluidState) {
        return canMaybePassThrough(level, sourcePos, sourceState, direction, testPos, testState, testFluidState) && canHoldSpecificFluid(level, testPos, testState, getFlowing(8));
    }

    private boolean canMaybePassThrough(final BlockGetter level, final BlockPos sourcePos, final BlockState sourceState, final Direction direction, final BlockPos testPos, final BlockState testState, final FluidState testFluidState) {
        return !isSourceBlockOfThisType(testFluidState) && canHoldAnyFluid(testState) && canPassThroughWall(direction, level, sourcePos, sourceState, testPos, testState);
    }

    private boolean isSourceBlockOfThisType(final FluidState state) {
        return state.is((FluidState) this) && state.isSource();
    }

    private int sourceNeighborCount(final LevelReader level, final BlockPos pos) {
        int count = 0;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos testPos = pos.relative(direction);
            FluidState testFluidState = level.getFluidState(testPos);
            if (isSourceBlockOfThisType(testFluidState)) {
                count++;
            }
        }
        return count;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/material/FlowingFluid$SpreadContext.class */
    public class SpreadContext {
        private final BlockGetter level;
        private final BlockPos origin;
        private final Short2ObjectMap<BlockState> stateCache;
        private final Short2BooleanMap holeCache;
        final /* synthetic */ FlowingFluid this$0;

        private SpreadContext(final FlowingFluid this$0, final BlockGetter level, final BlockPos origin) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.stateCache = new Short2ObjectOpenHashMap();
            this.holeCache = new Short2BooleanOpenHashMap();
            this.level = level;
            this.origin = origin;
        }

        public BlockState getBlockState(final BlockPos pos) {
            return getBlockState(pos, getCacheKey(pos));
        }

        private BlockState getBlockState(final BlockPos pos, final short key) {
            return (BlockState) this.stateCache.computeIfAbsent(key, k -> {
                return this.level.getBlockState(pos);
            });
        }

        public boolean isHole(final BlockPos pos) {
            return this.holeCache.computeIfAbsent(getCacheKey(pos), key -> {
                BlockState state = getBlockState(pos, key);
                BlockPos below = pos.below();
                BlockState belowState = this.level.getBlockState(below);
                return this.this$0.isWaterHole(this.level, pos, state, below, belowState);
            });
        }

        private short getCacheKey(final BlockPos pos) {
            int relativeX = pos.getX() - this.origin.getX();
            int relativeZ = pos.getZ() - this.origin.getZ();
            return (short) ((((relativeX + 128) & 255) << 8) | ((relativeZ + 128) & 255));
        }
    }

    protected Map<Direction, FluidState> getSpread(final ServerLevel level, final BlockPos pos, final BlockState state) {
        int distance;
        int lowest = 1000;
        Map<Direction, FluidState> result = new EnumMap<>(Direction.class);
        SpreadContext context = null;
        Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
        while (it.hasNext()) {
            Direction direction = it.next();
            BlockPos testPos = pos.relative(direction);
            BlockState testState = level.getBlockState(testPos);
            FluidState testFluidState = testState.getFluidState();
            if (canMaybePassThrough(level, pos, state, direction, testPos, testState, testFluidState)) {
                FluidState newFluid = getNewLiquid(level, testPos, testState);
                if (canHoldSpecificFluid(level, testPos, testState, newFluid)) {
                    if (context == null) {
                        context = new SpreadContext(this, level, pos);
                    }
                    if (context.isHole(testPos)) {
                        distance = 0;
                    } else {
                        distance = getSlopeDistance(level, testPos, 1, direction.getOpposite(), testState, context);
                    }
                    if (distance < lowest) {
                        result.clear();
                    }
                    if (distance <= lowest) {
                        if (testFluidState.canBeReplacedWith(level, testPos, newFluid, direction)) {
                            result.put(direction, newFluid);
                        }
                        lowest = distance;
                    }
                }
            }
        }
        return result;
    }

    private static boolean canHoldAnyFluid(final BlockState state) {
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer) {
            return true;
        }
        return state.is((TagKey) BlockTags.WASHED_AWAY_BY_FLUIDS);
    }

    private static boolean canHoldFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState newFluid) {
        return canHoldAnyFluid(state) && canHoldSpecificFluid(level, pos, state, newFluid);
    }

    private static boolean canHoldSpecificFluid(final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState newFluid) {
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer) {
            LiquidBlockContainer container = (LiquidBlockContainer) block;
            return container.canPlaceLiquid(null, level, pos, state, newFluid);
        }
        return true;
    }

    protected int getSpreadDelay(final Level level, final BlockPos pos, final FluidState oldFluidState, final FluidState newFluidState) {
        return getTickDelay(level);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public void tick(final ServerLevel level, final BlockPos pos, BlockState blockState, FluidState fluidState) {
        if (!fluidState.isSource()) {
            FluidState newFluidState = getNewLiquid(level, pos, level.getBlockState(pos));
            int tickDelay = getSpreadDelay(level, pos, fluidState, newFluidState);
            if (newFluidState.isEmpty()) {
                fluidState = newFluidState;
                blockState = Blocks.AIR.defaultBlockState();
                level.setBlockAndUpdate(pos, blockState);
            } else if (newFluidState != fluidState) {
                fluidState = newFluidState;
                blockState = fluidState.createLegacyBlock();
                level.setBlockAndUpdate(pos, blockState);
                level.scheduleTick(pos, fluidState.getType(), tickDelay);
            }
        }
        spread(level, pos, blockState, fluidState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static int getLegacyLevel(final FluidState fluidState) {
        if (fluidState.isSource()) {
            return 0;
        }
        return (8 - Math.min(fluidState.getAmount(), 8)) + (fluidState.isFalling() ? 8 : 0);
    }

    private static boolean hasSameAbove(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
        return fluidState.is((FluidState) level.getFluidState(pos.above()).getType());
    }

    @Override // net.minecraft.world.level.material.Fluid
    public float getHeight(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
        if (hasSameAbove(fluidState, level, pos)) {
            return 1.0f;
        }
        return fluidState.getOwnHeight();
    }

    @Override // net.minecraft.world.level.material.Fluid
    public float getOwnHeight(final FluidState fluidState) {
        return fluidState.getAmount() / 9.0f;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public int getAmount(final FluidState fluidState) {
        return ((Integer) fluidState.getValue(LEVEL)).intValue();
    }

    @Override // net.minecraft.world.level.material.Fluid
    public VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
        if (state.getAmount() == 9 && hasSameAbove(state, level, pos)) {
            return Shapes.block();
        }
        return this.shapes.computeIfAbsent(state, fluidState -> {
            return Shapes.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, fluidState.getHeight(level, pos), 1.0d);
        });
    }
}
