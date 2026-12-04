package net.minecraft.world.level.block.piston;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/piston/PistonMovingBlockEntity.class */
public class PistonMovingBlockEntity extends BlockEntity {
    private static final int TICKS_TO_EXTEND = 2;
    private static final double PUSH_OFFSET = 0.01d;
    public static final double TICK_MOVEMENT = 0.51d;
    private static final float DEFAULT_PROGRESS = 0.0f;
    private static final boolean DEFAULT_EXTENDING = false;
    private static final boolean DEFAULT_SOURCE = false;
    private BlockState movedState;
    private Direction direction;
    private boolean extending;
    private boolean isSourcePiston;
    private float progress;
    private float progressO;
    private long lastTicked;
    private int deathTicks;
    private static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
    private static final ThreadLocal<Direction> NOCLIP = ThreadLocal.withInitial(() -> {
        return null;
    });

    public PistonMovingBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.PISTON, worldPosition, blockState);
        this.movedState = DEFAULT_BLOCK_STATE;
        this.extending = false;
        this.isSourcePiston = false;
        this.progress = 0.0f;
        this.progressO = 0.0f;
    }

    public PistonMovingBlockEntity(final BlockPos worldPosition, final BlockState blockState, final BlockState movedState, final Direction direction, final boolean extending, final boolean isSourcePiston) {
        this(worldPosition, blockState);
        this.movedState = movedState;
        this.direction = direction;
        this.extending = extending;
        this.isSourcePiston = isSourcePiston;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    public boolean isExtending() {
        return this.extending;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public boolean isSourcePiston() {
        return this.isSourcePiston;
    }

    public float getProgress(float a) {
        if (a > 1.0f) {
            a = 1.0f;
        }
        return Mth.lerp(a, this.progressO, this.progress);
    }

    public float getXOff(final float a) {
        return this.direction.getStepX() * getExtendedProgress(getProgress(a));
    }

    public float getYOff(final float a) {
        return this.direction.getStepY() * getExtendedProgress(getProgress(a));
    }

    public float getZOff(final float a) {
        return this.direction.getStepZ() * getExtendedProgress(getProgress(a));
    }

    private float getExtendedProgress(final float progress) {
        return this.extending ? progress - 1.0f : 1.0f - progress;
    }

    private BlockState getCollisionRelatedBlockState() {
        if (!isExtending() && isSourcePiston() && (this.movedState.getBlock() instanceof PistonBaseBlock)) {
            return Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.SHORT, Boolean.valueOf(this.progress > 0.25f)).setValue(PistonHeadBlock.TYPE, this.movedState.is((BlockState) Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT).setValue(PistonHeadBlock.FACING, (Direction) this.movedState.getValue(PistonBaseBlock.FACING));
        }
        return this.movedState;
    }

    /* JADX WARN: Removed duplicated region for block: B:46:0x0177 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:51:0x006b A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static void moveCollidedEntities(final net.minecraft.world.level.Level r8, final net.minecraft.core.BlockPos r9, final float r10, final net.minecraft.world.level.block.piston.PistonMovingBlockEntity r11) {
        /*
            Method dump skipped, instructions count: 427
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.block.piston.PistonMovingBlockEntity.moveCollidedEntities(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, float, net.minecraft.world.level.block.piston.PistonMovingBlockEntity):void");
    }

    private static void moveEntityByPiston(final Direction pistonDirection, final Entity entity, final double delta, final Direction movement) {
        NOCLIP.set(pistonDirection);
        Vec3 previousPos = entity.position();
        entity.move(MoverType.PISTON, new Vec3(delta * movement.getStepX(), delta * movement.getStepY(), delta * movement.getStepZ()));
        entity.applyEffectsFromBlocks(previousPos, entity.position());
        entity.removeLatestMovementRecording();
        NOCLIP.set(null);
    }

    private static void moveStuckEntities(final Level level, final BlockPos pos, final float newProgress, final PistonMovingBlockEntity self) {
        if (!self.isStickyForEntities()) {
            return;
        }
        Direction movement = self.getMovementDirection();
        if (!movement.getAxis().isHorizontal()) {
            return;
        }
        double stickyTop = self.movedState.getCollisionShape(level, pos).max(Direction.Axis.Y);
        AABB aabb = moveByPositionAndProgress(pos, new AABB(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, stickyTop, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, 1.5000010000000001d, 1.0d), self);
        double deltaProgress = newProgress - self.progress;
        List<Entity> entities = level.getEntities((Entity) null, aabb, entity -> {
            return matchesStickyCritera(aabb, entity, pos);
        });
        for (Entity entity2 : entities) {
            moveEntityByPiston(movement, entity2, deltaProgress, movement);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean matchesStickyCritera(final AABB aabb, final Entity entity, final BlockPos pos) {
        return entity.getPistonPushReaction() == PushReaction.PUSH_PULL && entity.onGround() && (entity.isSupportedBy(pos) || (entity.getX() >= aabb.minX && entity.getX() <= aabb.maxX && entity.getZ() >= aabb.minZ && entity.getZ() <= aabb.maxZ));
    }

    private boolean isStickyForEntities() {
        return this.movedState.is((BlockState) Blocks.HONEY_BLOCK);
    }

    public Direction getMovementDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }

    private static double getMovement(final AABB aabbToBeOutsideOf, final Direction movement, final AABB aabb) {
        switch (movement) {
            case EAST:
                return aabbToBeOutsideOf.maxX - aabb.minX;
            case WEST:
                return aabb.maxX - aabbToBeOutsideOf.minX;
            case UP:
            default:
                return aabbToBeOutsideOf.maxY - aabb.minY;
            case DOWN:
                return aabb.maxY - aabbToBeOutsideOf.minY;
            case SOUTH:
                return aabbToBeOutsideOf.maxZ - aabb.minZ;
            case NORTH:
                return aabb.maxZ - aabbToBeOutsideOf.minZ;
        }
    }

    private static AABB moveByPositionAndProgress(final BlockPos pos, final AABB aabb, final PistonMovingBlockEntity entity) {
        double currentPosition = entity.getExtendedProgress(entity.progress);
        return aabb.move(pos.getX() + (currentPosition * entity.direction.getStepX()), pos.getY() + (currentPosition * entity.direction.getStepY()), pos.getZ() + (currentPosition * entity.direction.getStepZ()));
    }

    private static void fixEntityWithinPistonBase(final BlockPos pos, final Entity entity, final Direction direction, final double deltaProgress) {
        AABB entityAabb = entity.getBoundingBox();
        AABB box = Shapes.block().bounds().move(pos);
        if (entityAabb.intersects(box)) {
            Direction opposite = direction.getOpposite();
            double delta = getMovement(box, opposite, entityAabb) + PUSH_OFFSET;
            double deltaIntersected = getMovement(box, opposite, entityAabb.intersect(box)) + PUSH_OFFSET;
            if (Math.abs(delta - deltaIntersected) < PUSH_OFFSET) {
                moveEntityByPiston(direction, entity, Math.min(delta, deltaProgress) + PUSH_OFFSET, opposite);
            }
        }
    }

    public BlockState getMovedState() {
        return this.movedState;
    }

    public void finalTick() {
        BlockState newState;
        if (this.level != null) {
            if (this.progressO < 1.0f || this.level.isClientSide()) {
                this.progress = 1.0f;
                this.progressO = this.progress;
                this.level.removeBlockEntity(this.worldPosition);
                setRemoved();
                if (this.level.getBlockState(this.worldPosition).is((BlockState) Blocks.MOVING_PISTON)) {
                    if (this.isSourcePiston) {
                        newState = Blocks.AIR.defaultBlockState();
                    } else {
                        newState = Block.updateFromNeighbourShapes(this.movedState, this.level, this.worldPosition);
                    }
                    this.level.setBlockAndUpdate(this.worldPosition, newState);
                    this.level.neighborChanged(this.worldPosition, newState.getBlock(), ExperimentalRedstoneUtils.initialOrientation(this.level, getPushDirection(), null));
                }
            }
        }
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        finalTick();
    }

    public Direction getPushDirection() {
        return this.extending ? this.direction : this.direction.getOpposite();
    }

    public static void tick(final Level level, final BlockPos pos, final BlockState state, final PistonMovingBlockEntity entity) {
        entity.lastTicked = level.getGameTime();
        entity.progressO = entity.progress;
        if (entity.progressO >= 1.0f) {
            if (level.isClientSide() && entity.deathTicks < 5) {
                entity.deathTicks++;
                return;
            }
            level.removeBlockEntity(pos);
            entity.setRemoved();
            if (level.getBlockState(pos).is((BlockState) Blocks.MOVING_PISTON)) {
                BlockState newState = Block.updateFromNeighbourShapes(entity.movedState, level, pos);
                if (newState.isAir()) {
                    level.setBlock(pos, entity.movedState, 340);
                    Block.updateOrDestroy(entity.movedState, newState, level, pos, 3);
                    return;
                }
                if (((Boolean) newState.getValueOrElse(BlockStateProperties.WATERLOGGED, false)).booleanValue()) {
                    newState = newState.setValue(BlockStateProperties.WATERLOGGED, false);
                }
                level.setBlock(pos, newState, 67);
                level.neighborChanged(pos, newState.getBlock(), ExperimentalRedstoneUtils.initialOrientation(level, entity.getPushDirection(), null));
                return;
            }
            return;
        }
        float newProgress = entity.progress + 0.5f;
        moveCollidedEntities(level, pos, newProgress, entity);
        moveStuckEntities(level, pos, newProgress, entity);
        entity.progress = newProgress;
        if (entity.progress >= 1.0f) {
            entity.progress = 1.0f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.movedState = (BlockState) input.read("blockState", BlockState.CODEC).orElse(DEFAULT_BLOCK_STATE);
        this.direction = (Direction) input.read("facing", Direction.LEGACY_ID_CODEC).orElse(Direction.DOWN);
        this.progress = input.getFloatOr("progress", 0.0f);
        this.progressO = this.progress;
        this.extending = input.getBooleanOr("extending", false);
        this.isSourcePiston = input.getBooleanOr("source", false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("blockState", BlockState.CODEC, this.movedState);
        output.store("facing", Direction.LEGACY_ID_CODEC, this.direction);
        output.putFloat("progress", this.progressO);
        output.putBoolean("extending", this.extending);
        output.putBoolean("source", this.isSourcePiston);
    }

    public VoxelShape getCollisionShape(final BlockGetter level, final BlockPos pos) {
        VoxelShape pistonHeadShape;
        BlockState blockState;
        if (!this.extending && this.isSourcePiston && (this.movedState.getBlock() instanceof PistonBaseBlock)) {
            pistonHeadShape = this.movedState.setValue(PistonBaseBlock.EXTENDED, true).getCollisionShape(level, pos);
        } else {
            pistonHeadShape = Shapes.empty();
        }
        Direction noClipDirection = NOCLIP.get();
        if (this.progress < 1.0d && noClipDirection == getMovementDirection()) {
            return pistonHeadShape;
        }
        if (isSourcePiston()) {
            blockState = Blocks.PISTON_HEAD.defaultBlockState().setValue(PistonHeadBlock.FACING, this.direction).setValue(PistonHeadBlock.SHORT, Boolean.valueOf(this.extending != (((1.0f - this.progress) > 0.25f ? 1 : ((1.0f - this.progress) == 0.25f ? 0 : -1)) < 0)));
        } else {
            blockState = this.movedState;
        }
        float extendedProgress = getExtendedProgress(this.progress);
        double dx = this.direction.getStepX() * extendedProgress;
        double dy = this.direction.getStepY() * extendedProgress;
        double dz = this.direction.getStepZ() * extendedProgress;
        return Shapes.or(pistonHeadShape, blockState.getCollisionShape(level, pos).move(dx, dy, dz));
    }

    public long getLastTicked() {
        return this.lastTicked;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void setLevel(final Level level) {
        super.setLevel(level);
        if (level.holderLookup(Registries.BLOCK).get(this.movedState.getBlock().builtInRegistryHolder().key()).isEmpty()) {
            this.movedState = Blocks.AIR.defaultBlockState();
        }
    }
}
