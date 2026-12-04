package net.minecraft.world.level.block.entity;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/SpawnerBlockEntity.class */
public class SpawnerBlockEntity extends BlockEntity implements Spawner {
    private final BaseSpawner spawner;

    public SpawnerBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        super(BlockEntityTypes.MOB_SPAWNER, worldPosition, blockState);
        this.spawner = new BaseSpawner(this) { // from class: net.minecraft.world.level.block.entity.SpawnerBlockEntity.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.world.level.BaseSpawner
            public void broadcastEvent(final Level level, final BlockPos pos, final int id) {
                level.blockEvent(pos, Blocks.SPAWNER, id, 0);
            }

            @Override // net.minecraft.world.level.BaseSpawner
            public void setNextSpawnData(final Level level, final BlockPos pos, final SpawnData nextSpawnData) {
                super.setNextSpawnData(level, pos, nextSpawnData);
                if (level != null) {
                    BlockState state = level.getBlockState(pos);
                    level.sendBlockUpdated(pos, state, state, 260);
                }
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.spawner.load(this.level, this.worldPosition, input);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.spawner.save(output);
    }

    public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final SpawnerBlockEntity entity) {
        entity.spawner.clientTick(level, pos);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SpawnerBlockEntity entity) {
        entity.spawner.serverTick((ServerLevel) level, pos);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
        CompoundTag tag = saveCustomOnly(registries);
        tag.remove("SpawnPotentials");
        return tag;
    }

    @Override // net.minecraft.world.level.block.entity.BlockEntity
    public boolean triggerEvent(final int b0, final int b1) {
        if (this.spawner.onEventTriggered(this.level, b0)) {
            return true;
        }
        return super.triggerEvent(b0, b1);
    }

    @Override // net.minecraft.world.level.Spawner
    public void setEntityId(final EntityType<?> type, final RandomSource random) {
        this.spawner.setEntityId(type, this.level, random, this.worldPosition);
        setChanged();
    }

    @Override // net.minecraft.world.level.Spawner
    public void setEntityData(final TypedEntityData<EntityType<?>> data, final RandomSource random) {
        this.spawner.setEntityData(data, this.level, random, this.worldPosition);
        setChanged();
    }

    public BaseSpawner getSpawner() {
        return this.spawner;
    }
}
