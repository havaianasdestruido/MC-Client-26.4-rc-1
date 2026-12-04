package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableLong;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/AcquirePoi.class */
public class AcquirePoi {
    public static final int SCAN_RANGE = 48;

    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> poiType, final MemoryModuleType<GlobalPos> memoryToAcquire, final boolean onlyIfAdult, final Optional<Byte> onPoiAcquisitionEvent, final BiPredicate<ServerLevel, BlockPos> validPoi) {
        return create(poiType, memoryToAcquire, memoryToAcquire, onlyIfAdult, onPoiAcquisitionEvent, validPoi);
    }

    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> poiType, final MemoryModuleType<GlobalPos> memoryToAcquire, final boolean onlyIfAdult, final Optional<Byte> onPoiAcquisitionEvent) {
        return create(poiType, memoryToAcquire, memoryToAcquire, onlyIfAdult, onPoiAcquisitionEvent, l, p -> {
            return true;
        });
    }

    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> poiType, final MemoryModuleType<GlobalPos> memoryToValidate, final MemoryModuleType<GlobalPos> memoryToAcquire, final boolean onlyIfAdult, final Optional<Byte> onPoiAcquisitionEvent, final BiPredicate<ServerLevel, BlockPos> validPoi) {
        MutableLong nextScheduledStart = new MutableLong(0L);
        Long2ObjectOpenHashMap long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
        OneShot<PathfinderMob> acquirePoi = BehaviorBuilder.create(i -> {
            return i.group(i.absent(memoryToAcquire)).apply(i, toAcquire -> {
                return level, body, timestamp -> {
                    if (onlyIfAdult && body.isBaby()) {
                        return false;
                    }
                    RandomSource random = level.getRandom();
                    if (nextScheduledStart.longValue() == 0) {
                        nextScheduledStart.setValue(level.getGameTime() + random.nextInt(20));
                        return false;
                    } else if (level.getGameTime() < nextScheduledStart.longValue()) {
                        return false;
                    } else {
                        nextScheduledStart.setValue(timestamp + 20 + random.nextInt(20));
                        PoiManager poiManager = level.getPoiManager();
                        long2ObjectOpenHashMap.long2ObjectEntrySet().removeIf(entry -> {
                            return !((JitteredLinearRetry) entry.getValue()).isStillValid(timestamp);
                        });
                        Predicate<BlockPos> cacheTest = pos -> {
                            JitteredLinearRetry retryMarker = (JitteredLinearRetry) long2ObjectOpenHashMap.get(pos.asLong());
                            if (retryMarker == null) {
                                return true;
                            }
                            if (!retryMarker.shouldRetry(timestamp)) {
                                return false;
                            }
                            retryMarker.markAttempt(timestamp);
                            return true;
                        };
                        Set<Pair<Holder<PoiType>, BlockPos>> poiPositions = (Set) poiManager.findAllClosestFirstWithType(poiType, cacheTest, body.blockPosition(), 48, PoiManager.Occupancy.HAS_SPACE).limit(5L).filter(p -> {
                            return validPoi.test(level, (BlockPos) p.getSecond());
                        }).collect(Collectors.toSet());
                        Path path = findPathToPois(body, poiPositions);
                        if (path != null && path.canReach()) {
                            BlockPos targetPos = path.getTarget();
                            poiManager.getType(targetPos).ifPresent(type -> {
                                poiManager.take(poiType, t, poiPos -> {
                                    return poiPos.equals(targetPos);
                                }, targetPos, 1);
                                toAcquire.set(GlobalPos.of(level.dimension(), targetPos));
                                onPoiAcquisitionEvent.ifPresent(event -> {
                                    level.broadcastEntityEvent(body, event.byteValue());
                                });
                                long2ObjectOpenHashMap.clear();
                                level.debugSynchronizers().updatePoi(targetPos);
                            });
                            return true;
                        }
                        for (Pair<Holder<PoiType>, BlockPos> p2 : poiPositions) {
                            long2ObjectOpenHashMap.computeIfAbsent(((BlockPos) p2.getSecond()).asLong(), key -> {
                                return new JitteredLinearRetry(random, timestamp);
                            });
                        }
                        return true;
                    }
                };
            });
        });
        if (memoryToAcquire == memoryToValidate) {
            return acquirePoi;
        }
        return BehaviorBuilder.create(i2 -> {
            return i2.group(i2.absent(memoryToValidate)).apply(i2, toValidate -> {
                return acquirePoi;
            });
        });
    }

    public static Path findPathToPois(final Mob body, final Set<Pair<Holder<PoiType>, BlockPos>> pois) {
        if (pois.isEmpty()) {
            return null;
        }
        Set<BlockPos> targets = new HashSet<>();
        int maxRange = 1;
        for (Pair<Holder<PoiType>, BlockPos> p : pois) {
            maxRange = Math.max(maxRange, ((PoiType) ((Holder) p.getFirst()).value()).validRange());
            targets.add((BlockPos) p.getSecond());
        }
        return body.getNavigation().createPath(targets, maxRange);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/AcquirePoi$JitteredLinearRetry.class */
    public static class JitteredLinearRetry {
        private static final int MIN_INTERVAL_INCREASE = 40;
        private static final int MAX_INTERVAL_INCREASE = 80;
        private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
        private final RandomSource random;
        private long previousAttemptTimestamp;
        private long nextScheduledAttemptTimestamp;
        private int currentDelay;

        public JitteredLinearRetry(final RandomSource random, final long firstAttemptTimestamp) {
            this.random = random;
            markAttempt(firstAttemptTimestamp);
        }

        public void markAttempt(final long timestamp) {
            this.previousAttemptTimestamp = timestamp;
            int suggestedDelay = this.currentDelay + this.random.nextInt(40) + 40;
            this.currentDelay = Math.min(suggestedDelay, 400);
            this.nextScheduledAttemptTimestamp = timestamp + this.currentDelay;
        }

        public boolean isStillValid(final long timestamp) {
            return timestamp - this.previousAttemptTimestamp < 400;
        }

        public boolean shouldRetry(final long timestamp) {
            return timestamp >= this.nextScheduledAttemptTimestamp;
        }

        public String toString() {
            long j = this.previousAttemptTimestamp;
            long j2 = this.nextScheduledAttemptTimestamp;
            int i = this.currentDelay;
            return "RetryMarker{, previousAttemptAt=" + j + ", nextScheduledAttemptAt=" + j + ", currentDelay=" + j2 + "}";
        }
    }
}
