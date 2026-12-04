package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartFurnace.class */
public class MinecartFurnace extends AbstractMinecart {
    private static final int FUEL_TICKS_PER_ITEM = 3600;
    private static final int MAX_FUEL_TICKS = 32000;
    private static final short DEFAULT_FUEL = 0;
    private int fuel;
    public Vec3 push;
    private static final EntityDataAccessor<Boolean> DATA_ID_FUEL = SynchedEntityData.defineId(MinecartFurnace.class, EntityDataSerializers.BOOLEAN);
    private static final Vec3 DEFAULT_PUSH = Vec3.ZERO;

    public MinecartFurnace(final EntityType<? extends MinecartFurnace> type, final Level level) {
        super(type, level);
        this.fuel = 0;
        this.push = DEFAULT_PUSH;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public boolean isFurnace() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.vehicle.VehicleEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_FUEL, false);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (this.fuel > 0) {
                this.fuel--;
            }
            if (this.fuel <= 0) {
                this.push = Vec3.ZERO;
            }
            setHasFuel(this.fuel > 0);
        }
        if (hasFuel() && this.random.nextInt(4) == 0) {
            level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.8d, getZ(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public double getMaxSpeed(final ServerLevel level) {
        return isInWater() ? super.getMaxSpeed(level) * 0.75d : super.getMaxSpeed(level) * 0.5d;
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.FURNACE_MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.FURNACE_MINECART);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public Vec3 applyNaturalSlowdown(final Vec3 deltaMovement) {
        Vec3 newDeltaMovement;
        if (this.push.lengthSqr() > 1.0E-7d) {
            this.push = calculateNewPushAlong(deltaMovement);
            newDeltaMovement = deltaMovement.multiply(0.8d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.8d).add(this.push);
            if (isInWater()) {
                newDeltaMovement = newDeltaMovement.scale(0.1d);
            }
        } else {
            newDeltaMovement = deltaMovement.multiply(0.98d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.98d);
        }
        return super.applyNaturalSlowdown(newDeltaMovement);
    }

    private Vec3 calculateNewPushAlong(final Vec3 deltaMovement) {
        if (this.push.horizontalDistanceSqr() > 1.0E-4d && deltaMovement.horizontalDistanceSqr() > 0.001d) {
            return this.push.projectedOn(deltaMovement).normalize().scale(this.push.length());
        }
        return this.push;
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (addFuel(player.position(), itemStack)) {
            itemStack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    public boolean addFuel(final Vec3 interactingPos, final ItemStack itemStack) {
        if (itemStack.is((TagKey) ItemTags.FURNACE_MINECART_FUEL) && this.fuel + FUEL_TICKS_PER_ITEM <= MAX_FUEL_TICKS) {
            this.fuel += FUEL_TICKS_PER_ITEM;
            if (this.fuel > 0) {
                this.push = position().subtract(interactingPos).horizontal();
                return true;
            }
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putDouble("PushX", this.push.x);
        output.putDouble("PushZ", this.push.z);
        output.putShort("Fuel", (short) this.fuel);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        double xPush = input.getDoubleOr("PushX", DEFAULT_PUSH.x);
        double zPush = input.getDoubleOr("PushZ", DEFAULT_PUSH.z);
        this.push = new Vec3(xPush, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, zPush);
        this.fuel = input.getShortOr("Fuel", (short) 0);
    }

    protected boolean hasFuel() {
        return ((Boolean) this.entityData.get(DATA_ID_FUEL)).booleanValue();
    }

    protected void setHasFuel(final boolean fuel) {
        this.entityData.set(DATA_ID_FUEL, Boolean.valueOf(fuel));
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH).setValue(FurnaceBlock.LIT, Boolean.valueOf(hasFuel()));
    }
}
