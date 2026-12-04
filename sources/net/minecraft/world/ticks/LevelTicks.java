package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

/* loaded from: client (1).jar:net/minecraft/world/ticks/LevelTicks.class */
public class LevelTicks<T> implements LevelTickAccess<T> {
    private static final Comparator<LevelChunkTicks<?>> CONTAINER_DRAIN_ORDER = o1, o2 -> {
        return ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(o1.peek(), o2.peek());
    };
    private final LongPredicate tickCheck;
    private final Long2ObjectMap<LevelChunkTicks<T>> allContainers = new Long2ObjectOpenHashMap();
    private final Long2LongMap nextTickForContainer = (Long2LongMap) Util.make(new Long2LongOpenHashMap(), m -> {
        m.defaultReturnValue((long) DynamicGraphMinFixedPoint.SOURCE);
    });
    private final Queue<LevelChunkTicks<T>> containersToTick = new PriorityQueue(CONTAINER_DRAIN_ORDER);
    private final Queue<ScheduledTick<T>> toRunThisTick = new ArrayDeque();
    private final List<ScheduledTick<T>> alreadyRunThisTick = new ArrayList();
    private final Set<ScheduledTick<?>> toRunThisTickSet = new ObjectOpenCustomHashSet(ScheduledTick.UNIQUE_TICK_HASH);
    private final BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> chunkScheduleUpdater = container, newTick -> {
        if (newTick.equals(container.peek())) {
            updateContainerScheduling(newTick);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/ticks/LevelTicks$PosAndContainerConsumer.class */
    public interface PosAndContainerConsumer<T> {
        void accept(long pos, LevelChunkTicks<T> container);
    }

    public LevelTicks(final LongPredicate tickCheck) {
        this.tickCheck = tickCheck;
    }

    public void addContainer(final ChunkPos pos, final LevelChunkTicks<T> container) {
        long posKey = pos.pack();
        this.allContainers.put(posKey, container);
        ScheduledTick<T> nextTick = container.peek();
        if (nextTick != null) {
            this.nextTickForContainer.put(posKey, nextTick.triggerTick());
        }
        container.setOnTickAdded(this.chunkScheduleUpdater);
    }

    public void removeContainer(final ChunkPos pos) {
        long chunkKey = pos.pack();
        LevelChunkTicks<T> removedContainer = (LevelChunkTicks) this.allContainers.remove(chunkKey);
        this.nextTickForContainer.remove(chunkKey);
        if (removedContainer != null) {
            removedContainer.setOnTickAdded(null);
        }
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public void schedule(final ScheduledTick<T> tick) {
        long chunkKey = ChunkPos.pack(tick.pos());
        LevelChunkTicks<T> tickContainer = (LevelChunkTicks) this.allContainers.get(chunkKey);
        if (tickContainer == null) {
            DevUtil.logAndPauseIfInIde("Trying to schedule tick in not loaded position " + String.valueOf(tick.pos()));
        } else {
            tickContainer.schedule(tick);
        }
    }

    public void tick(final long currentTick, final int maxTicksToProcess, final BiConsumer<BlockPos, T> output) {
        ProfilerFiller profiler = Profiler.get();
        profiler.push("collect");
        collectTicks(currentTick, maxTicksToProcess, profiler);
        profiler.popPush("run");
        profiler.incrementCounter("ticksToRun", this.toRunThisTick.size());
        runCollectedTicks(output);
        profiler.popPush("cleanup");
        cleanupAfterTick();
        profiler.pop();
    }

    private void collectTicks(final long currentTick, final int maxTicksToProcess, final ProfilerFiller profiler) {
        sortContainersToTick(currentTick);
        profiler.incrementCounter("containersToTick", this.containersToTick.size());
        drainContainers(currentTick, maxTicksToProcess);
        rescheduleLeftoverContainers();
    }

    private void sortContainersToTick(final long currentTick) {
        ObjectIterator<Long2LongMap.Entry> it = Long2LongMaps.fastIterator(this.nextTickForContainer);
        while (it.hasNext()) {
            Long2LongMap.Entry entry = (Long2LongMap.Entry) it.next();
            long chunkPos = entry.getLongKey();
            long nextTick = entry.getLongValue();
            if (nextTick <= currentTick) {
                LevelChunkTicks<T> candidateContainer = (LevelChunkTicks) this.allContainers.get(chunkPos);
                if (candidateContainer == null) {
                    it.remove();
                } else {
                    ScheduledTick<T> scheduledTick = candidateContainer.peek();
                    if (scheduledTick == null) {
                        it.remove();
                    } else if (scheduledTick.triggerTick() > currentTick) {
                        entry.setValue(scheduledTick.triggerTick());
                    } else if (this.tickCheck.test(chunkPos)) {
                        it.remove();
                        this.containersToTick.add(candidateContainer);
                    }
                }
            }
        }
    }

    private void drainContainers(final long currentTick, final int maxTicksToProcess) {
        LevelChunkTicks<T> topContainer;
        while (canScheduleMoreTicks(maxTicksToProcess) && (topContainer = this.containersToTick.poll()) != null) {
            ScheduledTick<T> tick = topContainer.poll();
            scheduleForThisTick(tick);
            drainFromCurrentContainer(this.containersToTick, topContainer, currentTick, maxTicksToProcess);
            ScheduledTick<T> nextTick = topContainer.peek();
            if (nextTick != null) {
                if (nextTick.triggerTick() <= currentTick && canScheduleMoreTicks(maxTicksToProcess)) {
                    this.containersToTick.add(topContainer);
                } else {
                    updateContainerScheduling(nextTick);
                }
            }
        }
    }

    private void rescheduleLeftoverContainers() {
        for (LevelChunkTicks<T> container : this.containersToTick) {
            updateContainerScheduling(container.peek());
        }
    }

    private void updateContainerScheduling(final ScheduledTick<T> nextTick) {
        this.nextTickForContainer.put(ChunkPos.pack(nextTick.pos()), nextTick.triggerTick());
    }

    private void drainFromCurrentContainer(final Queue<LevelChunkTicks<T>> containersToTick, final LevelChunkTicks<T> currentContainer, final long currentTick, final int maxTicksToProcess) {
        ScheduledTick<T> nextFromCurrentContainer;
        if (!canScheduleMoreTicks(maxTicksToProcess)) {
            return;
        }
        LevelChunkTicks<T> nextBestContainer = containersToTick.peek();
        ScheduledTick<T> nextFromNextContainer = nextBestContainer != null ? nextBestContainer.peek() : null;
        while (canScheduleMoreTicks(maxTicksToProcess) && (nextFromCurrentContainer = currentContainer.peek()) != null && nextFromCurrentContainer.triggerTick() <= currentTick) {
            if (nextFromNextContainer == null || ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(nextFromCurrentContainer, nextFromNextContainer) <= 0) {
                currentContainer.poll();
                scheduleForThisTick(nextFromCurrentContainer);
            } else {
                return;
            }
        }
    }

    private void scheduleForThisTick(final ScheduledTick<T> tick) {
        this.toRunThisTick.add(tick);
    }

    private boolean canScheduleMoreTicks(final int maxTicksToProcess) {
        return this.toRunThisTick.size() < maxTicksToProcess;
    }

    private void runCollectedTicks(final BiConsumer<BlockPos, T> output) {
        while (!this.toRunThisTick.isEmpty()) {
            ScheduledTick<T> entry = this.toRunThisTick.poll();
            if (!this.toRunThisTickSet.isEmpty()) {
                this.toRunThisTickSet.remove(entry);
            }
            this.alreadyRunThisTick.add(entry);
            output.accept(entry.pos(), entry.type());
        }
    }

    private void cleanupAfterTick() {
        this.toRunThisTick.clear();
        this.containersToTick.clear();
        this.alreadyRunThisTick.clear();
        this.toRunThisTickSet.clear();
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public boolean hasScheduledTick(final BlockPos pos, final T block) {
        LevelChunkTicks<T> tickContainer = (LevelChunkTicks) this.allContainers.get(ChunkPos.pack(pos));
        return tickContainer != null && tickContainer.hasScheduledTick(pos, block);
    }

    @Override // net.minecraft.world.ticks.LevelTickAccess
    public boolean willTickThisTick(final BlockPos pos, final T type) {
        calculateTickSetIfNeeded();
        return this.toRunThisTickSet.contains(ScheduledTick.probe(type, pos));
    }

    private void calculateTickSetIfNeeded() {
        if (this.toRunThisTickSet.isEmpty() && !this.toRunThisTick.isEmpty()) {
            this.toRunThisTickSet.addAll(this.toRunThisTick);
        }
    }

    private void forContainersInArea(final BoundingBox bb, final PosAndContainerConsumer<T> ouput) {
        int xMin = SectionPos.posToSectionCoord(bb.minX());
        int zMin = SectionPos.posToSectionCoord(bb.minZ());
        int xMax = SectionPos.posToSectionCoord(bb.maxX());
        int zMax = SectionPos.posToSectionCoord(bb.maxZ());
        for (int x = xMin; x <= xMax; x++) {
            for (int z = zMin; z <= zMax; z++) {
                long containerPos = ChunkPos.pack(x, z);
                LevelChunkTicks<T> container = (LevelChunkTicks) this.allContainers.get(containerPos);
                if (container != null) {
                    ouput.accept(containerPos, container);
                }
            }
        }
    }

    public void clearArea(final BoundingBox area) {
        Predicate<? super ScheduledTick<T>> predicate = t -> {
            return area.isInside(t.pos());
        };
        forContainersInArea(area, pos, container -> {
            ScheduledTick<T> previousTop = container.peek();
            container.removeIf(predicate);
            ScheduledTick<T> newTop = container.peek();
            if (newTop != previousTop) {
                if (newTop != null) {
                    updateContainerScheduling(newTop);
                } else {
                    this.nextTickForContainer.remove(pos);
                }
            }
        });
        this.alreadyRunThisTick.removeIf(predicate);
        this.toRunThisTick.removeIf(predicate);
    }

    public void copyArea(final BoundingBox area, final Vec3i offset) {
        copyAreaFrom(this, area, offset);
    }

    public void copyAreaFrom(final LevelTicks<T> source, final BoundingBox area, final Vec3i offset) {
        List<ScheduledTick<T>> ticksToAdd = new ArrayList<>();
        Predicate<? super ScheduledTick<T>> predicate = t -> {
            return area.isInside(t.pos());
        };
        Stream<ScheduledTick<T>> filter = source.alreadyRunThisTick.stream().filter(predicate);
        Objects.requireNonNull(ticksToAdd);
        filter.forEach((v1) -> {
            r1.add(v1);
        });
        Stream<ScheduledTick<T>> filter2 = source.toRunThisTick.stream().filter(predicate);
        Objects.requireNonNull(ticksToAdd);
        filter2.forEach((v1) -> {
            r1.add(v1);
        });
        source.forContainersInArea(area, pos, container -> {
            Stream<ScheduledTick<T>> filter3 = container.getAll().filter(predicate);
            Objects.requireNonNull(ticksToAdd);
            filter3.forEach((v1) -> {
                r1.add(v1);
            });
        });
        LongSummaryStatistics info = ticksToAdd.stream().mapToLong((v0) -> {
            return v0.subTickOrder();
        }).summaryStatistics();
        long minSubTick = info.getMin();
        long maxSubTick = info.getMax();
        ticksToAdd.forEach(tick -> {
            schedule(new ScheduledTick<>(tick.type(), tick.pos().offset(offset), tick.triggerTick(), tick.priority(), (tick.subTickOrder() - minSubTick) + maxSubTick + 1));
        });
    }

    @Override // net.minecraft.world.ticks.TickAccess
    public int count() {
        return this.allContainers.values().stream().mapToInt((v0) -> {
            return v0.count();
        }).sum();
    }
}
