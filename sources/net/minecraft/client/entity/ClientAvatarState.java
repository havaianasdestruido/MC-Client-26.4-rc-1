package net.minecraft.client.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/entity/ClientAvatarState.class */
public class ClientAvatarState {
    private Vec3 deltaMovementOnPreviousTick = Vec3.ZERO;
    private float walkDist;
    private float walkDistO;
    private double xCloak;
    private double yCloak;
    private double zCloak;
    private double xCloakO;
    private double yCloakO;
    private double zCloakO;
    private float bob;
    private float bobO;

    public void tick(final Vec3 position, final Vec3 deltaMovement) {
        this.walkDistO = this.walkDist;
        this.deltaMovementOnPreviousTick = deltaMovement;
        moveCloak(position);
    }

    public void addWalkDistance(final float added) {
        this.walkDist += added;
    }

    public Vec3 deltaMovementOnPreviousTick() {
        return this.deltaMovementOnPreviousTick;
    }

    private void moveCloak(final Vec3 pos) {
        this.xCloakO = this.xCloak;
        this.yCloakO = this.yCloak;
        this.zCloakO = this.zCloak;
        double x = pos.x() - this.xCloak;
        double y = pos.y() - this.yCloak;
        double z = pos.z() - this.zCloak;
        if (x > 10.0d || x < -10.0d) {
            this.xCloak = pos.x();
            this.xCloakO = this.xCloak;
        } else {
            this.xCloak += x * 0.25d;
        }
        if (y > 10.0d || y < -10.0d) {
            this.yCloak = pos.y();
            this.yCloakO = this.yCloak;
        } else {
            this.yCloak += y * 0.25d;
        }
        if (z > 10.0d || z < -10.0d) {
            this.zCloak = pos.z();
            this.zCloakO = this.zCloak;
            return;
        }
        this.zCloak += z * 0.25d;
    }

    public double getInterpolatedCloakX(final float partialTicks) {
        return Mth.lerp(partialTicks, this.xCloakO, this.xCloak);
    }

    public double getInterpolatedCloakY(final float partialTicks) {
        return Mth.lerp(partialTicks, this.yCloakO, this.yCloak);
    }

    public double getInterpolatedCloakZ(final float partialTicks) {
        return Mth.lerp(partialTicks, this.zCloakO, this.zCloak);
    }

    public void updateBob(final float tBob) {
        this.bobO = this.bob;
        this.bob += (tBob - this.bob) * 0.4f;
    }

    public void resetBob() {
        this.bobO = this.bob;
        this.bob = 0.0f;
    }

    public float getInterpolatedBob(final float partialTicks) {
        return Mth.lerp(partialTicks, this.bobO, this.bob);
    }

    public float getBackwardsInterpolatedWalkDistance(final float partialTicks) {
        float wda = this.walkDist - this.walkDistO;
        return -(this.walkDist + (wda * partialTicks));
    }

    public float getInterpolatedWalkDistance(final float partialTicks) {
        return Mth.lerp(partialTicks, this.walkDistO, this.walkDist);
    }
}
