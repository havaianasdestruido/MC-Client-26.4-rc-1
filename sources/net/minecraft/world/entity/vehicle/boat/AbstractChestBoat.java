package net.minecraft.world.entity.vehicle.boat;

import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/boat/AbstractChestBoat.class */
public abstract class AbstractChestBoat extends AbstractBoat implements HasCustomInventoryScreen, ContainerEntity {
    private static final int CONTAINER_SIZE = 27;
    private NonNullList<ItemStack> itemStacks;
    private ResourceKey<LootTable> lootTable;
    private long lootTableSeed;

    public AbstractChestBoat(final EntityType<? extends AbstractChestBoat> type, final Level level, final Supplier<Item> dropItem) {
        super(type, level, dropItem);
        this.itemStacks = NonNullList.withSize(27, ItemStack.EMPTY);
    }

    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat
    protected float getSinglePassengerXOffset() {
        return 0.15f;
    }

    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat
    protected int getMaxPassengers() {
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        addChestVehicleSaveData(output);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        readChestVehicleSaveData(input);
    }

    @Override // net.minecraft.world.entity.vehicle.VehicleEntity
    public void destroy(final ServerLevel level, final DamageSource source) {
        destroy(level, getDropItem());
        chestVehicleDestroyed(source, level);
    }

    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat, net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        chestVehicleRemoved(this, reason);
        super.remove(reason);
    }

    @Override // net.minecraft.world.entity.vehicle.boat.AbstractBoat, net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        InteractionResult superInteraction = super.interact(player, hand, location);
        if (superInteraction != InteractionResult.PASS) {
            return superInteraction;
        }
        if (!canAddPassenger(player) || player.isSecondaryUseActive()) {
            InteractionResult result = interactWithContainerVehicle(player);
            if (result.consumesAction()) {
                Level level = player.level();
                if (level instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    gameEvent(GameEvent.CONTAINER_OPEN, player);
                    PiglinAi.angerNearbyPiglins(serverLevel, player, true);
                }
            }
            return result;
        }
        return InteractionResult.PASS;
    }

    @Override // net.minecraft.world.entity.HasCustomInventoryScreen
    public void openCustomInventoryScreen(final Player player) {
        player.openMenu(this);
        Level level = player.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            gameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinAi.angerNearbyPiglins(level2, player, true);
        }
    }

    @Override // net.minecraft.world.Clearable
    public void clearContent() {
        clearChestVehicleContent();
    }

    @Override // net.minecraft.world.Container
    public int getContainerSize() {
        return 27;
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

    @Override // net.minecraft.world.inventory.MenuConstructor
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
        if (this.lootTable == null || !player.isSpectator()) {
            unpackLootTable(inventory.player);
            return ChestMenu.threeRows(containerId, inventory, this);
        }
        return null;
    }

    public void unpackLootTable(final Player player) {
        unpackChestVehicleLootTable(player);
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

    @Override // net.minecraft.world.Container
    public void stopOpen(final ContainerUser containerUser) {
        level().gameEvent(GameEvent.CONTAINER_CLOSE, position(), GameEvent.Context.of(containerUser.getLivingEntity()));
    }
}
