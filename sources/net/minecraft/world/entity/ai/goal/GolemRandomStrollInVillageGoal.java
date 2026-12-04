package net.minecraft.world.entity.ai.goal;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/GolemRandomStrollInVillageGoal.class */
public class GolemRandomStrollInVillageGoal extends RandomStrollGoal {
    private static final int POI_SECTION_SCAN_RADIUS = 2;
    private static final int VILLAGER_SCAN_RADIUS = 32;
    private static final int RANDOM_POS_XY_DISTANCE = 10;
    private static final int RANDOM_POS_Y_DISTANCE = 7;

    public GolemRandomStrollInVillageGoal(final PathfinderMob mob, final double speedModifier) {
        super(mob, speedModifier, 240, false);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.goal.RandomStrollGoal
    public Vec3 getPosition() {
        Vec3 target;
        RandomSource random = this.mob.level().getRandom();
        if (random.nextFloat() < 0.3f) {
            return getPositionTowardsAnywhere();
        }
        if (random.nextFloat() < 0.7f) {
            target = getPositionTowardsVillagerWhoWantsGolem();
            if (target == null) {
                target = getPositionTowardsPoi();
            }
        } else {
            target = getPositionTowardsPoi();
            if (target == null) {
                target = getPositionTowardsVillagerWhoWantsGolem();
            }
        }
        return target == null ? getPositionTowardsAnywhere() : target;
    }

    private Vec3 getPositionTowardsAnywhere() {
        return LandRandomPos.getPos(this.mob, 10, 7);
    }

    private Vec3 getPositionTowardsVillagerWhoWantsGolem() {
        ServerLevel level = (ServerLevel) this.mob.level();
        List<Villager> villagers = level.getEntities(EntityTypes.VILLAGER, this.mob.getBoundingBox().inflate(32.0d), this::doesVillagerWantGolem);
        if (villagers.isEmpty()) {
            return null;
        }
        Villager villager = villagers.get(this.mob.level().getRandom().nextInt(villagers.size()));
        Vec3 targetPos = villager.position();
        return LandRandomPos.getPosTowards(this.mob, 10, 7, targetPos);
    }

    private Vec3 getPositionTowardsPoi() {
        BlockPos targetPos;
        SectionPos targetSection = getRandomVillageSection();
        if (targetSection == null || (targetPos = getRandomPoiWithinSection(targetSection)) == null) {
            return null;
        }
        return LandRandomPos.getPosTowards(this.mob, 10, 7, Vec3.atBottomCenterOf(targetPos));
    }

    private SectionPos getRandomVillageSection() {
        ServerLevel level = (ServerLevel) this.mob.level();
        List<SectionPos> villageSections = (List) SectionPos.cube(SectionPos.of(this.mob), 2).filter(sectionPos -> {
            return level.sectionsToVillage(sectionPos) == 0;
        }).collect(Collectors.toList());
        if (villageSections.isEmpty()) {
            return null;
        }
        return villageSections.get(level.getRandom().nextInt(villageSections.size()));
    }

    private BlockPos getRandomPoiWithinSection(final SectionPos sectionPos) {
        ServerLevel level = (ServerLevel) this.mob.level();
        PoiManager poiManager = level.getPoiManager();
        List<BlockPos> pois = (List) poiManager.getInRange(poiType -> {
            return true;
        }, sectionPos.center(), 8, PoiManager.Occupancy.IS_OCCUPIED).map((v0) -> {
            return v0.getPos();
        }).collect(Collectors.toList());
        if (pois.isEmpty()) {
            return null;
        }
        return pois.get(level.getRandom().nextInt(pois.size()));
    }

    private boolean doesVillagerWantGolem(final Villager villager) {
        return villager.wantsToSpawnGolem(this.mob.level().getGameTime());
    }
}
