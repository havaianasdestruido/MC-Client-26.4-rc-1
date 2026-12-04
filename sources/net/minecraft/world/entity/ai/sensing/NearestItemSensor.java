package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/NearestItemSensor.class */
public class NearestItemSensor extends Sensor<Mob> {
    private static final long XZ_RANGE = 32;
    private static final long Y_RANGE = 16;
    public static final int MAX_DISTANCE_TO_WANTED_ITEM = 32;

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final Mob body) {
        Brain<?> brain = body.getBrain();
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, body.getBoundingBox().inflate(32.0d, 16.0d, 32.0d), item -> {
            return true;
        });
        Objects.requireNonNull(body);
        items.sort(Comparator.comparingDouble((v1) -> {
            return r1.distanceToSqr(v1);
        }));
        Stream<ItemEntity> filter = items.stream().filter(itemEntity -> {
            return body.wantsToPickUp(level, itemEntity.getItem());
        }).filter(itemEntity2 -> {
            return itemEntity2.closerThan(body, 32.0d);
        });
        Objects.requireNonNull(body);
        Optional<ItemEntity> nearestVisibleLovedItem = filter.filter((v1) -> {
            return r1.hasLineOfSight(v1);
        }).findFirst();
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, (Optional) nearestVisibleLovedItem);
    }
}
