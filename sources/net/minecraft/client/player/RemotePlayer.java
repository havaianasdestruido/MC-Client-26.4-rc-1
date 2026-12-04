package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/player/RemotePlayer.class */
public class RemotePlayer extends AbstractClientPlayer {
    private Vec3 lerpDeltaMovement;
    private int lerpDeltaMovementSteps;

    public RemotePlayer(final ClientLevel level, final GameProfile gameProfile) {
        super(level, gameProfile);
        this.lerpDeltaMovement = Vec3.ZERO;
        this.noPhysics = true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = getBoundingBox().getSize() * 10.0d;
        if (Double.isNaN(size)) {
            size = 1.0d;
        }
        double size2 = size * 64.0d * getViewScale();
        return distance < size2 * size2;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        return true;
    }

    @Override // net.minecraft.client.player.AbstractClientPlayer, net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        calculateEntityAnimation(false);
    }

    @Override // net.minecraft.client.player.AbstractClientPlayer, net.minecraft.world.entity.player.Player, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        if (this.lerpHeadSteps > 0) {
            lerpHeadRotationStep(this.lerpHeadSteps, this.lerpYHeadRot);
            this.lerpHeadSteps--;
        }
        if (this.lerpDeltaMovementSteps > 0) {
            addDeltaMovement(new Vec3((this.lerpDeltaMovement.x - getDeltaMovement().x) / this.lerpDeltaMovementSteps, (this.lerpDeltaMovement.y - getDeltaMovement().y) / this.lerpDeltaMovementSteps, (this.lerpDeltaMovement.z - getDeltaMovement().z) / this.lerpDeltaMovementSteps));
            this.lerpDeltaMovementSteps--;
        }
        updateBob();
        Zone ignored = Profiler.get().zone("push");
        try {
            pushEntities();
            if (ignored != null) {
                ignored.close();
            }
        } catch (Throwable th) {
            if (ignored != null) {
                try {
                    ignored.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void lerpMotion(final Vec3 movement) {
        this.lerpDeltaMovement = movement;
        this.lerpDeltaMovementSteps = 3;
    }

    @Override // net.minecraft.world.entity.player.Player
    protected void updatePlayerPose() {
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setOldPosAndRot();
    }
}
