package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.pathfinder.Path;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/YieldJobSite.class */
public class YieldJobSite {
    public static BehaviorControl<Villager> create(final float speedModifier) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.POTENTIAL_JOB_SITE), i.absent(MemoryModuleType.JOB_SITE), i.present(MemoryModuleType.NEAREST_LIVING_ENTITIES), i.registered(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.LOOK_TARGET)).apply(i, potentialJob, jobSite, nearestEntities, walkTarget, lookTarget -> {
                return level, body, timestamp -> {
                    if (body.isBaby() || !body.getVillagerData().profession().is(VillagerProfession.NONE)) {
                        return false;
                    }
                    BlockPos poiPos = ((GlobalPos) i.get(potentialJob)).pos();
                    Optional<Holder<PoiType>> poiType = level.getPoiManager().getType(poiPos);
                    if (poiType.isEmpty()) {
                        return true;
                    }
                    ((List) i.get(nearestEntities)).stream().filter(v -> {
                        return (v instanceof Villager) && v != body;
                    }).map(v2 -> {
                        return (Villager) v2;
                    }).filter((v0) -> {
                        return v0.isAlive();
                    }).filter(v3 -> {
                        return nearbyWantsJobsite((Holder) poiType.get(), v3, poiPos);
                    }).findFirst().ifPresent(nearbyVillager -> {
                        walkTarget.erase();
                        lookTarget.erase();
                        potentialJob.erase();
                        if (nearbyVillager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty()) {
                            BehaviorUtils.setWalkAndLookTargetMemories(nearbyVillager, poiPos, speedModifier, 1);
                            nearbyVillager.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.POTENTIAL_JOB_SITE, (MemoryModuleType) GlobalPos.of(level.dimension(), poiPos));
                            level.debugSynchronizers().updatePoi(poiPos);
                        }
                    });
                    return true;
                };
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean nearbyWantsJobsite(final Holder<PoiType> type, final Villager nearbyVillager, final BlockPos poiPos) {
        boolean nearbyHasPotentialJobSite = nearbyVillager.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent();
        if (nearbyHasPotentialJobSite) {
            return false;
        }
        Optional<U> memory = nearbyVillager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        Holder<VillagerProfession> nearbyProfession = nearbyVillager.getVillagerData().profession();
        if (nearbyProfession.value().heldJobSite().test(type)) {
            if (memory.isEmpty()) {
                return canReachPos(nearbyVillager, poiPos, type.value());
            }
            return ((GlobalPos) memory.get()).pos().equals(poiPos);
        }
        return false;
    }

    private static boolean canReachPos(final PathfinderMob nearbyVillager, final BlockPos poiPos, final PoiType type) {
        Path path = nearbyVillager.getNavigation().createPath(poiPos, type.validRange());
        return path != null && path.canReach();
    }
}
