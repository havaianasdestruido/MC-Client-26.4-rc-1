package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.level.pathfinder.Path;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/NearestBedSensor.class */
public class NearestBedSensor extends Sensor<Mob> {
    private static final int CACHE_TIMEOUT = 40;
    private static final int BATCH_SIZE = 5;
    private static final int RATE = 20;
    private final Long2LongMap batchCache;
    private int triedCount;
    private long lastUpdate;

    public NearestBedSensor() {
        super(20);
        this.batchCache = new Long2LongOpenHashMap();
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_BED);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final Mob body) {
        if (!body.isBaby()) {
            return;
        }
        this.triedCount = 0;
        this.lastUpdate = level.getGameTime() + level.getRandom().nextInt(20);
        PoiManager poiManager = level.getPoiManager();
        Predicate<BlockPos> cacheTest = pos -> {
            long key = pos.asLong();
            if (this.batchCache.containsKey(key)) {
                return false;
            }
            int i = this.triedCount + 1;
            this.triedCount = i;
            if (i >= 5) {
                return false;
            }
            this.batchCache.put(key, this.lastUpdate + 40);
            return true;
        };
        Set<Pair<Holder<PoiType>, BlockPos>> pois = (Set) poiManager.findAllWithType(e -> {
            return e.is(PoiTypeIds.HOME);
        }, cacheTest, body.blockPosition(), 48, PoiManager.Occupancy.ANY).collect(Collectors.toSet());
        Path path = AcquirePoi.findPathToPois(body, pois);
        if (path == null || !path.canReach()) {
            if (this.triedCount < 5) {
                this.batchCache.long2LongEntrySet().removeIf(entry -> {
                    return entry.getLongValue() < this.lastUpdate;
                });
                return;
            }
            return;
        }
        BlockPos targetPos = path.getTarget();
        Optional<Holder<PoiType>> type = poiManager.getType(targetPos);
        if (type.isPresent()) {
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_BED, (MemoryModuleType) targetPos);
        }
    }
}
