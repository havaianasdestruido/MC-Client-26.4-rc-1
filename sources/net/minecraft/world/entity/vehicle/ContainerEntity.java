package net.minecraft.world.entity.vehicle;

import java.util.Iterator;
import java.util.Objects;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/ContainerEntity.class */
public interface ContainerEntity extends Container, MenuProvider {
    Vec3 position();

    AABB getBoundingBox();

    ResourceKey<LootTable> getContainerLootTable();

    void setContainerLootTable(final ResourceKey<LootTable> lootTable);

    long getContainerLootTableSeed();

    void setContainerLootTableSeed(final long lootTableSeed);

    NonNullList<ItemStack> getItemStacks();

    void clearItemStacks();

    Level level();

    boolean isRemoved();

    @Override // net.minecraft.world.Container
    default boolean isEmpty() {
        return isChestVehicleEmpty();
    }

    default void addChestVehicleSaveData(final ValueOutput output) {
        if (getContainerLootTable() != null) {
            output.putString(RandomizableContainer.LOOT_TABLE_TAG, getContainerLootTable().identifier().toString());
            if (getContainerLootTableSeed() != 0) {
                output.putLong(RandomizableContainer.LOOT_TABLE_SEED_TAG, getContainerLootTableSeed());
                return;
            }
            return;
        }
        ContainerHelper.saveAllItems(output, getItemStacks());
    }

    default void readChestVehicleSaveData(final ValueInput input) {
        clearItemStacks();
        ResourceKey<LootTable> lootTable = (ResourceKey) input.read(RandomizableContainer.LOOT_TABLE_TAG, LootTable.KEY_CODEC).orElse(null);
        setContainerLootTable(lootTable);
        setContainerLootTableSeed(input.getLongOr(RandomizableContainer.LOOT_TABLE_SEED_TAG, 0L));
        if (lootTable == null) {
            ContainerHelper.loadAllItems(input, getItemStacks());
        }
    }

    default void chestVehicleDestroyed(final DamageSource source, final ServerLevel level) {
        Entity directEntity = source.getDirectEntity();
        if (directEntity instanceof Player) {
            Player player = (Player) directEntity;
            PiglinAi.angerNearbyPiglins(level, player, true);
        }
    }

    default void chestVehicleRemoved(final Entity entity, final Entity.RemovalReason reason) {
        Level level = entity.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (reason.shouldDestroy() && ((Boolean) serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                Containers.dropContents(serverLevel, entity, this);
            }
        }
    }

    default InteractionResult interactWithContainerVehicle(final Player player) {
        player.openMenu(this);
        return InteractionResult.SUCCESS;
    }

    default void unpackChestVehicleLootTable(final Player player) {
        MinecraftServer server = level().getServer();
        if (getContainerLootTable() != null && server != null) {
            LootTable lootTable = server.reloadableRegistries().getLootTable(getContainerLootTable());
            if (player != null) {
                CriteriaTriggers.GENERATE_LOOT.trigger((ServerPlayer) player, getContainerLootTable());
            }
            setContainerLootTable(null);
            LootParams.Builder builder = new LootParams.Builder((ServerLevel) level()).withParameter(LootContextParams.ORIGIN, position());
            if (player != null) {
                builder.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);
            }
            lootTable.fill(this, builder.create(LootContextParamSets.CHEST), getContainerLootTableSeed());
        }
    }

    default void clearChestVehicleContent() {
        unpackChestVehicleLootTable(null);
        getItemStacks().clear();
    }

    default boolean isChestVehicleEmpty() {
        Iterator<ItemStack> it = getItemStacks().iterator();
        while (it.hasNext()) {
            ItemStack itemStack = it.next();
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    default ItemStack removeChestVehicleItemNoUpdate(final int slot) {
        unpackChestVehicleLootTable(null);
        ItemStack itemStack = getItemStacks().get(slot);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        getItemStacks().set(slot, ItemStack.EMPTY);
        return itemStack;
    }

    default ItemStack getChestVehicleItem(final int slot) {
        unpackChestVehicleLootTable(null);
        return getItemStacks().get(slot);
    }

    default ItemStack removeChestVehicleItem(final int slot, final int count) {
        unpackChestVehicleLootTable(null);
        return ContainerHelper.removeItem(getItemStacks(), slot, count);
    }

    default void setChestVehicleItem(final int slot, final ItemStack itemStack) {
        unpackChestVehicleLootTable(null);
        getItemStacks().set(slot, itemStack);
        itemStack.limitSize(getMaxStackSize(itemStack));
    }

    default SlotAccess getChestVehicleSlot(final int slot) {
        if (slot >= 0 && slot < getContainerSize()) {
            return new SlotAccess(this) { // from class: net.minecraft.world.entity.vehicle.ContainerEntity.1
                final /* synthetic */ ContainerEntity this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public ItemStack get() {
                    return this.this$0.getChestVehicleItem(slot);
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public boolean set(final ItemStack itemStack) {
                    this.this$0.setChestVehicleItem(slot, itemStack);
                    return true;
                }
            };
        }
        return null;
    }

    default boolean isChestVehicleStillValid(final Player player) {
        return !isRemoved() && player.isWithinEntityInteractionRange(getBoundingBox(), 4.0d);
    }
}
