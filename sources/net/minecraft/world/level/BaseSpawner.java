package net.minecraft.world.level;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/BaseSpawner.class */
public abstract class BaseSpawner {
    private static final int SPAWNER_ENTITY_ID = -1;
    public static final String SPAWN_DATA_TAG = "SpawnData";
    private static final int EVENT_SPAWN = 1;
    private static final int DEFAULT_SPAWN_DELAY = 20;
    private static final int DEFAULT_MIN_SPAWN_DELAY = 200;
    private static final int DEFAULT_MAX_SPAWN_DELAY = 800;
    private static final int DEFAULT_SPAWN_COUNT = 4;
    private static final int DEFAULT_MAX_NEARBY_ENTITIES = 6;
    private static final int DEFAULT_REQUIRED_PLAYER_RANGE = 16;
    private static final int DEFAULT_SPAWN_RANGE = 4;
    private SpawnData nextSpawnData;
    private double spin;
    private double oSpin;
    private Entity displayEntity;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final EntityProcessor SET_DISPLAY_ENTITY_ID = e -> {
        e.setId(-1);
        return e;
    };
    private int spawnDelay = 20;
    private WeightedList<SpawnData> spawnPotentials = WeightedList.of();
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = DEFAULT_MAX_SPAWN_DELAY;
    private int spawnCount = 4;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    public abstract void broadcastEvent(final Level level, final BlockPos pos, int id);

    public void setEntityId(final EntityType<?> type, final Level level, final RandomSource random, final BlockPos pos) {
        getOrCreateNextSpawnData(level, random, pos).getEntityToSpawn().putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
    }

    public void setEntityData(final TypedEntityData<EntityType<?>> entityData, final Level level, final RandomSource random, final BlockPos pos) {
        SpawnData spawnData = getOrCreateNextSpawnData(level, random, pos);
        entityData.loadInto(spawnData, BuiltInRegistries.ENTITY_TYPE);
    }

    private boolean isNearPlayer(final Level level, final BlockPos pos) {
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, this.requiredPlayerRange);
    }

    public void clientTick(final Level level, final BlockPos pos) {
        if (!isNearPlayer(level, pos)) {
            this.oSpin = this.spin;
        } else if (this.displayEntity != null) {
            RandomSource random = level.getRandom();
            double xP = pos.getX() + random.nextDouble();
            double yP = pos.getY() + random.nextDouble();
            double zP = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.SMOKE, xP, yP, zP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            level.addParticle(ParticleTypes.FLAME, xP, yP, zP, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (this.spawnDelay > 0) {
                this.spawnDelay--;
            }
            this.oSpin = this.spin;
            this.spin = (this.spin + (1000.0f / (this.spawnDelay + 200.0f))) % 360.0d;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:103:0x0161 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:49:0x016d A[Catch: Throwable -> 0x02c4, TRY_ENTER, TryCatch #1 {Throwable -> 0x02c4, blocks: (B:18:0x0061, B:20:0x0080, B:23:0x008c, B:27:0x00d2, B:29:0x00e4, B:31:0x00f5, B:35:0x0107, B:44:0x014a, B:46:0x0161, B:49:0x016d, B:51:0x01bf, B:54:0x01cb, B:56:0x01f3, B:58:0x0205, B:62:0x0219, B:66:0x022a, B:68:0x0236, B:74:0x0252, B:75:0x0269, B:76:0x027d, B:78:0x0286, B:81:0x0292, B:83:0x02ae, B:40:0x012a), top: B:99:0x0061 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void serverTick(final net.minecraft.server.level.ServerLevel r18, final net.minecraft.core.BlockPos r19) {
        /*
            Method dump skipped, instructions count: 747
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.BaseSpawner.serverTick(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos):void");
    }

    private void delay(final Level level, final BlockPos pos) {
        RandomSource random = level.random;
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }
        this.spawnPotentials.getRandom(random).ifPresent(entry -> {
            setNextSpawnData(level, pos, entry);
        });
        broadcastEvent(level, pos, 1);
    }

    public void load(final Level level, final BlockPos pos, final ValueInput input) {
        this.spawnDelay = input.getShortOr("Delay", (short) 20);
        input.read(SPAWN_DATA_TAG, SpawnData.CODEC).ifPresent(nextSpawnData -> {
            setNextSpawnData(level, pos, nextSpawnData);
        });
        this.spawnPotentials = (WeightedList) input.read("SpawnPotentials", SpawnData.LIST_CODEC).orElseGet(() -> {
            return WeightedList.of(this.nextSpawnData != null ? this.nextSpawnData : new SpawnData());
        });
        this.minSpawnDelay = input.getIntOr("MinSpawnDelay", 200);
        this.maxSpawnDelay = input.getIntOr("MaxSpawnDelay", DEFAULT_MAX_SPAWN_DELAY);
        this.spawnCount = input.getIntOr("SpawnCount", 4);
        this.maxNearbyEntities = input.getIntOr("MaxNearbyEntities", 6);
        this.requiredPlayerRange = input.getIntOr("RequiredPlayerRange", 16);
        this.spawnRange = input.getIntOr("SpawnRange", 4);
        this.displayEntity = null;
    }

    public void save(final ValueOutput output) {
        output.putShort("Delay", (short) this.spawnDelay);
        output.putShort("MinSpawnDelay", (short) this.minSpawnDelay);
        output.putShort("MaxSpawnDelay", (short) this.maxSpawnDelay);
        output.putShort("SpawnCount", (short) this.spawnCount);
        output.putShort("MaxNearbyEntities", (short) this.maxNearbyEntities);
        output.putShort("RequiredPlayerRange", (short) this.requiredPlayerRange);
        output.putShort("SpawnRange", (short) this.spawnRange);
        output.storeNullable(SPAWN_DATA_TAG, SpawnData.CODEC, this.nextSpawnData);
        output.store("SpawnPotentials", SpawnData.LIST_CODEC, this.spawnPotentials);
    }

    public Entity getOrCreateDisplayEntity(final Level level, final BlockPos pos) {
        if (this.displayEntity == null) {
            CompoundTag entityToSpawn = getOrCreateNextSpawnData(level, level.getRandom(), pos).getEntityToSpawn();
            if (entityToSpawn.getString("id").isEmpty()) {
                return null;
            }
            this.displayEntity = EntityType.loadEntityRecursive(entityToSpawn, level, new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true), SET_DISPLAY_ENTITY_ID);
            if (entityToSpawn.size() != 1 || (this.displayEntity instanceof Mob)) {
            }
        }
        return this.displayEntity;
    }

    public boolean onEventTriggered(final Level level, final int id) {
        if (id == 1) {
            if (level.isClientSide()) {
                this.spawnDelay = this.minSpawnDelay;
                return true;
            }
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setNextSpawnData(final Level level, final BlockPos pos, final SpawnData nextSpawnData) {
        this.nextSpawnData = nextSpawnData;
    }

    private SpawnData getOrCreateNextSpawnData(final Level level, final RandomSource random, final BlockPos pos) {
        if (this.nextSpawnData != null) {
            return this.nextSpawnData;
        }
        setNextSpawnData(level, pos, this.spawnPotentials.getRandom(random).orElseGet(SpawnData::new));
        return this.nextSpawnData;
    }

    public double getSpin() {
        return this.spin;
    }

    public double getOSpin() {
        return this.oSpin;
    }
}
