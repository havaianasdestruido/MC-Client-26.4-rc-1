package net.minecraft.world.entity;

import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/world/entity/WalkAnimationState.class */
public class WalkAnimationState {
    private float speedOld;
    private float speed;
    private float position;
    private float positionScale = 1.0f;

    public void setSpeed(final float speed) {
        this.speed = speed;
    }

    public void update(final float targetSpeed, final float factor, final float positionScale) {
        this.speedOld = this.speed;
        this.speed += (targetSpeed - this.speed) * factor;
        this.position += this.speed;
        this.positionScale = positionScale;
    }

    public void stop() {
        this.speedOld = 0.0f;
        this.speed = 0.0f;
        this.position = 0.0f;
    }

    public float speed() {
        return this.speed;
    }

    public float speed(final float partialTicks) {
        return Math.min(Mth.lerp(partialTicks, this.speedOld, this.speed), 1.0f);
    }

    public float position() {
        return this.position * this.positionScale;
    }

    public float position(final float partialTicks) {
        return (this.position - (this.speed * (1.0f - partialTicks))) * this.positionScale;
    }

    public boolean isMoving() {
        return this.speed > 1.0E-5f;
    }
}
