package net.minecraft.world.level.block.entity.vault;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultBlockEntity.class */
public class VaultBlockEntity extends BlockEntity {
    private final VaultServerData serverData;
    private final VaultSharedData sharedData;
    private final VaultClientData clientData;
    private VaultConfig config;

    public VaultBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.VAULT, worldPosition, blockState);
        this.serverData = new VaultServerData();
        this.sharedData = new VaultSharedData();
        this.clientData = new VaultClientData();
        this.config = VaultConfig.DEFAULT;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        return (CompoundTag) Util.make(new CompoundTag(), tag -> {
            tag.store(VaultSharedData.TAG_NAME, VaultSharedData.CODEC, registries.createSerializationContext(NbtOps.INSTANCE), this.sharedData);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store(VaultConfig.TAG_NAME, VaultConfig.CODEC, this.config);
        output.store(VaultSharedData.TAG_NAME, VaultSharedData.CODEC, this.sharedData);
        output.store(VaultServerData.TAG_NAME, VaultServerData.CODEC, this.serverData);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        Optional read = input.read(VaultServerData.TAG_NAME, VaultServerData.CODEC);
        VaultServerData vaultServerData = this.serverData;
        Objects.requireNonNull(vaultServerData);
        read.ifPresent(this::set);
        this.config = (VaultConfig) input.read(VaultConfig.TAG_NAME, VaultConfig.CODEC).orElse(VaultConfig.DEFAULT);
        Optional read2 = input.read(VaultSharedData.TAG_NAME, VaultSharedData.CODEC);
        VaultSharedData vaultSharedData = this.sharedData;
        Objects.requireNonNull(vaultSharedData);
        read2.ifPresent(this::set);
    }

    public VaultServerData getServerData() {
        if (this.level == null || this.level.isClientSide()) {
            return null;
        }
        return this.serverData;
    }

    public VaultSharedData getSharedData() {
        return this.sharedData;
    }

    public VaultClientData getClientData() {
        return this.clientData;
    }

    public VaultConfig getConfig() {
        return this.config;
    }

    @VisibleForTesting
    public void setConfig(final VaultConfig config) {
        this.config = config;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultBlockEntity$Server.class */
    public static final class Server {
        private static final int UNLOCKING_DELAY_TICKS = 14;
        private static final int DISPLAY_CYCLE_TICK_RATE = 20;
        private static final int INSERT_FAIL_SOUND_BUFFER_TICKS = 15;

        public static void tick(final ServerLevel serverLevel, final BlockPos pos, final BlockState blockState, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData) {
            VaultState currentState = (VaultState) blockState.getValue(VaultBlock.STATE);
            if (shouldCycleDisplayItem(serverLevel.getGameTime(), currentState)) {
                cycleDisplayItemFromLootTable(serverLevel, currentState, config, sharedData, pos);
            }
            BlockState nextBlockState = blockState;
            if (serverLevel.getGameTime() >= serverData.stateUpdatingResumesAt()) {
                nextBlockState = nextBlockState.setValue(VaultBlock.STATE, currentState.tickAndGetNext(serverLevel, pos, config, serverData, sharedData));
                if (blockState != nextBlockState) {
                    setVaultState(serverLevel, pos, blockState, nextBlockState, config, sharedData);
                }
            }
            if (serverData.isDirty || sharedData.isDirty) {
                VaultBlockEntity.setChanged(serverLevel, pos, blockState);
                if (sharedData.isDirty) {
                    serverLevel.sendBlockUpdated(pos, blockState, nextBlockState, 2);
                }
                serverData.isDirty = false;
                sharedData.isDirty = false;
            }
        }

        public static void tryInsertKey(final ServerLevel serverLevel, final BlockPos pos, final BlockState blockState, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final Player player, final ItemStack stackToInsert) {
            VaultState vaultState = (VaultState) blockState.getValue(VaultBlock.STATE);
            if (!canEjectReward(config, vaultState)) {
                return;
            }
            if (!isValidToInsert(config, stackToInsert)) {
                playInsertFailSound(serverLevel, serverData, pos, SoundEvents.VAULT_INSERT_ITEM_FAIL);
            } else if (serverData.hasRewardedPlayer(player)) {
                playInsertFailSound(serverLevel, serverData, pos, SoundEvents.VAULT_REJECT_REWARDED_PLAYER);
            } else {
                List<ItemStack> itemsToEject = resolveItemsToEject(serverLevel, config, pos, player, stackToInsert);
                if (itemsToEject.isEmpty()) {
                    return;
                }
                player.awardStat(Stats.ITEM_USED.get(stackToInsert.getItem()));
                stackToInsert.consume(config.keyItem().getCount(), player);
                unlock(serverLevel, blockState, pos, config, serverData, sharedData, itemsToEject);
                serverData.addToRewardedPlayers(player);
                sharedData.updateConnectedPlayersWithinRange(serverLevel, pos, serverData, config, config.deactivationRange());
            }
        }

        private static void setVaultState(final ServerLevel serverLevel, final BlockPos pos, final BlockState currentBlockState, final BlockState newBlockState, final VaultConfig config, final VaultSharedData sharedData) {
            VaultState currentVaultState = (VaultState) currentBlockState.getValue(VaultBlock.STATE);
            VaultState newVaultState = (VaultState) newBlockState.getValue(VaultBlock.STATE);
            serverLevel.setBlockAndUpdate(pos, newBlockState);
            currentVaultState.onTransition(serverLevel, pos, newVaultState, config, sharedData, ((Boolean) newBlockState.getValue(VaultBlock.OMINOUS)).booleanValue());
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static void cycleDisplayItemFromLootTable(final ServerLevel serverLevel, final VaultState vaultState, final VaultConfig config, final VaultSharedData sharedData, final BlockPos pos) {
            if (!canEjectReward(config, vaultState)) {
                sharedData.setDisplayItem(ItemStack.EMPTY);
                return;
            }
            ItemStack displayItem = getRandomDisplayItemFromLootTable(serverLevel, pos, config.overrideLootTableToDisplay().orElse(config.lootTable()));
            sharedData.setDisplayItem(displayItem);
        }

        private static ItemStack getRandomDisplayItemFromLootTable(final ServerLevel serverLevel, final BlockPos pos, final ResourceKey<LootTable> lootTableId) {
            LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(lootTableId);
            LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).create(LootContextParamSets.VAULT);
            ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(params, serverLevel.getRandom());
            if (randomItems.isEmpty()) {
                return ItemStack.EMPTY;
            }
            return (ItemStack) Util.getRandom((List<Object>) randomItems, serverLevel.getRandom());
        }

        private static void unlock(final ServerLevel serverLevel, final BlockState blockState, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final List<ItemStack> itemsToEject) {
            serverData.setItemsToEject(itemsToEject);
            sharedData.setDisplayItem(serverData.getNextItemToEject());
            serverData.pauseStateUpdatingUntil(serverLevel.getGameTime() + 14);
            setVaultState(serverLevel, pos, blockState, blockState.setValue(VaultBlock.STATE, VaultState.UNLOCKING), config, sharedData);
        }

        private static List<ItemStack> resolveItemsToEject(final ServerLevel serverLevel, final VaultConfig config, final BlockPos pos, final Player player, final ItemInstance insertedStack) {
            LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(config.lootTable());
            LootParams params = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.TOOL, insertedStack).create(LootContextParamSets.VAULT);
            return lootTable.getRandomItems(params);
        }

        private static boolean canEjectReward(final VaultConfig config, final VaultState vaultState) {
            return (config.keyItem().isEmpty() || vaultState == VaultState.INACTIVE) ? false : true;
        }

        private static boolean isValidToInsert(final VaultConfig config, final ItemStack stackToInsert) {
            return ItemStack.isSameItemSameComponents(stackToInsert, config.keyItem()) && stackToInsert.getCount() >= config.keyItem().getCount();
        }

        private static boolean shouldCycleDisplayItem(final long gameTime, final VaultState vaultState) {
            return gameTime % 20 == 0 && vaultState == VaultState.ACTIVE;
        }

        private static void playInsertFailSound(final ServerLevel serverLevel, final VaultServerData serverData, final BlockPos pos, final SoundEvent sound) {
            if (serverLevel.getGameTime() >= serverData.getLastInsertFailTimestamp() + 15) {
                serverLevel.playSound((Entity) null, pos, sound, SoundSource.BLOCKS);
                serverData.setLastInsertFailTimestamp(serverLevel.getGameTime());
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultBlockEntity$Client.class */
    public static final class Client {
        private static final int PARTICLE_TICK_RATE = 20;
        private static final float IDLE_PARTICLE_CHANCE = 0.5f;
        private static final float AMBIENT_SOUND_CHANCE = 0.02f;
        private static final int ACTIVATION_PARTICLE_COUNT = 20;
        private static final int DEACTIVATION_PARTICLE_COUNT = 20;

        public static void tick(final Level clientLevel, final BlockPos pos, final BlockState blockState, final VaultClientData clientData, final VaultSharedData sharedData) {
            clientData.updateDisplayItemSpin();
            if (clientLevel.getGameTime() % 20 == 0) {
                emitConnectionParticlesForNearbyPlayers(clientLevel, pos, blockState, sharedData);
            }
            emitIdleParticles(clientLevel, pos, sharedData, ((Boolean) blockState.getValue(VaultBlock.OMINOUS)).booleanValue() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME);
            playIdleSounds(clientLevel, pos, sharedData);
        }

        public static void emitActivationParticles(final Level clientLevel, final BlockPos pos, final BlockState blockState, final VaultSharedData sharedData, final ParticleOptions flameParticle) {
            emitConnectionParticlesForNearbyPlayers(clientLevel, pos, blockState, sharedData);
            RandomSource random = clientLevel.getRandom();
            for (int i = 0; i < 20; i++) {
                Vec3 particlePos = randomPosInsideCage(pos, random);
                clientLevel.addParticle(ParticleTypes.SMOKE, particlePos.x(), particlePos.y(), particlePos.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                clientLevel.addParticle(flameParticle, particlePos.x(), particlePos.y(), particlePos.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }

        public static void emitDeactivationParticles(final Level clientLevel, final BlockPos pos, final ParticleOptions flameParticle) {
            RandomSource random = clientLevel.getRandom();
            for (int i = 0; i < 20; i++) {
                Vec3 particlePos = randomPosCenterOfCage(pos, random);
                Vec3 dir = new Vec3(random.nextGaussian() * 0.02d, random.nextGaussian() * 0.02d, random.nextGaussian() * 0.02d);
                clientLevel.addParticle(flameParticle, particlePos.x(), particlePos.y(), particlePos.z(), dir.x(), dir.y(), dir.z());
            }
        }

        private static void emitIdleParticles(final Level clientLevel, final BlockPos pos, final VaultSharedData sharedData, final ParticleOptions flameParticle) {
            RandomSource random = clientLevel.getRandom();
            if (random.nextFloat() <= 0.5f) {
                Vec3 particlePos = randomPosInsideCage(pos, random);
                clientLevel.addParticle(ParticleTypes.SMOKE, particlePos.x(), particlePos.y(), particlePos.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                if (shouldDisplayActiveEffects(sharedData)) {
                    clientLevel.addParticle(flameParticle, particlePos.x(), particlePos.y(), particlePos.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
        }

        private static void emitConnectionParticlesForPlayer(final Level level, final Vec3 flyTowards, final Player player) {
            RandomSource random = level.getRandom();
            Vec3 direction = flyTowards.vectorTo(player.position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, player.getBbHeight() / 2.0f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            int particleCount = Mth.nextInt(random, 2, 5);
            for (int i = 0; i < particleCount; i++) {
                Vec3 randomDirection = direction.offsetRandom(random, 1.0f);
                level.addParticle(ParticleTypes.VAULT_CONNECTION, flyTowards.x(), flyTowards.y(), flyTowards.z(), randomDirection.x(), randomDirection.y(), randomDirection.z());
            }
        }

        private static void emitConnectionParticlesForNearbyPlayers(final Level level, final BlockPos pos, final BlockState blockState, final VaultSharedData sharedData) {
            Set<UUID> connectedPlayers = sharedData.getConnectedPlayers();
            if (connectedPlayers.isEmpty()) {
                return;
            }
            Vec3 keyholePos = keyholePos(pos, (Direction) blockState.getValue(VaultBlock.FACING));
            for (UUID uuid : connectedPlayers) {
                Player player = level.getPlayerByUUID(uuid);
                if (player != null && isWithinConnectionRange(pos, sharedData, player)) {
                    emitConnectionParticlesForPlayer(level, keyholePos, player);
                }
            }
        }

        private static boolean isWithinConnectionRange(final BlockPos vaultPos, final VaultSharedData sharedData, final Player player) {
            return player.blockPosition().distSqr(vaultPos) <= Mth.square(sharedData.connectedParticlesRange());
        }

        private static void playIdleSounds(final Level clientLevel, final BlockPos pos, final VaultSharedData sharedData) {
            if (!shouldDisplayActiveEffects(sharedData)) {
                return;
            }
            RandomSource random = clientLevel.getRandom();
            if (random.nextFloat() <= 0.02f) {
                clientLevel.playLocalSound(pos, SoundEvents.VAULT_AMBIENT, SoundSource.BLOCKS, (random.nextFloat() * 0.25f) + 0.75f, random.nextFloat() + 0.5f, false);
            }
        }

        public static boolean shouldDisplayActiveEffects(final VaultSharedData sharedData) {
            return sharedData.hasDisplayItem();
        }

        private static Vec3 randomPosCenterOfCage(final BlockPos blockPos, final RandomSource random) {
            return Vec3.atLowerCornerOf(blockPos).add(Mth.nextDouble(random, 0.4d, 0.6d), Mth.nextDouble(random, 0.4d, 0.6d), Mth.nextDouble(random, 0.4d, 0.6d));
        }

        private static Vec3 randomPosInsideCage(final BlockPos blockPos, final RandomSource random) {
            return Vec3.atLowerCornerOf(blockPos).add(Mth.nextDouble(random, 0.1d, 0.9d), Mth.nextDouble(random, 0.25d, 0.75d), Mth.nextDouble(random, 0.1d, 0.9d));
        }

        private static Vec3 keyholePos(final BlockPos blockPos, final Direction blockFacing) {
            return Vec3.atBottomCenterOf(blockPos).add(blockFacing.getStepX() * 0.5d, 1.75d, blockFacing.getStepZ() * 0.5d);
        }
    }
}
