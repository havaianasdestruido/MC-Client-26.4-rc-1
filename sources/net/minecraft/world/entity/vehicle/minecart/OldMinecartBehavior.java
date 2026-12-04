package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/OldMinecartBehavior.class */
public class OldMinecartBehavior extends MinecartBehavior {
    private static final double MINECART_RIDABLE_THRESHOLD = 0.01d;
    private static final double MAX_SPEED_IN_WATER = 0.2d;
    private static final double MAX_SPEED_ON_LAND = 0.4d;
    private static final double ABSOLUTE_MAX_SPEED = 0.4d;
    private Vec3 targetDeltaMovement;

    public OldMinecartBehavior(final AbstractMinecart minecart) {
        super(minecart);
        this.targetDeltaMovement = Vec3.ZERO;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void onInterpolationStart(final InterpolationHandler interpolation) {
        setDeltaMovement(this.targetDeltaMovement);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void lerpMotion(final Vec3 movement) {
        this.targetDeltaMovement = movement;
        setDeltaMovement(this.targetDeltaMovement);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void tick() {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            if (!this.minecart.getInterpolation().hasActiveInterpolation()) {
                this.minecart.reapplyPosition();
                setXRot(getXRot() % 360.0f);
                setYRot(getYRot() % 360.0f);
                return;
            }
            return;
        }
        ServerLevel level2 = (ServerLevel) level;
        this.minecart.applyGravity();
        BlockPos pos = this.minecart.getCurrentBlockPosOrRailBelow();
        BlockState state = level().getBlockState(pos);
        boolean onRails = BaseRailBlock.isRail(state);
        this.minecart.setOnRails(onRails);
        if (onRails) {
            moveAlongTrack(level2);
            if (state.is((BlockState) Blocks.ACTIVATOR_RAIL)) {
                this.minecart.activateMinecart(level2, pos.getX(), pos.getY(), pos.getZ(), ((Boolean) state.getValue(PoweredRailBlock.POWERED)).booleanValue());
            }
        } else {
            this.minecart.comeOffTrack(level2);
        }
        this.minecart.applyEffectsFromBlocks();
        setXRot(0.0f);
        double xDiff = this.minecart.xo - getX();
        double zDiff = this.minecart.zo - getZ();
        if ((xDiff * xDiff) + (zDiff * zDiff) > 0.001d) {
            setYRot((float) ((Mth.atan2(zDiff, xDiff) * 180.0d) / 3.141592653589793d));
            if (this.minecart.isFlipped()) {
                setYRot(getYRot() + 180.0f);
            }
        }
        double rotDiff = Mth.wrapDegrees(getYRot() - this.minecart.yRotO);
        if (rotDiff < -170.0d || rotDiff >= 170.0d) {
            setYRot(getYRot() + 180.0f);
            this.minecart.setFlipped(!this.minecart.isFlipped());
        }
        setXRot(getXRot() % 360.0f);
        setYRot(getYRot() % 360.0f);
        pushAndPickupEntities();
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void moveAlongTrack(final ServerLevel level) {
        Vec3 moveIntent;
        double progress;
        BlockPos pos = this.minecart.getCurrentBlockPosOrRailBelow();
        BlockState state = level().getBlockState(pos);
        this.minecart.resetFallDistance();
        double x = this.minecart.getX();
        double y = this.minecart.getY();
        double z = this.minecart.getZ();
        Vec3 oldPos = getPos(x, y, z);
        double y2 = pos.getY();
        boolean powerTrack = false;
        boolean haltTrack = false;
        if (state.is((BlockState) Blocks.POWERED_RAIL)) {
            powerTrack = ((Boolean) state.getValue(PoweredRailBlock.POWERED)).booleanValue();
            haltTrack = !powerTrack;
        }
        double slideSpeed = 0.0078125d;
        if (this.minecart.isInWater()) {
            slideSpeed = 0.0078125d * MAX_SPEED_IN_WATER;
        }
        Vec3 movement = getDeltaMovement();
        RailShape shape = (RailShape) state.getValue(((BaseRailBlock) state.getBlock()).getShapeProperty());
        switch (shape) {
            case ASCENDING_EAST:
                setDeltaMovement(movement.add(-slideSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
                y2 += 1.0d;
                break;
            case ASCENDING_WEST:
                setDeltaMovement(movement.add(slideSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
                y2 += 1.0d;
                break;
            case ASCENDING_NORTH:
                setDeltaMovement(movement.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, slideSpeed));
                y2 += 1.0d;
                break;
            case ASCENDING_SOUTH:
                setDeltaMovement(movement.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -slideSpeed));
                y2 += 1.0d;
                break;
        }
        Vec3 movement2 = getDeltaMovement();
        Pair<Vec3i, Vec3i> exits = AbstractMinecart.exits(shape);
        Vec3i exit0 = (Vec3i) exits.getFirst();
        Vec3i exit1 = (Vec3i) exits.getSecond();
        double xD = exit1.getX() - exit0.getX();
        double zD = exit1.getZ() - exit0.getZ();
        double length = Math.sqrt((xD * xD) + (zD * zD));
        double flip = (movement2.x * xD) + (movement2.z * zD);
        if (flip < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            xD = -xD;
            zD = -zD;
        }
        double pow = Math.min(2.0d, movement2.horizontalDistance());
        setDeltaMovement(new Vec3((pow * xD) / length, movement2.y, (pow * zD) / length));
        Entity controllingPassenger = this.minecart.getFirstPassenger();
        Entity firstPassenger = this.minecart.getFirstPassenger();
        if (firstPassenger instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) firstPassenger;
            moveIntent = player.getLastClientMoveIntent();
        } else {
            moveIntent = Vec3.ZERO;
        }
        if ((controllingPassenger instanceof Player) && moveIntent.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            Vec3 riderMovement = moveIntent.normalize();
            double ownDist = getDeltaMovement().horizontalDistanceSqr();
            if (riderMovement.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && ownDist < MINECART_RIDABLE_THRESHOLD) {
                setDeltaMovement(getDeltaMovement().add(moveIntent.x * 0.001d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, moveIntent.z * 0.001d));
                haltTrack = false;
            }
        }
        if (haltTrack) {
            if (getDeltaMovement().horizontalDistance() < 0.03d) {
                setDeltaMovement(Vec3.ZERO);
            } else {
                setDeltaMovement(getDeltaMovement().multiply(0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d));
            }
        }
        double x0 = pos.getX() + 0.5d + (exit0.getX() * 0.5d);
        double z0 = pos.getZ() + 0.5d + (exit0.getZ() * 0.5d);
        double x1 = pos.getX() + 0.5d + (exit1.getX() * 0.5d);
        double z1 = pos.getZ() + 0.5d + (exit1.getZ() * 0.5d);
        double xD2 = x1 - x0;
        double zD2 = z1 - z0;
        if (xD2 == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            progress = z - pos.getZ();
        } else if (zD2 == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            progress = x - pos.getX();
        } else {
            double xx = x - x0;
            double zz = z - z0;
            progress = ((xx * xD2) + (zz * zD2)) * 2.0d;
        }
        setPos(x0 + (xD2 * progress), y2, z0 + (zD2 * progress));
        double scale = this.minecart.isVehicle() ? 0.75d : 1.0d;
        double maxSpeed = this.minecart.getMaxSpeed(level);
        Vec3 movement3 = getDeltaMovement();
        this.minecart.move(MoverType.SELF, new Vec3(Math.clamp(scale * movement3.x, -maxSpeed, maxSpeed), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, Math.clamp(scale * movement3.z, -maxSpeed, maxSpeed)));
        if (exit0.getY() != 0 && Mth.floor(this.minecart.getX()) - pos.getX() == exit0.getX() && Mth.floor(this.minecart.getZ()) - pos.getZ() == exit0.getZ()) {
            setPos(this.minecart.getX(), this.minecart.getY() + exit0.getY(), this.minecart.getZ());
        } else if (exit1.getY() != 0 && Mth.floor(this.minecart.getX()) - pos.getX() == exit1.getX() && Mth.floor(this.minecart.getZ()) - pos.getZ() == exit1.getZ()) {
            setPos(this.minecart.getX(), this.minecart.getY() + exit1.getY(), this.minecart.getZ());
        }
        setDeltaMovement(this.minecart.applyNaturalSlowdown(getDeltaMovement()));
        Vec3 newPos = getPos(this.minecart.getX(), this.minecart.getY(), this.minecart.getZ());
        if (newPos != null && oldPos != null) {
            double speed = (oldPos.y - newPos.y) * 0.05d;
            Vec3 vec3 = getDeltaMovement();
            double otherPow = vec3.horizontalDistance();
            if (otherPow > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                setDeltaMovement(vec3.multiply((otherPow + speed) / otherPow, 1.0d, (otherPow + speed) / otherPow));
            }
            setPos(this.minecart.getX(), newPos.y, this.minecart.getZ());
        }
        int xn = Mth.floor(this.minecart.getX());
        int zn = Mth.floor(this.minecart.getZ());
        if (xn != pos.getX() || zn != pos.getZ()) {
            Vec3 vec32 = getDeltaMovement();
            double otherPow2 = vec32.horizontalDistance();
            setDeltaMovement(otherPow2 * (xn - pos.getX()), vec32.y, otherPow2 * (zn - pos.getZ()));
        }
        if (powerTrack) {
            Vec3 vec33 = getDeltaMovement();
            double speedLength = vec33.horizontalDistance();
            if (speedLength > MINECART_RIDABLE_THRESHOLD) {
                setDeltaMovement(vec33.add((vec33.x / speedLength) * 0.06d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (vec33.z / speedLength) * 0.06d));
                return;
            }
            Vec3 deltaMovement = getDeltaMovement();
            double dx = deltaMovement.x;
            double dz = deltaMovement.z;
            if (shape == RailShape.EAST_WEST) {
                if (this.minecart.isRedstoneConductor(pos.west())) {
                    dx = 0.02d;
                } else if (this.minecart.isRedstoneConductor(pos.east())) {
                    dx = -0.02d;
                }
            } else if (shape == RailShape.NORTH_SOUTH) {
                if (this.minecart.isRedstoneConductor(pos.north())) {
                    dz = 0.02d;
                } else if (this.minecart.isRedstoneConductor(pos.south())) {
                    dz = -0.02d;
                }
            } else {
                return;
            }
            setDeltaMovement(dx, deltaMovement.y, dz);
        }
    }

    public Vec3 getPosOffs(double x, double y, double z, final double offs) {
        int xt = Mth.floor(x);
        int yt = Mth.floor(y);
        int zt = Mth.floor(z);
        if (level().getBlockState(new BlockPos(xt, yt - 1, zt)).is((TagKey) BlockTags.RAILS)) {
            yt--;
        }
        BlockState state = level().getBlockState(new BlockPos(xt, yt, zt));
        if (BaseRailBlock.isRail(state)) {
            RailShape shape = (RailShape) state.getValue(((BaseRailBlock) state.getBlock()).getShapeProperty());
            double y2 = yt;
            if (shape.isSlope()) {
                y2 = yt + 1;
            }
            Pair<Vec3i, Vec3i> exits = AbstractMinecart.exits(shape);
            Vec3i exit0 = (Vec3i) exits.getFirst();
            Vec3i exit1 = (Vec3i) exits.getSecond();
            double xD = exit1.getX() - exit0.getX();
            double zD = exit1.getZ() - exit0.getZ();
            double dd = Math.sqrt((xD * xD) + (zD * zD));
            double xD2 = xD / dd;
            double zD2 = zD / dd;
            double x2 = x + (xD2 * offs);
            double z2 = z + (zD2 * offs);
            if (exit0.getY() != 0 && Mth.floor(x2) - xt == exit0.getX() && Mth.floor(z2) - zt == exit0.getZ()) {
                y2 += exit0.getY();
            } else if (exit1.getY() != 0 && Mth.floor(x2) - xt == exit1.getX() && Mth.floor(z2) - zt == exit1.getZ()) {
                y2 += exit1.getY();
            }
            return getPos(x2, y2, z2);
        }
        return null;
    }

    public Vec3 getPos(double x, double y, double z) {
        double progress;
        int xt = Mth.floor(x);
        int yt = Mth.floor(y);
        int zt = Mth.floor(z);
        if (level().getBlockState(new BlockPos(xt, yt - 1, zt)).is((TagKey) BlockTags.RAILS)) {
            yt--;
        }
        BlockState state = level().getBlockState(new BlockPos(xt, yt, zt));
        if (BaseRailBlock.isRail(state)) {
            RailShape shape = (RailShape) state.getValue(((BaseRailBlock) state.getBlock()).getShapeProperty());
            Pair<Vec3i, Vec3i> exits = AbstractMinecart.exits(shape);
            Vec3i exit0 = (Vec3i) exits.getFirst();
            Vec3i exit1 = (Vec3i) exits.getSecond();
            double x0 = xt + 0.5d + (exit0.getX() * 0.5d);
            double y0 = yt + 0.0625d + (exit0.getY() * 0.5d);
            double z0 = zt + 0.5d + (exit0.getZ() * 0.5d);
            double x1 = xt + 0.5d + (exit1.getX() * 0.5d);
            double y1 = yt + 0.0625d + (exit1.getY() * 0.5d);
            double z1 = zt + 0.5d + (exit1.getZ() * 0.5d);
            double xD = x1 - x0;
            double yD = (y1 - y0) * 2.0d;
            double zD = z1 - z0;
            if (xD == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                progress = z - zt;
            } else if (zD == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                progress = x - xt;
            } else {
                double xx = x - x0;
                double zz = z - z0;
                progress = ((xx * xD) + (zz * zD)) * 2.0d;
            }
            double x2 = x0 + (xD * progress);
            double y2 = y0 + (yD * progress);
            double z2 = z0 + (zD * progress);
            if (yD < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                y2 += 1.0d;
            } else if (yD > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                y2 += 0.5d;
            }
            return new Vec3(x2, y2, z2);
        }
        return null;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double stepAlongTrack(final BlockPos pos, final RailShape shape, final double movementLeft) {
        return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public boolean pushAndPickupEntities() {
        AABB hitbox = this.minecart.getBoundingBox().inflate(0.20000000298023224d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.20000000298023224d);
        if (this.minecart.isRideable() && getDeltaMovement().horizontalDistanceSqr() >= MINECART_RIDABLE_THRESHOLD) {
            List<Entity> entities = level().getEntities(this.minecart, hitbox, EntitySelector.pushableBy(this.minecart));
            if (!entities.isEmpty()) {
                for (Entity entity : entities) {
                    if ((entity instanceof Player) || (entity instanceof IronGolem) || (entity instanceof AbstractMinecart) || this.minecart.isVehicle() || entity.isPassenger()) {
                        entity.push(this.minecart);
                    } else {
                        entity.startRiding(this.minecart);
                    }
                }
                return false;
            }
            return false;
        }
        for (Entity entity2 : level().getEntities(this.minecart, hitbox)) {
            if (!this.minecart.hasPassenger(entity2) && entity2.isPushable() && (entity2 instanceof AbstractMinecart)) {
                entity2.push(this.minecart);
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public Direction getMotionDirection() {
        return this.minecart.isFlipped() ? this.minecart.getDirection().getOpposite().getClockWise() : this.minecart.getDirection().getClockWise();
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public Vec3 getKnownMovement(final Vec3 knownMovement) {
        if (Double.isNaN(knownMovement.x) || Double.isNaN(knownMovement.y) || Double.isNaN(knownMovement.z)) {
            return Vec3.ZERO;
        }
        return new Vec3(Math.clamp(knownMovement.x, -0.4d, 0.4d), knownMovement.y, Math.clamp(knownMovement.z, -0.4d, 0.4d));
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double getMaxSpeed(final ServerLevel level) {
        if (this.minecart.isInWater()) {
            return MAX_SPEED_IN_WATER;
        }
        return 0.4d;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double getSlowdownFactor() {
        return this.minecart.isVehicle() ? 0.997d : 0.96d;
    }
}
