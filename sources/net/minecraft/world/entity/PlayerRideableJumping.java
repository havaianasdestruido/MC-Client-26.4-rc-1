package net.minecraft.world.entity;

/* loaded from: client (1).jar:net/minecraft/world/entity/PlayerRideableJumping.class */
public interface PlayerRideableJumping extends PlayerRideable {
    void onPlayerJump(int jumpAmount);

    boolean canJump();

    void handleStartJump(int jumpScale);

    void handleStopJump();

    default int getJumpCooldown() {
        return 0;
    }

    default float getPlayerJumpPendingScale(final int jumpAmount) {
        if (jumpAmount >= 90) {
            return 1.0f;
        }
        return 0.4f + ((0.4f * jumpAmount) / 90.0f);
    }
}
