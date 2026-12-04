package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/MinecartHopper.class */
public class MinecartHopper extends AbstractMinecartContainer implements Hopper {
    private static final boolean DEFAULT_ENABLED = true;
    private boolean enabled;
    private boolean consumedItemThisFrame;

    public MinecartHopper(final EntityType<? extends MinecartHopper> type, final Level level) {
        super(type, level);
        this.enabled = true;
        this.consumedItemThisFrame = false;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.HOPPER.defaultBlockState();
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public int getDefaultDisplayOffset() {
        return 1;
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return 5;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public void activateMinecart(final ServerLevel level, final int xt, final int yt, final int zt, final boolean state) {
        boolean newEnabled = !state;
        if (newEnabled != isEnabled()) {
            setEnabled(newEnabled);
        }
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelX() {
        return getX();
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelY() {
        return getY() + 0.5d;
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public double getLevelZ() {
        return getZ();
    }

    @Override // net.minecraft.world.level.block.entity.Hopper
    public boolean isGridAligned() {
        return false;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void tick() {
        this.consumedItemThisFrame = false;
        super.tick();
        tryConsumeItems();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public double makeStepAlongTrack(final BlockPos pos, final RailShape shape, final double movementLeft) {
        double left = super.makeStepAlongTrack(pos, shape, movementLeft);
        tryConsumeItems();
        return left;
    }

    private void tryConsumeItems() {
        if (!level().isClientSide() && isAlive() && isEnabled() && !this.consumedItemThisFrame && suckInItems()) {
            this.consumedItemThisFrame = true;
            setChanged();
        }
    }

    public boolean suckInItems() {
        if (HopperBlockEntity.suckInItems(level(), this)) {
            return true;
        }
        List<ItemEntity> entities = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(0.25d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.25d), EntitySelector.ENTITY_STILL_ALIVE);
        for (ItemEntity entity : entities) {
            if (HopperBlockEntity.addItem(this, entity)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    protected Item getDropItem() {
        return Items.HOPPER_MINECART;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.HOPPER_MINECART);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer, net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Enabled", this.enabled);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer, net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.enabled = input.getBooleanOr("Enabled", true);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        return new HopperMenu(containerId, inventory, this);
    }
}
