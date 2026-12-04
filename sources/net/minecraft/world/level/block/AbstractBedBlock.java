package net.minecraft.world.level.block;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/world/level/block/AbstractBedBlock.class */
public abstract class AbstractBedBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;

    protected abstract EnvironmentAttribute<BedRule> getBedEnvironmentAttribute();

    protected abstract InteractionResult destroyOnUse(final BlockState state, final Level level, BlockPos pos, final Player player);

    protected abstract void destroyOnLeave(final Level level, BlockPos pos);

    public AbstractBedBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false));
    }

    public static Direction getBedOrientation(final BlockGetter level, final BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.getBlock() instanceof AbstractBedBlock) {
            return (Direction) blockState.getValue(FACING);
        }
        return null;
    }

    public BedRule getBedRule(final Level level, final BlockPos pos) {
        return (BedRule) level.environmentAttributes().getValue(getBedEnvironmentAttribute(), pos);
    }

    public Identifier getSleptInBedStatType() {
        return Stats.SLEEP_IN_BED;
    }

    public OptionalDouble getSleepHeight(final BlockState state, final Level level, final BlockPos pos) {
        if (!state.is((BlockState) this)) {
            return OptionalDouble.empty();
        }
        VoxelShape shape = state.getShape(level, pos);
        return shape.isEmpty() ? OptionalDouble.empty() : OptionalDouble.of(shape.max(Direction.Axis.Y));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(BlockState state, final Level level, BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }
        BedPart part = (BedPart) state.getValue(PART);
        BlockState otherState = level.getBlockState(pos.relative(getNeighbourDirection(part, (Direction) state.getValue(FACING))));
        if (!otherState.is((BlockState) this) || otherState.getValue(PART) == part) {
            return InteractionResult.CONSUME;
        }
        if (part != BedPart.HEAD) {
            pos = pos.relative((Direction) state.getValue(FACING));
            state = level.getBlockState(pos);
        }
        BedRule bedRule = getBedRule(level, pos);
        if (bedRule.destroyOnUse()) {
            Optional<Component> errorMessage = bedRule.errorMessage();
            Objects.requireNonNull(player);
            errorMessage.ifPresent(this::sendOverlayMessage);
            return destroyOnUse(state, level, pos, player);
        } else if (((Boolean) state.getValue(OCCUPIED)).booleanValue()) {
            if (!kickVillagerOutOfBed(level, pos)) {
                player.sendOverlayMessage(Component.translatable("block.minecraft.bed.occupied"));
            }
            return InteractionResult.SUCCESS_SERVER;
        } else {
            player.startSleepInBed(this, state, bedRule, pos).ifLeft(problem -> {
                if (problem.message() != null) {
                    player.sendOverlayMessage(problem.message());
                }
            });
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    public void onStopSleeping(final Level level, final BlockPos pos) {
        BedRule bedRule = getBedRule(level, pos);
        if (bedRule.destroyOnLeave()) {
            destroyOnLeave(level, pos);
        }
    }

    private boolean kickVillagerOutOfBed(final Level level, final BlockPos pos) {
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class, new AABB(pos), (v0) -> {
            return v0.isSleeping();
        });
        if (villagers.isEmpty()) {
            return false;
        }
        villagers.get(0).stopSleeping();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == getNeighbourDirection((BedPart) state.getValue(PART), (Direction) state.getValue(FACING))) {
            if (neighbourState.is((BlockState) this) && neighbourState.getValue(PART) != state.getValue(PART)) {
                return state.setValue(OCCUPIED, (Boolean) neighbourState.getValue(OCCUPIED));
            }
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    private static Direction getNeighbourDirection(final BedPart part, final Direction facing) {
        return part == BedPart.FOOT ? facing : facing.getOpposite();
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        BedPart part;
        if (!level.isClientSide() && player.preventsBlockDrops() && (part = (BedPart) state.getValue(PART)) == BedPart.FOOT) {
            BlockPos headPos = pos.relative(getNeighbourDirection(part, (Direction) state.getValue(FACING)));
            BlockState headState = level.getBlockState(headPos);
            if (headState.is((BlockState) this) && headState.getValue(PART) == BedPart.HEAD) {
                level.setBlock(headPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, headPos, Block.getId(headState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos pos = context.getClickedPos();
        BlockPos relative = pos.relative(facing);
        Level level = context.getLevel();
        if (level.getBlockState(relative).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(relative)) {
            return defaultBlockState().setValue(FACING, facing);
        }
        return null;
    }

    public static Direction getConnectedDirection(final BlockState state) {
        Direction facing = (Direction) state.getValue(FACING);
        return state.getValue(PART) == BedPart.HEAD ? facing.getOpposite() : facing;
    }

    public static DoubleBlockCombiner.BlockType getBlockType(final BlockState state) {
        BedPart part = (BedPart) state.getValue(PART);
        if (part == BedPart.HEAD) {
            return DoubleBlockCombiner.BlockType.FIRST;
        }
        return DoubleBlockCombiner.BlockType.SECOND;
    }

    private static boolean isBunkBed(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof AbstractBedBlock;
    }

    public static Optional<Vec3> findStandUpPosition(final EntityType<?> type, final CollisionGetter level, final BlockPos pos, final Direction forward, final float yaw) {
        Direction right = forward.getClockWise();
        Direction side = right.isFacingAngle(yaw) ? right.getOpposite() : right;
        if (isBunkBed(level, pos)) {
            return findBunkBedStandUpPosition(type, level, pos, forward, side);
        }
        int[][] offsets = bedStandUpOffsets(forward, side);
        Optional<Vec3> safePosition = findStandUpPositionAtOffset(type, level, pos, offsets, true);
        if (safePosition.isPresent()) {
            return safePosition;
        }
        return findStandUpPositionAtOffset(type, level, pos, offsets, false);
    }

    private static Optional<Vec3> findBunkBedStandUpPosition(final EntityType<?> type, final CollisionGetter level, final BlockPos pos, final Direction forward, final Direction side) {
        int[][] offsets = bedSurroundStandUpOffsets(forward, side);
        Optional<Vec3> safePosition = findStandUpPositionAtOffset(type, level, pos, offsets, true);
        if (safePosition.isPresent()) {
            return safePosition;
        }
        BlockPos below = pos.below();
        Optional<Vec3> belowSafePosition = findStandUpPositionAtOffset(type, level, below, offsets, true);
        if (belowSafePosition.isPresent()) {
            return belowSafePosition;
        }
        int[][] aboveOffsets = bedAboveStandUpOffsets(forward);
        Optional<Vec3> aboveSafePosition = findStandUpPositionAtOffset(type, level, pos, aboveOffsets, true);
        if (aboveSafePosition.isPresent()) {
            return aboveSafePosition;
        }
        Optional<Vec3> unsafePosition = findStandUpPositionAtOffset(type, level, pos, offsets, false);
        if (unsafePosition.isPresent()) {
            return unsafePosition;
        }
        Optional<Vec3> belowUnsafePosition = findStandUpPositionAtOffset(type, level, below, offsets, false);
        if (belowUnsafePosition.isPresent()) {
            return belowUnsafePosition;
        }
        return findStandUpPositionAtOffset(type, level, pos, aboveOffsets, false);
    }

    private static Optional<Vec3> findStandUpPositionAtOffset(final EntityType<?> type, final CollisionGetter level, final BlockPos pos, final int[][] offsets, final boolean checkDangerous) {
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        for (int[] offset : offsets) {
            blockPos.set(pos.getX() + offset[0], pos.getY(), pos.getZ() + offset[1]);
            Vec3 position = DismountHelper.findSafeDismountLocation(type, level, blockPos, checkDangerous);
            if (position != null) {
                return Optional.of(position);
            }
        }
        return Optional.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED);
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        super.setPlacedBy(level, pos, state, by, itemStack);
        BlockPos otherPos = pos.relative((Direction) state.getValue(FACING));
        level.setBlockAndUpdate(otherPos, state.setValue(PART, BedPart.HEAD));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected long getSeed(final BlockState state, final BlockPos pos) {
        BlockPos sourcePos = pos.relative((Direction) state.getValue(FACING), state.getValue(PART) == BedPart.HEAD ? 0 : 1);
        return Mth.getSeed(sourcePos.getX(), pos.getY(), sourcePos.getZ());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    private static int[][] bedStandUpOffsets(final Direction forward, final Direction side) {
        return (int[][]) ArrayUtils.addAll(bedSurroundStandUpOffsets(forward, side), bedAboveStandUpOffsets(forward));
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [int[], int[][]] */
    private static int[][] bedSurroundStandUpOffsets(final Direction forward, final Direction side) {
        return new int[]{new int[]{side.getStepX(), side.getStepZ()}, new int[]{side.getStepX() - forward.getStepX(), side.getStepZ() - forward.getStepZ()}, new int[]{side.getStepX() - (forward.getStepX() * 2), side.getStepZ() - (forward.getStepZ() * 2)}, new int[]{(-forward.getStepX()) * 2, (-forward.getStepZ()) * 2}, new int[]{(-side.getStepX()) - (forward.getStepX() * 2), (-side.getStepZ()) - (forward.getStepZ() * 2)}, new int[]{(-side.getStepX()) - forward.getStepX(), (-side.getStepZ()) - forward.getStepZ()}, new int[]{-side.getStepX(), -side.getStepZ()}, new int[]{(-side.getStepX()) + forward.getStepX(), (-side.getStepZ()) + forward.getStepZ()}, new int[]{forward.getStepX(), forward.getStepZ()}, new int[]{side.getStepX() + forward.getStepX(), side.getStepZ() + forward.getStepZ()}};
    }

    /* JADX WARN: Type inference failed for: r0v1, types: [int[], int[][]] */
    private static int[][] bedAboveStandUpOffsets(final Direction forward) {
        return new int[]{new int[]{0, 0}, new int[]{-forward.getStepX(), -forward.getStepZ()}};
    }
}
