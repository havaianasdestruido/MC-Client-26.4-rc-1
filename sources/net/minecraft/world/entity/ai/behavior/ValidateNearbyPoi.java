package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/ValidateNearbyPoi.class */
public class ValidateNearbyPoi {
    private static final int MAX_DISTANCE = 16;

    public static BehaviorControl<LivingEntity> create(final Predicate<Holder<PoiType>> poiType, final MemoryModuleType<GlobalPos> memoryType) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(memoryType)).apply(i, memory -> {
                return level, body, timestamp -> {
                    GlobalPos globalPos = (GlobalPos) i.get(memory);
                    BlockPos pos = globalPos.pos();
                    if (level.dimension() != globalPos.dimension() || !pos.closerToCenterThan(body.position(), 16.0d)) {
                        return false;
                    }
                    ServerLevel poiLevel = level.getServer().getLevel(globalPos.dimension());
                    if (poiLevel == null || !poiLevel.getPoiManager().exists(pos, poiType)) {
                        memory.erase();
                        return true;
                    } else if (bedIsOccupied(poiLevel, pos, body)) {
                        memory.erase();
                        if (!bedIsOccupiedByVillager(poiLevel, pos)) {
                            level.getPoiManager().release(pos);
                            level.debugSynchronizers().updatePoi(pos);
                            return true;
                        }
                        return true;
                    } else {
                        return true;
                    }
                };
            });
        });
    }

    private static boolean bedIsOccupied(final ServerLevel poiLevel, final BlockPos poiPos, final LivingEntity body) {
        BlockState blockState = poiLevel.getBlockState(poiPos);
        return blockState.is((TagKey) BlockTags.VILLAGERS_CAN_SLEEP_ON_BED) && ((Boolean) blockState.getValueOrElse(BedBlock.OCCUPIED, false)).booleanValue() && !body.isSleeping();
    }

    private static boolean bedIsOccupiedByVillager(final ServerLevel poiLevel, final BlockPos poiPos) {
        List<Villager> villagers = poiLevel.getEntitiesOfClass(Villager.class, new AABB(poiPos), (v0) -> {
            return v0.isSleeping();
        });
        return !villagers.isEmpty();
    }
}
