package net.minecraft.world.entity.decoration;

import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/HangingEntity.class */
public abstract class HangingEntity extends BlockAttachedEntity {
    private static final EntityDataAccessor<Direction> DATA_DIRECTION = SynchedEntityData.defineId(HangingEntity.class, EntityDataSerializers.DIRECTION);
    private static final Direction DEFAULT_DIRECTION = Direction.SOUTH;

    protected abstract AABB calculateBoundingBox(BlockPos pos, Direction direction);

    public abstract void playPlacementSound();

    /* JADX INFO: Access modifiers changed from: protected */
    public HangingEntity(final EntityType<? extends HangingEntity> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HangingEntity(final EntityType<? extends HangingEntity> type, final Level level, final BlockPos pos) {
        this(type, level);
        this.pos = pos;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_DIRECTION, DEFAULT_DIRECTION);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor.equals(DATA_DIRECTION)) {
            setDirection(getDirection());
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public Direction getDirection() {
        return (Direction) this.entityData.get(DATA_DIRECTION);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setDirectionRaw(final Direction direction) {
        this.entityData.set(DATA_DIRECTION, direction);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setDirection(final Direction direction) {
        Objects.requireNonNull(direction);
        Validate.isTrue(direction.getAxis().isHorizontal());
        setDirectionRaw(direction);
        setYRot(direction.get2DDataValue() * 90);
        this.yRotO = getYRot();
        recalculateBoundingBox();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public void recalculateBoundingBox() {
        if (getDirection() == null) {
            return;
        }
        AABB aabb = calculateBoundingBox(this.pos, getDirection());
        Vec3 center = aabb.getCenter();
        setPosRaw(center.x, center.y, center.z);
        setBoundingBox(aabb);
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 trackingPosition() {
        return Vec3.atLowerCornerOf(this.pos);
    }

    @Override // net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        return new ClientboundAddEntityPacket(this, getDirection().get3DDataValue(), getPos());
    }

    @Override // net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDirection(Direction.from3DDataValue(packet.getData()));
        setOldPosAndRot();
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public boolean survives() {
        if (collidesWithBlocks(getPopBox())) {
            return false;
        }
        boolean isSupported = level().findBlocksIn(calculateSupportBox()).filterState(HangingEntity::isSupportingBlock).allMatched();
        return isSupported && canCoexist(false);
    }

    private static boolean isSupportingBlock(final BlockState state) {
        return state.isSolid() || DiodeBlock.isDiode(state);
    }

    protected AABB calculateSupportBox() {
        return getBoundingBox().move(getDirection().step().mul(-0.5f)).deflate(1.0E-7d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canCoexist(final boolean allowIntersectingSameType) {
        Predicate<HangingEntity> nonIntersectable = hangingEntity -> {
            boolean intersectsSameType = !allowIntersectingSameType && hangingEntity.getType() == getType();
            boolean isSameDirection = hangingEntity.getDirection() == getDirection();
            return hangingEntity != this && (intersectsSameType || isSameDirection);
        };
        return !level().hasEntities(EntityTypeTest.forClass(HangingEntity.class), getPopBox(), nonIntersectable);
    }

    public boolean canBePlaced() {
        return level().noBorderCollision(this, getPopBox()) && survives();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean collidesWithBlocks(final AABB popBox) {
        return !level().noBlockCollision(this, popBox);
    }

    protected AABB getPopBox() {
        return getBoundingBox();
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack itemStack, final float yOffs) {
        ItemEntity entity = new ItemEntity(level(), getX() + (getDirection().getStepX() * 0.15f), getY() + yOffs, getZ() + (getDirection().getStepZ() * 0.15f), itemStack);
        entity.setDefaultPickUpDelay();
        level().addFreshEntity(entity);
        return entity;
    }

    @Override // net.minecraft.world.entity.Entity
    public float rotate(final Rotation rotation) {
        Direction direction = getDirection();
        if (direction.getAxis() != Direction.Axis.Y) {
            switch (rotation) {
                case CLOCKWISE_180:
                    direction = direction.getOpposite();
                    break;
                case COUNTERCLOCKWISE_90:
                    direction = direction.getCounterClockWise();
                    break;
                case CLOCKWISE_90:
                    direction = direction.getClockWise();
                    break;
            }
            setDirection(direction);
        }
        float angle = Mth.wrapDegrees(getYRot());
        switch (rotation) {
            case CLOCKWISE_180:
                return angle + 180.0f;
            case COUNTERCLOCKWISE_90:
                return angle + 90.0f;
            case CLOCKWISE_90:
                return angle + 270.0f;
            default:
                return angle;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public float mirror(final Mirror mirror) {
        return rotate(mirror.getRotation(getDirection()));
    }
}
