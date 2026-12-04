package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/WardenEntitySensor.class */
public class WardenEntitySensor extends NearestLivingEntitySensor<Warden> {
    @Override // net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor, net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.copyOf(Iterables.concat(super.requires(), List.of(MemoryModuleType.NEAREST_ATTACKABLE)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor, net.minecraft.world.entity.ai.sensing.Sensor
    public void doTick(final ServerLevel level, final Warden body) {
        super.doTick(level, (ServerLevel) body);
        getClosest(body, e -> {
            return e.is((LivingEntity) EntityTypes.PLAYER);
        }).or(() -> {
            return getClosest(body, e2 -> {
                return !e2.is((LivingEntity) EntityTypes.PLAYER);
            });
        }).ifPresentOrElse(entity -> {
            body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.NEAREST_ATTACKABLE, (MemoryModuleType) entity);
        }, () -> {
            body.getBrain().eraseMemory(MemoryModuleType.NEAREST_ATTACKABLE);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Optional<LivingEntity> getClosest(final Warden body, final Predicate<LivingEntity> test) {
        Stream flatMap = body.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).stream().flatMap((v0) -> {
            return v0.stream();
        });
        Objects.requireNonNull(body);
        return flatMap.filter((v1) -> {
            return r1.canTargetEntity(v1);
        }).filter(test).findFirst();
    }
}
