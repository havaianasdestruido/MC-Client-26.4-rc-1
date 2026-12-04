package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/GoToClosestVillage.class */
public class GoToClosestVillage {
    public static BehaviorControl<Villager> create(final float speedModifier, final int closeEnoughDistance) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.WALK_TARGET)).apply(i, walkTarget -> {
                return level, body, timestamp -> {
                    if (level.isVillage(body.blockPosition())) {
                        return false;
                    }
                    PoiManager poiManager = level.getPoiManager();
                    int sectionsToVillage = poiManager.sectionsToVillage(SectionPos.of(body.blockPosition()));
                    Vec3 targetPos = null;
                    int j = 0;
                    while (true) {
                        if (j >= 5) {
                            break;
                        }
                        Vec3 landPos = LandRandomPos.getPos(body, 15, 7, p -> {
                            return -poiManager.sectionsToVillage(SectionPos.of(p));
                        });
                        if (landPos != null) {
                            int landPosSectionsToVillage = poiManager.sectionsToVillage(SectionPos.of(BlockPos.containing(landPos)));
                            if (landPosSectionsToVillage < sectionsToVillage) {
                                targetPos = landPos;
                                break;
                            } else if (landPosSectionsToVillage == sectionsToVillage) {
                                targetPos = landPos;
                            }
                        }
                        j++;
                    }
                    if (targetPos != null) {
                        walkTarget.set(new WalkTarget(targetPos, speedModifier, closeEnoughDistance));
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
