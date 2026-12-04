package net.minecraft.world.entity.vehicle.boat;

import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/boat/AbstractBoat.class */
public abstract class AbstractBoat extends VehicleEntity implements Leashable {
    private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_LEFT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_RIGHT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ID_BUBBLE_TIME = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.INT);
    public static final int PADDLE_LEFT = 0;
    public static final int PADDLE_RIGHT = 1;
    private static final int TIME_TO_EJECT = 60;
    private static final float PADDLE_SPEED = 0.3926991f;
    public static final double PADDLE_SOUND_TIME = 0.7853981852531433d;
    public static final int BUBBLE_TIME = 60;
    private final float[] paddlePositions;
    private float outOfControlTicks;
    private float deltaRotation;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputDown;
    private double waterLevel;
    private float landFriction;
    private Status status;
    private Status oldStatus;
    private double lastYd;
    private boolean isAboveBubbleColumn;
    private boolean bubbleColumnDirectionIsDown;
    private float bubbleMultiplier;
    private float bubbleAngle;
    private float bubbleAngleO;
    private Leashable.LeashData leashData;
    private final Supplier<Item> dropItem;

    /* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/boat/AbstractBoat$Status.class */
    public enum Status {
        IN_WATER,
        UNDER_WATER,
        UNDER_FLOWING_WATER,
        ON_LAND,
        IN_AIR
    }

    protected abstract double rideHeight(final EntityDimensions dimensions);

    public AbstractBoat(final EntityType<? extends AbstractBoat> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level);
        this.paddlePositions = new float[2];
        this.dropItem = dropItem;
        this.blocksBuilding = true;
    }

    public void setInitialPos(final double x, final double y, final double z) {
        setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.VehicleEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_PADDLE_LEFT, false);
        entityData.define(DATA_ID_PADDLE_RIGHT, false);
        entityData.define(DATA_ID_BUBBLE_TIME, 0);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canCollideWith(final Entity entity) {
        return canVehicleCollide(this, entity);
    }

    public static boolean canVehicleCollide(final Entity vehicle, final Entity entity) {
        return (entity.canBeCollidedWith(vehicle) || entity.isPushable()) && !vehicle.isPassengerOfSameVehicle(entity);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canBeCollidedWith(final Entity other) {
        return true;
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
        float offset = getSinglePassengerXOffset();
        if (getPassengers().size() > 1) {
            int index = getPassengers().indexOf(passenger);
            if (index == 0) {
                offset = 0.2f;
            } else {
                offset = -0.6f;
            }
            if (passenger instanceof Animal) {
                offset += 0.2f;
            }
        }
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, rideHeight(dimensions), offset).yRot((-getYRot()) * 0.017453292f);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onAboveBubbleColumn(final boolean dragDown, final BlockPos pos) {
        if (level() instanceof ServerLevel) {
            this.isAboveBubbleColumn = true;
            this.bubbleColumnDirectionIsDown = dragDown;
            if (getBubbleTime() == 0) {
                setBubbleTime(60);
            }
        }
        if (!isUnderWater() && this.random.nextInt(100) == 0) {
            level().playLocalSound(getX(), getY(), getZ(), getSwimSplashSound(), getSoundSource(), 1.0f, 0.8f + (0.4f * this.random.nextFloat()), false);
            level().addParticle(ParticleTypes.SPLASH, getX() + this.random.nextFloat(), getY() + 0.7d, getZ() + this.random.nextFloat(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            gameEvent(GameEvent.SPLASH, getControllingPassenger());
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void push(final Entity entity) {
        if (entity instanceof AbstractBoat) {
            if (entity.getBoundingBox().minY < getBoundingBox().maxY) {
                super.push(entity);
            }
        } else if (entity.getBoundingBox().minY <= getBoundingBox().minY) {
            super.push(entity);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void animateHurt(final float yaw) {
        setHurtDir(-getHurtDir());
        setHurtTime(10);
        setDamage(getDamage() * 11.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override // net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 3);
    }

    @Override // net.minecraft.world.entity.Entity
    public Direction getMotionDirection() {
        return getDirection().getClockWise();
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        SoundEvent sound;
        this.oldStatus = this.status;
        this.status = getStatus();
        if (this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER) {
            this.outOfControlTicks += 1.0f;
        } else {
            this.outOfControlTicks = 0.0f;
        }
        if (!level().isClientSide() && this.outOfControlTicks >= 60.0f) {
            ejectPassengers();
        }
        if (getHurtTime() > 0) {
            setHurtTime(getHurtTime() - 1);
        }
        if (getDamage() > 0.0f) {
            setDamage(getDamage() - 1.0f);
        }
        super.tick();
        if (isLocalInstanceAuthoritative()) {
            if (!(getFirstPassenger() instanceof Player)) {
                setPaddleState(false, false);
            }
            floatBoat();
            if (level().isClientSide()) {
                controlBoat();
                level().sendPacketToServer(new ServerboundPaddleBoatPacket(getPaddleState(0), getPaddleState(1)));
            }
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
            this.deltaRotation = 0.0f;
        }
        applyEffectsFromBlocks();
        applyEffectsFromBlocks(List.of(new Entity.Movement(oldPosition(), position())), false);
        tickBubbleColumn();
        int i = 0;
        while (i <= 1) {
            if (getPaddleState(i)) {
                if (!isSilent() && this.paddlePositions[i] % 6.2831855f <= 0.7853981852531433d && (this.paddlePositions[i] + PADDLE_SPEED) % 6.2831855f >= 0.7853981852531433d && (sound = getPaddleSound()) != null) {
                    Vec3 viewVector = getViewVector(1.0f);
                    double dx = i == 1 ? -viewVector.z : viewVector.z;
                    double dz = i == 1 ? viewVector.x : -viewVector.x;
                    level().playSound((Entity) null, getX() + dx, getY(), getZ() + dz, sound, getSoundSource(), 1.0f, 0.8f + (0.4f * this.random.nextFloat()));
                }
                float[] fArr = this.paddlePositions;
                int i2 = i;
                fArr[i2] = fArr[i2] + PADDLE_SPEED;
            } else {
                this.paddlePositions[i] = 0.0f;
            }
            i++;
        }
        List<Entity> entities = level().getEntities(this, getBoundingBox().inflate(0.20000000298023224d, -0.009999999776482582d, 0.20000000298023224d), EntitySelector.pushableBy(this));
        if (!entities.isEmpty()) {
            boolean addNewPassengers = (level().isClientSide() || (getControllingPassenger() instanceof Player)) ? false : true;
            for (Entity entity : entities) {
                if (!entity.hasPassenger(this)) {
                    if (addNewPassengers && getPassengers().size() < getMaxPassengers() && !entity.isPassenger() && hasEnoughSpaceFor(entity) && (entity instanceof LivingEntity) && !entity.is((TagKey) EntityTypeTags.CANNOT_BE_PUSHED_ONTO_BOATS)) {
                        entity.startRiding(this);
                    } else {
                        push(entity);
                    }
                }
            }
        }
    }

    private void tickBubbleColumn() {
        if (level().isClientSide()) {
            int clientBubbleTime = getBubbleTime();
            if (clientBubbleTime > 0) {
                this.bubbleMultiplier += 0.05f;
            } else {
                this.bubbleMultiplier -= 0.1f;
            }
            this.bubbleMultiplier = Math.clamp(this.bubbleMultiplier, 0.0f, 1.0f);
            this.bubbleAngleO = this.bubbleAngle;
            this.bubbleAngle = 10.0f * ((float) Math.sin(0.5d * this.tickCount)) * this.bubbleMultiplier;
            return;
        }
        if (!this.isAboveBubbleColumn) {
            setBubbleTime(0);
        }
        int bubbleTime = getBubbleTime();
        if (bubbleTime > 0) {
            int bubbleTime2 = bubbleTime - 1;
            setBubbleTime(bubbleTime2);
            int diff = (60 - bubbleTime2) - 1;
            if (diff > 0 && bubbleTime2 == 0) {
                setBubbleTime(0);
                if (this.bubbleColumnDirectionIsDown) {
                    ejectPassengers();
                    level().broadcastEntityEvent(this, (byte) 71);
                } else {
                    level().broadcastEntityEvent(this, (byte) 72);
                }
                handleBubbleColumnEffect(this.bubbleColumnDirectionIsDown);
            }
            this.isAboveBubbleColumn = false;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        super.handleEntityEvent(id);
        if (id == 71) {
            handleBubbleColumnEffect(true);
        } else if (id == 72) {
            handleBubbleColumnEffect(false);
        }
    }

    protected void handleBubbleColumnEffect(final boolean dragDown) {
        if (!canSimulateMovement()) {
            return;
        }
        if (dragDown) {
            addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.7d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            return;
        }
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x, 0.6d, movement.z);
    }

    protected SoundEvent getPaddleSound() {
        switch (getStatus().ordinal()) {
            case 0:
            case 1:
            case 2:
                return SoundEvents.BOAT_PADDLE_WATER;
            case 3:
                return SoundEvents.BOAT_PADDLE_LAND;
            default:
                return null;
        }
    }

    public void setPaddleState(final boolean left, final boolean right) {
        this.entityData.set(DATA_ID_PADDLE_LEFT, Boolean.valueOf(left));
        this.entityData.set(DATA_ID_PADDLE_RIGHT, Boolean.valueOf(right));
    }

    public float getRowingTime(final int side, final float a) {
        if (getPaddleState(side)) {
            return Mth.clampedLerp(a, this.paddlePositions[side] - PADDLE_SPEED, this.paddlePositions[side]);
        }
        return 0.0f;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Leashable.LeashData getLeashData() {
        return this.leashData;
    }

    @Override // net.minecraft.world.entity.Leashable
    public void setLeashData(final Leashable.LeashData leashData) {
        this.leashData = leashData;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3 getLeashOffset() {
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.88f * getBbHeight(), 0.64f * getBbWidth());
    }

    @Override // net.minecraft.world.entity.Leashable
    public boolean supportQuadLeash() {
        return true;
    }

    @Override // net.minecraft.world.entity.Leashable
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.64d, 0.382d, 0.88d);
    }

    private Status getStatus() {
        Status waterStatus = isUnderwater();
        if (waterStatus != null) {
            this.waterLevel = getBoundingBox().maxY;
            return waterStatus;
        } else if (checkInWater()) {
            return Status.IN_WATER;
        } else {
            float friction = getGroundFriction();
            if (friction > 0.0f) {
                this.landFriction = friction;
                return Status.ON_LAND;
            }
            return Status.IN_AIR;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:23:0x00c4, code lost:
        r14 = r14 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public float getWaterLevelAbove() {
        /*
            r5 = this;
            r0 = r5
            net.minecraft.world.phys.AABB r0 = r0.getBoundingBox()
            r6 = r0
            r0 = r6
            double r0 = r0.minX
            int r0 = net.minecraft.util.Mth.floor(r0)
            r7 = r0
            r0 = r6
            double r0 = r0.maxX
            int r0 = net.minecraft.util.Mth.ceil(r0)
            r8 = r0
            r0 = r6
            double r0 = r0.maxY
            int r0 = net.minecraft.util.Mth.floor(r0)
            r9 = r0
            r0 = r6
            double r0 = r0.maxY
            r1 = r5
            double r1 = r1.lastYd
            double r0 = r0 - r1
            int r0 = net.minecraft.util.Mth.ceil(r0)
            r10 = r0
            r0 = r6
            double r0 = r0.minZ
            int r0 = net.minecraft.util.Mth.floor(r0)
            r11 = r0
            r0 = r6
            double r0 = r0.maxZ
            int r0 = net.minecraft.util.Mth.ceil(r0)
            r12 = r0
            net.minecraft.core.BlockPos$MutableBlockPos r0 = new net.minecraft.core.BlockPos$MutableBlockPos
            r1 = r0
            r1.<init>()
            r13 = r0
            r0 = r9
            r14 = r0
        L4b:
            r0 = r14
            r1 = r10
            if (r0 >= r1) goto Lca
            r0 = 0
            r15 = r0
            r0 = r7
            r16 = r0
        L58:
            r0 = r16
            r1 = r8
            if (r0 >= r1) goto Lb3
            r0 = r11
            r17 = r0
        L62:
            r0 = r17
            r1 = r12
            if (r0 >= r1) goto Lad
            r0 = r13
            r1 = r16
            r2 = r14
            r3 = r17
            net.minecraft.core.BlockPos$MutableBlockPos r0 = r0.set(r1, r2, r3)
            r0 = r5
            net.minecraft.world.level.Level r0 = r0.level()
            r1 = r13
            net.minecraft.world.level.material.FluidState r0 = r0.getFluidState(r1)
            r18 = r0
            r0 = r18
            net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> r1 = net.minecraft.tags.FluidTags.WATER
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L9d
            r0 = r15
            r1 = r18
            r2 = r5
            net.minecraft.world.level.Level r2 = r2.level()
            r3 = r13
            float r1 = r1.getHeight(r2, r3)
            float r0 = java.lang.Math.max(r0, r1)
            r15 = r0
        L9d:
            r0 = r15
            r1 = 1065353216(0x3f800000, float:1.0)
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 < 0) goto La7
            goto Lc4
        La7:
            int r17 = r17 + 1
            goto L62
        Lad:
            int r16 = r16 + 1
            goto L58
        Lb3:
            r0 = r15
            r1 = 1065353216(0x3f800000, float:1.0)
            int r0 = (r0 > r1 ? 1 : (r0 == r1 ? 0 : -1))
            if (r0 >= 0) goto Lc4
            r0 = r13
            int r0 = r0.getY()
            float r0 = (float) r0
            r1 = r15
            float r0 = r0 + r1
            return r0
        Lc4:
            int r14 = r14 + 1
            goto L4b
        Lca:
            r0 = r10
            r1 = 1
            int r0 = r0 + r1
            float r0 = (float) r0
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.boat.AbstractBoat.getWaterLevelAbove():float");
    }

    public float getGroundFriction() {
        AABB bb = getBoundingBox();
        AABB box = new AABB(bb.minX, bb.minY - 0.001d, bb.minZ, bb.maxX, bb.minY, bb.maxZ);
        int x0 = Mth.floor(box.minX) - 1;
        int x1 = Mth.ceil(box.maxX) + 1;
        int y0 = Mth.floor(box.minY) - 1;
        int y1 = Mth.ceil(box.maxY) + 1;
        int z0 = Mth.floor(box.minZ) - 1;
        int z1 = Mth.ceil(box.maxZ) + 1;
        VoxelShape boatShape = Shapes.create(box);
        float friction = 0.0f;
        int count = 0;
        BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
        int x = x0;
        while (x < x1) {
            int z = z0;
            while (z < z1) {
                int edges = ((x == x0 || x == x1 - 1) ? 1 : 0) + ((z == z0 || z == z1 - 1) ? 1 : 0);
                if (edges != 2) {
                    for (int y = y0; y < y1; y++) {
                        if (edges <= 0 || (y != y0 && y != y1 - 1)) {
                            blockPos.set(x, y, z);
                            BlockState blockState = level().getBlockState(blockPos);
                            if (!(blockState.getBlock() instanceof LilyPadBlock) && Shapes.joinIsNotEmpty(blockState.getCollisionShape(level(), blockPos).move(blockPos), boatShape, BooleanOp.AND)) {
                                friction += blockState.getBlock().getFriction();
                                count++;
                            }
                        }
                    }
                }
                z++;
            }
            x++;
        }
        return friction / count;
    }

    private boolean checkInWater() {
        AABB bb = getBoundingBox();
        int minX = Mth.floor(bb.minX);
        int maxX = Mth.ceil(bb.maxX);
        int minY = Mth.floor(bb.minY);
        int maxY = Mth.ceil(bb.minY + 0.001d);
        int minZ = Mth.floor(bb.minZ);
        int maxZ = Mth.ceil(bb.maxZ);
        boolean inWater = false;
        this.waterLevel = -1.7976931348623157E308d;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    pos.set(x, y, z);
                    FluidState fluidState = level().getFluidState(pos);
                    if (fluidState.is((TagKey) FluidTags.WATER)) {
                        float height = y + fluidState.getHeight(level(), pos);
                        this.waterLevel = Math.max(height, this.waterLevel);
                        inWater |= bb.minY < ((double) height);
                    }
                }
            }
        }
        return inWater;
    }

    private Status isUnderwater() {
        AABB aabb = getBoundingBox();
        double maxY = aabb.maxY + 0.001d;
        int x0 = Mth.floor(aabb.minX);
        int x1 = Mth.ceil(aabb.maxX);
        int y0 = Mth.floor(aabb.maxY);
        int y1 = Mth.ceil(maxY);
        int z0 = Mth.floor(aabb.minZ);
        int z1 = Mth.ceil(aabb.maxZ);
        boolean underWater = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    pos.set(x, y, z);
                    FluidState fluidState = level().getFluidState(pos);
                    if (fluidState.is((TagKey) FluidTags.WATER) && maxY < pos.getY() + fluidState.getHeight(level(), pos)) {
                        if (fluidState.isSource()) {
                            underWater = true;
                        } else {
                            return Status.UNDER_FLOWING_WATER;
                        }
                    }
                }
            }
        }
        if (underWater) {
            return Status.UNDER_WATER;
        }
        return null;
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.04d;
    }

    private void floatBoat() {
        double vspeed = -getGravity();
        double buoyancy = 0.0d;
        float invFriction = 0.05f;
        if (this.oldStatus == Status.IN_AIR && this.status != Status.IN_AIR && this.status != Status.ON_LAND) {
            this.waterLevel = getY(1.0d);
            double targetY = (getWaterLevelAbove() - getBbHeight()) + 0.101d;
            if (level().noCollision(this, getBoundingBox().move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, targetY - getY(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE))) {
                setPos(getX(), targetY, getZ());
                setDeltaMovement(getDeltaMovement().multiply(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d));
                this.lastYd = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }
            this.status = Status.IN_WATER;
            return;
        }
        if (this.status == Status.IN_WATER) {
            buoyancy = (this.waterLevel - getY()) / getBbHeight();
            invFriction = 0.9f;
        } else if (this.status == Status.UNDER_FLOWING_WATER) {
            vspeed = -7.0E-4d;
            invFriction = 0.9f;
        } else if (this.status == Status.UNDER_WATER) {
            buoyancy = 0.009999999776482582d;
            invFriction = 0.45f;
        } else if (this.status == Status.IN_AIR) {
            invFriction = 0.9f;
        } else if (this.status == Status.ON_LAND) {
            invFriction = this.landFriction;
            if (getControllingPassenger() instanceof Player) {
                this.landFriction /= 2.0f;
            }
        }
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x * invFriction, movement.y + vspeed, movement.z * invFriction);
        this.deltaRotation *= invFriction;
        if (buoyancy > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            Vec3 deltaMovement = getDeltaMovement();
            setDeltaMovement(deltaMovement.x, (deltaMovement.y + (buoyancy * (getDefaultGravity() / 0.65d))) * 0.75d, deltaMovement.z);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public float getAirDrag() {
        return 1.0f;
    }

    private void controlBoat() {
        if (!isVehicle()) {
            return;
        }
        float acceleration = 0.0f;
        if (this.inputLeft) {
            this.deltaRotation -= 1.0f;
        }
        if (this.inputRight) {
            this.deltaRotation += 1.0f;
        }
        if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
            acceleration = 0.0f + 0.005f;
        }
        setYRot(getYRot() + this.deltaRotation);
        if (this.inputUp) {
            acceleration += 0.04f;
        }
        if (this.inputDown) {
            acceleration -= 0.005f;
        }
        addDeltaMovement(Mth.sin((-getYRot()) * 0.017453292f) * acceleration, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Mth.cos(getYRot() * 0.017453292f) * acceleration);
        setPaddleState((this.inputRight && !this.inputLeft) || this.inputUp, (this.inputLeft && !this.inputRight) || this.inputUp);
    }

    protected float getSinglePassengerXOffset() {
        return 0.0f;
    }

    public boolean hasEnoughSpaceFor(final Entity entity) {
        return entity.getBbWidth() < getBbWidth();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void positionRider(final Entity passenger, final Entity.MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        if (passenger.is((TagKey) EntityTypeTags.CAN_TURN_IN_BOATS)) {
            return;
        }
        if (passenger.isLocalInstanceAuthoritative()) {
            passenger.setYRot(passenger.getYRot() + this.deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + this.deltaRotation);
        }
        clampRotation(passenger);
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        Vec3 direction = getCollisionHorizontalEscapeVector(getBbWidth() * Mth.SQRT_OF_TWO, passenger.getBbWidth(), passenger.getYRot());
        double targetX = getX() + direction.x;
        double targetZ = getZ() + direction.z;
        BlockPos targetBlockPos = BlockPos.containing(targetX, getBoundingBox().maxY, targetZ);
        BlockPos belowBlockPos = targetBlockPos.below();
        if (!level().isWaterAt(belowBlockPos)) {
            List<Vec3> targets = new ArrayList<>();
            double targetFloor = level().getBlockFloorHeight(targetBlockPos);
            if (DismountHelper.isBlockFloorValid(targetFloor)) {
                targets.add(new Vec3(targetX, targetBlockPos.getY() + targetFloor, targetZ));
            }
            double belowFloor = level().getBlockFloorHeight(belowBlockPos);
            if (DismountHelper.isBlockFloorValid(belowFloor)) {
                targets.add(new Vec3(targetX, belowBlockPos.getY() + belowFloor, targetZ));
            }
            UnmodifiableIterator it = passenger.getDismountPoses().iterator();
            while (it.hasNext()) {
                Pose dismountPose = (Pose) it.next();
                for (Vec3 target : targets) {
                    if (DismountHelper.canDismountTo(level(), target, passenger, dismountPose)) {
                        passenger.setPose(dismountPose);
                        return target;
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    protected float clampRotation(final Entity passenger) {
        float passengerBodyYRot = calculatePassengerBodyYRot(passenger);
        passenger.setYBodyRot(passengerBodyYRot);
        if (passenger instanceof Mob) {
            Mob mob = (Mob) passenger;
            passenger.setYRot(passengerBodyYRot);
            mob.clampHeadRotationToBody();
            return Mth.wrapDegrees(passengerBodyYRot - passenger.getYRot());
        }
        float delta = Mth.wrapDegrees(passenger.getYRot() - passengerBodyYRot);
        float targetDelta = Math.clamp(delta, -105.0f, 105.0f);
        passenger.setYRot((passenger.getYRot() + targetDelta) - delta);
        return targetDelta - delta;
    }

    private float calculatePassengerBodyYRot(final Entity passenger) {
        if ((passenger instanceof Animal) && getPassengers().size() == getMaxPassengers()) {
            return getYRot() + (passenger.getId() % 2 == 0 ? 90.0f : 270.0f);
        }
        return getYRot();
    }

    @Override // net.minecraft.world.entity.Entity
    public void onPassengerTurned(final Entity passenger) {
        float yDelta = clampRotation(passenger);
        passenger.yRotO += yDelta;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        writeLeashData(output, this.leashData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        readLeashData(input);
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        InteractionResult superInteraction = super.interact(player, hand, location);
        if (superInteraction != InteractionResult.PASS) {
            return superInteraction;
        }
        if (!player.isSecondaryUseActive() && this.outOfControlTicks < 60.0f && (level().isClientSide() || player.startRiding(this))) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override // net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        if (!level().isClientSide() && reason.shouldDestroy() && isLeashed()) {
            dropLeash();
        }
        super.remove(reason);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
        this.lastYd = getDeltaMovement().y;
        if (!isPassenger() && onGround) {
            resetFallDistance();
        }
    }

    public boolean getPaddleState(final int side) {
        return ((Boolean) this.entityData.get(side == 0 ? DATA_ID_PADDLE_LEFT : DATA_ID_PADDLE_RIGHT)).booleanValue() && getControllingPassenger() != null;
    }

    private void setBubbleTime(final int val) {
        this.entityData.set(DATA_ID_BUBBLE_TIME, Integer.valueOf(val));
    }

    private int getBubbleTime() {
        return ((Integer) this.entityData.get(DATA_ID_BUBBLE_TIME)).intValue();
    }

    public float getBubbleAngle(final float a) {
        return Mth.lerp(a, this.bubbleAngleO, this.bubbleAngle);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public boolean canAddPassenger(final Entity passenger) {
        return getPassengers().size() < getMaxPassengers() && !isEyeInFluid(FluidTags.WATER);
    }

    protected int getMaxPassengers() {
        return 2;
    }

    @Override // net.minecraft.world.entity.Entity
    public LivingEntity getControllingPassenger() {
        Entity firstPassenger = getFirstPassenger();
        if (firstPassenger instanceof Player) {
            Player passenger = (Player) firstPassenger;
            return passenger;
        }
        return super.getControllingPassenger();
    }

    public void setInput(final boolean left, final boolean right, final boolean up, final boolean down) {
        this.inputLeft = left;
        this.inputRight = right;
        this.inputUp = up;
        this.inputDown = down;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isUnderWater() {
        return this.status == Status.UNDER_WATER || this.status == Status.UNDER_FLOWING_WATER;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    public final Item getDropItem() {
        return this.dropItem.get();
    }

    @Override // net.minecraft.world.entity.Entity
    public final ItemStack getPickResult() {
        return new ItemStack(this.dropItem.get());
    }

    @Override // net.minecraft.world.entity.Entity
    protected AABB modifyPassengerFluidInteractionBox(final AABB passengerBox) {
        if (isUnderWater()) {
            return passengerBox;
        }
        AABB boatBox = getBoundingBox();
        if (boatBox.maxY >= passengerBox.maxY) {
            return null;
        }
        double minY = Math.max(passengerBox.minY, boatBox.maxY);
        return new AABB(passengerBox.minX, minY, passengerBox.minZ, passengerBox.maxX, passengerBox.maxY, passengerBox.maxZ);
    }
}
