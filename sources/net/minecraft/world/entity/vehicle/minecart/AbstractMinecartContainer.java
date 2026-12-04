package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/AbstractMinecartContainer.class */
public abstract class AbstractMinecartContainer extends AbstractMinecart implements ContainerEntity {
    private NonNullList<ItemStack> itemStacks;
    private ResourceKey<LootTable> lootTable;
    private long lootTableSeed;

    protected abstract AbstractContainerMenu createMenu(final int containerId, final Inventory inventory);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractMinecartContainer(final EntityType<?> type, final Level level) {
        super(type, level);
        this.itemStacks = NonNullList.withSize(36, ItemStack.EMPTY);
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    public void destroy(final ServerLevel level, final DamageSource source) {
        super.destroy(level, source);
        chestVehicleDestroyed(source, level);
    }

    @Override // net.minecraft.world.Container
    public ItemStack getItem(final int slot) {
        return getChestVehicleItem(slot);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItem(final int slot, final int count) {
        return removeChestVehicleItem(slot, count);
    }

    @Override // net.minecraft.world.Container
    public ItemStack removeItemNoUpdate(final int slot) {
        return removeChestVehicleItemNoUpdate(slot);
    }

    @Override // net.minecraft.world.Container
    public void setItem(final int slot, final ItemStack itemStack) {
        setChestVehicleItem(slot, itemStack);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        return getChestVehicleSlot(slot);
    }

    @Override // net.minecraft.world.Container
    public void setChanged() {
    }

    @Override // net.minecraft.world.Container
    public boolean stillValid(final Player player) {
        return isChestVehicleStillValid(player);
    }

    @Override // net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        chestVehicleRemoved(this, reason);
        super.remove(reason);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        addChestVehicleSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        readChestVehicleSaveData(input);
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        return interactWithContainerVehicle(player);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
    public Vec3 applyNaturalSlowdown(final Vec3 deltaMovement) {
        float keep = 0.98f;
        if (this.lootTable == null) {
            int emptiness = 15 - AbstractContainerMenu.getRedstoneSignalFromContainer(this);
            keep = 0.98f + (emptiness * 0.001f);
        }
        if (isInWater()) {
            keep *= 0.95f;
        }
        return deltaMovement.multiply(keep, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, keep);
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        clearChestVehicleContent();
    }

    public void setLootTable(final ResourceKey<LootTable> lootTable, final long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
    }

    @Override // net.minecraft.world.inventory.MenuConstructor
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
        if (this.lootTable == null || !player.isSpectator()) {
            unpackChestVehicleLootTable(inventory.player);
            return createMenu(containerId, inventory);
        }
        return null;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public ResourceKey<LootTable> getContainerLootTable() {
        return this.lootTable;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public void setContainerLootTable(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public long getContainerLootTableSeed() {
        return this.lootTableSeed;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public void setContainerLootTableSeed(final long lootTableSeed) {
        this.lootTableSeed = lootTableSeed;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public NonNullList<ItemStack> getItemStacks() {
        return this.itemStacks;
    }

    @Override // net.minecraft.world.entity.vehicle.ContainerEntity
    public void clearItemStacks() {
        this.itemStacks = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
    }
}
