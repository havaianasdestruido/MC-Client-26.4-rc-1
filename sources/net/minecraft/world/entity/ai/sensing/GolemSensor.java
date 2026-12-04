package net.minecraft.world.entity.ai.sensing;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/sensing/GolemSensor.class */
public class GolemSensor extends Sensor<LivingEntity> {
    private static final int GOLEM_SCAN_RATE = 200;
    private static final int MEMORY_TIME_TO_LIVE = 599;

    public GolemSensor() {
        this(200);
    }

    public GolemSensor(final int scanRate) {
        super(scanRate);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    protected void doTick(final ServerLevel level, final LivingEntity body) {
        checkForNearbyGolem(body);
    }

    @Override // net.minecraft.world.entity.ai.sensing.Sensor
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.GOLEM_DETECTED_RECENTLY);
    }

    public static void checkForNearbyGolem(final LivingEntity body) {
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
        if (memory.isEmpty()) {
            return;
        }
        boolean golemPresent = ((List) memory.get()).stream().anyMatch(entity -> {
            return entity.is((LivingEntity) EntityTypes.IRON_GOLEM);
        });
        if (golemPresent) {
            golemDetected(body);
        }
    }

    public static void golemDetected(final LivingEntity body) {
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.GOLEM_DETECTED_RECENTLY, true, 599L);
    }
}
