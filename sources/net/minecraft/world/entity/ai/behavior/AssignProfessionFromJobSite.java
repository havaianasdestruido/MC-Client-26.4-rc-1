package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/AssignProfessionFromJobSite.class */
public class AssignProfessionFromJobSite {
    public static BehaviorControl<Villager> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.POTENTIAL_JOB_SITE), i.registered(MemoryModuleType.JOB_SITE)).apply(i, potentialJobSite, jobSite -> {
                return level, body, timestamp -> {
                    GlobalPos pos = (GlobalPos) i.get(potentialJobSite);
                    if (!pos.pos().closerToCenterThan(body.position(), 2.0d)) {
                        return false;
                    }
                    potentialJobSite.erase();
                    jobSite.set(pos);
                    level.broadcastEntityEvent(body, (byte) 14);
                    if (!body.getVillagerData().profession().is(VillagerProfession.NONE)) {
                        return true;
                    }
                    MinecraftServer server = level.getServer();
                    Optional.ofNullable(server.getLevel(pos.dimension())).flatMap(l -> {
                        return l.getPoiManager().getType(pos.pos());
                    }).flatMap(poiType -> {
                        return BuiltInRegistries.VILLAGER_PROFESSION.listElements().filter(profession -> {
                            return ((VillagerProfession) profession.value()).heldJobSite().test(poiType);
                        }).findFirst();
                    }).ifPresent(profession -> {
                        body.setVillagerData(body.getVillagerData().withProfession(profession));
                        body.refreshBrain(level);
                    });
                    return true;
                };
            });
        });
    }
}
