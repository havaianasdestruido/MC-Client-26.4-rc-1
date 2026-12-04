package net.minecraft.world.entity.npc;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/entity/npc/CatSpawner.class */
public class CatSpawner implements CustomSpawner {
    private static final int TICK_DELAY = 1200;
    private int nextTick;

    @Override // net.minecraft.world.level.CustomSpawner
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        this.nextTick--;
        if (this.nextTick > 0) {
            return;
        }
        this.nextTick = 1200;
        Player player = level.getRandomPlayer();
        if (player == null) {
            return;
        }
        RandomSource random = level.getRandom();
        int x = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        int z = (8 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        BlockPos spawnPos = player.blockPosition().offset(x, 0, z);
        if (level.hasChunksAt(spawnPos.getX() - 10, spawnPos.getZ() - 10, spawnPos.getX() + 10, spawnPos.getZ() + 10) && SpawnPlacements.isSpawnPositionOk(EntityTypes.CAT, level, spawnPos)) {
            if (level.isCloseToVillage(spawnPos, 2)) {
                spawnInVillage(level, spawnPos);
            } else if (level.structureManager().getStructureWithPieceAt(spawnPos, StructureTags.CATS_SPAWN_IN) != null) {
                spawnInHut(level, spawnPos);
            }
        }
    }

    private void spawnInVillage(final ServerLevel serverLevel, final BlockPos spawnPos) {
        if (serverLevel.getPoiManager().getCountInRange(p -> {
            return p.is(PoiTypeIds.HOME);
        }, spawnPos, 48, PoiManager.Occupancy.IS_OCCUPIED) > 4) {
            List<Cat> cats = serverLevel.getEntitiesOfClass(Cat.class, new AABB(spawnPos).inflate(48.0d, 8.0d, 48.0d));
            if (cats.size() < 5) {
                spawnCat(spawnPos, serverLevel, false);
            }
        }
    }

    private void spawnInHut(final ServerLevel level, final BlockPos spawnPos) {
        List<Cat> cats = level.getEntitiesOfClass(Cat.class, new AABB(spawnPos).inflate(16.0d, 8.0d, 16.0d));
        if (cats.isEmpty()) {
            spawnCat(spawnPos, level, true);
        }
    }

    private void spawnCat(final BlockPos spawnPos, final ServerLevel level, final boolean makePersistent) {
        Cat cat = EntityTypes.CAT.create(level, EntitySpawnReason.NATURAL);
        if (cat == null) {
            return;
        }
        cat.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
        if (makePersistent) {
            cat.setPersistenceRequired();
        }
        cat.snapTo(spawnPos, 0.0f, 0.0f);
        level.addFreshEntityWithPassengers(cat);
    }
}
