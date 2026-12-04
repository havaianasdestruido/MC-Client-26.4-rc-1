package net.minecraft.world.entity.vehicle.minecart;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/AbstractMinecart.class */
public abstract class AbstractMinecart extends VehicleEntity {
    protected static final float WATER_SLOWDOWN_FACTOR = 0.95f;
    private static final boolean DEFAULT_FLIPPED_ROTATION = false;
    private boolean onRails;
    private boolean flipped;
    private final MinecartBehavior behavior;
    private static final Vec3 LOWERED_PASSENGER_ATTACHMENT = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    private static final EntityDataAccessor<Optional<BlockState>> DATA_ID_CUSTOM_DISPLAY_BLOCK = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_OFFSET = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
    private static final ImmutableMap<Pose, ImmutableList<Integer>> POSE_DISMOUNT_HEIGHTS = ImmutableMap.of(Pose.STANDING, ImmutableList.of(0, 1, -1), Pose.CROUCHING, ImmutableList.of(0, 1, -1), Pose.SWIMMING, ImmutableList.of(0, 1));
    private static final Map<RailShape, Pair<Vec3i, Vec3i>> EXITS = new EnumMap((Map) Util.make(() -> {
        Vec3i xNeg = Direction.WEST.getUnitVec3i();
        Vec3i xPos = Direction.EAST.getUnitVec3i();
        Vec3i zNeg = Direction.NORTH.getUnitVec3i();
        Vec3i zPos = Direction.SOUTH.getUnitVec3i();
        Vec3i xNegBelow = xNeg.below();
        Vec3i xPosBelow = xPos.below();
        Vec3i zNegBelow = zNeg.below();
        Vec3i zPosBelow = zPos.below();
        return ImmutableMap.of(RailShape.NORTH_SOUTH, Pair.of(zNeg, zPos), RailShape.EAST_WEST, Pair.of(xNeg, xPos), RailShape.ASCENDING_EAST, Pair.of(xNegBelow, xPos), RailShape.ASCENDING_WEST, Pair.of(xNeg, xPosBelow), RailShape.ASCENDING_NORTH, Pair.of(zNeg, zPosBelow), RailShape.ASCENDING_SOUTH, Pair.of(zNegBelow, zPos), RailShape.SOUTH_EAST, Pair.of(zPos, xPos), RailShape.SOUTH_WEST, Pair.of(zPos, xNeg), RailShape.NORTH_WEST, Pair.of(zNeg, xNeg), RailShape.NORTH_EAST, Pair.of(zNeg, xPos));
    }));

    @Override // net.minecraft.world.entity.Entity
    public abstract ItemStack getPickResult();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractMinecart(final EntityType<?> type, final Level level) {
        super(type, level);
        this.flipped = false;
        this.blocksBuilding = true;
        if (useExperimentalMovement(level)) {
            this.behavior = new NewMinecartBehavior(this);
        } else {
            this.behavior = new OldMinecartBehavior(this);
        }
    }

    protected AbstractMinecart(final EntityType<?> type, final Level level, final double x, final double y, final double z) {
        this(type, level);
        setInitialPos(x, y, z);
    }

    public void setInitialPos(final double x, final double y, final double z) {
        setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public static AbstractMinecart createMinecart(final Level level, final double x, final double y, final double z, final EntitySpawnReason reason, final ItemStack itemStack, final Player player) {
        EntityType<?> type = TypedEntityData.getType(itemStack);
        if (type == null) {
            return null;
        }
        Object create = type.create(level, reason);
        if (create instanceof AbstractMinecart) {
            AbstractMinecart entity = (AbstractMinecart) create;
            entity.setInitialPos(x, y, z);
            EntityType.createDefaultStackConfig(level, itemStack, player).apply(entity);
            MinecartBehavior behavior = entity.getBehavior();
            if (behavior instanceof NewMinecartBehavior) {
                NewMinecartBehavior newMinecartBehavior = (NewMinecartBehavior) behavior;
                BlockPos currentPos = entity.getCurrentBlockPosOrRailBelow();
                BlockState currentState = level.getBlockState(currentPos);
                newMinecartBehavior.adjustToRails(currentPos, currentState, true);
            }
            return entity;
        }
        return null;
    }

    public MinecartBehavior getBehavior() {
        return this.behavior;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.VehicleEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_CUSTOM_DISPLAY_BLOCK, Optional.empty());
        entityData.define(DATA_ID_DISPLAY_OFFSET, Integer.valueOf(getDefaultDisplayOffset()));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canCollideWith(final Entity entity) {
        return AbstractBoat.canVehicleCollide(this, entity);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portalArea) {
        return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(axis, portalArea));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public Vec3 getPassengerAttachmentPoint(final Entity passenger, final EntityDimensions dimensions, final float scale) {
        boolean shouldLowerAttachmentPoint = (passenger instanceof Villager) || (passenger instanceof WanderingTrader);
        if (shouldLowerAttachmentPoint) {
            return LOWERED_PASSENGER_ATTACHMENT;
        }
        return super.getPassengerAttachmentPoint(passenger, dimensions, scale);
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        Direction forward = getMotionDirection();
        if (forward.getAxis() == Direction.Axis.Y) {
            return super.getDismountLocationForPassenger(passenger);
        }
        int[][] offsets = DismountHelper.offsetsForDirection(forward);
        BlockPos vehicleBlockPos = blockPosition();
        BlockPos.MutableBlockPos targetBlockPos = new BlockPos.MutableBlockPos();
        ImmutableList<Pose> dismountPoses = passenger.getDismountPoses();
        UnmodifiableIterator it = dismountPoses.iterator();
        while (it.hasNext()) {
            Pose pose = (Pose) it.next();
            EntityDimensions passengerDimensions = passenger.getDimensions(pose);
            float dismountAreaReach = Math.min(passengerDimensions.width(), 1.0f) / 2.0f;
            UnmodifiableIterator it2 = ((ImmutableList) POSE_DISMOUNT_HEIGHTS.get(pose)).iterator();
            while (it2.hasNext()) {
                int offsetY = ((Integer) it2.next()).intValue();
                for (int[] offsetXZ : offsets) {
                    targetBlockPos.set(vehicleBlockPos.getX() + offsetXZ[0], vehicleBlockPos.getY() + offsetY, vehicleBlockPos.getZ() + offsetXZ[1]);
                    double blockFloorHeight = level().getBlockFloorHeight(DismountHelper.nonClimbableShape(level(), targetBlockPos), () -> {
                        return DismountHelper.nonClimbableShape(level(), targetBlockPos.below());
                    });
                    if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                        AABB dismountCollisionBox = new AABB(-dismountAreaReach, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -dismountAreaReach, dismountAreaReach, passengerDimensions.height(), dismountAreaReach);
                        Vec3 location = Vec3.upFromBottomCenterOf(targetBlockPos, blockFloorHeight);
                        if (DismountHelper.canDismountTo(level(), passenger, dismountCollisionBox.move(location))) {
                            passenger.setPose(pose);
                            return location;
                        }
                    }
                }
            }
        }
        double vehicleTop = getBoundingBox().maxY;
        targetBlockPos.set(vehicleBlockPos.getX(), vehicleTop, vehicleBlockPos.getZ());
        UnmodifiableIterator it3 = dismountPoses.iterator();
        while (true) {
            if (!it3.hasNext()) {
                break;
            }
            Pose pose2 = (Pose) it3.next();
            double poseHeight = passenger.getDimensions(pose2).height();
            int blockCoverageY = Mth.ceil((vehicleTop - targetBlockPos.getY()) + poseHeight);
            double ceilingAboveVehicle = DismountHelper.findCeilingFrom(targetBlockPos, blockCoverageY, pos -> {
                return level().getBlockState(pos).getCollisionShape(level(), pos);
            });
            if (vehicleTop + poseHeight <= ceilingAboveVehicle) {
                passenger.setPose(pose2);
                break;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getBlockSpeedFactor() {
        BlockState blockState = level().getBlockState(blockPosition());
        if (blockState.is((TagKey) BlockTags.RAILS)) {
            return 1.0f;
        }
        return super.getBlockSpeedFactor();
    }

    @Override // net.minecraft.world.entity.Entity
    public void animateHurt(final float yaw) {
        setHurtDir(-getHurtDir());
        setHurtTime(10);
        setDamage(getDamage() + (getDamage() * 10.0f));
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return !isRemoved();
    }

    public static Pair<Vec3i, Vec3i> exits(final RailShape shape) {
        return EXITS.get(shape);
    }

    @Override // net.minecraft.world.entity.Entity
    public Direction getMotionDirection() {
        return this.behavior.getMotionDirection();
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return isInWater() ? 0.005d : 0.04d;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0.0f) {
            setDamage(getDamage() - 1.0f);
        }
        checkBelowWorld();
        computeSpeed();
        handlePortal();
        this.behavior.tick();
        updateFluidInteraction();
        if (isInLava()) {
            lavaIgnite();
            lavaHurt();
            this.fallDistance *= 0.5d;
        }
        this.firstTick = false;
    }

    public boolean isFirstTick() {
        return this.firstTick;
    }

    public BlockPos getCurrentBlockPosOrRailBelow() {
        int xt = Mth.floor(getX());
        int yt = Mth.floor(getY());
        int zt = Mth.floor(getZ());
        if (useExperimentalMovement(level())) {
            double y = (getY() - 0.1d) - 9.999999747378752E-6d;
            if (level().getBlockState(BlockPos.containing(xt, y, zt)).is((TagKey) BlockTags.RAILS)) {
                yt = Mth.floor(y);
            }
        } else if (level().getBlockState(new BlockPos(xt, yt - 1, zt)).is((TagKey) BlockTags.RAILS)) {
            yt--;
        }
        return new BlockPos(xt, yt, zt);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public double getMaxSpeed(final ServerLevel level) {
        return this.behavior.getMaxSpeed(level);
    }

    public void activateMinecart(final ServerLevel level, final int xt, final int yt, final int zt, final boolean state) {
    }

    @Override // net.minecraft.world.entity.Entity
    public void applyGravity() {
        super.applyGravity();
    }

    @Override // net.minecraft.world.entity.Entity
    public void reapplyPosition() {
        super.reapplyPosition();
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getKnownMovement() {
        return this.behavior.getKnownMovement(super.getKnownMovement());
    }

    @Override // net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        if (useExperimentalMovement(level())) {
            return InterpolationHandler.NO_OP;
        }
        return LinearInterpolationHandler.create(this);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onInterpolationStart(final InterpolationHandler interpolation) {
        this.behavior.onInterpolationStart(interpolation);
    }

    @Override // net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.behavior.lerpMotion(getDeltaMovement());
    }

    @Override // net.minecraft.world.entity.Entity
    public void lerpMotion(final Vec3 movement) {
        this.behavior.lerpMotion(movement);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void moveAlongTrack(final ServerLevel level) {
        this.behavior.moveAlongTrack(level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void comeOffTrack(final ServerLevel level) {
        double maxSpeed = getMaxSpeed(level);
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(Math.clamp(movement.x, -maxSpeed, maxSpeed), movement.y, Math.clamp(movement.z, -maxSpeed, maxSpeed));
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().scale(0.5d));
        }
        move(MoverType.SELF, getDeltaMovement());
        if (!onGround()) {
            setDeltaMovement(getDeltaMovement().scale(getAirDrag()));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return WATER_SLOWDOWN_FACTOR;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public double makeStepAlongTrack(final BlockPos pos, final RailShape shape, final double movementLeft) {
        return this.behavior.stepAlongTrack(pos, shape, movementLeft);
    }

    @Override // net.minecraft.world.entity.Entity
    public void move(final MoverType moverType, final Vec3 delta) {
        if (useExperimentalMovement(level())) {
            Vec3 toPosition = position().add(delta);
            super.move(moverType, delta);
            boolean shouldContinue = this.behavior.pushAndPickupEntities();
            if (shouldContinue) {
                super.move(moverType, toPosition.subtract(position()));
            }
            if (moverType.equals(MoverType.PISTON)) {
                this.onRails = false;
                return;
            }
            return;
        }
        Vec3 oldPosition = position();
        super.move(moverType, delta);
        applyEffectsFromBlocks();
        BlockPos effectPos = getOnPosLegacy();
        BlockState effectState = level().getBlockState(effectPos);
        updateFallDistanceAndCheckFallDamage(position().y - oldPosition.y, onGround(), effectState, effectPos);
    }

    @Override // net.minecraft.world.entity.Entity
    public void applyEffectsFromBlocks() {
        if (useExperimentalMovement(level())) {
            super.applyEffectsFromBlocks();
            return;
        }
        applyEffectsFromBlocks(position(), position());
        clearMovementThisTick();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isOnRails() {
        return this.onRails;
    }

    public void setOnRails(final boolean onRails) {
        this.onRails = onRails;
    }

    public boolean isFlipped() {
        return this.flipped;
    }

    public void setFlipped(final boolean flipped) {
        this.flipped = flipped;
    }

    public Vec3 getRedstoneDirection(final BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        if (!state.is((BlockState) Blocks.POWERED_RAIL) || !((Boolean) state.getValue(PoweredRailBlock.POWERED)).booleanValue()) {
            return Vec3.ZERO;
        }
        RailShape shape = (RailShape) state.getValue(((BaseRailBlock) state.getBlock()).getShapeProperty());
        if (shape == RailShape.EAST_WEST) {
            if (isRedstoneConductor(pos.west())) {
                return new Vec3(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            if (isRedstoneConductor(pos.east())) {
                return new Vec3(-1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        } else if (shape == RailShape.NORTH_SOUTH) {
            if (isRedstoneConductor(pos.north())) {
                return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
            }
            if (isRedstoneConductor(pos.south())) {
                return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -1.0d);
            }
        }
        return Vec3.ZERO;
    }

    public boolean isRedstoneConductor(final BlockPos pos) {
        return level().getBlockState(pos).isRedstoneConductor(level(), pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec3 applyNaturalSlowdown(final Vec3 movement) {
        double slowdownFactor = this.behavior.getSlowdownFactor();
        Vec3 newMovement = movement.multiply(slowdownFactor, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, slowdownFactor);
        if (isInWater()) {
            newMovement = newMovement.scale(0.949999988079071d);
        }
        return newMovement;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        setCustomDisplayBlockState(input.read("DisplayState", BlockState.CODEC));
        setDisplayOffset(input.getIntOr("DisplayOffset", getDefaultDisplayOffset()));
        this.flipped = input.getBooleanOr("FlippedRotation", false);
        this.firstTick = input.getBooleanOr("HasTicked", false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        getCustomDisplayBlockState().ifPresent(blockState -> {
            output.store("DisplayState", BlockState.CODEC, blockState);
        });
        int displayOffset = getDisplayOffset();
        if (displayOffset != getDefaultDisplayOffset()) {
            output.putInt("DisplayOffset", displayOffset);
        }
        output.putBoolean("FlippedRotation", this.flipped);
        output.putBoolean("HasTicked", this.firstTick);
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final Entity entity) {
        if (level().isClientSide() || entity.noPhysics || this.noPhysics || hasPassenger(entity)) {
            return;
        }
        double xa = entity.getX() - getX();
        double za = entity.getZ() - getZ();
        double dd = (xa * xa) + (za * za);
        if (dd >= 9.999999747378752E-5d) {
            double dd2 = Math.sqrt(dd);
            double xa2 = xa / dd2;
            double za2 = za / dd2;
            double pow = 1.0d / dd2;
            if (pow > 1.0d) {
                pow = 1.0d;
            }
            double xa3 = xa2 * pow;
            double za3 = za2 * pow;
            double xa4 = xa3 * 0.10000000149011612d;
            double za4 = za3 * 0.10000000149011612d;
            double xa5 = xa4 * 0.5d;
            double za5 = za4 * 0.5d;
            if (entity instanceof AbstractMinecart) {
                AbstractMinecart otherMinecart = (AbstractMinecart) entity;
                pushOtherMinecart(otherMinecart, xa5, za5);
                return;
            }
            push(-xa5, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -za5);
            entity.push(xa5 / 4.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, za5 / 4.0d);
        }
    }

    private void pushOtherMinecart(final AbstractMinecart otherMinecart, final double xa, final double za) {
        double xo;
        double zo;
        if (useExperimentalMovement(level())) {
            xo = getDeltaMovement().x;
            zo = getDeltaMovement().z;
        } else {
            xo = otherMinecart.getX() - getX();
            zo = otherMinecart.getZ() - getZ();
        }
        Vec3 dir = new Vec3(xo, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zo).normalize();
        Vec3 facing = new Vec3(Mth.cos(getYRot() * 0.017453292f), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Mth.sin(getYRot() * 0.017453292f)).normalize();
        double dot = Math.abs(dir.dot(facing));
        if (dot < 0.800000011920929d && !useExperimentalMovement(level())) {
            return;
        }
        Vec3 movement = getDeltaMovement();
        Vec3 entityMovement = otherMinecart.getDeltaMovement();
        if (otherMinecart.isFurnace() && !isFurnace()) {
            setDeltaMovement(movement.multiply(0.2d, 1.0d, 0.2d));
            push(entityMovement.x - xa, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, entityMovement.z - za);
            otherMinecart.setDeltaMovement(entityMovement.multiply(0.95d, 1.0d, 0.95d));
        } else if (!otherMinecart.isFurnace() && isFurnace()) {
            otherMinecart.setDeltaMovement(entityMovement.multiply(0.2d, 1.0d, 0.2d));
            otherMinecart.push(movement.x + xa, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, movement.z + za);
            setDeltaMovement(movement.multiply(0.95d, 1.0d, 0.95d));
        } else {
            double xdd = (entityMovement.x + movement.x) / 2.0d;
            double zdd = (entityMovement.z + movement.z) / 2.0d;
            setDeltaMovement(movement.multiply(0.2d, 1.0d, 0.2d));
            push(xdd - xa, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zdd - za);
            otherMinecart.setDeltaMovement(entityMovement.multiply(0.2d, 1.0d, 0.2d));
            otherMinecart.push(xdd + xa, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zdd + za);
        }
    }

    public BlockState getDisplayBlockState() {
        return getCustomDisplayBlockState().orElseGet(this::getDefaultDisplayBlockState);
    }

    private Optional<BlockState> getCustomDisplayBlockState() {
        return (Optional) getEntityData().get(DATA_ID_CUSTOM_DISPLAY_BLOCK);
    }

    public BlockState getDefaultDisplayBlockState() {
        return Blocks.AIR.defaultBlockState();
    }

    public int getDisplayOffset() {
        return ((Integer) getEntityData().get(DATA_ID_DISPLAY_OFFSET)).intValue();
    }

    public int getDefaultDisplayOffset() {
        return 6;
    }

    public void setCustomDisplayBlockState(final Optional<BlockState> state) {
        getEntityData().set(DATA_ID_CUSTOM_DISPLAY_BLOCK, state);
    }

    public void setDisplayOffset(final int offset) {
        getEntityData().set(DATA_ID_DISPLAY_OFFSET, Integer.valueOf(offset));
    }

    public static boolean useExperimentalMovement(final Level level) {
        return level.enabledFeatures().contains(FeatureFlags.MINECART_IMPROVEMENTS);
    }

    public boolean isRideable() {
        return false;
    }

    public boolean isFurnace() {
        return false;
    }
}
