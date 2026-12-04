package net.minecraft.world.entity.ai.control;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/MoveControl.class */
public class MoveControl<T extends Mob> implements Control {
    public static final float MIN_SPEED = 5.0E-4f;
    public static final float MIN_SPEED_SQR = 2.5000003E-7f;
    protected static final int MAX_TURN = 90;
    protected final T mob;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    protected double speedModifier;
    protected float strafeForwards;
    protected float strafeRight;
    protected Operation operation = Operation.WAIT;

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/MoveControl$Operation.class */
    public enum Operation {
        WAIT,
        MOVE_TO,
        STRAFE,
        JUMPING
    }

    public MoveControl(final T mob) {
        this.mob = mob;
    }

    public boolean hasWanted() {
        return this.operation == Operation.MOVE_TO;
    }

    public double getSpeedModifier() {
        return this.speedModifier;
    }

    public void setWantedPosition(final double x, final double y, final double z, final double speedModifier) {
        this.wantedX = x;
        this.wantedY = y;
        this.wantedZ = z;
        this.speedModifier = speedModifier;
        if (this.operation != Operation.JUMPING) {
            this.operation = Operation.MOVE_TO;
        }
    }

    public void strafe(final float forwards, final float right) {
        this.operation = Operation.STRAFE;
        this.strafeForwards = forwards;
        this.strafeRight = right;
        this.speedModifier = 0.25d;
    }

    public void tick() {
        if (this.operation == Operation.STRAFE) {
            float speed = (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            float speedModified = ((float) this.speedModifier) * speed;
            float xa = this.strafeForwards;
            float za = this.strafeRight;
            float dist = Mth.sqrt((xa * xa) + (za * za));
            if (dist < 1.0f) {
                dist = 1.0f;
            }
            float dist2 = speedModified / dist;
            float xa2 = xa * dist2;
            float za2 = za * dist2;
            float sin = Mth.sin(this.mob.getYRot() * 0.017453292f);
            float cos = Mth.cos(this.mob.getYRot() * 0.017453292f);
            float dx = (xa2 * cos) - (za2 * sin);
            float dz = (za2 * cos) + (xa2 * sin);
            if (!isWalkable(dx, dz)) {
                this.strafeForwards = 1.0f;
                this.strafeRight = 0.0f;
            }
            this.mob.setSpeed(speedModified);
            this.mob.setZza(this.strafeForwards);
            this.mob.setXxa(this.strafeRight);
            this.operation = Operation.WAIT;
        } else if (this.operation != Operation.MOVE_TO) {
            if (this.operation == Operation.JUMPING) {
                this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                if (this.mob.onGround() || (this.mob.isInLiquid() && this.mob.isAffectedByFluids())) {
                    this.operation = Operation.WAIT;
                    return;
                }
                return;
            }
            this.mob.setZza(0.0f);
        } else {
            this.operation = Operation.WAIT;
            double xd = this.wantedX - this.mob.getX();
            double zd = this.wantedZ - this.mob.getZ();
            double yd = this.wantedY - this.mob.getY();
            double dd = (xd * xd) + (yd * yd) + (zd * zd);
            if (dd < 2.500000277905201E-7d) {
                this.mob.setZza(0.0f);
                return;
            }
            if (this.mob.isLookControlActive()) {
                float yRotD = ((float) (Mth.atan2(zd, xd) * 57.2957763671875d)) - 90.0f;
                this.mob.setYRot(rotlerp(this.mob.getYRot(), yRotD, 90.0f));
            }
            this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            BlockPos pos = this.mob.blockPosition();
            BlockState blockState = this.mob.level().getBlockState(pos);
            VoxelShape shape = blockState.getCollisionShape(this.mob.level(), pos);
            if ((yd > this.mob.maxUpStep() && (xd * xd) + (zd * zd) < Math.max(1.0f, this.mob.getBbWidth())) || (!shape.isEmpty() && this.mob.getY() < shape.max(Direction.Axis.Y) + pos.getY() && !blockState.is((TagKey) BlockTags.DOORS) && !blockState.is((TagKey) BlockTags.FENCES))) {
                this.mob.getJumpControl().jump();
                this.operation = Operation.JUMPING;
            }
        }
    }

    private boolean isWalkable(final float dx, final float dz) {
        NodeEvaluator nodeEvaluator;
        PathNavigation pathNavigation = this.mob.getNavigation();
        if (pathNavigation != null && (nodeEvaluator = pathNavigation.getNodeEvaluator()) != null && nodeEvaluator.getPathType(this.mob, BlockPos.containing(this.mob.getX() + dx, this.mob.getBlockY(), this.mob.getZ() + dz)) != PathType.WALKABLE) {
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float rotlerp(final float a, final float b, final float max) {
        float diff = Mth.wrapDegrees(b - a);
        if (diff > max) {
            diff = max;
        }
        if (diff < (-max)) {
            diff = -max;
        }
        float result = a + diff;
        if (result < 0.0f) {
            result += 360.0f;
        } else if (result > 360.0f) {
            result -= 360.0f;
        }
        return result;
    }

    public double getWantedX() {
        return this.wantedX;
    }

    public double getWantedY() {
        return this.wantedY;
    }

    public double getWantedZ() {
        return this.wantedZ;
    }

    public void setWait() {
        this.operation = Operation.WAIT;
    }
}
