package net.minecraft.world.level.block.entity.vault;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultState.class */
public enum VaultState implements StringRepresentable {
    INACTIVE("inactive", LightLevel.HALF_LIT) { // from class: net.minecraft.world.level.block.entity.vault.VaultState.1
        @Override // net.minecraft.world.level.block.entity.vault.VaultState
        protected void onEnter(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            sharedData.setDisplayItem(ItemStack.EMPTY);
            serverLevel.levelEvent(LevelEvent.ANIMATION_VAULT_DEACTIVATE, pos, isOminous ? 1 : 0);
        }
    },
    ACTIVE("active", LightLevel.LIT) { // from class: net.minecraft.world.level.block.entity.vault.VaultState.2
        @Override // net.minecraft.world.level.block.entity.vault.VaultState
        protected void onEnter(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            if (!sharedData.hasDisplayItem()) {
                VaultBlockEntity.Server.cycleDisplayItemFromLootTable(serverLevel, this, config, sharedData, pos);
            }
            serverLevel.levelEvent(LevelEvent.ANIMATION_VAULT_ACTIVATE, pos, isOminous ? 1 : 0);
        }
    },
    UNLOCKING("unlocking", LightLevel.LIT) { // from class: net.minecraft.world.level.block.entity.vault.VaultState.3
        @Override // net.minecraft.world.level.block.entity.vault.VaultState
        protected void onEnter(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            serverLevel.playSound((Entity) null, pos, SoundEvents.VAULT_INSERT_ITEM, SoundSource.BLOCKS);
        }
    },
    EJECTING("ejecting", LightLevel.LIT) { // from class: net.minecraft.world.level.block.entity.vault.VaultState.4
        @Override // net.minecraft.world.level.block.entity.vault.VaultState
        protected void onEnter(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            serverLevel.playSound((Entity) null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS);
        }

        @Override // net.minecraft.world.level.block.entity.vault.VaultState
        protected void onExit(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData) {
            serverLevel.playSound((Entity) null, pos, SoundEvents.VAULT_CLOSE_SHUTTER, SoundSource.BLOCKS);
        }
    };
    
    private static final int UPDATE_CONNECTED_PLAYERS_TICK_RATE = 20;
    private static final int DELAY_BETWEEN_EJECTIONS_TICKS = 20;
    private static final int DELAY_AFTER_LAST_EJECTION_TICKS = 20;
    private static final int DELAY_BEFORE_FIRST_EJECTION_TICKS = 20;
    private final String stateName;
    private final LightLevel lightLevel;

    VaultState(final String stateName, final LightLevel lightLevel) {
        this.stateName = stateName;
        this.lightLevel = lightLevel;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.stateName;
    }

    public int lightLevel() {
        return this.lightLevel.value;
    }

    public VaultState tickAndGetNext(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData) {
        switch (ordinal()) {
            case 0:
                return updateStateForConnectedPlayers(serverLevel, pos, config, serverData, sharedData, config.activationRange());
            case 1:
                return updateStateForConnectedPlayers(serverLevel, pos, config, serverData, sharedData, config.deactivationRange());
            case 2:
                serverData.pauseStateUpdatingUntil(serverLevel.getGameTime() + 20);
                return EJECTING;
            case 3:
                if (serverData.getItemsToEject().isEmpty()) {
                    serverData.markEjectionFinished();
                    return updateStateForConnectedPlayers(serverLevel, pos, config, serverData, sharedData, config.deactivationRange());
                }
                float ejectionSoundProgress = serverData.ejectionProgress();
                ejectResultItem(serverLevel, pos, serverData.popNextItemToEject(), ejectionSoundProgress);
                sharedData.setDisplayItem(serverData.getNextItemToEject());
                boolean isLastEjection = serverData.getItemsToEject().isEmpty();
                int ejectionDelay = isLastEjection ? 20 : 20;
                serverData.pauseStateUpdatingUntil(serverLevel.getGameTime() + ejectionDelay);
                return EJECTING;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    private static VaultState updateStateForConnectedPlayers(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final double activationRange) {
        sharedData.updateConnectedPlayersWithinRange(serverLevel, pos, serverData, config, activationRange);
        serverData.pauseStateUpdatingUntil(serverLevel.getGameTime() + 20);
        return sharedData.hasConnectedPlayers() ? ACTIVE : INACTIVE;
    }

    public void onTransition(final ServerLevel serverLevel, final BlockPos pos, final VaultState to, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
        onExit(serverLevel, pos, config, sharedData);
        to.onEnter(serverLevel, pos, config, sharedData, isOminous);
    }

    protected void onEnter(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
    }

    protected void onExit(final ServerLevel serverLevel, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData) {
    }

    private static void ejectResultItem(final ServerLevel serverLevel, final BlockPos pos, final ItemStack itemToEject, final float ejectionSoundProgress) {
        DropItemDispenseBehavior.spawnItem(serverLevel, itemToEject, 2, Direction.UP, Vec3.atBottomCenterOf(pos).relative(Direction.UP, 1.2d));
        serverLevel.levelEvent(LevelEvent.ANIMATION_VAULT_EJECT_ITEM, pos, 0);
        serverLevel.playSound((Entity) null, pos, SoundEvents.VAULT_EJECT_ITEM, SoundSource.BLOCKS, 1.0f, 0.8f + (0.4f * ejectionSoundProgress));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultState$LightLevel.class */
    public enum LightLevel {
        HALF_LIT(6),
        LIT(12);
        
        private final int value;

        LightLevel(final int value) {
            this.value = value;
        }
    }
}
