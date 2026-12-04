package net.minecraft.world.entity.ai.behavior;

import java.util.function.BiPredicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/DismountOrSkipMounting.class */
public class DismountOrSkipMounting {
    public static <E extends LivingEntity> BehaviorControl<E> create(final int maxWalkDistToRideTarget, final BiPredicate<E, Entity> dontRideIf) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.registered(MemoryModuleType.RIDE_TARGET)).apply(i, rideTarget -> {
                return level, body, timestamp -> {
                    Entity currentVehicle = body.getVehicle();
                    Entity targetVehicle = (Entity) i.tryGet(rideTarget).orElse(null);
                    if (currentVehicle == null && targetVehicle == null) {
                        return false;
                    }
                    Entity vehicle = currentVehicle == null ? targetVehicle : currentVehicle;
                    if (!isVehicleValid(body, vehicle, maxWalkDistToRideTarget) || dontRideIf.test(body, vehicle)) {
                        body.stopRiding();
                        rideTarget.erase();
                        return true;
                    }
                    return false;
                };
            });
        });
    }

    private static boolean isVehicleValid(final LivingEntity body, final Entity vehicle, final int maxWalkDistToRideTarget) {
        return vehicle.isAlive() && vehicle.closerThan(body, (double) maxWalkDistToRideTarget) && vehicle.level() == body.level();
    }
}
