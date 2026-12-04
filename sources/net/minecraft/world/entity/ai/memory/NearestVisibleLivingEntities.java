package net.minecraft.world.entity.ai.memory;

import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/memory/NearestVisibleLivingEntities.class */
public class NearestVisibleLivingEntities {
    private static final NearestVisibleLivingEntities EMPTY = new NearestVisibleLivingEntities();
    private final List<LivingEntity> nearbyEntities;
    private final Predicate<LivingEntity> lineOfSightTest;

    private NearestVisibleLivingEntities() {
        this.nearbyEntities = List.of();
        this.lineOfSightTest = ignored -> {
            return false;
        };
    }

    public NearestVisibleLivingEntities(final ServerLevel level, final LivingEntity body, final List<LivingEntity> livingEntities) {
        this.nearbyEntities = livingEntities;
        Object2BooleanOpenHashMap<LivingEntity> cache = new Object2BooleanOpenHashMap<>(livingEntities.size());
        Predicate<LivingEntity> targetTest = targetEntity -> {
            return Sensor.isEntityTargetable(level, body, targetEntity);
        };
        this.lineOfSightTest = otherEntity -> {
            return cache.computeIfAbsent(otherEntity, targetTest);
        };
    }

    public static NearestVisibleLivingEntities empty() {
        return EMPTY;
    }

    @VisibleForDebug
    public List<LivingEntity> nearbyEntities() {
        return this.nearbyEntities;
    }

    public Optional<LivingEntity> findClosest(final Predicate<LivingEntity> filter) {
        for (LivingEntity nearbyEntity : this.nearbyEntities) {
            if (filter.test(nearbyEntity) && this.lineOfSightTest.test(nearbyEntity)) {
                return Optional.of(nearbyEntity);
            }
        }
        return Optional.empty();
    }

    public Iterable<LivingEntity> findAll(final Predicate<LivingEntity> filter) {
        return Iterables.filter(this.nearbyEntities, entity -> {
            return filter.test(entity) && this.lineOfSightTest.test(entity);
        });
    }

    public Stream<LivingEntity> find(final Predicate<LivingEntity> filter) {
        return this.nearbyEntities.stream().filter(entity -> {
            return filter.test(entity) && this.lineOfSightTest.test(entity);
        });
    }

    public boolean contains(final LivingEntity targetEntity) {
        return this.nearbyEntities.contains(targetEntity) && this.lineOfSightTest.test(targetEntity);
    }

    public boolean contains(final Predicate<LivingEntity> filter) {
        for (LivingEntity nearbyEntity : this.nearbyEntities) {
            if (filter.test(nearbyEntity) && this.lineOfSightTest.test(nearbyEntity)) {
                return true;
            }
        }
        return false;
    }
}
