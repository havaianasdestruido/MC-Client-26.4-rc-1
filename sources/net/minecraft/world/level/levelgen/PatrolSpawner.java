package net.minecraft.world.level.levelgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/PatrolSpawner.class */
public class PatrolSpawner implements CustomSpawner {
    private int nextTick;

    @Override // net.minecraft.world.level.CustomSpawner
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        int playerCount;
        if (!spawnEnemies || !((Boolean) level.getGameRules().get(GameRules.SPAWN_PATROLS)).booleanValue()) {
            return;
        }
        RandomSource random = level.getRandom();
        this.nextTick--;
        if (this.nextTick > 0) {
            return;
        }
        this.nextTick += 12000 + random.nextInt(1200);
        if (!level.isBrightOutside() || random.nextInt(5) != 0 || (playerCount = level.players().size()) < 1) {
            return;
        }
        Player player = level.players().get(random.nextInt(playerCount));
        if (player.isSpectator() || level.isCloseToVillage(player.blockPosition(), 2)) {
            return;
        }
        int x = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        int z = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        BlockPos.MutableBlockPos spawnPos = player.blockPosition().mutable().move(x, 0, z);
        if (!level.hasChunksAt(spawnPos.getX() - 10, spawnPos.getZ() - 10, spawnPos.getX() + 10, spawnPos.getZ() + 10) || !((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, spawnPos)).booleanValue()) {
            return;
        }
        int groupSize = ((int) Math.ceil(level.getCurrentDifficultyAt(spawnPos).getEffectiveDifficulty())) + 1;
        for (int i = 0; i < groupSize; i++) {
            spawnPos.setY(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnPos).getY());
            if (i == 0) {
                if (!spawnPatrolMember(level, spawnPos, random, true)) {
                    return;
                }
            } else {
                spawnPatrolMember(level, spawnPos, random, false);
            }
            spawnPos.setX((spawnPos.getX() + random.nextInt(5)) - random.nextInt(5));
            spawnPos.setZ((spawnPos.getZ() + random.nextInt(5)) - random.nextInt(5));
        }
    }

    private boolean spawnPatrolMember(final ServerLevel level, final BlockPos pos, final RandomSource random, final boolean isLeader) {
        PatrollingMonster mob;
        BlockState state = level.getBlockState(pos);
        if (NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), EntityTypes.PILLAGER) && PatrollingMonster.checkPatrollingMonsterSpawnRules(EntityTypes.PILLAGER, level, EntitySpawnReason.PATROL, pos, random) && (mob = EntityTypes.PILLAGER.create(level, EntitySpawnReason.PATROL)) != null) {
            if (isLeader) {
                mob.setPatrolLeader(true);
                mob.findPatrolTarget();
            }
            mob.setPos(pos.getX(), pos.getY(), pos.getZ());
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
            level.addFreshEntityWithPassengers(mob);
            return true;
        }
        return false;
    }
}
