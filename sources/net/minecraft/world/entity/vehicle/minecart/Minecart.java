package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/Minecart.class */
public class Minecart extends AbstractMinecart {
    private float rotationOffset;
    private float playerRotationOffset;

    public Minecart(final EntityType<?> type, final Level level) {
        super(type, level);
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        if (!player.isSecondaryUseActive() && !isVehicle()) {
            this.playerRotationOffset = this.rotationOffset;
            if (!level().isClientSide() && player.startRiding(this)) {
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.MINECART);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public void activateMinecart(final ServerLevel level, final int xt, final int yt, final int zt, final boolean state) {
        if (state) {
            if (isVehicle()) {
                ejectPassengers();
            }
            if (getHurtTime() == 0) {
                setHurtDir(-getHurtDir());
                setHurtTime(10);
                setDamage(50.0f);
                markHurt();
            }
        }
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public boolean isRideable() {
        return true;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void tick() {
        double lastKnownYRot = getYRot();
        Vec3 lastKnownPos = position();
        super.tick();
        double tickDiff = (getYRot() - lastKnownYRot) % 360.0d;
        if (level().isClientSide() && lastKnownPos.distanceTo(position()) > 0.01d) {
            this.rotationOffset += (float) tickDiff;
            this.rotationOffset %= 360.0f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void positionRider(final Entity passenger, final Entity.MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        if (level().isClientSide() && (passenger instanceof Player)) {
            Player player = (Player) passenger;
            if (player.shouldRotateWithMinecart() && useExperimentalMovement(level())) {
                float yRot = (float) Mth.rotLerp(0.5d, this.playerRotationOffset, this.rotationOffset);
                player.setYRot(player.getYRot() - (yRot - this.playerRotationOffset));
                this.playerRotationOffset = yRot;
            }
        }
    }
}
